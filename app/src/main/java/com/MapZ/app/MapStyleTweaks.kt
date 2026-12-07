package com.MapZ.app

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
        val casingMajor: String, // obwódka autostrad i dróg krajowych: mocniejsza niż reszty
        val faint: String,       // service, track, path: ciemniejsze i wyciszone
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
        // Wyraźna hierarchia: główne drogi w tonie żółci akcentu z mocną obwódką, średnie białe, lokalne szare
        major = "#FFD66B", mid = "#FFFFFF", minor = "#EBEDEF",
        casing = "#B7BCC4", casingMajor = "#B98B24", faint = "#D9DCE0",
        label = "#2F353C", halo = "#FFFFFF", waterLabel = "#4F7390"
    )

    // Noc: chłodny grafit w odcieniu paneli Cockpit (#15181D), żeby mapa i panele były jedną całością.
    // Woda i parki mocno wyciszone, szare drogi z lekką chłodną nutą, ciepłe bursztynowe autostrady,
    // a trasa (limonka i jasny błękit) odcina się od tła. Etykiety jasne, bo na motocyklu czyta się je z daleka.
    private val NIGHT = Palette(
        background = "#1C2129",
        water = "#0E1722", waterway = "#132131",
        landcover = "#1E2D2B", building = "#3C4656",
        // Drogi i budynki jaśniejsze niż wcześniej (#A68A55 / #617088 / #454F5F / #272E38): w nocy zlewały się z tłem
        major = "#CDAA62", mid = "#8294B1", minor = "#5C6779",
        casing = "#12161C", casingMajor = "#0B0E12", faint = "#434D5C",
        label = "#C9D1DD", halo = "#1C2129", waterLabel = "#6F8BA8"
    )

    // Klasyczny wygląd (jak Mapy Google)
    private val DAY_GM = Palette(
        background = "#F2F3F5",
        water = "#9CD5F5", waterway = "#8ACAF0",
        landcover = "#CDEBC8", building = "#E4E6EA",
        major = "#9AA5BA", mid = "#AEB8C9", minor = "#C2C9D6",
        casing = "#8C97AB", casingMajor = "#7A869C", faint = "#D3D8E1",
        label = "#3C4043", halo = "#FFFFFF", waterLabel = "#1967D2"
    )

    private val NIGHT_GM = Palette(
        background = "#243A5C",
        water = "#123067", waterway = "#173874",
        landcover = "#16566A", building = "#33497A",
        major = "#9DA9E0", mid = "#8793CC", minor = "#717EB8",
        casing = "#344573", casingMajor = "#26335A", faint = "#5C679C",
        label = "#F1F3F6", halo = "#243A5C", waterLabel = "#9EC3FA"
    )

    /** Najniższy budynek 3D w metrach: poniżej (domki, szopy) płaska mapa, bez „rozrzuconych kresek”. */
    private const val MIN_BUILDING_HEIGHT_M = 8.0

    private var lastStyle: Style? = null
    private var buildingsOn = false

    /**
     * Tabliczki numerów dróg (np. N242) rysuje styl bazowy pod linią trasy, więc trasa zakrywała cyfry.
     * Tworzymy ich kopie tuż nad trasą (oryginały chowamy) i rzadziej je powtarzamy.
     * Gdy styl ma inną budowę albo kopiowanie się nie uda, zostają oryginały.
     */
    fun liftShields(style: Style, aboveLayerId: String) {
        try {
            val shields = style.layers.filterIsInstance<SymbolLayer>()
                .filter { it.id.contains("shield") && !it.id.endsWith("-top") }
            for (l in shields) {
                try {
                    val top = SymbolLayer(l.id + "-top", l.sourceId)
                    top.sourceLayer = l.sourceLayer
                    l.filter?.let { top.setFilter(it) }
                    top.minZoom = l.minZoom
                    top.maxZoom = l.maxZoom
                    val copied = listOf<org.maplibre.android.style.layers.PropertyValue<*>>(
                        l.iconImage, l.iconTextFit, l.iconTextFitPadding, l.iconRotationAlignment,
                        l.iconAllowOverlap, l.iconPadding, l.symbolPlacement,
                        l.textField, l.textFont, l.textSize, l.textColor, l.textHaloColor, l.textHaloWidth,
                        l.textRotationAlignment, l.textAllowOverlap, l.textPadding, l.textMaxAngle
                    ).filter { !it.isNull }
                    top.setProperties(*copied.toTypedArray(), PropertyFactory.symbolSpacing(420f))
                    if (style.getLayer(aboveLayerId) != null) style.addLayerAbove(top, aboveLayerId) else style.addLayer(top)
                    l.setProperties(PropertyFactory.visibility(Property.NONE))
                } catch (e: Exception) { }
            }
        } catch (e: Exception) { }
    }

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
                // Zabudowa 3D tylko tam, gdzie pomaga: niskie budynki (szopy, domki na wsi) wyglądały jak rozrzucone kreski,
                // więc zostają tylko wyższe (miasta), i to dopiero z bliska
                if (layer is FillExtrusionLayer) {
                    layer.setFilter(Expression.gte(Expression.toNumber(Expression.get("render_height")), Expression.literal(MIN_BUILDING_HEIGHT_M)))
                    layer.setMinZoom(15f)
                }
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
                                layer.setProperties(PropertyFactory.lineColor(casingColors(p)))
                            } else {
                                layer.setProperties(PropertyFactory.lineColor(roadColors(p)))
                            }
                            roadWidth(id)?.let { layer.setProperties(PropertyFactory.lineWidth(it)) }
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
                            // Rozmiar rośnie z zoomem (czytelne z daleka od kierownicy), obwódka szersza w stylu ciemnym
                            PropertyFactory.textSize(Expression.interpolate(
                                Expression.linear(), Expression.zoom(),
                                Expression.stop(11, 9f), Expression.stop(14, 11.5f), Expression.stop(17, 14f), Expression.stop(19, 16f))),
                            PropertyFactory.textHaloWidth(if (styleName == "dark") 2.0f else 1.6f),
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

    /** Główne drogi wyraźne, lokalne subtelne, dojazdy i ścieżki najciszej. */
    private fun roadColors(p: Palette): Expression = Expression.match(
        Expression.get("class"),
        c(p.minor),
        Expression.stop("motorway", c(p.major)),
        Expression.stop("trunk", c(p.major)),
        Expression.stop("primary", c(p.mid)),
        Expression.stop("secondary", c(p.mid)),
        Expression.stop("tertiary", c(p.minor)),
        Expression.stop("minor", c(p.minor)),
        Expression.stop("service", c(p.faint)),
        Expression.stop("track", c(p.faint)),
        Expression.stop("path", c(p.faint)),
        Expression.stop("pedestrian", c(p.faint)),
        Expression.stop("cycleway", c(p.faint)),
        Expression.stop("footway", c(p.faint))
    )

    /** Obwódka: mocniejsza dla autostrad, dróg krajowych i średnich, delikatniejsza dla lokalnych. */
    private fun casingColors(p: Palette): Expression = Expression.match(
        Expression.get("class"),
        c(p.casing),
        Expression.stop("motorway", c(p.casingMajor)),
        Expression.stop("trunk", c(p.casingMajor)),
        Expression.stop("primary", c(p.casingMajor))
    )

    /**
     * Grubość linii po zoomie dla autostrad, dróg krajowych i głównych (ok. 25% więcej niż bazowy styl), także obwódek (+2 px).
     * Pozostałe klasy zostają ze stylem bazowym. Łączniki (link) są cieńsze.
     */
    private fun roadWidth(id: String): Expression? {
        val major = id.contains("motorway") || id.contains("trunk") || id.contains("primary")
        if (!major) return null
        val k = (if (id.contains("link")) 0.6f else 1f) * (if (id.contains("primary") && !id.contains("trunk")) 0.8f else 1f)
        val extra = if (id.contains("casing")) 2f else 0f
        return Expression.interpolate(
            Expression.exponential(1.4f), Expression.zoom(),
            Expression.stop(6, 0.6f * k + extra * 0.3f),
            Expression.stop(10, 1.8f * k + extra * 0.5f),
            Expression.stop(13, 4.5f * k + extra),
            Expression.stop(16, 11f * k + extra),
            Expression.stop(19, 26f * k + extra * 2f)
        )
    }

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
                .withProperties(PropertyFactory.rasterOpacity(0.9f))
            if (style.getLayer(belowLayerId) != null) style.addLayerBelow(layer, belowLayerId) else style.addLayer(layer)
        } catch (e: Exception) {
            // korki to dodatek: błąd nie może zepsuć mapy
        }
    }
}
