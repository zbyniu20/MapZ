package com.motonav.app

import android.graphics.Color
import org.maplibre.android.maps.Style
import org.maplibre.android.style.expressions.Expression
import org.maplibre.android.style.layers.BackgroundLayer
import org.maplibre.android.style.layers.FillExtrusionLayer
import org.maplibre.android.style.layers.FillLayer
import org.maplibre.android.style.layers.LineLayer
import org.maplibre.android.style.layers.Property
import org.maplibre.android.style.layers.PropertyFactory
import org.maplibre.android.style.layers.SymbolLayer

/**
 * Wygląd mapy: główne drogi wyraźne, lokalne subtelne, mniej szumu w tle,
 * czytelniejsze nazwy ulic. Osobna paleta dzienna i nocna (nocna nie oślepia).
 * Działa na warstwach OpenMapTiles; gdy styl ma inną budowę, zostaje bez zmian.
 */
object MapStyleTweaks {

    private class Palette(
        val background: String,
        val water: String,
        val waterway: String,
        val landcover: String,
        val building: String,
        val major: String,      // motorway, trunk
        val mid: String,        // primary, secondary
        val minor: String,      // tertiary i niżej
        val casing: String,
        val label: String,
        val halo: String,
        val waterLabel: String
    )

    private val DAY = Palette(
        background = "#F4F1EA",
        water = "#BCD8EC", waterway = "#A5CBE6",
        landcover = "#D6E8CC", building = "#E2DDD3",
        major = "#F2B544", mid = "#FFFFFF", minor = "#EAE6DE",
        casing = "#B9AF9F",
        label = "#3A3A3A", halo = "#FFFFFF", waterLabel = "#2F6A96"
    )

    private val NIGHT = Palette(
        background = "#1E232A",
        water = "#22384C", waterway = "#2A4A63",
        landcover = "#24332C", building = "#2B3139",
        major = "#FFC857", mid = "#E9E4D8", minor = "#3E4752",
        casing = "#101317",
        label = "#E4E6EA", halo = "#1E232A", waterLabel = "#8FB8D8"
    )

    private var lastStyle: Style? = null
    private var buildingsOn = false

    /** Włącza albo wyłącza budynki 3D (tylko gdy stan się zmienia, żeby nie obciążać telefonu). */
    fun setBuildings(style: Style, on: Boolean) {
        if (style !== lastStyle) { lastStyle = style; buildingsOn = false }
        if (on == buildingsOn) return
        buildingsOn = on
        try {
            for (layer in style.layers) {
                if (layer is FillExtrusionLayer) layer.setProperties(
                    PropertyFactory.visibility(if (on) Property.VISIBLE else Property.NONE)
                )
            }
        } catch (e: Exception) { }
    }

    fun apply(style: Style, styleName: String) {
        val p = if (styleName == "dark") NIGHT else DAY
        // Budynki 3D: ukryte na co dzień, włączane przy pochyleniu kamery przed skrzyżowaniem
        lastStyle = style
        buildingsOn = false
        try {
            for (layer in style.layers) {
                if (layer is FillExtrusionLayer) layer.setProperties(
                    PropertyFactory.visibility(Property.NONE),
                    PropertyFactory.fillExtrusionColor(p.building),
                    PropertyFactory.fillExtrusionOpacity(0.9f),
                    PropertyFactory.fillExtrusionHeight(Expression.get("render_height"))
                )
            }
        } catch (e: Exception) { }
        try {
            for (layer in style.layers) {
                when (layer) {
                    is BackgroundLayer -> layer.setProperties(PropertyFactory.backgroundColor(p.background))

                    is FillLayer -> when (layer.sourceLayer) {
                        "water" -> layer.setProperties(PropertyFactory.fillColor(p.water))
                        "landcover", "park" -> layer.setProperties(
                            PropertyFactory.fillColor(p.landcover),
                            PropertyFactory.fillOpacity(0.85f)
                        )
                        "building" -> layer.setProperties(
                            PropertyFactory.fillColor(p.building),
                            PropertyFactory.fillOpacity(0.6f)   // mniej szumu w tle
                        )
                    }

                    is LineLayer -> {
                        val id = layer.id.lowercase()
                        if (layer.sourceLayer == "transportation" &&
                            !id.contains("rail") && !id.contains("ferry") && !id.contains("transit")
                        ) {
                            if (id.contains("casing")) {
                                layer.setProperties(PropertyFactory.lineColor(p.casing))
                            } else {
                                layer.setProperties(PropertyFactory.lineColor(roadColors(p)))
                            }
                        }
                        if (layer.sourceLayer == "waterway") {
                            layer.setProperties(PropertyFactory.lineColor(p.waterway))
                        }
                    }

                    is SymbolLayer -> when (layer.sourceLayer) {
                        // Nazwy ulic: wyraźniejsze, bez nachodzenia na siebie
                        "transportation_name" -> layer.setProperties(
                            PropertyFactory.textColor(p.label),
                            PropertyFactory.textHaloColor(p.halo),
                            PropertyFactory.textHaloWidth(1.6f),
                            PropertyFactory.textAllowOverlap(false),
                            PropertyFactory.textPadding(6f)
                        )
                        "place" -> layer.setProperties(
                            PropertyFactory.textColor(p.label),
                            PropertyFactory.textHaloColor(p.halo),
                            PropertyFactory.textHaloWidth(1.6f)
                        )
                        "water_name" -> layer.setProperties(
                            PropertyFactory.textColor(p.waterLabel),
                            PropertyFactory.textHaloColor(p.halo),
                            PropertyFactory.textHaloWidth(1.4f)
                        )
                        "poi" -> layer.setProperties(
                            PropertyFactory.textColor(p.label),
                            PropertyFactory.textHaloColor(p.halo),
                            PropertyFactory.textHaloWidth(1.4f),
                            PropertyFactory.textAllowOverlap(false)
                        )
                    }
                }
            }
        } catch (e: Exception) {
            // Gdy styl ma inną budowę, zostawiamy go bez zmian
        }
    }

    /** Główne drogi wyraźne, lokalne subtelne. */
    private fun roadColors(p: Palette): Expression = Expression.match(
        Expression.get("class"),
        c(p.minor),
        Expression.stop("motorway", c(p.major)),
        Expression.stop("trunk", c(p.major)),
        Expression.stop("primary", c(p.mid)),
        Expression.stop("secondary", c(p.mid))
    )

    private fun c(hex: String) = Expression.color(Color.parseColor(hex))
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