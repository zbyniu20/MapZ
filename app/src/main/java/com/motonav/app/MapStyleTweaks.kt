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

    // Dzień: chłodna, stonowana mapa dopasowana do białych paneli i zielonego akcentu,
    // białe drogi z cienką obwódką, łagodna woda i zieleń (trasa i panele mają się wyróżniać, nie mapa)
    private val DAY = Palette(
        background = "#EDEFF1",
        water = "#CFE0EA", waterway = "#BFD6E3",
        landcover = "#DCE6D6", building = "#E3E4E6",
        major = "#FFFFFF", mid = "#FCFCFB", minor = "#F5F6F6",
        casing = "#D3D6DA",
        label = "#2F353C", halo = "#FFFFFF", waterLabel = "#4F7390"
    )

    // Noc: chłodny grafit w odcieniu paneli Cockpit (#15181D), żeby mapa i panele były jedną całością.
    // Woda i parki mocno wyciszone, szare drogi z lekką chłodną nutą, ciepłe bursztynowe autostrady,
    // a trasa (limonka i jasny błękit) odcina się od tła. Etykiety jasne, bo na motocyklu czyta się je z daleka.
    private val NIGHT = Palette(
        background = "#1C2129",
        water = "#0E1722", waterway = "#132131",
        landcover = "#1E2D2B", building = "#272E38",
        major = "#A68A55", mid = "#617088", minor = "#454F5F",
        casing = "#12161C",
        label = "#C9D1DD", halo = "#1C2129", waterLabel = "#6F8BA8"
    )

    // Klasyczny wygląd (jak Mapy Google)
    private val DAY_GM = Palette(
        background = "#F2F3F5",
        water = "#9CD5F5", waterway = "#8ACAF0",
        landcover = "#CDEBC8", building = "#E4E6EA",
        major = "#9AA5BA", mid = "#AEB8C9", minor = "#C2C9D6",
        casing = "#8C97AB",
        label = "#3C4043", halo = "#FFFFFF", waterLabel = "#1967D2"
    )

    private val NIGHT_GM = Palette(
        background = "#243A5C",
        water = "#123067", waterway = "#173874",
        landcover = "#16566A", building = "#33497A",
        major = "#9DA9E0", mid = "#8793CC", minor = "#717EB8",
        casing = "#344573",
        label = "#F1F3F6", halo = "#243A5C", waterLabel = "#9EC3FA"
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

    fun apply(style: Style, styleName: String, classic: Boolean = false) {
        val p = if (classic) { if (styleName == "dark") NIGHT_GM else DAY_GM } else { if (styleName == "dark") NIGHT else DAY }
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
                        // Bazowy styl nocny ma własne, prawie czarne wypełnienia terenu (zabudowa, lotniska, molo).
                        // Na jaśniejszym tle byłyby czarnymi plamami, więc malujemy je kolorami naszej palety.
                        "landuse" -> if (styleName == "dark") layer.setProperties(
                            PropertyFactory.fillColor(if (layer.id.contains("park")) p.landcover else p.background)
                        )
                        "aeroway" -> if (styleName == "dark") layer.setProperties(PropertyFactory.fillColor(p.building))
                        "transportation" -> if (styleName == "dark" && layer.id.contains("pier")) {
                            layer.setProperties(PropertyFactory.fillColor(p.minor))
                        }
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
