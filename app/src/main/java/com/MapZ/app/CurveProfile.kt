package com.MapZ.app

import java.lang.ref.WeakReference
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.sqrt

/** Jeden punkt profilu drogi: krzywizna, limit prędkości i zalecana prędkość (km/h). */
data class CurvePoint(
    val alongM: Double,
    val curvature: Double,   // 1/R, w 1/m (0 = prosta)
    val limitKmh: Double,
    val recKmh: Double       // zalecana prędkość w tym miejscu
)

/** Krzywizna ze znakiem na siatce co [CurveProfile.STEP_M]: k > 0 = zakręt w lewo, k < 0 = w prawo (1/m). */
data class SignedCurvePoint(val alongM: Double, val k: Double)

/**
 * Profil drogi przed Tobą: krzywizna liczona z geometrii trasy i zalecana prędkość.
 *
 * Zasady fizyczne:
 * - Maksymalna prędkość w łuku: v = sqrt(μ·g·R). Dla R = 40 m i μ = 0,6 to ok. 55 km/h.
 * - Hamowanie: prędkość przed zakrętem musi pozwolić zwolnić do v_zakrętu przy
 *   komfortowym opóźnieniu (2,5 m/s²). Liczymy to wstecz od zakrętu.
 * - Nigdy nie powyżej limitu drogi (gdy znany).
 *
 * Optymalizacja: punkty profilu leżą na STAŁEJ siatce co STEP_M (0, 10, 20 ... m od startu trasy),
 * a nie co 10 m od aktualnej pozycji. Dzięki temu krzywizna i limit w każdym punkcie siatki są
 * liczone tylko RAZ na trasę i zapamiętywane. Kolejne wywołania (co 25 m jazdy) liczą tylko
 * 2-3 nowe punkty zamiast 200. Pierwszy punkt profilu leży najwyżej STEP_M za Tobą.
 */
object CurveProfile {

    const val G = 9.81
    const val STEP_M = 10.0
    const val COMFORT_DECEL = 2.5           // m/s², płynne hamowanie
    const val DRY_MU = 0.3                  // przyczepność "komfortowa" na suchym: zakręt 90° ~30 km/h
    const val WET_MU = 0.2                  // przyczepność komfortowa na mokrym
    private const val CURVATURE_OFFSET_M = 12.0
    private const val NO_LIMIT = -1.0       // znacznik „brak limitu” w cache

    /** Cache dla jednej trasy (silnik jest niezmienny; po przeliczeniu trasy powstaje nowy silnik). */
    private class Cache(
        val engine: WeakReference<NavigationEngine>,
        val curv: DoubleArray,    // NaN = jeszcze nie policzone
        val limit: DoubleArray    // NaN = nie policzone, NO_LIMIT = brak limitu
    )

    private var cache: Cache? = null

    /** Cache krzywizny ze znakiem dla jednej trasy (osobny od [Cache], żeby nie ruszać profilu prędkości). */
    private class SignedCache(val engine: WeakReference<NavigationEngine>, val k: DoubleArray)
    private var signedCache: SignedCache? = null

    /** Połowa bazy (m), na której liczymy skręt trasy do krzywizny ze znakiem: 20 m z każdej strony wygładza szum i pojedyncze załamania. */
    const val SIGNED_BASE_M = 20.0

    private fun cacheFor(engine: NavigationEngine): Cache {
        val c = cache
        if (c != null && c.engine.get() === engine) return c
        val size = (engine.totalM / STEP_M).toInt() + 2
        val fresh = Cache(
            WeakReference(engine),
            DoubleArray(size) { Double.NaN },
            DoubleArray(size) { Double.NaN }
        )
        cache = fresh
        return fresh
    }

    fun muFor(wet: Boolean) = if (wet) WET_MU else DRY_MU

    /**
     * Profil od [fromM] do [toM] (odległości od startu trasy).
     * Punkty leżą na siatce co STEP_M; pierwszy jest najwyżej STEP_M przed [fromM].
     */
    @Synchronized
    fun build(engine: NavigationEngine, fromM: Double, toM: Double, mu: Double, capKmh: Double): List<CurvePoint> {
        val a = fromM.coerceIn(0.0, engine.totalM)
        val b = toM.coerceIn(0.0, engine.totalM)
        if (b - a < STEP_M * 2) return emptyList()

        val cache = cacheFor(engine)
        val first = (a / STEP_M).toInt()                    // indeks siatki tuż za/na pozycji (w dół)
        val n = ((b - first * STEP_M) / STEP_M).toInt()
        val s = DoubleArray(n + 1) { (first + it) * STEP_M }
        val curv = DoubleArray(n + 1)
        val limit = DoubleArray(n + 1)
        for (i in 0..n) {
            val g = first + i
            if (g < cache.curv.size) {
                var k = cache.curv[g]
                if (k.isNaN()) { k = curvatureAt(engine, s[i]); cache.curv[g] = k }
                curv[i] = k
                var l = cache.limit[g]
                if (l.isNaN()) { l = engine.limitAt(s[i]) ?: NO_LIMIT; cache.limit[g] = l }
                limit[i] = if (l == NO_LIMIT) capKmh else l
            } else {
                // zabezpieczenie: poza siatką cache (nie powinno się zdarzyć)
                curv[i] = curvatureAt(engine, s[i])
                limit[i] = engine.limitAt(s[i]) ?: capKmh
            }
        }

        // Prędkość dopuszczalna w łuku (km/h), nigdy powyżej limitu drogi
        val rec = DoubleArray(n + 1) { i ->
            val k = curv[i]
            val vLimit = limit[i] / 3.6
            val vCorner = if (k <= 1e-6) vLimit else sqrt(mu * G / k)
            min(vLimit, vCorner) * 3.6
        }
        // Hamowanie wstecz: z każdego punktu musi dać się zwolnić do następnego
        for (i in n - 1 downTo 0) {
            val vNext = rec[i + 1] / 3.6
            val vAllowed = sqrt(vNext * vNext + 2 * COMFORT_DECEL * STEP_M) * 3.6
            rec[i] = min(rec[i], vAllowed)
        }
        val out = ArrayList<CurvePoint>(n + 1)
        for (i in 0..n) out.add(CurvePoint(s[i], curv[i], limit[i], rec[i]))
        return out
    }

    /**
     * Krzywizna ze znakiem: skręt kierunku trasy między cięciwą [s − [baseM], s] a cięciwą [s, s + [baseM]], podzielony
     * przez ich średnią długość (dla łuku o promieniu R daje 1/R). Plus = w lewo, minus = w prawo.
     * Osobna od [curvatureAt], której wynik (bez znaku) zostaje bez zmian.
     */
    fun signedCurvatureAt(engine: NavigationEngine, s: Double, baseM: Double = SIGNED_BASE_M): Double {
        val p1 = engine.pointAlong((s - baseM).coerceAtLeast(0.0))
        val p2 = engine.pointAlong(s)
        val p3 = engine.pointAlong((s + baseM).coerceAtMost(engine.totalM))
        val kx = 111_320.0 * Math.cos(Math.toRadians(p2.lat))
        val ky = 111_320.0
        val v1x = (p2.lon - p1.lon) * kx; val v1y = (p2.lat - p1.lat) * ky
        val v2x = (p3.lon - p2.lon) * kx; val v2y = (p3.lat - p2.lat) * ky
        val a = sqrt(v1x * v1x + v1y * v1y)
        val c = sqrt(v2x * v2x + v2y * v2y)
        if (a < 1.0 || c < 1.0) return 0.0   // początek/koniec trasy: brak bazy
        // x = wschód, y = północ: iloczyn wektorowy > 0 = obrót przeciwnie do ruchu wskazówek = w lewo
        val turn = Math.atan2(v1x * v2y - v1y * v2x, v1x * v2x + v1y * v2y)
        return turn / ((a + c) / 2.0)
    }

    /**
     * Krzywizna ze znakiem na stałej siatce co [STEP_M] od [fromM] do [toM] (liczona raz na punkt siatki i zapamiętywana,
     * jak profil prędkości). Pierwszy punkt leży najwyżej [STEP_M] przed [fromM].
     */
    @Synchronized
    fun buildSigned(engine: NavigationEngine, fromM: Double, toM: Double): List<SignedCurvePoint> {
        val a = fromM.coerceIn(0.0, engine.totalM)
        val b = toM.coerceIn(0.0, engine.totalM)
        if (b - a < STEP_M * 2) return emptyList()
        val c = signedCache?.takeIf { it.engine.get() === engine }
            ?: SignedCache(WeakReference(engine), DoubleArray((engine.totalM / STEP_M).toInt() + 2) { Double.NaN }).also { signedCache = it }
        val first = (a / STEP_M).toInt()
        val last = (b / STEP_M).toInt() + 1
        val out = ArrayList<SignedCurvePoint>(last - first + 1)
        for (g in first..last) {
            val s = g * STEP_M
            if (s > engine.totalM) break
            var k = if (g < c.k.size) c.k[g] else Double.NaN
            if (k.isNaN()) { k = signedCurvatureAt(engine, s); if (g < c.k.size) c.k[g] = k }
            out.add(SignedCurvePoint(s, k))
        }
        return out
    }

    /**
     * Krzywizna metodą trzech punktów (wzór Menger): κ = 4·P / (a·b·c),
     * gdzie P to pole trójkąta, a, b, c to boki. Punkty oddalone o ok. 12 m z każdej strony
     * uśredniają szum GPS i błędy geometrii OSM.
     */
    fun curvatureAt(engine: NavigationEngine, s: Double): Double {
        val p1 = engine.pointAlong((s - CURVATURE_OFFSET_M).coerceAtLeast(0.0))
        val p2 = engine.pointAlong(s)
        val p3 = engine.pointAlong((s + CURVATURE_OFFSET_M).coerceAtMost(engine.totalM))
        // Płaski układ metrów wokół p2
        val kx = 111_320.0 * Math.cos(Math.toRadians(p2.lat))
        val ky = 111_320.0
        val x1 = (p1.lon - p2.lon) * kx; val y1 = (p1.lat - p2.lat) * ky
        val x3 = (p3.lon - p2.lon) * kx; val y3 = (p3.lat - p2.lat) * ky
        val a = sqrt(x1 * x1 + y1 * y1)          // p1-p2
        val c = sqrt(x3 * x3 + y3 * y3)          // p2-p3
        val b = sqrt((x3 - x1) * (x3 - x1) + (y3 - y1) * (y3 - y1))  // p1-p3
        val cross = abs(x1 * y3 - x3 * y1)       // 2·P
        if (a < 1e-6 || b < 1e-6 || c < 1e-6) return 0.0
        return 2.0 * cross / (a * b * c)         // κ = 4P/(abc) = 2·(2P)/(abc)
    }
}