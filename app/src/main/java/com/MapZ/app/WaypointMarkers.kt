package com.MapZ.app

import org.maplibre.geojson.Feature
import org.maplibre.geojson.FeatureCollection
import org.maplibre.geojson.Point

/**
 * Znaczniki punktów trasy dla warstwy „wp-circle” (telefon i Android Auto): cel to flaga mety,
 * dodana stacja paliw (etykieta zaczyna się od ⛽) to pinezka z dystrybutorem, pozostałe punkty pośrednie to pinezki
 * z kolejnym numerem (1, 2, 3...). Rodzaj trafia do właściwości „k”, obraz warstwy to „wp-” + k.
 */
object WaypointMarkers {
    const val MAX_NUMBERED = 9

    fun kindOfVia(label: String?, number: Int): String =
        if (label != null && label.startsWith("⛽")) "fuel" else "via${number.coerceIn(1, MAX_NUMBERED)}"

    private fun feature(p: GeoPoint, kind: String) =
        Feature.fromGeometry(Point.fromLngLat(p.lon, p.lat)).also { it.addStringProperty("k", kind) }

    /**
     * @param vias punkty pośrednie w kolejności jazdy (z etykietami); @param dest cel.
     * @param first opcjonalny punkt startowy (rysowany jako zwykła pinezka z pierścieniem)
     */
    fun collection(first: GeoPoint?, vias: List<Waypoint>, dest: GeoPoint?): FeatureCollection {
        val out = ArrayList<Feature>()
        if (first != null) out.add(feature(first, "via"))
        vias.forEachIndexed { i, w -> out.add(feature(w.point, kindOfVia(w.label, i + 1))) }
        if (dest != null) out.add(feature(dest, "end"))
        return FeatureCollection.fromFeatures(out)
    }
}
