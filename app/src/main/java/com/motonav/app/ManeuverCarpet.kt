package com.motonav.app

import org.maplibre.android.style.expressions.Expression
import org.maplibre.geojson.Feature
import org.maplibre.geojson.FeatureCollection
import org.maplibre.geojson.LineString
import org.maplibre.geojson.Point
import org.maplibre.geojson.Polygon
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sqrt

/**
 * „Farba na asfalcie”: strzałka manewru rysowana jak oznakowanie pasa ruchu. Pas ma szerokość w metrach
 * (skaluje się z mapą i perspektywą), zakręt jest łagodnym łukiem, a koniec to prosty grot z lekko
 * zaokrąglonymi rogami. Wygląd (przygaszony kolor, miękkie krawędzie, gradient wzdłuż pasa) ustawiają
 * warstwy w MapLayers.
 *
 * Zwraca dwa elementy: linię pasa (LineString) i grot (Polygon).
 */
object ManeuverCarpet {
    const val BODY_W = 4.5     // szerokość pasa (m)
    const val SOFT_W = 7.5     // szerokość miękkiej poświaty pod pasem (m)
    const val BODY_MIN_PX = 10.0   // minimalna szerokość pasa na ekranie (żeby z daleka nie był cienką kreską)
    const val SOFT_MIN_PX = 18.0
    private const val HEAD_W = 11.0    // szerokość grotu (m)
    private const val HEAD_L = 9.0     // długość grotu (m)

    private class P(val x: Double, val y: Double)

    fun empty(): FeatureCollection = FeatureCollection.fromFeatures(emptyList<Feature>())

    /**
     * Szerokość linii w pikselach dla zadanej szerokości w metrach: rośnie wykładniczo z zoomem
     * (przy każdym zoomie 2x), więc pas zawsze ma tę samą szerokość na drodze. Kafelki 512 px, szerokość geogr. [latDeg].
     */
    fun widthExpr(meters: Double, latDeg: Double, minPx: Double = 0.0): Expression {
        val mpp0 = 78271.517 * cos(Math.toRadians(latDeg))     // metrów na piksel przy zoomie 0
        // Co zoom osobny przystanek: szerokość w metrach, ale nie mniej niż [minPx] (z daleka pas nie znika)
        val stops = (8..24).map { z ->
            Expression.stop(z, maxOf(meters * (1 shl z) / mpp0, minPx).toFloat())
        }
        return Expression.interpolate(Expression.linear(), Expression.zoom(), *stops.toTypedArray())
    }

    fun build(line: List<GeoPoint>): FeatureCollection {
        if (line.size < 2) return empty()
        val lat0 = line.first().lat
        val lon0 = line.first().lon
        val kx = cos(Math.toRadians(lat0)) * 111_320.0
        val ky = 110_540.0

        var pts = line.map { P((it.lon - lon0) * kx, (it.lat - lat0) * ky) }
        pts = smooth(pts, 4)           // łagodny łuk zakrętu (jak tor jazdy, nie ostry róg)
        pts = resample(pts, 1.0)
        if (pts.size < 8) return empty()

        val n = pts.size - 1
        val tip = pts[n]
        val back = pts[(n - 3).coerceAtLeast(0)]
        val tl = hypot(tip.x - back.x, tip.y - back.y).coerceAtLeast(1e-6)
        val tx = (tip.x - back.x) / tl
        val ty = (tip.y - back.y) / tl

        fun ll(p: P) = Point.fromLngLat(lon0 + p.x / kx, lat0 + p.y / ky)

        // Pas kończy się pod grotem (nakładka, żeby nie było szczeliny)
        val bodyEnd = (n - (HEAD_L * 0.6).toInt()).coerceAtLeast(3)
        val body = Feature.fromGeometry(LineString.fromLngLats((0..bodyEnd).map { ll(pts[it]) }))

        // Grot: prosty trójkąt jak w oznakowaniu drogowym (zaokrąglenie rogów daje obrys linią)
        val bx = tip.x - tx * HEAD_L
        val by = tip.y - ty * HEAD_L
        val px = -ty
        val py = tx
        val wingL = P(bx + px * HEAD_W / 2, by + py * HEAD_W / 2)
        val wingR = P(bx - px * HEAD_W / 2, by - py * HEAD_W / 2)
        val head = Feature.fromGeometry(Polygon.fromLngLats(listOf(listOf(ll(tip), ll(wingL), ll(wingR), ll(tip)))))
        return FeatureCollection.fromFeatures(listOf(body, head))
    }

    /** Chaikin: każdy narożnik zastępowany dwoma punktami w 1/4 i 3/4 odcinków, kilka razy = łagodny łuk. */
    private fun smooth(src: List<P>, iterations: Int): List<P> {
        var cur = src
        repeat(iterations) {
            if (cur.size < 3) return cur
            val out = ArrayList<P>(cur.size * 2)
            out.add(cur.first())
            for (i in 0 until cur.size - 1) {
                val a = cur[i]
                val b = cur[i + 1]
                out.add(P(0.75 * a.x + 0.25 * b.x, 0.75 * a.y + 0.25 * b.y))
                out.add(P(0.25 * a.x + 0.75 * b.x, 0.25 * a.y + 0.75 * b.y))
            }
            out.add(cur.last())
            cur = out
        }
        return cur
    }

    /** Punkty co [step] metrów wzdłuż łamanej (równy odstęp). */
    private fun resample(src: List<P>, step: Double): List<P> {
        val out = ArrayList<P>()
        out.add(src.first())
        var carry = 0.0
        for (i in 0 until src.size - 1) {
            val a = src[i]
            val b = src[i + 1]
            val len = sqrt((b.x - a.x) * (b.x - a.x) + (b.y - a.y) * (b.y - a.y))
            if (len < 1e-9) continue
            var pos = step - carry
            while (pos <= len) {
                val t = pos / len
                out.add(P(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t))
                pos += step
            }
            carry = len - (pos - step)
        }
        val last = src.last()
        val lp = out.last()
        if (hypot(last.x - lp.x, last.y - lp.y) > step * 0.3) out.add(last)
        return out
    }
}
