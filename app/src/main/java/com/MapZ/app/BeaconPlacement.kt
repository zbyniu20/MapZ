package com.MapZ.app

import android.graphics.PointF
import android.graphics.RectF
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap

/**
 * Wybór strony, po której stoi latarnia przy skręcie (wspólny dla telefonu i Android Auto).
 * Latarnia stoi nad punktem skrętu; domyślnie po stronie przeciwnej do skrętu, ale zawsze ucieka z linii trasy:
 * jeśli dalsza trasa przechodzi przez jej prostokąt, bierzemy drugą stronę (o ile mieści się na ekranie).
 */
class BeaconPlacement {
    private var idxPoint: GeoPoint? = null
    private var idx = 0

    /** @return 1 = latarnia rośnie w prawo od punktu skrętu, -1 = w lewo. */
    fun side(
        m: MapLibreMap, route: RouteResult?, at: GeoPoint, turnsLeft: Boolean, viewW: Int, beaconW: Float, beaconH: Float,
        edge: Float = 0f,  // margines od brzegu ekranu (px): latarnia nie przykleja się do krawędzi ani nie jest ucinana
        edgeLeft: Float = edge,    // większy margines z lewej (lewa kolumna paneli w poziomie)
        edgeRight: Float = edge    // większy margines z prawej (kolumna przycisków), żeby latarnia ich nie zasłaniała
    ): Int {
        val pt = m.projection.toScreenLocation(LatLng(at.lat, at.lon))
        var side = if (turnsLeft) 1 else -1
        if (side == 1 && pt.x + beaconW > viewW - edgeRight) side = -1
        else if (side == -1 && pt.x - beaconW < edgeLeft) side = 1
        val other = -side
        val otherFits = if (other == 1) pt.x + beaconW <= viewW - edgeRight else pt.x - beaconW >= edgeLeft
        if (otherFits && hits(m, route, at, pt.x, pt.y, beaconW, beaconH, side) && !hits(m, route, at, pt.x, pt.y, beaconW, beaconH, other)) {
            side = other
        }
        return side
    }

    private fun hits(m: MapLibreMap, route: RouteResult?, at: GeoPoint, x: Float, y: Float, w: Float, h: Float, s: Int): Boolean {
        val pts = route?.points ?: return false
        if (pts.size < 2) return false
        if (idxPoint != at) {
            idxPoint = at
            var best = Double.MAX_VALUE
            for (i in pts.indices) {
                val d = Geo.distance(pts[i], at)
                if (d < best) { best = d; idx = i }
            }
        }
        val left = if (s == 1) x else x - w
        val rect = RectF(left - 6f, y - h - 6f, left + w + 6f, y + 6f)
        var prev: PointF? = null
        var run = 0.0
        var i = (idx - 3).coerceAtLeast(0)
        while (i < pts.size && run < 250.0) {
            val sp = m.projection.toScreenLocation(LatLng(pts[i].lat, pts[i].lon))
            val cur = PointF(sp.x, sp.y)
            if (prev != null && segmentHitsRect(prev, cur, rect)) return true
            if (i > 0) run += Geo.distance(pts[i - 1], pts[i])
            prev = cur
            i++
        }
        return false
    }

    private fun segmentHitsRect(a: PointF, b: PointF, r: RectF): Boolean {
        for (k in 0..6) {
            val t = k / 6f
            if (r.contains(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t)) return true
        }
        return false
    }
}
