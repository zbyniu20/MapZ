package com.motonav.app

import org.maplibre.android.maps.Style
import org.maplibre.android.style.expressions.Expression
import org.maplibre.android.style.layers.CircleLayer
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

    // Darmowe style mapy bez klucza API (OpenFreeMap, dane OpenStreetMap)
    fun styleUrl(style: String) = "https://tiles.openfreemap.org/styles/$style"

    const val ROUTE_SOURCE = "route-src"
    const val ALT_SOURCE = "alt-src"
    const val ALT_LAYER = "alt-route-line"
    const val WAYPOINT_SOURCE = "wp-src"
    const val PIN_SOURCE = "pin-src"
    const val ME_SOURCE = "me-src"
    const val CURVE_SOURCE = "curve-src"
    const val TURN_SOURCE = "turn-src"
    const val MAN_LINE_SOURCE = "man-line-src"
    const val MAN_HEAD_SOURCE = "man-head-src"
    const val NEXT_STREET_SOURCE = "next-street-src"
    const val ME_ARROW_LAYER = "me-arrow"
    const val FUEL_SOURCE = "fuel-src"
    const val INCIDENT_SOURCE = "incident-src"
    const val POI_SOURCE = "poi-src"
    const val RIDE_SOURCE = "ride-src"
    const val CAMERA_SOURCE = "camera-src"
    const val ROUTE_LABEL_SOURCE = "route-label-src"
    const val ROUTE_LABEL_LAYER = "route-label"
    const val PROFILES = "kreta,bardzo,auto"

    fun lineData(r: RouteResult?): FeatureCollection =
        if (r == null) FeatureCollection.fromFeatures(emptyList<Feature>())
        else FeatureCollection.fromFeature(
            Feature.fromGeometry(LineString.fromLngLats(r.points.map { Point.fromLngLat(it.lon, it.lat) }))
        )

    fun addAppLayers(style: Style) {
        // Trasa alternatywna: szara, pod główną
        style.addSource(GeoJsonSource(ALT_SOURCE))
        style.addLayer(
            LineLayer(ALT_LAYER, ALT_SOURCE).withProperties(
                PropertyFactory.lineColor("#8E9196"),
                PropertyFactory.lineWidth(7f),
                PropertyFactory.lineOpacity(0.85f),
                PropertyFactory.lineCap(Property.LINE_CAP_ROUND),
                PropertyFactory.lineJoin(Property.LINE_JOIN_ROUND)
            )
        )
        // Wybrana trasa: jedna linia z gradientem krętości (lineMetrics = postęp wzdłuż linii, potrzebny do gradientu)
        style.addSource(GeoJsonSource(ROUTE_SOURCE, GeoJsonOptions().withLineMetrics(true)))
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
        // Punkty trasy
        style.addSource(GeoJsonSource(WAYPOINT_SOURCE))
        style.addLayer(
            CircleLayer("wp-circle", WAYPOINT_SOURCE).withProperties(
                PropertyFactory.circleRadius(8f),
                PropertyFactory.circleColor("#FFFFFF"),
                PropertyFactory.circleStrokeColor("#1C1D20"),
                PropertyFactory.circleStrokeWidth(4f)
            )
        )
        // Pinezka wybranego miejsca (czerwona, jak w Mapach Google)
        style.addSource(GeoJsonSource(PIN_SOURCE))
        style.addLayer(
            CircleLayer("pin-circle", PIN_SOURCE).withProperties(
                PropertyFactory.circleRadius(12f),
                PropertyFactory.circleColor("#EA4335"),
                PropertyFactory.circleStrokeColor("#FFFFFF"),
                PropertyFactory.circleStrokeWidth(3f)
            )
        )
        // Fotoradary i odcinkowe pomiary
        style.addSource(GeoJsonSource(CAMERA_SOURCE))
        style.addLayer(
            CircleLayer("camera-circle", CAMERA_SOURCE).withProperties(
                PropertyFactory.circleRadius(8f),
                PropertyFactory.circleColor("#C62828"),
                PropertyFactory.circleStrokeColor("#FFFFFF"),
                PropertyFactory.circleStrokeWidth(2.5f)
            )
        )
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
        // Miejsca z kategorii (niebieskie kółka)
        style.addSource(GeoJsonSource(POI_SOURCE))
        style.addLayer(
            CircleLayer("poi-circle", POI_SOURCE).withProperties(
                PropertyFactory.circleRadius(9f),
                PropertyFactory.circleColor("#A8DD24"),
                PropertyFactory.circleStrokeColor("#141A06"),
                PropertyFactory.circleStrokeWidth(2.5f)
            )
        )
        // Utrudnienia (TomTom): czerwone kółka
        style.addSource(GeoJsonSource(INCIDENT_SOURCE))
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
        style.addLayer(
            CircleLayer("fuel-circle", FUEL_SOURCE).withProperties(
                PropertyFactory.circleRadius(9f),
                PropertyFactory.circleColor("#1F8A4C"),
                PropertyFactory.circleStrokeColor("#FFFFFF"),
                PropertyFactory.circleStrokeWidth(2.5f)
            )
        )
        // Strzałka manewru na drodze (jak w Mapach Google): biały pas z ciemną obwódką i grotem
        style.addSource(GeoJsonSource(MAN_LINE_SOURCE))
        style.addLayer(
            LineLayer("man-casing", MAN_LINE_SOURCE).withProperties(
                PropertyFactory.lineColor("#14205A"),
                PropertyFactory.lineWidth(routeWidth(15f)),
                PropertyFactory.lineCap(Property.LINE_CAP_BUTT),
                PropertyFactory.lineJoin(Property.LINE_JOIN_ROUND)
            )
        )
        style.addLayer(
            LineLayer("man-line", MAN_LINE_SOURCE).withProperties(
                PropertyFactory.lineColor("#FFFFFF"),
                PropertyFactory.lineWidth(routeWidth(10.5f)),
                PropertyFactory.lineCap(Property.LINE_CAP_BUTT),
                PropertyFactory.lineJoin(Property.LINE_JOIN_ROUND)
            )
        )
        style.addImage("man-head", ManeuverIcons.arrowHead(64))
        style.addSource(GeoJsonSource(MAN_HEAD_SOURCE))
        style.addLayer(
            SymbolLayer("man-head", MAN_HEAD_SOURCE).withProperties(
                PropertyFactory.iconImage("man-head"),
                PropertyFactory.iconSize(
                    Expression.interpolate(
                        Expression.linear(), Expression.zoom(),
                        Expression.stop(13, 0.45f), Expression.stop(16, 0.95f), Expression.stop(18, 1.6f)
                    )
                ),
                PropertyFactory.iconRotate(Expression.get("bearing")),
                PropertyFactory.iconRotationAlignment(Property.ICON_ROTATION_ALIGNMENT_MAP),
                PropertyFactory.iconPitchAlignment(Property.ICON_PITCH_ALIGNMENT_MAP),
                PropertyFactory.iconAllowOverlap(true),
                PropertyFactory.iconIgnorePlacement(true)
            )
        )
        // Dymek z nazwą następnej ulicy
        style.addSource(GeoJsonSource(NEXT_STREET_SOURCE))
        style.addLayer(
            SymbolLayer("next-street", NEXT_STREET_SOURCE).withProperties(
                PropertyFactory.iconImage("next-street-img"),
                PropertyFactory.iconAnchor(Property.ICON_ANCHOR_BOTTOM_LEFT),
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
                PropertyFactory.iconAllowOverlap(true),
                PropertyFactory.iconIgnorePlacement(true),
                PropertyFactory.symbolSortKey(Expression.get("sort"))
            )
        )
        // Moja pozycja
        style.addSource(GeoJsonSource(ME_SOURCE))
        style.addLayer(
            CircleLayer("me-halo", ME_SOURCE).withProperties(
                PropertyFactory.circleRadius(22f),
                PropertyFactory.circleColor("#1E6FE8"),
                PropertyFactory.circleOpacity(0.2f)
            )
        )
        // Strzałka pokazująca kierunek jazdy (obraca się razem z Tobą)
        style.addImage("me-puck", ManeuverIcons.navChevron(96))
        style.addLayer(
            SymbolLayer(ME_ARROW_LAYER, ME_SOURCE).withProperties(
                PropertyFactory.iconImage("me-puck"),
                PropertyFactory.iconSize(1.05f),
                // Kierunek jazdy z właściwości „b” punktu (ustawianej razem z pozycją w każdej klatce)
                PropertyFactory.iconRotate(Expression.toNumber(Expression.get("b"))),
                PropertyFactory.iconAllowOverlap(true),
                PropertyFactory.iconIgnorePlacement(true),
                PropertyFactory.iconRotationAlignment(Property.ICON_ROTATION_ALIGNMENT_MAP),
                PropertyFactory.iconPitchAlignment(Property.ICON_PITCH_ALIGNMENT_MAP)
            )
        )
    }
}