package com.motonav.app

import android.app.Presentation
import android.graphics.Rect
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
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
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import org.maplibre.android.style.layers.CircleLayer
import org.maplibre.android.style.layers.LineLayer
import org.maplibre.android.style.layers.Property
import org.maplibre.android.style.layers.PropertyFactory
import org.maplibre.android.style.sources.GeoJsonSource
import org.maplibre.geojson.Feature
import org.maplibre.geojson.FeatureCollection
import org.maplibre.geojson.LineString
import org.maplibre.geojson.Point
import java.util.Calendar

/**
 * Rysuje mapę na ekranie samochodu.
 * Android Auto daje nam "płótno" (Surface), a my wyświetlamy na nim zwykłą mapę MapLibre
 * przez wirtualny ekran (VirtualDisplay).
 */
class CarMapRenderer(private val carContext: CarContext) : DefaultLifecycleObserver {

    private var virtualDisplay: VirtualDisplay? = null
    private var presentation: Presentation? = null
    private var mapView: MapView? = null
    private var map: MapLibreMap? = null
    private var style: Style? = null

    private var lastState: CarNavState? = null
    private var drawnRoute: List<GeoPoint>? = null
    private var visibleArea: Rect? = null
    private var surfaceWidth = 0
    private var surfaceHeight = 0

    private val surfaceCallback = object : SurfaceCallback {
        override fun onSurfaceAvailable(surfaceContainer: SurfaceContainer) {
            createMap(surfaceContainer)
        }

        override fun onSurfaceDestroyed(surfaceContainer: SurfaceContainer) {
            destroyMap()
        }

        override fun onVisibleAreaChanged(visibleArea: Rect) {
            this@CarMapRenderer.visibleArea = visibleArea
            lastState?.let { update(it) }
        }
    }

    override fun onCreate(owner: LifecycleOwner) {
        carContext.getCarService(AppManager::class.java).setSurfaceCallback(surfaceCallback)
    }

    override fun onDestroy(owner: LifecycleOwner) {
        destroyMap()
    }

    private fun createMap(container: SurfaceContainer) {
        val surface = container.surface ?: return
        destroyMap()
        surfaceWidth = container.width
        surfaceHeight = container.height

        MapLibre.getInstance(carContext)
        val displayManager = carContext.getSystemService(DisplayManager::class.java)
        val display = displayManager.createVirtualDisplay(
            "MotoNavCar",
            container.width,
            container.height,
            container.dpi,
            surface,
            DisplayManager.VIRTUAL_DISPLAY_FLAG_OWN_CONTENT_ONLY
        )
        virtualDisplay = display

        val pres = Presentation(carContext, display.display)
        val mv = MapView(pres.context)
        mv.onCreate(null)
        pres.setContentView(mv)
        pres.show()
        mv.onStart()
        mv.onResume()
        presentation = pres
        mapView = mv

        mv.getMapAsync { m ->
            map = m
            m.uiSettings.isCompassEnabled = false
            m.cameraPosition = CameraPosition.Builder().target(LatLng(52.15, 5.3)).zoom(8.0).build()

            // Jasna mapa w dzień, ciemna od 20:00 do 7:00
            val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
            val styleName = if (hour in 7..19) "liberty" else "dark"
            m.setStyle(Style.Builder().fromUri("https://tiles.openfreemap.org/styles/$styleName")) { st ->
                st.addSource(GeoJsonSource("car-route"))
                st.addLayer(
                    LineLayer("car-route-casing", "car-route").withProperties(
                        PropertyFactory.lineColor("#7A2E00"),
                        PropertyFactory.lineWidth(12f),
                        PropertyFactory.lineCap(Property.LINE_CAP_ROUND),
                        PropertyFactory.lineJoin(Property.LINE_JOIN_ROUND)
                    )
                )
                st.addLayer(
                    LineLayer("car-route-line", "car-route").withProperties(
                        PropertyFactory.lineColor(MOTO_ORANGE_HEX),
                        PropertyFactory.lineWidth(8f),
                        PropertyFactory.lineCap(Property.LINE_CAP_ROUND),
                        PropertyFactory.lineJoin(Property.LINE_JOIN_ROUND)
                    )
                )
                st.addSource(GeoJsonSource("car-me"))
                st.addLayer(
                    CircleLayer("car-me-circle", "car-me").withProperties(
                        PropertyFactory.circleRadius(11f),
                        PropertyFactory.circleColor("#1E6FE8"),
                        PropertyFactory.circleStrokeColor("#FFFFFF"),
                        PropertyFactory.circleStrokeWidth(3f)
                    )
                )
                style = st
                drawnRoute = null
                lastState?.let { update(it) }
            }
        }
    }

    /** Wywoływane przy każdej zmianie stanu nawigacji (co ok. sekundę w czasie jazdy). */
    fun update(state: CarNavState) {
        lastState = state
        val st = style ?: return
        val m = map ?: return

        // Trasa: rysujemy tylko, gdy się zmieniła
        if (state.routePoints !== drawnRoute) {
            drawnRoute = state.routePoints
            val data = if (state.routePoints.size < 2) {
                FeatureCollection.fromFeatures(emptyList<Feature>())
            } else {
                FeatureCollection.fromFeature(
                    Feature.fromGeometry(
                        LineString.fromLngLats(state.routePoints.map { Point.fromLngLat(it.lon, it.lat) })
                    )
                )
            }
            st.getSourceAs<GeoJsonSource>("car-route")?.setGeoJson(data)
        }

        // Moja pozycja
        val loc = state.location
        st.getSourceAs<GeoJsonSource>("car-me")?.setGeoJson(
            if (loc == null) FeatureCollection.fromFeatures(emptyList<Feature>())
            else FeatureCollection.fromFeature(Feature.fromGeometry(Point.fromLngLat(loc.lon, loc.lat)))
        )

        // Kamera jedzie za Tobą, z uwzględnieniem części ekranu zasłoniętej przez kartę manewru
        if (loc != null) {
            val area = visibleArea
            val left = (area?.left ?: 0).toDouble()
            val right = if (area != null && surfaceWidth > 0) (surfaceWidth - area.right).toDouble() else 0.0
            val top = (area?.top ?: 0).toDouble()
            val bottom = if (area != null && surfaceHeight > 0) (surfaceHeight - area.bottom).toDouble() else 0.0
            val extraTop = if (state.navigating && area != null) area.height() * 0.35 else 0.0

            val camera = CameraPosition.Builder()
                .target(LatLng(loc.lat, loc.lon))
                .zoom(if (state.navigating) 16.0 else 13.0)
                .tilt(if (state.navigating) 45.0 else 0.0)
                .bearing(if (state.navigating) state.bearing else 0.0)
                .padding(left, top + extraTop, right, bottom)
                .build()
            m.animateCamera(CameraUpdateFactory.newCameraPosition(camera), 900)
        }
    }

    private fun destroyMap() {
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
    }
}
