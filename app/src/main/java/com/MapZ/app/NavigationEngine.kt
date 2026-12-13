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
    val startIndex: Int,    // numer punktu trasy, w którym jest manewr
    val timeMs: Long = 0L   // czas przejazdu odcinka po tym manewrze (pole `time` z GraphHoppera); 0 = nieznany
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
    val stopPointIndex: Int = -1,             // numer punktu trasy, w którym jest ten przystanek
    val nextTimeMs: Long = 0L                 // czas do następnego manewru wg czasów z trasy; 0 = nieznany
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
        const val THEN_MAX_GAP_M = 400.0    // „Potem…” pokazujemy, gdy kolejny manewr jest najwyżej tyle za następnym (poza tym ukryte)
        const val LIMIT_LOOKAHEAD_M = 20.0   // o tyle metrów przed granicą odcinka zmienia się pokazywane ograniczenie
        const val WRONG_WAY_DEG = 100.0     // odcinek skręcony o więcej niż tyle stopni względem kierunku jazdy uznajemy za „w złą stronę”
        const val MAX_AVG_MS = 110.0 / 3.6  // górna granica średniej prędkości do szacowania czasu (m/s)
        const val WRONG_WAY_PENALTY_M = 50.0 // o tyle „oddalamy” taki odcinek przy wyborze najlepszego dopasowania
    }

    private val pts = route.points
    private val cum = DoubleArray(pts.size)   // odległość od startu do każdego punktu
    val totalM: Double
    private var lastSegment = 0

    // Czas z instrukcji GraphHoppera (pole `time`): skumulowany czas na początku każdej instrukcji i jej położenie na trasie.
    // Dzięki temu czas do celu liczymy interpolacją po przejechanym dystansie, a nie proporcją długości
    // (na autostradzie i w mieście średnie prędkości są bardzo różne).
    private var instrAlong = DoubleArray(0)
    private var instrCumTimeMs = LongArray(0)
    private var instrTimeMs = LongArray(0)
    private var instrTotalTimeMs = 0L

    /** Niebezpieczne zakręty na całej trasie (liczone raz, przy tworzeniu). */
    val curves: List<Curve>

    init {
        for (i in 1 until pts.size) {
            cum[i] = cum[i - 1] + Geo.distance(pts[i - 1], pts[i])
        }
        totalM = if (pts.isEmpty()) 0.0 else cum[pts.size - 1]
        buildTimeTable()
        curves = if (!computeCurves) emptyList() else try { detectCurves() } catch (e: Exception) { emptyList() }
    }

    /** Tabela czasów z instrukcji; zostaje pusta (czas z proporcji dystansu), gdy instrukcje nie mają czasów albo są niespójne. */
    private fun buildTimeTable() {
        val ins = route.instructions
        if (pts.size < 2 || ins.isEmpty() || ins.all { it.timeMs <= 0L }) return
        var prevIdx = -1
        for (i in ins) {
            if (i.startIndex < 0 || i.startIndex >= pts.size || i.startIndex < prevIdx) return
            prevIdx = i.startIndex
        }
        instrAlong = DoubleArray(ins.size) { cum[ins[it].startIndex] }
        instrTimeMs = LongArray(ins.size) { ins[it].timeMs.coerceAtLeast(0L) }
        instrCumTimeMs = LongArray(ins.size)
        var acc = 0L
        for (k in ins.indices) {
            instrCumTimeMs[k] = acc
            acc += instrTimeMs[k]
        }
        instrTotalTimeMs = acc
    }

    /** Czas jazdy od startu trasy do miejsca [along] (ms). */
    private fun elapsedTimeAt(along: Double): Long {
        if (instrTotalTimeMs <= 0L) return if (totalM > 0) (route.timeMs * (along / totalM)).toLong() else 0L
        var lo = -1
        var hi = instrAlong.size - 1
        while (lo < hi) {   // ostatnia instrukcja, która zaczyna się nie dalej niż [along]
            val mid = (lo + hi + 1) ushr 1
            if (instrAlong[mid] <= along) lo = mid else hi = mid - 1
        }
        if (lo < 0) return 0L
        val segEnd = if (lo + 1 < instrAlong.size) instrAlong[lo + 1] else totalM
        val len = segEnd - instrAlong[lo]
        val frac = if (len > 0.0) ((along - instrAlong[lo]) / len).coerceIn(0.0, 1.0) else 0.0
        return instrCumTimeMs[lo] + (instrTimeMs[lo] * frac).toLong()
    }

    /** Czas jazdy z miejsca [along] do końca trasy (ms). */
    fun remainingTimeAt(along: Double): Long {
        val total = if (instrTotalTimeMs > 0L) instrTotalTimeMs else route.timeMs
        return (total - elapsedTimeAt(along)).coerceAtLeast(0L)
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

    /**
     * Miejsca manewrów (skrzyżowania, ronda): para (odległość od startu, margines w m). Skręt na skrzyżowaniu wygląda w
     * geometrii jak ostry łuk, więc wykrywanie zakrętów (też wstęga w aucie) pomija łuki, które na nie wypadają.
     */
    val maneuverZones: List<Pair<Double, Double>> by lazy {
        route.instructions
            .filter { it.sign != Sign.CONTINUE && it.sign != Sign.FINISH && it.startIndex < cum.size }
            .map { Pair(cum[it.startIndex], if (it.sign == Sign.ROUNDABOUT) 70.0 else 30.0) }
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
     * [skipFullSearch] = true (np. w trakcie przeliczania trasy) pomija kosztowne przeszukanie całej trasy: zostaje szukanie blisko ostatniego miejsca.
     * Trasa krótsza niż 2 punkty nie daje „dojechałeś” (to brak trasy, a nie cel).
     */
    fun update(p: GeoPoint, heading: Double? = null, skipFullSearch: Boolean = false): NavProgress {
        if (pts.size < 2) {
            return NavProgress(0.0, 0.0, 0, null, 0.0, arrived = false)
        }
        val lastIndex = pts.size - 2

        // Najpierw szukamy blisko miejsca, w którym byliśmy ostatnio (szybko i bez skoków)
        var best = search(p, max(0, lastSegment - 3), min(lastIndex, lastSegment + 300), heading)
        // Jeśli to daleko, przeszukujemy całą trasę
        if (best.distance > 100 && !skipFullSearch) {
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
        // Znak zmienia się ok. 20 m przed granicą odcinka (znaki widać z daleka, a GPS spóźnia się o sekundę lub dwie)
        val limit = limitAt(along + LIMIT_LOOKAHEAD_M)?.toInt()
            ?: route.speedLimits.firstOrNull { best.segment >= it.fromIndex && best.segment < it.toIndex }?.kmh

        // Czas z instrukcji (interpolacja po przejechanym dystansie); bez nich proporcjonalnie do dystansu.
        // Nie krócej niż przy stałych 110 km/h (inaczej 2 km do celu pokazywało "0 min")
        val remainingTime = if (totalM > 0) {
            maxOf(remainingTimeAt(along), (remaining / MAX_AVG_MS * 1000.0).toLong())
        } else 0L

        // Najbliższy przystanek pośredni przed nami (np. dodana stacja): licznik pokazuje najpierw drogę do niego,
        // a po wyjechaniu z przystanku pozostałą część trasy
        val via = route.instructions.firstOrNull {
            it.sign == Sign.VIA_REACHED && it.startIndex < cum.size && cum[it.startIndex] > along + 2
        }
        val viaDist = if (via != null) cum[via.startIndex] - along else null
        val viaTime = if (via != null && totalM > 0) (elapsedTimeAt(cum[via.startIndex]) - elapsedTimeAt(along)).coerceAtLeast(0L) else 0L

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
            stopPointIndex = via?.startIndex ?: -1,
            nextTimeMs = if (next != null && totalM > 0 && next.startIndex < cum.size) {
                (elapsedTimeAt(cum[next.startIndex]) - elapsedTimeAt(along)).coerceAtLeast(0L)
            } else 0L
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

    companion object {
        /** Zapowiedź pośrednia (tylko przy wolniejszej jeździe, np. w mieście): tyle metrów przed manewrem. */
        const val MID_STAGE_M = 300.0
        /** Powyżej tej prędkości (m/s, ok. 72 km/h) pomijamy zapowiedź pośrednią: na szybkiej drodze wystarczą dwie. */
        const val MID_STAGE_MAX_SPEED_MS = 20.0
        /** Gdy kolejny manewr jest bliżej niż tyle metrów za następnym, dopowiadamy „a następnie…”. */
        const val THEN_SAY_M = 200.0

        private val ORDINALS = mapOf(
            1 to "pierwszy", 2 to "drugi", 3 to "trzeci", 4 to "czwarty",
            5 to "piąty", 6 to "szósty", 7 to "siódmy", 8 to "ósmy", 9 to "dziewiąty", 10 to "dziesiąty"
        )

        /** „Na rondzie wybierz 2. zjazd” → „Na rondzie wybierz drugi zjazd” (tylko do mówienia; karta zostaje z numerem). */
        internal fun spokenOrdinals(text: String): String =
            Regex("""(\d+)\. zjazd""").replace(text) { m ->
                val word = ORDINALS[m.groupValues[1].toInt()]
                if (word != null) "$word zjazd" else m.value
            }
    }

    /** Polecenie manewru do mówienia (bez nazw ulic): małą literą, bez odległości. */
    private fun actionText(ins: Instruction): String = when (ins.sign) {
        Sign.FINISH -> "cel"
        Sign.VIA_REACHED -> "punkt pośredni"
        else -> {
            val base = spokenOrdinals((parseInstruction(ins.text).lead ?: ins.text)).replaceFirstChar { it.lowercase() }
            val no = ins.exitNo
            if (no != null && base.startsWith("zjedź zjazdem")) "$base, numer $no" else base
        }
    }

    /**
     * Zapowiedzi na manewr: z wyprzedzeniem (do 1500 m), pośrednia (ok. 300 m, tylko przy wolniejszej jeździe)
     * i tuż przed manewrem. Bez nazw ulic, żeby komunikaty były krótkie, np. „Za 300 metrów skręć w lewo”.
     * Gdy zaraz po manewrze (mniej niż [THEN_SAY_M]) jest następny, dodajemy „a następnie…”.
     */
    fun check(progress: NavProgress, speedMs: Double = 0.0): String? {
        val ins = progress.nextInstruction ?: return null
        val d = progress.distanceToNextM

        // Im szybciej jedziesz, tym wcześniej mówimy: ok. 4,5 s przed manewrem i ok. 30 s wcześniej
        val nearAt = maxOf(80.0, speedMs * 4.5)
        val earlyAt = minOf(1500.0, maxOf(800.0, speedMs * 30.0))
        val midEnabled = speedMs < MID_STAGE_MAX_SPEED_MS && MID_STAGE_M > nearAt + 40.0
        val stage = when {
            d <= nearAt -> 3      // teraz
            midEnabled && d <= MID_STAGE_M -> 2   // pośrednia
            d <= earlyAt -> 1     // z wyprzedzeniem
            else -> 0
        }
        if (stage == 0) return null

        val previous = announced[ins.startIndex] ?: 0
        if (stage <= previous) return null
        announced[ins.startIndex] = stage

        val action = actionText(ins)
        val then = progress.thenInstruction
        val thenText = if (then != null && progress.thenDistanceM < THEN_SAY_M &&
            then.sign != Sign.FINISH && then.sign != Sign.VIA_REACHED && stage >= 2
        ) ", a następnie " + actionText(then) else ""

        return if (stage == 3) {
            if (ins.sign == Sign.FINISH) "Cel przed Tobą" else action.replaceFirstChar { it.uppercase() } + thenText
        } else {
            "Za ${spokenDistance(d)} $action$thenText"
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
// ---------------------------------------------------------------------------
// Wykrywanie zjechania z trasy i zawracania (czysta logika, testowana w OffRouteDetectorTest)
// ---------------------------------------------------------------------------

/**
 * Decyzja po kolejnym odczycie: [NONE] = jedziemy dalej, [REROUTE] = przelicz trasę,
 * [REROUTE_CERTAIN] = jak [REROUTE], ale zjazd jest pewny (daleko od trasy, dobry odczyt): można ominąć przejechane drogi i powiedzieć „Przeliczam trasę”.
 */
enum class OffRouteDecision { NONE, REROUTE, REROUTE_CERTAIN }

/**
 * Rozstrzyga, czy zjechałeś z trasy. Szum GPS (tunel, wąskie ulice, postój) nie może wywoływać przeliczania, więc:
 * - odczyty o dokładności gorszej niż [MAX_ACCURACY_M] pomijamy;
 * - próg zjazdu to max(40 m, 1,5 × dokładność), a na postoju (prędkość poniżej 1 m/s) max(60 m, 2 × dokładność);
 * - zjazd uznajemy po [CONFIRM_MS] ciągłego oddalenia albo po przejechaniu [CONFIRM_M] od miejsca pierwszego odczytu poza trasą;
 * - ścieżka „daleko od trasy, od razu” działa tylko przy znanej dokładności (a nieznanej nie ufamy);
 * - po przerwie w odczytach dłuższej niż [GAP_MS] pierwszy odczyt dostaje karencję (pozycja po powrocie GPS bywa przesunięta);
 * - odstęp od poprzedniego przeliczania liczymy od jego ZAKOŃCZENIA ([rerouteFinishedMs]).
 */
class OffRouteDetector {
    private var offSinceMs = 0L
    private var offStart: GeoPoint? = null
    private var lastFixMs = 0L
    private var uTurnSinceMs = 0L
    private var uTurnStart: GeoPoint? = null

    fun reset() {
        offSinceMs = 0L
        offStart = null
        lastFixMs = 0L
        uTurnSinceMs = 0L
        uTurnStart = null
    }

    /** Zjazd z trasy: wołaj przy każdym odczycie, gdy nawigacja trwa i nie jest przeliczana. */
    fun onFix(
        nowMs: Long,
        distanceToRouteM: Double,
        accuracyM: Float?,
        speedMs: Double?,
        position: GeoPoint,
        rerouteFinishedMs: Long
    ): OffRouteDecision {
        if (accuracyM != null && accuracyM > MAX_ACCURACY_M) return OffRouteDecision.NONE   // słaby odczyt: ani nie liczy się, ani nie zeruje
        val gap = if (lastFixMs == 0L) 0L else nowMs - lastFixMs
        lastFixMs = nowMs
        if (gap > GAP_MS) {   // karencja jednego odczytu po przerwie
            offSinceMs = 0L
            offStart = null
            return OffRouteDecision.NONE
        }
        val acc = (accuracyM ?: 0f).toDouble()
        val threshold = if (speedMs != null && speedMs < 1.0) maxOf(60.0, 2.0 * acc) else maxOf(OFF_ROUTE_M, 1.5 * acc)
        if (distanceToRouteM <= threshold) {
            offSinceMs = 0L
            offStart = null
            return OffRouteDecision.NONE
        }
        if (offSinceMs == 0L) {
            offSinceMs = nowMs
            offStart = position
        }
        val held = nowMs - offSinceMs
        val travelled = offStart?.let { Geo.distance(it, position) } ?: 0.0
        val far = accuracyM != null && distanceToRouteM > maxOf(OFF_ROUTE_FAR_M, 3.0 * acc)
        val confirmed = far || held >= CONFIRM_MS || travelled >= CONFIRM_M
        if (!confirmed) return OffRouteDecision.NONE
        if (rerouteFinishedMs != 0L && nowMs - rerouteFinishedMs < PAUSE_MS) return OffRouteDecision.NONE
        val certain = distanceToRouteM >= CERTAIN_M && (accuracyM == null || accuracyM <= 30f)
        return if (certain) OffRouteDecision.REROUTE_CERTAIN else OffRouteDecision.REROUTE
    }

    /**
     * Zawrócenie na trasie: kierunek jazdy z GPS jest ok. 180° względem odcinka trasy przez [UTURN_MS] albo [UTURN_M],
     * przy prędkości powyżej [UTURN_MIN_SPEED_MS]. [headingDiffDeg] to bezwzględna różnica kierunków (0..180) albo null, gdy kierunek niewiarygodny.
     */
    fun onHeading(nowMs: Long, headingDiffDeg: Double?, speedMs: Double?, position: GeoPoint, rerouteFinishedMs: Long): Boolean {
        if (headingDiffDeg == null || speedMs == null || speedMs <= UTURN_MIN_SPEED_MS || headingDiffDeg < UTURN_DIFF_DEG) {
            uTurnSinceMs = 0L
            uTurnStart = null
            return false
        }
        if (uTurnSinceMs == 0L) {
            uTurnSinceMs = nowMs
            uTurnStart = position
        }
        val held = nowMs - uTurnSinceMs
        val travelled = uTurnStart?.let { Geo.distance(it, position) } ?: 0.0
        if (held < UTURN_MS && travelled < UTURN_M) return false
        if (rerouteFinishedMs != 0L && nowMs - rerouteFinishedMs < PAUSE_MS) return false
        uTurnSinceMs = 0L
        uTurnStart = null
        return true
    }

    companion object {
        const val OFF_ROUTE_M = 40.0
        const val OFF_ROUTE_FAR_M = 120.0
        const val MAX_ACCURACY_M = 50f
        const val CONFIRM_MS = 3_000L
        const val CONFIRM_M = 25.0
        const val GAP_MS = 3_000L
        const val PAUSE_MS = 5_000L
        const val CERTAIN_M = 60.0
        const val UTURN_DIFF_DEG = 150.0
        const val UTURN_MS = 3_000L
        const val UTURN_M = 40.0
        const val UTURN_MIN_SPEED_MS = 3.0
    }
}

/**
 * Jaka część nowej trasy (0.0 do 1.0) leży w promieniu [toleranceM] od starej. Służy do rozpoznania, że przeliczona trasa
 * to w zasadzie ta sama droga (np. krótki zjazd i powrót): wtedy nie pobieramy od nowa fotoradarów, korków i stacji.
 * Nową trasę próbkujemy co najmniej co 100 m (najwyżej ok. 400 próbek); liczy się tylko jazda w tę samą stronę (różnica kierunków poniżej 90°).
 */
fun routeOverlapShare(old: RouteResult, new: RouteResult, toleranceM: Double = 25.0): Double {
    if (old.points.size < 2 || new.points.size < 2) return 0.0
    val oldEng = NavigationEngine(old, computeCurves = false)
    val newEng = NavigationEngine(new, computeCurves = false)
    if (newEng.totalM <= 0.0) return 0.0
    val step = maxOf(100.0, newEng.totalM / 400.0)
    var near = 0
    var n = 0
    var d = 0.0
    while (d <= newEng.totalM) {
        val pr = oldEng.update(newEng.pointAlong(d))
        if (pr.distanceToRouteM <= toleranceM) {
            // Ta sama droga, ale w przeciwną stronę (zawrócenie) to NIE jest zgodność: fotoradary i stacje z tamtej strony nie są „przed nami”
            var diff = Math.abs(newEng.bearingAlong(d) - oldEng.bearingAlong(pr.alongM)) % 360.0
            if (diff > 180.0) diff = 360.0 - diff
            if (diff < 90.0) near++
        }
        n++
        d += step
    }
    return if (n == 0) 0.0 else near.toDouble() / n
}
