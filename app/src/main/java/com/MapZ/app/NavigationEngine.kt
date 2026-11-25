package com.MapZ.app

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

// ---------------------------------------------------------------------------
// Proste typy danych używane w całej aplikacji
// ---------------------------------------------------------------------------

/** Punkt na mapie: szerokość (lat) i długość (lon) geograficzna. */
data class GeoPoint(val lat: Double, val lon: Double)

/** Jeden manewr z GraphHoppera, np. "Skręć w lewo w Dorpsstraat". */
data class Instruction(
    val text: String,
    val sign: Int,          // rodzaj manewru (lewo, prawo, rondo, cel...)
    val distanceM: Double,  // długość odcinka po tym manewrze
    val startIndex: Int     // numer punktu trasy, w którym jest manewr
) {
    /** Numer zjazdu z autostrady. Doczytywany z OSM w tle, więc może się pojawić już po wyznaczeniu trasy. */
    @Volatile var exitNo: String? = null
}

/** Ograniczenie prędkości na odcinku trasy (od punktu do punktu). */
data class SpeedInterval(val fromIndex: Int, val toIndex: Int, val kmh: Int)

/** Cała trasa z serwera. */
data class RouteResult(
    val points: List<GeoPoint>,
    val distanceM: Double,
    val timeMs: Long,
    val instructions: List<Instruction>,
    val speedLimits: List<SpeedInterval> = emptyList()
)

/**
 * Niebezpieczny zakręt wykryty z kształtu trasy.
 * direction: -1 = w lewo, +1 = w prawo. radiusM: najmniejszy promień łuku.
 * tightening: łuk zacieśnia się (na końcu jest ostrzejszy niż na początku).
 */
data class Curve(
    val startAlongM: Double,
    val endAlongM: Double,
    val direction: Int,
    val radiusM: Double,
    val angleDeg: Double,
    val tightening: Boolean
) {
    val verySharp get() = radiusM < 30
    fun describe(): String {
        val side = if (direction < 0) "w lewo" else "w prawo"
        return when {
            tightening -> "zacieśniający się zakręt $side"
            verySharp -> "bardzo ostry zakręt $side"
            else -> "ostry zakręt $side"
        }
    }
}

/** Stan jazdy po trasie w danej chwili. */
data class NavProgress(
    val distanceToRouteM: Double,     // jak daleko jesteśmy od linii trasy
    val remainingM: Double,           // ile zostało do celu
    val remainingTimeMs: Long,        // szacowany czas do celu
    val nextInstruction: Instruction?,// najbliższy manewr przed nami
    val distanceToNextM: Double,      // odległość do tego manewru
    val arrived: Boolean,
    val thenInstruction: Instruction? = null, // manewr zaraz po następnym ("Potem…")
    val thenDistanceM: Double = 0.0,          // ile metrów dalej niż następny manewr jest ten kolejny
    val speedLimitKmh: Int? = null,           // ograniczenie prędkości tam, gdzie jesteś
    val alongM: Double = 0.0,                 // ile przejechano od startu trasy
    val nextCurve: Curve? = null,             // najbliższy niebezpieczny zakręt przed nami
    val distanceToCurveM: Double = 0.0,
    val stopDistanceM: Double? = null,        // odległość do najbliższego przystanku pośredniego (np. dodanej stacji)
    val stopTimeMs: Long = 0L,                // szacowany czas do tego przystanku
    val stopPointIndex: Int = -1              // numer punktu trasy, w którym jest ten przystanek
)

// Kody manewrów GraphHoppera
object Sign {
    const val U_TURN_UNKNOWN = -98
    const val U_TURN_LEFT = -8
    const val KEEP_LEFT = -7
    const val SHARP_LEFT = -3
    const val LEFT = -2
    const val SLIGHT_LEFT = -1
    const val CONTINUE = 0
    const val SLIGHT_RIGHT = 1
    const val RIGHT = 2
    const val SHARP_RIGHT = 3
    const val FINISH = 4
    const val VIA_REACHED = 5
    const val ROUNDABOUT = 6
    const val KEEP_RIGHT = 7
    const val U_TURN_RIGHT = 8

    fun arrow(sign: Int): String = when (sign) {
        SHARP_LEFT -> "↙"
        LEFT -> "⬅"
        SLIGHT_LEFT, KEEP_LEFT -> "↖"
        SLIGHT_RIGHT, KEEP_RIGHT -> "↗"
        RIGHT -> "➡"
        SHARP_RIGHT -> "↘"
        U_TURN_LEFT, U_TURN_RIGHT, U_TURN_UNKNOWN -> "↩"
        ROUNDABOUT -> "⟳"
        FINISH -> "🏁"
        VIA_REACHED -> "📍"
        else -> "⬆"
    }
}

// ---------------------------------------------------------------------------
// Geometria
// ---------------------------------------------------------------------------

object Geo {
    private const val EARTH_RADIUS_M = 6_371_000.0
    private const val M_PER_DEG = 111_320.0

    /** Odległość w metrach między dwoma punktami. */
    fun distance(a: GeoPoint, b: GeoPoint): Double {
        val dLat = Math.toRadians(b.lat - a.lat)
        val dLon = Math.toRadians(b.lon - a.lon)
        val h = sin(dLat / 2) * sin(dLat / 2) +
                cos(Math.toRadians(a.lat)) * cos(Math.toRadians(b.lat)) *
                sin(dLon / 2) * sin(dLon / 2)
        return 2 * EARTH_RADIUS_M * atan2(sqrt(h), sqrt(1 - h))
    }

    /** Kierunek z punktu a do b w stopniach (0 = północ, 90 = wschód). */
    fun bearing(a: GeoPoint, b: GeoPoint): Double {
        val lat1 = Math.toRadians(a.lat)
        val lat2 = Math.toRadians(b.lat)
        val dLon = Math.toRadians(b.lon - a.lon)
        val y = sin(dLon) * cos(lat2)
        val x = cos(lat1) * sin(lat2) - sin(lat1) * cos(lat2) * cos(dLon)
        return (Math.toDegrees(atan2(y, x)) + 360) % 360
    }

    /**
     * Rzutuje punkt p na odcinek a-b.
     * Zwraca parę: (t = położenie na odcinku od 0 do 1, odległość od odcinka w metrach).
     */
    fun projectOnSegment(p: GeoPoint, a: GeoPoint, b: GeoPoint): Pair<Double, Double> {
        val cosLat = cos(Math.toRadians(p.lat))
        val ax = (a.lon - p.lon) * cosLat * M_PER_DEG
        val ay = (a.lat - p.lat) * M_PER_DEG
        val bx = (b.lon - p.lon) * cosLat * M_PER_DEG
        val by = (b.lat - p.lat) * M_PER_DEG
        val dx = bx - ax
        val dy = by - ay
        val len2 = dx * dx + dy * dy
        val t = if (len2 == 0.0) 0.0 else ((-ax * dx - ay * dy) / len2).coerceIn(0.0, 1.0)
        val px = ax + t * dx
        val py = ay + t * dy
        return t to sqrt(px * px + py * py)
    }
}

// ---------------------------------------------------------------------------
// Silnik nawigacji: gdzie jestem na trasie i jaki manewr jest następny
// ---------------------------------------------------------------------------

class NavigationEngine(val route: RouteResult, computeCurves: Boolean = true) {

    private companion object {
        const val THEN_MAX_GAP_M = 1500.0   // „Potem…” pokazujemy, gdy kolejny manewr jest najwyżej tyle za następnym
        const val WRONG_WAY_DEG = 100.0     // odcinek skręcony o więcej niż tyle stopni względem kierunku jazdy uznajemy za „w złą stronę”
        const val MAX_AVG_MS = 110.0 / 3.6  // górna granica średniej prędkości do szacowania czasu (m/s)
        const val WRONG_WAY_PENALTY_M = 50.0 // o tyle „oddalamy” taki odcinek przy wyborze najlepszego dopasowania
    }

    private val pts = route.points
    private val cum = DoubleArray(pts.size)   // odległość od startu do każdego punktu
    val totalM: Double
    private var lastSegment = 0

    /** Niebezpieczne zakręty na całej trasie (liczone raz, przy tworzeniu). */
    val curves: List<Curve>

    init {
        for (i in 1 until pts.size) {
            cum[i] = cum[i - 1] + Geo.distance(pts[i - 1], pts[i])
        }
        totalM = if (pts.isEmpty()) 0.0 else cum[pts.size - 1]
        curves = if (!computeCurves) emptyList() else try { detectCurves() } catch (e: Exception) { emptyList() }
    }

    /** Odległość od startu trasy do punktu o danym numerze. */
    fun alongOfIndex(index: Int): Double = cum[index.coerceIn(0, cum.size - 1)]

    /** Limit prędkości (km/h) w miejscu o danej odległości od startu, jeśli znany. */
    fun limitAt(distanceM: Double): Double? {
        if (pts.size < 2) return null
        val seg = segmentFor(distanceM.coerceIn(0.0, totalM))
        return route.speedLimits.firstOrNull { seg >= it.fromIndex && seg < it.toIndex }?.kmh?.toDouble()
    }

    /** Punkty trasy między dwiema odległościami od startu (np. odcinek zakrętu do podświetlenia). */
    fun segment(fromM: Double, toM: Double): List<GeoPoint> {
        val a = fromM.coerceIn(0.0, totalM)
        val b = toM.coerceIn(0.0, totalM)
        if (b <= a) return emptyList()
        val n = ((b - a) / 5.0).toInt().coerceAtLeast(2)
        return (0..n).map { i -> pointAlong(a + (b - a) * i / n) }
    }

    /**
     * Wykrywanie ostrych zakrętów: trasę próbkujemy co 5 m i liczymy,
     * o ile zmienia się kierunek na odcinku 60 m. Duża zmiana = mały promień = ostry zakręt.
     * Pomijamy skrzyżowania i ronda (tam i tak jest komunikat o manewrze).
     */
    private fun detectCurves(): List<Curve> {
        if (pts.size < 3 || totalM < 80) return emptyList()
        val step = 5.0
        val n = (totalM / step).toInt()
        val samples = (0..n).map { pointAlong(it * step) }
        val headings = (0 until samples.size - 1).map { Geo.bearing(samples[it], samples[it + 1]) }
        if (headings.size < 14) return emptyList()

        val w = 6 // 6 próbek = 30 m w każdą stronę
        val windowM = 2 * w * step
        val turn = DoubleArray(headings.size)
        for (i in w until headings.size - w) {
            var d = headings[i + w] - headings[i - w]
            while (d > 180) d -= 360
            while (d < -180) d += 360
            turn[i] = d
        }

        // Miejsca manewrów (skrzyżowania, ronda) do pominięcia
        val maneuverAlongs = route.instructions
            .filter { it.sign != Sign.CONTINUE && it.sign != Sign.FINISH && it.startIndex < cum.size }
            .map { Pair(cum[it.startIndex], if (it.sign == Sign.ROUNDABOUT) 70.0 else 30.0) }

        val result = mutableListOf<Curve>()
        var i = w
        while (i < headings.size - w) {
            val radius = if (turn[i] == 0.0) Double.MAX_VALUE else windowM / Math.toRadians(kotlin.math.abs(turn[i]))
            if (radius < 60) {
                val dir = if (turn[i] > 0) 1 else -1
                val start = i
                var minRadius = radius
                var j = i
                while (j < headings.size - w && turn[j] * dir > 0) {
                    val r = windowM / Math.toRadians(kotlin.math.abs(turn[j]).coerceAtLeast(0.001))
                    if (r < minRadius) minRadius = r
                    if (r >= 60 && j - start > 2) break
                    j++
                }
                val startAlong = (start - w) * step
                val endAlong = (j + w) * step
                val length = j - start
                // Zacieśnianie: w drugiej połowie łuku zakręca wyraźnie mocniej niż w pierwszej
                val tightening = length >= 8 && run {
                    val half = start + length / 2
                    val first = (start until half).map { kotlin.math.abs(turn[it]) }.average()
                    val second = (half until j).map { kotlin.math.abs(turn[it]) }.average()
                    second > first * 1.6
                }
                var totalAngle = 0.0
                for (k in start until minOf(j + 1, headings.size - 1)) {
                    var d = headings[k + 1] - headings[k]
                    while (d > 180) d -= 360
                    while (d < -180) d += 360
                    totalAngle += d
                }
                val atManeuver = maneuverAlongs.any { (a, margin) ->
                    a in (startAlong - margin)..(endAlong + margin)
                }
                if (!atManeuver && kotlin.math.abs(totalAngle) >= 45) {
                    result.add(Curve(startAlong, endAlong, dir, minRadius, kotlin.math.abs(totalAngle), tightening))
                }
                i = j + 1
            } else {
                i++
            }
        }
        return result
    }

    /** distance = prawdziwa odległość od trasy (do wykrywania zjechania), score = odległość z karą za zły kierunek (do wyboru odcinka). */
    private data class Match(val segment: Int, val t: Double, val distance: Double, val score: Double)

    /**
     * Kara (w metrach) za odcinek trasy biegnący w przeciwną stronę niż jedziemy.
     * Dzięki temu na trasach, które się przecinają lub wracają tą samą drogą, nie "przeskakujemy" na zły odcinek.
     * Bez kary, gdy nie znamy kierunku jazdy albo odcinek jest zbyt krótki, by mieć wiarygodny kierunek.
     */
    private fun headingPenalty(segment: Int, heading: Double?): Double {
        if (heading == null) return 0.0
        if (cum[segment + 1] - cum[segment] < 3.0) return 0.0
        val segBearing = Geo.bearing(pts[segment], pts[segment + 1])
        val diff = kotlin.math.abs(((segBearing - heading + 540.0) % 360.0) - 180.0)
        return if (diff > WRONG_WAY_DEG) WRONG_WAY_PENALTY_M else 0.0
    }

    private fun search(p: GeoPoint, from: Int, to: Int, heading: Double?): Match {
        var best = Match(from, 0.0, Double.MAX_VALUE, Double.MAX_VALUE)
        for (i in from..to) {
            val (t, d) = Geo.projectOnSegment(p, pts[i], pts[i + 1])
            val score = d + headingPenalty(i, heading)
            if (score < best.score) best = Match(i, t, d, score)
        }
        return best
    }

    /**
     * Wywoływane przy każdej nowej pozycji GPS.
     * [heading] to kierunek jazdy w stopniach (0 = północ) albo null, gdy nie jest znany lub wiarygodny.
     */
    fun update(p: GeoPoint, heading: Double? = null): NavProgress {
        if (pts.size < 2) {
            return NavProgress(0.0, 0.0, 0, null, 0.0, arrived = true)
        }
        val lastIndex = pts.size - 2

        // Najpierw szukamy blisko miejsca, w którym byliśmy ostatnio (szybko i bez skoków)
        var best = search(p, max(0, lastSegment - 3), min(lastIndex, lastSegment + 300), heading)
        // Jeśli to daleko, przeszukujemy całą trasę
        if (best.distance > 100) {
            val all = search(p, 0, lastIndex, heading)
            if (all.score < best.score) best = all
        }
        lastSegment = best.segment

        val along = cum[best.segment] + best.t * (cum[best.segment + 1] - cum[best.segment])
        val remaining = max(0.0, totalM - along)

        // Następny manewr przed nami (pomijamy zwykłe "jedź dalej")
        val ahead = route.instructions.filter {
            it.sign != Sign.CONTINUE && it.startIndex < cum.size && cum[it.startIndex] > along + 2
        }
        val next = ahead.getOrNull(0)
        val toNext = if (next == null) remaining else max(0.0, cum[next.startIndex] - along)

        // "Potem…": pokazujemy tylko, gdy kolejny manewr jest blisko po następnym
        val after = ahead.getOrNull(1)
        val gap = if (next != null && after != null) cum[after.startIndex] - cum[next.startIndex] else 0.0
        val then = if (next != null && after != null && gap < THEN_MAX_GAP_M) after else null

        // Ograniczenie prędkości na bieżącym odcinku
        val limit = route.speedLimits.firstOrNull {
            best.segment >= it.fromIndex && best.segment < it.toIndex
        }?.kmh

        // Czas proporcjonalnie do dystansu, ale nie krócej niż przy stałych 110 km/h (inaczej 2 km do celu pokazywało "0 min")
        val remainingTime = if (totalM > 0) {
            maxOf((route.timeMs * (remaining / totalM)).toLong(), (remaining / MAX_AVG_MS).toLong() * 1000L)
        } else 0L

        // Najbliższy przystanek pośredni przed nami (np. dodana stacja): licznik pokazuje najpierw drogę do niego,
        // a po wyjechaniu z przystanku pozostałą część trasy
        val via = route.instructions.firstOrNull {
            it.sign == Sign.VIA_REACHED && it.startIndex < cum.size && cum[it.startIndex] > along + 2
        }
        val viaDist = if (via != null) cum[via.startIndex] - along else null
        val viaTime = if (viaDist != null && totalM > 0) (route.timeMs * (viaDist / totalM)).toLong() else 0L

        // Najbliższy niebezpieczny zakręt przed nami (do 800 m)
        val curve = curves.firstOrNull { it.startAlongM > along - 5 && it.startAlongM - along < 800 }

        return NavProgress(
            distanceToRouteM = best.distance,
            remainingM = remaining,
            remainingTimeMs = remainingTime,
            nextInstruction = next,
            distanceToNextM = toNext,
            arrived = remaining < 25,
            thenInstruction = then,
            thenDistanceM = if (then != null) gap else 0.0,
            speedLimitKmh = limit,
            alongM = along,
            nextCurve = curve,
            distanceToCurveM = if (curve == null) 0.0 else max(0.0, curve.startAlongM - along),
            stopDistanceM = viaDist,
            stopTimeMs = viaTime,
            stopPointIndex = via?.startIndex ?: -1
        )
    }

    /**
     * Indeks odcinka, na którym leży odległość d (wyszukiwanie binarne po skumulowanych odległościach).
     * Zamiast przechodzić całą trasę od początku (wolno przy długich trasach), dzielimy przedział na pół.
     */
    private fun segmentFor(d: Double): Int {
        var lo = 0
        var hi = pts.size - 2
        while (lo < hi) {
            val mid = (lo + hi + 1) ushr 1
            if (cum[mid] <= d) lo = mid else hi = mid - 1
        }
        return lo
    }

    /** Punkt leżący na trasie w podanej odległości od startu (do symulacji jazdy). */
    fun pointAlong(distanceM: Double): GeoPoint {
        if (pts.size < 2) return pts.firstOrNull() ?: GeoPoint(0.0, 0.0)
        val d = distanceM.coerceIn(0.0, totalM)
        val i = segmentFor(d)
        val segLen = cum[i + 1] - cum[i]
        val t = if (segLen == 0.0) 0.0 else (d - cum[i]) / segLen
        val a = pts[i]
        val b = pts[i + 1]
        return GeoPoint(a.lat + (b.lat - a.lat) * t, a.lon + (b.lon - a.lon) * t)
    }

    /** Kierunek jazdy w podanej odległości od startu (do symulacji jazdy). */
    fun bearingAlong(distanceM: Double): Double {
        if (pts.size < 2) return 0.0
        val d = distanceM.coerceIn(0.0, totalM)
        val i = segmentFor(d)
        return Geo.bearing(pts[i], pts[i + 1])
    }
}

// ---------------------------------------------------------------------------
// Kiedy i co powiedzieć głosem
// ---------------------------------------------------------------------------

class AnnouncementPlanner {

    // dla każdego manewru: najwyższy etap, który już został powiedziany
    private val announced = mutableMapOf<Int, Int>()

    /**
     * Dwie krótkie zapowiedzi na manewr: z wyprzedzeniem (do 600 m) i tuż przed nim (60 m).
     * Bez nazw ulic, żeby komunikaty były krótkie, np. „Za 300 metrów skręć w lewo”.
     */
    fun check(progress: NavProgress, speedMs: Double = 0.0): String? {
        val ins = progress.nextInstruction ?: return null
        val d = progress.distanceToNextM

        // Im szybciej jedziesz, tym wcześniej mówimy: ok. 4,5 s przed manewrem i ok. 30 s wcześniej
        val nearAt = maxOf(80.0, speedMs * 4.5)
        val earlyAt = minOf(1500.0, maxOf(800.0, speedMs * 30.0))
        val stage = when {
            d <= nearAt -> 2      // teraz
            d <= earlyAt -> 1     // z wyprzedzeniem
            else -> 0
        }
        if (stage == 0) return null

        val previous = announced[ins.startIndex] ?: 0
        if (stage <= previous) return null
        announced[ins.startIndex] = stage

        val action = when (ins.sign) {
            Sign.FINISH -> "cel"
            Sign.VIA_REACHED -> "punkt pośredni"
            else -> {
                val base = (parseInstruction(ins.text).lead ?: ins.text).replaceFirstChar { it.lowercase() }
                val no = ins.exitNo
                if (no != null && base.startsWith("zjedź zjazdem")) "$base, numer $no" else base
            }
        }

        return if (stage == 2) {
            if (ins.sign == Sign.FINISH) "Cel przed Tobą" else action.replaceFirstChar { it.uppercase() }
        } else {
            "Za ${spokenDistance(d)} $action"
        }
    }

    private fun spokenDistance(meters: Double): String {
        if (meters >= 1250) return "półtora kilometra"
        if (meters >= 950) return "1 kilometr"
        val step = if (meters > 250) 100 else 50
        val rounded = max(step, ((meters / step).roundToInt() * step))
        return "$rounded metrów"
    }
}

/** Tekst odległości na ekran, np. "350 m" albo "2,4 km". */
fun formatDistanceShort(meters: Double): String =
    if (meters < 995) {   // od 995 m zaokrąglenie do 10 m dałoby „1000 m”, więc od razu pokazujemy km
        "${((meters / 10).roundToInt() * 10)} m"
    } else {
        String.format(java.util.Locale.US, "%.1f km", meters / 1000).replace('.', ',')
    }