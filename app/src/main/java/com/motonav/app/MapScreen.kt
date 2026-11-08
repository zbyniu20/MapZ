package com.motonav.app

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.ui.layout.onSizeChanged
import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.RectF
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import org.maplibre.android.style.expressions.Expression
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import android.content.res.Configuration
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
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

// Darmowe style mapy bez klucza API (OpenFreeMap, dane OpenStreetMap)
private fun styleUrl(style: String) = "https://tiles.openfreemap.org/styles/$style"

private const val ROUTE_SOURCE = "route-src"
private const val ALT_SOURCE = "alt-src"
private const val ALT_LAYER = "alt-route-line"
private const val WAYPOINT_SOURCE = "wp-src"
private const val PIN_SOURCE = "pin-src"
private const val ME_SOURCE = "me-src"
private const val CURVE_SOURCE = "curve-src"
private const val TURN_SOURCE = "turn-src"
private const val MAN_LINE_SOURCE = "man-line-src"
private const val MAN_HEAD_SOURCE = "man-head-src"
private const val NEXT_STREET_SOURCE = "next-street-src"
private const val ME_ARROW_LAYER = "me-arrow"
private const val FUEL_SOURCE = "fuel-src"
private const val INCIDENT_SOURCE = "incident-src"
private const val POI_SOURCE = "poi-src"
private const val RIDE_SOURCE = "ride-src"
private const val CAMERA_SOURCE = "camera-src"
private const val PROFILES = "kreta,bardzo,auto"

/** Ekrany aplikacji. Mapa jest zawsze pod spodem, pozostałe ekrany ją przykrywają. */
private enum class Screen { MAP, SEARCH, SAVED, RECENT_ROUTES, RECENT_PLACES, SETTINGS, OFFLINE, LIBRARY, RIDES, RIDE_DETAIL }

@SuppressLint("MissingPermission")
@Composable
fun MapScreen(mapView: MapView) {
    val context = LocalContext.current
    val view = LocalView.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val storage = remember { AppStorage(context) }

    // --- Nawigacja (działa w tle, wspólna z Android Auto) ---
    val nav by NavSession.state.collectAsState()

    // --- Ustawienia i zapisane dane ---
    var settings by remember { mutableStateOf(storage.loadSettings()) }
    var home by remember { mutableStateOf(storage.loadHome()) }
    var work by remember { mutableStateOf(storage.loadWork()) }
    val favorites = remember { mutableStateListOf<Place>().apply { addAll(storage.loadFavorites()) } }
    val recentPlaces = remember { mutableStateListOf<Place>().apply { addAll(storage.loadRecentPlaces()) } }
    val recentRoutes = remember { mutableStateListOf<SavedRoute>().apply { addAll(storage.loadRecentRoutes()) } }

    // --- Ekrany, menu, okna ---
    var screen by remember { mutableStateOf(Screen.MAP) }
    var searchPurpose by remember { mutableStateOf(SearchPurpose.DESTINATION) }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    var showOptions by remember { mutableStateOf(false) }
    var showRoundTrip by remember { mutableStateOf(false) }
    var showFuel by remember { mutableStateOf(false) }

    // --- Wybrane miejsce (karta miejsca) ---
    var selectedPlace by remember { mutableStateOf<Place?>(null) }

    // --- Planowanie trasy ---
    val waypoints = remember { mutableStateListOf<Waypoint>() }
    var profile by remember { mutableStateOf(settings.defaultProfile) }
    var routes by remember { mutableStateOf<Map<String, RouteResult>>(emptyMap()) }
    var importedTrack by remember { mutableStateOf<RouteResult?>(null) } // dokładny ślad z GPX
    var loading by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }
    var pendingStart by remember { mutableStateOf(false) }
    val route = routes[profile]

    // --- Dodatki przy planowaniu: stacje (podgląd), pogoda, pętle ---
    var planFuel by remember { mutableStateOf<List<FuelStation>>(emptyList()) }
    var planFuelLoading by remember { mutableStateOf(false) }
    var planFuelError by remember { mutableStateOf<String?>(null) }
    var loopInfo by remember { mutableStateOf<Pair<Int, String>?>(null) }   // długość (km) i rodzaj ostatniej pętli
    var movingIndex by remember { mutableStateOf<Int?>(null) }              // punkt czekający na nowe miejsce na mapie
    var setPointIndex by remember { mutableStateOf<Int?>(null) }            // punkt wpisywany w wyszukiwarce
    var drawMode by remember { mutableStateOf(false) }                      // własna trasa: stuknięcia dodają punkty
    // Kategorie w pobliżu
    var poiCategory by remember { mutableStateOf<PoiCategory?>(null) }
    val poiResults = remember { mutableStateListOf<Place>() }
    var poiLoading by remember { mutableStateOf(false) }
    var poiError by remember { mutableStateOf<String?>(null) }
    // Moje trasy, przejazdy, profil wysokości
    val library = remember { mutableStateListOf<SavedRoute>().apply { addAll(storage.loadLibrary()) } }
    var showSaveRoute by remember { mutableStateOf(false) }
    var routeElevation by remember { mutableStateOf<List<Pair<Double, Double>>>(emptyList()) }
    var rides by remember { mutableStateOf<List<Ride>>(emptyList()) }
    var ridesLoading by remember { mutableStateOf(false) }
    var openRide by remember { mutableStateOf<Ride?>(null) }
    var shownRide by remember { mutableStateOf<List<GeoPoint>?>(null) }
    var pendingRideExport by remember { mutableStateOf<Ride?>(null) }
    var sheetCollapsed by remember { mutableStateOf(false) }                // zwinięty dolny panel trasy
    var topPanelPx by remember { mutableStateOf(0) }                         // wysokość górnego panelu
    var navPanelPx by remember { mutableStateOf(0) }                         // wysokość licznika w nawigacji
    var bottomPanelPx by remember { mutableStateOf(0) }                      // wysokość dolnego panelu
    var pendingFuel by remember { mutableStateOf<Pair<String, GeoPoint>?>(null) }  // stacja wybrana na mapie w nawigacji
    val loops = remember { mutableStateListOf<SavedRoute>().apply { addAll(storage.loadLoops()) } }
    var weather by remember { mutableStateOf<List<WeatherPoint>>(emptyList()) }
    var planIncidents by remember { mutableStateOf<List<TrafficIncident>>(emptyList()) }
    var roundTripLoading by remember { mutableStateOf(false) }

    // --- Mapa ---
    var map by remember { mutableStateOf<MapLibreMap?>(null) }
    var mapStyle by remember { mutableStateOf<Style?>(null) }
    var hourNow by remember { mutableStateOf(Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) }
    var following by remember { mutableStateOf(true) }

    // --- Mapy offline ---
    val offline = remember { OfflineMapsController(context) }

    // --- Uprawnienia ---
    var hasLocationPermission by remember { mutableStateOf(isLocationGranted(context)) }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        hasLocationPermission = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                result[Manifest.permission.ACCESS_COARSE_LOCATION] == true || isLocationGranted(context)
        NavSession.updateGps()
    }

    LaunchedEffect(Unit) {
        val needsNotifications = Build.VERSION.SDK_INT >= 33 &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED
        if (!hasLocationPermission || needsNotifications) {
            permissionLauncher.launch(
                buildList {
                    add(Manifest.permission.ACCESS_FINE_LOCATION)
                    add(Manifest.permission.ACCESS_COARSE_LOCATION)
                    if (Build.VERSION.SDK_INT >= 33) add(Manifest.permission.POST_NOTIFICATIONS)
                }.toTypedArray()
            )
        }
    }

    // Ekran telefonu nie gaśnie w czasie nawigacji
    DisposableEffect(nav.navigating) {
        view.keepScreenOn = nav.navigating
        onDispose { view.keepScreenOn = false }
    }

    // Po starcie/końcu nawigacji (także z samochodu) odświeżamy historię tras
    LaunchedEffect(nav.navigating) {
        recentRoutes.clear()
        recentRoutes.addAll(storage.loadRecentRoutes())
        if (nav.navigating) following = true
    }

    // Zegar do automatycznego stylu mapy (dzień / noc)
    LaunchedEffect(Unit) {
        while (isActive) {
            hourNow = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
            delay(60_000)
        }
    }

    // =================================================================
    // Akcje
    // =================================================================

    fun updateSettings(s: AppSettings) {
        settings = s
        storage.saveSettings(s)
        NavSession.applySettings(s)
    }

    fun rememberPlace(place: Place) {
        val list = storage.addRecentPlace(place)
        recentPlaces.clear()
        recentPlaces.addAll(list)
    }

    fun openSearch(purpose: SearchPurpose) {
        searchPurpose = purpose
        screen = Screen.SEARCH
    }

    fun moveCameraTo(p: GeoPoint, zoom: Double) {
        map?.animateCamera(
            CameraUpdateFactory.newCameraPosition(
                CameraPosition.Builder().target(LatLng(p.lat, p.lon)).zoom(zoom).build()
            ),
            700
        )
    }

    fun showPlace(place: Place) {
        selectedPlace = place
        screen = Screen.MAP
        moveCameraTo(place.point, 15.0)
    }

    fun directionsTo(place: Place) {
        importedTrack = null
        waypoints.clear()
        nav.location?.let { waypoints.add(Waypoint(it, MY_POSITION_LABEL)) }
        waypoints.add(Waypoint(place.point, place.name))
        selectedPlace = null
        screen = Screen.MAP
    }

    fun addStop(place: Place) {
        val wp = Waypoint(place.point, place.name)
        if (nav.navigating) {
            NavSession.addStop(wp.point, wp.label)
        } else {
            importedTrack = null
            if (waypoints.size >= 2) waypoints.add(waypoints.lastIndex, wp) else waypoints.add(wp)
        }
        selectedPlace = null
        screen = Screen.MAP
    }

    fun isFavorite(place: Place) = favorites.any { storage.isSamePlace(it, place) }

    fun toggleFavorite(place: Place) {
        val existing = favorites.firstOrNull { storage.isSamePlace(it, place) }
        if (existing != null) favorites.remove(existing) else favorites.add(0, place)
        storage.saveFavorites(favorites.toList())
    }

    fun savedCopy(label: String, place: Place) =
        place.copy(name = label, detail = listOf(place.name, place.detail).filter { it.isNotBlank() && it != label }
            .joinToString(", "))

    fun setHome(place: Place) {
        val h = savedCopy("Dom", place)
        home = h
        storage.saveHome(h)
    }

    fun setWork(place: Place) {
        val w = savedCopy("Praca", place)
        work = w
        storage.saveWork(w)
    }

    fun loadSavedRoute(r: SavedRoute) {
        importedTrack = null
        waypoints.clear()
        r.waypoints.forEachIndexed { i, w ->
            val loc = nav.location
            if (i == 0 && w.label == MY_POSITION_LABEL && loc != null) {
                waypoints.add(Waypoint(loc, MY_POSITION_LABEL))
            } else {
                waypoints.add(w)
            }
        }
        profile = r.profile
        selectedPlace = null
        screen = Screen.MAP
    }

    fun swapWaypoints() {
        importedTrack = null
        val reversed = waypoints.reversed()
        waypoints.clear()
        waypoints.addAll(reversed)
    }

    fun exitDirections() {
        importedTrack = null
        waypoints.clear()
        routes = emptyMap()
        errorText = null
        pendingStart = false
    }

    fun fitToRoute(r: RouteResult) {
        val m = map ?: return
        if (r.points.size < 2) return
        val bounds = LatLngBounds.Builder().includes(r.points.map { LatLng(it.lat, it.lon) }).build()
        // Trasa ma się zmieścić w wolnym miejscu między panelami (a nie pod nimi)
        val margin = with(density) { 24.dp.roundToPx() }
        val land = context.resources.configuration.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE
        var left = margin
        var top = topPanelPx + margin
        var bottom = bottomPanelPx + margin
        if (land) {
            left = with(density) { (context.resources.configuration.screenWidthDp * 0.42f).dp.roundToPx() } + margin
            top = margin * 2
            bottom = margin * 2
        }
        val h = mapView.height
        val maxVertical = (h - with(density) { 120.dp.roundToPx() }).coerceAtLeast(0)
        if (h > 0 && top + bottom > maxVertical) {
            val k = maxVertical.toFloat() / (top + bottom)
            top = (top * k).toInt()
            bottom = (bottom * k).toInt()
        }
        m.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds, left, top, margin, bottom), 800)
    }

    fun startNavigation() {
        val r = route ?: return
        NavSession.start(r, waypoints.toList(), profile)
        following = true
        selectedPlace = null
    }

    fun stopNavigation() {
        NavSession.stop()
        following = true
        map?.let { m ->
            m.animateCamera(
                CameraUpdateFactory.newCameraPosition(
                    CameraPosition.Builder(m.cameraPosition)
                        .tilt(0.0).bearing(0.0).padding(0.0, 0.0, 0.0, 0.0)
                        .build()
                ),
                600
            )
        }
    }

    fun centerOnMe() {
        val loc = nav.location
        if (loc == null) {
            errorText = "Brak sygnału GPS"
            return
        }
        moveCameraTo(loc, 15.0)
    }

    /** Przytrzymanie palca na mapie: pinezka i karta miejsca z adresem. */
    fun dropPin(p: GeoPoint) {
        val placeholder = Place("Wybrany punkt", "Szukam adresu…", p)
        selectedPlace = placeholder
        scope.launch {
            val found = try {
                withContext(Dispatchers.IO) { PlaceSearch.reverse(p) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                null
            }
            if (selectedPlace == placeholder) {
                selectedPlace = found ?: placeholder.copy(
                    detail = String.format(java.util.Locale.US, "%.5f, %.5f", p.lat, p.lon)
                )
            }
        }
    }

    // --- Eksport trasy do pliku GPX ---
    // --- Zapis nagranego przejazdu jako plik GPX ---
    val rideExportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/gpx+xml")
    ) { uri ->
        val ride = pendingRideExport
        if (uri != null && ride != null) {
            try {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(Gpx.exportTrack(ride.name, ride.points.map { GeoPoint(it.lat, it.lon) to it.t })
                        .toByteArray(Charsets.UTF_8))
                }
            } catch (e: Exception) { }
        }
        pendingRideExport = null
    }

    val recordExportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/gpx+xml")
    ) { uri ->
        val track = NavSession.state.value.finishedRecording
        if (uri != null && track != null) {
            try {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(Gpx.exportTrack("Przejazd MapZ", track).toByteArray(Charsets.UTF_8))
                }
                errorText = "Przejazd zapisany jako GPX"
            } catch (e: Exception) {
                errorText = "Nie udało się zapisać pliku GPX"
            }
        }
        NavSession.clearFinishedRecording()
    }

    val gpxExportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/gpx+xml")
    ) { uri ->
        val r = route
        if (uri != null && waypoints.size >= 2) {
            try {
                val name = "${waypoints.first().label} → ${waypoints.last().label}"
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(Gpx.export(name, waypoints.toList(), r).toByteArray(Charsets.UTF_8))
                }
                errorText = null
            } catch (e: Exception) {
                errorText = "Nie udało się zapisać pliku GPX"
            }
        }
    }

    // --- Import trasy z pliku GPX (Kurviger, MyRoute-app, Calimoto, Garmin…) ---
    val gpxImportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val text = try {
            context.contentResolver.openInputStream(uri)?.use { it.readBytes().toString(Charsets.UTF_8) } ?: ""
        } catch (e: Exception) {
            ""
        }
        val imported = Gpx.import(text)
        if (imported.size < 2) {
            errorText = "W pliku GPX nie znaleziono trasy"
            return@rememberLauncherForActivityResult
        }
        selectedPlace = null
        screen = Screen.MAP
        if (Gpx.hasTrack(text)) {
            // Ślad: serwer odwzorowuje go dokładnie, metr po metrze
            loading = true
            scope.launch {
                try {
                    val matched = withContext(Dispatchers.IO) { RouteApi.matchTrack(Gpx.trackOnly(text), profile) }
                    waypoints.clear()
                    waypoints.addAll(imported)
                    importedTrack = matched
                    routes = mapOf(profile to matched)
                    fitToRoute(matched)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    // Gdy dopasowanie się nie uda, prowadzimy przez punkty z pliku
                    importedTrack = null
                    waypoints.clear()
                    waypoints.addAll(imported)
                    errorText = "Nie udało się odwzorować śladu dokładnie — trasa przez punkty z pliku"
                } finally {
                    loading = false
                }
            }
        } else {
            importedTrack = null
            waypoints.clear()
            waypoints.addAll(imported)
        }
    }

    fun exportGpx() {
        val safe = (waypoints.lastOrNull()?.label ?: "trasa").replace(Regex("[^A-Za-z0-9ąćęłńóśźżĄĆĘŁŃÓŚŹŻ_ -]"), "")
        gpxExportLauncher.launch("MapZ-$safe.gpx")
    }

    fun importGpx() {
        gpxImportLauncher.launch(arrayOf("*/*"))
    }

    /** Pętla: wycieczka z powrotem do startu o wybranej długości. */
    /** Porównanie wariantów tras: liczba zakrętów i udział krętych odcinków. */
    val comparisonText = remember(routes) {
        if (routes.size < 2) null
        else routes.entries.joinToString("   ") { (prof, r) -> "${profileLabel(prof)} ${curvinessDots(curvinessOf(r).score)}" }
    }
    val routeCurv = remember(route) { route?.let { curvinessOf(it) } }

    /** Najbliższe miejsca z kategorii (wokół mnie albo środka mapy). */
    fun searchCategory(cat: PoiCategory) {
        if (poiCategory == cat) {
            poiCategory = null
            poiResults.clear()
            return
        }
        val center = nav.location ?: map?.cameraPosition?.target?.let { GeoPoint(it.latitude, it.longitude) } ?: return
        poiCategory = cat
        poiResults.clear()
        poiError = null
        poiLoading = true
        selectedPlace = null
        fun showOnMap(found: List<Place>) {
            val m = map ?: return
            if (found.isEmpty()) return
            val b = LatLngBounds.Builder()
            b.include(LatLng(center.lat, center.lon))
            found.take(10).forEach { b.include(LatLng(it.point.lat, it.point.lon)) }
            val pad = with(density) { 60.dp.roundToPx() }
            val bottom = with(density) { 340.dp.roundToPx() }
            val top = with(density) { 230.dp.roundToPx() }
            try { m.animateCamera(CameraUpdateFactory.newLatLngBounds(b.build(), pad, top, pad, bottom), 700) } catch (e: Exception) { }
        }
        scope.launch {
            // 1. Od razu: miejsca z kafelków mapy, które telefon już ma (mapa przybliżona na okolicę)
            var local: List<Place> = emptyList()
            map?.let { m ->
                try { m.moveCamera(CameraUpdateFactory.newLatLngZoom(LatLng(center.lat, center.lon), 14.0)) } catch (e: Exception) { }
                delay(700)
            }
            mapStyle?.let { st -> local = try { PoiSearch.fromMap(st, center, cat) } catch (e: Exception) { emptyList() } }
            if (poiCategory == cat && local.isNotEmpty()) {
                poiResults.clear()
                poiResults.addAll(local)
                showOnMap(local)
            }
            // 2. W tle: pełniejsze dane z OpenStreetMap (adresy, godziny, dalsze miejsca)
            try {
                val online = withContext(Dispatchers.IO) { PoiSearch.nearby(center, cat) }
                if (poiCategory == cat) {
                    val merged = PoiSearch.merge(center, online, local)
                    poiResults.clear()
                    poiResults.addAll(merged)
                    if (local.isEmpty()) showOnMap(merged)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (poiCategory == cat && local.isEmpty()) poiError = "Brak połączenia z bazą miejsc. Spróbuj ponownie za chwilę."
            } finally {
                if (poiCategory == cat) poiLoading = false
            }
        }
    }

    fun closeCategory() {
        poiCategory = null
        poiResults.clear()
        poiError = null
    }

    fun planRoundTrip(distanceKm: Int, curvy: String, fromStart: GeoPoint? = null) {
        val start = fromStart ?: nav.location ?: map?.cameraPosition?.target?.let { GeoPoint(it.latitude, it.longitude) } ?: return
        roundTripLoading = true
        errorText = null
        val avoid = settings.avoid
        scope.launch {
            try {
                val seed = System.currentTimeMillis() % 100_000
                val loop = withContext(Dispatchers.IO) {
                    RouteApi.roundTrip(start, distanceKm * 1000, seed, curvy, avoid)
                }
                val eng = NavigationEngine(loop)
                val vias = listOf(0.2, 0.4, 0.6, 0.8).map { f -> eng.pointAlong(eng.totalM * f) }
                importedTrack = null
                selectedPlace = null
                waypoints.clear()
                waypoints.add(Waypoint(start, if (nav.location != null) MY_POSITION_LABEL else "Start pętli"))
                vias.forEachIndexed { i, v -> waypoints.add(Waypoint(v, "Pętla ${i + 1}")) }
                waypoints.add(Waypoint(start, "Meta (start pętli)"))
                profile = curvy
                loopInfo = distanceKm to curvy
                sheetCollapsed = true   // pętla: od razu widać trasę na mapie
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                errorText = e.message ?: "Nie udało się wyznaczyć pętli"
            } finally {
                roundTripLoading = false
                showRoundTrip = false
            }
        }
    }

    /** Stacje paliw wzdłuż trasy: w czasie jazdy z rdzenia nawigacji, przy planowaniu — tutaj. */
    fun findFuel(force: Boolean = false) {
        showFuel = true
        if (nav.navigating) {
            if (force || (nav.fuel.isEmpty() && !nav.fuelLoading)) NavSession.loadFuel()
            return
        }
        val r = route ?: return
        if (!force && (planFuel.isNotEmpty() || planFuelLoading)) return
        planFuelLoading = true
        planFuelError = null
        scope.launch {
            try {
                planFuel = withContext(Dispatchers.IO) { FuelSearch.alongRoute(r) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                planFuelError = "Serwery map chwilowo nie odpowiadają. Spróbuj ponownie za chwilę."
            } finally {
                planFuelLoading = false
            }
        }
    }

    fun addFuelStop(st: FuelStation) {
        showFuel = false
        if (nav.navigating) {
            NavSession.addStop(st.point, "⛽ " + st.name)
            return
        }
        val wp = Waypoint(st.point, "⛽ " + st.name)
        importedTrack = null
        val r = route
        if (r != null && waypoints.size >= 2) {
            val eng = NavigationEngine(r)
            val wpAlong = waypoints.map { eng.totalM - eng.update(it.point).remainingM }
            val idx = wpAlong.indexOfFirst { it > st.distanceFromStartM }.let { if (it <= 0) waypoints.lastIndex else it }
            waypoints.add(idx, wp)
        } else {
            waypoints.add(wp)
        }
    }

    // Przycisk "wstecz" w telefonie: menu → ekran → karta miejsca → podgląd trasy
    BackHandler(enabled = drawerState.isOpen) { scope.launch { drawerState.close() } }
    BackHandler(enabled = !drawerState.isOpen && screen != Screen.MAP) { screen = Screen.MAP }
    BackHandler(enabled = !drawerState.isOpen && screen == Screen.RIDE_DETAIL) { screen = Screen.RIDES }
    BackHandler(enabled = screen == Screen.MAP && !nav.navigating && selectedPlace == null &&
            waypoints.isEmpty() && poiCategory != null) { closeCategory() }
    BackHandler(enabled = screen == Screen.MAP && !nav.navigating && shownRide != null &&
            selectedPlace == null && waypoints.isEmpty() && poiCategory == null) { shownRide = null }
    BackHandler(enabled = screen == Screen.MAP && !nav.navigating && selectedPlace != null) { selectedPlace = null }
    BackHandler(enabled = screen == Screen.MAP && !nav.navigating && selectedPlace == null && waypoints.isNotEmpty()) {
        exitDirections()
    }

    // =================================================================
    // Mapa
    // =================================================================

    LaunchedEffect(Unit) {
        mapView.getMapAsync { m ->
            m.uiSettings.isCompassEnabled = true
            m.uiSettings.setCompassMargins(0, with(density) { 150.dp.roundToPx() }, with(density) { 16.dp.roundToPx() }, 0)
            m.cameraPosition = CameraPosition.Builder()
                .target(nav.location?.let { LatLng(it.lat, it.lon) } ?: LatLng(52.15, 5.3))
                .zoom(if (nav.location != null) 11.0 else 6.5)
                .build()

            m.addOnMapLongClickListener { point ->
                if (NavSession.state.value.navigating) {
                    false
                } else {
                    dropPin(GeoPoint(point.latitude, point.longitude))
                    true
                }
            }

            m.addOnMapClickListener { point ->
                if (NavSession.state.value.navigating) {
                    // Stuknięcie w stację paliw na trasie: propozycja dodania jej jako przystanku
                    val sp = m.projection.toScreenLocation(point)
                    val rr = with(density) { 28.dp.toPx() }
                    val hit = m.queryRenderedFeatures(RectF(sp.x - rr, sp.y - rr, sp.x + rr, sp.y + rr), "fuel-circle").firstOrNull()
                    val g = hit?.geometry() as? Point
                    if (hit != null && g != null) {
                        pendingFuel = (hit.getStringProperty("name") ?: "Stacja paliw") to GeoPoint(g.latitude(), g.longitude())
                        return@addOnMapClickListener true
                    }
                    return@addOnMapClickListener false
                }
                // Stuknięcie w miejsce z kategorii: karta miejsca
                if (!drawMode && poiResults.isNotEmpty()) {
                    val sp = m.projection.toScreenLocation(point)
                    val rr = with(density) { 24.dp.toPx() }
                    val hit = m.queryRenderedFeatures(RectF(sp.x - rr, sp.y - rr, sp.x + rr, sp.y + rr), "poi-circle").firstOrNull()
                    val idx = hit?.getNumberProperty("idx")?.toInt()
                    if (idx != null && idx in poiResults.indices) {
                        val p = poiResults[idx]
                        rememberPlace(p)
                        showPlace(p)
                        return@addOnMapClickListener true
                    }
                }
                // Własna trasa: każde stuknięcie dodaje kolejny punkt
                if (drawMode) {
                    val n = waypoints.size
                    val onRoad = snapToVisibleRoad(m, point, with(density) { 28.dp.toPx() })
                        ?: GeoPoint(point.latitude, point.longitude)
                    waypoints.add(Waypoint(onRoad, if (n == 0) "Start" else "Punkt ${n + 1}"))
                    return@addOnMapClickListener true
                }
                // Tryb przesuwania punktu: nowe miejsce to miejsce stuknięcia
                movingIndex?.let { idx ->
                    if (idx in waypoints.indices) {
                        waypoints[idx] = Waypoint(GeoPoint(point.latitude, point.longitude), waypoints[idx].label)
                    }
                    movingIndex = null
                    return@addOnMapClickListener true
                }
                if (waypoints.isNotEmpty() && routes.size > 1) {
                    val screenPoint = m.projection.toScreenLocation(point)
                    val r = with(density) { 24.dp.toPx() }
                    val hit = m.queryRenderedFeatures(
                        RectF(screenPoint.x - r, screenPoint.y - r, screenPoint.x + r, screenPoint.y + r),
                        ALT_LAYER
                    )
                    val picked = hit.firstOrNull()?.getStringProperty("profile")
                    if (picked != null) {
                        profile = picked
                        return@addOnMapClickListener true
                    }
                }
                if (selectedPlace != null) {
                    selectedPlace = null
                    true
                } else {
                    false
                }
            }

            // Przesunięcie mapy palcem w czasie nawigacji wyłącza śledzenie (pojawia się "Wyśrodkuj")
            m.addOnCameraMoveStartedListener { reason ->
                if (NavSession.state.value.navigating &&
                    reason == MapLibreMap.OnCameraMoveStartedListener.REASON_API_GESTURE
                ) {
                    following = false
                }
            }
            map = m
        }
    }

    // Styl mapy (także "auto": ciemna od 20:00 do 7:00) + rozjaśnione drogi w ciemnym stylu
    val effectiveStyle = if (settings.mapStyle == "auto") {
        if (hourNow in 7..19) "liberty" else "dark"
    } else settings.mapStyle

    // Po zmianie wysokości paneli (np. zwinięcie) trasa znów mieści się w wolnym miejscu
    LaunchedEffect(topPanelPx, bottomPanelPx) {
        if (nav.navigating) return@LaunchedEffect
        delay(150)
        route?.let { fitToRoute(it) }
    }

    // Znaczniki miejsc z wybranej kategorii
    LaunchedEffect(mapStyle, poiResults.toList()) {
        val st = mapStyle ?: return@LaunchedEffect
        st.getSourceAs<GeoJsonSource>(POI_SOURCE)?.setGeoJson(
            FeatureCollection.fromFeatures(poiResults.mapIndexed { i, p ->
                Feature.fromGeometry(Point.fromLngLat(p.point.lon, p.point.lat)).also { f -> f.addNumberProperty("idx", i) }
            })
        )
    }

    // Zapisany przejazd pokazany na mapie
    LaunchedEffect(mapStyle, shownRide) {
        val st = mapStyle ?: return@LaunchedEffect
        val line = shownRide
        st.getSourceAs<GeoJsonSource>(RIDE_SOURCE)?.setGeoJson(
            if (line == null || line.size < 2) FeatureCollection.fromFeatures(emptyList<Feature>())
            else FeatureCollection.fromFeature(
                Feature.fromGeometry(LineString.fromLngLats(line.map { Point.fromLngLat(it.lon, it.lat) }))
            )
        )
        val m = map
        if (line != null && line.size >= 2 && m != null) {
            val b = LatLngBounds.Builder().includes(line.map { LatLng(it.lat, it.lon) }).build()
            val pad = with(density) { 60.dp.roundToPx() }
            try { m.animateCamera(CameraUpdateFactory.newLatLngBounds(b, pad), 700) } catch (e: Exception) { }
        }
    }

    // Profil wysokości wybranej trasy
    LaunchedEffect(route) {
        routeElevation = emptyList()
        val r = route ?: return@LaunchedEffect
        delay(300)
        routeElevation = try {
            withContext(Dispatchers.IO) { ElevationService.profile(r) }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            emptyList()
        }
    }

    // Lista przejazdów (po wejściu na ekran „Przejazdy”)
    LaunchedEffect(screen) {
        if (screen == Screen.RIDES) {
            ridesLoading = true
            rides = try { withContext(Dispatchers.IO) { RideStore.list(context) } } catch (e: Exception) { emptyList() }
            ridesLoading = false
        }
    }

    // Tryb jasny / ciemny całej aplikacji idzie za stylem mapy (jak w Mapach Google)
    LaunchedEffect(effectiveStyle) { ThemeState.dark = effectiveStyle == "dark" }

    LaunchedEffect(map, effectiveStyle) {
        val m = map ?: return@LaunchedEffect
        mapStyle = null
        m.setStyle(Style.Builder().fromUri(styleUrl(effectiveStyle))) { style ->
            MapStyleTweaks.apply(style, effectiveStyle, settings.navStyle == "classic")
            addAppLayers(style)
            TrafficLayer.sync(style, settings.tomtomKey, settings.showTraffic, ALT_LAYER)
            mapStyle = style
        }
    }

    // Liczenie tras przy planowaniu: trzy rodzaje naraz
    LaunchedEffect(waypoints.toList(), settings.avoid) {
        if (nav.navigating) return@LaunchedEffect
        errorText = null
        planFuel = emptyList()
        planFuelError = null
        weather = emptyList()
        if (waypoints.size < 2) {
            routes = emptyMap()
            return@LaunchedEffect
        }
        // Dokładny ślad z GPX: nie przeliczamy, jedziemy dokładnie nim
        importedTrack?.let {
            routes = mapOf(profile to it)
            return@LaunchedEffect
        }
        loading = true
        val pts = waypoints.map { it.point }
        val avoid = settings.avoid
        try {
            val results = coroutineScope {
                val jobs = PROFILES.split(",").map { prof ->
                    prof to async(Dispatchers.IO) { runCatching { RouteApi.route(pts, prof, avoid) } }
                }
                jobs.associate { (prof, job) -> prof to job.await() }
            }
            val ok = results.mapNotNull { (k, v) -> v.getOrNull()?.let { k to it } }.toMap()
            routes = ok
            if (ok.isEmpty()) {
                errorText = results.values.firstNotNullOfOrNull { it.exceptionOrNull()?.message }
                    ?: "Nie udało się wyznaczyć trasy"
                pendingStart = false
            } else {
                ok[profile]?.let { fitToRoute(it) } ?: ok.values.firstOrNull()?.let { fitToRoute(it) }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            routes = emptyMap()
            errorText = e.message ?: "Nie udało się wyznaczyć trasy"
            pendingStart = false
        } finally {
            loading = false
        }
    }

    // Strzałka manewru na drodze: aktualizacja z nawigacji
    LaunchedEffect(mapStyle, nav.maneuverLine, nav.maneuverHead, nav.navigating) {
        val st = mapStyle ?: return@LaunchedEffect
        val line = if (nav.navigating) nav.maneuverLine else emptyList()
        val head = if (nav.navigating) nav.maneuverHead else null
        st.getSourceAs<GeoJsonSource>(MAN_LINE_SOURCE)?.setGeoJson(
            if (line.size < 2) FeatureCollection.fromFeatures(emptyList<Feature>())
            else FeatureCollection.fromFeature(
                Feature.fromGeometry(LineString.fromLngLats(line.map { Point.fromLngLat(it.lon, it.lat) }))
            )
        )
        st.getSourceAs<GeoJsonSource>(MAN_HEAD_SOURCE)?.setGeoJson(
            if (head == null) FeatureCollection.fromFeatures(emptyList<Feature>())
            else FeatureCollection.fromFeature(
                Feature.fromGeometry(Point.fromLngLat(head.first.lon, head.first.lat))
                    .also { f -> f.addNumberProperty("bearing", head.second) }
            )
        )
    }

    // Podświetlenie zakrętu: odcinek trasy przed zakrętem, w kolorze jego ostrości
    LaunchedEffect(mapStyle, nav.curveLine, nav.navigating) {
        val st = mapStyle ?: return@LaunchedEffect
        val line = if (nav.navigating) nav.curveLine else emptyList()
        st.getSourceAs<GeoJsonSource>(CURVE_SOURCE)?.setGeoJson(
            if (line.size < 2) FeatureCollection.fromFeatures(emptyList<Feature>())
            else FeatureCollection.fromFeature(
                Feature.fromGeometry(LineString.fromLngLats(line.map { Point.fromLngLat(it.lon, it.lat) }))
                    .also { it.addStringProperty("color", nav.curveColor) }
            )
        )
    }

    // Start: po uzyskaniu lokalizacji mapa pokazuje okolicę użytkownika
    var centeredOnStart by remember { mutableStateOf(false) }
    LaunchedEffect(map, nav.location) {
        val m = map ?: return@LaunchedEffect
        val loc = nav.location ?: return@LaunchedEffect
        if (!centeredOnStart && waypoints.isEmpty() && !nav.navigating) {
            centeredOnStart = true
            // Start: widok obejmuje promień 500 m wokół Twojej lokalizacji
            val dLat = 500.0 / 111_320.0
            val dLon = 500.0 / (111_320.0 * Math.cos(Math.toRadians(loc.lat)))
            val bounds = LatLngBounds.Builder()
                .include(LatLng(loc.lat + dLat, loc.lon + dLon))
                .include(LatLng(loc.lat - dLat, loc.lon - dLon))
                .build()
            val pad = with(density) { 24.dp.roundToPx() }
            m.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds, pad), 900)
        }
    }

    // Znacznik pozycji: w nawigacji duży, poza nawigacją delikatnie mniejszy
    LaunchedEffect(mapStyle, nav.navigating) {
        mapStyle?.getLayer(ME_ARROW_LAYER)?.setProperties(
            PropertyFactory.iconSize(if (nav.navigating) 1.05f else 0.8f)
        )
    }

    // Kolor trasy jak w Mapach Google: w nawigacji niebieska z białą obwódką
    // Wygląd nawigacji: nowoczesny (trasa w kolorach krętości) albo klasyczny (jak Mapy Google)
    val classicNav = settings.navStyle == "classic"
    LaunchedEffect(mapStyle, effectiveStyle, classicNav) {
        val st = mapStyle ?: return@LaunchedEffect
        val dark = effectiveStyle == "dark"
        MapStyleTweaks.apply(st, effectiveStyle, classicNav)
        st.addImage("me-puck", ManeuverIcons.navChevron(96, classicNav))
        if (classicNav) {
            st.getLayer("route-line")?.setProperties(
                PropertyFactory.lineColor(if (dark) "#14D4F0" else "#3B2DE6"),
                PropertyFactory.lineWidth(routeWidth(10f))
            )
            st.getLayer("route-casing")?.setProperties(
                PropertyFactory.lineColor(if (dark) "#0B5C70" else "#1B0F9E"),
                PropertyFactory.lineWidth(routeWidth(14f))
            )
            st.getLayer("route-glow")?.setProperties(PropertyFactory.lineOpacity(0f))
        } else {
            st.getLayer("route-line")?.setProperties(
                PropertyFactory.lineColor(curvyColor()),
                PropertyFactory.lineWidth(routeWidth(10f))
            )
            st.getLayer("route-casing")?.setProperties(
                PropertyFactory.lineColor(if (dark) "#05070A" else "#1C1F24"),
                PropertyFactory.lineWidth(routeWidth(14f))
            )
            st.getLayer("route-glow")?.setProperties(PropertyFactory.lineOpacity(0.18f))
        }
    }

    // Dymek z nazwą następnej ulicy przy miejscu skrętu (jak w Mapach Google)
    val nextInstr = nav.progress?.nextInstruction
    val nextStreet = nextInstr?.takeIf { it.sign != Sign.CONTINUE && it.sign != Sign.FINISH }
        ?.let { splitInstruction(it.text) }?.let { (lead, street) -> if (lead != null) street else null }
    val nextPoint = nav.turnArrows.firstOrNull()?.first
    LaunchedEffect(mapStyle, nav.navigating, nextStreet, nextPoint, effectiveStyle) {
        val st = mapStyle ?: return@LaunchedEffect
        val src = st.getSourceAs<GeoJsonSource>(NEXT_STREET_SOURCE) ?: return@LaunchedEffect
        if (!nav.navigating || nextStreet == null || nextPoint == null) {
            src.setGeoJson(FeatureCollection.fromFeatures(emptyList<Feature>()))
            return@LaunchedEffect
        }
        st.addImage("next-street-img",
            ManeuverIcons.streetLabel(nextStreet, effectiveStyle == "dark", context.resources.displayMetrics.density, classicNav))
        src.setGeoJson(Feature.fromGeometry(Point.fromLngLat(nextPoint.lon, nextPoint.lat)))
    }

    // Warstwa korków: włączana i wyłączana w ustawieniach
    LaunchedEffect(mapStyle, settings.tomtomKey, settings.showTraffic) {
        val st = mapStyle ?: return@LaunchedEffect
        TrafficLayer.sync(st, settings.tomtomKey, settings.showTraffic, ALT_LAYER)
    }

    // Utrudnienia na wyznaczonej trasie (przed startem)
    LaunchedEffect(route, settings.tomtomKey, settings.showTraffic) {
        planIncidents = emptyList()
        val r = route ?: return@LaunchedEffect
        if (nav.navigating || !settings.showTraffic || settings.tomtomKey.isBlank()) return@LaunchedEffect
        planIncidents = try {
            withContext(Dispatchers.IO) { TrafficService.incidentsAlongRoute(r, settings.tomtomKey) }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            emptyList()
        }
    }

    // Pogoda na trasie i (gdy włączone) stacje paliw po wyznaczeniu trasy
    LaunchedEffect(route) {
        val r = route ?: return@LaunchedEffect
        if (nav.navigating) return@LaunchedEffect
        delay(400)
        weather = try {
            withContext(Dispatchers.IO) { WeatherService.alongRoute(r) }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            emptyList()
        }
    }

    // "Start" z karty miejsca: rusza od razu, gdy trasa będzie gotowa
    LaunchedEffect(pendingStart, route, loading) {
        if (pendingStart && !loading && route != null) {
            pendingStart = false
            startNavigation()
        }
    }

    // Jeden punkt bez trasy: pokaż go
    LaunchedEffect(map, waypoints.size) {
        if (waypoints.size != 1 || nav.navigating) return@LaunchedEffect
        moveCameraTo(waypoints.first().point, 12.0)
    }

    // Rysowanie: trasa, alternatywy, punkty, pinezka, stacje, fotoradary
    val shownRoute = if (nav.navigating) nav.route else route
    val altRoutes = if (nav.navigating) emptyMap() else routes.filterKeys { it != profile }
    val fuelOnMap = if (!settings.showFuel) emptyList() else if (nav.navigating) nav.fuel else planFuel
    val camerasOnMap = if (nav.navigating && settings.cameraWarnings) nav.cameras else emptyList()
    val shownWaypoints = if (nav.navigating) nav.waypoints.takeLast(1) else waypoints.toList()
    LaunchedEffect(mapStyle, shownRoute, altRoutes, shownWaypoints, selectedPlace, fuelOnMap, camerasOnMap) {
        val style = mapStyle ?: return@LaunchedEffect
        style.getSourceAs<GeoJsonSource>(WAYPOINT_SOURCE)?.setGeoJson(
            FeatureCollection.fromFeatures(
                shownWaypoints.map { Feature.fromGeometry(Point.fromLngLat(it.point.lon, it.point.lat)) }
            )
        )
        style.getSourceAs<GeoJsonSource>(ROUTE_SOURCE)?.setGeoJson(curvySegments(shownRoute))
        style.getSourceAs<GeoJsonSource>(ALT_SOURCE)?.setGeoJson(
            FeatureCollection.fromFeatures(altRoutes.mapNotNull { (prof, r) ->
                if (r.points.size < 2) null
                else Feature.fromGeometry(
                    LineString.fromLngLats(r.points.map { Point.fromLngLat(it.lon, it.lat) })
                ).also { it.addStringProperty("profile", prof) }
            })
        )
        style.getSourceAs<GeoJsonSource>(FUEL_SOURCE)?.setGeoJson(
            FeatureCollection.fromFeatures(fuelOnMap.map { st ->
                Feature.fromGeometry(Point.fromLngLat(st.point.lon, st.point.lat)).also { f -> f.addStringProperty("name", st.name) }
            })
        )
        val incidentsOnMap = if (!settings.showTraffic) emptyList() else if (nav.navigating) nav.incidents else planIncidents
        style.getSourceAs<GeoJsonSource>(INCIDENT_SOURCE)?.setGeoJson(
            FeatureCollection.fromFeatures(incidentsOnMap.map { Feature.fromGeometry(Point.fromLngLat(it.point.lon, it.point.lat)) })
        )
        style.getSourceAs<GeoJsonSource>(CAMERA_SOURCE)?.setGeoJson(
            FeatureCollection.fromFeatures(camerasOnMap.map { Feature.fromGeometry(Point.fromLngLat(it.point.lon, it.point.lat)) })
        )
        val pin = selectedPlace
        style.getSourceAs<GeoJsonSource>(PIN_SOURCE)?.setGeoJson(
            if (pin == null) FeatureCollection.fromFeatures(emptyList<Feature>())
            else FeatureCollection.fromFeature(Feature.fromGeometry(Point.fromLngLat(pin.point.lon, pin.point.lat)))
        )
    }

    // Płynny ruch: znacznik i kamera dochodzą do pozycji GPS w każdej klatce
    val follower = remember {
        val gate = FrameGate()
        SmoothFollower frame@{ f ->
            if (!gate.changed(f)) return@frame
            mapStyle?.let { st ->
                st.getSourceAs<GeoJsonSource>(ME_SOURCE)?.setGeoJson(
                    FeatureCollection.fromFeature(Feature.fromGeometry(Point.fromLngLat(f.lon, f.lat)))
                )
                st.getLayer(ME_ARROW_LAYER)?.setProperties(PropertyFactory.iconRotate(f.bearing.toFloat()))
                MapStyleTweaks.setBuildings(st, f.tilt > 1.0)
            }
            val m = map
            if (f.moveCamera && m != null) {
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
        }.also { fl -> fl.routeProjector = { a -> NavSession.pointAndBearingAt(a) } }
    }
    DisposableEffect(Unit) {
        follower.start()
        onDispose { follower.stop() }
    }

    // Cel dla płynnego ruchu: pozycja, obrót i inteligentny zoom (jak w Mapach Google)
    LaunchedEffect(nav.location, nav.bearing, nav.navigating, following, nav.speedKmh, nav.progress) {
        val loc = nav.location ?: return@LaunchedEffect
        if (!nav.navigating) {
            follower.setTarget(
                FollowFrame(loc.lat, loc.lon, nav.bearing, 15.0, 0.0, 0.0, 0.0, 0.0, 0.0, moveCamera = false)
            )
            return@LaunchedEffect
        }
        // Pojazd 2 cm poniżej środka ekranu (w centymetrach fizycznych)
        val pxPerCm = (context.resources.displayMetrics.ydpi.takeIf { it > 0f } ?: 160f) / 2.54
        // Pionowo znacznik o ok. 2 cm niżej niż dotąd; poziomo bez zmian
        val portraitNow = mapView.height >= mapView.width
        var topPadding = pxPerCm * (if (portraitNow) 8.0 else 4.0)
        var bottomPadding = 0.0
        var leftPadding = 0.0
        if (!portraitNow && nav.navigating && !classicNav) {
            // Poziomo: lewa kolumna (40% szerokości) jest zajęta, znacznik na środku prawej części
            leftPadding = mapView.width * 0.40 + with(density) { 24.dp.toPx() }.toDouble()
            topPadding = pxPerCm * 2.0
        }
        if (portraitNow && navPanelPx > 0 && nav.navigating && !classicNav) {
            // Pionowo: znacznik ok. 2,5 cm nad dolnym licznikiem, z widokiem drogi przed sobą
            val h = mapView.height.toDouble()
            bottomPadding = navPanelPx + with(density) { 40.dp.toPx() }.toDouble()
            val gap = pxPerCm * 2.5
            topPadding = (h - bottomPadding - 2 * gap).coerceAtLeast(0.0)
        }
        val toNext = nav.progress?.distanceToNextM ?: Double.MAX_VALUE
        val toCurve = nav.progress?.let { p -> if (p.nextCurve != null) p.distanceToCurveM else null } ?: Double.MAX_VALUE
        val speed = nav.speedKmh ?: 0
        val cruiseZoom = when {
            speed >= 100 -> 15.6
            speed >= 75 -> 16.0
            speed >= 45 -> 16.5
            else -> 17.0
        }
        val nearest = minOf(toNext, toCurve)
        val baseZoom = when {
            nearest < 120 -> 18.0
            nearest < 300 -> 17.6
            nearest < 600 -> maxOf(cruiseZoom, 17.0)
            else -> cruiseZoom
        }
        // Zoom jak w Mapach Google: zależny od prędkości i zbliżania się do manewru
        val zoomForRoad = googleStyleZoom(nav.speedKmh, nav.progress?.speedLimitKmh,
            nav.progress?.distanceToNextM ?: 1e9, nav.progress?.distanceToCurveM ?: 1e9)
        val zoom = minOf(20.5, zoomForRoad)
        val tilt = if (nav.navigating) 45.0 else 0.0   // widok 3D w nawigacji, jak w Mapach Google
        follower.setTarget(
            NavSession.snapToRoute(loc).let { snap ->
                FollowFrame(snap.lat, snap.lon, NavSession.snappedBearing() ?: nav.bearing, zoom, tilt, leftPadding, topPadding, 0.0, bottomPadding,
                    moveCamera = following, along = NavSession.snappedAlong(), routeGen = NavSession.currentRouteGen())
            }
        )
    }

    // =================================================================
    // Interfejs
    // =================================================================

    // Planowanie w poziomie: lewy panel (jak w Mapach Google), mapa po prawej
    val cfgPlan = LocalConfiguration.current
    val landPlan = cfgPlan.orientation == Configuration.ORIENTATION_LANDSCAPE
    val panelW = (cfgPlan.screenWidthDp * 0.42f).dp

    // Zapis trasy w „Moich trasach”
    if (showSaveRoute) {
        val r = route
        val defaultName = when {
            loopInfo != null -> "Pętla ${loopInfo?.first} km"
            waypoints.size >= 2 -> "${waypoints.first().label} → ${waypoints.last().label}"
            else -> "Trasa"
        }
        SaveRouteDialog(
            defaultName = defaultName,
            folders = library.map { it.folder }.filter { it.isNotBlank() }.distinct(),
            onSave = { name, folder ->
                if (r != null) {
                    val saved = SavedRoute(
                        name = name,
                        waypoints = waypoints.toList(),
                        profile = profile,
                        distanceM = r.distanceM,
                        timeMs = r.timeMs,
                        savedAt = System.currentTimeMillis(),
                        folder = folder,
                        shape = simplifyShape(r.points)
                    )
                    val list = storage.saveToLibrary(saved)
                    library.clear()
                    library.addAll(list)
                    errorText = "Trasa zapisana w „Moich trasach”"
                }
                showSaveRoute = false
            },
            onDismiss = { showSaveRoute = false }
        )
    }

    // Po zakończeniu nagrywania: zapis jako GPX albo odrzucenie
    nav.finishedRecording?.let { track ->
        val distM = track.zipWithNext { a, b -> Geo.distance(a.first, b.first) }.sum()
        val minutes = (track.last().second - track.first().second) / 60000
        AlertDialog(
            onDismissRequest = { },
            title = { Text("Przejazd nagrany") },
            text = { Text("${formatDistanceShort(distM)} · $minutes min. Przejazd jest w menu „Przejazdy”. Zapisać go też jako plik GPX w pamięci telefonu?") },
            confirmButton = {
                TextButton(onClick = {
                    val stamp = java.time.LocalDateTime.now().toString().take(16).replace(':', '-').replace('T', '_')
                    recordExportLauncher.launch("MapZ-przejazd-$stamp.gpx")
                }) { Text("Zapisz GPX") }
            },
            dismissButton = { TextButton(onClick = { NavSession.clearFinishedRecording() }) { Text("Odrzuć") } }
        )
    }

    // Potwierdzenie dodania stacji wybranej na mapie w czasie nawigacji
    pendingFuel?.let { (name, pt) ->
        AlertDialog(
            onDismissRequest = { pendingFuel = null },
            title = { Text("Dodać przystanek?") },
            text = { Text(name) },
            confirmButton = {
                TextButton(onClick = {
                    NavSession.addStop(pt, "⛽ $name")
                    pendingFuel = null
                }) { Text("Dodaj") }
            },
            dismissButton = { TextButton(onClick = { pendingFuel = null }) { Text("Anuluj") } }
        )
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = drawerState.isOpen,
        drawerContent = {
            ModalDrawerSheet(drawerContainerColor = MaterialTheme.colorScheme.surface) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text("MapZ", style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text("Kręte trasy motocyklowe", style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                Spacer(Modifier.height(8.dp))

                fun menu(action: () -> Unit) {
                    scope.launch { drawerState.close() }
                    action()
                }
                DrawerItem("Szukaj miejsca", AppIcon.Search) { menu { openSearch(SearchPurpose.DESTINATION) } }
                DrawerItem("Zapisane", AppIcon.Star) { menu { screen = Screen.SAVED } }
                DrawerItem("Moje trasy", AppIcon.Route) { menu { screen = Screen.LIBRARY } }
                DrawerItem("Przejazdy", AppIcon.Play) { menu { screen = Screen.RIDES } }
                DrawerItem("Ostatnie trasy", AppIcon.Pin) { menu { screen = Screen.RECENT_ROUTES } }
                DrawerItem("Historia wyszukiwania", AppIcon.History) { menu { screen = Screen.RECENT_PLACES } }
                DrawerItem("Zaplanuj pętlę", AppIcon.Loop) { menu { showRoundTrip = true } }
                DrawerItem("Importuj trasę GPX", AppIcon.Add) { menu { importGpx() } }
                DrawerItem("Mapy offline", AppIcon.Locate) { menu { screen = Screen.OFFLINE } }
                DrawerItem("Ustawienia", AppIcon.Settings) { menu { screen = Screen.SETTINGS } }
            }
        }
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AndroidView(factory = { mapView }, modifier = Modifier.fillMaxSize())

            when (screen) {
                Screen.MAP -> {
                    AnimatedVisibility(
                        visible = nav.navigating,
                        enter = fadeIn(tween(260)) + slideInVertically(tween(260)) { -it / 8 },
                        exit = fadeOut(tween(220)) + slideOutVertically(tween(220)) { -it / 8 }
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                        NavigationOverlay(
                            progress = nav.progress,
                            arrived = nav.arrived,
                            rerouting = nav.rerouting,
                            simulate = nav.simulate,
                            errorText = nav.message,
                            muted = !nav.voiceOn,
                            following = following,
                            speedKmh = nav.speedKmh,
                            hazardText = nav.hazardText,
                            hazardKind = nav.hazardKind,
                            hazardDistanceM = nav.hazardDistanceM,
                            delayNote = nav.delayNote,
                            rideMode = settings.rideMode,
                            onMute = {
                                NavSession.toggleVoice()
                                settings = storage.loadSettings()
                            },
                            onOverview = {
                                following = false
                                nav.route?.let { fitToRoute(it) }
                            },
                            onRecenter = { following = true },
                            onFuel = { findFuel() },
                            onStop = { stopNavigation() },
                            curveProfile = nav.curveProfile,
                            night = effectiveStyle == "dark",
                            recording = nav.recording,
                            recordedM = nav.recordedM,
                            onRecord = { NavSession.toggleRecording() },
                            curveSeries = nav.curveSeries,
                            altitudeM = nav.altitudeM,
                            lanes = nav.lanes,
                            altSavingMin = nav.altOffer?.savingMin,
                            onAcceptAlt = { NavSession.acceptAlternative() },
                            onDismissAlt = { NavSession.dismissAlternative() },
                            onPanelHeight = { navPanelPx = it },
                            classic = classicNav
                        )
                        }
                    }
                    AnimatedVisibility(
                        visible = !nav.navigating,
                        enter = fadeIn(tween(260)) + slideInVertically(tween(260)) { it / 8 },
                        exit = fadeOut(tween(220))
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                        // ---------- Góra ----------
                        // Zapisany przejazd na mapie: pasek z przyciskiem „Ukryj”
                        if (shownRide != null && waypoints.isEmpty() && selectedPlace == null) {
                            Surface(
                                onClick = { shownRide = null },
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.surface,
                                shadowElevation = 6.dp,
                                modifier = Modifier.align(Alignment.BottomStart).navigationBarsPadding()
                                    .padding(start = 12.dp, bottom = 84.dp)
                            ) {
                                Text("Przejazd na mapie · Ukryj ✕", style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp))
                            }
                        }
                        // Wysokość nad poziomem morza (lewy dół, podczas oglądania mapy)
                        val altNow = nav.altitudeM
                        if (altNow != null && waypoints.isEmpty() && !drawMode && selectedPlace == null) {
                            Box(
                                modifier = Modifier.align(Alignment.BottomStart).navigationBarsPadding()
                                    .padding(start = 12.dp, bottom = 40.dp)
                            ) {
                                AltitudeChip(
                                    altNow,
                                    MaterialTheme.colorScheme.surface,
                                    MaterialTheme.colorScheme.onSurface,
                                    MaterialTheme.colorScheme.outline
                                )
                            }
                        }
                        Box(modifier = Modifier
                            .align(if (landPlan) Alignment.TopStart else Alignment.TopCenter)
                            .then(if (landPlan) Modifier.width(panelW) else Modifier)
                            .onSizeChanged { topPanelPx = it.height }
                        ) {
                            if (drawMode) {
                                DrawRouteBar(
                                    count = waypoints.size,
                                    onUndo = { if (waypoints.isNotEmpty()) waypoints.removeAt(waypoints.lastIndex) },
                                    onClear = { waypoints.clear() },
                                    onDone = { drawMode = false },
                                    onCancel = { waypoints.clear(); drawMode = false }
                                )
                            } else if (waypoints.isEmpty()) {
                                BrowseTop(
                                    hasHome = home != null,
                                    hasWork = work != null,
                                    onMenu = { scope.launch { drawerState.open() } },
                                    onSearch = { openSearch(SearchPurpose.DESTINATION) },
                                    onHome = { home?.let { directionsTo(it) } ?: openSearch(SearchPurpose.HOME) },
                                    onWork = { work?.let { directionsTo(it) } ?: openSearch(SearchPurpose.WORK) },
                                    onSaved = { screen = Screen.SAVED },
                                    onRecent = { screen = Screen.RECENT_ROUTES },
                                    onRoundTrip = { showRoundTrip = true },
                                    onImportGpx = { importGpx() },
                                    onDrawRoute = {
                                        selectedPlace = null
                                        waypoints.clear()
                                        drawMode = true
                                    },
                                    activeCategory = poiCategory,
                                    onCategory = { searchCategory(it) },
                                    recent = recentPlaces.take(3),
                                    onRecentPlace = { showPlace(it) }
                                )
                            } else {
                                DirectionsTop(
                                    waypoints = waypoints,
                                    profile = profile,
                                    times = routes.mapValues { it.value.timeMs },
                                    avoidCount = listOf(settings.avoid.highways, settings.avoid.ferries,
                                        settings.avoid.unpaved).count { it },
                                    onBack = { exitDirections() },
                                    onSwap = { swapWaypoints() },
                                    onAddStop = { openSearch(SearchPurpose.ADD_STOP) },
                                    onRemove = { i ->
                                        if (i in waypoints.indices) {
                                            importedTrack = null
                                            waypoints.removeAt(i)
                                        }
                                    },
                                    onProfile = { if (importedTrack == null) profile = it },
                                    onOptions = { showOptions = true },
                                    movingIndex = movingIndex,
                                    onStartMove = { i -> setPointIndex = i; openSearch(SearchPurpose.SET_POINT) }
                                )
                            }
                        }

                        // ---------- Dół ----------
                        Column(
                            modifier = Modifier
                                .align(if (landPlan) Alignment.BottomStart else Alignment.BottomCenter)
                                .then(if (landPlan) Modifier.width(panelW) else Modifier.fillMaxWidth())
                                .navigationBarsPadding()
                                .padding(start = 8.dp, end = 8.dp, bottom = 8.dp)
                                .onSizeChanged { bottomPanelPx = it.height },
                            horizontalAlignment = Alignment.End
                        ) {
                            Column(
                                modifier = Modifier.padding(end = 8.dp, bottom = 12.dp),
                                horizontalAlignment = Alignment.End
                            ) {
                                RecordButton(nav.recording, nav.recordedM, { NavSession.toggleRecording() },
                                    MaterialTheme.colorScheme.surface)
                                Spacer(Modifier.height(12.dp))
                                MapRoundButton(onClick = { centerOnMe() }) {
                                    Icon(AppIcon.Locate, contentDescription = "Moja pozycja",
                                        tint = MaterialTheme.colorScheme.primary)
                                }
                                if (waypoints.isEmpty() && selectedPlace == null) {
                                    Spacer(Modifier.height(12.dp))
                                    MapRoundButton(
                                        onClick = { openSearch(SearchPurpose.DESTINATION) },
                                        size = 60,
                                        color = MaterialTheme.colorScheme.primary
                                    ) {
                                        Text("➜", fontSize = 26.sp, color = Color.White)
                                    }
                                }
                            }

                            val place = selectedPlace
                            val cat = poiCategory
                            if (place == null && cat != null && waypoints.isEmpty() && !drawMode) {
                                PoiPanel(
                                    category = cat,
                                    places = poiResults.toList(),
                                    loading = poiLoading,
                                    error = poiError,
                                    from = nav.location,
                                    onPick = { p -> rememberPlace(p); showPlace(p) },
                                    onClose = { closeCategory() }
                                )
                            } else if (place != null) {
                                PlaceCard(
                                    place = place,
                                    distanceFromMeM = nav.location?.let { Geo.distance(it, place.point) },
                                    isFavorite = isFavorite(place),
                                    hasRoute = waypoints.isNotEmpty(),
                                    onDirections = { directionsTo(place) },
                                    onStart = {
                                        directionsTo(place)
                                        pendingStart = true
                                    },
                                    onAddStop = { addStop(place) },
                                    onToggleFavorite = { toggleFavorite(place) },
                                    onSetHome = { setHome(place) },
                                    onSetWork = { setWork(place) },
                                    onClose = { selectedPlace = null }
                                )
                            } else if (waypoints.isNotEmpty()) {
                                DirectionsSheet(
                                    collapsed = sheetCollapsed,
                                    onToggleCollapse = { sheetCollapsed = !sheetCollapsed },
                                    route = route,
                                    profile = profile,
                                    loading = loading,
                                    errorText = errorText,
                                    simulate = settings.simulate,
                                    avoid = settings.avoid,
                                    weather = weather,
                                    fuelLoading = planFuelLoading,
                                    trafficNote = trafficNote(planIncidents),
                                    onFuel = { findFuel() },
                                    onExportGpx = { exportGpx() },
                                    onStart = { startNavigation() },
                                    comparison = comparisonText,
                                    extra = { RouteExtras(routeCurv, routeElevation, onSave = { showSaveRoute = true }) },
                                    onSaveRoute = { showSaveRoute = true },
                                    loopActive = loopInfo != null,
                                    onNewLoop = { loopInfo?.let { (km, c) -> planRoundTrip(km, c, waypoints.firstOrNull()?.point) } },
                                    onSaveLoop = {
                                        val r = route
                                        val info = loopInfo
                                        if (r != null && info != null) {
                                            val saved = SavedRoute(
                                                name = "Pętla ${info.first} km · ${profileLabel(info.second)}",
                                                waypoints = waypoints.toList(),
                                                profile = profile,
                                                distanceM = r.distanceM,
                                                timeMs = r.timeMs,
                                                savedAt = System.currentTimeMillis()
                                            )
                                            val list = storage.addLoop(saved)
                                            loops.clear()
                                            loops.addAll(list)
                                            errorText = "Pętla zapisana w „Zapisane”"
                                        }
                                    }
                                )
                            } else if (errorText != null || nav.message != null) {
                                BottomPanel {
                                    Text(errorText ?: nav.message ?: "", color = MaterialTheme.colorScheme.error)
                                }
                            }
                        }

                        if (showOptions) {
                            RouteOptionsDialog(
                                avoid = settings.avoid,
                                onChange = { updateSettings(settings.copy(avoid = it)) },
                                onDismiss = { showOptions = false }
                            )
                        }
                        if (showRoundTrip) {
                            RoundTripDialog(
                                loading = roundTripLoading,
                                onPlan = { km, curvy -> planRoundTrip(km, curvy) },
                                onDismiss = { if (!roundTripLoading) showRoundTrip = false }
                            )
                        }
                    }

                    }

                    // Okno stacji: także w czasie jazdy (stację można dodać w każdej chwili)
                    if (showFuel) {
                        FuelDialog(
                            stations = if (nav.navigating) nav.fuel else planFuel,
                            loading = if (nav.navigating) nav.fuelLoading else planFuelLoading,
                            error = if (nav.navigating) nav.fuelError else planFuelError,
                            alongM = if (nav.navigating) nav.progress?.alongM ?: 0.0 else 0.0,
                            onPick = { addFuelStop(it) },
                            onRetry = { findFuel(force = true) },
                            onDismiss = { showFuel = false }
                        )
                    }
                }

                Screen.SEARCH -> SearchScreen(
                    purpose = searchPurpose,
                    near = nav.location ?: map?.cameraPosition?.target?.let { GeoPoint(it.latitude, it.longitude) },
                    home = home,
                    work = work,
                    recentPlaces = recentPlaces,
                    onPick = { place ->
                        when (searchPurpose) {
                            SearchPurpose.DESTINATION -> {
                                rememberPlace(place)
                                showPlace(place)
                            }
                            SearchPurpose.ADD_STOP -> {
                                rememberPlace(place)
                                addStop(place)
                            }
                            SearchPurpose.HOME -> {
                                setHome(place)
                                screen = Screen.MAP
                            }
                            SearchPurpose.WORK -> {
                                setWork(place)
                                screen = Screen.MAP
                            }
                            SearchPurpose.SET_POINT -> {
                                rememberPlace(place)
                                setPointIndex?.let { i ->
                                    if (i in waypoints.indices) waypoints[i] = Waypoint(place.point, place.name)
                                }
                                setPointIndex = null
                                screen = Screen.MAP
                            }
                        }
                    },
                    onAddStop = { place ->
                        rememberPlace(place)
                        addStop(place)
                    },
                    onBack = { screen = Screen.MAP }
                )

                Screen.SAVED -> SavedPlacesScreen(
                    home = home,
                    work = work,
                    favorites = favorites,
                    loops = loops,
                    onOpenLoop = { loadSavedRoute(it) },
                    onRemoveLoop = { r ->
                        val list = storage.removeLoop(r.savedAt)
                        loops.clear()
                        loops.addAll(list)
                    },
                    onOpen = { showPlace(it) },
                    onSetHome = { openSearch(SearchPurpose.HOME) },
                    onSetWork = { openSearch(SearchPurpose.WORK) },
                    onRemoveHome = { home = null; storage.saveHome(null) },
                    onRemoveWork = { work = null; storage.saveWork(null) },
                    onRemoveFavorite = { p ->
                        favorites.remove(p)
                        storage.saveFavorites(favorites.toList())
                    },
                    onBack = { screen = Screen.MAP }
                )

                Screen.RECENT_ROUTES -> RecentRoutesScreen(
                    routes = recentRoutes,
                    onPick = { loadSavedRoute(it) },
                    onClear = { storage.clearRecentRoutes(); recentRoutes.clear() },
                    onBack = { screen = Screen.MAP }
                )

                Screen.RECENT_PLACES -> RecentPlacesScreen(
                    places = recentPlaces,
                    onPick = { showPlace(it) },
                    onClear = { storage.clearRecentPlaces(); recentPlaces.clear() },
                    onBack = { screen = Screen.MAP }
                )

                Screen.LIBRARY -> LibraryScreen(
                    routes = library.toList(),
                    onOpen = { r -> loadSavedRoute(r) },
                    onStart = { r ->
                        screen = Screen.MAP
                        NavSession.startSaved(r)
                    },
                    onDelete = { r ->
                        val list = storage.removeFromLibrary(r.savedAt)
                        library.clear()
                        library.addAll(list)
                    },
                    onBack = { screen = Screen.MAP }
                )

                Screen.RIDES -> RidesScreen(
                    rides = rides,
                    loading = ridesLoading,
                    onOpen = { ride ->
                        openRide = ride
                        screen = Screen.RIDE_DETAIL
                    },
                    onBack = { screen = Screen.MAP }
                )

                Screen.RIDE_DETAIL -> {
                    val ride = openRide
                    if (ride == null) {
                        LaunchedEffect(Unit) { screen = Screen.RIDES }
                    } else {
                        RideDetailScreen(
                            ride = ride,
                            onShowOnMap = {
                                shownRide = simplifyShape(ride.points.map { GeoPoint(it.lat, it.lon) }, 600)
                                screen = Screen.MAP
                            },
                            onExport = {
                                pendingRideExport = ride
                                val stamp = java.text.SimpleDateFormat("yyyy-MM-dd_HH-mm", java.util.Locale.US)
                                    .format(java.util.Date(ride.points.firstOrNull()?.t ?: 0L))
                                rideExportLauncher.launch("MapZ-przejazd-$stamp.gpx")
                            },
                            onShare = {
                                if (!RideShare.share(context, ride)) errorText = "Nie udało się przygotować obrazu przejazdu"
                            },
                            onDelete = {
                                RideStore.delete(context, ride.id)
                                rides = rides.filterNot { it.id == ride.id }
                                openRide = null
                                screen = Screen.RIDES
                            },
                            onBack = { screen = Screen.RIDES }
                        )
                    }
                }

                Screen.OFFLINE -> OfflineMapsScreen(
                    controller = offline,
                    hasRoute = route != null,
                    onDownloadVisible = {
                        map?.projection?.visibleRegion?.latLngBounds?.let { bounds ->
                            val stamp = java.text.SimpleDateFormat("d MMM HH:mm", java.util.Locale.forLanguageTag("pl-PL"))
                                .format(java.util.Date())
                            offline.download("Obszar $stamp", bounds, 14.0, settings.mapStyle)
                        }
                    },
                    onDownloadRoute = {
                        route?.let { r ->
                            if (r.points.size >= 2) {
                                val bounds = LatLngBounds.Builder()
                                    .includes(r.points.map { LatLng(it.lat, it.lon) }).build()
                                offline.download("Trasa: ${waypoints.lastOrNull()?.label ?: ""}", bounds, 14.0, settings.mapStyle)
                            }
                        }
                    },
                    onDownloadNetherlands = {
                        offline.download("Holandia", LatLngBounds.from(53.7, 7.3, 50.7, 3.2), 12.0, settings.mapStyle)
                    },
                    onBack = { screen = Screen.MAP }
                )

                Screen.SETTINGS -> SettingsScreen(
                    settings = settings,
                    voiceOptions = remember(screen) { NavSession.voiceOptions() },
                    onTestVoice = { NavSession.testVoice(it) },
                    onSettingsChange = { updateSettings(it) },
                    onClearRoutes = { storage.clearRecentRoutes(); recentRoutes.clear() },
                    onClearPlaces = { storage.clearRecentPlaces(); recentPlaces.clear() },
                    onBack = { screen = Screen.MAP }
                )
            }
        }
    }
}

// =====================================================================
// Warstwy na mapie
// =====================================================================

private fun lineData(r: RouteResult?): FeatureCollection =
    if (r == null) FeatureCollection.fromFeatures(emptyList<Feature>())
    else FeatureCollection.fromFeature(
        Feature.fromGeometry(LineString.fromLngLats(r.points.map { Point.fromLngLat(it.lon, it.lat) }))
    )

private fun addAppLayers(style: Style) {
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
    // Wybrana trasa: pomarańczowa z ciemną obwódką
    style.addSource(GeoJsonSource(ROUTE_SOURCE))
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
            PropertyFactory.iconAllowOverlap(true),
            PropertyFactory.iconIgnorePlacement(true),
            PropertyFactory.iconRotationAlignment(Property.ICON_ROTATION_ALIGNMENT_MAP),
            PropertyFactory.iconPitchAlignment(Property.ICON_PITCH_ALIGNMENT_MAP)
        )
    )
}

@Composable
private fun DrawerItem(label: String, icon: ImageVector, onClick: () -> Unit) {
    NavigationDrawerItem(
        label = { Text(label) },
        icon = { Icon(icon, contentDescription = null) },
        selected = false,
        onClick = onClick,
        modifier = Modifier.padding(horizontal = 12.dp)
    )
}

private fun isLocationGranted(context: Context): Boolean =
    ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED


/** Krótki opis utrudnień na trasie, np. "🚗 2 utrudnienia · +6 min korków · ⛔ zamknięta droga". */
private fun trafficNote(list: List<TrafficIncident>): String? {
    if (list.isEmpty()) return null
    val delayMin = list.sumOf { it.delaySec } / 60
    val parts = mutableListOf("🚗 ${list.size} " + if (list.size == 1) "utrudnienie" else "utrudnienia")
    if (delayMin >= 1) parts.add("+$delayMin min korków")
    if (list.any { it.closure }) parts.add("⛔ zamknięta droga na trasie")
    if (list.any { it.category == 1 }) parts.add("💥 wypadek")
    return parts.joinToString(" · ")
}


/** Ile metrów drogi przed pojazdem ma być widoczne. null = miasto (bez wymogu). */
/** Pamięć progu 1 km z histerezą: zoom nie przełącza się w kółko przy samej granicy. */
object ZoomHysteresis {
    var longSegment = false
}

fun visibleAheadTargetM(limitKmh: Int?, speedKmh: Int?, distToNextM: Double?): Double? {
    val ref = limitKmh ?: speedKmh ?: 0
    distToNextM?.let { d ->
        if (ZoomHysteresis.longSegment && d < 900.0) ZoomHysteresis.longSegment = false
        else if (!ZoomHysteresis.longSegment && d > 1100.0) ZoomHysteresis.longSegment = true
    }
    val longSegment = ZoomHysteresis.longSegment
    return when {
        ref >= 100 -> 3000.0                               // autostrada
        ref > 60 -> if (ref >= 70 && longSegment) 2000.0   // długi odcinek: 2 km
                    else 1500.0                            // powyżej 60 km/h, krótki odcinek: 1,5 km
        else -> null                                       // miasto: bez zmiany
    }
}

/**
 * Zoom, przy którym [aheadPx] pikseli fizycznych ekranu obejmuje [distanceM] metrów drogi.
 * Mapa MapLibre używa kafelków 512 px: na poziomie zoom metr·px = 78271,52·cos(szer.)/2^zoom / gęstość.
 */
fun zoomToShowAhead(latDeg: Double, aheadPx: Double, density: Double, distanceM: Double): Double {
    val ratio = 78271.52 * Math.cos(Math.toRadians(latDeg)) * aheadPx.coerceAtLeast(1.0) / (distanceM * density)
    return Math.log(ratio) / Math.log(2.0)
}

/**
 * Zoom nawigacji zbliżony do Map Google: zależy od prędkości (w mieście bliżej, na szybkich drogach dalej),
 * na autostradzie dodatkowo oddalony, a przed skrętem lub zjazdem płynnie się zbliża (od 600 m do 150 m).
 */
fun googleStyleZoom(speedKmh: Int?, limitKmh: Int?, distToNextM: Double, distToCurveM: Double): Double {
    val v = (speedKmh ?: 0).toDouble()
    val cruise = when {
        v < 10 -> 16.8
        v < 30 -> 16.5
        v < 50 -> 16.1
        v < 70 -> 15.6
        v < 90 -> 15.1
        v < 110 -> 14.5
        else -> 14.0
    }
    val roadAdj = if ((limitKmh ?: 0) >= 100) -0.5 else 0.0
    val base = cruise + roadAdj
    val nearest = minOf(distToNextM, distToCurveM)
    val t = ((600.0 - nearest) / 450.0).coerceIn(0.0, 1.0)   // 0 przy 600 m, 1 przy 150 m
    return base + t * (17.4 - base)
}

/** Szerokość linii trasy rosnąca z przybliżeniem (jak w Mapach Google). */
fun routeWidth(base: Float): Expression = Expression.interpolate(
    Expression.exponential(1.5f), Expression.zoom(),
    Expression.stop(10, base * 0.4f),
    Expression.stop(16, base),
    Expression.stop(19, base * 1.8f)
)

/**
 * Punkt na najbliższej widocznej drodze w miejscu stuknięcia (bez ścieżek, dojazdów i parkingów).
 * Dzięki temu punkt trasy leży dokładnie na drodze, w którą celowałeś, a nie na sąsiedniej uliczce.
 */
private fun snapToVisibleRoad(m: MapLibreMap, tap: LatLng, radiusPx: Float): GeoPoint? {
    return try {
        val proj = m.projection
        val sp = proj.toScreenLocation(tap)
        val features = m.queryRenderedFeatures(RectF(sp.x - radiusPx, sp.y - radiusPx, sp.x + radiusPx, sp.y + radiusPx))
        val skip = setOf("path", "footway", "cycleway", "service", "track", "pedestrian", "steps", "bridleway", "rail", "transit")
        var bestD = Float.MAX_VALUE
        var bestX = 0f
        var bestY = 0f
        for (f in features) {
            if (f.hasProperty("class") && f.getStringProperty("class") in skip) continue
            val lines: List<List<Point>> = when (val g = f.geometry()) {
                is LineString -> listOf(g.coordinates())
                is org.maplibre.geojson.MultiLineString -> g.coordinates()
                else -> continue
            }
            for (line in lines) {
                for (k in 0 until line.size - 1) {
                    val a = proj.toScreenLocation(LatLng(line[k].latitude(), line[k].longitude()))
                    val b = proj.toScreenLocation(LatLng(line[k + 1].latitude(), line[k + 1].longitude()))
                    val dx = b.x - a.x
                    val dy = b.y - a.y
                    val len2 = dx * dx + dy * dy
                    val t = if (len2 == 0f) 0f else (((sp.x - a.x) * dx + (sp.y - a.y) * dy) / len2).coerceIn(0f, 1f)
                    val cx = a.x + t * dx
                    val cy = a.y + t * dy
                    val d = (cx - sp.x) * (cx - sp.x) + (cy - sp.y) * (cy - sp.y)
                    if (d < bestD) { bestD = d; bestX = cx; bestY = cy }
                }
            }
        }
        if (bestD == Float.MAX_VALUE) null
        else proj.fromScreenLocation(android.graphics.PointF(bestX, bestY)).let { GeoPoint(it.latitude, it.longitude) }
    } catch (e: Exception) {
        null
    }
}
