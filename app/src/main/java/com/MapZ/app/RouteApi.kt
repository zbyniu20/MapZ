package com.MapZ.app

import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.withLock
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

    /** Polecenie wjazdu na autostradę (twarda spacja po „na”, żeby parseInstruction nie rozbił go na „Wjedź” i „autostradę”). */
    private const val FORK_BEFORE_ROUNDABOUT_M = 150.0   // rozwidlenie bliżej niż tyle przed rondem pomijamy
    const val ENTRY_LEAD = "Wjedź na\u00A0autostradę"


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
    suspend fun route(
        waypoints: List<GeoPoint>,
        profile: String,
        avoid: AvoidOptions = AvoidOptions(),
        blocked: List<GeoPoint> = emptyList(),  // zamknięte drogi do ominięcia (z TomToma)
        used: List<GeoPoint> = emptyList(),     // drogi już przejechane: trasa ma unikać powrotu nimi
        headings: List<Double>? = null          // kierunek jazdy (stopnie): po jednym na punkt (ręcznie rysowane trasy) albo jeden dla startu (przeliczanie w jeździe)
    ): RouteResult {
        require(waypoints.size >= 2) { "Potrzebne są co najmniej 2 punkty" }
        // Ręcznie narysowana trasa na autostradzie: stuknięcie może trafić na przeciwną jezdnię. Podajemy serwerowi
        // kierunek jazdy (od punktu do następnego), żeby start i meta leżały na właściwej jezdni.
        // Gdy serwer nie przyjmie kierunków, liczymy zwykłą trasę (jak dotąd).
        if (headingsValid(headings, waypoints.size)) {
            val extrasBefore = extrasSupported
            try {
                return routeOnce(waypoints, profile, avoid, blocked, used, headings)
            } catch (e: Exception) {
                // Błędy sieci i serwera (IOException) nie są „odrzuceniem funkcji”: ponawianie całego łańcucha tylko mnożyłoby czekanie
                if (e is kotlinx.coroutines.CancellationException || e is java.io.IOException) throw e
                extrasSupported = extrasBefore
            }
        }
        val first = routeWithUsed(waypoints, profile, avoid, blocked, used)
        // „Najszybsza”: jedno zapytanie, bez liczenia odcinków po kolei (szybko i po głównych drogach)
        if (waypoints.size < 3 || profile == "auto") return first
        // Jedno zapytanie przez wszystkie punkty potrafi wrócić z punktu pośredniego tą samą drogą, którą tam
        // dojechałeś. Gdy tak jest, liczymy odcinki po kolei, a drogi z poprzednich odcinków mocno zniechęcamy.
        val share = try { repeatedShare(first) } catch (e: Exception) { 0.0 }
        if (share <= ROUTE_REPEAT_LIMIT) return first
        val sequential = try {
            routeBySegments(waypoints, profile, avoid, blocked, used)
        } catch (e: Exception) {
            // Dopracowanie trasy odcinek po odcinku jest dodatkiem: gdy się nie uda (także przez sieć), zostaje już policzona pierwsza trasa
            if (e is kotlinx.coroutines.CancellationException) throw e
            null
        }
        if (sequential != null) {
            val share2 = try { repeatedShare(sequential) } catch (e: Exception) { 1.0 }
            if (share2 < share - 0.02) return sequential
        }
        return first
    }

    /** Kierunki: po jednym na każdy punkt albo jeden (dla startu), tylko skończone liczby. */
    private fun headingsValid(headings: List<Double>?, points: Int): Boolean =
        headings != null && (headings.size == points || headings.size == 1) && headings.all { it.isFinite() }

    private suspend fun routeOnce(
        waypoints: List<GeoPoint>,
        profile: String,
        avoid: AvoidOptions,
        blocked: List<GeoPoint>,
        used: List<GeoPoint>,
        headings: List<Double>? = null
    ): RouteResult = try {
        sendWithFallback { ex -> baseBody(waypoints, profile, avoid, blocked, ex, used, headings) }
    } catch (e: Exception) {
        if (e is kotlinx.coroutines.CancellationException) throw e
        if (e is java.io.IOException) throw e
        // Gdy nie da się ominąć zamknięcia (np. jedyna droga), liczymy zwykłą trasę
        if (blocked.isNotEmpty()) sendWithFallback { ex -> baseBody(waypoints, profile, avoid, emptyList(), ex, used, headings) } else throw e
    }

    /** Jak [routeOnce], ale gdy serwer nie przyjmie reguł dla przejechanych dróg, liczy trasę bez nich. */
    private suspend fun routeWithUsed(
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
            if (e is kotlinx.coroutines.CancellationException || e is java.io.IOException) throw e
            extrasSupported = extrasBefore
            routeOnce(waypoints, profile, avoid, blocked, emptyList())
        }
    }

    /** Trasa liczona odcinek po odcinku: każdy kolejny odcinek unika dróg, którymi już jechały poprzednie. */
    private suspend fun routeBySegments(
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
    suspend fun roundTrip(start: GeoPoint, distanceM: Int, seed: Long, profile: String, avoid: AvoidOptions): RouteResult {
        var lastError: Exception? = null
        // Pętla nie ma prowadzić dwa razy tą samą drogą: losujemy kilka pętli i bierzemy tę z najmniejszą
        // liczbą powtórzonych odcinków (przerywamy wcześniej, gdy trafi się pętla praktycznie bez powtórzeń)
        var best: RouteResult? = null
        var bestShare = Double.MAX_VALUE
        var candidates = 0
        var outOfRange = 0   // ile pętli odrzucono za zbyt dużą różnicę długości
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
                if (e is kotlinx.coroutines.CancellationException) throw e
                // Błąd sieci albo limit serwera: kolejne losowania nic nie zmienią, a każde to zapytanie więcej
                if (e is java.io.IOException) throw e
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
            // Pętla o długości daleko od zamówionej (np. 480 km zamiast 100 km, gdy start jest przy wodzie
            // i serwer obchodzi zatokę dookoła) jest bezużyteczna: odrzucamy ją i losujemy kolejną
            if (result != null &&
                (result.distanceM > distanceM * LOOP_MAX_FACTOR || result.distanceM < distanceM * LOOP_MIN_FACTOR)
            ) {
                outOfRange++
                result = null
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
        if (outOfRange > 0 && lastError == null) {
            // Komunikat zawiera „dużo wody”: ekran mapy sam spróbuje wtedy krótszej pętli
            error("Pętla z tego miejsca wychodzi zbyt długa — wokół jest dużo wody lub brak dróg. " +
                    "Spróbuj krótszej pętli albo zacznij kawałek dalej w głąb lądu.")
        }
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
    private const val LOOP_MAX_FACTOR = 1.6       // pętla dłuższa niż 160% zamówionej długości jest odrzucana
    private const val LOOP_MIN_FACTOR = 0.5       // pętla krótsza niż 50% zamówionej długości też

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
        used: List<GeoPoint> = emptyList(),
        headings: List<Double>? = null
    ): JSONObject {
        val points = JSONArray()
        waypoints.forEach { points.put(JSONArray().put(it.lon).put(it.lat)) }

        val body = JSONObject()
            .put("points", points)
            .put("profile", if (profile == "bardzo") "kreta" else profile)
            .put("points_encoded", false)
            .put("locale", "pl")
            .put("instructions", true)
            .put("details", detailsArray())
        if (headingsValid(headings, waypoints.size)) {
            // Kierunki wymagają trybu elastycznego (bez CH); heading_penalty: kara za start pod prąd (sekundy)
            body.put("ch.disable", true)
            body.put("headings", JSONArray().also { a -> headings!!.forEach { h -> a.put(h) } })
            body.put("heading_penalty", 600)
        }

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
        // "Najszybsza": tylko główne drogi. Boczne drogi, wioski i równoległe odcinki (np. stary most obok N99 przy
        // Balgzandbrug) są mocno zniechęcone, więc trasa schodzi z głównej drogi tylko na dojazd do startu i celu.
        if (profile == "auto" && extras) FASTEST_RULES.forEach { (cond, k) -> priority.put(rule(cond, k)) }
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
            ACCESS_RULES.forEach { (cond, k) -> priority.put(rule(cond, k)) }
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
    suspend fun matchTrack(gpx: String, profile: String): RouteResult {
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

    /** Czy prosić serwer o klasę drogi i flagę „łącznik” (do rozpoznawania zjazdów). Wyłączane, gdy serwer ich nie zna. */
    @Volatile
    private var linkDetailSupported = true

    private fun detailsArray(): JSONArray {
        val d = JSONArray().put("max_speed")
        if (linkDetailSupported) d.put("road_class").put("road_class_link")
        return d
    }

    private suspend fun sendWithFallback(build: (Boolean) -> JSONObject): RouteResult {
        try {
            return sendWithFallbackOnce(build)
        } catch (e: IllegalStateException) {
            // Serwer nie zna szczegółu road_class_link: ponawiamy bez niego (zjazdy rozpoznajemy wtedy po tekście)
            val m = (e.message ?: "").lowercase()
            if (linkDetailSupported && ("road_class_link" in m || "detail" in m)) {
                linkDetailSupported = false
                return sendWithFallbackOnce(build)
            }
            throw e
        }
    }

    private suspend fun sendWithFallbackOnce(build: (Boolean) -> JSONObject): RouteResult {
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

    private suspend fun send(body: JSONObject): RouteResult {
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
     * Zapytanie z ponowieniem przy chwilowych błędach:
     * - błędy sieci ([java.io.IOException]: brak hosta, zerwane połączenie, przekroczony czas, błąd SSL) do 3 prób z rosnącą przerwą
     *   (po przekroczeniu czasu tylko jedno ponowienie, bo jedna próba trwa długo); anulowanie korutyny nigdy nie jest ponawiane;
     * - odpowiedzi 429/502/503/504: czekamy ([RETRY_AFTER_MAX_MS] najwyżej; nagłówek Retry-After albo 1-2-4 s) i ponawiamy do 2 razy.
     * Pozostałe odpowiedzi serwera (błąd trasy, 403) zwracamy od razu.
     */
    private suspend fun callWithRetry(request: Request): okhttp3.Response {
        var netAttempt = 0
        var statusRetries = 0
        while (true) {
            try {
                val response = client.newCall(request).await()
                if (response.code in RETRY_CODES && statusRetries < 2) {
                    val wait = retryAfterMs(response) ?: (1000L shl statusRetries)
                    response.close()
                    statusRetries++
                    kotlinx.coroutines.delay(wait.coerceIn(500L, RETRY_AFTER_MAX_MS))
                    continue
                }
                return response
            } catch (e: java.io.IOException) {
                // Anulowanie zapytania OkHttp wraca jako IOException("Canceled"): to nie jest błąd sieci
                kotlin.coroutines.coroutineContext.ensureActive()
                netAttempt++
                val maxAttempts = if (e is java.net.SocketTimeoutException) 2 else 3
                if (netAttempt >= maxAttempts) throw e
                kotlinx.coroutines.delay(800L * netAttempt)   // anulowanie korutyny przerywa też przerwę
            }
        }
    }

    private val RETRY_CODES = setOf(429, 502, 503, 504)
    private const val RETRY_AFTER_MAX_MS = 8_000L

    /** Nagłówek Retry-After w sekundach (data HTTP jest rzadka: wtedy null) przeliczony na ms. */
    private fun retryAfterMs(response: okhttp3.Response): Long? =
        response.header("Retry-After")?.trim()?.toLongOrNull()?.let { it * 1000L }

    /** Rodzaj błędu odpowiedzi serwera tras (do komunikatów i rozsądnego ponawiania w NavSession). */
    enum class ServerErrorKind { RATE_LIMIT, MONTHLY_CAP, UNAVAILABLE }

    /**
     * Błąd serwera tras z gotowym polskim komunikatem. Dziedziczy po IOException, żeby nie trafiał do łapania
     * [IllegalStateException] (zapasowe zapytania bez reguł), a [userErrorText] pokazuje jego treść.
     */
    class RouteServerException(message: String, val kind: ServerErrorKind, val retryAfterMs: Long? = null) : java.io.IOException(message)

    /** Co zrobić z błędem trasy: brak sieci, serwer (limit/niedostępny) albo błąd trasy (bez sensu ponawiać). */
    enum class FailureKind { NO_NETWORK, SERVER_BUSY, MONTHLY_CAP, OTHER }

    fun failureKind(e: Throwable): FailureKind = when {
        e is RouteServerException -> when (e.kind) {
            ServerErrorKind.MONTHLY_CAP -> FailureKind.MONTHLY_CAP
            else -> FailureKind.SERVER_BUSY
        }
        e is java.net.UnknownHostException || e is java.net.ConnectException || e is java.net.NoRouteToHostException -> FailureKind.NO_NETWORK
        e is java.io.IOException -> FailureKind.SERVER_BUSY   // przekroczony czas, SSL, zerwane połączenie
        else -> FailureKind.OTHER
    }

    /** Komunikat podczas jazdy, gdy nie udało się przeliczyć trasy (bez technicznych szczegółów). */
    fun rerouteFailureText(e: Throwable): String = when (failureKind(e)) {
        FailureKind.NO_NETWORK -> "Brak sieci: jedź według mapy, trasa przeliczy się po powrocie zasięgu"
        FailureKind.MONTHLY_CAP -> "Serwer tras osiągnął miesięczny limit: jedź według mapy"
        FailureKind.SERVER_BUSY -> if (e is RouteServerException && e.kind == ServerErrorKind.RATE_LIMIT)
            "Zbyt wiele zapytań o trasę: spróbuję ponownie za chwilę" else "Serwer tras chwilowo nie odpowiada: spróbuję ponownie za chwilę"
        FailureKind.OTHER -> userErrorText(e, "Nie udało się przeliczyć trasy")
    }

    private suspend fun execute(original: Request): RouteResult {
        val request = if (serverKey.isBlank()) original
        else original.newBuilder().header("X-MotoNav-Key", serverKey).build()
        callWithRetry(request).use { response ->
            if (response.code == 403) error("Serwer odrzucił połączenie: sprawdź „Hasło serwera” w ustawieniach")
            val text = response.body?.string() ?: error("Pusta odpowiedź serwera")
            // Limit zapytań (429, chwilowy) to co innego niż miesięczny limit ruchu serwera (trwa do końca miesiąca)
            if (response.code == 429) {
                throw RouteServerException("Zbyt wiele zapytań do serwera tras. Poczekaj chwilę i spróbuj ponownie.",
                    ServerErrorKind.RATE_LIMIT, retryAfterMs(response))
            }
            val json = try {
                JSONObject(text)
            } catch (e: Exception) {
                val l = text.lowercase()
                val capped = response.code == 509 || response.code == 402 ||
                        listOf("quota", "bandwidth", "traffic limit", "monthly").any { it in l }
                if (capped) throw RouteServerException(
                    "Serwer tras osiągnął miesięczny limit ruchu. Trasy będą działać od początku następnego miesiąca.",
                    ServerErrorKind.MONTHLY_CAP)
                if (response.code in RETRY_CODES) throw RouteServerException(
                    "Serwer tras jest chwilowo niedostępny. Spróbuj ponownie za chwilę.", ServerErrorKind.UNAVAILABLE)
                error("Serwer nie odpowiada poprawnie (kod ${response.code}). Sprawdź, czy serwer działa.")
            }
            if (!response.isSuccessful) {
                error(json.optString("message", "Błąd serwera ${response.code}"))
            }

            val paths = json.optJSONArray("paths")
            if (paths == null || paths.length() == 0) error("Serwer nie znalazł trasy między tymi punktami")
            val path = paths.getJSONObject(0)

            // Punkty trasy. GraphHopper zwraca [długość, szerokość].
            val coords = path.getJSONObject("points").getJSONArray("coordinates")
            val routePoints = (0 until coords.length()).map { i ->
                val c = coords.getJSONArray(i)
                GeoPoint(lat = c.getDouble(1), lon = c.getDouble(0))
            }

            // Klasa drogi i flaga „łącznik” dla każdego punktu trasy (null, gdy serwer ich nie zwrócił)
            val detailsJson = path.optJSONObject("details")
            val linkFlags = linkFlags(detailsJson?.optJSONArray("road_class_link"), routePoints.size)
            val classNames = classNames(detailsJson?.optJSONArray("road_class"), routePoints.size)

            // Manewry: krótkie teksty jak w Mapach Google (patrz conciseText)
            val instructionsJson = path.optJSONArray("instructions")
            val insList = if (instructionsJson == null) emptyList() else
                (0 until instructionsJson.length()).map { instructionsJson.getJSONObject(it) }
            // Zjazdy z autostrady: numer zjazdu doczytujemy z OSM (GraphHopper go nie podaje)
            val exitList = insList.filter { isExitInstruction(it, it.optInt("sign", 0), linkFlags, classNames) }
            val exitPoints = exitList.mapNotNull { ins ->
                val si = ins.getJSONArray("interval").getInt(0)
                routePoints.getOrNull(si)?.let { si to it }
            }.take(10)
            val allInstructions = insList.map { ins ->
                val insSign = ins.optInt("sign", 0)
                val si = ins.getJSONArray("interval").getInt(0)
                val isExit = exitList.any { it === ins }
                val isEntry = !isExit && isEntryInstruction(ins, insSign, linkFlags, classNames)
                // Rondo: kierunek zjazdu z obrotu po pierścieniu (turn_angle serwera), a bez niego z geometrii trasy tuż za pierścieniem.
                // Numer zjazdu z serwera zostaje tylko wtedy, gdy zgadza się z kierunkiem (patrz Roundabout.lead)
                val roundDir = if (insSign == Sign.ROUNDABOUT) {
                    val iv = ins.getJSONArray("interval")
                    val exitNo = ins.optInt("exit_number", 0)
                    when {
                        !ins.optBoolean("exited", true) -> null   // trasa kończy się na rondzie: nie ma zjazdu, więc nie ma kierunku
                        ins.has("turn_angle") && !ins.isNull("turn_angle") && !ins.optDouble("turn_angle").isNaN() ->
                            Roundabout.directionOf(Roundabout.turnDegFromRingAngle(ins.getDouble("turn_angle")))
                        // Geometria trasy: przy niepewnym skręcie (blisko granicy „prosto”) wygrywa numer zjazdu z serwera
                        else -> Roundabout.resolveDirection(Roundabout.turnDeg(routePoints, iv.getInt(0), iv.optInt(1, -1)), exitNo)
                    }
                } else null
                Instruction(
                    text = conciseText(ins, insSign, isExit, isEntry, roundDir) ?: ins.optString("text", ""),
                    sign = insSign,
                    distanceM = ins.optDouble("distance", 0.0),
                    startIndex = si,
                    timeMs = ins.optLong("time", 0L)
                )
            }
            // Rozwidlenie tuż przed rondem (np. „trzymaj się prawej”, a 5 m dalej „na rondzie w lewo”) tylko myli:
            // pomijamy je, zostaje manewr na rondzie. Zjazdy z autostrady zostają.
            // Czas pominiętego rozwidlenia doliczamy do poprzedniego manewru, żeby suma czasów instrukcji się zgadzała
            val instructions = ArrayList<Instruction>(allInstructions.size)
            allInstructions.forEachIndexed { i, ins ->
                val fork = ins.sign == Sign.KEEP_LEFT || ins.sign == Sign.KEEP_RIGHT ||
                        ins.sign == Sign.SLIGHT_LEFT || ins.sign == Sign.SLIGHT_RIGHT
                val next = allInstructions.getOrNull(i + 1)
                val beforeRoundabout = fork && next?.sign == Sign.ROUNDABOUT && ins.distanceM < FORK_BEFORE_ROUNDABOUT_M
                val drop = beforeRoundabout && exitList.none { it === insList[i] } && !ins.text.startsWith("Wjedź na")
                if (!drop) {
                    instructions.add(ins)
                } else if (instructions.isNotEmpty() && ins.timeMs > 0L) {
                    val prev = instructions[instructions.size - 1]
                    instructions[instructions.size - 1] = prev.copy(timeMs = prev.timeMs + ins.timeMs)
                }
            }
            attachExitNumbers(instructions, exitPoints)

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

    /** Dla każdego punktu trasy: czy odcinek zaczynający się w tym punkcie jest łącznikiem (rampą). */
    private fun linkFlags(arr: JSONArray?, n: Int): BooleanArray? {
        if (arr == null) return null
        val out = BooleanArray(n)
        for (i in 0 until arr.length()) {
            val item = arr.optJSONArray(i) ?: continue
            if (!item.optBoolean(2, false)) continue
            val from = item.optInt(0, 0).coerceAtLeast(0)
            val to = minOf(item.optInt(1, 0), n)
            for (k in from until to) out[k] = true
        }
        return out
    }

    /** Dla każdego punktu trasy: klasa drogi odcinka zaczynającego się w tym punkcie (np. "motorway"). */
    private fun classNames(arr: JSONArray?, n: Int): Array<String?>? {
        if (arr == null) return null
        val out = arrayOfNulls<String>(n)
        for (i in 0 until arr.length()) {
            val item = arr.optJSONArray(i) ?: continue
            val name = item.optString(2, "").lowercase()
            val from = item.optInt(0, 0).coerceAtLeast(0)
            val to = minOf(item.optInt(1, 0), n)
            for (k in from until to) out[k] = name
        }
        return out
    }

    /**
     * Zjazd z autostrady lub drogi ekspresowej. GraphHopper opisuje go jak zwykłe rozwidlenie
     * („Trzymaj się prawej strony na A7 i jedź N99…”). Rozpoznajemy zjazd na trzy sposoby:
     * 1) po danych drogi: po drodze klasy motorway/trunk zaczyna się łącznik (to działa dla KAŻDEGO zjazdu,
     *    niezależnie od tego, jak oznaczono go w OSM);
     * 2) serwer podał pole motorway_junction;
     * 3) tylko gdy serwer nie zwrócił danych drogi: pusta nazwa ulicy i znaki kierunkowe przy „keep left/right”.
     * Wtedy tekst brzmi: „Zjedź zjazdem w prawo na N99 w kierunku Den Helder, Den Oever”.
     * Zmieniamy tylko tekst (karta manewru i komenda głosowa); rodzaj manewru (strzałka) zostaje bez zmian.
     * Tekst ma „ na ” tylko raz, więc splitInstruction dzieli go poprawnie: „Zjedź zjazdem w prawo” | „N99 w kierunku…”.
     */
    private fun exitText(ins: JSONObject, sign: Int, link: BooleanArray?, cls: Array<String?>?): String? {
        val sideSigns = setOf(Sign.KEEP_LEFT, Sign.KEEP_RIGHT, Sign.SLIGHT_LEFT, Sign.SLIGHT_RIGHT, Sign.LEFT, Sign.RIGHT)
        if (sign !in sideSigns) return null
        val dest = ins.optString("street_destination", "").trim()
        val destRef = ins.optString("street_destination_ref", "").trim()
        val name = ins.optString("street_name", "").trim()
        val keep = sign == Sign.KEEP_LEFT || sign == Sign.KEEP_RIGHT
        val start = ins.optJSONArray("interval")?.optInt(0, 0) ?: 0
        val hasRoadData = link != null && cls != null
        // Po drodze szybkiej (autostrada / ekspresowa) zaczyna się łącznik
        val byRoadData = link != null && cls != null && start > 0 && start < link.size && link[start] && !link[start - 1] &&
                (cls[start - 1] == "motorway" || cls[start - 1] == "trunk")
        val byText = ins.has("motorway_junction") || (!hasRoadData && keep && name.isEmpty() && dest.isNotEmpty())
        if (!byRoadData && !byText) return null
        val side = if (sign < 0) "w lewo" else "w prawo"
        val target = if (destRef.isNotEmpty()) destRef else name
        val sb = StringBuilder("Zjedź zjazdem ").append(side)
        if (target.isNotEmpty()) sb.append(" na ").append(target)
        if (dest.isNotEmpty()) sb.append(" w kierunku ").append(dest)
        return sb.toString()
    }


    // ------------------------------------------------------------------
    // Krótkie instrukcje jak w Mapach Google
    // Format tekstu: „<polecenie> na <droga lub ulica> › <kierunek>”.
    // Polecenie służy głosowi („Za 300 metrów skręć w prawo”), karta pokazuje drogę (numer lub ulicę)
    // i kierunek mniejszym tekstem; strzałka mówi, w którą stronę. Patrz parseInstruction (GmNav.kt).
    // ------------------------------------------------------------------

    private val exitRefCache = java.util.concurrent.ConcurrentHashMap<String, String>()   // „52.1234,5.1234” -> numer zjazdu („” = brak numeru w OSM)
    private val exitLookupLock = kotlinx.coroutines.sync.Mutex()
    @Volatile private var exitLookupBlockedUntil = 0L

    /** Czy to zjazd z autostrady lub drogi ekspresowej (te same trzy kryteria co w exitText). */
    private fun isExitInstruction(ins: JSONObject, sign: Int, link: BooleanArray?, cls: Array<String?>?): Boolean {
        val sideSigns = setOf(Sign.KEEP_LEFT, Sign.KEEP_RIGHT, Sign.SLIGHT_LEFT, Sign.SLIGHT_RIGHT, Sign.LEFT, Sign.RIGHT)
        if (sign !in sideSigns) return false
        val dest = ins.optString("street_destination", "").trim()
        val name = ins.optString("street_name", "").trim()
        val keep = sign == Sign.KEEP_LEFT || sign == Sign.KEEP_RIGHT
        val start = ins.optJSONArray("interval")?.optInt(0, 0) ?: 0
        val hasRoadData = link != null && cls != null
        val byRoadData = link != null && cls != null && start > 0 && start < link.size && link[start] && !link[start - 1] &&
                (cls[start - 1] == "motorway" || cls[start - 1] == "trunk")
        val byText = ins.has("motorway_junction") || (!hasRoadData && keep && name.isEmpty() && dest.isNotEmpty())
        return byRoadData || byText
    }

    /**
     * Wjazd na autostradę lub drogę ekspresową: manewr boczny, po którym zaczyna się łącznik (rampa) klasy
     * motorway/trunk, a droga przed nim nie była autostradą. Wymaga danych drogi (road_class i road_class_link);
     * bez nich nie rozpoznajemy wjazdu i zostaje zwykły tekst manewru.
     */
    private fun isEntryInstruction(ins: JSONObject, sign: Int, link: BooleanArray?, cls: Array<String?>?): Boolean {
        val sideSigns = setOf(Sign.KEEP_LEFT, Sign.KEEP_RIGHT, Sign.SLIGHT_LEFT, Sign.SLIGHT_RIGHT, Sign.LEFT, Sign.RIGHT)
        if (sign !in sideSigns) return false
        if (link == null || cls == null) return false
        val start = ins.optJSONArray("interval")?.optInt(0, 0) ?: 0
        if (start <= 0 || start >= link.size || start >= cls.size) return false
        val prev = cls[start - 1]
        val now = cls[start]
        // Tylko pierwszy odcinek rampy: droga PRZED manewrem nie jest ani autostradą, ani łącznikiem.
        // Dzięki temu etykieta nie trafia na późniejsze „włączenie się” do ruchu na rampie lub autostradzie.
        return link[start] && !link[start - 1] && (now == "motorway" || now == "trunk") && prev != "motorway" && prev != "trunk"
    }

    private fun exitKey(p: GeoPoint) = String.format(java.util.Locale.US, "%.4f,%.4f", p.lat, p.lon)

    /**
     * Numery zjazdów trafiają do instrukcji bez czekania: te znane z pamięci od razu, resztę doczytuje wątek w tle
     * (trasa jest gotowa natychmiast, numer pojawia się na karcie, gdy Overpass odpowie).
     */
    private fun attachExitNumbers(instructions: List<Instruction>, exits: List<Pair<Int, GeoPoint>>) {
        if (exits.isEmpty()) return
        fun setExit(si: Int, no: String) { instructions.filter { it.startIndex == si }.forEach { it.exitNo = no } }
        val toFind = ArrayList<Pair<Int, GeoPoint>>()
        for ((si, p) in exits) {
            val v = exitRefCache[exitKey(p)]
            if (v == null) toFind.add(si to p) else if (v.isNotEmpty()) setExit(si, v)
        }
        if (toFind.isEmpty()) return
        // Własny scope: doczytywanie numerów ma przeżyć liczenie trasy (nie jest częścią jej korutyny)
        exitScope.launch {
            try {
                for ((si, no) in lookupExitNumbers(toFind)) setExit(si, no)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) { logIgnored("RouteApi", e) }
        }
    }

    private val exitScope = kotlinx.coroutines.CoroutineScope(
        kotlinx.coroutines.SupervisorJob() + kotlinx.coroutines.Dispatchers.IO
    )

    /**
     * Numery zjazdów z OSM (węzły highway=motorway_junction z tagiem ref), jednym zapytaniem na całą trasę.
     * Wyniki są zapamiętywane. Gdy Overpass nie odpowiada, na minutę rezygnujemy (trasa nie czeka),
     * a karta pokaże zjazd bez numeru. Zapytania z kilku rodzajów tras idą jedno po drugim, więc powtórzenia trafiają w pamięć.
     */
    private suspend fun lookupExitNumbers(exits: List<Pair<Int, GeoPoint>>): Map<Int, String> {
        if (exits.isEmpty()) return emptyMap()
        // Mutex zamiast synchronized: wewnątrz jest zapytanie sieciowe, które musi móc się zawiesić i dać anulować
        return exitLookupLock.withLock {
            val out = HashMap<Int, String>()
            val missing = ArrayList<Pair<Int, GeoPoint>>()
            fun key(p: GeoPoint) = exitKey(p)
            for ((idx, p) in exits) {
                val v = exitRefCache[key(p)]
                if (v == null) missing.add(idx to p) else if (v.isNotEmpty()) out[idx] = v
            }
            if (missing.isEmpty() || System.currentTimeMillis() < exitLookupBlockedUntil) return@withLock out
            try {
                val q = StringBuilder("[out:json][timeout:6];(")
                for ((_, p) in missing) {
                    q.append(String.format(java.util.Locale.US,
                        "node(around:300,%.6f,%.6f)[\"highway\"=\"motorway_junction\"];", p.lat, p.lon))
                }
                q.append(");out body;")
                val json = overpassFast(q.toString(), timeoutS = 6)
                val els = json.optJSONArray("elements") ?: JSONArray()
                val nodes = ArrayList<Triple<Double, Double, String>>()
                for (i in 0 until els.length()) {
                    val e = els.getJSONObject(i)
                    val ref = e.optJSONObject("tags")?.optString("ref", "")?.trim()?.substringBefore(';')?.trim() ?: ""
                    if (ref.isNotEmpty() && e.has("lat") && e.has("lon")) nodes.add(Triple(e.getDouble("lat"), e.getDouble("lon"), ref))
                }
                for ((idx, p) in missing) {
                    val best = nodes.minByOrNull { Geo.distance(p, GeoPoint(it.first, it.second)) }
                    val ref = if (best != null && Geo.distance(p, GeoPoint(best.first, best.second)) <= 300.0) best.third else ""
                    exitRefCache[key(p)] = ref
                    if (ref.isNotEmpty()) out[idx] = ref
                }
            } catch (e: Exception) {
                exitLookupBlockedUntil = System.currentTimeMillis() + 60_000
            }
            out
        }
    }

    private fun firstDestination(ins: JSONObject): String =
        ins.optString("street_destination", "").split(',', ';').firstOrNull()?.trim() ?: ""

    /**
     * Tekst manewru w stylu Map Google. Zwraca null, gdy nie znamy rodzaju manewru (wtedy zostaje tekst GraphHoppera).
     * Droga: numer (np. N99), a gdy go nie ma, nazwa ulicy. Kierunek: pierwsza miejscowość z tablic.
     */
    private fun conciseText(ins: JSONObject, sign: Int, isExit: Boolean, isEntry: Boolean = false, roundDir: Int? = null): String? {
        val ref = ins.optString("street_ref", "").trim()
        val name = ins.optString("street_name", "").trim()
        val destRef = ins.optString("street_destination_ref", "").trim()
        val dest = firstDestination(ins)
        val road = if (ref.isNotEmpty()) ref else name
        val left = sign < 0

        val lead: String
        var main: String? = road.ifEmpty { null }
        var sub: String? = dest.ifEmpty { null }
        when {
            isExit -> {
                val side = if (left) "w lewo" else "w prawo"
                lead = "Zjedź zjazdem $side"
                val target = if (destRef.isNotEmpty()) destRef else road
                main = target.ifEmpty { null }   // numer zjazdu dokłada karta, gdy już go znamy (Instruction.exitNo)
            }
            isEntry -> lead = ENTRY_LEAD   // droga (np. A7) idzie za „ na ”, a kierunek za „ › ”
            sign == Sign.ROUNDABOUT -> {
                lead = Roundabout.lead(ins.optInt("exit_number", 0), roundDir)
            }
            sign == Sign.LEFT -> lead = "Skręć w lewo"
            sign == Sign.RIGHT -> lead = "Skręć w prawo"
            sign == Sign.SLIGHT_LEFT -> lead = "Skręć lekko w lewo"
            sign == Sign.SLIGHT_RIGHT -> lead = "Skręć lekko w prawo"
            sign == Sign.SHARP_LEFT -> lead = "Skręć ostro w lewo"
            sign == Sign.SHARP_RIGHT -> lead = "Skręć ostro w prawo"
            sign == Sign.KEEP_LEFT -> lead = "Trzymaj się lewej strony"
            sign == Sign.KEEP_RIGHT -> lead = "Trzymaj się prawej strony"
            sign == Sign.U_TURN_LEFT || sign == Sign.U_TURN_RIGHT || sign == Sign.U_TURN_UNKNOWN -> {
                lead = "Zawróć"
                sub = null
            }
            else -> return null
        }
        val sb = StringBuilder(lead)
        if (main != null) sb.append(" na ").append(main)
        if (sub != null) sb.append(" › ").append(sub)
        return sb.toString()
    }

    // ------------------------------------------------------------------
    // Zapis trasy do pliku (wznowienie nawigacji po ubiciu procesu, także bez sieci)
    // ------------------------------------------------------------------

    /** Cała trasa jako JSON (punkty jako płaska tablica lat, lon, lat, lon…, żeby plik był mały). */
    fun serialize(r: RouteResult): String {
        val pts = JSONArray()
        r.points.forEach { pts.put(it.lat).put(it.lon) }
        val ins = JSONArray()
        r.instructions.forEach {
            ins.put(JSONArray().put(it.text).put(it.sign).put(it.distanceM).put(it.startIndex).put(it.timeMs).put(it.exitNo ?: ""))
        }
        val lim = JSONArray()
        r.speedLimits.forEach { lim.put(JSONArray().put(it.fromIndex).put(it.toIndex).put(it.kmh)) }
        return JSONObject().put("v", 1).put("d", r.distanceM).put("t", r.timeMs)
            .put("p", pts).put("i", ins).put("l", lim).toString()
    }

    /** Odczyt trasy zapisanej przez [serialize]; null, gdy plik jest uszkodzony albo w innym formacie. */
    fun deserialize(text: String): RouteResult? = try {
        val o = JSONObject(text)
        if (o.optInt("v", 0) != 1) null else {
            val pa = o.getJSONArray("p")
            val points = (0 until pa.length() / 2).map { GeoPoint(pa.getDouble(2 * it), pa.getDouble(2 * it + 1)) }
            val ia = o.getJSONArray("i")
            val instructions = (0 until ia.length()).map { k ->
                val a = ia.getJSONArray(k)
                Instruction(a.getString(0), a.getInt(1), a.getDouble(2), a.getInt(3), a.optLong(4, 0L))
                    .also { ins -> a.optString(5, "").takeIf { it.isNotEmpty() }?.let { ins.exitNo = it } }
            }
            val la = o.getJSONArray("l")
            val limits = (0 until la.length()).map { k ->
                val a = la.getJSONArray(k)
                SpeedInterval(a.getInt(0), a.getInt(1), a.getInt(2))
            }
            if (points.size < 2) null else RouteResult(points, o.getDouble("d"), o.getLong("t"), instructions, limits)
        }
    } catch (e: Exception) {
        null
    }

    /**
     * Reguły profilu „Najszybsza” (warunek → mnożnik priorytetu). Sprawdzone na serwerze: trasy dłuższe najwyżej
     * o ok. 1 minutę, a odcinków bocznymi drogami do kilku kilometrów mniej.
     */
    internal val FASTEST_RULES: List<Pair<String, String>> = listOf(
        "road_class == SECONDARY" to "0.9",
        "road_class == TERTIARY" to "0.6",
        "road_class == UNCLASSIFIED" to "0.4",
        "road_class == RESIDENTIAL || road_class == LIVING_STREET" to "0.3",
        // Przez wioski i miasta tylko drogą główną
        "urban_density != RURAL && road_class != MOTORWAY && road_class != TRUNK && road_class != PRIMARY" to "0.8"
    )

    /**
     * Zakazy wjazdu (wszystkie profile): drogi z zakazem, tylko dla rolników albo leśne są praktycznie wykluczone
     * (nie zero, żeby dało się dojechać do celu leżącego właśnie tam), tylko dla klientów: mocno zniechęcone.
     */
    internal val ACCESS_RULES: List<Pair<String, String>> = listOf(
        "road_access == NO || road_access == AGRICULTURAL || road_access == FORESTRY" to "0.01",
        "road_access == CUSTOMERS" to "0.1"
    )

    private fun rule(condition: String, multiplyBy: String) =
        JSONObject().put("if", condition).put("multiply_by", multiplyBy)
}