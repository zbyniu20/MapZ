package com.motonav.app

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
)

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

/** Stan jazdy po trasie w danej chwili. */
data class NavProgress(
    val distanceToRouteM: Double,     // jak daleko jesteśmy od linii trasy
    val remainingM: Double,           // ile zostało do celu
    val remainingTimeMs: Long,        // szacowany czas do celu
    val nextInstruction: Instruction?,// najbliższy manewr przed nami
    val distanceToNextM: Double,      // odległość do tego manewru
    val arrived: Boolean,
    val thenInstruction: Instruction? = null, // manewr zaraz po następnym ("Potem…")
    val speedLimitKmh: Int? = null            // ograniczenie prędkości tam, gdzie jesteś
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

class NavigationEngine(val route: RouteResult) {

    private val pts = route.points
    private val cum = DoubleArray(pts.size)   // odległość od startu do każdego punktu
    val totalM: Double
    private var lastSegment = 0

    init {
        for (i in 1 until pts.size) {
            cum[i] = cum[i - 1] + Geo.distance(pts[i - 1], pts[i])
        }
        totalM = if (pts.isEmpty()) 0.0 else cum[pts.size - 1]
    }

    private data class Match(val segment: Int, val t: Double, val distance: Double)

    private fun search(p: GeoPoint, from: Int, to: Int): Match {
        var best = Match(from, 0.0, Double.MAX_VALUE)
        for (i in from..to) {
            val (t, d) = Geo.projectOnSegment(p, pts[i], pts[i + 1])
            if (d < best.distance) best = Match(i, t, d)
        }
        return best
    }

    /** Wywoływane przy każdej nowej pozycji GPS. */
    fun update(p: GeoPoint): NavProgress {
        if (pts.size < 2) {
            return NavProgress(0.0, 0.0, 0, null, 0.0, arrived = true)
        }
        val lastIndex = pts.size - 2

        // Najpierw szukamy blisko miejsca, w którym byliśmy ostatnio (szybko i bez skoków)
        var best = search(p, max(0, lastSegment - 3), min(lastIndex, lastSegment + 300))
        // Jeśli to daleko, przeszukujemy całą trasę
        if (best.distance > 100) {
            val all = search(p, 0, lastIndex)
            if (all.distance < best.distance) best = all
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
        val then = if (next != null && after != null &&
            cum[after.startIndex] - cum[next.startIndex] < 400) after else null

        // Ograniczenie prędkości na bieżącym odcinku
        val limit = route.speedLimits.firstOrNull {
            best.segment >= it.fromIndex && best.segment < it.toIndex
        }?.kmh

        val remainingTime = if (totalM > 0) (route.timeMs * (remaining / totalM)).toLong() else 0L

        return NavProgress(
            distanceToRouteM = best.distance,
            remainingM = remaining,
            remainingTimeMs = remainingTime,
            nextInstruction = next,
            distanceToNextM = toNext,
            arrived = remaining < 25,
            thenInstruction = then,
            speedLimitKmh = limit
        )
    }

    /** Punkt leżący na trasie w podanej odległości od startu (do symulacji jazdy). */
    fun pointAlong(distanceM: Double): GeoPoint {
        if (pts.size < 2) return pts.firstOrNull() ?: GeoPoint(0.0, 0.0)
        val d = distanceM.coerceIn(0.0, totalM)
        var i = 0
        while (i < pts.size - 2 && cum[i + 1] < d) i++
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
        var i = 0
        while (i < pts.size - 2 && cum[i + 1] < d) i++
        return Geo.bearing(pts[i], pts[i + 1])
    }
}

// ---------------------------------------------------------------------------
// Kiedy i co powiedzieć głosem
// ---------------------------------------------------------------------------

class AnnouncementPlanner {

    // dla każdego manewru: najwyższy etap, który już został powiedziany
    private val announced = mutableMapOf<Int, Int>()

    /** Zwraca zdanie do wypowiedzenia albo null, jeśli teraz nic nie mówimy. */
    fun check(progress: NavProgress): String? {
        val ins = progress.nextInstruction ?: return null
        val d = progress.distanceToNextM

        val stage = when {
            d <= 40 -> 3      // teraz
            d <= 250 -> 2     // za chwilę
            d <= 1000 -> 1    // z wyprzedzeniem
            else -> 0
        }
        if (stage == 0) return null

        val previous = announced[ins.startIndex] ?: 0
        if (stage <= previous) return null
        announced[ins.startIndex] = stage

        val action = when (ins.sign) {
            Sign.FINISH -> "cel podróży"
            Sign.VIA_REACHED -> "punkt pośredni"
            else -> ins.text.replaceFirstChar { it.lowercase() }
        }

        return if (stage == 3) {
            if (ins.sign == Sign.FINISH) "Dojeżdżasz do celu" else ins.text
        } else {
            "Za ${spokenDistance(d)}, $action"
        }
    }

    private fun spokenDistance(meters: Double): String {
        return if (meters >= 950) {
            "1 kilometr"
        } else {
            val step = if (meters > 250) 100 else 50
            val rounded = max(step, ((meters / step).roundToInt() * step))
            "$rounded metrów"
        }
    }
}

/** Tekst odległości na ekran, np. "350 m" albo "2,4 km". */
fun formatDistanceShort(meters: Double): String =
    if (meters < 1000) {
        "${((meters / 10).roundToInt() * 10)} m"
    } else {
        String.format("%.1f km", meters / 1000).replace('.', ',')
    }
