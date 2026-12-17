package com.MapZ.app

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
    private val COOL_VIVID = android.graphics.Color.parseColor("#22B5FF")   // nasycony błękit trasy w aucie: odcina się od szarych dróg
    private val COOL_ON_DARK = android.graphics.Color.parseColor("#8FD8FF")   // jaśniejszy błękit na ciemnej mapie
    private val MID: Int get() = android.graphics.Color.parseColor(CURVY_MID)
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
     * Ustawia kolory trasy. [drawT] = jaka część trasy jest już narysowana (0..1, animacja rysowania),
     * [passedT] = jaka część trasy jest już przejechana (0..1): ta część blednie do szarości.
     * Cockpit: gradient krętości, miękka poświata i jasny odblask (z „głowicą” światła podczas rysowania).
     * Klasyczny: jednolity kolor jak w Mapach Google.
     */
    /**
     * Odcinki utrudnień na trasie jako punkty gradientu: (postęp 0..1, poziom 0..2).
     * 0 = swobodnie, 1 = utrudnienie (pomarańcz), 2 = poważne: zamknięcie albo opóźnienie od 5 min (czerwień).
     * Krawędzie są ostre (kilkumetrowe przejścia), bo korek ma początek i koniec.
     */
    fun trafficStops(route: RouteResult, incidents: List<TrafficIncident>): List<Pair<Double, Double>> {
        val total = NavigationEngine(route).totalM
        if (total <= 1.0 || incidents.isEmpty()) return listOf(0.0 to 0.0, 1.0 to 0.0)
        val eps = (8.0 / total).coerceIn(0.00005, 0.002)
        val segs = incidents
            .map { inc ->
                val from = (inc.alongM / total).coerceIn(0.0, 1.0)
                val len = inc.lengthM.toDouble().coerceAtLeast(150.0)
                val to = ((inc.alongM + len) / total).coerceIn(0.0, 1.0)
                Triple(from, to, if (inc.closure || inc.delaySec >= 300) 2.0 else 1.0)
            }
            .filter { it.second > it.first }
            .sortedBy { it.first }
        val out = ArrayList<Pair<Double, Double>>()
        out.add(0.0 to 0.0)
        var lastEnd = 0.0
        for ((a, b, lvl) in segs) {
            val start = maxOf(a, lastEnd + eps)
            if (start >= b) continue
            if (start - eps > lastEnd) out.add((start - eps) to 0.0)
            out.add(start to lvl)
            out.add(b to lvl)
            if (b + eps < 1.0) out.add((b + eps) to 0.0)
            lastEnd = b + eps
        }
        if (out.last().first < 1.0) out.add(1.0 to 0.0)
        return out
    }

    /**
     * Szkło: MapLibre interpoluje kolory liniowo między sąsiednimi punktami, więc cyjan obok pomarańczu dałby zieloną smugę.
     * Między punktami o różnicy krętości >= 0,5 wstawiamy punkt pośredni (krętość średnia), który [colorFor] zamienia na jasny neutralny.
     */
    private fun glassBridge(stops: List<Pair<Double, Double>>): List<Pair<Double, Double>> {
        if (!CockpitMode.glass) return stops
        val out = ArrayList<Pair<Double, Double>>(stops.size * 2)
        for (i in stops.indices) {
            val cur = stops[i]
            if (i > 0) {
                val prev = stops[i - 1]
                if (kotlin.math.abs(cur.second - prev.second) >= 0.5) {
                    val mid = (prev.first + cur.first) / 2.0
                    if (mid > prev.first && mid < cur.first) out.add(mid to (prev.second + cur.second) / 2.0)
                }
            }
            out.add(cur)
        }
        return out
    }

    /** Jednolity kolor trasy w punkcie [t] (0..1), taki jak środek gradientu: do krótkiego odcinka przy pojeździe. */
    fun solidColorAt(stops: List<Pair<Double, Double>>, t: Double, dark: Boolean, vivid: Boolean, traffic: Boolean): Int {
        val v = RouteNear.valueAt(stops, t)
        if (traffic) {
            return android.graphics.Color.parseColor(
                if (v >= 1.5) "#FF3B30" else if (v >= 0.5) "#FF9F0A" else if (dark) "#8FD8FF" else CURVY_COOL
            )
        }
        return colorFor(v, dark, vivid)
    }

    fun apply(
        style: Style, stops: List<Pair<Double, Double>>, drawT: Double, dark: Boolean,
        passedT: Double = 0.0, vivid: Boolean = false, fadeT: Double = 0.0004, traffic: Boolean = false
    ) {
        try {
            val t = drawT.coerceIn(0.0, 1.0)
            val passed = passedT.coerceIn(0.0, 1.0)
            val lineExpr: Expression
            val casingHex: String
            if (traffic) {
                // Tryb „ruch”: swobodna droga w kolorze podstawowym, utrudnienia pomarańczowe i czerwone
                val free = android.graphics.Color.parseColor(if (dark) "#8FD8FF" else CURVY_COOL)
                val orange = android.graphics.Color.parseColor("#FF9F0A")
                val red = android.graphics.Color.parseColor("#FF3B30")
                lineExpr = build(stops.map { (p, v) -> p to (if (v >= 1.5) red else if (v >= 0.5) orange else free) }, t, passed, fadeT)
                casingHex = if (dark) "#05070A" else "#FFFFFF"
            } else {
                lineExpr = build(glassBridge(stops).map { (p, v) -> p to colorFor(v, dark, vivid) }, t, passed, fadeT)
                casingHex = if (dark) "#05070A" else "#FFFFFF"
            }
            val casing = android.graphics.Color.parseColor(casingHex)
            val casingExpr = build(listOf(0.0 to casing, 1.0 to casing), t, passed, fadeT)
            style.getLayer("route-line")?.setProperties(PropertyFactory.lineGradient(lineExpr))
            style.getLayer("route-glow")?.setProperties(PropertyFactory.lineGradient(lineExpr))
            style.getLayer("route-casing")?.setProperties(PropertyFactory.lineGradient(casingExpr))
            // Szeroka, bardzo miękka poświata i jasny odblask 
            // Szeroka poświata nie jest odświeżana w trakcie rysowania (mniej pracy na klatkę):
            // na starcie jest pusta, a po dojściu animacji do mety „rozkwita” w całości
            if (t <= 0.0 || t >= 1.0) {
                style.getLayer("route-glow-wide")?.setProperties(
                    PropertyFactory.lineGradient(lineExpr),
                    PropertyFactory.lineOpacity(if (dark) 0.18f else 0.10f)
                )
            }
            style.getLayer("route-shine")?.setProperties(
                PropertyFactory.lineGradient(buildShine(t, passed, fadeT)),
                PropertyFactory.lineOpacity(1f)
            )
        } catch (e: Exception) {
            // Gradient to ozdoba: błąd nie może zepsuć mapy (trasa zostaje w zwykłym kolorze)
        }
    }

    /**
     * Kolor dla krętości 0..2: niebieski → limonka → czerwony, z płynnym przejściem.
     * Na ciemnej (granatowej) mapie prosty odcinek jest jaśniejszym błękitem, żeby nie zlewał się z tłem.
     */
    private fun colorFor(v: Double, dark: Boolean, vivid: Boolean = false): Int {
        val x = v.coerceIn(0.0, 2.0)
        val cool = when {
            CockpitMode.glass -> android.graphics.Color.parseColor(if (dark) GLASS_COOL_DARK else GLASS_COOL_LIGHT)
            dark -> if (vivid) COOL_VIVID else COOL_ON_DARK
            else -> COOL
        }
        if (CockpitMode.glass && x < 1.0) {
            // Cyjan i pomarańcz mieszane wprost dają zieleń: przejście idzie przez jasny, neutralny punkt
            val neutral = android.graphics.Color.rgb(0xF2, 0xF6, 0xFA)
            return if (x <= 0.5) mix(cool, neutral, x * 2.0) else mix(neutral, MID, (x - 0.5) * 2.0)
        }
        return if (x <= 1.0) mix(cool, MID, x) else mix(MID, HOT, x - 1.0)
    }

    private fun mix(a: Int, b: Int, f: Double): Int {
        fun ch(shift: Int) = (((a shr shift) and 0xFF) * (1 - f) + ((b shr shift) and 0xFF) * f).toInt().coerceIn(0, 255)
        return android.graphics.Color.rgb(ch(16), ch(8), ch(0))
    }

    /** Przejechana część [0, passedT] przezroczysta, reszta bez zmian (krótkie, płynne przejście na granicy). */
    private fun withPassed(colorStops: List<Pair<Double, Int>>, passedT: Double, fadeT: Double): List<Pair<Double, Int>> {
        if (passedT <= 0.0005) return colorStops
        val pp = passedT.coerceAtMost(0.998)
        val end = (pp + fadeT.coerceAtLeast(0.0004)).coerceAtMost(0.999)
        val atEnd = colorAt(colorStops, end)
        val out = ArrayList<Pair<Double, Int>>()
        // Za znacznikiem trasa gaśnie płynnie na odcinku [pp, end] (miękka krawędź zamiast skoku co kilka metrów)
        out.add(0.0 to android.graphics.Color.TRANSPARENT)
        out.add(pp to android.graphics.Color.TRANSPARENT)
        out.add(end to atEnd)
        for (st in colorStops) if (st.first > end) out.add(st)
        return out
    }

    /** Wyrażenie gradientu z przycięciem do narysowanej części [t] (dalej przezroczyście) i wyszarzeniem przejechanej. */
    private fun build(base: List<Pair<Double, Int>>, t: Double, passedT: Double = 0.0, fadeT: Double = 0.0004): Expression {
        val colorStops = if (t >= 1.0) withPassed(base, passedT, fadeT) else base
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
        return finish(out)
    }

    /**
     * Jasny odblask pośrodku linii: lekki biały pas wzdłuż całej trasy, a podczas rysowania
     * świetlna „głowica” tuż za końcem rysowanej linii. Na przejechanej części odblask znika.
     */
    private fun buildShine(t: Double, passedT: Double, fadeT: Double = 0.0004): Expression {
        val clear = android.graphics.Color.TRANSPARENT
        val base = 0x4DFFFFFF
        val head = 0xF2FFFFFF.toInt()
        val out = ArrayList<Pair<Double, Int>>()
        when {
            t >= 1.0 && passedT > 0.0005 -> {
                out.add(0.0 to clear)
                out.add(passedT.coerceAtMost(0.999) to clear)
                out.add((passedT + fadeT.coerceAtLeast(0.0004)).coerceAtMost(0.9995) to base)
                out.add(1.0 to base)
            }
            t >= 1.0 -> {
                out.add(0.0 to base)
                out.add(1.0 to base)
            }
            t <= 0.0 -> {
                out.add(0.0 to clear)
                out.add(1.0 to clear)
            }
            else -> {
                val a0 = (t - 0.06).coerceAtLeast(0.0)
                out.add(0.0 to base)
                if (a0 > 0.0) out.add(a0 to base)
                out.add((t - 0.004).coerceAtLeast(0.0) to head)
                out.add(t to head)
                if (t + 0.0005 < 1.0) out.add((t + 0.0005) to clear)
                out.add(1.0 to clear)
            }
        }
        return finish(out)
    }

    /** Wartości muszą rosnąć ściśle — usuwamy duplikaty — i budujemy wyrażenie gradientu po postępie linii. */
    private fun finish(out: List<Pair<Double, Int>>): Expression {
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