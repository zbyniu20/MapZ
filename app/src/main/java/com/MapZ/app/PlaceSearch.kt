package com.MapZ.app

import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * Wyszukiwarka adresów z podpowiedziami.
 * Korzysta z darmowego serwera Photon (dane OpenStreetMap).
 */
object PlaceSearch {

    private const val PHOTON_URL = "https://photon.komoot.io/api/"

    private val client = Net.base.newBuilder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    /** Anulowanie korutyny anuluje też zapytanie HTTP. */
    suspend fun search(query: String, near: GeoPoint?): List<Place> {
        val url = PHOTON_URL.toHttpUrl().newBuilder().apply {
            addQueryParameter("q", query)
            addQueryParameter("limit", "40")
            if (near != null) {
                // wyniki bliżej Ciebie są wyżej na liście
                addQueryParameter("lat", near.lat.toString())
                addQueryParameter("lon", near.lon.toString())
            }
        }.build()

        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "MotoNav/1.0 (prywatna aplikacja)")
            .build()

        client.newCall(request).await().use { response ->
            if (!response.isSuccessful) error("Wyszukiwarka niedostępna (kod ${response.code})")
            val json = JSONObject(response.body?.string() ?: "{}")
            val features = json.optJSONArray("features") ?: return emptyList()
            val all = (0 until features.length()).map { features.getJSONObject(it) }

            // Granica administracyjna gminy ma "środek" liczony z całego obszaru, więc dla gmin z wodą
            // (np. Den Helder) wypada na morzu. Jeśli jest też prawdziwa miejscowość o tej samej nazwie,
            // pomijamy granicę, a zostaje punkt w mieście.
            fun key(f: JSONObject) = f.optJSONObject("properties")?.optString("osm_key", "") ?: ""
            fun nameOf(f: JSONObject) = (f.optJSONObject("properties")?.optString("name", "") ?: "").trim().lowercase()
            val placeNames = all.filter { key(it) == "place" }.map { nameOf(it) }.filter { it.isNotBlank() }.toSet()
            val kept = all.filterNot { key(it) == "boundary" && nameOf(it) in placeNames }

            // Miejscowość i gmina o tej samej nazwie w promieniu ok. 3 km to ten sam cel: zostaje pierwszy wpis.
            // Dotyczy tylko miejscowości i granic; sklepy i firmy o tej samej nazwie zostają wszystkie.
            val out = ArrayList<Place>()
            for (f in kept) {
                val pl = parse(f) ?: continue
                val areaLike = key(f) == "place" || key(f) == "boundary"
                val dup = areaLike && out.any {
                    it.name.equals(pl.name, ignoreCase = true) &&
                        Math.abs(it.point.lat - pl.point.lat) < 0.03 && Math.abs(it.point.lon - pl.point.lon) < 0.045
                }
                if (!dup) out.add(pl)
            }
            return out
        }
    }

    /** Adres w danym punkcie (po przytrzymaniu palca na mapie). Wołać z wątku IO. */
    suspend fun reverse(point: GeoPoint): Place? {
        val url = "https://photon.komoot.io/reverse".toHttpUrl().newBuilder()
            .addQueryParameter("lat", point.lat.toString())
            .addQueryParameter("lon", point.lon.toString())
            .addQueryParameter("limit", "1")
            .build()
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "MotoNav/1.0 (prywatna aplikacja)")
            .build()
        client.newCall(request).await().use { response ->
            if (!response.isSuccessful) return null
            val json = JSONObject(response.body?.string() ?: "{}")
            val features = json.optJSONArray("features") ?: return null
            if (features.length() == 0) return null
            // Zostawiamy dokładnie ten punkt, który wskazałeś, a z wyniku bierzemy tylko nazwę
            return parse(features.getJSONObject(0))?.copy(point = point)
        }
    }

    private fun parse(feature: JSONObject): Place? {
        val coords = feature.optJSONObject("geometry")?.optJSONArray("coordinates") ?: return null
        val p = feature.optJSONObject("properties") ?: JSONObject()

        fun prop(key: String) = p.optString(key, "").let { if (it == "null") "" else it }

        val streetLine = listOf(prop("street"), prop("housenumber")).filter { it.isNotBlank() }.joinToString(" ")
        val city = prop("city").ifBlank { prop("town") }.ifBlank { prop("village") }
        val name = prop("name").ifBlank { streetLine }.ifBlank { city }
        if (name.isBlank()) return null

        val detail = listOf(
            if (streetLine != name) streetLine else "",
            listOf(prop("postcode"), if (city != name) city else "").filter { it.isNotBlank() }.joinToString(" "),
            prop("country")
        ).filter { it.isNotBlank() }.joinToString(", ")

        return Place(name, detail, GeoPoint(lat = coords.getDouble(1), lon = coords.getDouble(0)), city = city)
    }
}
