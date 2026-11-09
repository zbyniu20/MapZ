package com.motonav.app

import org.maplibre.android.maps.Style
import org.maplibre.android.style.expressions.Expression
import org.maplibre.android.style.layers.PropertyFactory
import org.maplibre.geojson.Feature
import org.maplibre.geojson.FeatureCollection
import org.maplibre.geojson.LineString
import org.maplibre.geojson.Point

/**
 * Trasa jako jedna linia z płynnym gradientem krętości (niebieski → limonka → czerwony)
 * oraz animacja „rysowania” trasy od startu do mety.
 *
 * Działa na warstwach „route-line”, „route-casing” i „route-glow” (źródło musi mieć lineMetrics = true).
 */
object RouteGradient {

    private val COOL = android.graphics.Color.parseColor(CURVY_COOL)
    private val MID = android.graphics.Color.parseColor(CURVY_MID)
    private val HOT = android.graphics.Color.parseColor(CURVY_HOT)
    private const val FADE_M = 60.0   // na jakiej długości kolor płynnie przechodzi przed i za zakrętem

    /** Cała trasa jako jedna linia (gradient potrzebuje jednej linii, a nie wielu kawałków). */
    fun line(route: RouteResult?): FeatureCollection {
        val pts = route?.points
        if (pts == null || pts.size < 2) return FeatureCollection.fromFeatures(emptyList<Feature>())
        return FeatureCollection.fromFeature(
            Feature.fromGeometry(LineString.fromLngLats(pts.map { Point.fromLngLat(it.lon, it.lat) }))
        )
    }

    /**
     * Punkty gradientu: (postęp wzdłuż trasy 0..1, krętość 0..2).
     * 0 = prosto, 1 = kręto, 2 = bardzo kręto. Liczone raz na trasę (w tle).
     */
    fun stops(route: RouteResult): List<Pair<Double, Double>> {
        val eng = NavigationEngine(route)
        val total = eng.totalM
        if (total <= 1.0) return listOf(0.0 to 0.0, 1.0 to 0.0)
        val curves = eng.curves
        val step = (total / 250.0).coerceIn(15.0, 400.0)
        val raw = ArrayList<Pair<Double, Double>>()
        var a = 0.0
        var j = 0
        while (true) {
            val along = a.coerceAtMost(total)
            while (j < curves.size && curves[j].endAlongM + FADE_M < along) j++
            var v = 0.0
            var k = j
            while (k < curves.size && curves[k].startAlongM - FADE_M <= along) {
                val cv = curves[k]
                val cat = if (cv.verySharp) 2.0 else 1.0
                val d = when {
                    along < cv.startAlongM -> cv.startAlongM - along
                    along > cv.endAlongM -> along - cv.endAlongM
                    else -> 0.0
                }
                val w = (1.0 - d / FADE_M).coerceIn(0.0, 1.0)
                v = maxOf(v, cat * w)
                k++
            }
            raw.add(along / total to v)
            if (along >= total) break
            a += step
        }
        // Zostawiamy tylko punkty, w których kolor się zmienia (granice odcinków), żeby gradient był lekki
        val out = ArrayList<Pair<Double, Double>>()
        for (i in raw.indices) {
            val prev = raw.getOrNull(i - 1)?.second
            val next = raw.getOrNull(i + 1)?.second
            val v = raw[i].second
            if (i == 0 || i == raw.lastIndex || prev != v || next != v) {
                if (out.isEmpty() || raw[i].first > out.last().first) out.add(raw[i])
            }
        }
        return out
    }

    /**
     * Ustawia kolory trasy. [drawT] = jaka część trasy jest już narysowana (0..1, animacja rysowania).
     * Cockpit: gradient krętości. Klasyczny: jednolity kolor jak w Mapach Google.
     */
    fun apply(style: Style, stops: List<Pair<Double, Double>>, drawT: Double, classic: Boolean, dark: Boolean) {
        try {
            val t = drawT.coerceIn(0.0, 1.0)
            val lineExpr: Expression
            val casingHex: String
            if (classic) {
                val c = android.graphics.Color.parseColor(if (dark) "#14D4F0" else "#3B2DE6")
                lineExpr = build(listOf(0.0 to c, 1.0 to c), t)
                casingHex = if (dark) "#0B5C70" else "#1B0F9E"
            } else {
                lineExpr = build(stops.map { (p, v) -> p to colorFor(v) }, t)
                casingHex = if (dark) "#05070A" else "#1C1F24"
            }
            val casing = android.graphics.Color.parseColor(casingHex)
            val casingExpr = build(listOf(0.0 to casing, 1.0 to casing), t)
            style.getLayer("route-line")?.setProperties(PropertyFactory.lineGradient(lineExpr))
            style.getLayer("route-glow")?.setProperties(PropertyFactory.lineGradient(lineExpr))
            style.getLayer("route-casing")?.setProperties(PropertyFactory.lineGradient(casingExpr))
        } catch (e: Exception) {
            // Gradient to ozdoba: błąd nie może zepsuć mapy (trasa zostaje w zwykłym kolorze)
        }
    }

    /** Kolor dla krętości 0..2: niebieski → limonka → czerwony, z płynnym przejściem. */
    private fun colorFor(v: Double): Int {
        val x = v.coerceIn(0.0, 2.0)
        return if (x <= 1.0) mix(COOL, MID, x) else mix(MID, HOT, x - 1.0)
    }

    private fun mix(a: Int, b: Int, f: Double): Int {
        fun ch(shift: Int) = (((a shr shift) and 0xFF) * (1 - f) + ((b shr shift) and 0xFF) * f).toInt().coerceIn(0, 255)
        return android.graphics.Color.rgb(ch(16), ch(8), ch(0))
    }

    /** Wyrażenie gradientu z przycięciem do narysowanej części [t] (dalej przezroczyście). */
    private fun build(colorStops: List<Pair<Double, Int>>, t: Double): Expression {
        val clear = android.graphics.Color.TRANSPARENT
        val out = ArrayList<Pair<Double, Int>>()
        if (t >= 1.0) {
            out.addAll(colorStops)
        } else if (t <= 0.0) {
            out.add(0.0 to clear)
            out.add(1.0 to clear)
        } else {
            for (s in colorStops) if (s.first < t) out.add(s)
            out.add(t to colorAt(colorStops, t))
            val cut = t + 0.0005
            if (cut < 1.0) out.add(cut to clear)
            out.add(1.0 to clear)
        }
        // Wartości muszą rosnąć ściśle — usuwamy duplikaty
        val clean = ArrayList<Pair<Double, Int>>()
        for (s in out) if (clean.isEmpty() || s.first > clean.last().first) clean.add(s)
        if (clean.size == 1) clean.add(1.0 to clean[0].second)
        val exprStops = clean.map { (p, c) -> Expression.stop(p, Expression.color(c)) }.toTypedArray()
        return Expression.interpolate(Expression.linear(), Expression.lineProgress(), *exprStops)
    }

    private fun colorAt(stops: List<Pair<Double, Int>>, t: Double): Int {
        if (stops.isEmpty()) return android.graphics.Color.TRANSPARENT
        var prev = stops.first()
        for (s in stops) {
            if (s.first >= t) {
                val span = s.first - prev.first
                val f = if (span <= 0.0) 0.0 else (t - prev.first) / span
                return mixArgb(prev.second, s.second, f)
            }
            prev = s
        }
        return stops.last().second
    }

    private fun mixArgb(a: Int, b: Int, f: Double): Int {
        fun ch(shift: Int) = (((a ushr shift) and 0xFF) * (1 - f) + ((b ushr shift) and 0xFF) * f).toInt().coerceIn(0, 255)
        return (ch(24) shl 24) or (ch(16) shl 16) or (ch(8) shl 8) or ch(0)
    }
}