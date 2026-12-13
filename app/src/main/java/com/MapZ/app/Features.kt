package com.MapZ.app

import android.content.Context
import okhttp3.FormBody
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import org.maplibre.android.maps.Style
import org.maplibre.android.style.sources.VectorSource
import org.maplibre.geojson.Point
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

// =====================================================================
// Wspólne: zapytania do OpenStreetMap (Overpass) z zapasowymi serwerami
// =====================================================================

private val featureClient = Net.base.newBuilder()
    .connectTimeout(15, TimeUnit.SECONDS)
    .readTimeout(30, TimeUnit.SECONDS)
    .build()

private val OVERPASS_SERVERS = listOf(
    "https://overpass.openstreetmap.fr/api/interpreter",   // najszybszy i najstabilniejszy w testach (ok. 0,3 s)
    "https://overpass-api.de/api/interpreter",
    "https://maps.mail.ru/osm/tools/overpass/api/interpreter",
    "https://overpass.private.coffee/api/interpreter",
    "https://overpass.kumi.systems/api/interpreter",
    "https://lz4.overpass-api.de/api/interpreter",
    "https://z.overpass-api.de/api/interpreter"
)

private fun overpass(query: String): JSONObject {
    var last: Exception? = null
    for (url in OVERPASS_SERVERS) {
        try {
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", "MapZ/1.0 (prywatna aplikacja)")
                .post(FormBody.Builder().add("data", query).build())
                .build()
            featureClient.newCall(request).execute().use { r ->
                if (!r.isSuccessful) error("Baza map chwilowo niedostępna (kod ${r.code})")
                return JSONObject(r.body?.string() ?: "{}")
            }
        } catch (e: Exception) {
            last = e
        }
    }
    throw last ?: IllegalStateException("Brak połączenia z bazą map")
}

/** Krótki limit czasu: lepiej szybko przejść do wyniku niż czekać na przeciążony serwer. */
private val fastClient = Net.base.newBuilder()
    .connectTimeout(5, TimeUnit.SECONDS)
    .readTimeout(9, TimeUnit.SECONDS)
    .callTimeout(10, TimeUnit.SECONDS)
    .build()

private suspend fun overpassOne(url: String, query: String, client: OkHttpClient = fastClient): JSONObject {
    val request = Request.Builder()
        .url(url)
        .header("User-Agent", "MapZ/1.0 (prywatna aplikacja)")
        .post(FormBody.Builder().add("data", query).build())
        .build()
    client.newCall(request).await().use { r ->
        if (!r.isSuccessful) error("kod ${r.code}")
        val json = JSONObject(r.body?.string() ?: "{}")
        // Przeciążony serwer Overpass odpowiada „200 OK” z pustą listą i uwagą (remark) o błędzie lub przekroczeniu czasu.
        // To NIE jest wynik „brak stacji”, więc traktujemy to jak błąd i czekamy na inny serwer.
        val count = json.optJSONArray("elements")?.length() ?: 0
        val remark = json.optString("remark", "")
        if (!json.has("elements") || (count == 0 && remark.isNotEmpty())) {
            error(if (remark.isNotEmpty()) "serwer przeciążony" else "pusta odpowiedź")
        }
        return json
    }
}

/** Krótka nazwa serwera Overpass do komunikatu o błędzie. */
private fun overpassHostLabel(url: String): String = when {
    "lz4." in url -> "lz4"
    "//z.overpass" in url -> "z"
    "openstreetmap.fr" in url -> "fr"
    "overpass-api.de" in url -> "de"
    "kumi" in url -> "kumi"
    "private.coffee" in url -> "coffee"
    "mail.ru" in url -> "mail.ru"
    else -> url.substringAfter("//").substringBefore("/")
}

/** Krótki, czytelny opis błędu jednego serwera. */
private fun overpassShortError(e: Throwable): String = when {
    e is java.net.UnknownHostException -> "brak DNS"
    e is java.net.SocketTimeoutException || e is java.io.InterruptedIOException -> "timeout"
    e is javax.net.ssl.SSLException -> "SSL"
    e is java.net.ConnectException -> "połączenie"
    else -> (e.message ?: e.javaClass.simpleName).replace('\n', ' ').take(30)
}

/**
 * Pytamy wszystkie serwery naraz i bierzemy pierwszą poprawną odpowiedź (najwyżej ok. [timeoutS] + 2 s).
 * Gdy żaden nie odpowie poprawnie, błąd zawiera status każdego serwera osobno, np. „de: timeout, kumi: 429”.
 */
internal suspend fun overpassFast(query: String, timeoutS: Long = 10): JSONObject = coroutineScope {
    val client = if (timeoutS <= 10) fastClient else Net.base.newBuilder()
        .connectTimeout(6, TimeUnit.SECONDS)
        .readTimeout(timeoutS, TimeUnit.SECONDS)
        .callTimeout(timeoutS + 1, TimeUnit.SECONDS)
        .build()
    // Odpowiedź każdego serwera: (nazwa, wynik albo błąd). Anulowanie korutyny przerywa też zapytania do serwerów,
    // a gdy któryś odpowie poprawnie, pozostałe są od razu anulowane (nie marnują danych ani wątków).
    class Reply(val label: String, val json: JSONObject?, val error: Throwable?)
    val replies = Channel<Reply>(Channel.UNLIMITED)
    val jobs = OVERPASS_SERVERS.map { url ->
        launch(Dispatchers.IO) {
            val label = overpassHostLabel(url)
            val reply = try {
                Reply(label, overpassOne(url, query, client), null)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Reply(label, null, e)
            }
            replies.trySend(reply)
        }
    }
    val errors = ArrayList<String>()
    val answered = HashSet<String>()
    var answer: JSONObject? = null
    withTimeoutOrNull((timeoutS + 2) * 1000L) {
        while (answered.size < jobs.size) {
            val r = replies.receive()
            answered.add(r.label)
            if (r.json != null) { answer = r.json; break }
            errors.add("${r.label}: ${overpassShortError(r.error ?: IllegalStateException())}")
        }
    }
    jobs.forEach { it.cancel() }
    answer ?: run {
        val silent = OVERPASS_SERVERS.map { overpassHostLabel(it) }.filter { it !in answered }
        if (silent.isNotEmpty()) errors.add("${silent.joinToString("/")}: brak odpowiedzi")
        throw IllegalStateException("Overpass: " + errors.joinToString(", "))
    }
}

/** Odległość punktu od odcinka (w metrach, lokalnie płaski układ). */
private fun distToSegment(p: GeoPoint, a: GeoPoint, b: GeoPoint): Double {
    val kx = 111_320.0 * cos(Math.toRadians(p.lat))
    val ky = 111_320.0
    val ax = (a.lon - p.lon) * kx; val ay = (a.lat - p.lat) * ky
    val bx = (b.lon - p.lon) * kx; val by = (b.lat - p.lat) * ky
    val dx = bx - ax; val dy = by - ay
    val len2 = dx * dx + dy * dy
    val t = if (len2 == 0.0) 0.0 else (-(ax * dx + ay * dy) / len2).coerceIn(0.0, 1.0)
    val cx = ax + t * dx; val cy = ay + t * dy
    return sqrt(cx * cx + cy * cy)
}

// =====================================================================
// 1. Kategorie miejsc w pobliżu
// =====================================================================

/**
 * [filters] to zapytanie dla Overpass (zapas), [photonTags] to filtry „klucz:wartość” dla Photona (główne źródło,
 * bo publiczne serwery Overpass są często niedostępne). Photon nie umie filtrować po dwóch tagach naraz,
 * więc np. zwykłe parkingi z miejscami dla motocykli znajdzie tylko Overpass albo kafelki mapy.
 */
enum class PoiCategory(val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector, val filters: List<String>, val radiusM: Int, val photonTags: List<String> = emptyList()) {
    FUEL("Stacje", AppIcon.Fuel, listOf("nw[\"amenity\"=\"fuel\"]"), 6000, listOf("amenity:fuel")),
    FOOD("Restauracje", AppIcon.Food, listOf("nw[\"amenity\"~\"^(restaurant|fast_food)$\"]"), 5000, listOf("amenity:restaurant", "amenity:fast_food")),
    CAFE("Kawiarnie", AppIcon.Cafe, listOf("nw[\"amenity\"=\"cafe\"]"), 5000, listOf("amenity:cafe")),
    // Parkingi tylko dla motocykli albo zwykłe parkingi z oznaczonymi miejscami dla motocykli
    MOTO_PARKING("Parkingi moto", AppIcon.Parking, listOf(
        "nw[\"amenity\"=\"motorcycle_parking\"]",
        "nw[\"amenity\"=\"parking\"][\"motorcycle\"~\"^(yes|designated)$\"]",
        "nw[\"capacity:motorcycle\"]"
    ), 15000, listOf("amenity:motorcycle_parking")),
    // Sklepy i serwisy motocyklowe (także warsztaty ogólne, które obsługują motocykle)
    GARAGE("Warsztaty", AppIcon.Wrench, listOf(
        "nw[\"shop\"~\"^(motorcycle|motorcycle_repair)$\"]",
        "nw[\"craft\"=\"motorcycle_repair\"]",
        "nw[\"service:vehicle:motorcycle\"=\"yes\"]",
        "nw[\"shop\"=\"car_repair\"][\"motorcycle\"=\"yes\"]"
    ), 25000, listOf("shop:motorcycle", "shop:motorcycle_repair", "craft:motorcycle_repair")),
    TOILET("Toalety", AppIcon.Toilet, listOf("nw[\"amenity\"=\"toilets\"]"), 5000, listOf("amenity:toilets")),
    SHOP("Sklepy", AppIcon.Shop, listOf("nw[\"shop\"~\"^(convenience|supermarket)$\"]"), 5000, listOf("shop:convenience", "shop:supermarket")),
    PHARMACY("Apteki", AppIcon.Shop, listOf("nw[\"amenity\"=\"pharmacy\"]"), 5000, listOf("amenity:pharmacy")),
    ATM("Bankomaty", AppIcon.Shop, listOf("nw[\"amenity\"=\"atm\"]"), 5000, listOf("amenity:atm")),
    LODGING("Noclegi", AppIcon.Parking, listOf("nw[\"tourism\"~\"^(hotel|motel|hostel|guest_house)$\"]"), 15000,
        listOf("tourism:hotel", "tourism:motel", "tourism:hostel", "tourism:guest_house")),
    VIEWPOINT("Widoki", AppIcon.Locate, listOf("nw[\"tourism\"=\"viewpoint\"]"), 20000, listOf("tourism:viewpoint"));

    /** Znak na okrągłej plakietce na mapie (stałe ikony kategorii). */
    val glyph: String get() = when (this) {
        FUEL -> "⛽"; FOOD -> "🍴"; CAFE -> "☕"; MOTO_PARKING -> "🅿"; GARAGE -> "🔧"
        TOILET -> "🚻"; SHOP -> "🛒"; PHARMACY -> "💊"; ATM -> "🏧"; LODGING -> "🛏"; VIEWPOINT -> "🏞"
    }

    /** Czy miejsce z kafelków mapy (warstwa „poi”: class / subclass) należy do tej kategorii. */
    fun matchesTile(cls: String, sub: String): Boolean = when (this) {
        PHARMACY -> cls == "pharmacy" || sub == "pharmacy"
        ATM -> cls == "atm" || sub == "atm"
        LODGING -> sub in setOf("hotel", "motel", "hostel", "guest_house") || cls in setOf("lodging", "hotel", "motel", "hostel", "guest_house")
        VIEWPOINT -> sub == "viewpoint" || cls == "viewpoint"
        // Klasa „fuel” w kafelkach obejmuje też ładowarki EV (podklasa charging_station): dla motocykla je pomijamy
        FUEL -> (cls == "fuel" || sub == "fuel") && sub != "charging_station"
        FOOD -> cls in setOf("restaurant", "fast_food") || sub in setOf("restaurant", "fast_food", "food_court")
        CAFE -> cls == "cafe" || sub == "cafe"
        MOTO_PARKING -> sub == "motorcycle_parking" || cls == "motorcycle_parking"
        GARAGE -> "motorcycle" in sub || "motorcycle" in cls
        TOILET -> sub == "toilets" || cls == "toilets"
        SHOP -> sub in setOf("convenience", "supermarket") || cls in setOf("convenience", "supermarket")
    }

    companion object {
        /** Zapis wybranych kategorii w ustawieniach: nazwy rozdzielone przecinkami (nieznane pomijane). */
        fun encode(set: Set<PoiCategory>): String = values().filter { it in set }.joinToString(",") { it.name }
        fun parseSet(text: String): Set<PoiCategory> =
            text.split(',').mapNotNull { n -> values().firstOrNull { it.name == n.trim() } }.toSet()

        /** Pierwsza z wybranych kategorii, do której należy miejsce z kafelka (null, gdy do żadnej). */
        fun classify(cls: String, sub: String, among: Set<PoiCategory>): PoiCategory? =
            values().firstOrNull { it in among && it.matchesTile(cls, sub) }
    }
}

object PoiSearch {

    private val cache = mutableMapOf<String, Pair<Long, List<Place>>>()

    /**
     * Natychmiastowy wynik z kafelków mapy, które telefon już ma (bez internetu).
     * Wywoływać na wątku głównym.
     */
    fun fromMap(style: Style, center: GeoPoint, category: PoiCategory): List<Place> {
        val found = mutableListOf<Place>()
        for (src in style.sources) {
            if (src !is VectorSource) continue
            val features = try { src.querySourceFeatures(arrayOf("poi"), null) } catch (e: Exception) { emptyList() }
            for (f in features) {
                val cls = if (f.hasProperty("class")) f.getStringProperty("class") ?: "" else ""
                val sub = if (f.hasProperty("subclass")) f.getStringProperty("subclass") ?: "" else ""
                if (!category.matchesTile(cls, sub)) continue
                val g = f.geometry() as? Point ?: continue
                val name = listOf("name", "name:latin", "name_en").firstNotNullOfOrNull { k ->
                    if (f.hasProperty(k)) f.getStringProperty(k)?.takeIf { it.isNotBlank() } else null
                } ?: category.label
                found.add(Place(name, "", GeoPoint(g.latitude(), g.longitude())))
            }
        }
        return dedupe(found, center).take(25)
    }

    /** Miejsce z kafelków mapy należące do wybranej, stale pokazywanej kategorii. */
    data class PinnedPoi(val name: String, val point: GeoPoint, val category: PoiCategory)

    /**
     * Miejsca wybranych kategorii widoczne w kadrze, z kafelków, które telefon już ma (bez internetu).
     * Służy do stałych ikon na mapie. Wywoływać na wątku głównym.
     */
    fun pinnedInView(style: Style, bounds: org.maplibre.android.geometry.LatLngBounds, among: Set<PoiCategory>, limit: Int = 80): List<PinnedPoi> {
        if (among.isEmpty()) return emptyList()
        val seen = HashSet<String>()
        val out = mutableListOf<PinnedPoi>()
        for (src in style.sources) {
            if (src !is VectorSource) continue
            val features = try { src.querySourceFeatures(arrayOf("poi"), null) } catch (e: Exception) { emptyList() }
            for (f in features) {
                val cls = if (f.hasProperty("class")) f.getStringProperty("class") ?: "" else ""
                val sub = if (f.hasProperty("subclass")) f.getStringProperty("subclass") ?: "" else ""
                val cat = PoiCategory.classify(cls, sub, among) ?: continue
                val g = f.geometry() as? Point ?: continue
                if (!bounds.contains(org.maplibre.android.geometry.LatLng(g.latitude(), g.longitude()))) continue
                val key = "${cat.name}:${(g.latitude() * 20000).toLong()}:${(g.longitude() * 20000).toLong()}"
                if (!seen.add(key)) continue
                val name = listOf("name", "name:latin", "name_en").firstNotNullOfOrNull { k ->
                    if (f.hasProperty(k)) f.getStringProperty(k)?.takeIf { it.isNotBlank() } else null
                } ?: cat.label
                out.add(PinnedPoi(name, GeoPoint(g.latitude(), g.longitude()), cat))
                if (out.size >= limit) return out
            }
        }
        return out
    }

    /**
     * Stacje paliw widoczne teraz na mapie, z kafelków, które telefon już ma (bez internetu).
     * Służy do pokazywania stacji cały czas, także bez zaplanowanej trasy. Wywoływać na wątku głównym.
     */
    fun fuelInView(style: Style, bounds: org.maplibre.android.geometry.LatLngBounds, limit: Int = 60): List<FuelStation> {
        val seen = HashSet<String>()
        val out = mutableListOf<FuelStation>()
        for (src in style.sources) {
            if (src !is VectorSource) continue
            val features = try { src.querySourceFeatures(arrayOf("poi"), null) } catch (e: Exception) { emptyList() }
            for (f in features) {
                val cls = if (f.hasProperty("class")) f.getStringProperty("class") ?: "" else ""
                val sub = if (f.hasProperty("subclass")) f.getStringProperty("subclass") ?: "" else ""
                if (!PoiCategory.FUEL.matchesTile(cls, sub)) continue
                val g = f.geometry() as? Point ?: continue
                if (!bounds.contains(org.maplibre.android.geometry.LatLng(g.latitude(), g.longitude()))) continue
                val name = listOf("name", "name:latin", "name_en").firstNotNullOfOrNull { k ->
                    if (f.hasProperty(k)) f.getStringProperty(k)?.takeIf { it.isNotBlank() } else null
                } ?: "Stacja paliw"
                // Ta sama stacja bywa w kilku kafelkach naraz
                val key = "${(g.latitude() * 20000).toLong()}:${(g.longitude() * 20000).toLong()}"
                if (!seen.add(key)) continue
                out.add(FuelStation(name, GeoPoint(g.latitude(), g.longitude()), 0.0))
                if (out.size >= limit) return out
            }
        }
        return out
    }

    /**
     * Funkcja blokująca: miejsca z OpenStreetMap w promieniu kategorii, z pamięcią na 15 minut.
     * 1) Photon (komoot): szybki i dostępny (jak przy stacjach na trasie);
     * 2) gdy Photon zawiedzie albo nic nie znajdzie: Overpass (pełniejsze dane, ale serwery bywają niedostępne).
     * Błąd tylko wtedy, gdy nie odpowie żadne źródło; komunikat zawiera przyczynę każdego z nich.
     */
    suspend fun nearby(center: GeoPoint, category: PoiCategory): List<Place> {
        val key = "${category.name}-${(center.lat * 50).toInt()}-${(center.lon * 50).toInt()}"
        synchronized(cache) {
            cache[key]?.let { (t, list) -> if (System.currentTimeMillis() - t < 15 * 60_000L) return list }
        }
        var photonError: Exception? = null
        var list: List<Place>? = null
        try {
            list = dedupe(nearbyPhoton(center, category), center).take(25)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            photonError = e
        }
        if (list.isNullOrEmpty()) {
            try {
                val around = String.format(Locale.US, "(around:%d,%.6f,%.6f)", category.radiusM, center.lat, center.lon)
                val q = "[out:json][timeout:8];(" + category.filters.joinToString("") { "$it$around;" } + ");out center tags 60;"
                // Gdy Photon działał (tylko pusty wynik), Overpass dostaje krótszy czas: to już tylko uzupełnienie
                list = dedupe(parse(overpassFast(q, timeoutS = if (list == null) 10 else 6), category), center).take(25)
            } catch (e: Exception) {
                if (list == null) {
                    val photonText = "Photon: " + (photonError?.let { overpassShortError(it) } ?: "błąd")
                    throw IllegalStateException(photonText + "; " + (e.message ?: "Overpass: błąd"), e)
                }
            }
        }
        val result = list ?: emptyList()
        synchronized(cache) { cache[key] = System.currentTimeMillis() to result }
        return result
    }

    private val photonPoiClient = Net.base.newBuilder()
        .connectTimeout(6, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .callTimeout(12, TimeUnit.SECONDS)
        .build()

    /** Miejsca z Photona (reverse z filtrem osm_tag) w promieniu kategorii: nazwa, ulica, miasto. */
    private suspend fun nearbyPhoton(center: GeoPoint, category: PoiCategory): List<Place> {
        if (category.photonTags.isEmpty()) error("brak filtra")
        FuelSearch.photonThrottle()
        val b = "https://photon.komoot.io/reverse".toHttpUrl().newBuilder()
            .addQueryParameter("lon", String.format(Locale.US, "%.5f", center.lon))
            .addQueryParameter("lat", String.format(Locale.US, "%.5f", center.lat))
            .addQueryParameter("radius", (category.radiusM / 1000).coerceAtLeast(1).toString())
            .addQueryParameter("limit", "40")
        for (tag in category.photonTags) b.addQueryParameter("osm_tag", tag)
        val request = Request.Builder().url(b.build()).header("User-Agent", "MapZ/1.0 (prywatna aplikacja)").build()
        photonPoiClient.newCall(request).await().use { r ->
            if (!r.isSuccessful) error("kod ${r.code}")
            val features = JSONObject(r.body?.string() ?: "{}").optJSONArray("features") ?: error("pusta odpowiedź")
            val out = ArrayList<Place>()
            for (i in 0 until features.length()) {
                val f = features.getJSONObject(i)
                val c = f.optJSONObject("geometry")?.optJSONArray("coordinates") ?: continue
                if (c.length() < 2) continue
                val point = GeoPoint(c.getDouble(1), c.getDouble(0))
                if (Geo.distance(center, point) > category.radiusM * 1.1) continue
                val props = f.optJSONObject("properties") ?: JSONObject()
                val name = props.optString("name", "").trim().ifBlank { category.label }
                val street = listOf(props.optString("street", ""), props.optString("housenumber", ""))
                    .filter { it.isNotBlank() }.joinToString(" ")
                val city = props.optString("city", "").ifBlank { props.optString("locality", "") }
                val detail = listOf(street, city).filter { it.isNotBlank() }.joinToString(" · ")
                out.add(Place(name, detail, point, city))
            }
            return out
        }
    }

    /** Połączenie wyników: z OSM (pełniejsze dane) i z mapy, bez powtórzeń, od najbliższych. */
    fun merge(center: GeoPoint, online: List<Place>, local: List<Place>): List<Place> =
        dedupe(online + local, center).take(25)

    private fun dedupe(list: List<Place>, center: GeoPoint): List<Place> {
        val out = mutableListOf<Place>()
        for (p in list) {
            if (out.none { Geo.distance(it.point, p.point) < 40.0 }) out.add(p)
        }
        return out.sortedBy { Geo.distance(center, it.point) }
    }

    private fun parse(json: JSONObject, category: PoiCategory): List<Place> {
        val elements = json.optJSONArray("elements") ?: return emptyList()
        val result = mutableListOf<Place>()
        for (i in 0 until elements.length()) {
            val el = elements.getJSONObject(i)
            val tags = el.optJSONObject("tags") ?: JSONObject()
            val lat: Double
            val lon: Double
            if (el.has("lat")) {
                lat = el.getDouble("lat"); lon = el.getDouble("lon")
            } else {
                val c = el.optJSONObject("center") ?: continue
                lat = c.getDouble("lat"); lon = c.getDouble("lon")
            }
            val name = tags.optString("name").ifBlank { tags.optString("brand") }.ifBlank { category.label }
            val street = listOf(tags.optString("addr:street"), tags.optString("addr:housenumber"))
                .filter { it.isNotBlank() }.joinToString(" ")
            val city = tags.optString("addr:city")
            val hours = tags.optString("opening_hours")
            val detail = listOf(street, city, if (hours.isNotBlank()) "Godziny: $hours" else "")
                .filter { it.isNotBlank() }.joinToString(" · ")
            result.add(Place(name, detail, GeoPoint(lat, lon), city))
        }
        return result
    }
}

// =====================================================================
// 2. Profil wysokości trasy (Open-Meteo, bez klucza)
// =====================================================================

object ElevationService {

    /** Wysokość co pewien odcinek trasy, jako (odległość od startu, wysokość). Wołać z wątku IO. */
    suspend fun profile(route: RouteResult): List<Pair<Double, Double>> {
        val eng = NavigationEngine(route, computeCurves = false)
        if (eng.totalM < 50) return emptyList()
        val n = min(100, max(10, (eng.totalM / 150.0).toInt()))
        val pts = (0 until n).map { i ->
            val a = eng.totalM * i / (n - 1)
            a to eng.pointAlong(a)
        }
        val url = "https://api.open-meteo.com/v1/elevation".toHttpUrl().newBuilder()
            .addQueryParameter("latitude", pts.joinToString(",") { String.format(Locale.US, "%.5f", it.second.lat) })
            .addQueryParameter("longitude", pts.joinToString(",") { String.format(Locale.US, "%.5f", it.second.lon) })
            .build()
        val request = Request.Builder().url(url).header("User-Agent", "MapZ/1.0").build()
        featureClient.newCall(request).await().use { r ->
            if (!r.isSuccessful) return emptyList()
            val arr = JSONObject(r.body?.string() ?: "{}").optJSONArray("elevation") ?: return emptyList()
            return pts.indices.filter { it < arr.length() }.map { i -> pts[i].first to arr.optDouble(i, 0.0) }
        }
    }
}

/** Suma podjazdów i zjazdów (z pominięciem drobnych wahań poniżej 2 m). */
fun climbOf(profile: List<Pair<Double, Double>>): Pair<Double, Double> {
    var gain = 0.0
    var loss = 0.0
    var ref = profile.firstOrNull()?.second ?: return 0.0 to 0.0
    for ((_, h) in profile) {
        val d = h - ref
        if (d >= 2.0) { gain += d; ref = h } else if (d <= -2.0) { loss -= d; ref = h }
    }
    return gain to loss
}

// =====================================================================
// 3. Ocena krętości trasy (1–5)
// =====================================================================

data class Curviness(val score: Int, val percent: Int)

fun curvinessOf(r: RouteResult): Curviness {
    val e = NavigationEngine(r)
    if (e.totalM <= 0.0) return Curviness(1, 0)
    val curvyM = e.curves.sumOf { it.endAlongM - it.startAlongM }
    val pct = (curvyM / e.totalM * 100).toInt()
    val perKm = e.curves.size / (e.totalM / 1000.0)
    val raw = pct / 3.0 + perKm * 2.0
    val score = when {
        raw < 1.5 -> 1
        raw < 3.5 -> 2
        raw < 6.0 -> 3
        raw < 9.0 -> 4
        else -> 5
    }
    return Curviness(score, pct)
}

fun curvinessDots(score: Int): String = "●".repeat(score) + "○".repeat(5 - score)

// =====================================================================
// 4. Asystent pasów ruchu (dane OSM: turn:lanes)
// =====================================================================

data class Lane(val glyph: String, val valid: Boolean)

/**
 * Podpowiedź, którego pasa się trzymać („Jedź lewym pasem”, „Jedź pasem 2 z 4”, „Jedź pasami 2–3 z 4”).
 * Null, gdy żaden pas nie jest oznaczony albo wszystkie są właściwe (wtedy podpowiedź nic nie wnosi).
 */
fun laneHint(lanes: List<Lane>): String? {
    val idx = lanes.indices.filter { lanes[it].valid }
    if (idx.isEmpty() || idx.size == lanes.size) return null
    val n = lanes.size
    val first = idx.first()
    val last = idx.last()
    return when {
        idx.size == 1 && first == 0 -> "Jedź lewym pasem"
        idx.size == 1 && first == n - 1 -> "Jedź prawym pasem"
        idx.size == 1 -> "Jedź pasem ${first + 1} z $n"
        first == 0 && last == idx.size - 1 -> "Jedź lewymi pasami (1–${last + 1} z $n)"
        last == n - 1 && first == n - idx.size -> "Jedź prawymi pasami (${first + 1}–$n z $n)"
        else -> "Jedź pasami ${first + 1}–${last + 1} z $n"
    }
}

/** Podpowiedź do karty pasów: jak [laneHint], a gdy wszystkie pasy prowadzą w tę stronę, „Dowolny pas” (karta nie jest pusta). */
fun laneHintOrAny(lanes: List<Lane>): String? =
    laneHint(lanes) ?: if (lanes.isNotEmpty() && lanes.all { it.valid }) "Dowolny pas" else null

object LaneAssist {

    /**
     * Wołać z wątku IO. Pasy na drodze dojazdowej do manewru: [at] to punkt ok. 45 m przed manewrem,
     * [bearing] kierunek jazdy w tym miejscu. Zwraca null, gdy OSM nie ma danych o pasach.
     */
    suspend fun lanesFor(at: GeoPoint, bearing: Double, sign: Int, roundDir: Int = 0): List<Lane>? {
        val wanted = wantedFor(sign, roundDir) ?: return null
        val q = String.format(
            Locale.US,
            "[out:json][timeout:10];way(around:20,%.6f,%.6f)[highway][~\"^turn:lanes\"~\".\"];out tags geom;",
            at.lat, at.lon
        )
        val elements = overpassFast(q).optJSONArray("elements") ?: return null
        var bestDist = Double.MAX_VALUE
        var bestLanes: String? = null
        for (i in 0 until elements.length()) {
            val el = elements.getJSONObject(i)
            val tags = el.optJSONObject("tags") ?: continue
            // Pierścień ronda w promieniu zapytania ma własne turn:lanes (pasy na rondzie), które nie opisują dojazdu
            if (tags.optString("junction") in setOf("roundabout", "circular")) continue
            val geom = el.optJSONArray("geometry") ?: continue
            var d = Double.MAX_VALUE
            var segBearing = 0.0
            for (k in 0 until geom.length() - 1) {
                val a = geom.getJSONObject(k)
                val b = geom.getJSONObject(k + 1)
                val pa = GeoPoint(a.getDouble("lat"), a.getDouble("lon"))
                val pb = GeoPoint(b.getDouble("lat"), b.getDouble("lon"))
                val dd = distToSegment(at, pa, pb)
                if (dd < d) { d = dd; segBearing = Geo.bearing(pa, pb) }
            }
            if (d > 25.0) continue
            var diff = abs(segBearing - bearing) % 360.0
            if (diff > 180.0) diff = 360.0 - diff
            val oneway = tags.optString("oneway")
            val lanes = when {
                diff < 60.0 -> tags.optString("turn:lanes:forward").ifBlank {
                    if (oneway == "yes" || !tags.has("turn:lanes:backward")) tags.optString("turn:lanes") else ""
                }
                diff > 120.0 -> tags.optString("turn:lanes:backward").ifBlank {
                    if (oneway == "-1") tags.optString("turn:lanes") else ""
                }
                else -> ""
            }
            if (lanes.isBlank()) continue
            if (d < bestDist) { bestDist = d; bestLanes = lanes }
        }
        return lanesFromTags(bestLanes ?: return null, wanted)
    }

    /**
     * Które znaczniki pasów (OSM turn:lanes) prowadzą w kierunku manewru. Rondo ([Sign.ROUNDABOUT]) wymaga kierunku
     * zjazdu [roundDir] ([Roundabout.DIR_RIGHT] itd., z geometrii trasy); bez niego null, czyli bez pasów.
     */
    fun wantedFor(sign: Int, roundDir: Int = 0): Set<String>? = when (sign) {
        Sign.LEFT, Sign.SHARP_LEFT -> setOf("left", "sharp_left")
        Sign.SLIGHT_LEFT, Sign.KEEP_LEFT -> setOf("slight_left", "left")
        Sign.RIGHT, Sign.SHARP_RIGHT -> setOf("right", "sharp_right")
        Sign.SLIGHT_RIGHT, Sign.KEEP_RIGHT -> setOf("slight_right", "right")
        Sign.CONTINUE -> setOf("through", "none", "")
        Sign.ROUNDABOUT -> when (roundDir) {
            Roundabout.DIR_RIGHT -> setOf("right", "slight_right", "sharp_right")
            Roundabout.DIR_STRAIGHT -> setOf("through", "none", "")
            Roundabout.DIR_LEFT -> setOf("left", "slight_left", "sharp_left")
            else -> null
        }
        else -> null
    }

    /** Pasy z tekstu turn:lanes („right;through|through;left”), z zaznaczonymi pasami zgodnymi z [wanted]. Null, gdy dane nie pasują. */
    fun lanesFromTags(str: String, wanted: Set<String>): List<Lane>? {
        val parsed = str.split("|").map { lane -> lane.split(";").map { it.trim() } }
        if (parsed.size < 2) return null
        val result = parsed.map { tokens -> Lane(glyph(tokens), tokens.any { it in wanted }) }
        // Pokazujemy każde skrzyżowanie z oznaczonymi pasami (także gdy wszystkie pasy prowadzą w tę stronę);
        // bez żadnego pasującego pasa dane nie pasują do manewru, więc nic nie rysujemy
        return if (result.any { it.valid }) result else null
    }

    private fun glyph(tokens: List<String>): String = tokens.map {
        when (it) {
            "left", "sharp_left" -> "↰"
            "slight_left" -> "↖"
            "slight_right" -> "↗"
            "right", "sharp_right" -> "↱"
            "reverse" -> "↶"
            else -> "↑"
        }
    }.distinct().joinToString("")
}

// =====================================================================
// 5. Nagrane przejazdy: zapis i statystyki
// =====================================================================

data class RidePoint(val lat: Double, val lon: Double, val t: Long, val alt: Double?, val speedKmh: Double?)

data class Ride(val id: String, val name: String, val points: List<RidePoint>)

data class RideStats(
    val distanceM: Double,
    val totalMs: Long,
    val movingMs: Long,
    val avgKmh: Double,
    val maxKmh: Double,
    val gainM: Double,
    val lossM: Double,
    val profile: List<Pair<Double, Double>>   // (odległość od startu, wysokość)
)

fun Ride.stats(): RideStats {
    if (points.size < 2) return RideStats(0.0, 0, 0, 0.0, 0.0, 0.0, 0.0, emptyList())
    var dist = 0.0
    var moving = 0L
    var maxSeg = 0.0
    val profile = mutableListOf<Pair<Double, Double>>()
    points.first().alt?.let { profile.add(0.0 to it) }
    for (i in 1 until points.size) {
        val a = points[i - 1]
        val b = points[i]
        val d = Geo.distance(GeoPoint(a.lat, a.lon), GeoPoint(b.lat, b.lon))
        val dt = b.t - a.t
        dist += d
        if (dt > 0) {
            val v = d / (dt / 1000.0) * 3.6
            if (v > 3.0) moving += dt
            if (dt >= 1000 && v < 300.0) maxSeg = max(maxSeg, v)
        }
        b.alt?.let { profile.add(dist to it) }
    }
    val maxGps = points.mapNotNull { it.speedKmh }.filter { it < 300.0 }.maxOrNull()
    val maxKmh = maxGps ?: maxSeg
    val avg = if (moving > 0) dist / (moving / 1000.0) * 3.6 else 0.0
    val step = max(1, profile.size / 200)
    val thin = profile.filterIndexed { i, _ -> i % step == 0 }
    val (gain, loss) = climbOf(thin)
    return RideStats(dist, points.last().t - points.first().t, moving, avg, maxKmh, gain, loss, thin)
}

object RideStore {

    private fun dir(ctx: Context) = File(ctx.filesDir, "rides").apply { mkdirs() }

    fun save(ctx: Context, ride: Ride) {
        val pts = JSONArray()
        ride.points.forEach { p ->
            pts.put(JSONArray().put(p.lat).put(p.lon).put(p.t)
                .put(p.alt ?: JSONObject.NULL).put(p.speedKmh ?: JSONObject.NULL))
        }
        val json = JSONObject().put("id", ride.id).put("name", ride.name).put("points", pts)
        // W całości albo wcale: obcięty plik przejazdu byłby po cichu pomijany na liście
        writeTextAtomically(File(dir(ctx), "${ride.id}.json"), json.toString())
    }

    fun list(ctx: Context): List<Ride> =
        dir(ctx).listFiles { f -> f.name.endsWith(".json") }?.mapNotNull { f ->
            try { parse(JSONObject(f.readText())) } catch (e: Exception) { null }
        }?.sortedByDescending { it.points.firstOrNull()?.t ?: 0L } ?: emptyList()

    fun delete(ctx: Context, id: String) {
        File(dir(ctx), "$id.json").delete()
    }

    private fun parse(o: JSONObject): Ride {
        val arr = o.getJSONArray("points")
        val pts = (0 until arr.length()).map { i ->
            val p = arr.getJSONArray(i)
            RidePoint(
                lat = p.getDouble(0), lon = p.getDouble(1), t = p.getLong(2),
                alt = if (p.isNull(3)) null else p.getDouble(3),
                speedKmh = if (p.isNull(4)) null else p.getDouble(4)
            )
        }
        return Ride(o.getString("id"), o.optString("name", "Przejazd"), pts)
    }
}

/** Uproszczony kształt trasy (do miniatury): najwyżej [maxPoints] punktów. */
fun simplifyShape(points: List<GeoPoint>, maxPoints: Int = 120): List<GeoPoint> {
    if (points.size <= maxPoints) return points
    val step = points.size.toDouble() / maxPoints
    return (0 until maxPoints).map { points[(it * step).toInt()] } + points.last()
}