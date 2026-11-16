package com.motonav.app

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.RectF
import androidx.core.content.ContextCompat
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.style.expressions.Expression
import org.maplibre.geojson.LineString
import org.maplibre.geojson.Point

// Obliczenia mapy i funkcje pomocnicze przeniesione 1:1 z MapScreen.kt (Etap 1, paczka 1).

/** Ile metrów drogi przed pojazdem ma być widoczne. null = miasto (bez wymogu). */
/** Pamięć progu 1 km z histerezą: zoom nie przełącza się w kółko przy samej granicy. */
object ZoomHysteresis {
    var longSegment = false
}

fun visibleAheadTargetM(limitKmh: Int?, speedKmh: Int?, distToNextM: Double?): Double? {
    val ref = limitKmh ?: speedKmh ?: 0
    distToNextM?.let { d ->
        if (ZoomHysteresis.longSegment && d < 900.0) ZoomHysteresis.longSegment = false
        else if (!ZoomHysteresis.longSegment && d > 1100.0) ZoomHysteresis.longSegment = true
    }
    val longSegment = ZoomHysteresis.longSegment
    return when {
        ref >= 100 -> 3000.0                               // autostrada
        ref > 60 -> if (ref >= 70 && longSegment) 2000.0   // długi odcinek: 2 km
        else 1500.0                            // powyżej 60 km/h, krótki odcinek: 1,5 km
        else -> null                                       // miasto: bez zmiany
    }
}

/**
 * Zoom, przy którym [aheadPx] pikseli fizycznych ekranu obejmuje [distanceM] metrów drogi.
 * Mapa MapLibre używa kafelków 512 px: na poziomie zoom metr·px = 78271,52·cos(szer.)/2^zoom / gęstość.
 */
fun zoomToShowAhead(latDeg: Double, aheadPx: Double, density: Double, distanceM: Double): Double {
    val ratio = 78271.52 * Math.cos(Math.toRadians(latDeg)) * aheadPx.coerceAtLeast(1.0) / (distanceM * density)
    return Math.log(ratio) / Math.log(2.0)
}

/**
 * Zoom nawigacji zbliżony do Map Google: zależy od prędkości (w mieście bliżej, na szybkich drogach dalej),
 * na autostradzie dodatkowo oddalony, a przed skrętem lub zjazdem płynnie się zbliża (od 600 m do 150 m).
 */
fun googleStyleZoom(speedKmh: Int?, limitKmh: Int?, distToNextM: Double, distToCurveM: Double): Double {
    val v = (speedKmh ?: 0).toDouble()
    val cruise = when {
        v < 10 -> 16.8
        v < 30 -> 16.5
        v < 50 -> 16.1
        v < 70 -> 15.6
        v < 90 -> 15.1
        v < 110 -> 14.5
        else -> 14.0
    }
    val roadAdj = if ((limitKmh ?: 0) >= 100) -0.5 else 0.0
    val base = cruise + roadAdj
    val nearest = minOf(distToNextM, distToCurveM)
    val t = ((600.0 - nearest) / 450.0).coerceIn(0.0, 1.0)   // 0 przy 600 m, 1 przy 150 m
    return base + t * (17.4 - base)
}

/** Szerokość linii trasy rosnąca z przybliżeniem (jak w Mapach Google). */
fun routeWidth(base: Float): Expression = Expression.interpolate(
    Expression.exponential(1.5f), Expression.zoom(),
    Expression.stop(10, base * 0.4f),
    Expression.stop(16, base),
    Expression.stop(19, base * 1.8f)
)

/**
 * Funkcje pomocnicze ekranu mapy (uprawnienia, opis korków, przyklejanie stuknięcia do drogi).
 * W obiekcie, żeby nazwy nie zderzały się z innymi plikami.
 */
object MapHelpers {

    fun isLocationGranted(context: Context): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED

    /** Krótki opis utrudnień na trasie, np. "2 utrudnienia · +6 min korków · zamknięta droga" (ikonę samochodu dodaje ekran). */
    fun trafficNote(list: List<TrafficIncident>): String? {
        if (list.isEmpty()) return null
        val delayMin = list.sumOf { it.delaySec } / 60
        val parts = mutableListOf("${list.size} " + if (list.size == 1) "utrudnienie" else "utrudnienia")
        if (delayMin >= 1) parts.add("+$delayMin min korków")
        if (list.any { it.closure }) parts.add("zamknięta droga na trasie")
        if (list.any { it.category == 1 }) parts.add("wypadek")
        return parts.joinToString(" · ")
    }

    /**
     * Punkt na najbliższej widocznej drodze w miejscu stuknięcia (bez ścieżek, dojazdów i parkingów).
     * Dzięki temu punkt trasy leży dokładnie na drodze, w którą celowałeś, a nie na sąsiedniej uliczce.
     */
    fun snapToVisibleRoad(m: MapLibreMap, tap: LatLng, radiusPx: Float): GeoPoint? {
        return try {
            val proj = m.projection
            val sp = proj.toScreenLocation(tap)
            val features = m.queryRenderedFeatures(RectF(sp.x - radiusPx, sp.y - radiusPx, sp.x + radiusPx, sp.y + radiusPx))
            val skip = setOf("path", "footway", "cycleway", "service", "track", "pedestrian", "steps", "bridleway", "rail", "transit")
            var bestD = Float.MAX_VALUE
            var bestX = 0f
            var bestY = 0f
            for (f in features) {
                if (f.hasProperty("class") && f.getStringProperty("class") in skip) continue
                // Zjazdy i wjazdy (łączniki) leżą tuż obok jezdni autostrady. Stuknięcie „w autostradę” nie może
                // lądować na łączniku, bo trasa zaczyna się wtedy na zjeździe i zawraca na autostradę przez rondo.
                // Łącznik dostaje karę równą ok. 24 px: wybierany jest tylko, gdy stuknąłeś prawie dokładnie w niego.
                val cls = if (f.hasProperty("class")) f.getStringProperty("class") ?: "" else ""
                val isRamp = cls.endsWith("_link") ||
                        (f.hasProperty("ramp") && (f.getNumberProperty("ramp")?.toInt() ?: 0) == 1)
                val penalty = if (isRamp) 24f * 24f else 0f
                val lines: List<List<Point>> = when (val g = f.geometry()) {
                    is LineString -> listOf(g.coordinates())
                    is org.maplibre.geojson.MultiLineString -> g.coordinates()
                    else -> continue
                }
                for (line in lines) {
                    for (k in 0 until line.size - 1) {
                        val a = proj.toScreenLocation(LatLng(line[k].latitude(), line[k].longitude()))
                        val b = proj.toScreenLocation(LatLng(line[k + 1].latitude(), line[k + 1].longitude()))
                        val dx = b.x - a.x
                        val dy = b.y - a.y
                        val len2 = dx * dx + dy * dy
                        val t = if (len2 == 0f) 0f else (((sp.x - a.x) * dx + (sp.y - a.y) * dy) / len2).coerceIn(0f, 1f)
                        val cx = a.x + t * dx
                        val cy = a.y + t * dy
                        val d = (cx - sp.x) * (cx - sp.x) + (cy - sp.y) * (cy - sp.y)
                        if (d + penalty < bestD) { bestD = d + penalty; bestX = cx; bestY = cy }
                    }
                }
            }
            if (bestD == Float.MAX_VALUE) null
            else proj.fromScreenLocation(android.graphics.PointF(bestX, bestY)).let { GeoPoint(it.latitude, it.longitude) }
        } catch (e: Exception) {
            null
        }
    }
}
