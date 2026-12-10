package com.MapZ.app

import okhttp3.FormBody
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale
import java.util.concurrent.TimeUnit

private val extrasClient = Net.base.newBuilder()
    .connectTimeout(15, TimeUnit.SECONDS)
    .readTimeout(40, TimeUnit.SECONDS)
    .build()

/** Punkty co około [stepM] metrów wzdłuż trasy (do zapytań o stacje i pogodę). */
fun samplePointsAlong(route: RouteResult, stepM: Double, max: Int): List<GeoPoint> {
    if (route.points.size < 2) return route.points
    val engine = NavigationEngine(route, computeCurves = false)   // zakręty niepotrzebne: oszczędza liczenie po całej trasie
    val total = engine.totalM
    val count = (total / stepM).toInt().coerceIn(1, max - 1)
    return (0..count).map { i -> engine.pointAlong(total * i / count) }
}

// =====================================================================
// Stacje paliw wzdłuż trasy (dane OpenStreetMap, serwer Overpass)
// =====================================================================

data class FuelStation(
    val name: String,
    val point: GeoPoint,
    val distanceFromStartM: Double
) {
    /** Marki, które w Holandii zwykle tankują taniej niż średnia (stacje bezobsługowe / niezależne). */
    val budgetBrand: Boolean
        get() = BUDGET_BRANDS.any { name.contains(it, ignoreCase = true) }

    companion object {
        private val BUDGET_BRANDS = listOf(
            "Tango", "TinQ", "Argos", "Fieten", "Kreuze", "Tamoil", "Supertank", "Haan", "Avia Xpress", "Gulf"
        )
    }
}

/** Komunikat dla użytkownika, gdy nie udało się pobrać stacji; z krótką przyczyną, żeby było wiadomo, co zawiodło. */
fun fuelErrorText(e: Exception): String {
    val cause = (e.message ?: "").replace('\n', ' ').trim().take(160)
    return if (cause.isEmpty()) "Serwery map chwilowo nie odpowiadają. Spróbuj ponownie za chwilę."
    else "Serwery map chwilowo nie odpowiadają ($cause). Spróbuj ponownie za chwilę."
}

object FuelSearch {

    /**
     * Funkcja blokująca: wywołuj tylko w tle. Stacje do ok. 700 m od trasy, na odcinku
     * od [fromM] przez [aheadM] metrów (w nawigacji: tylko droga przed Tobą, więc zapytanie jest lżejsze).
     * Wszystkie serwery są pytane naraz, liczy się pierwsza odpowiedź.
     */
    suspend fun alongRoute(route: RouteResult, fromM: Double = 0.0, aheadM: Double = 120_000.0): List<FuelStation> {
        if (route.points.size < 2) return emptyList()
        // Silnik bez wykrywania zakrętów: potrzebujemy tylko punktów i odległości (wcześniej liczył zakręty po całej trasie)
        val engine = NavigationEngine(route, computeCurves = false)
        val start = fromM.coerceIn(0.0, engine.totalM)
        val end = (start + aheadM).coerceAtMost(engine.totalM)
        return queryChunk(route, engine, start, end, timeoutS = 20)
    }

    /**
     * To samo co [alongRoute], ale odcinkami po ok. [chunkM] metrów (ok. 7 punktów zapytania), od najbliższego.
     * Po każdym odcinku woła [onPartial] z dotychczasową listą, więc pierwsze stacje widać po kilku sekundach.
     * Odcinek, który się nie uda (po jednej ponownej próbie), jest pomijany; po dwóch porażkach z rzędu
     * kończymy z tym, co mamy. Wyjątek dopiero wtedy, gdy nie udał się pierwszy odcinek.
     * [shouldStop] pozwala przerwać między odcinkami. Funkcja blokująca: tylko w tle.
     */
    suspend fun alongRouteProgressive(
        route: RouteResult,
        fromM: Double = 0.0,
        aheadM: Double = 80_000.0,
        chunkM: Double = 20_000.0,
        shouldStop: () -> Boolean = { false },
        onPartial: (List<FuelStation>) -> Unit
    ): List<FuelStation> {
        if (route.points.size < 2) return emptyList()
        val engine = NavigationEngine(route, computeCurves = false)
        val start0 = fromM.coerceIn(0.0, engine.totalM)
        val end0 = (start0 + aheadM).coerceAtMost(engine.totalM)
        val all = mutableListOf<FuelStation>()
        var okChunks = 0
        var failsInRow = 0
        var lastError: Exception? = null
        var s = start0
        while (s < end0 - 1.0 && !shouldStop()) {
            val e = (s + chunkM).coerceAtMost(end0)
            var part: List<FuelStation>? = null
            for (attempt in 0..2) {
                if (shouldStop()) break
                try {
                    part = queryChunk(route, engine, s, e, timeoutS = 12)
                    break
                } catch (ex: kotlinx.coroutines.CancellationException) {
                    throw ex
                } catch (ex: Exception) {
                    lastError = ex
                    if (attempt < 2) kotlinx.coroutines.delay(900L * (attempt + 1))   // krótka przerwa, bo serwer bywa chwilowo przeciążony
                }
            }
            if (part != null) {
                okChunks++
                failsInRow = 0
                // na styku odcinków ta sama stacja może wyjść dwa razy
                for (st in part) if (all.none { Geo.distance(it.point, st.point) < 60.0 }) all.add(st)
                all.sortBy { it.distanceFromStartM }
                onPartial(all.toList())
            } else {
                failsInRow++
                if (okChunks == 0 || failsInRow >= 2) break
            }
            s = e
        }
        if (okChunks == 0 && !shouldStop()) throw lastError ?: Exception("Brak odpowiedzi serwera")
        return all.toList()
    }

    /**
     * Jedno zapytanie o stacje na odcinku trasy od [start] do [end] (odległości od startu trasy).
     * Do Overpassa idzie najprostsze zapytanie: tylko stacje w prostokącie wokół odcinka (szybkie, bo korzysta z indeksu).
     * Które z nich leżą przy trasie (do 700 m), ustala aplikacja. Ciężkie zapytanie „w promieniu od linii trasy”
     * często przekraczało czas na serwerach Overpass.
     */
    private suspend fun queryChunkOverpass(route: RouteResult, engine: NavigationEngine, start: Double, end: Double, timeoutS: Int): List<FuelStation> {
        val poly = engine.segment(start, end)
        if (poly.size < 2) return emptyList()
        val bbox = String.format(Locale.US, "%.5f,%.5f,%.5f,%.5f",
            poly.minOf { it.lat } - 0.009, poly.minOf { it.lon } - 0.015,
            poly.maxOf { it.lat } + 0.009, poly.maxOf { it.lon } + 0.015)
        val query = "[out:json][timeout:$timeoutS];nw[\"amenity\"=\"fuel\"]($bbox);out center 300;"

        val json = overpassFast(query, timeoutS = timeoutS.toLong())
        val elements = json.optJSONArray("elements") ?: return emptyList()
        val list = mutableListOf<FuelStation>()
        for (i in 0 until elements.length()) {
            val e = elements.getJSONObject(i)
            val tags = e.optJSONObject("tags")
            val name = listOf(tags?.optString("brand", ""), tags?.optString("name", ""))
                .firstOrNull { !it.isNullOrBlank() } ?: "Stacja paliw"
            val p = if (e.has("lat")) GeoPoint(e.getDouble("lat"), e.getDouble("lon"))
            else e.optJSONObject("center")?.let { GeoPoint(it.getDouble("lat"), it.getDouble("lon")) } ?: continue
            if (distToPolylineM(p, poly) > 700.0) continue   // poza korytarzem przy trasie
            list.add(FuelStation(name, p, alongOf(route, engine, p)))
        }
        // Ta sama stacja może przyjść jako punkt i jako obszar: bez powtórzeń
        val unique = mutableListOf<FuelStation>()
        for (st in list.sortedBy { it.distanceFromStartM }) {
            if (unique.none { Geo.distance(it.point, st.point) < 60.0 }) unique.add(st)
        }
        return unique
    }

    // ------------------------------------------------------------------
    // Główne źródło stacji: Photon (komoot). Publiczne serwery Overpass bywają niedostępne (przeciążone lub
    // blokujące adresy IP), a Photon działa stabilnie i jest już używany przez wyszukiwarkę miejsc.
    // ------------------------------------------------------------------

    private val photonClient = Net.base.newBuilder()
        .connectTimeout(6, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .callTimeout(12, TimeUnit.SECONDS)
        .build()
    private var lastPhotonMs = 0L

    /** Odstęp między zapytaniami do publicznego Photona (jego właściciel prosi o ok. 1 zapytanie na sekundę). */
    internal suspend fun photonThrottle() {
        // Rezerwujemy najbliższy wolny termin pod blokadą, a czekamy już poza nią (bez blokowania wątku i innych zapytań)
        val wait = synchronized(this) {
            val now = System.currentTimeMillis()
            val slot = maxOf(now, lastPhotonMs + 1100L)
            lastPhotonMs = slot
            slot - now
        }
        if (wait > 0) kotlinx.coroutines.delay(wait)
    }

    /** Najbliższe stacje (amenity=fuel) wokół jednego punktu w promieniu [radiusKm]: nazwa i położenie. */
    private suspend fun photonFuelNear(p: GeoPoint, radiusKm: Int): List<Pair<String, GeoPoint>> {
        photonThrottle()
        val url = "https://photon.komoot.io/reverse".toHttpUrl().newBuilder()
            .addQueryParameter("lon", String.format(Locale.US, "%.5f", p.lon))
            .addQueryParameter("lat", String.format(Locale.US, "%.5f", p.lat))
            .addQueryParameter("radius", radiusKm.toString())
            .addQueryParameter("limit", "20")
            .addQueryParameter("osm_tag", "amenity:fuel")
            .build()
        val request = Request.Builder().url(url).header("User-Agent", "MapZ/1.0 (prywatna aplikacja)").build()
        photonClient.newCall(request).await().use { r ->
            if (!r.isSuccessful) error("kod ${r.code}")
            val features = JSONObject(r.body?.string() ?: "{}").optJSONArray("features") ?: return emptyList()
            val out = ArrayList<Pair<String, GeoPoint>>()
            for (i in 0 until features.length()) {
                val f = features.getJSONObject(i)
                val c = f.optJSONObject("geometry")?.optJSONArray("coordinates") ?: continue
                if (c.length() < 2) continue
                val name = f.optJSONObject("properties")?.optString("name", "")?.trim().orEmpty()
                out.add((if (name.isEmpty()) "Stacja paliw" else name) to GeoPoint(c.getDouble(1), c.getDouble(0)))
            }
            return out
        }
    }

    /**
     * Stacje na odcinku trasy z Photona: zapytania co ok. 5 km (promień 4 km), potem aplikacja zostawia tylko
     * stacje do 700 m od trasy. Błąd dopiero wtedy, gdy nie udało się żadne zapytanie.
     */
    private suspend fun queryChunkPhoton(route: RouteResult, engine: NavigationEngine, start: Double, end: Double): List<FuelStation> {
        val poly = engine.segment(start, end)
        if (poly.size < 2) return emptyList()
        val length = (end - start).coerceAtLeast(1.0)
        val blocks = Math.ceil(length / 5000.0).toInt().coerceIn(1, 8)
        val list = mutableListOf<FuelStation>()
        var fails = 0
        var lastError: Exception? = null
        for (k in 0 until blocks) {
            val centre = engine.pointAlong(start + length * (k + 0.5) / blocks)
            try {
                for ((name, p) in photonFuelNear(centre, 4)) {
                    if (distToPolylineM(p, poly) > 700.0) continue
                    list.add(FuelStation(name, p, alongOf(route, engine, p)))
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                fails++
                lastError = e
            }
        }
        if (fails == blocks) throw IllegalStateException("Photon: ${lastError?.message ?: "błąd"}", lastError)
        val unique = mutableListOf<FuelStation>()
        for (st in list.sortedBy { it.distanceFromStartM }) {
            if (unique.none { Geo.distance(it.point, st.point) < 60.0 }) unique.add(st)
        }
        return unique
    }

    /** Jedno zapytanie o stacje na odcinku: najpierw Photon, a gdy zawiedzie, Overpass (krótki limit czasu). */
    private suspend fun queryChunk(route: RouteResult, engine: NavigationEngine, start: Double, end: Double, timeoutS: Int): List<FuelStation> {
        var photonError: Exception? = null
        try {
            return queryChunkPhoton(route, engine, start, end)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            photonError = e
        }
        try {
            return queryChunkOverpass(route, engine, start, end, minOf(timeoutS, 6))
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            throw IllegalStateException("${photonError?.message}; ${e.message}")
        }
    }

    /** Odległość punktu od linii trasy w metrach (po wierzchołkach co ok. 15 m, błąd poniżej 10 m). */
    private fun distToPolylineM(p: GeoPoint, poly: List<GeoPoint>): Double {
        val kx = 111_320.0 * Math.cos(Math.toRadians(p.lat))
        val ky = 111_320.0
        var best = Double.MAX_VALUE
        var i = 0
        while (i < poly.size) {
            val dx = (poly[i].lon - p.lon) * kx
            val dy = (poly[i].lat - p.lat) * ky
            val d = dx * dx + dy * dy
            if (d < best) best = d
            i += 3
        }
        return Math.sqrt(best)
    }

    /** Gdzie na trasie leży punkt: najbliższy wierzchołek trasy (szybko i niezależnie od kolejności stacji). */
    private fun alongOf(route: RouteResult, engine: NavigationEngine, p: GeoPoint): Double {
        val kx = Math.cos(Math.toRadians(p.lat))
        var best = 0
        var bestD = Double.MAX_VALUE
        route.points.forEachIndexed { i, q ->
            val dx = (q.lon - p.lon) * kx
            val dy = q.lat - p.lat
            val d = dx * dx + dy * dy
            if (d < bestD) { bestD = d; best = i }
        }
        return engine.alongOfIndex(best)
    }
}

// =====================================================================
// Pogoda na trasie (darmowe Open-Meteo, bez klucza)
// =====================================================================

data class WeatherPoint(
    val label: String,
    val temperatureC: Int,
    val rainChance: Int,
    val windKmh: Int
)

object WeatherService {

    /** Pogoda na starcie, w połowie i na mecie, o godzinie, kiedy tam będziesz. Wołać z wątku IO. */
    suspend fun alongRoute(route: RouteResult): List<WeatherPoint> {
        if (route.points.size < 2) return emptyList()
        val engine = NavigationEngine(route)
        val places = listOf(
            Triple("Start", engine.pointAlong(0.0), 0L),
            Triple("Połowa", engine.pointAlong(engine.totalM / 2), route.timeMs / 2),
            Triple("Cel", engine.pointAlong(engine.totalM), route.timeMs)
        )

        val url = "https://api.open-meteo.com/v1/forecast".toHttpUrl().newBuilder()
            .addQueryParameter("latitude", places.joinToString(",") { String.format(Locale.US, "%.4f", it.second.lat) })
            .addQueryParameter("longitude", places.joinToString(",") { String.format(Locale.US, "%.4f", it.second.lon) })
            .addQueryParameter("hourly", "temperature_2m,precipitation_probability,wind_speed_10m")
            .addQueryParameter("forecast_days", "2")
            .addQueryParameter("timezone", "Europe/Amsterdam")
            .build()

        val request = Request.Builder().url(url).header("User-Agent", "MotoNav/1.0").build()
        extrasClient.newCall(request).await().use { response ->
            if (!response.isSuccessful) error("Pogoda niedostępna (kod ${response.code})")
            val body = response.body?.string() ?: return emptyList()
            // Przy kilku miejscach Open-Meteo zwraca listę, przy jednym pojedynczy obiekt
            val results: List<JSONObject> = if (body.trimStart().startsWith("[")) {
                val arr = org.json.JSONArray(body)
                (0 until arr.length()).map { arr.getJSONObject(it) }
            } else listOf(JSONObject(body))

            val zone = ZoneId.of("Europe/Amsterdam")
            val fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:00")
            return places.mapIndexedNotNull { i, (label, _, offsetMs) ->
                val hourly = results.getOrNull(i)?.optJSONObject("hourly") ?: return@mapIndexedNotNull null
                val target = LocalDateTime.now(zone).plus(offsetMs, ChronoUnit.MILLIS).format(fmt)
                val times = hourly.getJSONArray("time")
                var idx = -1
                for (t in 0 until times.length()) {
                    if (times.getString(t) == target) { idx = t; break }
                }
                // Brak tej godziny w prognozie: pomijamy punkt zamiast pokazywać pogodę z początku doby
                if (idx < 0) return@mapIndexedNotNull null
                WeatherPoint(
                    label = label,
                    temperatureC = hourly.getJSONArray("temperature_2m").optDouble(idx, 0.0).toInt(),
                    rainChance = hourly.getJSONArray("precipitation_probability").optInt(idx, 0),
                    windKmh = hourly.getJSONArray("wind_speed_10m").optDouble(idx, 0.0).toInt()
                )
            }
        }
    }

    /** Czy tu i teraz pada (bieżący opad z Open-Meteo, min. 0,2 mm/h). Wołać z wątku IO; błąd sieci = wyjątek. */
    suspend fun isRaining(lat: Double, lon: Double): Boolean {
        val url = "https://api.open-meteo.com/v1/forecast".toHttpUrl().newBuilder()
            .addQueryParameter("latitude", String.format(Locale.US, "%.3f", lat))
            .addQueryParameter("longitude", String.format(Locale.US, "%.3f", lon))
            .addQueryParameter("current", "precipitation")
            .build()
        val request = Request.Builder().url(url).header("User-Agent", "MotoNav/1.0").build()
        extrasClient.newCall(request).await().use { response ->
            if (!response.isSuccessful) error("Pogoda niedostępna (kod ${response.code})")
            val cur = JSONObject(response.body?.string() ?: return false).optJSONObject("current") ?: return false
            return cur.optDouble("precipitation", 0.0) >= 0.2
        }
    }

    fun icon(rainChance: Int): androidx.compose.ui.graphics.vector.ImageVector = when {
        rainChance >= 60 -> AppIcon.Rain
        rainChance >= 30 -> AppIcon.Cloud
        else -> AppIcon.Sun
    }
}

// =====================================================================
// Fotoradary i odcinkowe pomiary prędkości (dane OpenStreetMap)
// =====================================================================

enum class CameraKind { FIXED, SECTION_START, SECTION_END }

data class SpeedCamera(
    val point: GeoPoint,
    val kind: CameraKind,
    val maxSpeed: Int?,
    val alongM: Double
)

object CameraSearch {

    private const val CHUNK_M = 40_000.0                   // długość odcinka trasy w jednym zapytaniu
    private const val MAX_CHUNKS = 12                      // do ok. 480 km trasy
    private const val MAX_ELEMENTS = 60_000                // limit zapisanych punktów
    private const val MAX_BOXES = 300                      // limit zapisanych obszarów
    private const val MAX_AGE_MS = 90L * 24 * 3600 * 1000  // zapisane dane ważne 90 dni

    /** Prostokąt na mapie (szerokość/długość geograficzna). */
    private data class Box(val s: Double, val w: Double, val n: Double, val e: Double) {
        fun has(lat: Double, lon: Double) = lat in s..n && lon in w..e
        fun has(o: Box) = o.s >= s && o.n <= n && o.w >= w && o.e <= e
    }

    /** Zapisane odpowiedzi Overpassa: punkty (po „type:id”) i obszary, które już sprawdzono (z datą). */
    private class Cache {
        val elements = LinkedHashMap<String, JSONObject>()
        val boxes = ArrayList<Pair<Box, Long>>()
    }

    private val lock = Any()
    private var mem: Cache? = null

    /**
     * Funkcja blokująca. Fotoradary do 100 m od trasy i początki/końce odcinkowych pomiarów.
     *
     * Trasa idzie do Overpassa odcinkami po 40 km, każdy jako proste zapytanie o prostokąt (szybkie, bo korzysta
     * z indeksu); które fotoradary leżą przy trasie, ustala aplikacja. Ciężkie zapytanie „w promieniu od 80 punktów”
     * często przekraczało czas na serwerach. Udane odpowiedzi trafiają do [cacheFile]: gdy serwery nie odpowiadają,
     * a odcinek leży w już sprawdzonym obszarze, używamy zapisanych danych. Błąd dopiero, gdy nie ma ani odpowiedzi,
     * ani zapisanych danych dla żadnego odcinka.
     */
    suspend fun alongRoute(route: RouteResult, cacheFile: File? = null): List<SpeedCamera> =
        search(route, cacheFile).cameras

    /** Wynik wyszukiwania: [complete] = każdy odcinek trasy pobrany na żywo (nie z pamięci i nie częściowo). */
    class Result(val cameras: List<SpeedCamera>, val complete: Boolean)

    /** To samo co [alongRoute], ale z informacją, czy wynik jest kompletny (do ponawiania w tle). */
    suspend fun search(route: RouteResult, cacheFile: File? = null): Result {
        // 1. Własny serwer: jeden plik z całym obszarem, bez zależności od publicznych serwerów Overpass
        serverDump(cacheFile?.parentFile, allowStale = false)?.let { return Result(parse(forRoute(it, route), route), true) }
        // 2. Publiczny Overpass; gdy zawiedzie, ostatnia pobrana kopia z własnego serwera (nawet starsza)
        return try {
            searchOverpass(route, cacheFile)
        } catch (e: Exception) {
            val old = serverDump(cacheFile?.parentFile, allowStale = true) ?: throw e
            Result(parse(forRoute(old, route), route), false)
        }
    }

    // ------------------------------------------------------------------
    // Plik z własnego serwera (CAMERAS_URL): pobierany raz na 12 h, zapisany w pamięci aplikacji
    // ------------------------------------------------------------------

    private const val DUMP_FRESH_MS = 12L * 3600 * 1000
    private var dumpMem: Pair<Long, JSONArray>? = null   // czas pobrania + elementy

    /** Elementy z pliku serwera. allowStale = true: także zapis starszy niż 12 h (gdy serwer nie odpowiada). */
    private suspend fun serverDump(dir: File?, allowStale: Boolean): JSONArray? {
        val file = dir?.let { File(it, "cameras_server.json") }
        val now = System.currentTimeMillis()
        synchronized(lock) {
            val m = dumpMem
            if (m != null && (allowStale || now - m.first < DUMP_FRESH_MS)) return m.second
        }
        if (!allowStale) {
            try {
                val request = Request.Builder().url(CAMERAS_URL).header("User-Agent", "MapZ/1.0").build()
                val client = Net.base.newBuilder().callTimeout(40, java.util.concurrent.TimeUnit.SECONDS).build()
                client.newCall(request).await().use { r ->
                    if (!r.isSuccessful) throw java.io.IOException("HTTP ${r.code}")
                    val text = r.body?.string() ?: throw java.io.IOException("pusta odpowiedź")
                    val els = JSONObject(text).getJSONArray("elements")
                    if (els.length() >= 50) {
                        try { file?.writeText(text) } catch (_: Exception) { }
                        synchronized(lock) { dumpMem = now to els }
                        return els
                    }
                }
            } catch (_: Exception) {
                // serwer niedostępny: spróbujemy zapisu z telefonu
            }
        }
        val saved = try {
            if (file != null && file.exists() && (allowStale || now - file.lastModified() < DUMP_FRESH_MS))
                JSONObject(file.readText()).getJSONArray("elements").takeIf { it.length() >= 50 }
            else null
        } catch (_: Exception) { null }
        if (saved != null && file != null) synchronized(lock) { dumpMem = file.lastModified() to saved }
        return saved
    }

    /** Z całego pliku tylko to, co leży przy trasie: punkty w jej prostokącie i punkty odcinkowych pomiarów z tego obszaru. */
    private fun forRoute(all: JSONArray, route: RouteResult): JSONObject {
        val pts = route.points
        val s = pts.minOf { it.lat } - 0.003; val n = pts.maxOf { it.lat } + 0.003
        val w = pts.minOf { it.lon } - 0.005; val e = pts.maxOf { it.lon } + 0.005
        fun inBox(o: JSONObject) = o.has("lat") && o.getDouble("lat") in s..n && o.getDouble("lon") in w..e
        val byId = HashMap<Long, JSONObject>()
        for (i in 0 until all.length()) {
            val o = all.getJSONObject(i)
            if (o.optString("type") == "node") byId[o.getLong("id")] = o
        }
        val out = JSONArray()
        val keep = HashSet<Long>()
        for (i in 0 until all.length()) {
            val o = all.getJSONObject(i)
            when (o.optString("type")) {
                "node" -> if (inBox(o)) keep.add(o.getLong("id"))
                "relation" -> {
                    val members = o.optJSONArray("members") ?: continue
                    val refs = (0 until members.length()).map { members.getJSONObject(it) }
                        .filter { it.optString("type") == "node" }.map { it.getLong("ref") }
                    if (refs.any { id -> byId[id]?.let(::inBox) == true }) {
                        keep.addAll(refs)
                        out.put(o)
                    }
                }
            }
        }
        for (id in keep) byId[id]?.let { out.put(it) }
        return JSONObject().put("elements", out)
    }

    private suspend fun searchOverpass(route: RouteResult, cacheFile: File?): Result {
        val engine = NavigationEngine(route, computeCurves = false)
        val total = engine.totalM
        val count = Math.ceil(total / CHUNK_M).toInt().coerceIn(1, MAX_CHUNKS)
        val run = LinkedHashMap<String, JSONObject>()   // punkty potrzebne dla tej trasy
        var fetched = 0
        var fromCache = 0
        var lastError: Exception? = null
        var chunks = 0

        for (i in 0 until count) {
            val start = i * CHUNK_M
            val poly = engine.segment(start, minOf(total, start + CHUNK_M))
            if (poly.size < 2) continue
            chunks++
            val box = Box(
                poly.minOf { it.lat } - 0.003, poly.minOf { it.lon } - 0.005,
                poly.maxOf { it.lat } + 0.003, poly.maxOf { it.lon } + 0.005
            )
            try {
                // Wszystkie serwery Overpass naraz: pierwsza poprawna odpowiedź wygrywa,
                // a błąd zawiera stan każdego serwera, np. „de: 502, kumi: timeout”.
                val els = overpassFast(buildQuery(box, 20), timeoutS = 20).optJSONArray("elements") ?: JSONArray()
                for (k in 0 until els.length()) {
                    val e = els.getJSONObject(k)
                    run[key(e)] = e
                }
                if (cacheFile != null) synchronized(lock) { remember(cacheFile, box, els) }
                fetched++
            } catch (e: Exception) {
                lastError = e
                if (cacheFile != null) {
                    val saved = synchronized(lock) { recall(cacheFile, box) }
                    if (saved != null) {
                        saved.forEach { run[key(it)] = it }
                        fromCache++
                    }
                }
            }
        }
        if (chunks == 0) return Result(emptyList(), true)
        if (fetched + fromCache == 0) throw lastError ?: IllegalStateException("Brak odpowiedzi serwera")
        val cams = parse(JSONObject().put("elements", JSONArray(run.values.toList())), route)
        return Result(cams, fetched == chunks)
    }

    private fun buildQuery(b: Box, timeoutS: Int): String {
        val bbox = String.format(Locale.US, "%.5f,%.5f,%.5f,%.5f", b.s, b.w, b.n, b.e)
        return "[out:json][timeout:$timeoutS];" +
                "node[\"highway\"=\"speed_camera\"]($bbox);out body;" +
                "relation[\"enforcement\"=\"average_speed\"]($bbox);out body;>;out skel qt;"
    }

    private fun key(e: JSONObject) = e.optString("type") + ":" + e.optLong("id")

    // ------------------------------------------------------------------
    // Zapis na telefonie (plik JSON w pamięci aplikacji). Błąd zapisu nie przeszkadza w nawigacji.
    // Wywoływane tylko w synchronized(lock).
    // ------------------------------------------------------------------

    private fun cache(file: File): Cache = mem ?: load(file).also { mem = it }

    /** Zapamiętuje udaną odpowiedź dla prostokąta; stare punkty z jego wnętrza są zastępowane (usunięty radar nie zostaje). */
    private fun remember(file: File, box: Box, els: JSONArray) {
        val c = cache(file)
        c.elements.values.removeAll {
            it.optString("type") == "node" && it.has("lat") && box.has(it.getDouble("lat"), it.getDouble("lon"))
        }
        for (i in 0 until els.length()) {
            val e = els.getJSONObject(i)
            val old = c.elements[key(e)]
            if (old == null || e.has("tags") || !old.has("tags")) c.elements[key(e)] = e
        }
        c.boxes.removeAll { box.has(it.first) }
        c.boxes.add(box to System.currentTimeMillis())
        while (c.boxes.size > MAX_BOXES) c.boxes.removeAt(0)
        while (c.elements.size > MAX_ELEMENTS) c.elements.remove(c.elements.keys.first())
        save(file, c)
    }

    /** Zapisane punkty dla prostokąta albo null, gdy tego obszaru nie sprawdzono (lub dane są za stare). */
    private fun recall(file: File, box: Box): List<JSONObject>? {
        val c = cache(file)
        val now = System.currentTimeMillis()
        if (c.boxes.none { it.first.has(box) && now - it.second < MAX_AGE_MS }) return null
        return c.elements.values.filter {
            it.optString("type") == "relation" ||
                    (it.has("lat") && box.has(it.getDouble("lat"), it.getDouble("lon")))
        }
    }

    private fun load(file: File): Cache {
        val c = Cache()
        try {
            if (!file.exists()) return c
            val o = JSONObject(file.readText())
            val cov = o.optJSONArray("cov")
            if (cov != null) for (i in 0 until cov.length()) {
                val a = cov.getJSONArray(i)
                c.boxes.add(Box(a.getDouble(0), a.getDouble(1), a.getDouble(2), a.getDouble(3)) to a.getLong(4))
            }
            val el = o.optJSONArray("el")
            if (el != null) for (i in 0 until el.length()) {
                val e = el.getJSONObject(i)
                c.elements[key(e)] = e
            }
        } catch (e: Exception) {
            return Cache()   // uszkodzony plik: zaczynamy od zera
        }
        return c
    }

    private fun save(file: File, c: Cache) {
        try {
            val cov = JSONArray()
            for ((b, t) in c.boxes) cov.put(JSONArray(listOf<Any>(b.s, b.w, b.n, b.e, t)))
            val o = JSONObject().put("v", 1).put("cov", cov).put("el", JSONArray(c.elements.values.toList()))
            val tmp = File(file.parentFile, file.name + ".tmp")
            tmp.writeText(o.toString())
            if (!tmp.renameTo(file)) {
                file.delete()
                tmp.renameTo(file)
            }
        } catch (e: Exception) {
            // brak zapisu: dane tylko z tej sesji
        }
    }

    private fun parse(json: JSONObject, route: RouteResult): List<SpeedCamera> {
        val elements = json.optJSONArray("elements") ?: return emptyList()
        val measure = NavigationEngine(route)
        val nodes = mutableMapOf<Long, GeoPoint>()
        val result = mutableListOf<SpeedCamera>()

        // Najpierw wszystkie punkty (potrzebne do odcinkowych pomiarów)
        for (i in 0 until elements.length()) {
            val e = elements.getJSONObject(i)
            if (e.optString("type") == "node" && e.has("lat")) {
                nodes[e.getLong("id")] = GeoPoint(e.getDouble("lat"), e.getDouble("lon"))
            }
        }

        fun along(p: GeoPoint): Double? {
            val pr = measure.update(p)
            return if (pr.distanceToRouteM > 100) null else measure.totalM - pr.remainingM
        }

        for (i in 0 until elements.length()) {
            val e = elements.getJSONObject(i)
            val tags = e.optJSONObject("tags")
            when {
                e.optString("type") == "node" && tags?.optString("highway") == "speed_camera" -> {
                    val p = GeoPoint(e.getDouble("lat"), e.getDouble("lon"))
                    val a = along(p) ?: continue
                    val dirTag = tags?.optString("direction")?.ifBlank { null } ?: tags?.optString("camera:direction")
                    if (!CameraGeometry.onMyCarriageway(route.points, p, CameraGeometry.compassToDegrees(dirTag))) continue
                    result.add(SpeedCamera(p, CameraKind.FIXED, tags?.optString("maxspeed")?.toIntOrNull(), a))
                }
                e.optString("type") == "relation" -> {
                    val speed = tags?.optString("maxspeed")?.toIntOrNull()
                    val members = e.optJSONArray("members") ?: continue
                    for (m in 0 until members.length()) {
                        val mem = members.getJSONObject(m)
                        val role = mem.optString("role")
                        if (mem.optString("type") != "node" || (role != "from" && role != "to")) continue
                        val p = nodes[mem.getLong("ref")] ?: continue
                        val a = along(p) ?: continue
                        if (!CameraGeometry.onMyCarriageway(route.points, p, null)) continue
                        result.add(
                            SpeedCamera(p, if (role == "from") CameraKind.SECTION_START else CameraKind.SECTION_END, speed, a)
                        )
                    }
                }
            }
        }
        return result.sortedBy { it.alongM }
    }

}


// =====================================================================
// Korki i utrudnienia (TomTom, darmowy klucz)
// =====================================================================

data class TrafficIncident(
    val point: GeoPoint,
    val category: Int,          // rodzaj według TomToma (6 = korek, 1 = wypadek, 8 = zamknięta droga…)
    val description: String,
    val delaySec: Int,
    val lengthM: Int,
    val alongM: Double
) {
    val closure: Boolean get() = category == 8
    val jam: Boolean get() = category == 6

    val title: String
        get() = when (category) {
            1 -> "Wypadek"
            2 -> "Mgła"
            3 -> "Niebezpieczne warunki"
            4 -> "Ulewa"
            5 -> "Gołoledź"
            6 -> "Korek"
            7 -> "Zwężenie / zamknięty pas"
            8 -> "Droga zamknięta"
            9 -> "Roboty drogowe"
            10 -> "Silny wiatr"
            11 -> "Zalanie drogi"
            14 -> "Zepsuty pojazd"
            20 -> "Przeszkoda na drodze"
            else -> "Utrudnienie"
        }

    val icon: String
        get() = when (category) {
            1 -> "💥"; 6 -> "🚗"; 8 -> "⛔"; 9 -> "🚧"; 7 -> "🚧"; 14 -> "⚠"; 5 -> "❄"; 2 -> "🌫"; 10 -> "💨"; 11 -> "🌊"
            else -> "⚠"
        }
}

object TrafficService {

    /**
     * Kafelki z utrudnieniami (pomarańcz i czerwień) do nałożenia na mapę. Styl „relative-delay” pomija płynny ruch,
     * więc zielone linie nie pokrywają prawie każdej drogi i nie udają trasy.
     */
    fun flowTileUrl(key: String) =
        "https://api.tomtom.com/traffic/map/4/tile/flow/relative-delay/{z}/{x}/{y}.png?key=$key&tileSize=256"

    /** Utrudnienia leżące na trasie (w jej kierunku). Wołać z wątku IO. */
    suspend fun incidentsAlongRoute(route: RouteResult, key: String): List<TrafficIncident> {
        if (key.isBlank() || route.points.size < 2) return emptyList()
        val samples = samplePointsAlong(route, stepM = 2000.0, max = 400)

        // TomTom przyjmuje obszar do ok. 10 000 km², więc dzielimy trasę na kratki ok. 50 × 50 km
        val cells = samples.map { Pair((it.lat / 0.45).toInt(), (it.lon / 0.7).toInt()) }.distinct()
        val measure = NavigationEngine(route)
        val result = mutableListOf<TrafficIncident>()
        val seen = mutableSetOf<String>()

        for ((cy, cx) in cells.take(12)) {
            val minLat = cy * 0.45 - 0.05
            val minLon = cx * 0.7 - 0.05
            val bbox = String.format(Locale.US, "%.4f,%.4f,%.4f,%.4f", minLon, minLat, minLon + 0.8, minLat + 0.55)
            val url = "https://api.tomtom.com/traffic/services/5/incidentDetails".toHttpUrl().newBuilder()
                .addQueryParameter("key", key)
                .addQueryParameter("bbox", bbox)
                .addQueryParameter(
                    "fields",
                    "{incidents{type,geometry{type,coordinates},properties{id,iconCategory,magnitudeOfDelay,events{description},delay,length}}}"
                )
                .addQueryParameter("language", "pl-PL")
                .addQueryParameter("timeValidityFilter", "present")
                .build()
            val request = Request.Builder().url(url).header("User-Agent", "MotoNav/1.0").build()
            extrasClient.newCall(request).await().use { response ->
                if (response.code == 403 || response.code == 401) error("Nieprawidłowy klucz TomTom")
                if (!response.isSuccessful) return@use
                val incidents = JSONObject(response.body?.string() ?: "{}").optJSONArray("incidents") ?: return@use
                for (i in 0 until incidents.length()) {
                    val inc = incidents.getJSONObject(i)
                    val props = inc.optJSONObject("properties") ?: continue
                    val id = props.optString("id", "")
                    if (id.isNotBlank() && !seen.add(id)) continue
                    val geom = inc.optJSONObject("geometry") ?: continue
                    val coords = geom.optJSONArray("coordinates") ?: continue
                    val pts = if (geom.optString("type") == "Point") {
                        listOf(GeoPoint(coords.getDouble(1), coords.getDouble(0)))
                    } else {
                        (0 until coords.length()).map {
                            val c = coords.getJSONArray(it)
                            GeoPoint(c.getDouble(1), c.getDouble(0))
                        }
                    }
                    if (pts.isEmpty()) continue
                    val start = pts.first()

                    // Czy leży na trasie?
                    val pr = measure.update(start)
                    if (pr.distanceToRouteM > 60) continue
                    val along = measure.totalM - pr.remainingM

                    // Zamknięcie, zwężenie i roboty muszą leżeć NA naszej trasie. Boczna droga lub zjazd obok autostrady
                    // (kilkanaście metrów dalej) nas nie dotyczy i nie ostrzegamy o niej.
                    val cat = props.optInt("iconCategory", 0)
                    if ((cat == 7 || cat == 8 || cat == 9) && !geometryOnRoute(route, pts)) continue

                    // Czy w naszym kierunku? (korek po drugiej stronie autostrady nas nie dotyczy)
                    if (pts.size >= 2) {
                        val incBearing = Geo.bearing(pts[0], pts[minOf(3, pts.size - 1)])
                        val routeBearing = measure.bearingAlong(along)
                        var diff = kotlin.math.abs(incBearing - routeBearing) % 360
                        if (diff > 180) diff = 360 - diff
                        if (diff > 100) continue
                    }

                    val desc = props.optJSONArray("events")?.optJSONObject(0)?.optString("description", "") ?: ""
                    result.add(
                        TrafficIncident(
                            point = start,
                            category = props.optInt("iconCategory", 0),
                            description = desc,
                            delaySec = props.optInt("delay", 0),
                            lengthM = props.optDouble("length", 0.0).toInt(),
                            alongM = along
                        )
                    )
                }
            }
        }
        return result.sortedBy { it.alongM }
    }
}


/**
 * Czy geometria utrudnienia biegnie po naszej trasie: co najmniej 60% próbek (do 12 punktów)
 * leży nie dalej niż [maxDistM] od linii trasy.
 */
private fun geometryOnRoute(route: RouteResult, pts: List<GeoPoint>, maxDistM: Double = 20.0): Boolean {
    val rp = route.points
    if (pts.isEmpty() || rp.size < 2) return false
    val samples = if (pts.size <= 12) pts else List(12) { pts[it * (pts.size - 1) / 11] }
    var near = 0
    for (p in samples) {
        val kx = 111_320.0 * kotlin.math.cos(Math.toRadians(p.lat))
        val ky = 111_320.0
        var best = Double.MAX_VALUE
        for (i in 0 until rp.size - 1) {
            val a = rp[i]; val b = rp[i + 1]
            // szybkie odrzucenie odcinków daleko od punktu (ok. 300 m)
            if ((a.lat < p.lat - 0.003 && b.lat < p.lat - 0.003) || (a.lat > p.lat + 0.003 && b.lat > p.lat + 0.003)) continue
            if ((a.lon < p.lon - 0.005 && b.lon < p.lon - 0.005) || (a.lon > p.lon + 0.005 && b.lon > p.lon + 0.005)) continue
            val ax = (a.lon - p.lon) * kx; val ay = (a.lat - p.lat) * ky
            val bx = (b.lon - p.lon) * kx; val by = (b.lat - p.lat) * ky
            val dx = bx - ax; val dy = by - ay
            val len2 = dx * dx + dy * dy
            val t = if (len2 == 0.0) 0.0 else (-(ax * dx + ay * dy) / len2).coerceIn(0.0, 1.0)
            val cx = ax + t * dx; val cy = ay + t * dy
            val d = kotlin.math.sqrt(cx * cx + cy * cy)
            if (d < best) best = d
        }
        if (best <= maxDistM) near++
    }
    return near >= kotlin.math.ceil(samples.size * 0.6).toInt()
}

/** Krótkie podsumowanie trasy: liczba ostrych zakrętów i udział krętych odcinków. */
fun curveSummaryShort(r: RouteResult): String {
    val e = NavigationEngine(r)
    val n = e.curves.size
    val curvyM = e.curves.sumOf { it.endAlongM - it.startAlongM }
    val pct = if (e.totalM > 0) (curvyM / e.totalM * 100).toInt() else 0
    return curveSummaryText(n, pct)
}

/** Tekst o krętości: bez zer, gdy trasa była prosta (karta „Dojechano” nie pokazuje pustych statystyk). */
fun curveSummaryText(curves: Int, curvyPercent: Int): String =
    if (curves == 0 && curvyPercent == 0) "Prosta, spokojna trasa: bez ostrych zakrętów" else "$curves zakr. · $curvyPercent% krętej"