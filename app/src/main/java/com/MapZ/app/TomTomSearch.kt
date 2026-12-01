package com.MapZ.app

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.Request
import org.json.JSONObject
import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * Wyszukiwanie miejsc i adresów w TomTom (Fuzzy Search). Ma własną bazę sklepów i firm,
 * często pełniejszą niż OpenStreetMap (na którym działa Photon). Używa klucza TomTom z ustawień
 * (ten sam co do korków; darmowy limit to 2500 zapytań dziennie łącznie).
 */
object TomTomSearch {
    private val client = Net.base.newBuilder()
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .callTimeout(10, TimeUnit.SECONDS)
        .build()

    /** Do 10 wyników, ułożonych według trafności i bliskości pozycji [near]. */
    suspend fun search(query: String, near: GeoPoint?, key: String): List<Place> {
        val b = "https://api.tomtom.com/search/2/search/".toHttpUrl().newBuilder()
            .addPathSegment("${query.trim()}.json")
            .addQueryParameter("key", key)
            .addQueryParameter("limit", "30")
            .addQueryParameter("language", "pl-PL")
            .addQueryParameter("typeahead", "true")   // podpowiedzi już przy niedokończonym wpisie
        if (near != null) {
            b.addQueryParameter("lat", String.format(Locale.US, "%.5f", near.lat))
            b.addQueryParameter("lon", String.format(Locale.US, "%.5f", near.lon))
        }
        // Bez pozycji GPS nie zawężamy do jednego kraju: wcześniej wyniki ograniczały się wtedy do Holandii
        val request = Request.Builder().url(b.build()).header("User-Agent", "MapZ/1.0 (prywatna aplikacja)").build()
        client.newCall(request).await().use { r ->
            if (!r.isSuccessful) throw TomTomHttpException(r.code)
            val arr = JSONObject(r.body?.string() ?: "{}").optJSONArray("results") ?: return emptyList()
            val out = ArrayList<Place>()
            for (i in 0 until arr.length()) {
                val item = arr.getJSONObject(i)
                val pos = item.optJSONObject("position") ?: continue
                if (!pos.has("lat") || !pos.has("lon")) continue
                val point = GeoPoint(pos.getDouble("lat"), pos.getDouble("lon"))
                val addr = item.optJSONObject("address") ?: JSONObject()
                val poiName = item.optJSONObject("poi")?.optString("name", "")?.trim().orEmpty()
                val street = listOf(addr.optString("streetName", ""), addr.optString("streetNumber", ""))
                    .filter { it.isNotBlank() }.joinToString(" ")
                val city = addr.optString("municipality", "").ifBlank { addr.optString("localName", "") }
                val free = addr.optString("freeformAddress", "")
                val name: String
                val detail: String
                when {
                    poiName.isNotBlank() -> {
                        name = poiName
                        detail = listOf(street, city).filter { it.isNotBlank() }.joinToString(" · ")
                    }
                    street.isNotBlank() -> {
                        name = street
                        detail = city
                    }
                    else -> {
                        name = free.ifBlank { city }
                        detail = addr.optString("country", "")
                    }
                }
                if (name.isBlank()) continue
                out.add(Place(name, detail, point, city))
            }
            return out
        }
    }
}

/**
 * Wyszukiwarka łączona: Photon (OpenStreetMap) i TomTom równolegle, wyniki na przemian i bez powtórzeń.
 * Gdy klucz TomTom jest pusty albo TomTom zawiedzie, działa jak dotąd sam Photon.
 */
object CombinedSearch {
    /** Informacja dla użytkownika po ostatnim wyszukiwaniu: problem z kluczem TomTom (null = brak problemu). */
    @Volatile var tomtomProblem: String? = null
        private set

    suspend fun search(query: String, near: GeoPoint?, tomtomKey: String): List<Place> = coroutineScope {
        val photon = async(Dispatchers.IO) {
            try { Result.success(PlaceSearch.search(query, near)) }
            catch (e: CancellationException) { throw e }
            catch (e: Exception) { Result.failure<List<Place>>(e) }
        }
        val tom = async(Dispatchers.IO) {
            if (tomtomKey.isBlank()) Result.success(emptyList<Place>())
            else try { Result.success(TomTomSearch.search(query, near, tomtomKey)) }
            catch (e: CancellationException) { throw e }
            catch (e: Exception) { Result.failure<List<Place>>(e) }
        }
        val a = photon.await()
        val b = tom.await()
        val photonList = a.getOrNull().orEmpty()
        val tomList = b.getOrNull().orEmpty()
        // Błąd pokazujemy tylko wtedy, gdy Photon zawiódł, a TomTom nie dał niczego w zastępstwie
        // Zły klucz albo wyczerpany limit TomTom nie psuje wyszukiwania (działa Photon), ale użytkownik ma o tym wiedzieć
        tomtomProblem = if (tomtomKey.isBlank()) null else when ((b.exceptionOrNull() as? TomTomHttpException)?.code) {
            401, 403 -> "Klucz TomTom jest nieprawidłowy lub wygasł, więc wyniki pochodzą tylko z OpenStreetMap. Sprawdź klucz w Ustawieniach."
            429 -> "Dzienny limit zapytań TomTom wyczerpany, wyniki pochodzą tylko z OpenStreetMap."
            else -> null
        }
        if (a.isFailure && tomList.isEmpty()) throw (a.exceptionOrNull() ?: IllegalStateException("Błąd wyszukiwania"))
        tidy(merge(photonList, tomList), query).take(40)
    }

    /**
     * Porządkuje listę: miejscowość o dokładnie wpisanej nazwie (opis bez numeru domu) ląduje na górze,
     * a wiele obiektów o tej samej nazwie (np. kilka „Alkmaar" przy różnych ulicach) zostaje ograniczone do dwóch.
     */
    private fun tidy(list: List<Place>, query: String): List<Place> {
        val q = norm(query)
        val town = { p: Place -> q.isNotEmpty() && norm(p.name) == q && p.detail.none { it.isDigit() } }
        val sorted = list.filter(town) + list.filterNot(town)
        val perName = HashMap<String, Int>()
        return sorted.filter { p ->
            val n = (perName[norm(p.name)] ?: 0) + 1
            perName[norm(p.name)] = n
            n <= 4   // sieci (np. stacje o tej samej nazwie) zostają w komplecie
        }
    }

    private fun norm(s: String) = s.lowercase(Locale.ROOT).filter { it.isLetterOrDigit() }

    private fun same(x: Place, y: Place): Boolean {
        val d = Geo.distance(x.point, y.point)
        // Miejscowości (opis bez numeru) mają w różnych źródłach różne środki: wtedy wystarcza odległość do 5 km
        val area = x.detail.none { it.isDigit() } && y.detail.none { it.isDigit() }
        return d < 60 || (norm(x.name) == norm(y.name) && (d < 500 || (area && d < 5000)))
    }

    /** Na przemian: wynik Photona, wynik TomTom, itd. (oba są już uporządkowane wg trafności). */
    private fun merge(a: List<Place>, b: List<Place>): List<Place> {
        val out = ArrayList<Place>()
        var i = 0
        var j = 0
        while (i < a.size || j < b.size) {
            if (i < a.size) {
                val p = a[i++]
                if (out.none { same(it, p) }) out.add(p)
            }
            if (j < b.size) {
                val p = b[j++]
                if (out.none { same(it, p) }) out.add(p)
            }
        }
        return out
    }
}