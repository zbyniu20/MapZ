package com.MapZ.app

import android.graphics.RectF
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.geojson.LineString
import org.maplibre.geojson.MultiLineString
import org.maplibre.geojson.Point

/**
 * Droga i miejscowość pod pojazdem odczytane z cech wyrenderowanych kafli mapy (telefon i ekran auta).
 * Nazwa drogi jest cechą etykiety, a ta stoi na drodze co kilkaset metrów, więc szukamy w szerokim kadrze,
 * a bliskość pojazdu liczymy do geometrii linii (limit w [RoadPicker.road]), nie do ramki etykiety.
 * Kafle zwracają drogi jako LineString albo MultiLineString (ta druga postać to większość dróg).
 * Wołać z wątku UI (MapLibre).
 */
internal fun readFreeDriveMap(m: MapLibreMap, loc: GeoPoint, density: Float, viewW: Float, viewH: Float): FreeDriveInfo {
    val proj = m.projection
    val here = proj.toScreenLocation(LatLng(loc.lat, loc.lon))
    val r = 300f * density
    val roads = mutableListOf<RoadCandidate>()
    for (f in m.queryRenderedFeatures(RectF(here.x - r, here.y - r, here.x + r, here.y + r))) {
        val parts = when (val geo = f.geometry()) {
            is LineString -> listOf(geo.coordinates())
            is MultiLineString -> geo.coordinates()
            else -> continue
        }
        val cls = if (f.hasProperty("class")) f.getStringProperty("class") ?: "" else ""
        val name = if (f.hasProperty("name")) f.getStringProperty("name") else null
        val ref = if (f.hasProperty("ref")) f.getStringProperty("ref") else null
        if (name.isNullOrBlank() && ref.isNullOrBlank()) continue
        var best = Float.MAX_VALUE
        for (pts in parts) for (k in 0 until pts.size - 1) {
            val a = proj.toScreenLocation(LatLng(pts[k].latitude(), pts[k].longitude()))
            val b = proj.toScreenLocation(LatLng(pts[k + 1].latitude(), pts[k + 1].longitude()))
            val dx = b.x - a.x; val dy = b.y - a.y
            val len2 = dx * dx + dy * dy
            val t = if (len2 == 0f) 0f else (((here.x - a.x) * dx + (here.y - a.y) * dy) / len2).coerceIn(0f, 1f)
            val ex = a.x + t * dx - here.x; val ey = a.y + t * dy - here.y
            best = minOf(best, Math.hypot(ex.toDouble(), ey.toDouble()).toFloat())
        }
        roads.add(RoadCandidate(name, ref, cls, best / density))
    }
    val places = mutableListOf<PlaceCandidate>()
    if (viewW > 0f) for (f in m.queryRenderedFeatures(RectF(0f, 0f, viewW, viewH))) {
        val pt = f.geometry() as? Point ?: continue
        val cls = if (f.hasProperty("class")) f.getStringProperty("class") ?: continue else continue
        if (cls !in PLACE_CLASSES) continue
        val name = if (f.hasProperty("name")) f.getStringProperty("name") ?: continue else continue
        // Odległość w metrach na mapie, nie w pikselach: przy pochylonej kamerze odległość na ekranie zniekształca ranking
        places.add(PlaceCandidate(name, cls, Geo.distance(loc, GeoPoint(pt.latitude(), pt.longitude())).toFloat()))
    }
    return FreeDriveInfo(road = RoadPicker.road(roads), place = RoadPicker.place(places))
}
