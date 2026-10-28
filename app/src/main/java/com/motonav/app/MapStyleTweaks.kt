package com.motonav.app

import android.graphics.Color
import org.maplibre.android.maps.Style
import org.maplibre.android.style.expressions.Expression
import org.maplibre.android.style.layers.BackgroundLayer
import org.maplibre.android.style.layers.FillExtrusionLayer
import org.maplibre.android.style.layers.Property
import org.maplibre.android.style.layers.FillLayer
import org.maplibre.android.style.layers.LineLayer
import org.maplibre.android.style.layers.PropertyFactory
import org.maplibre.android.style.layers.SymbolLayer

/**
 * Poprawki wyglądu mapy.
 * Ciemny styl jest bardzo ciemny, a drogi słabo widać — rozjaśniamy drogi i napisy,
 * a tło robimy ciemnoszare zamiast prawie czarnego. Główne drogi dostają ciepły kolor jak w Mapach Google nocą.
 */
object MapStyleTweaks {

    fun apply(style: Style, styleName: String) {
        // Płaski widok jak w Mapach Google: wyłączamy budynki 3D (fill-extrusion)
        try {
            for (layer in style.layers) {
                if (layer is FillExtrusionLayer) layer.setProperties(PropertyFactory.visibility(Property.NONE))
            }
        } catch (e: Exception) { }
        if (styleName != "dark") return
        try {
            for (layer in style.layers) {
                when (layer) {
                    is BackgroundLayer -> layer.setProperties(PropertyFactory.backgroundColor("#23272D"))

                    is FillLayer -> when (layer.sourceLayer) {
                        "water" -> layer.setProperties(PropertyFactory.fillColor("#18324A"))
                        "landcover", "park" -> layer.setProperties(PropertyFactory.fillColor("#26332B"))
                        "building" -> layer.setProperties(PropertyFactory.fillColor("#30353C"))
                    }

                    is LineLayer -> {
                        val id = layer.id.lowercase()
                        if (layer.sourceLayer == "transportation" &&
                            !id.contains("rail") && !id.contains("ferry") && !id.contains("transit")
                        ) {
                            if (id.contains("casing")) {
                                layer.setProperties(PropertyFactory.lineColor("#15181C"))
                            } else {
                                layer.setProperties(
                                    PropertyFactory.lineColor(roadColors()),
                                    PropertyFactory.lineOpacity(1f)
                                )
                            }
                        }
                        if (layer.sourceLayer == "waterway") {
                            layer.setProperties(PropertyFactory.lineColor("#1F4466"))
                        }
                    }

                    is SymbolLayer -> when (layer.sourceLayer) {
                        "transportation_name", "place", "poi", "water_name" -> layer.setProperties(
                            PropertyFactory.textColor("#F0F0F0"),
                            PropertyFactory.textHaloColor("#101214"),
                            PropertyFactory.textHaloWidth(1.5f)
                        )
                    }
                }
            }
        } catch (e: Exception) {
            // Gdy styl ma inną budowę, zostawiamy go bez zmian
        }
    }

    private fun c(hex: String) = Expression.color(Color.parseColor(hex))

    private fun roadColors(): Expression = Expression.match(
        Expression.get("class"),
        c("#7C8490"),
        Expression.stop("motorway", c("#E8AE4F")),
        Expression.stop("trunk", c("#DDA24A")),
        Expression.stop("primary", c("#D2A160")),
        Expression.stop("secondary", c("#B9C0CA")),
        Expression.stop("tertiary", c("#A6ADB8")),
        Expression.stop("minor", c("#8E96A2")),
        Expression.stop("service", c("#6E7580")),
        Expression.stop("track", c("#646A72")),
        Expression.stop("path", c("#575C63"))
    )
}


/** Warstwa korków TomTom (kolorowe drogi: zielone płynnie, pomarańczowe wolno, czerwone korek). */
object TrafficLayer {
    private const val SOURCE = "tomtom-flow-src"
    private const val LAYER = "tomtom-flow"

    /** Dodaje albo usuwa warstwę zależnie od ustawień. Warstwa trafia pod linię trasy. */
    fun sync(style: Style, key: String, show: Boolean, belowLayerId: String) {
        try {
            if (style.getLayer(LAYER) != null) style.removeLayer(LAYER)
            if (style.getSource(SOURCE) != null) style.removeSource(SOURCE)
            if (!show || key.isBlank()) return
            val tiles = org.maplibre.android.style.sources.TileSet("2.2.0", TrafficService.flowTileUrl(key.trim()))
            style.addSource(org.maplibre.android.style.sources.RasterSource(SOURCE, tiles, 256))
            val layer = org.maplibre.android.style.layers.RasterLayer(LAYER, SOURCE)
                .withProperties(PropertyFactory.rasterOpacity(0.85f))
            if (style.getLayer(belowLayerId) != null) style.addLayerBelow(layer, belowLayerId) else style.addLayer(layer)
        } catch (e: Exception) {
            // korki to dodatek: błąd nie może zepsuć mapy
        }
    }
}