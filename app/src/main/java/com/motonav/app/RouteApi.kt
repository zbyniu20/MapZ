package com.motonav.app

import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/** Czego unikać na trasie (Opcje trasy). */
data class AvoidOptions(
    val highways: Boolean = false,
    val ferries: Boolean = false,
    val unpaved: Boolean = false
) {
    val any get() = highways || ferries || unpaved
}

object RouteApi {

    // Adres serwera jest w osobnym pliku ServerConfig.kt

    private val client = Net.base.newBuilder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    /**
     * Wyznacza trasę przez podane punkty. Funkcja blokująca:
     * wywołuj ją tylko w tle (Dispatchers.IO).
     *
     * Profile: "auto" (najszybsza), "kreta", "bardzo" (bardzo kręta).
     */
    fun route(
        waypoints: List<GeoPoint>,
        profile: String,
        avoid: AvoidOptions = AvoidOptions(),
        blocked: List<GeoPoint> = emptyList(),  // zamknięte drogi do ominięcia (z TomToma)
        used: List<GeoPoint> = emptyList()      // drogi już przejechane: trasa ma unikać powrotu nimi
    ): RouteResult {
        require(waypoints.size >= 2) { "Potrzebne są co najmniej 2 punkty" }
        val first = routeWithUsed(waypoints, profile, avoid, blocked, used)
        if (waypoints.size < 3) return first
        // Jedno zapytanie przez wszystkie punkty potrafi wrócić z punktu pośredniego tą samą drogą, którą tam
        // dojechałeś. Gdy tak jest, liczymy odcinki po kolei, a drogi z poprzednich odcinków mocno zniechęcamy.
        val share = try { repeatedShare(first) } catch (e: Exception) { 0.0 }
        if (share <= ROUTE_REPEAT_LIMIT) return first
        val sequential = try { routeBySegments(waypoints, profile, avoid, blocked, used) } catch (e: Exception) { null }
        if (sequential != null) {
            val share2 = try { repeatedShare(sequential) } catch (e: Exception) { 1.0 }
            if (share2 < share - 0.02) return sequential
        }
        return first
    }

    private fun routeOnce(
        waypoints: List<GeoPoint>,
        profile: String,
        avoid: AvoidOptions,
        blocked: List<GeoPoint>,
        used: List<GeoPoint>
    ): RouteResult = try {
        sendWithFallback { ex -> baseBody(waypoints, profile, avoid, blocked, ex, used) }
    } catch (e: Exception) {
        // Gdy nie da się ominąć zamknięcia (np. jedyna droga), liczymy zwykłą trasę
        if (blocked.isNotEmpty()) sendWithFallback { ex -> baseBody(waypoints, profile, avoid, emptyList(), ex, used) } else throw e
    }

    /** Jak [routeOnce], ale gdy serwer nie przyjmie reguł dla przejechanych dróg, liczy trasę bez nich. */
    private fun routeWithUsed(
        waypoints: List<GeoPoint>,
        profile: String,
        avoid: AvoidOptions,
        blocked: List<GeoPoint>,
        used: List<GeoPoint>
    ): RouteResult {
        if (used.size < 2) return routeOnce(waypoints, profile, avoid, blocked, emptyList())
        val extrasBefore = extrasSupported
        return try {
            routeOnce(waypoints, profile, avoid, blocked, used)
        } catch (e: Exception) {
            extrasSupported = extrasBefore
            routeOnce(waypoints, profile, avoid, blocked, emptyList())
        }
    }

    /** Trasa liczona odcinek po odcinku: każdy kolejny odcinek unika dróg, którymi już jechały poprzednie. */
    private fun routeBySegments(
        waypoints: List<GeoPoint>,
        profile: String,
        avoid: AvoidOptions,
        blocked: List<GeoPoint>,
        used: List<GeoPoint>
    ): RouteResult {
        var acc: RouteResult? = null
        val ridden = ArrayList<GeoPoint>(used)
        for (i in 0 until waypoints.size - 1) {
            val leg = routeWithUsed(listOf(waypoints[i], waypoints[i + 1]), profile, avoid, blocked, ridden)
            acc = if (acc == null) leg else appendLeg(acc, leg)
            ridden.addAll(leg.points)
        }
        return acc ?: error("Brak trasy")
    }

    /** Skleja dwa odcinki trasy w jedną (punkty, manewry, ograniczenia prędkości, długość i czas). */
    private fun appendLeg(a: RouteResult, b: RouteResult): RouteResult {
        val offset = a.points.size - 1   // pierwszy punkt odcinka b to ostatni punkt a
        val aIns = a.instructions.toMutableList()
        // „Cel” kończący poprzedni odcinek staje się punktem pośrednim
        if (aIns.isNotEmpty() && aIns.last().sign == Sign.FINISH) {
            aIns[aIns.size - 1] = aIns.last().copy(sign = Sign.VIA_REACHED, text = "Punkt pośredni")
        }
        val bIns = b.instructions.map { it.copy(startIndex = it.startIndex + offset) }
        val bLimits = b.speedLimits.map { SpeedInterval(it.fromIndex + offset, it.toIndex + offset, it.kmh) }
        return RouteResult(
            points = a.points + b.points.drop(1),
            distanceM = a.distanceM + b.distanceM,
            timeMs = a.timeMs + b.timeMs,
            instructions = aIns + bIns,
            speedLimits = a.speedLimits + bLimits
        )
    }

    /**
     * Pętla (wycieczka z powrotem do startu) o podanej długości.
     * Serwer losuje kierunek. Gdy wylosowany punkt wypadnie np. w morzu
     * (częste przy wybrzeżu i na Afsluitdijk), próbujemy kilka razy z innym losowaniem.
     */
    fun roundTrip(start: GeoPoint, distanceM: Int, seed: Long, profile: String, avoid: AvoidOptions): RouteResult {
        var lastError: Exception? = null
        // Pętla nie ma prowadzić dwa razy tą samą drogą: losujemy kilka pętli i bierzemy tę z najmniejszą
        // liczbą powtórzonych odcinków (przerywamy wcześniej, gdy trafi się pętla praktycznie bez powtórzeń)
        var best: RouteResult? = null
        var bestShare = Double.MAX_VALUE
        var candidates = 0
        for (attempt in 0 until 8) {
            val build = { ex: Boolean ->
                baseBody(listOf(start), profile, avoid, emptyList(), ex)
                    .put("algorithm", "round_trip")
                    .put("round_trip.distance", distanceM)
                    .put("round_trip.seed", seed + attempt * 7919)
            }
            var result: RouteResult? = null
            try {
                result = sendWithFallback(build)
            } catch (e: Exception) {
                lastError = e
                // Niektóre ustawienia serwera wymagają wyłączenia przyspieszenia LM dla pętli
                if (e.message?.contains("lm", ignoreCase = true) == true ||
                    e.message?.contains("not supported", ignoreCase = true) == true
                ) {
                    try {
                        result = sendWithFallback { ex -> build(ex).put("lm.disable", true) }
                    } catch (e2: Exception) {
                        lastError = e2
                    }
                }
            }
            if (result != null) {
                val share = try { repeatedShare(result) } catch (e: Exception) { 0.0 }
                if (share < bestShare) {
                    best = result
                    bestShare = share
                }
                candidates++
                if (bestShare <= REPEAT_OK_SHARE || candidates >= MAX_LOOP_CANDIDATES) break
            }
        }
        if (best != null) return best
        val msg = lastError?.message ?: ""
        if (msg.contains("Could not find a valid point", ignoreCase = true) ||
            msg.contains("Cannot find point", ignoreCase = true)
        ) {
            error("Nie udało się wyznaczyć pętli z tego miejsca — wokół jest dużo wody lub brak dróg. " +
                    "Spróbuj krótszej pętli albo zacznij kawałek dalej w głąb lądu.")
        }
        throw lastError ?: IllegalStateException("Nie udało się wyznaczyć pętli")
    }

    private const val REPEAT_OK_SHARE = 0.04      // pętla z mniej niż 4% powtórzonych dróg jest dla nas „bez powtórzeń”
    private const val MAX_LOOP_CANDIDATES = 5     // tyle pętli najwyżej losujemy (każda to zapytanie do serwera)

    /**
     * Jaka część trasy (0.0 do 1.0) prowadzi drogami, którymi ta sama trasa przejechała już wcześniej,
     * w tę samą albo w przeciwną stronę. Trasę próbkujemy co 10 m i szukamy wcześniejszych próbek
     * w promieniu ok. 30 m. Pomijamy próbki bliższe niż 400 m wzdłuż trasy (ciasne zakręty, zawrotki)
     * oraz pierwsze i ostatnie 300 m (pętla zaczyna i kończy się w tym samym miejscu).
     */
    internal fun repeatedShare(route: RouteResult): Double {
        val eng = NavigationEngine(route, computeCurves = false)
        val total = eng.totalM
        if (total < 2000.0 || route.points.isEmpty()) return 0.0
        val step = 10.0
        val cell = 15.0
        val mLat = 111_320.0
        val mLon = 111_320.0 * Math.cos(Math.toRadians(route.points.first().lat))
        val seen = HashMap<Long, MutableList<Double>>()
        fun key(cy: Long, cx: Long): Long = (cy shl 32) xor (cx and 0xFFFFFFFFL)
        var repeated = 0
        var d = 0.0
        while (d <= total) {
            val p = eng.pointAlong(d)
            val cy = Math.floor(p.lat * mLat / cell).toLong()
            val cx = Math.floor(p.lon * mLon / cell).toLong()
            if (d >= 300.0 && d <= total - 300.0) {
                var hit = false
                loop@ for (dy in -1L..1L) {
                    for (dx in -1L..1L) {
                        val list = seen[key(cy + dy, cx + dx)] ?: continue
                        for (a in list) {
                            if (d - a > 400.0) { hit = true; break@loop }
                        }
                    }
                }
                if (hit) repeated++
            }
            seen.getOrPut(key(cy, cx)) { mutableListOf() }.add(d)
            d += step
        }
        return repeated * step / total
    }

    private const val ROUTE_REPEAT_LIMIT = 0.08   // więcej niż 8% powtórzonych dróg: próbujemy trasy odcinek po odcinku
    private const val MAX_USED_AREAS = 250        // tyle najwyżej „pasów” przejechanych dróg wysyłamy do serwera
    private const val USED_HALF_WIDTH_M = 30.0    // połowa szerokości pasa wokół przejechanej drogi
    private const val USED_ROAD_FACTOR = "0.12"   // mnożnik preferencji przejechanych dróg (mały = mocno omijamy)

    /**
     * Pasy (prostokąty) wzdłuż drogi, którą już przejechano, w formacie obszarów serwera.
     * Próbkujemy drogę co ok. 50 m (rzadziej, gdy jest bardzo długa), a gdy to nadal za dużo,
     * zostawiamy najnowszy fragment.
     */
    private fun usedAreaRings(path: List<GeoPoint>): List<JSONArray> {
        if (path.size < 2) return emptyList()
        var total = 0.0
        for (i in 1 until path.size) total += Geo.distance(path[i - 1], path[i])
        val spacing = (total / MAX_USED_AREAS).coerceIn(50.0, 120.0)
        val pts = ArrayList<GeoPoint>()
        pts.add(path.first())
        var acc = 0.0
        for (i in 1 until path.size) {
            acc += Geo.distance(path[i - 1], path[i])
            if (acc >= spacing) {
                pts.add(path[i])
                acc = 0.0
            }
        }
        if (pts.size < 2) return emptyList()
        val chords = (0 until pts.size - 1).map { pts[it] to pts[it + 1] }
        val limited = if (chords.size > MAX_USED_AREAS) chords.takeLast(MAX_USED_AREAS) else chords
        val rings = ArrayList<JSONArray>()
        val w = USED_HALF_WIDTH_M
        for ((p, q) in limited) {
            val mLat = 111_320.0
            val mLon = 111_320.0 * Math.cos(Math.toRadians(p.lat))
            val dx = (q.lon - p.lon) * mLon
            val dy = (q.lat - p.lat) * mLat
            val len = Math.hypot(dx, dy)
            if (len < 1.0) continue
            val ux = dx / len
            val uy = dy / len
            val nx = -uy
            val ny = ux
            // Narożniki (w metrach od p): lewy tył, prawy tył, prawy przód, lewy przód (kolejność przeciwna do ruchu wskazówek)
            fun corner(base: GeoPoint, ox: Double, oy: Double): JSONArray =
                JSONArray().put(base.lon + ox / mLon).put(base.lat + oy / mLat)
            val lb = corner(p, -ux * w + nx * w, -uy * w + ny * w)
            val rb = corner(p, -ux * w - nx * w, -uy * w - ny * w)
            val rf = corner(q, ux * w - nx * w, uy * w - ny * w)
            val lf = corner(q, ux * w + nx * w, uy * w + ny * w)
            rings.add(JSONArray().put(lb).put(rb).put(rf).put(lf).put(corner(p, -ux * w + nx * w, -uy * w + ny * w)))
        }
        return rings
    }

    private fun baseBody(
        waypoints: List<GeoPoint>,
        profile: String,
        avoid: AvoidOptions,
        blocked: List<GeoPoint> = emptyList(),
        extras: Boolean = true,
        used: List<GeoPoint> = emptyList()
    ): JSONObject {
        val points = JSONArray()
        waypoints.forEach { points.put(JSONArray().put(it.lon).put(it.lat)) }

        val body = JSONObject()
            .put("points", points)
            .put("profile", if (profile == "bardzo") "kreta" else profile)
            .put("points_encoded", false)
            .put("locale", "pl")
            .put("instructions", true)
            .put("details", JSONArray().put("max_speed"))

        val priority = JSONArray()
        // "Kręta": mocniej niż na serwerze omijamy proste odcinki i drogi szybkiego ruchu
        if (profile == "kreta") {
            priority.put(rule("curvature >= 0.95", "0.65"))
            priority.put(rule("road_class == MOTORWAY || road_class == TRUNK", "0.35"))
        }
        // "Bardzo kręta": proste odcinki, drogi główne i zabudowa są silnie omijane
        if (profile == "bardzo") {
            priority.put(rule("curvature >= 0.95", "0.3"))
            priority.put(rule("curvature >= 0.85 && curvature < 0.95", "0.55"))
            priority.put(rule("road_class == MOTORWAY || road_class == TRUNK", "0.12"))
            priority.put(rule("road_class == PRIMARY || road_class == SECONDARY", "0.45"))
            priority.put(rule("road_class == RESIDENTIAL || urban_density == RESIDENTIAL", "0.45"))
            priority.put(rule("road_class == LIVING_STREET || urban_density == CITY", "0.3"))
        }
        // Wszystkie profile: bez ścieżek rowerowych i pieszych, bez parkingów, dojazdów do stacji
        // i dróg prywatnych (tylko gdy cel leży właśnie tam)
        if (extras) {
            priority.put(rule(
                "road_class == CYCLEWAY || road_class == PATH || road_class == FOOTWAY || " +
                        "road_class == PEDESTRIAN || road_class == BRIDLEWAY || road_class == STEPS", "0"))
            priority.put(rule("road_class == SERVICE", "0.05"))
            // Bez zawracania w punktach pośrednich (trasa przejeżdża przez punkt, a nie wjeżdża i wraca)
            if (waypoints.size > 2) body.put("pass_through", true)
            priority.put(rule("road_class == TRACK", "0.02"))
            priority.put(rule("road_access == PRIVATE || road_access == DESTINATION || road_access == DELIVERY", "0.1"))
        }
        // Unikanie: bardzo mocno zniechęcamy do danych dróg (ale nie blokujemy całkiem,
        // żeby trasa dała się wyznaczyć, jeśli nie ma innego wyjścia)
        if (avoid.highways) priority.put(rule("road_class == MOTORWAY || road_class == TRUNK", "0.01"))
        if (avoid.ferries) priority.put(rule("road_environment == FERRY", "0.01"))
        if (avoid.unpaved) priority.put(
            rule("surface == GRAVEL || surface == UNPAVED || surface == DIRT || surface == GROUND || surface == SAND", "0.01")
        )
        // Zamknięte drogi: mały kwadrat (ok. 80 m) wokół każdego zamknięcia, przez który trasa nie przejdzie
        val areas = JSONArray()
        blocked.take(20).forEachIndexed { i, p ->
            val dLat = 0.0004
            val dLon = 0.0006
            val ring = JSONArray()
                .put(JSONArray().put(p.lon - dLon).put(p.lat - dLat))
                .put(JSONArray().put(p.lon + dLon).put(p.lat - dLat))
                .put(JSONArray().put(p.lon + dLon).put(p.lat + dLat))
                .put(JSONArray().put(p.lon - dLon).put(p.lat + dLat))
                .put(JSONArray().put(p.lon - dLon).put(p.lat - dLat))
            areas.put(
                JSONObject().put("type", "Feature").put("id", "closed$i").put("properties", JSONObject())
                    .put("geometry", JSONObject().put("type", "Polygon").put("coordinates", JSONArray().put(ring)))
            )
            priority.put(rule("in_closed$i", "0"))
        }

        // Drogi już przejechane: zniechęcamy do powrotu nimi, ale nie blokujemy (gdy nie ma innej drogi)
        val usedRings = usedAreaRings(used)
        usedRings.forEachIndexed { i, ring ->
            areas.put(
                JSONObject().put("type", "Feature").put("id", "used$i").put("properties", JSONObject())
                    .put("geometry", JSONObject().put("type", "Polygon").put("coordinates", JSONArray().put(ring)))
            )
        }
        if (usedRings.isNotEmpty()) {
            priority.put(rule((0 until usedRings.size).joinToString(" || ") { "in_used$it" }, USED_ROAD_FACTOR))
        }

        if (priority.length() > 0) {
            val model = JSONObject().put("priority", priority)
            if (areas.length() > 0) model.put("areas", JSONObject().put("type", "FeatureCollection").put("features", areas))
            body.put("custom_model", model)
        }
        return body
    }

    /**
     * Dokładne odwzorowanie śladu GPX (np. z Kurvigera, MyRoute-app, Calimoto):
     * serwer dopasowuje ślad do dróg i zwraca trasę z komunikatami głosowymi.
     */
    fun matchTrack(gpx: String, profile: String): RouteResult {
        val url = "${SERVER_URL.trim().trimEnd('/')}/match".toHttpUrl().newBuilder()
            .addQueryParameter("profile", if (profile == "bardzo") "kreta" else profile)
            .addQueryParameter("points_encoded", "false")
            .addQueryParameter("locale", "pl")
            .addQueryParameter("instructions", "true")
            .addQueryParameter("details", "max_speed")
            .addQueryParameter("gps_accuracy", "50")
            .build()
        val request = Request.Builder()
            .url(url)
            .post(gpx.toRequestBody("application/gpx+xml".toMediaType()))
            .build()
        return execute(request)
    }

    /** Czy serwer zna wszystkie użyte cechy dróg (jeśli nie, wysyłamy zapytanie bez dodatkowych reguł). */
    @Volatile
    private var extrasSupported = true

    private fun sendWithFallback(build: (Boolean) -> JSONObject): RouteResult {
        if (extrasSupported) {
            try {
                return send(build(true))
            } catch (e: IllegalStateException) {
                val m = (e.message ?: "").lowercase()
                // Tylko błąd w regułach (np. serwer nie zna „road_access”), a nie np. brak drogi w pobliżu punktu
                val modelError = listOf("road_access", "compile", "custom_model", "not available",
                    "encoded value", "pass_through").any { it in m }
                if (!modelError) throw e
                extrasSupported = false
            }
        }
        return send(build(false))
    }

    private fun send(body: JSONObject): RouteResult {
        val request = Request.Builder()
            .url("${SERVER_URL.trim().trimEnd('/')}/route")
            .post(body.toString().toRequestBody("application/json".toMediaType()))
            .build()
        return execute(request)
    }

    /** Hasło serwera (wysyłane w nagłówku). Ustawiane z ustawień aplikacji. */
    @Volatile
    var serverKey: String = ""

    /**
     * Zapytanie z ponowieniem przy chwilowym braku sieci (np. tunel, słaby zasięg):
     * do 3 prób z rosnącą przerwą. Nie ponawiamy, gdy serwer odpowiedział błędem.
     */
    private fun callWithRetry(request: Request): okhttp3.Response {
        var last: java.io.IOException? = null
        repeat(3) { attempt ->
            try {
                return client.newCall(request).execute()
            } catch (e: java.net.UnknownHostException) {
                last = e
            } catch (e: java.net.ConnectException) {
                last = e
            } catch (e: java.net.NoRouteToHostException) {
                last = e
            } catch (e: java.net.SocketException) {
                last = e
            }
            if (attempt < 2) Thread.sleep(800L * (attempt + 1))
        }
        throw last ?: java.io.IOException("Brak połączenia z serwerem tras")
    }

    private fun execute(original: Request): RouteResult {
        val request = if (serverKey.isBlank()) original
        else original.newBuilder().header("X-MotoNav-Key", serverKey).build()
        callWithRetry(request).use { response ->
            if (response.code == 403) error("Serwer odrzucił połączenie: sprawdź „Hasło serwera” w ustawieniach")
            val text = response.body?.string() ?: error("Pusta odpowiedź serwera")
            val json = try {
                JSONObject(text)
            } catch (e: Exception) {
                error("Serwer nie odpowiada poprawnie (kod ${response.code}). Sprawdź, czy serwer działa (Started) i czy port 8989 jest Public.")
            }
            if (!response.isSuccessful) {
                error(json.optString("message", "Błąd serwera ${response.code}"))
            }

            val path = json.getJSONArray("paths").getJSONObject(0)

            // Punkty trasy. GraphHopper zwraca [długość, szerokość].
            val coords = path.getJSONObject("points").getJSONArray("coordinates")
            val routePoints = (0 until coords.length()).map { i ->
                val c = coords.getJSONArray(i)
                GeoPoint(lat = c.getDouble(1), lon = c.getDouble(0))
            }

            // Manewry
            val instructionsJson = path.optJSONArray("instructions")
            val instructions = if (instructionsJson == null) emptyList() else
                (0 until instructionsJson.length()).map { i ->
                    val ins = instructionsJson.getJSONObject(i)
                    Instruction(
                        text = ins.optString("text", ""),
                        sign = ins.optInt("sign", 0),
                        distanceM = ins.optDouble("distance", 0.0),
                        startIndex = ins.getJSONArray("interval").getInt(0)
                    )
                }

            // Ograniczenia prędkości: [[od, do, km/h], ...]
            val limitsJson = path.optJSONObject("details")?.optJSONArray("max_speed")
            val limits = mutableListOf<SpeedInterval>()
            if (limitsJson != null) {
                for (i in 0 until limitsJson.length()) {
                    val item = limitsJson.getJSONArray(i)
                    if (item.isNull(2)) continue
                    val kmh = item.optDouble(2, Double.NaN)
                    if (!kmh.isNaN() && kmh > 0 && kmh < 200) {
                        limits.add(SpeedInterval(item.getInt(0), item.getInt(1), kmh.toInt()))
                    }
                }
            }

            return RouteResult(
                points = routePoints,
                distanceM = path.getDouble("distance"),
                timeMs = path.getLong("time"),
                instructions = instructions,
                speedLimits = limits
            )
        }
    }

    private fun rule(condition: String, multiplyBy: String) =
        JSONObject().put("if", condition).put("multiply_by", multiplyBy)
}