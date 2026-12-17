package com.MapZ.app

import org.maplibre.android.maps.Style
import org.maplibre.android.style.expressions.Expression
import org.maplibre.android.style.layers.CircleLayer
import org.maplibre.android.style.layers.FillLayer
import org.maplibre.android.style.layers.LineLayer
import org.maplibre.android.style.layers.Property
import org.maplibre.android.style.layers.PropertyFactory
import org.maplibre.android.style.layers.SymbolLayer
import org.maplibre.android.style.sources.GeoJsonOptions
import org.maplibre.android.style.sources.GeoJsonSource
import org.maplibre.geojson.Feature
import org.maplibre.geojson.FeatureCollection
import org.maplibre.geojson.LineString
import org.maplibre.geojson.Point

/**
 * Warstwy mapy aplikacji: nazwy źródeł/warstw, adres stylu i dodawanie warstw do stylu.
 * Przeniesione 1:1 z MapScreen.kt (Etap 1, paczka 1) — działanie bez zmian.
 * Wszystko siedzi w obiekcie MapLayers, żeby nazwy nie zderzały się z innymi plikami.
 */
object MapLayers {
    /** Czerwona linia nagrywanego przejazdu: pusta, gdy punktów jest mniej niż 2. Wspólne dla mapy telefonu i auta. */
    fun setRecordedTrack(style: Style, points: List<GeoPoint>) {
        val src = style.getSourceAs<GeoJsonSource>(REC_SOURCE) ?: return
        if (points.size < 2) {
            src.setGeoJson(FeatureCollection.fromFeatures(emptyList<Feature>()))
        } else {
            src.setGeoJson(Feature.fromGeometry(LineString.fromLngLats(points.map { Point.fromLngLat(it.lon, it.lat) })))
        }
    }

    /** Kolor akcentu na mapie: limonka (Klasyczny), bursztyn albo pomarańcz Szkła */
    fun brandHex(): String = when {
        CockpitMode.amber -> "#F6B53C"
        CockpitMode.glass -> "#FF7A1A"
        else -> "#A8DD24"
    }

    /** Kolor poświaty i koła dokładności wokół znacznika pozycji: w Szkle niebieski (jak strzałka), inaczej akcent stylu. */
    fun puckHex(): String = when {
        CockpitMode.glass -> if (CockpitMode.light) "#0EA5E9" else "#38BDF8"
        else -> brandHex()
    }


    // Darmowe style mapy bez klucza API (OpenFreeMap, dane OpenStreetMap)
    // Gotowy styl „dark” z OpenFreeMap jest bardzo ubogi (bez przystanków, ikon miejsc, budynków 3D i większości nazw ulic),
    // więc tryb ciemny to pełny styl „liberty” przemalowany nocną paletą z MapStyleTweaks (nazwa stylu „dark” zostaje w aplikacji)
    fun styleUrl(style: String) = "https://tiles.openfreemap.org/styles/${if (style == "dark") "liberty" else style}"

    const val ROUTE_SOURCE = "route-src"
    const val ALT_SOURCE = "alt-src"
    const val ALT_LAYER = "alt-route-line"
    const val WAYPOINT_SOURCE = "wp-src"
    const val PIN_SOURCE = "pin-src"
    const val SAVED_SOURCE = "saved-src"
    const val ME_SOURCE = "me-src"
    const val PASSED_HEAD_SOURCE = "passed-head-src"
    const val TAIL_SOURCE = "tail-src"                      // przerywana linia od końca trasy do celu leżącego poza drogą
    const val ALT_OFFER_SOURCE = "alt-offer-src"            // szybsza trasa zaproponowana w czasie jazdy (szara linia)
    const val ALT_OFFER_LABEL_SOURCE = "alt-offer-label-src"
    const val CURVE_SOURCE = "curve-src"
    const val TURN_SOURCE = "turn-src"
    const val MAN_LINE_SOURCE = "man-line-src"
    const val MAN_HEAD_SOURCE = "man-head-src"
    const val NEXT_STREET_SOURCE = "next-street-src"
    const val ME_ARROW_LAYER = "me-arrow"
    const val FUEL_SOURCE = "fuel-src"
    const val INCIDENT_SOURCE = "incident-src"
    const val POI_SOURCE = "poi-src"
    const val POI_CLUSTER_LAYER = "poi-cluster"
    const val POI_CLUSTER_MAX_ZOOM = 14
    const val RIDE_SOURCE = "ride-src"
    const val REC_SOURCE = "rec-src"                        // nagrywany właśnie przejazd (czerwona linia)
    const val CAMERA_SOURCE = "camera-src"
    const val ROUTE_LABEL_SOURCE = "route-label-src"
    const val ROUTE_LABEL_LAYER = "route-label"
    const val PROFILES = "kreta,bardzo,auto"

    fun lineData(r: RouteResult?): FeatureCollection =
        if (r == null) FeatureCollection.fromFeatures(emptyList<Feature>())
        else FeatureCollection.fromFeature(
            Feature.fromGeometry(LineString.fromLngLats(r.points.map { Point.fromLngLat(it.lon, it.lat) }))
        )

    /** Miękka poświata pod znacznikiem kołowym (głębia): większe, rozmyte, półprzezroczyste koło w kolorze znacznika. */
    private fun glow(id: String, source: String, hex: String, radius: Float): CircleLayer =
        CircleLayer(id, source).withProperties(
            PropertyFactory.circleRadius(radius),
            PropertyFactory.circleColor(hex),
            PropertyFactory.circleOpacity(0.28f),
            PropertyFactory.circleBlur(0.8f)
        )

    const val PINNED_SOURCE = "pinned-poi-src"
    const val PINNED_LAYER = "pinned-poi"
    const val PINNED_MIN_ZOOM = 14f

    fun addAppLayers(style: Style) {
        // Stałe ikony wybranych kategorii (apteki, bankomaty, noclegi…): dodane jako pierwsze, więc leżą POD trasą
        // i jej obwódką (nie zasłaniają jej); klikalne przez zapytanie o warstwę PINNED_LAYER
        style.addSource(GeoJsonSource(PINNED_SOURCE))
        PoiCategory.values().forEach { style.addImage("pinned-${it.name}", CockpitMarker.poiBadge(72, it.glyph)) }
        style.addLayer(
            SymbolLayer(PINNED_LAYER, PINNED_SOURCE).withProperties(
                PropertyFactory.iconImage(Expression.concat(Expression.literal("pinned-"), Expression.get("cat"))),
                PropertyFactory.iconAllowOverlap(false),
                PropertyFactory.iconIgnorePlacement(false),
                PropertyFactory.iconPadding(4f),
                PropertyFactory.iconSize(Expression.interpolate(
                    Expression.linear(), Expression.zoom(),
                    Expression.stop(14, 0.6f), Expression.stop(17, 0.85f)))
            ).also { it.minZoom = PINNED_MIN_ZOOM }
        )
        // Trasa alternatywna: szara, pod główną
        style.addSource(GeoJsonSource(ALT_SOURCE))
        // Alternatywy są cieńsze i wyblakłe od wybranej trasy (ta ma obwódkę 14 i linię 10). Jasna obwódka zamiast
        // ciemnej: na jasnej mapie ciemna dawała „brudny” efekt.
        style.addLayer(
            LineLayer("alt-route-casing", ALT_SOURCE).withProperties(
                PropertyFactory.lineColor("#FFFFFF"),
                PropertyFactory.lineWidth(7.5f),
                PropertyFactory.lineOpacity(0.5f),
                PropertyFactory.lineCap(Property.LINE_CAP_ROUND),
                PropertyFactory.lineJoin(Property.LINE_JOIN_ROUND)
            )
        )
        style.addLayer(
            LineLayer(ALT_LAYER, ALT_SOURCE).withProperties(
                PropertyFactory.lineColor("#8E9196"),
                PropertyFactory.lineWidth(5f),
                PropertyFactory.lineOpacity(0.7f),
                PropertyFactory.lineCap(Property.LINE_CAP_ROUND),
                PropertyFactory.lineJoin(Property.LINE_JOIN_ROUND)
            )
        )
        // Szybsza trasa z propozycji w czasie jazdy: szara linia pod główną, z dymkiem „-N min”
        style.addSource(GeoJsonSource(ALT_OFFER_SOURCE))
        style.addLayer(
            LineLayer("alt-offer-casing", ALT_OFFER_SOURCE).withProperties(
                PropertyFactory.lineColor("#2B2E33"),
                PropertyFactory.lineWidth(routeWidth(11f)),
                PropertyFactory.lineOpacity(0.45f),
                PropertyFactory.lineCap(Property.LINE_CAP_ROUND),
                PropertyFactory.lineJoin(Property.LINE_JOIN_ROUND)
            )
        )
        style.addLayer(
            LineLayer("alt-offer-line", ALT_OFFER_SOURCE).withProperties(
                PropertyFactory.lineColor("#9AA0A6"),
                PropertyFactory.lineWidth(routeWidth(8f)),
                PropertyFactory.lineOpacity(0.9f),
                PropertyFactory.lineCap(Property.LINE_CAP_ROUND),
                PropertyFactory.lineJoin(Property.LINE_JOIN_ROUND)
            )
        )
        // Cel leży poza drogą: od końca trasy do pinezki biegnie cienka przerywana linia (dojście lub dojazd bez drogi)
        style.addSource(GeoJsonSource(TAIL_SOURCE))
        style.addLayer(
            LineLayer("route-tail", TAIL_SOURCE).withProperties(
                PropertyFactory.lineColor("#6B7280"),
                PropertyFactory.lineWidth(routeWidth(5f)),
                PropertyFactory.lineDasharray(arrayOf(1.2f, 1.8f)),
                PropertyFactory.lineCap(Property.LINE_CAP_BUTT),
                PropertyFactory.lineJoin(Property.LINE_JOIN_ROUND)
            )
        )
        // Wybrana trasa: jedna linia z gradientem krętości (lineMetrics = postęp wzdłuż linii, potrzebny do gradientu)
        style.addSource(GeoJsonSource(ROUTE_SOURCE, GeoJsonOptions().withLineMetrics(true)))
        // Szeroka, bardzo miękka poświata (głębia): gradient i widoczność ustawia RouteGradient.apply
        style.addLayer(
            LineLayer("route-glow-wide", ROUTE_SOURCE).withProperties(
                PropertyFactory.lineColor(curvyColor()),
                PropertyFactory.lineWidth(routeWidth(48f)),
                PropertyFactory.lineOpacity(0.10f),
                PropertyFactory.lineBlur(14f),
                PropertyFactory.lineCap(Property.LINE_CAP_ROUND),
                PropertyFactory.lineJoin(Property.LINE_JOIN_ROUND)
            )
        )
        style.addLayer(
            LineLayer("route-glow", ROUTE_SOURCE).withProperties(
                PropertyFactory.lineColor(curvyColor()),
                PropertyFactory.lineWidth(routeWidth(28f)),
                PropertyFactory.lineOpacity(0.18f),
                PropertyFactory.lineBlur(6f),
                PropertyFactory.lineCap(Property.LINE_CAP_ROUND),
                PropertyFactory.lineJoin(Property.LINE_JOIN_ROUND)
            )
        )
        style.addLayer(
            LineLayer("route-casing", ROUTE_SOURCE).withProperties(
                PropertyFactory.lineColor("#7A2E00"),
                PropertyFactory.lineWidth(11f),
                PropertyFactory.lineCap(Property.LINE_CAP_ROUND),
                PropertyFactory.lineJoin(Property.LINE_JOIN_ROUND)
            )
        )
        style.addLayer(
            LineLayer("route-line", ROUTE_SOURCE).withProperties(
                PropertyFactory.lineColor(MOTO_ORANGE_HEX),
                PropertyFactory.lineWidth(7f),
                PropertyFactory.lineCap(Property.LINE_CAP_ROUND),
                PropertyFactory.lineJoin(Property.LINE_JOIN_ROUND)
            )
        )
        // Jasny odblask pośrodku linii (świetlna „rurka”); podczas rysowania trasy ma jaśniejszą głowicę
        style.addLayer(
            LineLayer("route-shine", ROUTE_SOURCE).withProperties(
                PropertyFactory.lineColor("#FFFFFF"),
                PropertyFactory.lineWidth(routeWidth(3f)),
                PropertyFactory.lineOpacity(1f),
                PropertyFactory.lineCap(Property.LINE_CAP_ROUND),
                PropertyFactory.lineJoin(Property.LINE_JOIN_ROUND)
            )
        )
        // Tabliczki numerów dróg nad trasą (inaczej niebieska linia zakrywała cyfry)
        MapStyleTweaks.liftShields(style, "route-shine")
        // Krótki odcinek trasy tuż przed pojazdem (od pojazdu do granicy dalekiej części, patrz RouteNear): jednolity kolor,
        // odświeżany w każdej klatce, dzięki czemu przejechana droga znika natychmiast, a za pojazdem widać zwykłą ulicę
        style.addSource(GeoJsonSource(PASSED_HEAD_SOURCE))
        style.addLayer(
            LineLayer("route-near-casing", PASSED_HEAD_SOURCE).withProperties(
                PropertyFactory.lineColor("#FFFFFF"),
                PropertyFactory.lineWidth(routeWidth(14f)),
                PropertyFactory.lineCap(Property.LINE_CAP_BUTT),
                PropertyFactory.lineJoin(Property.LINE_JOIN_ROUND)
            )
        )
        style.addLayer(
            LineLayer("route-near-line", PASSED_HEAD_SOURCE).withProperties(
                PropertyFactory.lineColor(curvyColor()),
                PropertyFactory.lineWidth(routeWidth(10f)),
                PropertyFactory.lineCap(Property.LINE_CAP_BUTT),
                PropertyFactory.lineJoin(Property.LINE_JOIN_ROUND)
            )
        )
        // Nagrywany przejazd: czerwona linia z ciemnoczerwonym obrysem, nad trasą i pod znacznikiem pojazdu
        style.addSource(GeoJsonSource(REC_SOURCE))
        style.addLayer(
            LineLayer("rec-casing", REC_SOURCE).withProperties(
                PropertyFactory.lineColor("#5C0A0A"),
                PropertyFactory.lineWidth(routeWidth(11f)),
                PropertyFactory.lineCap(Property.LINE_CAP_ROUND),
                PropertyFactory.lineJoin(Property.LINE_JOIN_ROUND)
            )
        )
        style.addLayer(
            LineLayer("rec-line", REC_SOURCE).withProperties(
                PropertyFactory.lineColor("#FF3B30"),
                PropertyFactory.lineWidth(routeWidth(7f)),
                PropertyFactory.lineCap(Property.LINE_CAP_ROUND),
                PropertyFactory.lineJoin(Property.LINE_JOIN_ROUND)
            )
        )
        // Zapisane miejsca (Dom, Praca, ulubione): okrągłe znaczniki z ikoną, pod punktami trasy; rodzaj w właściwości „k”
        style.addSource(GeoJsonSource(SAVED_SOURCE))
        style.addImage("saved-home", CockpitMarker.badge(88, false))
        style.addImage("saved-work", CockpitMarker.badge(88, true))
        style.addImage("saved-fav", CockpitMarker.badge(76, false, star = true))
        style.addLayer(
            SymbolLayer("saved-places", SAVED_SOURCE).withProperties(
                PropertyFactory.iconImage(Expression.concat(Expression.literal("saved-"), Expression.get("k"))),
                PropertyFactory.iconSize(1.0f),
                PropertyFactory.iconAllowOverlap(true),
                PropertyFactory.iconIgnorePlacement(true),
                // Dom i Praca nad ulubionymi, gdy leżą blisko siebie
                PropertyFactory.symbolSortKey(Expression.get("s"))
            )
        )
        // Punkty trasy
        style.addSource(GeoJsonSource(WAYPOINT_SOURCE))
        style.addLayer(glow("wp-glow", WAYPOINT_SOURCE, "#FFFFFF", 17f))
        // Pinezki Cockpit: cel (limonka z metą) i punkt pośredni (grafit z pierścieniem); rodzaj w właściwości „k”
        style.addImage("wp-end", CockpitMarker.flag(84))
        style.addImage("wp-via", CockpitMarker.pin(72, false))
        style.addImage("wp-fuel", CockpitMarker.viaPin(72, 0, true))
        for (n in 1..WaypointMarkers.MAX_NUMBERED) style.addImage("wp-via$n", CockpitMarker.viaPin(72, n, false))
        style.addLayer(
            SymbolLayer("wp-circle", WAYPOINT_SOURCE).withProperties(
                PropertyFactory.iconImage(Expression.concat(Expression.literal("wp-"), Expression.get("k"))),
                PropertyFactory.iconAnchor(Property.ICON_ANCHOR_BOTTOM),
                PropertyFactory.iconSize(1.3f),
                PropertyFactory.iconAllowOverlap(true),
                PropertyFactory.iconIgnorePlacement(true)
            )
        )
        // Pinezka wybranego miejsca (czerwona, jak w Mapach Google)
        style.addSource(GeoJsonSource(PIN_SOURCE))
        style.addLayer(glow("pin-glow", PIN_SOURCE, "#EA4335", 24f))
        style.addLayer(
            CircleLayer("pin-circle", PIN_SOURCE).withProperties(
                PropertyFactory.circleRadius(12f),
                PropertyFactory.circleColor("#EA4335"),
                PropertyFactory.circleStrokeColor("#FFFFFF"),
                PropertyFactory.circleStrokeWidth(3f)
            )
        )
        // Biała kropka pośrodku pinezki
        style.addLayer(
            CircleLayer("pin-dot", PIN_SOURCE).withProperties(
                PropertyFactory.circleRadius(4.5f),
                PropertyFactory.circleColor("#FFFFFF")
            )
        )
        // Fotoradary i odcinkowe pomiary
        style.addSource(GeoJsonSource(CAMERA_SOURCE))
        // Zapisany przejazd (pomarańczowa linia)
        style.addSource(GeoJsonSource(RIDE_SOURCE))
        style.addLayer(
            LineLayer("ride-line", RIDE_SOURCE).withProperties(
                PropertyFactory.lineColor("#E8710A"),
                PropertyFactory.lineWidth(5f),
                PropertyFactory.lineCap(Property.LINE_CAP_ROUND),
                PropertyFactory.lineJoin(Property.LINE_JOIN_ROUND)
            )
        )
        // Miejsca z kategorii (limonkowe kółka). Bliskie miejsca łączą się w grupy z liczbą
        // (klastrowanie MapLibre); powyżej zoomu POI_CLUSTER_MAX_ZOOM każde miejsce jest osobno.
        style.addSource(
            GeoJsonSource(
                POI_SOURCE,
                GeoJsonOptions()
                    .withCluster(true)
                    .withClusterRadius(50)
                    .withClusterMaxZoom(POI_CLUSTER_MAX_ZOOM)
            )
        )
        val isCluster = Expression.has("point_count")
        style.addLayer(glow("poi-glow", POI_SOURCE, brandHex(), 18f).withFilter(Expression.not(isCluster)))
        style.addLayer(
            CircleLayer("poi-circle", POI_SOURCE).withFilter(Expression.not(isCluster)).withProperties(
                PropertyFactory.circleRadius(9f),
                PropertyFactory.circleColor(brandHex()),
                PropertyFactory.circleStrokeColor("#141A06"),
                PropertyFactory.circleStrokeWidth(2.5f)
            )
        )
        // Grupa miejsc: większe kółko (rośnie z liczbą miejsc) w ciemnym stylu Cockpit z limonkową obwódką
        style.addLayer(
            CircleLayer(POI_CLUSTER_LAYER, POI_SOURCE).withFilter(isCluster).withProperties(
                PropertyFactory.circleRadius(
                    Expression.step(
                        Expression.get("point_count"),
                        Expression.literal(16f),
                        Expression.stop(10, 20f),
                        Expression.stop(30, 25f)
                    )
                ),
                PropertyFactory.circleColor("#141A06"),
                PropertyFactory.circleStrokeColor(brandHex()),
                PropertyFactory.circleStrokeWidth(3f)
            )
        )
        // Liczba miejsc w grupie. Gdy czcionki nie ma w stylu mapy, liczba się nie pokaże (samo kółko zostaje).
        style.addLayer(
            SymbolLayer("poi-cluster-count", POI_SOURCE).withFilter(isCluster).withProperties(
                PropertyFactory.textField(Expression.toString(Expression.get("point_count"))),
                PropertyFactory.textFont(arrayOf("Noto Sans Regular")),
                PropertyFactory.textSize(13f),
                PropertyFactory.textColor(brandHex()),
                PropertyFactory.textAllowOverlap(true),
                PropertyFactory.textIgnorePlacement(true)
            )
        )
        // Utrudnienia (TomTom): czerwone kółka
        style.addSource(GeoJsonSource(INCIDENT_SOURCE))
        style.addLayer(glow("incident-glow", INCIDENT_SOURCE, "#D84315", 18f))
        style.addLayer(
            CircleLayer("incident-circle", INCIDENT_SOURCE).withProperties(
                PropertyFactory.circleRadius(9f),
                PropertyFactory.circleColor("#D84315"),
                PropertyFactory.circleStrokeColor("#FFFFFF"),
                PropertyFactory.circleStrokeWidth(2.5f)
            )
        )
        // Stacje paliw na trasie
        style.addSource(GeoJsonSource(FUEL_SOURCE))
        // Kafelek z nazwą stacji (obraz „fuel-tile-<nazwa>” dodawany w MapScreen); id warstwy bez zmian,
        // bo po nim działa stuknięcie w stację w czasie nawigacji
        style.addLayer(
            SymbolLayer("fuel-circle", FUEL_SOURCE).withProperties(
                PropertyFactory.iconImage(Expression.get("img")),
                // Dziobek kafelka wskazuje dokładnie punkt stacji, więc kotwica zostaje na dolnej krawędzi (bez przesunięcia)
                PropertyFactory.iconAnchor(Property.ICON_ANCHOR_BOTTOM),
                PropertyFactory.iconAllowOverlap(false),
                PropertyFactory.iconIgnorePlacement(false),
                PropertyFactory.iconPadding(2f)
            )
        )
        // Strzałka manewru jak farba na asfalcie (geometria w ManeuverCarpet): pas o szerokości w metrach z gradientem
        // wzdłuż linii (wyłania się z drogi), miękkie rozmyte krawędzie i prosty grot z zaokrąglonymi rogami.
        // Bez ostrej obwódki, cienia i błysków: ma wyglądać jak oznakowanie, nie jak naklejka.
        // lineMetrics jest potrzebne do gradientu wzdłuż linii.
        style.addSource(GeoJsonSource(MAN_LINE_SOURCE, GeoJsonOptions().withLineMetrics(true)))
        // Dywan manewru: limonka (Cockpit, Bursztyn) albo pomarańcz Szkła (jak karta manewru)
        val manHex = if (CockpitMode.glass) "#FF7A1A" else "#96CC1E"
        val manR = if (CockpitMode.glass) 255 else 150
        val manG = if (CockpitMode.glass) 122 else 204
        val manB = if (CockpitMode.glass) 26 else 30
        val isBody = Expression.eq(Expression.geometryType(), Expression.literal("LineString"))
        val isHead = Expression.eq(Expression.geometryType(), Expression.literal("Polygon"))
        fun fade(alphaMax: Double) = Expression.interpolate(
            Expression.linear(), Expression.lineProgress(),
            Expression.stop(0.0, Expression.rgba(manR, manG, manB, 0.0)),
            Expression.stop(0.55, Expression.rgba(manR, manG, manB, alphaMax * 0.85)),
            Expression.stop(1.0, Expression.rgba(manR, manG, manB, alphaMax))
        )
        style.addLayer(
            LineLayer("man-soft", MAN_LINE_SOURCE).withProperties(
                PropertyFactory.lineGradient(fade(0.40)),
                PropertyFactory.lineWidth(ManeuverCarpet.widthExpr(ManeuverCarpet.SOFT_W, 52.0, ManeuverCarpet.SOFT_MIN_PX)),
                PropertyFactory.lineBlur(5f),
                PropertyFactory.lineCap(Property.LINE_CAP_ROUND),
                PropertyFactory.lineJoin(Property.LINE_JOIN_ROUND)
            ).also { it.setFilter(isBody) }
        )
        style.addLayer(
            LineLayer("man-core", MAN_LINE_SOURCE).withProperties(
                PropertyFactory.lineGradient(fade(0.93)),
                PropertyFactory.lineWidth(ManeuverCarpet.widthExpr(ManeuverCarpet.BODY_W, 52.0, ManeuverCarpet.BODY_MIN_PX)),
                PropertyFactory.lineBlur(1.4f),
                PropertyFactory.lineCap(Property.LINE_CAP_BUTT),
                PropertyFactory.lineJoin(Property.LINE_JOIN_ROUND)
            ).also { it.setFilter(isBody) }
        )
        style.addLayer(
            LineLayer("man-head-soft", MAN_LINE_SOURCE).withProperties(
                PropertyFactory.lineColor(manHex),
                PropertyFactory.lineOpacity(0.40f),
                PropertyFactory.lineWidth(8f),
                PropertyFactory.lineBlur(5f),
                PropertyFactory.lineJoin(Property.LINE_JOIN_ROUND)
            ).also { it.setFilter(isHead) }
        )
        style.addLayer(
            FillLayer("man-head-fill", MAN_LINE_SOURCE).withProperties(
                PropertyFactory.fillColor(manHex),
                PropertyFactory.fillOpacity(0.93f)
            ).also { it.setFilter(isHead) }   // bez filtra wypełniałaby też linię pasa jako wielokąt
        )
        style.addLayer(
            LineLayer("man-head-edge", MAN_LINE_SOURCE).withProperties(
                PropertyFactory.lineColor(manHex),
                PropertyFactory.lineOpacity(0.93f),
                PropertyFactory.lineWidth(4f),
                PropertyFactory.lineBlur(1.2f),
                PropertyFactory.lineJoin(Property.LINE_JOIN_ROUND),
                PropertyFactory.lineCap(Property.LINE_CAP_ROUND)
            ).also { it.setFilter(isHead) }
        )
        // Dymek z nazwą następnej ulicy
        style.addSource(GeoJsonSource(NEXT_STREET_SOURCE))
        style.addLayer(
            SymbolLayer("next-street", NEXT_STREET_SOURCE).withProperties(
                PropertyFactory.iconImage("next-street-img"),
                // Latarnia: ogonek na środku ("bottom"), stary dymek: w lewym dolnym rogu ("bottom-left")
                PropertyFactory.iconAnchor(Expression.get("anchor")),
                PropertyFactory.iconAllowOverlap(true),
                // Latarnia zajmuje swoje miejsce w układzie etykiet: pastylki stacji i nazwy z mapy pod nią ustępują,
                // zamiast prześwitywać albo wystawać zza niej
                PropertyFactory.iconIgnorePlacement(false)
            )
        )
        // Plakietka fotoradaru jak przy stacjach (obraz „cam-tile-…” z CameraTile, dodawany w MapScreen i CarMapRenderer).
        // Fotoradar jest ważny, więc zawsze się rysuje (bez ukrywania przy nakładaniu), także nad dymkiem następnej ulicy.
        style.addLayer(
            SymbolLayer("camera-circle", CAMERA_SOURCE).withProperties(
                PropertyFactory.iconImage(Expression.get("img")),
                PropertyFactory.iconAnchor(Property.ICON_ANCHOR_BOTTOM),
                PropertyFactory.iconAllowOverlap(true),
                PropertyFactory.iconIgnorePlacement(true)
            )
        )
        // Podświetlenie zakrętu przed nami (nad trasą)
        style.addSource(GeoJsonSource(CURVE_SOURCE))
        style.addLayer(
            LineLayer("curve-hl", CURVE_SOURCE).withProperties(
                PropertyFactory.lineColor(Expression.get("color")),
                PropertyFactory.lineWidth(9f),
                PropertyFactory.lineOpacity(0f),
                PropertyFactory.lineCap(Property.LINE_CAP_ROUND),
                PropertyFactory.lineJoin(Property.LINE_JOIN_ROUND)
            )
        )
        // Dymki z czasem przy wariantach trasy (wybrany wariant rysowany na wierzchu)
        style.addSource(GeoJsonSource(ROUTE_LABEL_SOURCE))
        style.addLayer(
            SymbolLayer(ROUTE_LABEL_LAYER, ROUTE_LABEL_SOURCE).withProperties(
                PropertyFactory.iconImage(Expression.get("img")),
                PropertyFactory.iconAnchor(Property.ICON_ANCHOR_BOTTOM),
                // Bąbelek zawsze się pokazuje, ale zajmuje miejsce na mapie: etykiety stacji paliw (warstwa niżej) ustępują mu
                PropertyFactory.iconAllowOverlap(true),
                PropertyFactory.iconIgnorePlacement(false),
                PropertyFactory.symbolSortKey(Expression.get("sort"))
            )
        )
        // Dymek „-N min” przy szybszej trasie z propozycji
        style.addSource(GeoJsonSource(ALT_OFFER_LABEL_SOURCE))
        style.addLayer(
            SymbolLayer("alt-offer-label", ALT_OFFER_LABEL_SOURCE).withProperties(
                PropertyFactory.iconImage(Expression.get("img")),
                PropertyFactory.iconAnchor(Property.ICON_ANCHOR_BOTTOM),
                PropertyFactory.iconAllowOverlap(true),
                PropertyFactory.iconIgnorePlacement(true)
            )
        )
        // Moja pozycja
        style.addSource(GeoJsonSource(ME_SOURCE))
        // Koło dokładności GPS: promień w metrach (właściwość „r” = metry / (78271,52 · cos szer.), px = r · 2^zoom), więc
        // skaluje się z zoomem jak prawdziwy zasięg błędu. Bez właściwości „r” (np. na ekranie auta) ma promień 0.
        style.addLayer(
            CircleLayer("me-accuracy", ME_SOURCE).withProperties(
                PropertyFactory.circleRadius(
                    Expression.interpolate(
                        Expression.exponential(2f), Expression.zoom(),
                        Expression.stop(0, Expression.toNumber(Expression.get("r"))),
                        Expression.stop(22, Expression.product(Expression.toNumber(Expression.get("r")), Expression.literal(4194304.0)))
                    )
                ),
                PropertyFactory.circleColor("#1E6FE8"),
                PropertyFactory.circleOpacity(0.12f),
                PropertyFactory.circleStrokeColor("#1E6FE8"),
                PropertyFactory.circleStrokeOpacity(0.35f),
                PropertyFactory.circleStrokeWidth(1f),
                PropertyFactory.circlePitchAlignment(Property.CIRCLE_PITCH_ALIGNMENT_MAP)
            )
        )
        // Dwa halo skalowane z zoomem (jak fizyczny zasięg), zewnętrzne bardzo miękkie, wewnętrzne bez obwódki
        style.addLayer(
            CircleLayer("me-halo-outer", ME_SOURCE).withProperties(
                PropertyFactory.circleRadius(
                    Expression.interpolate(
                        Expression.linear(), Expression.zoom(),
                        Expression.stop(12, 18f), Expression.stop(16, 40f), Expression.stop(19, 66f)
                    )
                ),
                PropertyFactory.circleColor("#1E6FE8"),
                PropertyFactory.circleOpacity(0.08f),
                PropertyFactory.circleBlur(0.9f)
            )
        )
        style.addLayer(
            CircleLayer("me-halo", ME_SOURCE).withProperties(
                PropertyFactory.circleRadius(
                    Expression.interpolate(
                        Expression.linear(), Expression.zoom(),
                        Expression.stop(12, 11f), Expression.stop(16, 22f), Expression.stop(19, 34f)
                    )
                ),
                PropertyFactory.circleColor("#1E6FE8"),
                PropertyFactory.circleOpacity(0.22f),
                PropertyFactory.circleBlur(0.35f)   // bez białej obwódki: sama miękka poświata
            )
        )
        // Stożek światła przed pojazdem (tylko Cockpit, tylko w nawigacji): kierunek jazdy widać z daleka
        style.addImage("me-beam", CockpitMarker.beam(256))
        style.addLayer(
            SymbolLayer("me-beam", ME_SOURCE).withProperties(
                PropertyFactory.iconImage("me-beam"),
                PropertyFactory.iconSize(0.7f),
                PropertyFactory.iconOpacity(0f),
                PropertyFactory.iconRotate(Expression.toNumber(Expression.get("b"))),
                PropertyFactory.iconAllowOverlap(true),
                PropertyFactory.iconIgnorePlacement(true),
                PropertyFactory.iconRotationAlignment(Property.ICON_ROTATION_ALIGNMENT_MAP),
                PropertyFactory.iconPitchAlignment(Property.ICON_PITCH_ALIGNMENT_MAP)
            )
        )
        // Strzałka pokazująca kierunek jazdy (obraca się razem z Tobą)
        style.addImage("me-puck", CockpitMarker.puck(96))
        style.addLayer(
            SymbolLayer(ME_ARROW_LAYER, ME_SOURCE).withProperties(
                PropertyFactory.iconImage("me-puck"),
                PropertyFactory.iconSize(1.35f),
                // Kierunek jazdy z właściwości „b” punktu (ustawianej razem z pozycją w każdej klatce)
                PropertyFactory.iconRotate(Expression.toNumber(Expression.get("b"))),
                PropertyFactory.iconAllowOverlap(true),
                // Pojazd ma pierwszeństwo przed etykietami POI (stacje paliw): zajmuje miejsce w kolizjach (ta warstwa leży
                // wyżej, więc jest rozmieszczana pierwsza) i ma zapas wokół, żeby pigułka nie siadała tuż przy strzałce
                PropertyFactory.iconIgnorePlacement(false),
                PropertyFactory.iconPadding(24f),
                PropertyFactory.iconRotationAlignment(Property.ICON_ROTATION_ALIGNMENT_MAP),
                PropertyFactory.iconPitchAlignment(Property.ICON_PITCH_ALIGNMENT_MAP)
            ).also { it.setFilter(Expression.neq(Expression.get("k"), Expression.literal(0))) }   // kierunek niewiarygodny (k = 0): bez strzałki
        )
        // Neutralny znacznik zamiast strzałki, gdy kierunek jazdy jest nieznany (strzałka „na północ” wprowadzałaby w błąd)
        style.addLayer(
            CircleLayer("me-dot", ME_SOURCE).withProperties(
                PropertyFactory.circleRadius(8f),
                PropertyFactory.circleColor("#FFFFFF"),
                PropertyFactory.circleStrokeColor("#1E6FE8"),
                PropertyFactory.circleStrokeWidth(4f),
                PropertyFactory.circlePitchAlignment(Property.CIRCLE_PITCH_ALIGNMENT_VIEWPORT)
            ).also { it.setFilter(Expression.eq(Expression.get("k"), Expression.literal(0))) }
        )
    }
}
