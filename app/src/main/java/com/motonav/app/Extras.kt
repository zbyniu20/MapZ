package com.motonav.app

import okhttp3.FormBody
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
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

object FuelSearch {

    /**
     * Funkcja blokująca: wywołuj tylko w tle. Stacje do ok. 700 m od trasy, na odcinku
     * od [fromM] przez [aheadM] metrów (w nawigacji: tylko droga przed Tobą, więc zapytanie jest lżejsze).
     * Wszystkie serwery są pytane naraz, liczy się pierwsza odpowiedź.
     */
    fun alongRoute(route: RouteResult, fromM: Double = 0.0, aheadM: Double = 120_000.0): List<FuelStation> {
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
    fun alongRouteProgressive(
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
            for (attempt in 0..1) {
                if (shouldStop()) break
                try {
                    part = queryChunk(route, engine, s, e, timeoutS = 12)
                    break
                } catch (ex: Exception) {
                    lastError = ex
                    if (attempt == 0) Thread.sleep(500)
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

    /** Jedno zapytanie o stacje na odcinku trasy od [start] do [end] (odległości od startu trasy). */
    private fun queryChunk(route: RouteResult, engine: NavigationEngine, start: Double, end: Double, timeoutS: Int): List<FuelStation> {
        val length = (end - start).coerceAtLeast(1.0)
        // Punkt co 3 km (najwyżej 34) i promień 650 m: lżejsze zapytanie, a stacje przy trasie nadal są znajdowane
        val count = (length / 3000.0).toInt().coerceIn(1, 34)
        val samples = (0..count).map { k -> engine.pointAlong(start + length * k / count) }
        val coords = samples.joinToString(",") { String.format(Locale.US, "%.5f,%.5f", it.lat, it.lon) }
        val query = "[out:json][timeout:$timeoutS];nw[\"amenity\"=\"fuel\"](around:650,$coords);out center 80;"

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
            list.add(FuelStation(name, p, alongOf(route, engine, p)))
        }
        // Ta sama stacja może przyjść jako punkt i jako obszar: bez powtórzeń
        val unique = mutableListOf<FuelStation>()
        for (st in list.sortedBy { it.distanceFromStartM }) {
            if (unique.none { Geo.distance(it.point, st.point) < 60.0 }) unique.add(st)
        }
        return unique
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

    /** Pogoda na starcie, w połowie i na mecie, o godzinie, kiedy tam będziesz. Funkcja blokująca. */
    fun alongRoute(route: RouteResult): List<WeatherPoint> {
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
        extrasClient.newCall(request).execute().use { response ->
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
                var idx = 0
                for (t in 0 until times.length()) {
                    if (times.getString(t) == target) { idx = t; break }
                }
                WeatherPoint(
                    label = label,
                    temperatureC = hourly.getJSONArray("temperature_2m").optDouble(idx, 0.0).toInt(),
                    rainChance = hourly.getJSONArray("precipitation_probability").optInt(idx, 0),
                    windKmh = hourly.getJSONArray("wind_speed_10m").optDouble(idx, 0.0).toInt()
                )
            }
        }
    }

    fun icon(rainChance: Int): String = when {
        rainChance >= 60 -> "🌧"
        rainChance >= 30 -> "🌦"
        else -> "☀"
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

    private val OVERPASS_URLS = listOf(
        "https://overpass-api.de/api/interpreter",
        "https://overpass.kumi.systems/api/interpreter",
        "https://overpass.private.coffee/api/interpreter"
    )

    /** Funkcja blokująca. Fotoradary do 50 m od trasy i początki/końce odcinkowych pomiarów. */
    fun alongRoute(route: RouteResult): List<SpeedCamera> {
        val samples = samplePointsAlong(route, stepM = 1500.0, max = 80)
        val coords = samples.joinToString(",") { String.format(Locale.US, "%.5f,%.5f", it.lat, it.lon) }
        val query = "[out:json][timeout:25];" +
                "(node[\"highway\"=\"speed_camera\"](around:50,$coords););out body;" +
                "relation[\"enforcement\"=\"average_speed\"](around:80,$coords);out body;>;out skel qt;"

        var lastError: Exception? = null
        for (url in OVERPASS_URLS) {
            try {
                return parse(query(url, query), route)
            } catch (e: Exception) {
                lastError = e
            }
        }
        throw lastError ?: IllegalStateException("Baza fotoradarów niedostępna")
    }

    private fun query(url: String, query: String): JSONObject {
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "MotoNav/1.0 (prywatna aplikacja)")
            .post(FormBody.Builder().add("data", query).build())
            .build()
        extrasClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) error("Baza fotoradarów chwilowo niedostępna (kod ${response.code})")
            return JSONObject(response.body?.string() ?: "{}")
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
            else -> "Utrudnienie"
        }

    val icon: String
        get() = when (category) {
            1 -> "💥"; 6 -> "🚗"; 8 -> "⛔"; 9 -> "🚧"; 7 -> "🚧"; 14 -> "⚠"; 5 -> "❄"; 2 -> "🌫"; 10 -> "💨"; 11 -> "🌊"
            else -> "⚠"
        }
}

object TrafficService {

    /** Kafelki z kolorami korków (zielony/pomarańczowy/czerwony) do nałożenia na mapę. */
    fun flowTileUrl(key: String) =
        "https://api.tomtom.com/traffic/map/4/tile/flow/relative0/{z}/{x}/{y}.png?key=$key&tileSize=256"

    /** Funkcja blokująca: utrudnienia leżące na trasie (w jej kierunku). */
    fun incidentsAlongRoute(route: RouteResult, key: String): List<TrafficIncident> {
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
            extrasClient.newCall(request).execute().use { response ->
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


/** Krótkie podsumowanie trasy: liczba ostrych zakrętów i udział krętych odcinków. */
fun curveSummaryShort(r: RouteResult): String {
    val e = NavigationEngine(r)
    val n = e.curves.size
    val curvyM = e.curves.sumOf { it.endAlongM - it.startAlongM }
    val pct = if (e.totalM > 0) (curvyM / e.totalM * 100).toInt() else 0
    return "$n zakr. · $pct% krętej"
}