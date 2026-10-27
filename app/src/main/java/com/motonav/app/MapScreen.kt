package com.motonav.app

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.RectF
import android.location.Location
import android.media.AudioManager
import android.media.ToneGenerator
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Build
import android.os.Looper
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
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
private const val ME_ARROW_LAYER = "me-arrow"
private const val FUEL_SOURCE = "fuel-src"
private const val PROFILES = "kreta,bardzo,auto"

private const val OFF_ROUTE_M = 50.0          // dalej niż tyle od trasy = zjechałeś z trasy
private const val REROUTE_PAUSE_MS = 15_000L  // minimalny odstęp między przeliczeniami
private const val SIM_SPEED_MS = 16.7         // prędkość symulacji: ok. 60 km/h

/** Ekrany aplikacji. Mapa jest zawsze pod spodem, pozostałe ekrany ją przykrywają. */
private enum class Screen { MAP, SEARCH, SAVED, RECENT_ROUTES, RECENT_PLACES, SETTINGS, OFFLINE }

@SuppressLint("MissingPermission")
@Composable
fun MapScreen(mapView: MapView) {
    val context = LocalContext.current
    val view = LocalView.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val storage = remember { AppStorage(context) }

    // --- Ustawienia i zapisane dane ---
    var settings by remember { mutableStateOf(storage.loadSettings()) }
    var home by remember { mutableStateOf(storage.loadHome()) }
    var work by remember { mutableStateOf(storage.loadWork()) }
    val favorites = remember { mutableStateListOf<Place>().apply { addAll(storage.loadFavorites()) } }
    val recentPlaces = remember { mutableStateListOf<Place>().apply { addAll(storage.loadRecentPlaces()) } }
    val recentRoutes = remember { mutableStateListOf<SavedRoute>().apply { addAll(storage.loadRecentRoutes()) } }

    // --- Ekrany i menu ---
    var screen by remember { mutableStateOf(Screen.MAP) }
    var searchPurpose by remember { mutableStateOf(SearchPurpose.DESTINATION) }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    var showOptions by remember { mutableStateOf(false) }
    var showRoundTrip by remember { mutableStateOf(false) }
    var showFuel by remember { mutableStateOf(false) }

    // --- Dodatki: stacje paliw, pogoda, pętle ---
    var fuelStations by remember { mutableStateOf<List<FuelStation>>(emptyList()) }
    var fuelLoading by remember { mutableStateOf(false) }
    var weather by remember { mutableStateOf<List<WeatherPoint>>(emptyList()) }
    var roundTripLoading by remember { mutableStateOf(false) }

    // --- Mapy offline i Android Auto ---
    val offline = remember { OfflineMapsController(context) }
    var carPlanning by remember { mutableStateOf(false) }
    var carMessage by remember { mutableStateOf<String?>(null) }
    var lastSpeedWarnMs by remember { mutableStateOf(0L) }
    var overLimitCount by remember { mutableStateOf(0) }

    // --- Wybrane miejsce (karta miejsca) ---
    var selectedPlace by remember { mutableStateOf<Place?>(null) }

    // --- Planowanie trasy ---
    val waypoints = remember { mutableStateListOf<Waypoint>() }
    var profile by remember { mutableStateOf(settings.defaultProfile) }
    var routes by remember { mutableStateOf<Map<String, RouteResult>>(emptyMap()) }
    var loading by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }
    var pendingStart by remember { mutableStateOf(false) }
    val route = routes[profile]

    // --- Mapa ---
    var map by remember { mutableStateOf<MapLibreMap?>(null) }
    var mapStyle by remember { mutableStateOf<Style?>(null) }
    var hourNow by remember { mutableStateOf(Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) }

    // --- Pozycja GPS ---
    var hasLocationPermission by remember { mutableStateOf(isLocationGranted(context)) }
    var myLocation by remember { mutableStateOf<GeoPoint?>(null) }
    var myBearing by remember { mutableStateOf(0.0) }
    var speedKmh by remember { mutableStateOf<Int?>(null) }

    // --- Nawigacja ---
    var navigating by remember { mutableStateOf(false) }
    var navRoute by remember { mutableStateOf<RouteResult?>(null) }
    var engine by remember { mutableStateOf<NavigationEngine?>(null) }
    var planner by remember { mutableStateOf(AnnouncementPlanner()) }
    var progress by remember { mutableStateOf<NavProgress?>(null) }
    val remainingWaypoints = remember { mutableStateListOf<GeoPoint>() }
    var offRouteCount by remember { mutableStateOf(0) }
    var rerouting by remember { mutableStateOf(false) }
    var lastRerouteMs by remember { mutableStateOf(0L) }
    var arrived by remember { mutableStateOf(false) }
    var following by remember { mutableStateOf(true) }

    // --- Głos ---
    val voice = remember { VoiceGuide(context) }
    DisposableEffect(Unit) {
        onDispose { voice.shutdown() }
    }
    fun say(text: String) {
        if (settings.voiceOn) voice.speak(text)
    }

    /** Wysyła aktualny stan nawigacji do Android Auto (ekran w samochodzie). */
    fun publishCar() {
        CarBridge.publish(
            CarNavState(
                navigating = navigating,
                arrived = arrived,
                progress = progress,
                routePoints = navRoute?.points ?: emptyList(),
                location = myLocation,
                bearing = myBearing,
                destinationName = waypoints.lastOrNull()?.label ?: "",
                rerouting = rerouting,
                planning = carPlanning,
                message = carMessage
            )
        )
    }

    // Ekran nie gaśnie w czasie nawigacji
    DisposableEffect(navigating) {
        view.keepScreenOn = navigating
        onDispose { view.keepScreenOn = false }
    }

    // Prośba o dostęp do lokalizacji przy pierwszym uruchomieniu
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        hasLocationPermission = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                result[Manifest.permission.ACCESS_COARSE_LOCATION] == true || isLocationGranted(context)
    }

    LaunchedEffect(Unit) {
        // Pytamy, jeśli brakuje lokalizacji ALBO (Android 13+) zgody na powiadomienia
        val needsNotifications = Build.VERSION.SDK_INT >= 33 &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED
        if (!hasLocationPermission || needsNotifications) {
            permissionLauncher.launch(
                buildList {
                    add(Manifest.permission.ACCESS_FINE_LOCATION)
                    add(Manifest.permission.ACCESS_COARSE_LOCATION)
                    // Powiadomienie "MotoNav prowadzi do celu" (Android 13 i nowsze)
                    if (Build.VERSION.SDK_INT >= 33) add(Manifest.permission.POST_NOTIFICATIONS)
                }.toTypedArray()
            )
        }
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

    /** Pokazuje kartę miejsca (jak po wyszukaniu w Mapach Google). */
    fun showPlace(place: Place) {
        selectedPlace = place
        screen = Screen.MAP
        moveCameraTo(place.point, 15.0)
    }

    /** Trasa z Twojej pozycji (jeśli jest) do miejsca. */
    fun directionsTo(place: Place) {
        waypoints.clear()
        myLocation?.let { waypoints.add(Waypoint(it, MY_POSITION_LABEL)) }
        waypoints.add(Waypoint(place.point, place.name))
        selectedPlace = null
        screen = Screen.MAP
    }

    /** Dodaje przystanek przed celem (albo na koniec, jeśli trasa ma jeden punkt). */
    fun addStop(place: Place) {
        val wp = Waypoint(place.point, place.name)
        if (waypoints.size >= 2) waypoints.add(waypoints.lastIndex, wp) else waypoints.add(wp)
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
        waypoints.clear()
        r.waypoints.forEachIndexed { i, w ->
            val loc = myLocation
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
        val reversed = waypoints.reversed()
        waypoints.clear()
        waypoints.addAll(reversed)
    }

    fun exitDirections() {
        waypoints.clear()
        routes = emptyMap()
        errorText = null
        pendingStart = false
    }

    fun fitToRoute(r: RouteResult) {
        val m = map ?: return
        if (r.points.size < 2) return
        val bounds = LatLngBounds.Builder().includes(r.points.map { LatLng(it.lat, it.lon) }).build()
        val side = with(density) { 40.dp.roundToPx() }
        val top = with(density) { 230.dp.roundToPx() }
        val bottom = with(density) { 230.dp.roundToPx() }
        m.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds, side, top, side, bottom), 800)
    }

    // --- Eksport trasy do pliku GPX (zapis w telefonie, np. w Pobranych) ---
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

    // --- Import trasy z pliku GPX (z Calimoto, Kurvigera, Garmina…) ---
    val gpxImportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                val text = context.contentResolver.openInputStream(uri)?.use {
                    it.readBytes().toString(Charsets.UTF_8)
                } ?: ""
                val imported = Gpx.import(text)
                if (imported.size >= 2) {
                    selectedPlace = null
                    waypoints.clear()
                    waypoints.addAll(imported)
                    screen = Screen.MAP
                } else {
                    errorText = "W pliku GPX nie znaleziono trasy"
                }
            } catch (e: Exception) {
                errorText = "Nie udało się wczytać pliku GPX"
            }
        }
    }

    fun exportGpx() {
        val safe = (waypoints.lastOrNull()?.label ?: "trasa").replace(Regex("[^A-Za-z0-9ąćęłńóśźżĄĆĘŁŃÓŚŹŻ_ -]"), "")
        gpxExportLauncher.launch("MotoNav-$safe.gpx")
    }

    fun importGpx() {
        gpxImportLauncher.launch(arrayOf("*/*"))
    }

    /** Pętla: wycieczka z powrotem do startu o wybranej długości (jak "Rundtour" w Calimoto). */
    fun planRoundTrip(distanceKm: Int, curvy: String) {
        val start = myLocation ?: map?.cameraPosition?.target?.let { GeoPoint(it.latitude, it.longitude) } ?: return
        roundTripLoading = true
        errorText = null
        val avoid = settings.avoid
        scope.launch {
            try {
                val seed = System.currentTimeMillis() % 100_000
                val loop = withContext(Dispatchers.IO) {
                    RouteApi.roundTrip(start, distanceKm * 1000, seed, curvy, avoid)
                }
                // Zamieniamy pętlę na kilka punktów pośrednich: dzięki temu działa przeliczanie
                // trasy po zjechaniu, a nawigacja prowadzi dalej po pętli
                val eng = NavigationEngine(loop)
                val vias = listOf(0.2, 0.4, 0.6, 0.8).map { f ->
                    eng.pointAlong(eng.totalM * f)
                }
                selectedPlace = null
                waypoints.clear()
                waypoints.add(Waypoint(start, if (myLocation != null) MY_POSITION_LABEL else "Start pętli"))
                vias.forEachIndexed { i, v -> waypoints.add(Waypoint(v, "Pętla ${i + 1}")) }
                waypoints.add(Waypoint(start, "Meta (start pętli)"))
                profile = curvy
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

    /** Stacje paliw wzdłuż wybranej trasy. */
    fun findFuel() {
        val r = route ?: return
        showFuel = true
        if (fuelStations.isNotEmpty() || fuelLoading) return
        fuelLoading = true
        scope.launch {
            try {
                fuelStations = withContext(Dispatchers.IO) { FuelSearch.alongRoute(r) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                errorText = e.message ?: "Nie udało się znaleźć stacji"
            } finally {
                fuelLoading = false
            }
        }
    }

    fun addFuelStop(st: FuelStation) {
        val wp = Waypoint(st.point, "⛽ " + st.name)
        // Wstawiamy stację w odpowiednie miejsce trasy (przed punktem, do którego jest jej bliżej)
        val r = route
        if (r != null && waypoints.size >= 2) {
            val eng = NavigationEngine(r)
            val wpAlong = waypoints.map { eng.totalM - eng.update(it.point).remainingM }
            val idx = wpAlong.indexOfFirst { it > st.distanceFromStartM }.let { if (it <= 0) waypoints.lastIndex else it }
            waypoints.add(idx, wp)
        } else {
            waypoints.add(wp)
        }
        showFuel = false
    }

    // Przeliczenie trasy po zjechaniu z niej
    fun reroute(from: GeoPoint) {
        if (rerouting || remainingWaypoints.isEmpty()) return
        rerouting = true
        val points = listOf(from) + remainingWaypoints.toList()
        val currentProfile = profile
        val avoid = settings.avoid
        scope.launch {
            try {
                val r = withContext(Dispatchers.IO) { RouteApi.route(points, currentProfile, avoid) }
                navRoute = r
                engine = NavigationEngine(r)
                planner = AnnouncementPlanner()
                errorText = null
                say("Nowa trasa")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                errorText = e.message ?: "Nie udało się przeliczyć trasy"
            } finally {
                offRouteCount = 0
                rerouting = false
                publishCar()
            }
        }
    }

    // Wywoływane przy każdej nowej pozycji (prawdziwej z GPS albo z symulacji)
    fun handleLocation(p: GeoPoint, bearing: Double?, speed: Int?) {
        myLocation = p
        if (bearing != null) myBearing = bearing
        speedKmh = speed
        if (!navigating || arrived) return
        val eng = engine ?: return

        val pr = eng.update(p)
        progress = pr

        val nextWaypoint = remainingWaypoints.firstOrNull()
        if (nextWaypoint != null && remainingWaypoints.size > 1 && Geo.distance(p, nextWaypoint) < 60) {
            remainingWaypoints.removeAt(0)
        }

        if (pr.arrived) {
            arrived = true
            say("Jesteś u celu")
            return
        }

        planner.check(pr)?.let { say(it) }

        // Ostrzeżenie o przekroczeniu prędkości: krótki sygnał (najwyżej co 20 s)
        val limit = pr.speedLimitKmh
        overLimitCount = if (limit != null && speed != null && speed > limit + 5) overLimitCount + 1 else 0
        val nowMs = System.currentTimeMillis()
        if (overLimitCount >= 3 && nowMs - lastSpeedWarnMs > 20_000 && settings.voiceOn) {
            lastSpeedWarnMs = nowMs
            try {
                ToneGenerator(AudioManager.STREAM_NOTIFICATION, 80).startTone(ToneGenerator.TONE_PROP_BEEP2, 400)
            } catch (e: Exception) { }
        }

        offRouteCount = if (pr.distanceToRouteM > OFF_ROUTE_M) offRouteCount + 1 else 0
        val now = System.currentTimeMillis()
        if (offRouteCount >= 3 && now - lastRerouteMs > REROUTE_PAUSE_MS) {
            lastRerouteMs = now
            reroute(p)
        }
    }

    fun onNewLocation(p: GeoPoint, bearing: Double?, speed: Int?) {
        handleLocation(p, bearing, speed)
        publishCar()
    }

    fun startNavigation(given: RouteResult? = null) {
        val r = given ?: route ?: return
        val loc = myLocation
        if (!settings.simulate && loc == null) {
            errorText = "Czekam na sygnał GPS… Wyjdź na zewnątrz albo włącz tryb testowy w ustawieniach."
            return
        }
        if (waypoints.size >= 2) {
            val saved = SavedRoute(
                name = "${waypoints.first().label} → ${waypoints.last().label}",
                waypoints = waypoints.toList(),
                profile = profile,
                distanceM = r.distanceM,
                timeMs = r.timeMs,
                savedAt = System.currentTimeMillis()
            )
            val list = storage.addRecentRoute(saved)
            recentRoutes.clear()
            recentRoutes.addAll(list)
        }

        navRoute = r
        engine = NavigationEngine(r)
        planner = AnnouncementPlanner()
        progress = null
        remainingWaypoints.clear()
        val farFromStart = !settings.simulate && loc != null && waypoints.isNotEmpty() &&
                Geo.distance(loc, waypoints.first().point) > 150
        val points = waypoints.map { it.point }
        remainingWaypoints.addAll(if (farFromStart) points else points.drop(1))
        offRouteCount = 0
        lastRerouteMs = 0L
        arrived = false
        errorText = null
        following = true
        selectedPlace = null
        navigating = true
        say("Nawigacja rozpoczęta")
        // Usługa w tle: nawigacja działa przy zgaszonym ekranie i w Android Auto
        NavForegroundService.start(context)
        publishCar()
    }

    fun stopNavigation() {
        NavForegroundService.stop(context)
        navigating = false
        arrived = false
        progress = null
        navRoute = null
        engine = null
        following = true
        publishCar()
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
        val loc = myLocation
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

    // Przycisk "wstecz" w telefonie: menu → ekran → karta miejsca → podgląd trasy
    BackHandler(enabled = drawerState.isOpen) { scope.launch { drawerState.close() } }
    BackHandler(enabled = !drawerState.isOpen && screen != Screen.MAP) { screen = Screen.MAP }
    BackHandler(enabled = screen == Screen.MAP && !navigating && selectedPlace != null) { selectedPlace = null }
    BackHandler(enabled = screen == Screen.MAP && !navigating && selectedPlace == null && waypoints.isNotEmpty()) {
        exitDirections()
    }

    // =================================================================
    // GPS i symulacja
    // =================================================================

    DisposableEffect(hasLocationPermission) {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val listener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                if (settings.simulate && navigating) return // w symulacji ignorujemy prawdziwy GPS
                val b = if (location.hasBearing() && location.speed > 2f) location.bearing.toDouble() else null
                val s = if (location.hasSpeed()) (location.speed * 3.6f).toInt() else null
                onNewLocation(GeoPoint(location.latitude, location.longitude), b, s)
            }

            override fun onProviderEnabled(provider: String) {}
            override fun onProviderDisabled(provider: String) {}

            @Deprecated("Wymagane tylko na starszych Androidach")
            override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
        }
        if (hasLocationPermission) {
            try {
                val last = lm.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                    ?: lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                if (last != null) myLocation = GeoPoint(last.latitude, last.longitude)
                lm.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1000L, 0f, listener, Looper.getMainLooper())
            } catch (e: Exception) {
                errorText = "GPS niedostępny: ${e.message}"
            }
        }
        onDispose { lm.removeUpdates(listener) }
    }

    // Polecenia z Android Auto (np. "Zakończ" na ekranie w samochodzie)
    LaunchedEffect(Unit) {
        // Wyznacza trasę i rusza od razu (działa też przy zablokowanym telefonie)
        suspend fun startFromCar(points: List<Waypoint>, prof: String) {
            if (navigating) stopNavigation()
            carPlanning = true
            carMessage = null
            publishCar()
            try {
                val r = withContext(Dispatchers.IO) {
                    RouteApi.route(points.map { it.point }, prof, settings.avoid)
                }
                selectedPlace = null
                waypoints.clear()
                waypoints.addAll(points)
                profile = prof
                routes = mapOf(prof to r)
                carPlanning = false
                startNavigation(r)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                carPlanning = false
                carMessage = e.message ?: "Nie udało się wyznaczyć trasy"
                publishCar()
            }
        }

        CarBridge.commands.collect { command ->
            val here = myLocation ?: CarBridge.state.value.location
            when (command) {
                is CarCommand.StopNavigation -> if (navigating) stopNavigation()

                is CarCommand.NavigateTo -> {
                    if (here == null) {
                        carMessage = "Brak sygnału GPS"
                        publishCar()
                    } else {
                        startFromCar(
                            listOf(
                                Waypoint(here, MY_POSITION_LABEL),
                                Waypoint(command.place.point, command.place.name)
                            ),
                            settings.defaultProfile
                        )
                    }
                }

                is CarCommand.StartSavedRoute -> {
                    val pts = command.route.waypoints.mapIndexed { i, w ->
                        if (i == 0 && w.label == MY_POSITION_LABEL && here != null) Waypoint(here, MY_POSITION_LABEL) else w
                    }
                    startFromCar(pts, command.route.profile)
                }
            }
        }
    }

    LaunchedEffect(navigating, settings.simulate, engine) {
        val eng = engine
        if (!navigating || !settings.simulate || eng == null) return@LaunchedEffect
        var d = 0.0
        while (isActive && navigating && !arrived) {
            onNewLocation(eng.pointAlong(d), eng.bearingAlong(d), (SIM_SPEED_MS * 3.6).toInt())
            d += SIM_SPEED_MS
            delay(1000)
        }
    }

    // =================================================================
    // Mapa
    // =================================================================

    LaunchedEffect(Unit) {
        mapView.getMapAsync { m ->
            m.uiSettings.isCompassEnabled = true
            m.uiSettings.setCompassMargins(0, with(density) { 150.dp.roundToPx() }, with(density) { 16.dp.roundToPx() }, 0)
            m.cameraPosition = CameraPosition.Builder()
                .target(LatLng(52.15, 5.3)) // środek Holandii
                .zoom(7.5)
                .build()

            // Przytrzymanie palca: pinezka z adresem
            m.addOnMapLongClickListener { point ->
                if (navigating) {
                    false
                } else {
                    dropPin(GeoPoint(point.latitude, point.longitude))
                    true
                }
            }

            // Stuknięcie: wybór szarej trasy alternatywnej albo zamknięcie karty miejsca
            m.addOnMapClickListener { point ->
                if (navigating) return@addOnMapClickListener false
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
                if (navigating && reason == MapLibreMap.OnCameraMoveStartedListener.REASON_API_GESTURE) {
                    following = false
                }
            }
            map = m
        }
    }

    // Styl mapy (także "auto": ciemna od 20:00 do 7:00)
    val effectiveStyle = if (settings.mapStyle == "auto") {
        if (hourNow in 7..19) "liberty" else "dark"
    } else settings.mapStyle

    LaunchedEffect(map, effectiveStyle) {
        val m = map ?: return@LaunchedEffect
        mapStyle = null
        m.setStyle(Style.Builder().fromUri(styleUrl(effectiveStyle))) { style ->
            addAppLayers(style)
            mapStyle = style
        }
    }

    // Liczenie tras: kręta i najszybsza naraz (jak trasy alternatywne w Mapach Google)
    LaunchedEffect(waypoints.toList(), settings.avoid) {
        if (navigating) return@LaunchedEffect
        errorText = null
        fuelStations = emptyList()
        weather = emptyList()
        if (waypoints.size < 2) {
            routes = emptyMap()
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

    // Pogoda na trasie (start, połowa, cel) po wyznaczeniu trasy
    LaunchedEffect(route) {
        val r = route ?: return@LaunchedEffect
        if (navigating) return@LaunchedEffect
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
        if (waypoints.size != 1 || navigating) return@LaunchedEffect
        moveCameraTo(waypoints.first().point, 12.0)
    }

    // Rysowanie: wybrana trasa, alternatywa, punkty, pinezka
    val shownRoute = if (navigating) navRoute else route
    val altRoutes = if (navigating) emptyMap() else routes.filterKeys { it != profile }
    LaunchedEffect(mapStyle, shownRoute, altRoutes, waypoints.toList(), selectedPlace, fuelStations, showFuel) {
        val style = mapStyle ?: return@LaunchedEffect
        style.getSourceAs<GeoJsonSource>(WAYPOINT_SOURCE)?.setGeoJson(
            FeatureCollection.fromFeatures(
                waypoints.map { Feature.fromGeometry(Point.fromLngLat(it.point.lon, it.point.lat)) }
            )
        )
        style.getSourceAs<GeoJsonSource>(ROUTE_SOURCE)?.setGeoJson(lineData(shownRoute))
        style.getSourceAs<GeoJsonSource>(ALT_SOURCE)?.setGeoJson(
            FeatureCollection.fromFeatures(altRoutes.mapNotNull { (prof, r) ->
                if (r.points.size < 2) null
                else Feature.fromGeometry(
                    LineString.fromLngLats(r.points.map { Point.fromLngLat(it.lon, it.lat) })
                ).also { it.addStringProperty("profile", prof) }
            })
        )
        style.getSourceAs<GeoJsonSource>(FUEL_SOURCE)?.setGeoJson(
            FeatureCollection.fromFeatures(
                if (navigating) emptyList()
                else fuelStations.map { Feature.fromGeometry(Point.fromLngLat(it.point.lon, it.point.lat)) }
            )
        )
        val pin = selectedPlace
        style.getSourceAs<GeoJsonSource>(PIN_SOURCE)?.setGeoJson(
            if (pin == null) FeatureCollection.fromFeatures(emptyList<Feature>())
            else FeatureCollection.fromFeature(Feature.fromGeometry(Point.fromLngLat(pin.point.lon, pin.point.lat)))
        )
    }

    // Rysowanie mojej pozycji
    LaunchedEffect(mapStyle, myLocation, myBearing) {
        val style = mapStyle ?: return@LaunchedEffect
        val loc = myLocation
        style.getSourceAs<GeoJsonSource>(ME_SOURCE)?.setGeoJson(
            if (loc == null) FeatureCollection.fromFeatures(emptyList<Feature>())
            else FeatureCollection.fromFeature(Feature.fromGeometry(Point.fromLngLat(loc.lon, loc.lat)))
        )
        style.getLayer(ME_ARROW_LAYER)?.setProperties(PropertyFactory.iconRotate(myBearing.toFloat()))
    }

    // Kamera jedzie za Tobą w czasie nawigacji
    LaunchedEffect(map, myLocation, navigating, following) {
        val m = map ?: return@LaunchedEffect
        val loc = myLocation ?: return@LaunchedEffect
        if (!navigating || !following) return@LaunchedEffect
        val topPadding = mapView.height * 0.45

        // Inteligentny zoom jak w Mapach Google:
        // blisko skrzyżowania przybliżamy, na prostych i przy większej prędkości oddalamy
        val toNext = progress?.distanceToNextM ?: Double.MAX_VALUE
        val speed = speedKmh ?: 0
        val cruiseZoom = when {
            speed >= 100 -> 14.8
            speed >= 75 -> 15.3
            speed >= 45 -> 15.9
            else -> 16.4
        }
        val zoom = when {
            toNext < 120 -> 17.6
            toNext < 300 -> 17.0
            toNext < 600 -> maxOf(cruiseZoom, 16.3)
            else -> cruiseZoom
        }
        val tilt = if (toNext < 300) 55.0 else 45.0

        m.animateCamera(
            CameraUpdateFactory.newCameraPosition(
                CameraPosition.Builder()
                    .target(LatLng(loc.lat, loc.lon))
                    .zoom(zoom).tilt(tilt).bearing(myBearing)
                    .padding(0.0, topPadding, 0.0, 0.0)
                    .build()
            ),
            950
        )
    }

    // =================================================================
    // Interfejs
    // =================================================================

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = drawerState.isOpen, // nie przeszkadza w przesuwaniu mapy
        drawerContent = {
            ModalDrawerSheet(drawerContainerColor = MaterialTheme.colorScheme.surface) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text("MotoNav", style = MaterialTheme.typography.headlineMedium,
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
                DrawerItem("Szukaj miejsca", Icons.Filled.Search) { menu { openSearch(SearchPurpose.DESTINATION) } }
                DrawerItem("Zapisane", Icons.Filled.Star) { menu { screen = Screen.SAVED } }
                DrawerItem("Ostatnie trasy", Icons.Filled.Place) { menu { screen = Screen.RECENT_ROUTES } }
                DrawerItem("Historia wyszukiwania", Icons.Filled.DateRange) { menu { screen = Screen.RECENT_PLACES } }
                DrawerItem("Zaplanuj pętlę", Icons.Filled.Refresh) { menu { showRoundTrip = true } }
                DrawerItem("Importuj trasę GPX", Icons.Filled.Add) { menu { importGpx() } }
                DrawerItem("Mapy offline", Icons.Filled.LocationOn) { menu { screen = Screen.OFFLINE } }
                DrawerItem("Ustawienia", Icons.Filled.Settings) { menu { screen = Screen.SETTINGS } }
            }
        }
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AndroidView(factory = { mapView }, modifier = Modifier.fillMaxSize())

            when (screen) {
                Screen.MAP -> {
                    if (navigating) {
                        NavigationOverlay(
                            progress = progress,
                            arrived = arrived,
                            rerouting = rerouting,
                            simulate = settings.simulate,
                            errorText = errorText,
                            muted = !settings.voiceOn,
                            following = following,
                            speedKmh = speedKmh,
                            onMute = { updateSettings(settings.copy(voiceOn = !settings.voiceOn)) },
                            onOverview = {
                                following = false
                                navRoute?.let { fitToRoute(it) }
                            },
                            onRecenter = { following = true },
                            onStop = { stopNavigation() }
                        )
                    } else {
                        // ---------- Góra ----------
                        Box(modifier = Modifier.align(Alignment.TopCenter)) {
                            if (waypoints.isEmpty()) {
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
                                    onImportGpx = { importGpx() }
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
                                    onRemove = { i -> if (i in waypoints.indices) waypoints.removeAt(i) },
                                    onProfile = { profile = it },
                                    onOptions = { showOptions = true }
                                )
                            }
                        }

                        // ---------- Dół ----------
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .navigationBarsPadding()
                                .padding(start = 8.dp, end = 8.dp, bottom = 8.dp),
                            horizontalAlignment = Alignment.End
                        ) {
                            Column(
                                modifier = Modifier.padding(end = 8.dp, bottom = 12.dp),
                                horizontalAlignment = Alignment.End
                            ) {
                                MapRoundButton(onClick = { centerOnMe() }) {
                                    Icon(Icons.Filled.LocationOn, contentDescription = "Moja pozycja",
                                        tint = MaterialTheme.colorScheme.primary)
                                }
                                if (waypoints.isEmpty() && selectedPlace == null) {
                                    Spacer(Modifier.height(12.dp))
                                    // Przycisk "Trasa" jak w Mapach Google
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
                            if (place != null) {
                                PlaceCard(
                                    place = place,
                                    distanceFromMeM = myLocation?.let { Geo.distance(it, place.point) },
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
                                    route = route,
                                    profile = profile,
                                    loading = loading,
                                    errorText = errorText,
                                    simulate = settings.simulate,
                                    avoid = settings.avoid,
                                    weather = weather,
                                    fuelLoading = fuelLoading,
                                    onFuel = { findFuel() },
                                    onExportGpx = { exportGpx() },
                                    onStart = { startNavigation() }
                                )
                            } else if (errorText != null) {
                                BottomPanel {
                                    Text(errorText ?: "", color = MaterialTheme.colorScheme.error)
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
                        if (showFuel) {
                            FuelDialog(
                                stations = fuelStations,
                                loading = fuelLoading,
                                onPick = { addFuelStop(it) },
                                onDismiss = { showFuel = false }
                            )
                        }
                    }
                }

                Screen.SEARCH -> SearchScreen(
                    purpose = searchPurpose,
                    near = myLocation ?: map?.cameraPosition?.target?.let { GeoPoint(it.latitude, it.longitude) },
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
    style.addImage("me-puck", ManeuverIcons.puck(96))
    style.addLayer(
        SymbolLayer(ME_ARROW_LAYER, ME_SOURCE).withProperties(
            PropertyFactory.iconImage("me-puck"),
            PropertyFactory.iconSize(0.5f),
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
