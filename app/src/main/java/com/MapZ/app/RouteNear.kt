package com.MapZ.app

import kotlin.math.floor
import kotlin.math.min

/**
 * Znikanie przejechanej trasy bez opóźnienia. Trasa jest rysowana w dwóch kawałkach: daleka część (od granicy [boundary]
 * do mety, z gradientem krętości) i krótki odcinek bliski (od pojazdu do granicy, jednolity kolor, odświeżany w każdej klatce).
 * Granica przeskakuje co [STEP_M] metrów, więc ciężki gradient przelicza się rzadko, a za pojazdem nie zostaje żaden ślad.
 */
object RouteNear {
    /** Co ile metrów przesuwa się granica między częścią daleką a bliską. */
    const val STEP_M = 60.0

    /** Granica (metry od początku trasy): najbliższa wielokrotność [STEP_M] przed pojazdem, nie dalej niż [totalM]. */
    fun boundary(alongM: Double, totalM: Double): Double =
        min(totalM, (floor(alongM.coerceAtLeast(0.0) / STEP_M) + 1.0) * STEP_M)

    /** Wartość krętości (0..2) w punkcie [t] (0..1) trasy, liniowo między przystankami gradientu. */
    fun valueAt(stops: List<Pair<Double, Double>>, t: Double): Double {
        if (stops.isEmpty()) return 0.0
        var prev = stops.first()
        for (s in stops) {
            if (s.first >= t) {
                val span = s.first - prev.first
                val f = if (span <= 0.0) 0.0 else (t - prev.first) / span
                return prev.second + (s.second - prev.second) * f
            }
            prev = s
        }
        return stops.last().second
    }

    /**
     * Przystanki gradientu dla linii skróconej do [boundaryM, totalM]: te same kolory na tych samych odcinkach drogi,
     * tylko postęp liczony od nowego początku (p' = (p·L − B) / (L − B)).
     */
    fun remapStops(stops: List<Pair<Double, Double>>, totalM: Double, boundaryM: Double): List<Pair<Double, Double>> {
        if (totalM <= 0.0 || boundaryM <= 0.0) return stops
        val rest = totalM - boundaryM
        if (rest <= 0.0) return listOf(0.0 to valueAt(stops, 1.0), 1.0 to valueAt(stops, 1.0))
        val t0 = boundaryM / totalM
        val out = ArrayList<Pair<Double, Double>>()
        out.add(0.0 to valueAt(stops, t0))
        for ((p, v) in stops) {
            val np = (p * totalM - boundaryM) / rest
            if (np > 1e-6 && np < 1.0 - 1e-6) out.add(np to v)
        }
        out.add(1.0 to valueAt(stops, 1.0))
        return out
    }
}

/** Kontekst rysowania dalekiej części trasy: skracanie linii w jeździe musi znać te same przystanki i kolory co gradient. */
class FarRouteCtx(val route: RouteResult, val stops: List<Pair<Double, Double>>, val dark: Boolean, val traffic: Boolean)
