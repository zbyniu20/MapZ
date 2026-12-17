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
        val waterLabel: String,
        val landuse: String = background   // zabudowa i tereny miejskie w nocy (Szkło: odcień jaśniejszy od tła, żeby miasto nie zlewało się z nim)
    )

    // Dzień: chłodna, stonowana mapa dopasowana do białych paneli i zielonego akcentu,
    // białe drogi z cienką obwódką, łagodna woda i zieleń (trasa i panele mają się wyróżniać, nie mapa)
    private val DAY = Palette(
        background = "#EDE9E0",
        water = "#CFDDE3", waterway = "#C0D3DD",
        landcover = "#DDE3D0", building = "#B8B1A2",   // kontrast względem tła ok. 1,8:1 jak w nocnej palecie (wcześniej #E6E1D7 niemal zlewał się z tłem)
        // Wyraźna hierarchia w neutralnych odcieniach (bursztyn zostaje dla trasy, znacznika i interfejsu):
        // główne drogi ciepła biel z mocną szarą obwódką, średnie białe, lokalne szare
        major = "#FBF7EC", mid = "#FFFDF8", minor = "#EFEBE2",
        casing = "#BDB7AA", casingMajor = "#968F80", faint = "#DDD8CD",
        label = "#2F2B25", halo = "#FBF8F2", waterLabel = "#6C8AA3"
    )

    // Noc: chłodny grafit w odcieniu paneli Cockpit (#15181D), żeby mapa i panele były jedną całością.
    // Woda i parki mocno wyciszone, szare drogi z lekką chłodną nutą, ciepłe bursztynowe autostrady,
    // a trasa (limonka i jasny błękit) odcina się od tła. Etykiety jasne, bo na motocyklu czyta się je z daleka.
    private val NIGHT = Palette(
        background = "#181D25",
        water = "#0C1520", waterway = "#132131",
        landcover = "#1E2D2B", building = "#3C4656",
        // Drogi neutralne (bez bursztynu, żeby znacznik i trasa miały kolor tylko dla siebie), lokalne wyraźnie jaśniejsze od tła
        major = "#AEB7C4", mid = "#8EA0BC", minor = "#76839A",
        casing = "#12161C", casingMajor = "#0B0E12", faint = "#5A667A",
        label = "#C9D1DD", halo = "#181D25", waterLabel = "#56708A"
    )

    /**
     * Noc na ekranie auta: ciemniejsza i mniej nasycona niż na telefonie, żeby mapa nie rozświetlała kabiny.
     * Układ jasności dróg ten sam (główne jaśniejsze od lokalnych), tylko niżej o ok. 20%.
     */
    private val NIGHT_CAR = Palette(
        background = "#12161C",
        water = "#090F18", waterway = "#0E1826",
        landcover = "#161F1E", building = "#2A323E",
        major = "#8E97A4", mid = "#707F96", minor = "#5B667A",
        casing = "#0C0F13", casingMajor = "#080A0D", faint = "#434D5C",
        label = "#B5BDC9", halo = "#12161C", waterLabel = "#44586E"
    )

    /**
     * Szkło, noc (motocockpit_dark.json, sekcja map): chłodny granat, wyraźna woda i zieleń (Holandia: kanały, łąki, wały),
     * drogi cienkie i neutralne z ciemną obwódką, budynki ciche, żeby trasa (cyjan/pomarańcz) i panele były na pierwszym planie.
     */
    private val GLASS_NIGHT = Palette(
        background = "#243246",
        water = "#1F5F86", waterway = "#3C88B2",
        landcover = "#2F6048", building = "#3A495E",
        major = "#E6ECF4", mid = "#C3CFDD", minor = "#8FA1B7",
        casing = "#141D2A", casingMajor = "#101823", faint = "#3E4D63",
        label = "#E4EAF2", halo = "#243246", waterLabel = "#9CCBE8",
        landuse = "#2A3A50"
    )

    /** Szkło, dzień (motocockpit_light.json): chłodne tło, łagodny błękit wody i świeża zieleń, białe drogi z cienką szarą obwódką. */
    private val GLASS_DAY = Palette(
        background = "#E2E8F0",
        water = "#8CC4EE", waterway = "#7DB9E8",
        landcover = "#CBE0B5", building = "#CDD4DE",
        major = "#FFFFFF", mid = "#FFFFFF", minor = "#F6F8FB",
        casing = "#A9B6C6", casingMajor = "#94A3B8", faint = "#E8EDF3",
        label = "#1E293B", halo = "#F1F5F9", waterLabel = "#2F6DA3"
    )

    /** Szkło, noc na ekranie auta: jak [GLASS_NIGHT], ale ciemniej i spokojniej (mapa nie rozświetla kabiny). */
    private val GLASS_NIGHT_CAR = Palette(
        background = "#1A2536",
        water = "#184B6B", waterway = "#2F6D8F",
        landcover = "#24503A", building = "#2E3B4D",
        major = "#B9C4D2", mid = "#9AA9BB", minor = "#72839A",
        casing = "#0F1620", casingMajor = "#0B121A", faint = "#313F54",
        label = "#C9D3DF", halo = "#1A2536", waterLabel = "#7FAECB",
        landuse = "#202E41"
    )

    private var declutterStyle: Style? = null
    private val origFilters = HashMap<String, Expression?>()

    /**
     * Mniej drobiazgów na ekranie auta: ikony POI ze stylu zostają tylko dla parkingów (zawsze), a w nawigacji (on) nazwy
     * ulic zostają tylko dla dróg głównych (autostrady, krajowe, wojewódzkie, powiatowe). W zabudowie nazwy osiedlowych uliczek
     * zakrywały trasę. Wyłączenie przywraca oryginalne filtry stylu.
     */
    fun setNavigationDeclutter(style: Style, on: Boolean) {
        try {
            if (declutterStyle !== style) { declutterStyle = style; origFilters.clear() }
            for (layer in style.layers) {
                if (layer !is SymbolLayer) continue
                when (layer.sourceLayer) {
                    // Ikony POI ze stylu bazowego znikają zawsze (na ekranie auta zostają tylko parkingi); stacje mają własne warstwy aplikacji
                    "poi" -> {
                        val orig = origFilters.getOrPut(layer.id) { layer.filter }
                        val parking = Expression.eq(Expression.get("class"), Expression.literal("parking"))
                        layer.setFilter(if (orig != null) Expression.all(orig, parking) else parking)
                    }
                    "transportation_name" -> {
                        if (layer.id.contains("shield")) continue
                        val orig = origFilters.getOrPut(layer.id) { layer.filter }
                        if (!on) {
                            if (orig != null) layer.setFilter(orig) else layer.setFilter(Expression.literal(true))
                        } else {
                            val major = Expression.match(
                                Expression.get("class"), Expression.literal(false),
                                Expression.stop("motorway", Expression.literal(true)),
                                Expression.stop("trunk", Expression.literal(true)),
                                Expression.stop("primary", Expression.literal(true)),
                                Expression.stop("secondary", Expression.literal(true)),
                                Expression.stop("tertiary", Expression.literal(true))
                            )
                            layer.setFilter(if (orig != null) Expression.all(orig, major) else major)
                        }
                    }
                }
            }
        } catch (e: Exception) { logIgnored("MapStyleTweaks", e) }
    }

    /**
     * Szkło na telefonie: drobne etykiety punktów (sklepy, kluby, pomniki, w widoku 3D pochylone kursywą) tylko rozpraszają,
     * więc zostają wyłącznie parkingi, jak w aucie. Nazwy ulic i miejscowości bez zmian. Stacje i szukane miejsca mają własne warstwy.
     */
    fun hideMinorPoi(style: Style) {
        try {
            for (layer in style.layers) {
                if (layer !is SymbolLayer || layer.sourceLayer != "poi") continue
                val orig = origFilters.getOrPut(layer.id) { layer.filter }
                val parking = Expression.eq(Expression.get("class"), Expression.literal("parking"))
                layer.setFilter(if (orig != null) Expression.all(orig, parking) else parking)
            }
        } catch (e: Exception) { logIgnored("MapStyleTweaks", e) }
    }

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
                } catch (e: Exception) { logIgnored("MapStyleTweaks", e) }
            }
        } catch (e: Exception) { logIgnored("MapStyleTweaks", e) }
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
        } catch (e: Exception) { logIgnored("MapStyleTweaks", e) }
    }

    private const val POI_DOT = "mz-poi-dot"
    private const val POI_PARKING = "mz-poi-parking"
    /** Ikony i nazwy miejsc (POI) pojawiają się dopiero od tego zoomu: mniej szumu na mapie przeglądania. */
    private const val POI_MIN_ZOOM = 15f

    /** Własne ikony POI w jednym, wyciszonym kolorze marki (jasny dzień: ciemny odcień, noc: jasny), z obwódką w kolorze tła. */
    private fun addPoiIcons(style: Style, dark: Boolean, halo: String) {
        val amber = CockpitMode.amber
        val ink = when {
            dark && amber -> "#C99A3F"
            dark -> "#8FB02F"
            amber -> "#8C5200"
            else -> "#4F7A00"
        }
        val size = 48
        val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
        val dot = android.graphics.Bitmap.createBitmap(size, size, android.graphics.Bitmap.Config.ARGB_8888)
        android.graphics.Canvas(dot).apply {
            paint.style = android.graphics.Paint.Style.FILL; paint.color = Color.parseColor(halo)
            drawCircle(size / 2f, size / 2f, size * 0.30f, paint)
            paint.color = Color.parseColor(ink)
            drawCircle(size / 2f, size / 2f, size * 0.20f, paint)
        }
        val park = android.graphics.Bitmap.createBitmap(size, size, android.graphics.Bitmap.Config.ARGB_8888)
        android.graphics.Canvas(park).apply {
            val r = android.graphics.RectF(size * 0.12f, size * 0.12f, size * 0.88f, size * 0.88f)
            paint.style = android.graphics.Paint.Style.FILL; paint.color = Color.parseColor(halo)
            drawRoundRect(r, size * 0.16f, size * 0.16f, paint)
            paint.style = android.graphics.Paint.Style.STROKE; paint.strokeWidth = size * 0.07f; paint.color = Color.parseColor(ink)
            drawRoundRect(r, size * 0.16f, size * 0.16f, paint)
            paint.style = android.graphics.Paint.Style.FILL; paint.textAlign = android.graphics.Paint.Align.CENTER
            paint.typeface = android.graphics.Typeface.DEFAULT_BOLD; paint.textSize = size * 0.50f
            drawText("P", size / 2f, size / 2f - (paint.ascent() + paint.descent()) / 2f, paint)
        }
        style.addImage(POI_DOT, dot)
        style.addImage(POI_PARKING, park)
    }

    fun apply(style: Style, styleName: String, car: Boolean = false) {
        // Szkło: własne palety mapy (telefon i auto)
        val glass = CockpitMode.glass
        val p = if (styleName == "dark") (if (glass) (if (car) GLASS_NIGHT_CAR else GLASS_NIGHT) else if (car) NIGHT_CAR else NIGHT)
        else (if (glass) GLASS_DAY else DAY)
        try { addPoiIcons(style, styleName == "dark", p.background) } catch (e: Exception) { logIgnored("MapStyleTweaks", e) }
        // Ekran auta: duże jednolite pola (tło, woda) dostają ledwie widoczną fakturę, a tereny zielone cienkie obrysy pól
        val texBg = TEX_BG + p.background
        val texWater = TEX_WATER + p.water
        if (car) try {
            // Nazwa zależy od koloru: MapLibre trzyma wzory w atlasie pod nazwą, więc po zmianie motywu stary wzór by zostawał
            style.addImage(texBg, noiseTile(p.background))
            style.addImage(texWater, noiseTile(p.water))
        } catch (e: Exception) { logIgnored("MapStyleTweaks", e) }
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
        } catch (e: Exception) { logIgnored("MapStyleTweaks", e) }
        try {
            for (layer in style.layers) {
                when (layer) {
                    is BackgroundLayer -> {
                        layer.setProperties(PropertyFactory.backgroundColor(p.background))
                        if (car) layer.setProperties(PropertyFactory.backgroundPattern(texBg))
                    }

                    is FillLayer -> when (layer.sourceLayer) {
                        "water" -> {
                            layer.setProperties(PropertyFactory.fillColor(p.water))
                            if (car) layer.setProperties(PropertyFactory.fillPattern(texWater))
                        }
                        "landcover", "park" -> {
                            // Mokradła ze stylu bazowego mają gotową teksturę (beż z rysunkiem trawy), której nie da się przemalować,
                            // więc wyglądały jak jasne plamy. Chowamy tę warstwę: teren zostaje w kolorze tła.
                            if (layer.id == "landcover_wetland") layer.setProperties(PropertyFactory.visibility(Property.NONE))
                            layer.setProperties(
                                PropertyFactory.fillColor(p.landcover),
                                PropertyFactory.fillOpacity(0.85f)
                            )
                            // Cienki obrys wielokąta (granice pól i parków) w nieco ciemniejszym odcieniu terenu
                            if (car) layer.setProperties(PropertyFactory.fillOutlineColor(shade(p.landcover, 0.82f)))
                        }
                        "building" -> layer.setProperties(
                            PropertyFactory.fillColor(p.building),
                            PropertyFactory.fillOpacity(0.6f)   // mniej szumu w tle
                        )
                        // Bazowy styl nocny ma własne, prawie czarne wypełnienia terenu (zabudowa, lotniska, molo).
                        // Na jaśniejszym tle byłyby czarnymi plamami, więc malujemy je kolorami naszej palety.
                        "landuse" -> if (styleName == "dark") layer.setProperties(
                            PropertyFactory.fillColor(if (layer.id.contains("park")) p.landcover else p.landuse)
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
                            roadWidth(id, glass)?.let { layer.setProperties(PropertyFactory.lineWidth(it)) }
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
                        // Nazwy wód ciszej niż nazwy dróg: mniejsze, półprzezroczyste, cienka obwódka, z odstępem od innych etykiet
                        "water_name" -> layer.setProperties(
                            PropertyFactory.textColor(p.waterLabel),
                            PropertyFactory.textOpacity(0.75f),
                            PropertyFactory.textHaloColor(p.halo),
                            PropertyFactory.textHaloWidth(0.8f),
                            PropertyFactory.textSize(Expression.interpolate(
                                Expression.linear(), Expression.zoom(),
                                Expression.stop(11, 7.5f), Expression.stop(15, 9f), Expression.stop(18, 10.5f))),
                            PropertyFactory.textAllowOverlap(false),
                            PropertyFactory.textPadding(10f)
                        )
                        // Nazwy kanałów i rzek (warstwa liniowa wód) miały rozmiar ze stylu bazowego i dominowały nad drogami:
                        // jedna mała, przygaszona nazwa, bez rozstrzelenia liter
                        "waterway" -> layer.setProperties(
                            PropertyFactory.textColor(p.waterLabel),
                            PropertyFactory.textOpacity(0.65f),
                            PropertyFactory.textHaloColor(p.halo),
                            PropertyFactory.textHaloWidth(0.8f),
                            PropertyFactory.textLetterSpacing(0.02f),
                            PropertyFactory.textSize(Expression.interpolate(
                                Expression.linear(), Expression.zoom(),
                                Expression.stop(12, 6.5f), Expression.stop(15, 8f), Expression.stop(18, 9.5f))),
                            PropertyFactory.textAllowOverlap(false),
                            PropertyFactory.textPadding(14f)
                        )
                        "poi" -> {
                            layer.setProperties(
                                PropertyFactory.textColor(p.label),
                                PropertyFactory.textHaloColor(p.halo),
                                PropertyFactory.textHaloWidth(1.4f),
                                PropertyFactory.textAllowOverlap(false),
                                // Jednolite, wyciszone ikony w odcieniu marki zamiast kolorowych ikon biblioteki stylu:
                                // parkingi mniejsze (kontur, bez niebieskiego wypełnienia), reszta to małe kropki
                                PropertyFactory.iconImage(Expression.match(
                                    Expression.get("class"), Expression.literal(POI_DOT),
                                    Expression.stop("parking", Expression.literal(POI_PARKING)))),
                                PropertyFactory.iconSize(Expression.match(
                                    Expression.get("class"), Expression.literal(0.5f),
                                    Expression.stop("parking", Expression.literal(0.42f)))),
                                PropertyFactory.iconOpacity(0.8f),
                                PropertyFactory.iconAllowOverlap(false),
                                PropertyFactory.iconOptional(true)
                            )
                            // Mniej etykiet: przystanki znikają, reszta dopiero z bliska
                            val orig = layer.filter
                            val noStops = Expression.neq(Expression.get("class"), Expression.literal("bus"))
                            layer.setFilter(if (orig != null) Expression.all(orig, noStops) else noStops)
                            if (layer.minZoom < POI_MIN_ZOOM) layer.setMinZoom(POI_MIN_ZOOM)
                        }
                    }
                }
            }
        } catch (e: Exception) {
            // Gdy styl ma inną budowę, zostawiamy go bez zmian
        }
    }

    private const val TEX_BG = "mz-tex-bg"
    private const val TEX_WATER = "mz-tex-water"

    /** Kolor przyciemniony (f < 1) albo rozjaśniony (f > 1) o stały mnożnik kanałów. */
    private fun shade(hex: String, f: Float): String {
        val col = Color.parseColor(hex)
        fun ch(v: Int) = (v * f).toInt().coerceIn(0, 255)
        return String.format("#%02X%02X%02X", ch(Color.red(col)), ch(Color.green(col)), ch(Color.blue(col)))
    }

    /**
     * Kafelek faktury 64x64: kolor bazowy z lekkim szumem jasności (±7 poziomów). Przy powtarzaniu daje ziarno, które nie
     * rzuca się w oczy, ale łamie jednolitą płaszczyznę na dużych polach (woda, tło).
     */
    private fun noiseTile(hex: String): android.graphics.Bitmap {
        val size = 64
        val base = Color.parseColor(hex)
        val rnd = java.util.Random(7)
        val px = IntArray(size * size) {
            val d = rnd.nextInt(15) - 7
            Color.rgb((Color.red(base) + d).coerceIn(0, 255), (Color.green(base) + d).coerceIn(0, 255), (Color.blue(base) + d).coerceIn(0, 255))
        }
        return android.graphics.Bitmap.createBitmap(px, size, size, android.graphics.Bitmap.Config.ARGB_8888)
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
    private fun roadWidth(id: String, glass: Boolean = false): Expression? {
        val major = id.contains("motorway") || id.contains("trunk") || id.contains("primary")
        if (!major) return null
        // Szkło: cieńsze drogi (ok. 80%) i tylko cienka obwódka (+0,8 px zamiast +2 px)
        val k = (if (id.contains("link")) 0.6f else 1f) * (if (id.contains("primary") && !id.contains("trunk")) 0.8f else 1f) * (if (glass) 0.8f else 1f)
        val extra = if (id.contains("casing")) (if (glass) 0.8f else 2f) else 0f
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
