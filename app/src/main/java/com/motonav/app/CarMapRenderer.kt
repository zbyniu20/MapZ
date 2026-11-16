package com.motonav.app

import android.app.Presentation
import android.graphics.Color
import android.graphics.Rect
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.car.app.AppManager
import androidx.car.app.CarContext
import androidx.car.app.SurfaceCallback
import androidx.car.app.SurfaceContainer
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.geometry.LatLngBounds
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import org.maplibre.android.style.layers.CircleLayer
import org.maplibre.android.style.layers.LineLayer
import org.maplibre.android.style.layers.Property
import org.maplibre.android.style.layers.PropertyFactory
import org.maplibre.android.style.layers.SymbolLayer
import org.maplibre.android.style.sources.GeoJsonSource
import org.maplibre.geojson.Feature
import org.maplibre.geojson.FeatureCollection
import org.maplibre.geojson.LineString
import org.maplibre.geojson.Point
import java.util.Calendar

/**
 * Mapa na ekranie samochodu.
 * Android Auto daje "płótno" (Surface); wyświetlamy na nim mapę MapLibre przez wirtualny ekran,
 * a na mapie: trasę, podgląd tras, stacje, fotoradary, ograniczenie prędkości i ostrzeżenia.
 */
class CarMapRenderer(private val carContext: CarContext) : DefaultLifecycleObserver {

    private var virtualDisplay: VirtualDisplay? = null
    private var presentation: Presentation? = null
    private var mapView: MapView? = null
    private var map: MapLibreMap? = null
    private var style: Style? = null

    // Nakładki na mapie
    private var limitView: TextView? = null
    private var speedView: TextView? = null
    private var hazardView: TextView? = null
    private var overlayBox: LinearLayout? = null
    private var warnView: TextView? = null

    private var lastState: NavSession.State? = null
    private var drawnRoute: List<GeoPoint>? = null
    private var visibleArea: Rect? = null
    private var surfaceWidth = 0
    private var surfaceHeight = 0

    // Sterowanie kamerą przyciskami na ekranie samochodu
    private var zoomOffset = 0.0
    var following = true
        private set

    // Podgląd tras przed startem
    private var previewRoutes: List<RouteResult> = emptyList()
    private var previewSelected = 0

    private val surfaceCallback = object : SurfaceCallback {
        override fun onSurfaceAvailable(surfaceContainer: SurfaceContainer) {
            // Błąd przy rysowaniu mapy nie może rozłączyć Android Auto
            try {
                createMap(surfaceContainer)
            } catch (e: Exception) {
                try { destroyMap() } catch (e2: Exception) { }
            }
        }

        override fun onSurfaceDestroyed(surfaceContainer: SurfaceContainer) {
            try { destroyMap() } catch (e: Exception) { }
        }

        override fun onVisibleAreaChanged(visibleArea: Rect) {
            this@CarMapRenderer.visibleArea = visibleArea
            placeOverlay()
            lastState?.let { update(it) }
        }
    }

    override fun onCreate(owner: LifecycleOwner) {
        carContext.getCarService(AppManager::class.java).setSurfaceCallback(surfaceCallback)
    }

    override fun onDestroy(owner: LifecycleOwner) {
        destroyMap()
    }

    // ---------------------------------------------------------------
    // Sterowanie z przycisków na ekranie samochodu
    // ---------------------------------------------------------------

    fun zoomIn() { zoomOffset = (zoomOffset + 1).coerceAtMost(4.0); lastState?.let { update(it) } }
    fun zoomOut() { zoomOffset = (zoomOffset - 1).coerceAtLeast(-6.0); lastState?.let { update(it) } }
    fun recenter() {
        handler.removeCallbacks(autoRecenter)
        following = true
        zoomOffset = 0.0
        lastState?.let { update(it) }
    }

    /** Podgląd całej trasy. Po chwili kamera sama wraca do jazdy, jak w Mapach Google. */
    fun overview() {
        following = false
        handler.removeCallbacks(autoRecenter)
        handler.postDelayed(autoRecenter, 12_000L)
        val r = lastState?.route ?: return
        fitBounds(r.points)
    }

    private val handler = android.os.Handler(android.os.Looper.getMainLooper())
    private var lastNavigating = false
    private var carNavColors: Boolean? = null
    private val carGate = FrameGate()
    private val follower = SmoothFollower { f -> if (carGate.changed(f)) onCarFrame(f) }
        .also { fl -> fl.routeProjector = { a -> NavSession.pointAndBearingAt(a) } }
    /**
     * Wywoływane po starcie nawigacji z ekranu samochodu (np. po wyborze celu).
     * Czyści podgląd i ustawia kamerę na widok jazdy, a potem powtarza to po krótkiej chwili,
     * żeby żadna wcześniejsza animacja nie zostawiła mapy oddalonej.
     */
    fun onNavigationStarted() {
        previewRoutes = emptyList()
        drawnRoute = null
        following = true
        zoomOffset = 0.0
        lastNavigating = true
        handler.removeCallbacks(autoRecenter)
        lastState?.let { update(it) }
        handler.removeCallbacks(reapplyNavView)
        handler.postDelayed(reapplyNavView, 1200L)
    }

    private val reapplyNavView = Runnable {
        val s = lastState
        if (s != null && s.navigating) {
            previewRoutes = emptyList()
            following = true
            update(s)
        }
    }

    private val autoRecenter = Runnable {
        following = true
        zoomOffset = 0.0
        lastState?.let { update(it) }
    }

    fun setPreview(routes: List<RouteResult>, selected: Int) {
        previewRoutes = routes
        previewSelected = selected
        drawnRoute = null
        lastState?.let { update(it) }
        routes.getOrNull(selected)?.let { fitBounds(it.points) }
    }

    fun clearPreview() {
        previewRoutes = emptyList()
        drawnRoute = null
        following = true
        lastState?.let { update(it) }
    }

    // ---------------------------------------------------------------
    // Tworzenie mapy
    // ---------------------------------------------------------------

    private fun createMap(container: SurfaceContainer) {
        val surface = container.surface ?: return
        destroyMap()
        surfaceWidth = container.width
        surfaceHeight = container.height

        follower.start()
        MapLibre.getInstance(carContext)
        val displayManager = carContext.getSystemService(DisplayManager::class.java)
        val display = displayManager.createVirtualDisplay(
            "MotoNavCar", container.width, container.height, container.dpi,
            surface, DisplayManager.VIRTUAL_DISPLAY_FLAG_OWN_CONTENT_ONLY
        )
        virtualDisplay = display

        val pres = Presentation(carContext, display.display)
        val ctx = pres.context
        val root = FrameLayout(ctx)
        val mv = MapView(ctx)
        mv.onCreate(null)
        root.addView(mv, FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT))

        // Nakładka: ostrzeżenie + ograniczenie + prędkość (lewy dolny róg widocznej części)
        val density = ctx.resources.displayMetrics.density
        val box = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.END
        }
        val hazard = TextView(ctx).apply {
            textSize = 16f
            setTypeface(typeface, Typeface.BOLD)
            setPadding((14 * density).toInt(), (8 * density).toInt(), (14 * density).toInt(), (8 * density).toInt())
            visibility = View.GONE
        }
        val limit = circleText(ctx, Color.WHITE, Color.BLACK, Color.rgb(211, 47, 47), density)
        val speed = circleText(ctx, Color.rgb(28, 29, 32), Color.WHITE, Color.TRANSPARENT, density)
        val gap = (8 * density).toInt()
        box.addView(hazard, LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { bottomMargin = gap })
        box.addView(limit, LinearLayout.LayoutParams((90 * density).toInt(), (90 * density).toInt()).apply { bottomMargin = gap })
        box.addView(speed, LinearLayout.LayoutParams((90 * density).toInt(), (90 * density).toInt()))
        root.addView(box, FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT,
            Gravity.BOTTOM or Gravity.END))

        // Ostrzeżenie na górze: "Jedziesz zdecydowanie za szybko"
        val warn = TextView(ctx).apply {
            textSize = 14f
            maxLines = 2
            gravity = Gravity.CENTER
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding((16 * density).toInt(), (8 * density).toInt(), (16 * density).toInt(), (8 * density).toInt())
            background = GradientDrawable().apply {
                cornerRadius = 24 * density
                setColor(Color.rgb(211, 47, 47))
            }
            visibility = View.GONE
        }
        root.addView(warn, FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT,
            Gravity.TOP or Gravity.END))
        warnView = warn

        pres.setContentView(root)
        pres.show()
        mv.onStart()
        mv.onResume()
        presentation = pres
        mapView = mv
        limitView = limit
        speedView = speed
        hazardView = hazard
        overlayBox = box
        placeOverlay()

        mv.getMapAsync { m ->
            map = m
            m.uiSettings.isCompassEnabled = false
            m.cameraPosition = CameraPosition.Builder().target(LatLng(52.15, 5.3)).zoom(8.0).build()

            val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
            val styleName = if (hour in 7..19) "liberty" else "dark"
            m.setStyle(Style.Builder().fromUri("https://tiles.openfreemap.org/styles/$styleName")) { st ->
                MapStyleTweaks.apply(st, styleName, AppStorage(carContext).loadSettings().navStyle == "classic")
                addLayers(st)
                val set = AppStorage(carContext).loadSettings()
                TrafficLayer.sync(st, set.tomtomKey, set.showTraffic, "car-alt-line")
                style = st
                drawnRoute = null
                lastState?.let { update(it) }
            }
        }
    }

    private fun circleText(ctx: android.content.Context, bg: Int, fg: Int, stroke: Int, density: Float) =
        TextView(ctx).apply {
            gravity = Gravity.CENTER
            textSize = 36f
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(fg)
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(bg)
                if (stroke != Color.TRANSPARENT) setStroke((6 * density).toInt(), stroke)
            }
            visibility = View.GONE
        }

    private fun placeOverlay() {
        val box = overlayBox ?: return
        val area = visibleArea
        val density = box.resources.displayMetrics.density
        val margin = (16 * density).toInt()
        val lp = box.layoutParams as? FrameLayout.LayoutParams ?: return
        // Prędkość po prawej stronie widocznego obszaru
        lp.leftMargin = 0
        lp.rightMargin = (if (area != null && surfaceWidth > 0) surfaceWidth - area.right else 0) + margin
        lp.bottomMargin = (if (area != null && surfaceHeight > 0) surfaceHeight - area.bottom else 0) + margin
        box.layoutParams = lp

        // Ostrzeżenie o przekroczeniu prędkości u góry, na środku widocznego obszaru
        // Prawa strona, na wysokości ok. 40% widocznego obszaru: poza kartą manewru,
        // przyciskami u góry, kartą czasu na dole i znacznikiem pojazdu na środku
        warnView?.let { w ->
            val wl = w.layoutParams as? FrameLayout.LayoutParams ?: return@let
            val visibleW = if (area != null) area.width() else surfaceWidth
            val visibleH = if (area != null) area.height() else surfaceHeight
            w.maxWidth = (visibleW * 0.24).toInt()
            wl.rightMargin = (if (area != null && surfaceWidth > 0) surfaceWidth - area.right else 0) + margin
            wl.leftMargin = 0
            wl.topMargin = (area?.top ?: 0) + (visibleH * 0.40).toInt()
            w.layoutParams = wl
        }
    }

    private fun addLayers(st: Style) {
        st.addSource(GeoJsonSource("car-alt"))
        st.addLayer(
            LineLayer("car-alt-line", "car-alt").withProperties(
                PropertyFactory.lineColor("#8E9196"),
                PropertyFactory.lineWidth(8f),
                PropertyFactory.lineCap(Property.LINE_CAP_ROUND),
                PropertyFactory.lineJoin(Property.LINE_JOIN_ROUND)
            )
        )
        st.addSource(GeoJsonSource("car-route"))
        st.addLayer(
            LineLayer("car-route-casing", "car-route").withProperties(
                PropertyFactory.lineColor("#7A2E00"),
                PropertyFactory.lineWidth(13f),
                PropertyFactory.lineCap(Property.LINE_CAP_ROUND),
                PropertyFactory.lineJoin(Property.LINE_JOIN_ROUND)
            )
        )
        st.addLayer(
            LineLayer("car-route-line", "car-route").withProperties(
                PropertyFactory.lineColor(MOTO_ORANGE_HEX),
                PropertyFactory.lineWidth(9f),
                PropertyFactory.lineCap(Property.LINE_CAP_ROUND),
                PropertyFactory.lineJoin(Property.LINE_JOIN_ROUND)
            )
        )
        st.addSource(GeoJsonSource("car-cameras"))
        st.addLayer(
            CircleLayer("car-cameras-circle", "car-cameras").withProperties(
                PropertyFactory.circleRadius(9f),
                PropertyFactory.circleColor("#C62828"),
                PropertyFactory.circleStrokeColor("#FFFFFF"),
                PropertyFactory.circleStrokeWidth(2.5f)
            )
        )
        st.addSource(GeoJsonSource("car-fuel"))
        st.addLayer(
            CircleLayer("car-fuel-circle", "car-fuel").withProperties(
                PropertyFactory.circleRadius(10f),
                PropertyFactory.circleColor("#1F8A4C"),
                PropertyFactory.circleStrokeColor("#FFFFFF"),
                PropertyFactory.circleStrokeWidth(2.5f)
            )
        )
        st.addSource(GeoJsonSource("car-me"))
        st.addImage("car-puck", ManeuverIcons.navChevron(112, AppStorage(carContext).loadSettings().navStyle == "classic"))
        st.addLayer(
            SymbolLayer("car-me-arrow", "car-me").withProperties(
                PropertyFactory.iconImage("car-puck"),
                PropertyFactory.iconSize(1.0f),
                PropertyFactory.iconAllowOverlap(true),
                PropertyFactory.iconIgnorePlacement(true),
                PropertyFactory.iconRotationAlignment(Property.ICON_ROTATION_ALIGNMENT_MAP),
                PropertyFactory.iconPitchAlignment(Property.ICON_PITCH_ALIGNMENT_MAP)
            )
        )
    }

    // ---------------------------------------------------------------
    // Odświeżanie (co ok. sekundę w czasie jazdy)
    // ---------------------------------------------------------------

    fun update(state: NavSession.State) {
        try {
            updateUnsafe(state)
        } catch (e: Exception) {
            // pojedyncza nieudana klatka nie może zatrzymać nawigacji w aucie
        }
    }

    private fun updateUnsafe(state: NavSession.State) {
        lastState = state
        // Start nawigacji: zawsze wracamy do trybu jazdy (zamiast zostać w podglądzie albo w przeglądzie)
        if (state.navigating && !lastNavigating) {
            previewRoutes = emptyList()
            following = true
            zoomOffset = 0.0
            drawnRoute = null
            handler.removeCallbacks(autoRecenter)
            handler.removeCallbacks(reapplyNavView)
            handler.postDelayed(reapplyNavView, 1200L)
        }
        lastNavigating = state.navigating
        // Kolor trasy jak w Mapach Google: w nawigacji niebieska z białą obwódką
        if (state.navigating != carNavColors) {
            carNavColors = state.navigating
            val dark = java.time.LocalTime.now().hour !in 7..19
            val classic = AppStorage(carContext).loadSettings().navStyle == "classic"
            style?.getLayer("car-route-line")?.setProperties(
                if (classic) PropertyFactory.lineColor(if (dark) "#14D4F0" else "#3B2DE6")
                else PropertyFactory.lineColor(curvyColor())
            )
            style?.getLayer("car-route-casing")?.setProperties(
                PropertyFactory.lineColor(if (classic) (if (dark) "#0B5C70" else "#1B0F9E") else (if (dark) "#05070A" else "#1C1F24"))
            )
        }
        updateOverlay(state)
        val st = style ?: return
        val m = map ?: return

        // Trasa: w podglądzie wybrana trasa + alternatywy, w czasie jazdy trasa nawigacji
        val mainRoute = if (previewRoutes.isNotEmpty()) previewRoutes.getOrNull(previewSelected) else state.route
        val mainPoints = mainRoute?.points ?: emptyList()
        if (mainPoints !== drawnRoute) {
            drawnRoute = mainPoints
            st.getSourceAs<GeoJsonSource>("car-route")?.setGeoJson(curvySegments(mainRoute))
            val alts = previewRoutes.filterIndexed { i, _ -> i != previewSelected }
            st.getSourceAs<GeoJsonSource>("car-alt")?.setGeoJson(
                FeatureCollection.fromFeatures(alts.filter { it.points.size >= 2 }.map {
                    Feature.fromGeometry(LineString.fromLngLats(it.points.map { p -> Point.fromLngLat(p.lon, p.lat) }))
                })
            )
        }

        val settings = AppStorage(carContext).loadSettings()
        st.getSourceAs<GeoJsonSource>("car-fuel")?.setGeoJson(
            FeatureCollection.fromFeatures(
                if (!settings.showFuel) emptyList()
                else state.fuel.map { Feature.fromGeometry(Point.fromLngLat(it.point.lon, it.point.lat)) }
            )
        )
        st.getSourceAs<GeoJsonSource>("car-cameras")?.setGeoJson(
            FeatureCollection.fromFeatures(
                if (!settings.cameraWarnings) emptyList()
                else state.cameras.map { Feature.fromGeometry(Point.fromLngLat(it.point.lon, it.point.lat)) }
            )
        )

        val loc = state.location
        if (loc == null) {
            st.getSourceAs<GeoJsonSource>("car-me")?.setGeoJson(FeatureCollection.fromFeatures(emptyList<Feature>()))
            return
        }

        // Płynny ruch: pozycja, obrót i kamera dochodzą do celu w każdej klatce
        val area = visibleArea
        val left = (area?.left ?: 0).toDouble()
        val right = if (area != null && surfaceWidth > 0) (surfaceWidth - area.right).toDouble() else 0.0
        val top = (area?.top ?: 0).toDouble()
        val bottom = if (area != null && surfaceHeight > 0) (surfaceHeight - area.bottom).toDouble() else 0.0
        val moveCamera = previewRoutes.isEmpty() && following

        if (state.navigating) {
            // Inteligentny zoom jak w telefonie + przybliżenie zależne od drogi (krajowe ×3, autostrady ×4)
            val toNext = state.progress?.distanceToNextM ?: Double.MAX_VALUE
            val toCurve = state.progress?.let { p -> if (p.nextCurve != null) p.distanceToCurveM else null } ?: Double.MAX_VALUE
            val nearest = minOf(toNext, toCurve)
            val speed = state.speedKmh ?: 0
            val cruise = when {
                speed >= 100 -> 15.6
                speed >= 75 -> 16.0
                speed >= 45 -> 16.5
                else -> 17.0
            }
            val base = when {
                nearest < 120 -> 18.0
                nearest < 300 -> 17.6
                else -> cruise
            } + zoomOffset
            // Zoom jak w Mapach Google: zależny od prędkości i zbliżania się do manewru
            val zoomForRoad = googleStyleZoom(state.speedKmh, state.progress?.speedLimitKmh,
                state.progress?.distanceToNextM ?: 1e9, state.progress?.distanceToCurveM ?: 1e9)
            val zoom = minOf(20.5, zoomForRoad)
            val tilt = if (state.navigating) 45.0 else 0.0
            val extraTop = if (area != null) area.height() * 0.35 else 0.0
            val snap = NavSession.snapToRoute(loc)
            follower.setTarget(
                FollowFrame(snap.lat, snap.lon, NavSession.snappedBearing() ?: state.bearing, zoom, tilt, left, top + extraTop, right, bottom,
                    moveCamera, along = NavSession.snappedAlong(), routeGen = NavSession.currentRouteGen(),
                    speedMps = (state.speedKmh ?: 0) / 3.6)
            )
        } else {
            follower.setTarget(
                FollowFrame(loc.lat, loc.lon, 0.0, 13.5 + zoomOffset, 0.0, left, top, right, bottom, moveCamera,
                    speedMps = (state.speedKmh ?: 0) / 3.6)
            )
        }
    }

    /** Jedna klatka ruchu: przesuwa znacznik pojazdu i kamerę mapy. */
    private fun onCarFrame(f: FollowFrame) {
        style?.let { st ->
            st.getSourceAs<GeoJsonSource>("car-me")?.setGeoJson(
                FeatureCollection.fromFeature(Feature.fromGeometry(Point.fromLngLat(f.lon, f.lat)))
            )
            st.getLayer("car-me-arrow")?.setProperties(PropertyFactory.iconRotate(f.bearing.toFloat()))
            MapStyleTweaks.setBuildings(st, f.tilt > 1.0)
        }
        val m = map ?: return
        if (f.moveCamera) {
            m.moveCamera(
                CameraUpdateFactory.newCameraPosition(
                    CameraPosition.Builder()
                        .target(LatLng(f.lat, f.lon))
                        .zoom(f.zoom).tilt(f.tilt).bearing(f.bearing)
                        .padding(f.padLeft, f.padTop, f.padRight, f.padBottom)
                        .build()
                )
            )
        }
    }

    private fun updateOverlay(state: NavSession.State) {
        val limit = state.progress?.speedLimitKmh
        val speed = state.speedKmh
        limitView?.let {
            it.visibility = if (state.navigating && limit != null) View.VISIBLE else View.GONE
            it.text = limit?.toString() ?: ""
        }
        speedView?.let {
            it.visibility = if (state.navigating && speed != null) View.VISIBLE else View.GONE
            it.text = speed?.toString() ?: ""
            val tooFast = limit != null && speed != null && speed > limit + 3
            (it.background as? GradientDrawable)?.setColor(if (tooFast) Color.rgb(211, 47, 47) else Color.rgb(28, 29, 32))
        }
        // Zdecydowanie za szybko: ponad 20 km/h powyżej limitu
        warnView?.let {
            val tooFarOver = limit != null && speed != null && speed > limit + 20
            it.visibility = if (state.navigating && tooFarOver) View.VISIBLE else View.GONE
            it.text = "⚠ Jedziesz zdecydowanie za szybko"
        }
        hazardView?.let {
            val text = state.hazardText
            if (state.navigating && text != null) {
                it.visibility = View.VISIBLE
                val dist = if (state.hazardDistanceM > 5) " · ${formatDistanceShort(state.hazardDistanceM)}" else ""
                val icon = when (state.hazardKind) {
                    "curve" -> "⚠ "
                    "traffic" -> "🚗 "
                    else -> "📷 "
                }
                it.text = icon + text + dist
                val bg = when (state.hazardKind) {
                    "camera" -> Color.rgb(198, 40, 40)
                    "section" -> Color.rgb(106, 27, 154)
                    "traffic" -> Color.rgb(216, 67, 21)
                    else -> Color.rgb(242, 169, 0)
                }
                it.setTextColor(if (state.hazardKind == "curve") Color.BLACK else Color.WHITE)
                it.background = GradientDrawable().apply {
                    cornerRadius = 100f
                    setColor(bg)
                }
            } else {
                it.visibility = View.GONE
            }
        }
    }

    private fun fitBounds(points: List<GeoPoint>) {
        val m = map ?: return
        if (points.size < 2) return
        val bounds = LatLngBounds.Builder().includes(points.map { LatLng(it.lat, it.lon) }).build()
        val area = visibleArea
        val pad = 40
        val left = (area?.left ?: 0) + pad
        val top = (area?.top ?: 0) + pad
        val right = (if (area != null && surfaceWidth > 0) surfaceWidth - area.right else 0) + pad
        val bottom = (if (area != null && surfaceHeight > 0) surfaceHeight - area.bottom else 0) + pad
        m.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds, left, top, right, bottom), 800)
    }

    private fun line(points: List<GeoPoint>): FeatureCollection =
        if (points.size < 2) FeatureCollection.fromFeatures(emptyList<Feature>())
        else FeatureCollection.fromFeature(
            Feature.fromGeometry(LineString.fromLngLats(points.map { Point.fromLngLat(it.lon, it.lat) }))
        )

    private fun destroyMap() {
        follower.stop()
        mapView?.let {
            it.onPause()
            it.onStop()
            it.onDestroy()
        }
        presentation?.dismiss()
        virtualDisplay?.release()
        mapView = null
        presentation = null
        virtualDisplay = null
        map = null
        style = null
        drawnRoute = null
        limitView = null
        speedView = null
        hazardView = null
        overlayBox = null
        warnView = null
    }
}
