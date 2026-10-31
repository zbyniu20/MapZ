package com.motonav.app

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

/**
 * Profil drogi przed Tobą: krzywizna liczona z geometrii trasy i zalecana prędkość.
 *
 * Zasady fizyczne:
 * - Maksymalna prędkość w łuku: v = sqrt(μ·g·R). Dla R = 40 m i μ = 0,6 to ok. 55 km/h.
 * - Hamowanie: prędkość przed zakrętem musi pozwolić zwolnić do v_zakrętu przy
 *   komfortowym opóźnieniu (2,5 m/s²). Liczymy to wstecz od zakrętu.
 * - Nigdy nie powyżej limitu drogi (gdy znany).
 */
object CurveProfile {

    const val G = 9.81
    const val STEP_M = 10.0
    const val COMFORT_DECEL = 2.5           // m/s², płynne hamowanie
    const val DRY_MU = 0.6                  // przyczepność na suchym (zachowawcza)
    const val WET_MU = 0.35                 // przyczepność na mokrym
    private const val CURVATURE_OFFSET_M = 12.0

    fun muFor(wet: Boolean) = if (wet) WET_MU else DRY_MU

    /** Profil od [fromM] do [toM] (odległości od startu trasy). */
    fun build(engine: NavigationEngine, fromM: Double, toM: Double, mu: Double, capKmh: Double): List<CurvePoint> {
        val a = fromM.coerceIn(0.0, engine.totalM)
        val b = toM.coerceIn(0.0, engine.totalM)
        if (b - a < STEP_M * 2) return emptyList()
        val n = ((b - a) / STEP_M).toInt()
        val s = DoubleArray(n + 1) { a + it * STEP_M }
        val curv = DoubleArray(n + 1) { curvatureAt(engine, s[it]) }
        val limit = DoubleArray(n + 1) { engine.limitAt(s[it]) ?: capKmh }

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
        return (0..n).map { CurvePoint(s[it], curv[it], limit[it], rec[it]) }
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
