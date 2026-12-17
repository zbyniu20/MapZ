package com.MapZ.app

import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/*
 * Czysta logika kamery, puck-a i porównania tras telefonu (bez Androida), żeby dało się ją testować na JVM.
 * Używana przez MapScreen i SmoothFollower. Nic tu nie dotyka mapy ani stanu Compose.
 */

// ---------------------------------------------------------------------------
// Tryb śledzenia
// ---------------------------------------------------------------------------

/** Klucz zapamiętanego wyboru „północ u góry” w nawigacji (plik ustawień aplikacji; osobny od AppSettings, który należy do Storage.kt). */
const val NAV_NORTH_UP_KEY = "ui_nav_north_up"

/** Jak kamera podąża za pozycją: wyłączone, północ u góry albo obrót zgodny z kierunkiem jazdy. */
enum class FollowMode {
    OFF, NORTH_UP, HEADING;

    val tracking: Boolean get() = this != OFF

    /** Przycisk „Moja pozycja”: wyłączone → kierunek jazdy (3D) → północ u góry → kierunek jazdy... (z trybu śledzenia nie wracamy do OFF; to robi gest). */
    fun next(): FollowMode = when (this) {
        OFF -> HEADING
        NORTH_UP -> HEADING
        HEADING -> NORTH_UP
    }

    /** Kompas w nawigacji: przełącza tylko orientację (włączając śledzenie, jeśli było wyłączone). */
    fun toggleCompass(): FollowMode = if (this == NORTH_UP) HEADING else NORTH_UP

    companion object {
        /** Tryb po powrocie do śledzenia w nawigacji, zgodnie z zapamiętanym wyborem „północ u góry”. */
        fun forNavigation(northUp: Boolean): FollowMode = if (northUp) NORTH_UP else HEADING
    }
}

/** Automatyczny powrót kamery do śledzenia po ręcznym przesunięciu mapy. */
object CameraReturn {
    const val IDLE_MS = 8_000L              // bezczynność, po której kamera wraca do pojazdu
    const val OVERVIEW_IDLE_MS = 10_000L    // „Cała trasa” zostaje trochę dłużej
    const val FREE_DRIVE_MIN_KMH = 5        // bez trasy wracamy tylko w ruchu: zaparkowany motocyklista może spokojnie oglądać mapę
    const val RETURN_ANIM_MS = 600

    /**
     * Czy kamera ma wrócić do śledzenia. W nawigacji nigdy (tylko przycisk „wyśrodkuj”), bez trasy po bezczynności w ruchu. [idleMs] = czas od ostatniego dotyku mapy (albo od „Cała trasa”),
     * [idleLimitMs] = ile bezczynności wystarcza. [distToNextM] zostaje w sygnaturze dla zgodności (nieużywane).
     */
    fun due(navigating: Boolean, idleMs: Long, idleLimitMs: Long, distToNextM: Double, speedKmh: Int?): Boolean = when {
        // W nawigacji kamera nigdy nie wraca sama: kto ogląda mapę, wraca przyciskiem „wyśrodkuj”.
        navigating -> false
        else -> idleMs >= idleLimitMs && (speedKmh ?: 0) >= FREE_DRIVE_MIN_KMH
    }
}

// ---------------------------------------------------------------------------
// Zoom
// ---------------------------------------------------------------------------

/** Zoom kamery telefonu: kadrowanie manewru zależne od CZASU do manewru, nie od stałych metrów. */
object PhoneZoom {
    const val LEAD_S = 10.0                  // tyle sekund przed manewrem kadrujemy go z bliska
    const val LEAD_MIN_M = 200.0             // ...ale nie mniej niż tyle metrów (wolna jazda, miasto)
    const val CURVE_DISTANCE_FACTOR = 1.6    // zakręt działa na zoom z „wydłużonej” odległości, więc słabiej niż skrzyżowanie
    private const val TOP = 18.0             // zoom tuż przed manewrem
    private const val MID = 16.9

    /** Droga, z której zaczynamy kadrować manewr: max(stała, prędkość × czas). Przy 50 km/h to 200 m, przy 120 km/h ok. 330 m. */
    fun leadM(speedKmh: Int?): Double = max(LEAD_MIN_M, (speedKmh ?: 0).coerceAtLeast(0) / 3.6 * LEAD_S)

    /**
     * Zoom z uwzględnieniem zbliżania się do manewru. [cruise] = zoom z rodzaju drogi (roadClassZoom bez manewru).
     * Pełne przybliżenie przy 0,6 × lead, pośrednie przy 2 × lead, cruise od 4,5 × lead (przy 50 km/h to dawne 120/400/900 m).
     */
    fun approach(cruise: Double, speedKmh: Int?, toNextM: Double, toCurveM: Double, curveVerySharp: Boolean): Double {
        val lead = leadM(speedKmh)
        // Zakręt wpływa na zoom tylko, gdy jest bardzo ostry, i z większej odległości (mniejszy zasięg niż skrzyżowanie)
        val d = if (curveVerySharp) min(toNextM, toCurveM * CURVE_DISTANCE_FACTOR) else toNextM
        val near = when {
            d < 0.6 * lead -> TOP
            d < 2.0 * lead -> TOP - (d - 0.6 * lead) / (1.4 * lead) * (TOP - MID)
            d < 4.5 * lead -> MID - (d - 2.0 * lead) / (2.5 * lead) * (MID - cruise).coerceAtLeast(0.0)
            else -> cruise
        }
        return min(max(cruise, near), TOP + 0.2)
    }

    /** Zoom podczas ruchu swobodnego (bez trasy): ta sama tabela co w nawigacji, bez manewrów. */
    fun freeDrive(speedKmh: Int?): Double =
        (roadClassZoom(speedKmh, null, Double.MAX_VALUE) + NavTuning.PHONE_ZOOM_OFFSET - freeDriveWiden(speedKmh)).coerceIn(13.0, 20.5)

    /** Dodatkowe oddalenie w jeździe bez trasy: od 60 km/h rośnie do 0,8 poziomu przy 130 km/h (więcej drogi przed pojazdem). */
    fun freeDriveWiden(speedKmh: Int?): Double =
        (((speedKmh ?: 0) - 60).coerceIn(0, 70) / 70.0) * 0.8

    /** Część wysokości mapy, o którą przesuwamy pojazd w dół w jeździe bez trasy: od 20 km/h do 0,28 przy 80 km/h. */
    fun freeDriveVehicleShift(speedKmh: Int?): Double =
        (((speedKmh ?: 0) - 20).coerceIn(0, 60) / 60.0) * 0.28
}

/**
 * Wygładzanie zoomu z asymetrią: szybkie zbliżenie, wolne oddalenie, a po manewrze (zoom z bliska)
 * mapa zostaje przybliżona jeszcze [HOLD_MS], żeby widać było wyjazd ze skrzyżowania.
 */
class ZoomFilter {
    private var holdUntilMs = 0L

    fun reset() { holdUntilMs = 0L }

    fun step(current: Double, target: Double, dtS: Double, nowMs: Long): Double {
        if (target >= HOLD_ABOVE_ZOOM) holdUntilMs = nowMs + HOLD_MS
        val zoomingOut = target < current - 1e-6
        val effectiveTarget = if (zoomingOut && nowMs < holdUntilMs && current >= HOLD_ABOVE_ZOOM) current else target
        val tau = if (effectiveTarget > current) ZOOM_IN_TAU_S else ZOOM_TAU_S
        return current + (effectiveTarget - current) * (1.0 - Math.exp(-dtS / tau))
    }

    companion object {
        const val ZOOM_IN_TAU_S = 0.6        // zbliżanie: szybko
        const val ZOOM_TAU_S = 1.2           // oddalanie: wolniej niż pozycja kamery (CAMERA_TAU_S = 0,35 s)
        const val HOLD_MS = 1_500L           // podtrzymanie przybliżenia po manewrze (krótko, żeby wyjazd z ronda nie był przybliżony)
        const val HOLD_ABOVE_ZOOM = 17.5     // „zoom manewrowy”: od tego poziomu w górę podtrzymujemy
    }
}

// ---------------------------------------------------------------------------
// Ruch znacznika (SmoothFollower)
// ---------------------------------------------------------------------------

object FollowerMath {
    const val STOP_SPEED_MPS = 1.0
    const val DEAD_ZONE_MIN_M = 5.0
    const val EXTRAP_ON_MPS = 2.1       // ok. 7,6 km/h: od tej prędkości znacznik jedzie dalej między odczytami
    const val EXTRAP_OFF_MPS = 1.4      // ok. 5 km/h: poniżej wyłączamy (histereza, bez migotania na progu)
    const val SNAP_M = 70.0             // większy błąd sprężyny: przeskok zamiast długiego doganiania
    const val MIN_SPEED_CAP_MPS = 5.0
    const val SPEED_CAP_FACTOR = 3.0

    /** Martwa strefa na postoju: GPS „pływa” o kilka metrów, a znacznik ma stać (prędkość < 1 m/s i przesunięcie < max(5 m, accuracy/2)). */
    fun inDeadZone(speedMps: Double, movedM: Double, accuracyM: Float?): Boolean =
        speedMps < STOP_SPEED_MPS && movedM < max(DEAD_ZONE_MIN_M, (accuracyM ?: 0f) / 2.0)

    /** Histereza ekstrapolacji: włącz od [EXTRAP_ON_MPS], wyłącz poniżej [EXTRAP_OFF_MPS]. */
    fun extrapolationOn(was: Boolean, speedMps: Double): Boolean =
        if (was) speedMps > EXTRAP_OFF_MPS else speedMps >= EXTRAP_ON_MPS

    /** Maksymalna prędkość sprężyny: ok. 3 × prędkość z GPS (ale nie mniej niż [MIN_SPEED_CAP_MPS]). */
    fun speedCap(speedMps: Double): Double = max(MIN_SPEED_CAP_MPS, speedMps * SPEED_CAP_FACTOR)

    /** Wynik kroku sprężyny wzdłuż trasy. */
    data class Along(val s: Double, val v: Double)

    /**
     * Krok sprężyny z tłumieniem wzdłuż trasy: pozycja [s] dąży do przewidywanej [sPred], prędkość [v] do [speed].
     * Prędkość jest ograniczona do [speedCap] i nigdy ujemna (nie cofamy znacznika po trasie);
     * przy błędzie większym niż [SNAP_M] znacznik przeskakuje na przewidywaną pozycję.
     */
    fun stepAlong(s: Double, v: Double, sPred: Double, speed: Double, dtS: Double, omega: Double): Along {
        val e = sPred - s
        if (abs(e) > SNAP_M) return Along(sPred, speed)
        val nv = (v + (omega * omega * e + 2.0 * omega * (speed - v)) * dtS).coerceIn(0.0, speedCap(speed))
        return Along(s + nv * dtS, nv)
    }

    /** Ogranicza wektor prędkości (np. we współrzędnych metrycznych) do długości [cap]. */
    fun clampMagnitude(vx: Double, vy: Double, cap: Double): Pair<Double, Double> {
        val m = Math.hypot(vx, vy)
        return if (m <= cap || m == 0.0) vx to vy else vx * cap / m to vy * cap / m
    }

    /** Budynki 3D wg faktycznego pochylenia kamery, z histerezą (włącz > 12°, wyłącz < 6°). */
    fun buildingsOn(was: Boolean, tiltDeg: Double): Boolean = if (was) tiltDeg > 6.0 else tiltDeg > 12.0

    /**
     * Promień koła dokładności w „metrach na piksel przy zoomie 0”: promień w pikselach = wynik × 2^zoom.
     * (metry na piksel = 78271,52 × cos(szer.) / 2^zoom dla kafelków 512 px). Gdy dokładność nieznana: 0 (koło ukryte).
     */
    fun accuracyRadiusFactor(accuracyM: Float?, latDeg: Double): Double {
        val a = accuracyM ?: return 0.0
        if (a <= 0f) return 0.0
        return a.coerceAtMost(MAX_ACCURACY_M) / (78271.52 * cos(Math.toRadians(latDeg)).coerceAtLeast(0.2))
    }

    const val MAX_ACCURACY_M = 200f
}

// ---------------------------------------------------------------------------
// Geometria trasy
// ---------------------------------------------------------------------------

object RouteSlices {
    /** Narastająca odległość wzdłuż trasy w metrach (element 0 = 0). */
    fun cumulative(points: List<GeoPoint>): DoubleArray {
        val cum = DoubleArray(points.size)
        for (i in 1 until points.size) cum[i] = cum[i - 1] + Geo.distance(points[i - 1], points[i])
        return cum
    }

    private fun pointAt(points: List<GeoPoint>, cum: DoubleArray, along: Double): GeoPoint {
        if (along <= 0.0) return points.first()
        if (along >= cum.last()) return points.last()
        var lo = 0
        var hi = cum.size - 1
        while (hi - lo > 1) {
            val mid = (lo + hi) ushr 1
            if (cum[mid] <= along) lo = mid else hi = mid
        }
        val span = cum[hi] - cum[lo]
        val f = if (span <= 0.0) 0.0 else (along - cum[lo]) / span
        return GeoPoint(points[lo].lat + (points[hi].lat - points[lo].lat) * f, points[lo].lon + (points[hi].lon - points[lo].lon) * f)
    }

    /** Odcinek trasy między [fromM] a [toM] od jej początku (z interpolowanymi końcami). Pusta lista, gdy odcinek jest zerowy. */
    fun slice(points: List<GeoPoint>, cum: DoubleArray, fromM: Double, toM: Double): List<GeoPoint> {
        if (points.size < 2 || cum.size != points.size || toM <= fromM) return emptyList()
        val a = fromM.coerceAtLeast(0.0)
        val b = toM.coerceAtMost(cum.last())
        if (b <= a) return emptyList()
        val out = ArrayList<GeoPoint>()
        out.add(pointAt(points, cum, a))
        for (i in 1 until points.size - 1) if (cum[i] > a && cum[i] < b) out.add(points[i])
        out.add(pointAt(points, cum, b))
        return out
    }

    /** Pozostała część trasy od przejechanych [alongM] metrów, zaczynająca się w [from] (bieżąca pozycja), jeśli podana. */
    fun remaining(points: List<GeoPoint>, alongM: Double, from: GeoPoint?): List<GeoPoint> {
        if (points.size < 2) return points
        val cum = cumulative(points)
        val rest = ArrayList<GeoPoint>()
        if (from != null) rest.add(from)
        for (i in points.indices) if (cum[i] > alongM) rest.add(points[i])
        if (rest.size < 2) rest.add(points.last())
        return rest
    }

    /**
     * Czy cel leży poza drogą (koniec trasy dalej niż [minM] od celu): wtedy rysujemy do niego linię przerywaną.
     */
    fun offRoadTail(routeEnd: GeoPoint, destination: GeoPoint, minM: Double = 25.0): Boolean =
        Geo.distance(routeEnd, destination) > minM
}

// ---------------------------------------------------------------------------
// Porównanie wariantów tras (dymki z różnicą względem najszybszej)
// ---------------------------------------------------------------------------

object RouteCompare {
    const val DUPLICATE_COVERAGE = 0.95

    /** Różnica względem najszybszej, np. „+12 min · +8 km”; null, gdy praktycznie bez różnicy. */
    fun deltaText(deltaMs: Long, deltaM: Double): String? {
        val min = (deltaMs / 60_000.0).roundToInt()
        val km = deltaM / 1000.0
        val parts = ArrayList<String>(2)
        if (min != 0) parts.add(if (min > 0) "+$min min" else "−${-min} min")
        if (abs(km) >= 1.0) {
            val r = if (abs(km) < 10.0) (Math.round(km * 10.0) / 10.0).toString().replace('.', ',').removeSuffix(",0") else km.roundToInt().toString()
            parts.add(if (km > 0) "+$r km" else "−${r.trimStart('-')} km")
        }
        return if (parts.isEmpty()) null else parts.joinToString(" · ")
    }

    /**
     * Jaka część trasy [b] leży w odległości do [tolM] od trasy [a] (0..1). Próbkuje [b] (do [maxSamples] punktów),
     * a odległość liczy do odcinków [a] w lokalnym układzie metrycznym.
     */
    fun coverage(a: List<GeoPoint>, b: List<GeoPoint>, tolM: Double = 40.0, maxSamples: Int = 150): Double {
        if (a.size < 2 || b.isEmpty()) return 0.0
        val step = max(1.0, b.size.toDouble() / maxSamples)
        val lat0 = a[a.size / 2].lat
        val kx = 111_320.0 * cos(Math.toRadians(lat0))
        val ky = 111_320.0
        val ax = DoubleArray(a.size) { a[it].lon * kx }
        val ay = DoubleArray(a.size) { a[it].lat * ky }
        var inside = 0
        var total = 0
        var i = 0.0
        while (i < b.size) {
            val p = b[i.toInt()]
            val px = p.lon * kx
            val py = p.lat * ky
            var best = Double.MAX_VALUE
            for (k in 0 until a.size - 1) {
                val dx = ax[k + 1] - ax[k]
                val dy = ay[k + 1] - ay[k]
                val len2 = dx * dx + dy * dy
                val t = if (len2 == 0.0) 0.0 else (((px - ax[k]) * dx + (py - ay[k]) * dy) / len2).coerceIn(0.0, 1.0)
                val ex = ax[k] + t * dx - px
                val ey = ay[k] + t * dy - py
                val d2 = ex * ex + ey * ey
                if (d2 < best) best = d2
            }
            if (best <= tolM * tolM) inside++
            total++
            i += step
        }
        return if (total == 0) 0.0 else inside.toDouble() / total
    }

    /**
     * Które warianty są w praktyce tą samą trasą co [baseKey] (pokrycie > 95% w obie strony):
     * zwraca zbiór kluczy do pominięcia (dostają wspólny dymek „taka sama jak …”).
     */
    fun duplicatesOf(routes: Map<String, RouteResult>, baseKey: String): Set<String> {
        val base = routes[baseKey] ?: return emptySet()
        return routes.filter { (k, r) ->
            k != baseKey &&
                coverage(base.points, r.points) >= DUPLICATE_COVERAGE &&
                coverage(r.points, base.points) >= DUPLICATE_COVERAGE
        }.keys
    }
}

// ---------------------------------------------------------------------------
// Rondo: kąt wyjazdu z numeru zjazdu
// ---------------------------------------------------------------------------

object Roundabout {
    /**
     * Ile stopni od wjazdu (przeciwnie do ruchu wskazówek zegara, ruch prawostronny) obiegamy rondo do zjazdu [exit].
     * Serwer podaje tylko numer zjazdu (bez liczby wylotów), więc zakładamy skrzyżowanie czteroramienne (zjazdy 1-3: 90°, 180°, 270°),
     * a dla większych numerów rondo z [exit] + 1 ramionami równo rozmieszczonymi (np. 4. zjazd = 288°, 5. = 300°, 6. = 308°).
     */
    fun sweepDeg(exit: Int): Double {
        val e = exit.coerceIn(1, 8)
        val arms = max(4, e + 1)
        return e * 360.0 / arms
    }

    /** Kąt wyjazdu w układzie rysunku ikony (ekran: 90° = dół, kąt maleje w prawo i w górę): 0° = prawo, -90° = góra. */
    fun iconAngleDeg(exit: Int): Double = 90.0 - sweepDeg(exit)

    // --- kierunek zjazdu z geometrii trasy (numer z serwera bywa niezgodny z rondem, np. nie czteroramiennym) ---

    const val DIR_RIGHT = 1
    const val DIR_STRAIGHT = 2
    const val DIR_LEFT = 3

    /** Początki poleceń z samym kierunkiem (bez numeru zjazdu); po nich ewentualnie „ na ulica”. */
    const val LEAD_RIGHT = "Na rondzie skręć w prawo"
    const val LEAD_STRAIGHT = "Na rondzie jedź prosto"
    const val LEAD_LEFT = "Na rondzie skręć w lewo"

    private const val STRAIGHT_LIMIT_DEG = 45.0
    private const val PROBE_M = 20.0
    private const val MIN_PROBE_M = 8.0
    /** Pierścień ronda ma najwyżej tyle metrów łuku do zjazdu (większe ronda to już skrzyżowania, nie rondo z punktu widzenia ikony). */
    private const val MAX_RING_M = 400.0
    private const val STRAIGHT_RUN_DEG = 6.0
    private const val UNCERTAIN_MARGIN_DEG = 20.0

    /**
     * Skręt (wjazd → wyjazd) w stopniach, dodatni w prawo, z pola `turn_angle` GraphHoppera (radiany, obrót po pierścieniu:
     * ujemny = przeciwnie do ruchu wskazówek, czyli ruch prawostronny; dla 1. zjazdu na rondzie czteroramiennym ok. −π/2,
     * dla 2. ok. −π). Zjazd obrócony o S stopni od wjazdu to skręt 180° − S (S = 90° prawo, 180° prosto, 270° lewo).
     */
    fun turnDegFromRingAngle(turnAngleRad: Double): Double {
        val deg = Math.toDegrees(turnAngleRad)
        val sweep = ((Math.abs(deg) % 360.0) + 360.0) % 360.0
        val turn = 180.0 - sweep
        return if (deg < 0) turn else -turn   // obrót zgodnie z ruchem wskazówek (ruch lewostronny): lustrzanie
    }

    /**
     * Skręt (wjazd → wyjazd) w stopniach, dodatni w prawo, z punktów trasy: kierunek dojazdu przed [start]
     * (wejście na pierścień) i kierunek drogi tuż za pierścieniem. Instrukcja ronda z serwera sięga aż do następnego manewru
     * (setki metrów za rondem), więc [end] służy tylko jako ograniczenie: zjazd szukamy w pierwszych [MAX_RING_M] m od wjazdu.
     * Null, gdy brakuje punktów na obu odcinkach.
     */
    fun turnDeg(points: List<GeoPoint>, start: Int, end: Int): Double? {
        if (start !in points.indices || end !in points.indices || end <= start) return null
        // Zjazd: pierwszy punkt za wjazdem, od którego trasa idzie już prosto (dwa kolejne odcinki ok. PROBE_M o tym samym
        // kursie). Na pierścieniu kurs stale się zmienia (im mniejszy promień, tym szybciej), więc nie zależy to od wielkości ronda.
        // Szukamy najdalej w [end] i w MAX_RING_M m łuku; bez prostego odcinka kierunek jest niepewny (null)
        var exit = -1
        var along = 0.0
        var i = start + 1
        while (i <= end && i < points.size) {
            along += Geo.distance(points[i - 1], points[i])
            if (along > MAX_RING_M) break
            if (straightAhead(points, i)) { exit = i; break }
            i++
        }
        if (exit < 0) return null
        var a = start
        while (a > 0 && Geo.distance(points[a], points[start]) < PROBE_M) a--
        var b = exit
        while (b < points.size - 1 && Geo.distance(points[exit], points[b]) < PROBE_M) b++
        if (Geo.distance(points[a], points[start]) < MIN_PROBE_M || Geo.distance(points[exit], points[b]) < MIN_PROBE_M) return null
        val inB = Geo.bearing(points[a], points[start])
        val outB = Geo.bearing(points[exit], points[b])
        return ((outB - inB + 540.0) % 360.0) - 180.0
    }

    private const val RUN_PROBE_M = 10.0
    private const val RUN_PERSIST_M = 12.0

    /** 1 = od punktu [i] trasa idzie prosto, 0 = skręca, -1 = za mało punktów, żeby ocenić. */
    private fun straightness(points: List<GeoPoint>, i: Int): Int {
        var b1 = i
        while (b1 < points.size - 1 && Geo.distance(points[i], points[b1]) < RUN_PROBE_M) b1++
        var b2 = b1
        while (b2 < points.size - 1 && Geo.distance(points[b1], points[b2]) < RUN_PROBE_M) b2++
        if (Geo.distance(points[i], points[b1]) < MIN_PROBE_M || Geo.distance(points[b1], points[b2]) < MIN_PROBE_M) return -1
        val d = Math.abs(((Geo.bearing(points[b1], points[b2]) - Geo.bearing(points[i], points[b1]) + 540.0) % 360.0) - 180.0)
        return if (d < STRAIGHT_RUN_DEG) 1 else 0
    }

    /**
     * Czy trasa od punktu [i] idzie prosto i tak zostaje przez [RUN_PERSIST_M] m. Pojedynczy „prosty” punkt na pierścieniu
     * (cięciwy dwóch odcinków wypadają przypadkiem równolegle) nie wystarcza; brak danych na końcu trasy nie przekreśla.
     */
    private fun straightAhead(points: List<GeoPoint>, i: Int): Boolean {
        if (straightness(points, i) != 1) return false
        var j = i + 1
        while (j < points.size && Geo.distance(points[i], points[j]) <= RUN_PERSIST_M) {
            if (straightness(points, j) == 0) return false
            j++
        }
        return true
    }

    /** Kierunek ([DIR_RIGHT], [DIR_STRAIGHT], [DIR_LEFT]) ze skrętu w stopniach (dodatni = w prawo). */
    fun directionOf(turnDeg: Double): Int = when {
        turnDeg > STRAIGHT_LIMIT_DEG -> DIR_RIGHT
        turnDeg < -STRAIGHT_LIMIT_DEG -> DIR_LEFT
        else -> DIR_STRAIGHT
    }

    /**
     * Kierunek ronda z geometrii ([turnDeg], null = nieznana) i numeru zjazdu z serwera ([exit], 0 = brak). Geometria decyduje,
     * gdy numeru nie ma albo jest wyraźna; gdy skręt leży blisko granicy „prosto” ([UNCERTAIN_MARGIN_DEG]) i numer wskazuje inny
     * kierunek, ufamy numerowi. Bez geometrii kierunek wynika z numeru (null, gdy nie ma żadnego).
     */
    fun resolveDirection(turnDeg: Double?, exit: Int): Int? {
        if (turnDeg == null) return if (exit > 0) directionOfExit(exit) else null
        val geo = directionOf(turnDeg)
        if (exit <= 0) return geo
        val uncertain = Math.abs(Math.abs(turnDeg) - STRAIGHT_LIMIT_DEG) < UNCERTAIN_MARGIN_DEG
        return if (uncertain) directionOfExit(exit) else geo
    }

    /** Kierunek, który wynikałby z numeru zjazdu przy założeniach [sweepDeg]. */
    fun directionOfExit(exit: Int): Int = directionOf(180.0 - sweepDeg(exit))

    /** Polecenie dla ronda: z numerem tylko, gdy zgadza się z geometrią ([dir]); inaczej sam kierunek. Bez geometrii: jak dotąd. */
    fun lead(exit: Int, dir: Int?): String = when {
        dir == null -> if (exit > 0) "Na rondzie wybierz $exit. zjazd" else "Wjedź na rondo"
        exit > 0 && directionOfExit(exit) == dir -> "Na rondzie wybierz $exit. zjazd"
        dir == DIR_RIGHT -> LEAD_RIGHT
        dir == DIR_LEFT -> LEAD_LEFT
        else -> LEAD_STRAIGHT
    }

    /** Kierunek zjazdu z tekstu manewru ronda: zapisany wprost albo wynikający z numeru zjazdu (zgodnego z geometrią); 0, gdy nieznany. */
    fun directionOfText(text: String?): Int {
        val lead = text?.let { parseInstruction(it).lead } ?: return 0
        val dir = directionFromLead(lead)
        if (dir != 0) return dir
        val n = Regex("(\\d+)\\.").find(lead)?.groupValues?.get(1)?.toIntOrNull() ?: return 0
        return directionOfExit(n)
    }

    /** Kierunek zapisany w poleceniu ([lead]) albo 0, gdy polecenie ma numer zjazdu / nie dotyczy ronda. */
    fun directionFromLead(lead: String?): Int = when {
        lead == null -> 0
        lead.startsWith(LEAD_RIGHT) -> DIR_RIGHT
        lead.startsWith(LEAD_STRAIGHT) -> DIR_STRAIGHT
        lead.startsWith(LEAD_LEFT) -> DIR_LEFT
        else -> 0
    }
}
