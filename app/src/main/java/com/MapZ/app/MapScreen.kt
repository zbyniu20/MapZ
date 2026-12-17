package com.MapZ.app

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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.statusBars
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.FastOutSlowInEasing
import org.maplibre.android.style.expressions.Expression
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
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
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.flow.collectLatest
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.remember
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.foundation.background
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
// Warstwy i funkcje pomocnicze przeniesione do MapLayers.kt i MapMath.kt
import com.MapZ.app.MapLayers.styleUrl
import com.MapZ.app.MapLayers.ROUTE_SOURCE
import com.MapZ.app.MapLayers.ALT_SOURCE
import com.MapZ.app.MapLayers.ALT_LAYER
import com.MapZ.app.MapLayers.WAYPOINT_SOURCE
import com.MapZ.app.MapLayers.PIN_SOURCE
import com.MapZ.app.MapLayers.SAVED_SOURCE
import com.MapZ.app.MapLayers.ME_SOURCE
import com.MapZ.app.MapLayers.CURVE_SOURCE
import com.MapZ.app.MapLayers.TURN_SOURCE
import com.MapZ.app.MapLayers.MAN_LINE_SOURCE
import com.MapZ.app.MapLayers.NEXT_STREET_SOURCE
import com.MapZ.app.MapLayers.ME_ARROW_LAYER
import com.MapZ.app.MapLayers.FUEL_SOURCE
import com.MapZ.app.MapLayers.INCIDENT_SOURCE
import com.MapZ.app.MapLayers.POI_SOURCE
import com.MapZ.app.MapLayers.RIDE_SOURCE
import com.MapZ.app.MapLayers.CAMERA_SOURCE
import com.MapZ.app.MapLayers.PROFILES
import com.MapZ.app.MapLayers.ROUTE_LABEL_SOURCE
import com.MapZ.app.MapLayers.ROUTE_LABEL_LAYER
import com.MapZ.app.MapLayers.addAppLayers
import com.MapZ.app.MapHelpers.isLocationGranted
import com.MapZ.app.MapHelpers.trafficNote
import com.MapZ.app.MapHelpers.snapToVisibleRoad


/** Ekrany aplikacji. Mapa jest zawsze pod spodem, pozostałe ekrany ją przykrywają. */
private enum class Screen { MAP, SEARCH, SAVED, RECENT_ROUTES, RECENT_PLACES, SETTINGS, OFFLINE, LIBRARY, RIDES, RIDE_DETAIL }

@SuppressLint("MissingPermission")
@Composable
fun MapScreen(mapView: MapView) {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current   // orientacja i szerokość ekranu (odświeżane przy obrocie)
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val storage = remember { AppStorage(context) }

    // --- Nawigacja (działa w tle, wspólna z Android Auto) ---
    val navState = NavSession.state.collectAsStateWithLifecycle()
    val nav = remember { NavView(navState) }
    // --- Ustawienia i zapisane dane ---
    var settings by remember { mutableStateOf(storage.loadSettings()) }
    var home by remember { mutableStateOf(storage.loadHome()) }
    var work by remember { mutableStateOf(storage.loadWork()) }
    // Zapisane listy wczytywane w tle (niżej), żeby nie opóźniać pierwszego obrazu mapy
    // Prosty stan ekranu w jednej klasie: jedno remember zamiast ok. 80 (limit ART 16383 instrukcji na metodę, patrz NavView.kt)
    val ui = remember { MapUiState() }
    with(ui) {

    // --- Ekrany, menu, okna ---
    val drawerState = rememberDrawerState(DrawerValue.Closed)

    // --- Wybrane miejsce (karta miejsca) ---
    // rememberSaveable: adres i plan trasy przeżywają ubicie procesu przez system
    var selectedPlace by rememberSaveable(saver = SelectedPlaceSaver) { mutableStateOf<Place?>(null) }

    // --- Planowanie trasy ---
    val waypoints = rememberSaveable(saver = WaypointListSaver) { mutableStateListOf<Waypoint>() }
    var profile by rememberSaveable { mutableStateOf(settings.defaultProfile) }
    // Komunikat o błędzie sam znika po 8 s (można też zamknąć go przyciskiem); nie zostaje na mapie na zawsze
    // Gdy trwa planowanie trasy (są punkty), błąd zostaje w arkuszu planowania: tam wyjaśnia, czemu nie ma trasy
    LaunchedEffect(errorText, waypoints.size) {
        if (errorText != null && waypoints.size < 2) {
            delay(8000)
            errorText = null
        }
    }
    val route = routes[profile]

    // --- Dodatki przy planowaniu: stacje (podgląd), pogoda, pętle ---
    // Podgląd wariantów: wybrana trasa gruba, pozostałe rodzaje (Najszybsza, Kręta, Bardzo kręta) cienkimi
    // liniami w swoich kolorach z dymkami czasu; stuknięcie w linię lub dymek wybiera wariant.
    // Wszystkie trzy rodzaje liczą się naraz (wybrany pierwszy w kolejce).
    val showVariantPreview = true
    val planProfiles = listOf("auto", "kreta", "bardzo")
    // Informacja o pętli obowiązuje tylko, dopóki trasa jest pętlą; zwykła trasa nie pokazuje „Inna pętla” i „Zapisz pętlę”
    val isLoopRoute = waypoints.any { it.label == "Meta (start pętli)" }
    LaunchedEffect(isLoopRoute) { if (!isLoopRoute) loopInfo = null }
    // Kategorie w pobliżu
    // Moje trasy, przejazdy, profil wysokości

    // --- Mapa ---
    val minuteNow = rememberMinuteNow()   // zegar do automatycznego motywu (dzień / noc według słońca)
    // Śledzenie kamery: wyłączone / północ u góry / kierunek jazdy. W nawigacji domyślnie wg zapamiętanego wyboru (kompas).
    val following = followMode.tracking
    val uiPrefs = remember { context.getSharedPreferences("motonav", android.content.Context.MODE_PRIVATE) }
    var navNorthUp by remember { mutableStateOf(uiPrefs.getBoolean(NAV_NORTH_UP_KEY, false)) }
    val lastInteractionMs = remember { longArrayOf(android.os.SystemClock.uptimeMillis()) }   // ostatni dotyk mapy (gest, koniec animacji)
    val returnLimitMs = remember { longArrayOf(CameraReturn.IDLE_MS) }                         // po ilu ms bezczynności kamera wraca
    val farBoundary = remember { doubleArrayOf(-1.0) }        // granica (m) dalekiej części trasy w jeździe; -1 = pełna linia

    // --- Mapy offline ---
    val offline = remember { OfflineMapsController(context) }
    // Bez internetu (brak zasięgu albo sieć bez dostępu) mapa od razu czyta pobrane regiony offline i pamięć podręczną,
    // zamiast czekać na wygasanie żądań sieciowych; po powrocie sieci MapLibre znów sam wybiera źródło danych.
    DisposableEffect(Unit) {
        val cm = context.getSystemService(android.content.Context.CONNECTIVITY_SERVICE) as? android.net.ConnectivityManager
        val callback = object : android.net.ConnectivityManager.NetworkCallback() {
            override fun onCapabilitiesChanged(network: android.net.Network, caps: android.net.NetworkCapabilities) {
                val online = caps.hasCapability(android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                        caps.hasCapability(android.net.NetworkCapabilities.NET_CAPABILITY_VALIDATED)
                org.maplibre.android.MapLibre.setConnected(if (online) null else false)
            }
            override fun onLost(network: android.net.Network) {
                org.maplibre.android.MapLibre.setConnected(false)
            }
        }
        try { cm?.registerDefaultNetworkCallback(callback) } catch (e: Exception) { logIgnored("MapScreen", e) }
        onDispose {
            try { cm?.unregisterNetworkCallback(callback) } catch (e: Exception) { logIgnored("MapScreen", e) }
            org.maplibre.android.MapLibre.setConnected(null)
        }
    }

    // --- Uprawnienia ---
    RequestStartupPermissions()

    // Ekran telefonu nie gaśnie w czasie nawigacji
    KeepScreenOn(nav.navigating)

    // Wczytanie zapisanych list w tle (JSON z pamięci telefonu) — raz, przy starcie ekranu
    LaunchedEffect(Unit) {
        val fav = withContext(Dispatchers.IO) { storage.loadFavorites() }
        val places = withContext(Dispatchers.IO) { storage.loadRecentPlaces() }
        val lib = withContext(Dispatchers.IO) { storage.loadLibrary() }
        val lps = withContext(Dispatchers.IO) { storage.loadLoops() }
        favorites.clear(); favorites.addAll(fav)
        recentPlaces.clear(); recentPlaces.addAll(places)
        library.clear(); library.addAll(lib)
        loops.clear(); loops.addAll(lps)
    }

    // Po starcie/końcu nawigacji (także z samochodu) odświeżamy historię tras (wczytywaną w tle)
    LaunchedEffect(nav.navigating) {
        if (nav.navigating) followMode = FollowMode.forNavigation(navNorthUp)
        val list = withContext(Dispatchers.IO) { storage.loadRecentRoutes() }
        recentRoutes.clear()
        recentRoutes.addAll(list)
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
        followMode = FollowMode.OFF   // ręczny ruch kamery: follower nie może go nadpisać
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

    // Cel z intencji geo: (udostępnienie lokalizacji, link z innej aplikacji): podgląd trasy, bez automatycznego startu jazdy
    LaunchedEffect(Unit) {
        PendingGeo.target.collect { t ->
            if (t != null && !NavSession.state.value.navigating) {
                PendingGeo.consume()?.toPlace()?.let { directionsTo(it) }
            }
        }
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

    /** „Cel” z karty miejsca: zastępuje tylko ostatni punkt trasy (start i punkty pośrednie zostają); w jeździe przelicza trasę. */
    fun setDestination(place: Place) {
        if (nav.navigating) {
            NavSession.changeDestination(place.point, place.name)
        } else {
            importedTrack = null
            val wp = Waypoint(place.point, place.name)
            if (waypoints.size < 2) waypoints.add(wp) else waypoints[waypoints.lastIndex] = wp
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

    /** Przestawia punkt trasy z miejsca [from] na miejsce [to] (zmiana kolejności przystanków). */
    fun moveWaypoint(from: Int, to: Int) {
        if (from !in waypoints.indices || to !in waypoints.indices || from == to) return
        importedTrack = null
        val w = waypoints.removeAt(from)
        waypoints.add(to, w)
    }

    fun exitDirections() {
        importedTrack = null
        waypoints.clear()
        routes = emptyMap()
        errorText = null
        pendingStart = false
    }

    /**
     * Pokazuje na ekranie wszystkie podane trasy naraz (np. Najszybsza, Kręta, Bardzo kręta),
     * w wolnym miejscu między panelami. Północ zawsze na górze, mapa bez pochylenia 3D.
     */
    fun fitToRoutes(list: Collection<RouteResult>) {
        val m = map ?: return
        followMode = FollowMode.OFF
        lastInteractionMs[0] = android.os.SystemClock.uptimeMillis()
        val pts = list.flatMap { it.points }
        if (pts.size < 2) return
        val bounds = LatLngBounds.Builder().includes(pts.map { LatLng(it.lat, it.lon) }).build()
        // Trasa ma się zmieścić w wolnym miejscu między panelami (a nie pod nimi)
        val margin = with(density) { 24.dp.roundToPx() }
        val bubble = with(density) { 48.dp.roundToPx() }   // miejsce na dymki z czasem nad trasą
        val land = configuration.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE
        var left = margin
        var right = margin
        var top = topPanelPx + margin + bubble
        var bottom = bottomPanelPx + margin
        if (land) {
            // Poziomo: lewa część zajęta przez panel, prawa krawędź przez okrągłe przyciski
            left = with(density) { (configuration.screenWidthDp * 0.42f).dp.roundToPx() } + margin
            right = with(density) { 96.dp.roundToPx() }
            top = margin * 2 + bubble
            bottom = margin * 2
        }
        val h = mapView.height
        val maxVertical = (h - with(density) { 120.dp.roundToPx() }).coerceAtLeast(0)
        if (h > 0 && top + bottom > maxVertical) {
            val k = maxVertical.toFloat() / (top + bottom)
            top = (top * k).toInt()
            bottom = (bottom * k).toInt()
        }
        val w = mapView.width
        val maxHorizontal = (w - with(density) { 120.dp.roundToPx() }).coerceAtLeast(0)
        if (w > 0 && left + right > maxHorizontal) {
            val k = maxHorizontal.toFloat() / (left + right)
            left = (left * k).toInt()
            right = (right * k).toInt()
        }
        // Kamera liczona od razu z kierunkiem 0° (północ) i bez pochylenia,
        // dzięki temu po nawigacji albo obróceniu mapy widać całą trasę, a nie jej kawałek
        val cam = try {
            m.getCameraForLatLngBounds(bounds, intArrayOf(left, top, right, bottom), 0.0, 0.0)
        } catch (e: Exception) {
            null
        }
        if (cam != null) {
            m.animateCamera(
                CameraUpdateFactory.newCameraPosition(CameraPosition.Builder(cam).bearing(0.0).tilt(0.0).build()),
                800
            )
        } else {
            m.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds, left, top, right, bottom), 800)
        }
    }

    fun fitToRoute(r: RouteResult) = fitToRoutes(listOf(r))

    // Po przerwaniu jazdy wracamy do podglądu planowania: kamera zostawała przybliżona i przechylona jak w trakcie jazdy
    var wasNavigating by remember { mutableStateOf(nav.navigating) }
    LaunchedEffect(nav.navigating) {
        val ended = wasNavigating && !nav.navigating
        wasNavigating = nav.navigating
        if (ended) {
            selectedPlace = null   // karta miejsca z jazdy nie ma wracać jako karta planowania
            showFuel = false   // pasek stacji z jazdy nie ma sensu w planowaniu (pokazywał „Brak stacji”)
            if (nav.tripSummary != null) {
                // Dojechaliśmy: zostaje tylko karta podsumowania, bez powrotu do planowania i propozycji tej samej trasy
                followMode = FollowMode.NORTH_UP
                map?.let { m ->
                    m.animateCamera(
                        CameraUpdateFactory.newCameraPosition(
                            CameraPosition.Builder(m.cameraPosition).tilt(0.0).bearing(0.0).padding(0.0, 0.0, 0.0, 0.0).build()
                        ),
                        600
                    )
                }
                exitDirections()
                return@LaunchedEffect
            }
            delay(400)
            route?.let { fitToRoute(it) }
        }
    }

    // Wspólny „klik” dla kluczowych akcji (Start, zmiana trasy): czuć go w rękawicach
    val hapticFeedback = androidx.compose.ui.platform.LocalHapticFeedback.current
    fun startNavigation() {
        val r = route ?: return
        hapticFeedback.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
        // Trasa narysowana ręcznie: nawigacja zaczyna od pierwszego punktu, a kończy na ostatnim (nie od Twojej pozycji)
        val manual = waypoints.size >= 2 && waypoints.size == drawnPts.size &&
                waypoints.indices.all { waypoints[it].point.lat == drawnPts[it].lat && waypoints[it].point.lon == drawnPts[it].lon }
        NavSession.start(r, waypoints.toList(), profile, manual)
        followMode = FollowMode.forNavigation(navNorthUp)
        selectedPlace = null
        // Dłuższa trasa poza pobranymi mapami: w miejscach bez zasięgu mapa się nie wyświetli, więc ostrzegamy raz przy starcie
        if (r.distanceM >= 30_000.0 && r.points.size >= 2) {
            val area = LatLngBounds.Builder().includes(r.points.map { LatLng(it.lat, it.lon) }).build()
            if (!offline.covers(area)) {
                android.widget.Toast.makeText(
                    context,
                    "Mapa tej trasy nie jest pobrana offline. Tam, gdzie nie ma zasięgu, mapa się nie wyświetli. Pobierz ją w menu: Mapy offline.",
                    android.widget.Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    fun stopNavigation() {
        NavSession.stop()
        followMode = FollowMode.HEADING
        // po jeździe follower sam wraca do widoku 3D jak w aucie
    }

    // Dotarcie do celu: po chwili kończymy nawigację i wracamy do zwykłej mapy (bez planowania trasy)
    LaunchedEffect(nav.arrived) {
        if (nav.arrived) {
            delay(7000)
            if (nav.arrived) {
                stopNavigation()
                exitDirections()
            }
        }
    }

    /** Przytrzymanie palca na mapie: pinezka i karta miejsca z adresem. */
    fun dropPin(p: GeoPoint) {
        val placeholder = Place("Wybrany punkt", "Szukam adresu…", p)
        selectedPlace = placeholder
        // Pinezka pod chipami u góry albo pod kartą miejsca byłaby niewidoczna: w takim razie przesuwamy kamerę (zoom bez zmian)
        map?.let { m ->
            val sp = m.projection.toScreenLocation(LatLng(p.lat, p.lon))
            val h = context.resources.displayMetrics.heightPixels
            if (sp.y < with(density) { 300.dp.toPx() } || sp.y > h * 0.62f) {
                m.animateCamera(CameraUpdateFactory.newLatLng(LatLng(p.lat, p.lon)), 400)
            }
        }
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
            } catch (e: Exception) { logIgnored("MapScreen", e) }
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

    // Eksport GPX z karty podsumowania po dojechaniu
    val summaryGpxLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/gpx+xml")
    ) { uri ->
        val s = NavSession.state.value
        val trip = s.tripSummary
        if (uri != null && trip != null) {
            try {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(Gpx.export("Dojazd: ${trip.destination}", s.waypoints, trip.route).toByteArray(Charsets.UTF_8))
                }
                errorText = "Trasa zapisana jako GPX"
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
        // Czytanie i parsowanie poza wątkiem UI, z limitem rozmiaru: ogromny plik nie może wywrócić aplikacji
        // (OutOfMemoryError) ani zawiesić ekranu.
        scope.launch {
            val maxBytes = 10_000_000
            // text == null: plik za duży; ""-pusty: nie dało się wczytać
            val parsed = withContext(Dispatchers.IO) {
                try {
                    val text = context.contentResolver.openInputStream(uri)?.use { ins ->
                        val buf = java.io.ByteArrayOutputStream()
                        val chunk = ByteArray(8192)
                        var total = 0
                        while (true) {
                            val n = ins.read(chunk)
                            if (n < 0) break
                            total += n
                            if (total > maxBytes) return@use null
                            buf.write(chunk, 0, n)
                        }
                        buf.toString("UTF-8")
                    }
                    if (text == null) null
                    else Triple(text, Gpx.import(text), Gpx.hasTrack(text))
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Triple("", emptyList<Waypoint>(), false)
                }
            }
            if (parsed == null) {
                errorText = "Plik GPX jest zbyt duży (limit 10 MB)"
                return@launch
            }
            val (text, imported, hasTrack) = parsed
            if (imported.size < 2) {
                errorText = "W pliku GPX nie znaleziono trasy"
                return@launch
            }
            selectedPlace = null
            screen = Screen.MAP
            if (hasTrack) {
                // Ślad: serwer odwzorowuje go dokładnie, metr po metrze
                loading = true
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
            } else {
                importedTrack = null
                waypoints.clear()
                waypoints.addAll(imported)
            }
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
    // Liczone w tle i zapamiętywane dla każdej trasy (nie blokują ekranu przy przełączaniu wariantów)
    val comparisonText = rememberInBackground(routes) { rs ->
        if (rs.size < 2) null
        else rs.entries.joinToString("   ") { (prof, r) ->
            "${profileLabel(prof)} ${curvinessDots(RouteCalcCache.get("curv", r) { curvinessOf(r) }.score)}"
        }
    }
    val routeCurv = rememberInBackground(route) { r -> r?.let { RouteCalcCache.get("curv", it) { curvinessOf(it) } } }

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
            try { m.animateCamera(CameraUpdateFactory.newLatLngBounds(b.build(), pad, top, pad, bottom), 700) } catch (e: Exception) { logIgnored("MapScreen", e) }
        }
        scope.launch {
            // 1. Od razu: miejsca z kafelków mapy, które telefon już ma (mapa przybliżona na okolicę)
            var local: List<Place> = emptyList()
            map?.let { m ->
                try { m.moveCamera(CameraUpdateFactory.newLatLngZoom(LatLng(center.lat, center.lon), 14.0)) } catch (e: Exception) { logIgnored("MapScreen", e) }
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
                if (poiCategory == cat && local.isEmpty()) poiError = fuelErrorText(e)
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
        if (!Net.isOnline(context)) {
            errorText = "Brak internetu — pętlę wyznacza się z zasięgiem."
            showRoundTrip = false
            return
        }
        roundTripLoading = true
        errorText = null
        val avoid = settings.avoid
        scope.launch {
            try {
                val seed = System.currentTimeMillis() % 100_000
                // Gdy wokół startu jest woda lub brak dróg, próbujemy krótszej pętli (60% długości, do 10 km)
                var usedKm = distanceKm
                val loop = withContext(Dispatchers.IO) {
                    var km = distanceKm
                    var found: RouteResult? = null
                    while (found == null) {
                        try {
                            found = RouteApi.roundTrip(start, km * 1000, seed, curvy, avoid)
                        } catch (e: Exception) {
                            if (e is CancellationException) throw e
                            val next = (km * 0.6).toInt()
                            if (e.message?.contains("dużo wody") != true || next < 10) throw e
                            km = next
                        }
                    }
                    usedKm = km
                    found
                }
                if (usedKm != distanceKm) {
                    android.widget.Toast.makeText(context,
                        "Z tego miejsca nie ma dość dróg na $distanceKm km — wyznaczono pętlę $usedKm km",
                        android.widget.Toast.LENGTH_LONG).show()
                }
                val eng = NavigationEngine(loop, computeCurves = false)
                val vias = listOf(0.2, 0.4, 0.6, 0.8).map { f -> eng.pointAlong(eng.totalM * f) }
                importedTrack = null
                selectedPlace = null
                waypoints.clear()
                waypoints.add(Waypoint(start, if (nav.location != null) MY_POSITION_LABEL else "Start pętli"))
                vias.forEachIndexed { i, v -> waypoints.add(Waypoint(v, "Pętla ${i + 1}")) }
                waypoints.add(Waypoint(start, "Meta (start pętli)"))
                profile = curvy
                loopInfo = usedKm to curvy
                sheetCollapsed = true   // pętla: od razu widać trasę na mapie
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                errorText = userErrorText(e, "Nie udało się wyznaczyć pętli")
            } finally {
                roundTripLoading = false
                showRoundTrip = false
            }
        }
    }

    /** Stacje paliw wzdłuż trasy: w czasie jazdy z rdzenia nawigacji, przy planowaniu — tutaj. */
    fun findFuel(force: Boolean = false) {
        showFuel = true
        // Pasek stacji siedzi nad dolnym panelem: rozwinięty panel szczegółów wypychał go na nagłówek, więc zwijamy go
        if (!nav.navigating) sheetCollapsed = true
        if (nav.navigating) {
            if (force || (nav.fuel.isEmpty() && !nav.fuelLoading)) NavSession.loadFuel()
            return
        }
        val r = route ?: return
        if (!force && (planFuel.isNotEmpty() || planFuelLoading)) return
        planFuelLoading = true
        planFuelError = null
        val gen = planFuelGen[0]
        scope.launch {
            try {
                // Szukanie odcinkami (po ok. 20 km, do 120 km): pierwsze stacje pojawiają się po kilku sekundach
                val all = withContext(Dispatchers.IO) {
                    FuelSearch.alongRouteProgressive(
                        r, aheadM = 120_000.0,
                        shouldStop = { !isActive || gen != planFuelGen[0] },
                        onPartial = { part ->
                            scope.launch {
                                if (gen == planFuelGen[0]) {
                                    planFuel = part
                                    if (part.isNotEmpty()) planFuelLoading = false
                                }
                            }
                        }
                    )
                }
                if (gen == planFuelGen[0]) planFuel = all
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (gen == planFuelGen[0]) planFuelError = fuelErrorText(e)
            } finally {
                if (gen == planFuelGen[0]) planFuelLoading = false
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
            val eng = NavigationEngine(r, computeCurves = false)
            val wpAlong = waypoints.map { eng.totalM - eng.update(it.point).remainingM }
            val idx = wpAlong.indexOfFirst { it > st.distanceFromStartM }.let { if (it <= 0) waypoints.lastIndex else it }
            waypoints.add(idx, wp)
        } else {
            waypoints.add(wp)
        }
    }

    // Przycisk "wstecz" w telefonie: menu → ekran → karta miejsca → podgląd trasy
    BackHandler(enabled = drawerState.isOpen) { scope.launch { drawerState.close() } }
    // Powrót z ekranu otwartego z menu bocznego (Moje trasy, Przejazdy, Zapisane…): wraca do menu, nie do samej mapy
    fun backFromMenuScreen() {
        val reopen = drawerOrigin
        screen = Screen.MAP
        if (reopen) scope.launch { drawerState.open() }
    }
    BackHandler(enabled = !drawerState.isOpen && screen != Screen.MAP) {
        if (screen == Screen.SEARCH) screen = Screen.MAP else backFromMenuScreen()
    }
    BackHandler(enabled = !drawerState.isOpen && screen == Screen.RIDE_DETAIL) { screen = Screen.RIDES }
    BackHandler(enabled = screen == Screen.MAP && !nav.navigating && selectedPlace == null &&
            waypoints.isEmpty() && poiCategory != null) { closeCategory() }
    BackHandler(enabled = screen == Screen.MAP && !nav.navigating && shownRide != null &&
            selectedPlace == null && waypoints.isEmpty() && poiCategory == null) { shownRide = null }
    BackHandler(enabled = screen == Screen.MAP && !nav.navigating && selectedPlace != null) { selectedPlace = null }
    // W jeździe karta miejsca z mapy (NavPlaceCard) zamyka się przyciskiem Wstecz, a nie wychodzi z aplikacji
    BackHandler(enabled = screen == Screen.MAP && nav.navigating && selectedPlace != null) { selectedPlace = null }
    BackHandler(enabled = screen == Screen.MAP && !nav.navigating && selectedPlace == null && waypoints.isNotEmpty()) {
        exitDirections()
    }

    // =================================================================
    // Mapa
    // =================================================================

    // Kompas w stylu przycisków bocznych (biały w jasnym, grafitowy w ciemnym wyglądzie paneli)
    LaunchedEffect(CockpitMode.light) {
        mapView.getMapAsync { m ->
            m.uiSettings.setCompassImage(
                ManeuverIcons.compassDrawable(context.resources, with(density) { 48.dp.roundToPx() }, CockpitMode.light)
            )
        }
    }

    LaunchedEffect(Unit) {
        mapView.getMapAsync { m ->
            m.uiSettings.isCompassEnabled = true
            m.uiSettings.setCompassMargins(0, with(density) { 150.dp.roundToPx() }, with(density) { 16.dp.roundToPx() }, 0)
            m.cameraPosition = CameraPosition.Builder()
                .target(nav.location?.let { LatLng(it.lat, it.lon) } ?: LatLng(52.2297, 21.0122))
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

            // Sklep, restauracja, stacja itp. z podkładu mapy pod palcem (null, gdy nic z nazwą): wspólne dla planowania i jazdy
            fun basePoiAt(point: LatLng): Place? {
                val sp = m.projection.toScreenLocation(point)
                val rr = with(density) { 22.dp.toPx() }
                // Stałe ikony wybranych kategorii (własna warstwa): nazwa i rodzaj z właściwości
                if (m.style?.getLayer(MapLayers.PINNED_LAYER) != null) {
                    val pin = m.queryRenderedFeatures(RectF(sp.x - rr, sp.y - rr, sp.x + rr, sp.y + rr), MapLayers.PINNED_LAYER).firstOrNull()
                    val pg = pin?.geometry() as? Point
                    if (pin != null && pg != null) {
                        val cat = PoiCategory.parseSet(pin.getStringProperty("cat") ?: "").firstOrNull()
                        val name = pin.getStringProperty("name")?.takeIf { it.isNotBlank() } ?: cat?.label ?: "Miejsce"
                        return Place(name, cat?.label ?: "", GeoPoint(pg.latitude(), pg.longitude()))
                    }
                }
                val poiLayers = m.style?.layers?.map { it.id }?.filter { it.contains("poi", ignoreCase = true) && it != MapLayers.PINNED_LAYER }.orEmpty()
                if (poiLayers.isEmpty()) return null
                val hit = m.queryRenderedFeatures(RectF(sp.x - rr, sp.y - rr, sp.x + rr, sp.y + rr), *poiLayers.toTypedArray())
                    .firstOrNull { f -> f.geometry() is Point && !f.getStringProperty("name").isNullOrBlank() }
                val hg = hit?.geometry() as? Point ?: return null
                val kind = basePoiKind(hit.getStringProperty("subclass") ?: hit.getStringProperty("class"))
                return Place(hit.getStringProperty("name"), kind, GeoPoint(hg.latitude(), hg.longitude()))
            }

            m.addOnMapClickListener { point ->
                if (NavSession.state.value.navigating) {
                    // Stuknięcie w stację paliw na trasie: propozycja dodania jej jako przystanku
                    val sp = m.projection.toScreenLocation(point)
                    val rr = with(density) { 28.dp.toPx() }
                    // Stuknięcie w szarą linię albo dymek „−N min” szybszej trasy: wybór tej trasy
                    if (NavSession.state.value.altOffer != null) {
                        val altRect = RectF(sp.x - rr, sp.y - rr, sp.x + rr, sp.y + rr)
                        if (m.queryRenderedFeatures(altRect, "alt-offer-label", "alt-offer-line").isNotEmpty()) {
                            NavSession.acceptAlternative()
                            return@addOnMapClickListener true
                        }
                    }
                    val hit = m.queryRenderedFeatures(RectF(sp.x - rr, sp.y - rr, sp.x + rr, sp.y + rr), "fuel-circle").firstOrNull()
                    val g = hit?.geometry() as? Point
                    if (hit != null && g != null) {
                        pendingFuel = (hit.getStringProperty("name") ?: "Stacja paliw") to GeoPoint(g.latitude(), g.longitude())
                        return@addOnMapClickListener true
                    }
                    // Miejsce z podkładu mapy: karta z „Dodaj punkt pośredni” i „Cel” (bez ruszania kamery śledzącej jazdę)
                    basePoiAt(point)?.let { place ->
                        selectedPlace = place
                        return@addOnMapClickListener true
                    }
                    if (selectedPlace != null) {
                        selectedPlace = null
                        return@addOnMapClickListener true
                    }
                    return@addOnMapClickListener false
                }
                // Stuknięcie w kafelek stacji paliw (poza nawigacją): karta miejsca z przyciskami "Trasa" i "Start",
                // czyli stację można od razu ustawić jako cel
                if (!drawMode && movingIndex == null && waypoints.isEmpty()) {
                    val sp = m.projection.toScreenLocation(point)
                    val rr = with(density) { 28.dp.toPx() }
                    val fuelHit = m.queryRenderedFeatures(RectF(sp.x - rr, sp.y - rr, sp.x + rr, sp.y + rr), "fuel-circle").firstOrNull()
                    val fg = fuelHit?.geometry() as? Point
                    if (fuelHit != null && fg != null) {
                        val stationName = fuelHit.getStringProperty("name")?.takeIf { it.isNotBlank() } ?: "Stacja paliw"
                        showPlace(Place(stationName, "Stacja paliw", GeoPoint(fg.latitude(), fg.longitude())))
                        return@addOnMapClickListener true
                    }
                }
                // Stuknięcie w miejsce z kategorii: karta miejsca
                if (!drawMode && poiResults.isNotEmpty()) {
                    val sp = m.projection.toScreenLocation(point)
                    val rr = with(density) { 24.dp.toPx() }
                    val area = RectF(sp.x - rr, sp.y - rr, sp.x + rr, sp.y + rr)
                    // Stuknięcie w grupę miejsc: przybliż mapę o 2 poziomy w jej środek, żeby się rozpadła
                    val cluster = m.queryRenderedFeatures(area, MapLayers.POI_CLUSTER_LAYER).firstOrNull()
                    val cg = cluster?.geometry() as? Point
                    if (cg != null) {
                        m.animateCamera(
                            CameraUpdateFactory.newLatLngZoom(
                                LatLng(cg.latitude(), cg.longitude()),
                                (m.cameraPosition.zoom + 2.0).coerceAtMost(17.0)
                            ),
                            350
                        )
                        return@addOnMapClickListener true
                    }
                    val hit = m.queryRenderedFeatures(area, "poi-circle").firstOrNull()
                    val idx = hit?.getNumberProperty("idx")?.toInt()
                    if (idx != null && idx in poiResults.indices) {
                        val p = poiResults[idx]
                        rememberPlace(p)
                        showPlace(p)
                        return@addOnMapClickListener true
                    }
                }
                // Stuknięcie w sklep, restaurację, stację itp. z podkładu mapy: karta miejsca
                if (!drawMode && movingIndex == null && waypoints.isEmpty()) {
                    basePoiAt(point)?.let { place ->
                        showPlace(place)
                        return@addOnMapClickListener true
                    }
                }
                // Własna trasa: każde stuknięcie dodaje kolejny punkt
                if (drawMode) {
                    val n = waypoints.size
                    val onRoad = snapToVisibleRoad(m, point, with(density) { 28.dp.toPx() })
                        ?: GeoPoint(point.latitude, point.longitude)
                    waypoints.add(Waypoint(onRoad, if (n == 0) "Start" else "Punkt ${n + 1}"))
                    drawnPts = waypoints.map { it.point }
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
                if (showVariantPreview && waypoints.isNotEmpty() && routes.size > 1) {
                    val screenPoint = m.projection.toScreenLocation(point)
                    val r = with(density) { 24.dp.toPx() }
                    val rect = RectF(screenPoint.x - r, screenPoint.y - r, screenPoint.x + r, screenPoint.y + r)
                    // Najpierw dymek z czasem, potem szara linia innego wariantu
                    val picked = m.queryRenderedFeatures(rect, ROUTE_LABEL_LAYER).firstOrNull()?.getStringProperty("profile")
                        ?: m.queryRenderedFeatures(rect, ALT_LAYER).firstOrNull()?.getStringProperty("profile")
                    if (picked != null) {
                        profile = picked
                        return@addOnMapClickListener true
                    }
                }
                // Planowanie z trasą: miejsce z podkładu dopiero po dymkach i liniach wariantów, żeby nie kolidowało z wyborem trasy
                if (waypoints.isNotEmpty()) {
                    basePoiAt(point)?.let { place ->
                        showPlace(place)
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

            // Przesunięcie mapy palcem wyłącza śledzenie także poza nawigacją (w nawigacji pojawia się "Wyśrodkuj")
            m.addOnCameraMoveStartedListener { reason ->
                if (reason == MapLibreMap.OnCameraMoveStartedListener.REASON_API_GESTURE) {
                    lastInteractionMs[0] = android.os.SystemClock.uptimeMillis()
                    returnLimitMs[0] = CameraReturn.IDLE_MS
                    if (followMode != FollowMode.OFF) followMode = FollowMode.OFF
                    chipsCollapsed = true
                }
            }
            // Po zatrzymaniu mapy odświeżamy stacje widoczne w kadrze (efekt niżej, z krótkim opóźnieniem)
            m.addOnCameraIdleListener {
                lastInteractionMs[0] = android.os.SystemClock.uptimeMillis()
                cameraIdleTick++
            }
            map = m
        }
    }

    // Styl mapy (także "auto": ciemna od 20:00 do 7:00) + rozjaśnione drogi w ciemnym stylu
    // Pozycja do liczenia słońca zaokrąglona do 0,5° (ok. 50 km): styl mapy nie przeliczany przy każdym odczycie GPS
    val sunLat by remember { derivedStateOf { nav.location?.let { Math.round(it.lat * 2) / 2.0 } } }
    val sunLon by remember { derivedStateOf { nav.location?.let { Math.round(it.lon * 2) / 2.0 } } }
    // Jeden motyw (Auto / Jasny / Ciemny) dla mapy i paneli; Auto = słońce w Twoim miejscu i dniu roku (zimą ciemno już po 16),
    // bez pozycji: stałe godziny
    // Zmienia się najwyżej raz na minutę: bez remember liczone (z alokacją Calendar) przy każdym odczycie GPS
    val themeDark = remember(settings.theme, minuteNow, sunLat, sunLon) {
        SunTimes.isDark(
            settings.theme, minuteNow, sunLat, sunLon,
            java.util.Calendar.getInstance().apply { timeInMillis = minuteNow }.get(java.util.Calendar.HOUR_OF_DAY)
        )
    }
    val effectiveStyle = if (themeDark) "dark" else "liberty"

    // Po zmianie wysokości paneli (np. zwinięcie), obrocie ekranu albo wyborze innego wariantu
    // wszystkie warianty trasy znów mieszczą się w wolnym miejscu
    val orientationNow = LocalConfiguration.current.orientation
    LaunchedEffect(topPanelPx, bottomPanelPx, orientationNow, profile) {
        if (nav.navigating || routes.isEmpty()) return@LaunchedEffect
        delay(150)
        fitToRoutes(listOfNotNull(route))
    }

    // Logo MapLibre wyłączone (nie jest wymagane licencyjnie); mała ikona atrybucji „i” zostaje (OpenFreeMap, OpenMapTiles, OSM),
    // nad dolnym panelem (planowanie albo licznik w nawigacji) zamiast pod nim; poziomo w prawym dolnym rogu,
    // bo lewy dół zajmuje panel trasy albo licznik
    LaunchedEffect(map, bottomPanelPx, navPanelPx, orientationNow, nav.navigating) {
        val m = map ?: return@LaunchedEffect
        val d = context.resources.displayMetrics.density
        val land = orientationNow == android.content.res.Configuration.ORIENTATION_LANDSCAPE
        val lift = when {
            land -> 0
            // Szkło: liczba prędkości wystaje w lewo ponad zmierzony panel, więc ikona „i” dostaje zapas nad nią
            nav.navigating -> navPanelPx + if (CockpitMode.glass) (24 * d).toInt() else 0
            else -> bottomPanelPx
        }
        val bottom = (8 * d).toInt() + lift
        m.uiSettings.isLogoEnabled = false
        m.uiSettings.attributionGravity = if (land) android.view.Gravity.BOTTOM or android.view.Gravity.END
            else android.view.Gravity.BOTTOM or android.view.Gravity.START
        m.uiSettings.setAttributionMargins(if (land) 0 else (8 * d).toInt(), 0, if (land) (8 * d).toInt() else 0, bottom)
    }

    // Wybór trasy: północ zawsze na górze (bez obracania i pochylania mapy palcami)
    val planningRoute = waypoints.isNotEmpty() && !nav.navigating
    LaunchedEffect(map, planningRoute) {
        val m = map ?: return@LaunchedEffect
        m.uiSettings.isRotateGesturesEnabled = !planningRoute
        m.uiSettings.isTiltGesturesEnabled = !planningRoute
    }

    // Kompas (pokazuje się, gdy mapa jest obrócona): zawsze w wolnym, widocznym miejscu,
    // a nie pod okrągłymi przyciskami po prawej
    val statusTopPx = WindowInsets.statusBars.getTop(density)
    val cutoutLeftPx = WindowInsets.displayCutout.getLeft(density, androidx.compose.ui.platform.LocalLayoutDirection.current)
    val curveBottomPx = CurveLayout.bottomPx   // 0 = pasek krzywizny niewidoczny
    LaunchedEffect(map, nav.navigating, orientationNow, topPanelPx, statusTopPx, curveBottomPx) {
        val m = map ?: return@LaunchedEffect
        delay(100)   // poczekaj, aż ekran się ułoży (np. po obrocie)
        fun px(dp: Int) = with(density) { dp.dp.roundToPx() }
        val land = orientationNow == Configuration.ORIENTATION_LANDSCAPE
        val compassDp = 48
        val (top, right) = when {
            nav.navigating && land -> {
                // Poziomo w nawigacji: na lewo od kolumny przycisków, na wysokości pierwszego
                val buttonDp = 54
                statusTopPx + px(8 + (buttonDp - compassDp) / 2) to px(12 + buttonDp + 14)
            }
            nav.navigating && curveBottomPx > 0 -> {
                // Pasek krzywizny widoczny: kompas tuż pod nim, na lewo od kolumny przycisków (nie pod paskiem)
                val buttonDp = 60
                (curveBottomPx + px(8)) to px(12 + buttonDp + 14)
            }
            nav.navigating -> {
                // Pionowo w nawigacji: przy prawej krawędzi, tuż nad kolumną przycisków (jest na środku wysokości)
                val columnDp = 4 * 54 + 3 * 10
                val y = mapView.height / 2 - px(columnDp / 2 + 14 + compassDp)
                y.coerceAtLeast(statusTopPx + px(8)) to px(16)
            }
            land -> statusTopPx + px(12) to px(16)              // poziomo: prawy górny róg (wolny)
            else -> topPanelPx + px(12) to px(16)               // pionowo: pod górnym panelem wyszukiwania
        }
        m.uiSettings.setCompassMargins(0, top, right, 0)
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
            try { m.animateCamera(CameraUpdateFactory.newLatLngBounds(b, pad), 700) } catch (e: Exception) { logIgnored("MapScreen", e) }
        }
    }

    // Profil wysokości wybranej trasy
    LaunchedEffect(route) {
        val r = route
        if (r == null) {
            routeElevation = emptyList()
            return@LaunchedEffect
        }
        // Już pobrany dla tej trasy (np. powrót do poprzedniego wariantu): od razu, bez sieci
        RouteCalcCache.peek<List<Pair<Double, Double>>>("elev", r)?.let {
            routeElevation = it
            return@LaunchedEffect
        }
        routeElevation = emptyList()
        delay(300)
        routeElevation = try {
            RouteCalcCache.getAsync("elev", r) { withContext(Dispatchers.IO) { ElevationService.profile(r) } }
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
    // Wygląd paneli Cockpit (ciemny / jasny) wybrany w Ustawieniach
    LaunchedEffect(themeDark) { CockpitMode.light = !themeDark }
    // Styl graficzny: Klasyczny albo Bursztyn (kolory, kształty i pismo wszystkich paneli)
    LaunchedEffect(settings.uiStyle) { CockpitMode.applyStyle(settings.uiStyle) }

    // Zmiana stylu graficznego też przeładowuje styl mapy (paleta, warstwy i obrazy zależą od stylu), więc działa bez restartu.
    // Efekt stoi pod LaunchedEffect(settings.uiStyle), który ustawia flagi stylu, więc w środku flagi są już nowe.
    LaunchedEffect(map, effectiveStyle, settings.uiStyle) {
        val m = map ?: return@LaunchedEffect
        mapStyle = null
        m.setStyle(Style.Builder().fromUri(styleUrl(effectiveStyle))) { style ->
            MapStyleTweaks.apply(style, effectiveStyle)
            if (CockpitMode.glass) MapStyleTweaks.hideMinorPoi(style)
            addAppLayers(style)
            TrafficLayer.sync(style, settings.tomtomKey, settings.showTraffic, ALT_LAYER)
            mapStyle = style
        }
    }

    // Liczenie trasy przy planowaniu: wszystkie trzy rodzaje (auto / kreta / bardzo) naraz, ale wybrany pokazujemy
    // jak tylko będzie gotowy. Zmiana rodzaju nie przerywa liczenia pozostałych (czekamy na już trwające zapytanie).
    LaunchedEffect(waypoints.toList(), settings.avoid, profile, routeRetry) {
        if (nav.navigating) return@LaunchedEffect
        errorText = null
        loading = false            // poprzednie liczenie mogło zostać przerwane zmianą rodzaju trasy
        planFuelGen[0]++            // trwające szukanie stacji dla starego planu jest już nieaktualne
        planFuel = emptyList()
        planFuelError = null
        planFuelLoading = false
        if (waypoints.isEmpty()) sheetCollapsed = true   // nowe planowanie zawsze zaczyna od uproszczonego panelu
        weather = emptyList()
        if (waypoints.size < 2) {
            showFuel = false        // bez trasy nie ma czego szukać: pasek stacji nie może zostać na pustej mapie
            routes = emptyMap()
            planPending.values.forEach { it.cancel() }
            planPending.clear()
            planCache.clear()
            planCacheKey = ""
            return@LaunchedEffect
        }
        // Dokładny ślad z GPX: nie przeliczamy, jedziemy dokładnie nim
        importedTrack?.let {
            routes = mapOf(profile to it)
            return@LaunchedEffect
        }
        // Bez sieci nie liczymy trasy w nieskończoność: od razu mówimy, co się dzieje
        if (!Net.isOnline(context)) {
            routes = emptyMap()
            errorText = "Brak internetu — trasę wyznacza się z zasięgiem. Wyznaczona trasa działa potem bez sieci."
            return@LaunchedEffect
        }
        val pts = waypoints.map { it.point }
        val avoid = settings.avoid
        // Zmiana punktów lub opcji unieważnia wszystkie zapamiętane trasy tego planu
        // Ręcznie narysowana trasa: kierunek jazdy w każdym punkcie = kierunek do następnego punktu (dla ostatniego: od poprzedniego).
        // Dzięki temu start na autostradzie nie trafia na przeciwną jezdnię.
        val headings: List<Double>? = if (pts.size >= 2 && pts.size == drawnPts.size &&
            pts.indices.all { pts[it].lat == drawnPts[it].lat && pts[it].lon == drawnPts[it].lon }) {
            pts.indices.map { i ->
                if (i < pts.size - 1) Geo.bearing(pts[i], pts[i + 1]) else Geo.bearing(pts[i - 1], pts[i])
            }
        } else null
        val key = pts.joinToString(";") { String.format(java.util.Locale.US, "%.5f,%.5f", it.lat, it.lon) } + "|" + avoid +
                (if (headings != null) "|h" else "")
        if (key != planCacheKey) {
            planPending.values.forEach { it.cancel() }
            planPending.clear()
            planCache.clear()
            planCacheKey = key
        }
        // Uruchamiamy brakujące rodzaje (wybrany jako pierwszy); wyniki pozostałych trafiają do pamięci, gdy tylko będą gotowe
        for (p in listOf(profile) + planProfiles.filter { it != profile }) {
            if (planCache.containsKey(p) || planPending.containsKey(p)) continue
            val secondary = p != profile
            val d = scope.async(Dispatchers.IO) {
                // Pozostałe rodzaje startują z opóźnieniem 1,5 s (wybrany ma pierwszeństwo na łączu) i mają jedno ponowienie po błędzie
                if (secondary) delay(1500)
                try {
                    RouteApi.route(pts, p, avoid, headings = headings)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    if (!secondary) throw e
                    delay(1500)
                    RouteApi.route(pts, p, avoid, headings = headings)
                }
            }
            planPending[p] = d
            if (p != profile) {
                scope.launch {
                    try {
                        val r = d.await()
                        if (planCacheKey == key) {
                            planCache[p] = r
                            routes = planCache.toMap()
                        }
                    } catch (e: CancellationException) {
                        // plan się zmienił: wynik niepotrzebny
                    } catch (e: Exception) {
                        // ten rodzaj się nie udał: spróbujemy ponownie, gdy użytkownik go wybierze
                    } finally {
                        if (planPending[p] === d) planPending.remove(p)
                    }
                }
            }
        }
        // Wybrany rodzaj już policzony: pokazujemy od razu
        if (planCache.containsKey(profile)) {
            routes = planCache.toMap()
            return@LaunchedEffect
        }
        val mine = planPending[profile] ?: return@LaunchedEffect
        loading = true
        try {
            val r = mine.await()
            if (planCacheKey == key) {
                planCache[profile] = r
                routes = planCache.toMap()
                if (planFitKey != key) {          // kamera dopasowuje się raz na plan, nie przy każdym przełączeniu rodzaju
                    planFitKey = key
                    fitToRoutes(listOf(r))
                }
            }
            if (planPending[profile] === mine) planPending.remove(profile)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (planPending[profile] === mine) planPending.remove(profile)
            routes = planCache.toMap()
            errorText = userErrorText(e, "Nie udało się wyznaczyć trasy")
            pendingStart = false
        } finally {
            if (isActive) loading = false
        }
    }

    // Strzałka manewru jak farba na asfalcie (ManeuverCarpet): geometria raz na zmianę linii, a widoczność rośnie
    // wraz ze zbliżaniem się do skrętu (od 220 m do pełnej przy 110 m, bo dalej kamera i tak go nie pokazuje)
    // derivedStateOf czytany dopiero w korutynie efektu: zmiana odległości nie odświeża całego MapScreen
    val carpetDist by remember { derivedStateOf { nav.progress?.distanceToNextM ?: 1000.0 } }
    LaunchedEffect(mapStyle, nav.maneuverLine, nav.navigating) {
        val st = mapStyle ?: return@LaunchedEffect
        val src = st.getSourceAs<GeoJsonSource>(MAN_LINE_SOURCE) ?: return@LaunchedEffect
        val line = if (nav.navigating) nav.maneuverLine else emptyList()
        if (line.size < 2) {
            src.setGeoJson(ManeuverCarpet.empty())
            return@LaunchedEffect
        }
        src.setGeoJson(ManeuverCarpet.build(line))
        val lat = line.first().lat
        (st.getLayer("man-soft") as? org.maplibre.android.style.layers.LineLayer)
            ?.setProperties(org.maplibre.android.style.layers.PropertyFactory.lineWidth(ManeuverCarpet.widthExpr(ManeuverCarpet.SOFT_W, lat, ManeuverCarpet.SOFT_MIN_PX)))
        (st.getLayer("man-core") as? org.maplibre.android.style.layers.LineLayer)
            ?.setProperties(org.maplibre.android.style.layers.PropertyFactory.lineWidth(ManeuverCarpet.widthExpr(ManeuverCarpet.BODY_W, lat, ManeuverCarpet.BODY_MIN_PX)))
        var last = -1f
        while (isActive) {
            val appear = ((320.0 - carpetDist) / 120.0).coerceIn(0.0, 1.0).toFloat()
            if (kotlin.math.abs(appear - last) > 0.02f) {
                last = appear
                (st.getLayer("man-soft") as? org.maplibre.android.style.layers.LineLayer)?.setProperties(org.maplibre.android.style.layers.PropertyFactory.lineOpacity(appear))
                (st.getLayer("man-core") as? org.maplibre.android.style.layers.LineLayer)?.setProperties(org.maplibre.android.style.layers.PropertyFactory.lineOpacity(appear))
                (st.getLayer("man-head-soft") as? org.maplibre.android.style.layers.LineLayer)?.setProperties(org.maplibre.android.style.layers.PropertyFactory.lineOpacity(0.40f * appear))
                (st.getLayer("man-head-edge") as? org.maplibre.android.style.layers.LineLayer)?.setProperties(org.maplibre.android.style.layers.PropertyFactory.lineOpacity(0.93f * appear))
                (st.getLayer("man-head-fill") as? org.maplibre.android.style.layers.FillLayer)?.setProperties(org.maplibre.android.style.layers.PropertyFactory.fillOpacity(0.93f * appear))
            }
            delay(250)
        }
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
    LaunchedEffect(map) {
        val m = map ?: return@LaunchedEffect
        // snapshotFlow: kolejne odczyty GPS nie odświeżają całego MapScreen, a efekt i tak działa tylko raz
        snapshotFlow { nav.location }.collect { loc ->
            if (loc == null) return@collect
            if (!centeredOnStart && waypoints.isEmpty() && !nav.navigating) {
                centeredOnStart = true
                // Start: widok obejmuje promień 1,5 km wokół Twojej lokalizacji (więcej mapy w trybie swobodnym)
                val dLat = 1500.0 / 111_320.0
                val dLon = 1500.0 / (111_320.0 * Math.cos(Math.toRadians(loc.lat)))
                val bounds = LatLngBounds.Builder()
                    .include(LatLng(loc.lat + dLat, loc.lon + dLon))
                    .include(LatLng(loc.lat - dLat, loc.lon - dLon))
                    .build()
                val pad = with(density) { 24.dp.roundToPx() }
                m.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds, pad), 900)
            }
        }
    }

    // Znacznik pozycji: w nawigacji duży, poza nawigacją delikatnie mniejszy
    LaunchedEffect(mapStyle, nav.navigating, settings.vehicleIcon) {
        mapStyle?.getLayer(ME_ARROW_LAYER)?.setProperties(
            PropertyFactory.iconSize((if (nav.navigating) 1.35f else 1.05f) * CockpitMarker.vehicleScale(settings.vehicleIcon))
        )
        // Stożek światła przed pojazdem: tylko w nawigacji
        val beamOn = nav.navigating
        mapStyle?.getLayer("me-beam")?.setProperties(
            PropertyFactory.iconSize(if (nav.navigating) 1f else 0.7f),
            PropertyFactory.iconOpacity(if (beamOn) 1f else 0f)
        )
    }

    // Wygląd trasy i znacznika pojazdu (kolory krętości, halo w kolorze stylu graficznego)
    LaunchedEffect(mapStyle, effectiveStyle, settings.vehicleIcon) {
        val st = mapStyle ?: return@LaunchedEffect
        val dark = effectiveStyle == "dark"
        MapStyleTweaks.apply(st, effectiveStyle)
        st.addImage("me-puck", when {
            settings.vehicleIcon != "arrow" -> CockpitMarker.vehicle(settings.vehicleIcon, 96)
            else -> CockpitMarker.puck(96)
        })
        val haloHex = MapLayers.puckHex()
        st.getLayer("me-halo")?.setProperties(PropertyFactory.circleColor(haloHex))
        st.getLayer("me-halo-outer")?.setProperties(PropertyFactory.circleColor(haloHex))
        // Styl dzienny: halo i koło dokładności mocniej widoczne (na jasnej mapie ledwo je było widać)
        st.getLayer("me-halo")?.setProperties(PropertyFactory.circleOpacity(if (dark) 0.22f else 0.38f))
        st.getLayer("me-halo-outer")?.setProperties(PropertyFactory.circleOpacity(if (dark) 0.08f else 0.16f))
        st.getLayer("me-accuracy")?.setProperties(
            PropertyFactory.circleColor(haloHex), PropertyFactory.circleStrokeColor(haloHex),
            PropertyFactory.circleOpacity(if (dark) 0.12f else 0.20f),
            PropertyFactory.circleStrokeOpacity(if (dark) 0.35f else 0.60f)
        )
        st.getLayer("me-dot")?.setProperties(PropertyFactory.circleStrokeColor(haloHex))
            st.getLayer("route-line")?.setProperties(
                PropertyFactory.lineColor(curvyColor()),
                PropertyFactory.lineWidth(routeWidth(10f))
            )
            st.getLayer("route-casing")?.setProperties(
                PropertyFactory.lineColor(if (dark) "#05070A" else "#FFFFFF"),   // dzień: jasna obwódka (ciemna dawała „brudny” efekt)
                PropertyFactory.lineWidth(routeWidth(14f))
            )
            // Noc: jaśniejsza poświata trasy (trasa „świeci” na ciemnym tle), dzień bez zmian
            st.getLayer("route-glow")?.setProperties(PropertyFactory.lineOpacity(if (dark) 0.32f else 0.18f))
            st.getLayer("route-glow-wide")?.setProperties(PropertyFactory.lineOpacity(if (dark) 0.18f else 0.10f))
            st.getLayer("route-near-line")?.setProperties(
                PropertyFactory.lineColor(curvyColor()),
                PropertyFactory.lineWidth(routeWidth(10f))
            )
            st.getLayer("route-near-casing")?.setProperties(
                PropertyFactory.lineColor(if (dark) "#05070A" else "#FFFFFF"),
                PropertyFactory.lineWidth(routeWidth(14f))
            )
    }

    // Trasa: płynny gradient krętości wzdłuż całej linii i animacja „rysowania” od startu do mety
    val shownRouteForLine = if (nav.navigating) nav.route else route
    // Tryb „ruch”: odcinki z utrudnieniem na trasie kolorowane na pomarańczowo i czerwono zamiast gradientu krętości
    val trafficColors = settings.routeColorMode == "traffic" && settings.showTraffic && settings.tomtomKey.isNotBlank()
    val lineIncidents: List<TrafficIncident> =
        if (!trafficColors) emptyList() else if (nav.navigating) nav.incidents + nav.ndwHazards else planIncidents
    suspend fun routeStops(r: RouteResult): List<Pair<Double, Double>> = withContext(Dispatchers.Default) {
        if (trafficColors) RouteGradient.trafficStops(r, lineIncidents)
        else RouteCalcCache.get("gradient", r) { RouteGradient.stops(r) }
    }
    LaunchedEffect(mapStyle, shownRouteForLine, effectiveStyle, trafficColors, lineIncidents, nav.navigating) {
        val st = mapStyle ?: return@LaunchedEffect
        val src = st.getSourceAs<GeoJsonSource>(ROUTE_SOURCE) ?: return@LaunchedEffect
        val r = shownRouteForLine
        farBoundary[0] = -1.0   // pełna linia wraca na mapę; w jeździe skróci ją od nowa updatePassedHead
        farCtx[0] = null
        if (r == null || r.points.size < 2) {
            src.setGeoJson(RouteGradient.line(null))
            lastDrawnRoute[0] = null
            return@LaunchedEffect
        }
        val stops = routeStops(r)
        val dark = effectiveStyle == "dark"
        farCtx[0] = FarRouteCtx(r, stops, dark, trafficColors)
        // Animacja tylko przy nowej trasie w planowaniu (nie w czasie jazdy i nie przy rysowaniu własnej trasy)
        val animate = r !== lastDrawnRoute[0] && !nav.navigating && !drawMode
        lastDrawnRoute[0] = r
        if (animate) {
            RouteGradient.apply(st, stops, 0.0, dark, traffic = trafficColors)
            src.setGeoJson(RouteGradient.line(r))
            val start = withFrameNanos { it }
            while (true) {
                val now = withFrameNanos { it }
                val x = ((now - start) / 1_000_000.0 / 900.0).coerceIn(0.0, 1.0)
                val eased = 1.0 - (1.0 - x) * (1.0 - x) * (1.0 - x)   // szybki start, łagodny koniec
                RouteGradient.apply(st, stops, eased, dark, traffic = trafficColors)
                if (x >= 1.0) break
            }
        } else {
            RouteGradient.apply(st, stops, 1.0, dark, traffic = trafficColors)
            src.setGeoJson(RouteGradient.line(r))
        }
    }

    // Nagrywany przejazd: czerwona linia na mapie, odświeżana przy każdym nowym punkcie nagrania
    LaunchedEffect(mapStyle) {
        val st = mapStyle ?: return@LaunchedEffect
        snapshotFlow { nav.recordedCount to nav.recording }.collect { (_, rec) ->
            MapLayers.setRecordedTrack(st, if (rec) NavSession.recordedTrack() else emptyList())
        }
    }

    // Mapa przy skrzyżowaniu: w stylu GM latarnia pokazuje NASTĘPNY manewr po bieżącym (bieżący pokazuje górna karta
    // i strzałka na drodze); w stylu klasycznym zostaje dymek z nazwą ulicy bieżącego skrętu
    fun streetOf(i: Instruction?): String? = beaconStreetOf(i)   // wspólne z Android Auto (BeaconText.kt)
    val thenInstrD by remember { derivedStateOf { nav.progress?.thenInstruction?.takeIf { it.sign != Sign.CONTINUE && it.sign != Sign.FINISH } } }
    val thenInstr = thenInstrD   // zwykła kopia: smart cast nie działa na delegowanej właściwości
    val nextStreet = streetOf(thenInstr)
    // Latarnia stoi przy BIEŻĄCYM skręcie (zawsze na ekranie), a opisuje manewr PO nim: ikona, odległość między skrętami, ulica
    val nextPointD by remember { derivedStateOf { nav.turnArrows.firstOrNull()?.first } }
    val beaconDistD by remember { derivedStateOf { beaconDistanceRounded(nav.progress?.thenDistanceM) } }
    val nextPoint = nextPointD
    val beaconDist = beaconDistD
    val beaconSign = thenInstr?.sign
    // Pozycja latarni i to, czy jest teraz ukryta: callback klatek kamery chowa ją, gdy wypada pod dolnym panelem
    val beaconPlacement = remember { BeaconPlacement() }
    LaunchedEffect(mapStyle, nav.navigating, nextStreet, nextPoint, effectiveStyle, beaconDist, beaconSign, beaconFlip) {
        val st = mapStyle ?: return@LaunchedEffect
        val src = st.getSourceAs<GeoJsonSource>(NEXT_STREET_SOURCE) ?: return@LaunchedEffect
        val showBeacon = thenInstr != null && beaconDist != null
        if (!nav.navigating || nextPoint == null || (nextStreet == null && !showBeacon)) {
            beaconPoint[0] = null
            src.setGeoJson(FeatureCollection.fromFeatures(emptyList<Feature>()))
            return@LaunchedEffect
        }
        beaconPoint[0] = LatLng(nextPoint.lat, nextPoint.lon)
        // Nowa latarnia startuje widoczna; ukrywanie pod panelem robi callback klatek kamery
        beaconHidden[0] = false
        st.getLayer("next-street")?.setProperties(PropertyFactory.visibility(Property.VISIBLE))
        val density = context.resources.displayMetrics.density
        val night = effectiveStyle == "dark"
        // Latarnia stoi z boku, po stronie przeciwnej do skrętu i poza linią dalszej trasy (nie zasłania nawigacji)
        val beaconW = 190f * density
        val beaconSide0 = map?.let { m ->
            val turn = nav.progress?.nextInstruction?.sign
            val left = turn != null && turn in setOf(Sign.U_TURN_LEFT, Sign.KEEP_LEFT, Sign.SHARP_LEFT, Sign.LEFT, Sign.SLIGHT_LEFT)
            val dm = context.resources.displayMetrics
            // Latarnia nie wchodzi pod kolumnę przycisków z prawej ani (poziomo) pod lewą kolumnę paneli
            val rightReserve = if (nav.navigating) 80f * density else 16f * density
            val leftReserve = if (nav.navigating && dm.widthPixels > dm.heightPixels)
                (PanelPrefsLogic.panelWidthDp(dm.widthPixels / density, PanelPrefsLogic.widthFraction(settings.panelSize)) + 24f) * density + cutoutLeftPx
            else 16f * density
            beaconPlacement.side(m, nav.route, nextPoint, left, dm.widthPixels, beaconW, beaconW * 0.5f, edge = 16f * density,
                edgeLeft = leftReserve, edgeRight = rightReserve)
        } ?: 0
        // Punkt skrętu dojechał do krawędzi ekranu: strona wymuszona w klatce kamery (latarnia nie wychodzi poza ekran)
        val forced = beaconForced[0]?.takeIf { it.first == nextPoint }?.second
        val beaconSide = forced ?: beaconSide0
        beaconSideRef[0] = beaconSide
        beaconWidthRef[0] = beaconW
        val img = if (showBeacon && thenInstr != null && beaconDist != null) {
            // „Potem” zaznacza, że to manewr po bieżącym skręcie, nie bieżący
            val thenText = beaconDistanceText(beaconDist)
            ManeuverIcons.beacon(thenInstr.sign, rampKind(thenInstr.text, thenInstr.sign), thenText, nextStreet, night, density, side = beaconSide,
                frameless = glassFrameless)
        } else if (nextStreet != null) {
            ManeuverIcons.streetLabel(nextStreet, night, density)
        } else {
            return@LaunchedEffect
        }
        st.addImage("next-street-img", img)
        src.setGeoJson(Feature.fromGeometry(Point.fromLngLat(nextPoint.lon, nextPoint.lat)).also {
            it.addStringProperty("anchor", if (!showBeacon) "bottom-left" else if (beaconSide == 1) "bottom-left" else if (beaconSide == -1) "bottom-right" else "bottom")
        })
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
        RouteCalcCache.peek<List<WeatherPoint>>("weather", r)?.let {
            weather = it
            return@LaunchedEffect
        }
        delay(400)
        weather = try {
            RouteCalcCache.getAsync("weather", r) { withContext(Dispatchers.IO) { WeatherService.alongRoute(r) } }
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
    val altRoutes = if (nav.navigating || !showVariantPreview) emptyMap() else routes.filterKeys { it != profile }
    // Stacje widoczne cały czas: poza nawigacją pokazujemy też stacje z kafelków mapy w kadrze (bez trasy też)
    val viewFuelOn = settings.showFuel && !nav.navigating
    // Skróty wracają po chwili bez ruchu mapy (kamera stanęła)
    // cameraIdleTick rośnie nawet co klatkę (kamera śledząca): czytany przez snapshotFlow, a nie jako klucz efektu,
    // żeby nie odświeżać całego MapScreen przy każdym zatrzymaniu kamery
    LaunchedEffect(chipsCollapsed) {
        snapshotFlow { cameraIdleTick }.collectLatest {
            if (chipsCollapsed) { delay(2500); chipsCollapsed = false }
        }
    }
    LaunchedEffect(mapStyle, viewFuelOn) {
        snapshotFlow { cameraIdleTick }.collectLatest {
        val st = mapStyle
        val m = map
        if (!viewFuelOn || st == null || m == null) {
            if (viewFuel.isNotEmpty()) viewFuel = emptyList()
            return@collectLatest
        }
        // Kafelki mogą jeszcze się doczytywać: druga próba po chwili, gdy pierwsza nic nie znalazła
        for (waitMs in longArrayOf(300L, 1200L)) {
            delay(waitMs)
            if (m.cameraPosition.zoom < 12.0) {
                if (viewFuel.isNotEmpty()) viewFuel = emptyList()
                return@collectLatest
            }
            val found = PoiSearch.fuelInView(st, m.projection.visibleRegion.latLngBounds)
            viewFuel = found
            if (found.isNotEmpty()) return@collectLatest
        }
        }
    }
    // Stałe ikony wybranych kategorii (Ustawienia → „Ikony na mapie na stałe”), z kafelków w kadrze; stacje mają własne kafelki
    val pinnedSet = remember(settings.pinnedCategories, settings.showFuel) {
        PoiCategory.parseSet(settings.pinnedCategories).let { if (settings.showFuel) it - PoiCategory.FUEL else it }
    }
    LaunchedEffect(mapStyle, pinnedSet) {
        val st = mapStyle ?: return@LaunchedEffect
        val m = map ?: return@LaunchedEffect
        val src = st.getSourceAs<GeoJsonSource>(MapLayers.PINNED_SOURCE) ?: return@LaunchedEffect
        val empty = FeatureCollection.fromFeatures(emptyList<Feature>())
        snapshotFlow { cameraIdleTick }.collectLatest {
        if (pinnedSet.isEmpty()) { src.setGeoJson(empty); return@collectLatest }
        for (waitMs in longArrayOf(300L, 1200L)) {
            delay(waitMs)
            if (m.cameraPosition.zoom < MapLayers.PINNED_MIN_ZOOM - 0.5) { src.setGeoJson(empty); return@collectLatest }
            val found = PoiSearch.pinnedInView(st, m.projection.visibleRegion.latLngBounds, pinnedSet)
            src.setGeoJson(FeatureCollection.fromFeatures(found.map { p ->
                Feature.fromGeometry(Point.fromLngLat(p.point.lon, p.point.lat)).also {
                    it.addStringProperty("name", p.name); it.addStringProperty("cat", p.category.name)
                }
            }))
            if (found.isNotEmpty()) return@collectLatest
        }
        }
    }
    val fuelOnMap = remember(settings.showFuel, nav.navigating, nav.fuel, nav.stopsAhead, planFuel, viewFuel, shownRoute) {
        when {
            !settings.showFuel -> emptyList()
            nav.navigating -> nav.fuel.filter { s -> nav.stopsAhead.none { Geo.distance(it, s.point) < 60.0 } }
            else -> {
                val all = planFuel + viewFuel.filter { v -> planFuel.none { Geo.distance(it.point, v.point) < 60.0 } }
                // Przy podglądzie trasy kafelek stacji przy samym celu zasłaniałby pinezkę i koniec trasy
                val end = shownRoute?.points?.lastOrNull()
                if (end == null) all else all.filter { Geo.distance(it.point, end) > 350.0 }
            }
        }
    }
    val camerasOnMap = if (nav.navigating && settings.cameraWarnings) nav.cameras else emptyList()
    val shownWaypoints = if (nav.navigating) nav.waypoints.takeLast(1) else waypoints.toList()
    val favoritesSnapshot = favorites.toList()
    // Pozycja zaokrąglona do ok. 55 m: odznaki zapisanych miejsc przy samym pojeździe znikają bez odświeżania przy każdym odczycie GPS
    val nearCell by remember { derivedStateOf { nav.location?.let { Math.round(it.lat * 2000) * 1_000_000L + Math.round(it.lon * 2000) } } }
    LaunchedEffect(mapStyle, shownRoute, altRoutes, shownWaypoints, nav.stopsAhead, selectedPlace, fuelOnMap, camerasOnMap, nav.ndwHazards, home, work, favoritesSnapshot, nav.navigating, nearCell) {
        val style = mapStyle ?: return@LaunchedEffect
        // Zapisane miejsca (Dom, Praca, ulubione) są zawsze widoczne na mapie, także w trakcie jazdy
        val savedMarks = listOfNotNull(home?.let { Triple("home", it, 2) }, work?.let { Triple("work", it, 2) }) +
                favoritesSnapshot.map { Triple("fav", it, 1) }
        style.getSourceAs<GeoJsonSource>(SAVED_SOURCE)?.setGeoJson(
            FeatureCollection.fromFeatures(
                savedMarks.mapNotNull { (kind, p, sort) ->
                    // Pinezka punktu trasy w tym samym miejscu (np. cel = Praca) zastępuje znacznik zapisanego miejsca
                    val covered = shownWaypoints.any {
                        Math.abs(it.point.lat - p.point.lat) < 0.0005 && Math.abs(it.point.lon - p.point.lon) < 0.0008
                    }
                    // Teczka czy domek tuż przy pozycji wyglądały jak część znacznika pojazdu: tu je chowamy (bez nazwy miejscowości pod spodem)
                    val here = nav.location?.let { l -> Geo.distance(l, p.point) < 70.0 } ?: false
                    if (covered || here) null
                    else Feature.fromGeometry(Point.fromLngLat(p.point.lon, p.point.lat)).also {
                        it.addStringProperty("k", kind); it.addNumberProperty("s", sort)
                    }
                }
            )
        )
        // Cel to flaga, dodana stacja to pinezka z dystrybutorem, pozostałe punkty pośrednie mają kolejne numery
        style.getSourceAs<GeoJsonSource>(WAYPOINT_SOURCE)?.setGeoJson(
            if (nav.navigating) WaypointMarkers.collection(
                null,
                nav.stopsAhead.map { p -> Waypoint(p, nav.waypoints.firstOrNull { it.point == p }?.label ?: "") },
                nav.waypoints.lastOrNull()?.point
            ) else WaypointMarkers.collection(
                shownWaypoints.firstOrNull()?.takeIf { shownWaypoints.size > 1 }?.point,
                shownWaypoints.drop(1).dropLast(1),
                shownWaypoints.lastOrNull()?.point
            )
        )
        // Linia trasy (ROUTE_SOURCE) jest ustawiana niżej, razem z gradientem i animacją rysowania
        // Cienkie linie pozostałych wariantów, każdy w swoim kolorze (kolor czytany z właściwości „color”)
        (style.getLayer(ALT_LAYER) as? LineLayer)?.setProperties(
            PropertyFactory.lineColor(Expression.get("color")),
            PropertyFactory.lineWidth(2.6f),
            PropertyFactory.lineOpacity(0.92f),
            PropertyFactory.lineCap(Property.LINE_CAP_ROUND),
            PropertyFactory.lineJoin(Property.LINE_JOIN_ROUND)
        )
        style.getSourceAs<GeoJsonSource>(ALT_SOURCE)?.setGeoJson(
            FeatureCollection.fromFeatures(altRoutes.mapNotNull { (prof, r) ->
                if (r.points.size < 2) null
                else Feature.fromGeometry(
                    LineString.fromLngLats(r.points.map { Point.fromLngLat(it.lon, it.lat) })
                ).also {
                    it.addStringProperty("profile", prof)
                    it.addStringProperty("color", variantLineColor(prof))
                }
            })
        )
        val fuelDens = context.resources.displayMetrics.density
        style.getSourceAs<GeoJsonSource>(FUEL_SOURCE)?.setGeoJson(
            FeatureCollection.fromFeatures(fuelOnMap.map { st ->
                // Kafelek z nazwą stacji: obraz robimy raz na nazwę (po zmianie stylu mapy dodajemy go ponownie)
                val img = "fuel-tile-${st.name}"
                if (style.getImage(img) == null) style.addImage(img, FuelTile.bitmap(context, st.name, fuelDens))
                Feature.fromGeometry(Point.fromLngLat(st.point.lon, st.point.lat)).also { f ->
                    f.addStringProperty("name", st.name)
                    f.addStringProperty("img", img)
                }
            })
        )
        val incidentsOnMap = if (!settings.showTraffic) emptyList() else if (nav.navigating) nav.incidents + nav.ndwHazards else planIncidents
        style.getSourceAs<GeoJsonSource>(INCIDENT_SOURCE)?.setGeoJson(
            FeatureCollection.fromFeatures(incidentsOnMap.map { Feature.fromGeometry(Point.fromLngLat(it.point.lon, it.point.lat)) })
        )
        cameraPts.clear()
        cameraPts.addAll(camerasOnMap.map { LatLng(it.point.lat, it.point.lon) })
        cameraAlong.clear()
        cameraAlong.addAll(camerasOnMap.map { it.alongM })
        cameraHidden[0] = ""
        (style.getLayer("camera-circle") as? SymbolLayer)?.setFilter(Expression.literal(true))
        style.getSourceAs<GeoJsonSource>(CAMERA_SOURCE)?.setGeoJson(
            FeatureCollection.fromFeatures(camerasOnMap.mapIndexed { idx, cam ->
                Feature.fromGeometry(Point.fromLngLat(cam.point.lon, cam.point.lat)).also {
                    it.addStringProperty("img", CameraTile.ensure(style, context, cam, fuelDens))
                    it.addNumberProperty("i", idx)
                }
            })
        )
        val pin = selectedPlace
        style.getSourceAs<GeoJsonSource>(PIN_SOURCE)?.setGeoJson(
            if (pin == null) FeatureCollection.fromFeatures(emptyList<Feature>())
            else FeatureCollection.fromFeature(Feature.fromGeometry(Point.fromLngLat(pin.point.lon, pin.point.lat)))
        )
    }

    // Dymki z czasem przy wariantach trasy (jak w Mapach Google): stuknięcie w dymek wybiera wariant
    LaunchedEffect(routes) {
        if (!showVariantPreview || routes.size < 2) {
            routeLabelPoints = emptyMap()
            routeDups = emptySet()
        } else {
            val (dups, labels) = withContext(Dispatchers.Default) {
                val fastest = routes.minByOrNull { it.value.timeMs }?.key
                val d = if (fastest == null) emptySet() else RouteCompare.duplicatesOf(routes, fastest)
                d to RouteBubbles.labelPoints(routes.filterKeys { it !in d })
            }
            routeDups = dups
            routeLabelPoints = labels
        }
    }
    LaunchedEffect(mapStyle, routes, profile, routeLabelPoints, routeDups, nav.navigating, effectiveStyle) {
        val st = mapStyle ?: return@LaunchedEffect
        val src = st.getSourceAs<GeoJsonSource>(ROUTE_LABEL_SOURCE) ?: return@LaunchedEffect
        if (nav.navigating || !showVariantPreview || routes.size < 2) {
            src.setGeoJson(FeatureCollection.fromFeatures(emptyList<Feature>()))
            return@LaunchedEffect
        }
        val dens = context.resources.displayMetrics.density
        val dark = effectiveStyle == "dark"
        // Różnica względem najszybszej („+12 min · +8 km”). Identyczne trasy dzielą jeden dymek: wybrana (albo najszybsza)
        // go pokazuje, a pozostałe są „taka sama jak …”
        val fastestKey = routes.minByOrNull { it.value.timeMs }?.key
        val fastest = fastestKey?.let { routes[it] }
        val group = if (routeDups.isEmpty() || fastestKey == null) emptySet() else routeDups + fastestKey
        val kept = if (profile in group) profile else fastestKey
        val features = routes.mapNotNull { (prof, r) ->
            if (prof in group && prof != kept) return@mapNotNull null
            val p = routeLabelPoints[prof] ?: (if (prof in group) routeLabelPoints[fastestKey] else null) ?: return@mapNotNull null
            val selected = prof == profile
            val img = "route-label-$prof"
            val label = when {
                prof in group && prof != fastestKey -> "taka sama jak ${profileLabel(fastestKey ?: "auto")}"
                prof in group -> profileLabel(prof) + " · taka sama jak " + (group - prof).joinToString(" i ") { profileLabel(it) }
                fastest != null && prof != fastestKey ->
                    RouteCompare.deltaText(r.timeMs - fastest.timeMs, r.distanceM - fastest.distanceM)
                        ?.let { profileLabel(prof) + " · " + it } ?: profileLabel(prof)
                else -> profileLabel(prof)
            }
            st.addImage(img, RouteBubbles.bitmap(context, formatDuration(r.timeMs), label,
                selected, dark, dens, prof))
            Feature.fromGeometry(Point.fromLngLat(p.lon, p.lat)).also { f ->
                f.addStringProperty("img", img)
                f.addStringProperty("profile", prof)
                f.addNumberProperty("sort", if (selected) 1 else 0)
            }
        }
        src.setGeoJson(FeatureCollection.fromFeatures(features))
    }

    // Cel poza drogą: od końca trasy do pinezki biegnie przerywana linia
    LaunchedEffect(mapStyle, shownRoute, shownWaypoints) {
        val st = mapStyle ?: return@LaunchedEffect
        val src = st.getSourceAs<GeoJsonSource>(MapLayers.TAIL_SOURCE) ?: return@LaunchedEffect
        val end = shownRoute?.points?.lastOrNull()
        val dest = shownWaypoints.lastOrNull()?.point
        if (end != null && dest != null && shownWaypoints.size >= 2 && RouteSlices.offRoadTail(end, dest)) {
            src.setGeoJson(LineString.fromLngLats(listOf(Point.fromLngLat(end.lon, end.lat), Point.fromLngLat(dest.lon, dest.lat))))
        } else {
            src.setGeoJson(FeatureCollection.fromFeatures(emptyList<Feature>()))
        }
    }

    // Szybsza trasa zaproponowana w czasie jazdy: szara linia z dymkiem „-N min” (przyjęcie: karta na dole ekranu)
    val altOffer = nav.altOffer
    LaunchedEffect(mapStyle, altOffer, nav.navigating, effectiveStyle) {
        val st = mapStyle ?: return@LaunchedEffect
        val lineSrc = st.getSourceAs<GeoJsonSource>(MapLayers.ALT_OFFER_SOURCE) ?: return@LaunchedEffect
        val labelSrc = st.getSourceAs<GeoJsonSource>(MapLayers.ALT_OFFER_LABEL_SOURCE) ?: return@LaunchedEffect
        val cur = nav.route
        if (!nav.navigating || altOffer == null || altOffer.route.points.size < 2) {
            lineSrc.setGeoJson(FeatureCollection.fromFeatures(emptyList<Feature>()))
            labelSrc.setGeoJson(FeatureCollection.fromFeatures(emptyList<Feature>()))
            return@LaunchedEffect
        }
        lineSrc.setGeoJson(
            LineString.fromLngLats(altOffer.route.points.map { Point.fromLngLat(it.lon, it.lat) })
        )
        val at = if (cur == null) null else withContext(Dispatchers.Default) {
            RouteBubbles.labelPoints(mapOf("alt" to altOffer.route, "cur" to cur))["alt"]
        }
        if (at == null) {
            labelSrc.setGeoJson(FeatureCollection.fromFeatures(emptyList<Feature>()))
            return@LaunchedEffect
        }
        st.addImage("alt-offer-img", RouteBubbles.bitmap(context, "−${altOffer.savingMin} min", "szybsza trasa",
            false, effectiveStyle == "dark", context.resources.displayMetrics.density))
        labelSrc.setGeoJson(Feature.fromGeometry(Point.fromLngLat(at.lon, at.lat)).also { it.addStringProperty("img", "alt-offer-img") })
    }

    // Płynny ruch: znacznik i kamera dochodzą do pozycji GPS w każdej klatce
    val frameGate = remember { FrameGate() }
    val lastPuckNs = remember { longArrayOf(0L) }
    // Przejechana trasa znika natychmiast: daleka część (od granicy co 60 m do mety, gradient) jest skracana tylko, gdy pojazd
    // przekroczy granicę, a krótki odcinek bliski (pojazd → granica, jednolity kolor) odświeżamy w każdej klatce (RouteNear)
    val nearState = remember { arrayOf<Any?>(null, null) }   // [0] styl, [1] ostatni kolor odcinka bliskiego
    fun updatePassedHead(st: Style, along: Double?) {
        val near = st.getSourceAs<GeoJsonSource>(MapLayers.PASSED_HEAD_SOURCE) ?: return
        val far = st.getSourceAs<GeoJsonSource>(ROUTE_SOURCE) ?: return
        val s0 = NavSession.state.value
        val r = s0.route
        val ctx = farCtx[0]
        if (nearState[0] !== st) { nearState[0] = st; farBoundary[0] = -1.0 }   // po przeładowaniu stylu warstwy są puste
        if (along == null || r == null || !s0.navigating || r.points.size < 2 || ctx == null || ctx.route !== r) {
            if (nearState[1] != null) {
                near.setGeoJson(FeatureCollection.fromFeatures(emptyList<Feature>()))
                nearState[1] = null
            }
            return
        }
        var cached = routeCum[0]
        if (cached == null || cached.first !== r) {
            cached = r to RouteSlices.cumulative(r.points)
            routeCum[0] = cached
        }
        val cum = cached.second
        val total = cum.last()
        if (total <= 0.0) return
        val b = RouteNear.boundary(along, total)
        if (b != farBoundary[0]) {
            farBoundary[0] = b
            val pts = RouteSlices.slice(r.points, cum, b, total)
            far.setGeoJson(
                if (pts.size >= 2) FeatureCollection.fromFeature(Feature.fromGeometry(LineString.fromLngLats(pts.map { Point.fromLngLat(it.lon, it.lat) })))
                else FeatureCollection.fromFeatures(emptyList<Feature>())
            )
            if (pts.size >= 2) RouteGradient.apply(st, RouteNear.remapStops(ctx.stops, total, b), 1.0, ctx.dark, traffic = ctx.traffic)
        }
        val seg = RouteSlices.slice(r.points, cum, along, b)
        if (seg.size >= 2) {
            near.setGeoJson(Feature.fromGeometry(LineString.fromLngLats(seg.map { Point.fromLngLat(it.lon, it.lat) })))
            val color = RouteGradient.solidColorAt(ctx.stops, (along + b) / 2.0 / total, ctx.dark, false, ctx.traffic)
            if (nearState[1] != color) {
                nearState[1] = color
                st.getLayer("route-near-line")?.setProperties(PropertyFactory.lineColor(color))
            }
        } else if (nearState[1] != null) {
            near.setGeoJson(FeatureCollection.fromFeatures(emptyList<Feature>()))
            nearState[1] = null
        }
    }
    val follower = remember {
        val gate = frameGate
        SmoothFollower frame@{ f ->
            lastFrame[0] = f
            // Bez kamery (swobodny ruch bez śledzenia) mapa się nie rusza, więc znacznik odświeżamy co ok. 33 ms (30 Hz) zamiast 60 Hz
            if (!f.moveCamera) {
                val nowNs = System.nanoTime()
                if (nowNs - lastPuckNs[0] < 30_000_000L) return@frame
                lastPuckNs[0] = nowNs
            }
            // Bez stylu mapy nic nie rysujemy i nie zapamiętujemy klatki (inaczej znacznik czekałby na kolejny odczyt GPS)
            if (mapStyle != null && !gate.changed(f)) return@frame
            val m = map
            mapStyle?.let { st ->
                // Pozycja i kierunek w jednej aktualizacji (kierunek jako właściwość „b” punktu,
                // warstwa obraca strzałkę sama) — o połowę mniej pracy mapy w każdej klatce.
                // „k” = czy kierunek jest wiarygodny (0: zamiast strzałki neutralny znacznik), „r” = promień koła dokładności
                st.getSourceAs<GeoJsonSource>(ME_SOURCE)?.setGeoJson(
                    Feature.fromGeometry(Point.fromLngLat(f.lon, f.lat)).also {
                        it.addNumberProperty("b", f.bearing)
                        it.addNumberProperty("k", if (f.bearingKnown) 1 else 0)
                        it.addNumberProperty("r", FollowerMath.accuracyRadiusFactor(f.accuracyM, f.lat))
                    }
                )
                // Budynki 3D wg faktycznego pochylenia kamery (przy ręcznie przesuniętej mapie nie ma co liczyć na tilt followera)
                val tiltNow = if (f.moveCamera || returning[0]) f.tilt else m?.cameraPosition?.tilt ?: 0.0
                buildingsOn[0] = FollowerMath.buildingsOn(buildingsOn[0], tiltNow)
                MapStyleTweaks.setBuildings(st, buildingsOn[0])
                // Przejechany ślad: odcinek między miejscem, do którego trasa jest już wyszarzona (gradient), a znacznikiem
                updatePassedHead(st, f.along)
            }
            if (f.moveCamera && m != null && !returning[0]) {
                m.moveCamera(
                    CameraUpdateFactory.newCameraPosition(
                        CameraPosition.Builder()
                            .target(LatLng(f.lat, f.lon))
                            .zoom(f.zoom).tilt(f.tilt).bearing(if (f.northUp) 0.0 else f.bearing)
                            .padding(f.padLeft, f.padTop, f.padRight, f.padBottom)
                            .build()
                    )
                )
                // Latarnia „Potem …” stoi przy bieżącym skręcie. Gdy skręt zostaje za pojazdem i wypada pod dolnym panelem
                // (pionowo), chowamy ją, żeby nie wystawała spod panelu; wraca, gdy znów jest nad panelem.
                val bp = beaconPoint[0]
                val st = mapStyle
                if (bp != null && st != null && mapView.height >= mapView.width && navPanelPx > 0) {
                    // Pod dolnym panelem albo pod górnymi kartami (manewr + baner prędkości + pasek fotoradaru).
                    // Dymek wystaje nad swoją kotwicę, stąd zapas: ok. 36% wysokości
                    val by = m.projection.toScreenLocation(bp).y
                    val hide = by > mapView.height - navPanelPx || by < mapView.height * 0.36f
                    // Latarnia dojechała do krawędzi ekranu (zakręt po lewej/prawej): przechodzi na stronę, na której się mieści
                    val bxy = m.projection.toScreenLocation(bp)
                    val cs = beaconSideRef[0]
                    val bw = beaconWidthRef[0]
                    if (cs != 0 && bw > 0f) {
                        val wv = mapView.width
                        val edgePx = 16f * context.resources.displayMetrics.density   // jak w BeaconPlacement: margines od krawędzi
                        val fitsRight = bxy.x + bw <= wv - maxOf(edgePx, 80f * context.resources.displayMetrics.density)
                        val fitsLeft = bxy.x - bw >= edgePx
                        val want = when {
                            cs == 1 && !fitsRight && fitsLeft -> -1
                            cs == -1 && !fitsLeft && fitsRight -> 1
                            else -> 0
                        }
                        val np = GeoPoint(bp.latitude, bp.longitude)
                        if (want != 0) {
                            beaconForced[0] = np to want
                            beaconSideRef[0] = want
                            beaconFlip++
                        }
                    }
                    if (hide != beaconHidden[0]) {
                        beaconHidden[0] = hide
                        st.getLayer("next-street")?.setProperties(
                            PropertyFactory.visibility(if (hide) Property.NONE else Property.VISIBLE)
                        )
                    }
                }
                // Plakietki fotoradarów: ta, której górna krawędź wchodziłaby pod górny stos kart (urwana w połowie),
                // jest ukryta; pojawia się w całości, gdy tylko cała mieści się pod stosem
                if (st != null && cameraPts.isNotEmpty() && mapView.height >= mapView.width && topStackPx > 0) {
                    val d = mapView.resources.displayMetrics.density
                    val limitY = (48f * d + topStackPx + 12f * d)
                    val tileH = 66f * d
                    // Histereza 24 dp: schowany wraca dopiero z zapasem, więc plakietka nie migocze na granicy
                    val wasHidden = cameraHidden[0].split(',').mapNotNull { it.toIntOrNull() }.toSet()
                    val vehicleAlong = NavSession.state.value.progress?.alongM
                    val hidden = cameraPts.indices.filter {
                        // Okno wokół pojazdu: dalekich radarów nie rzutujemy w każdej klatce (i tak nie ma ich w kadrze)
                        if (!CameraPlacement.inWindow(cameraAlong.getOrElse(it) { 0.0 }, vehicleAlong)) return@filter false
                        val top = m.projection.toScreenLocation(cameraPts[it]).y - tileH
                        CameraPlacement.hiddenUnderStack(top, limitY, it in wasHidden, 24f * d)
                    }
                    val key = hidden.joinToString(",")
                    if (key != cameraHidden[0]) {
                        cameraHidden[0] = key
                        (st.getLayer("camera-circle") as? SymbolLayer)?.setFilter(
                            if (hidden.isEmpty()) Expression.literal(true)
                            else Expression.all(*hidden.map { Expression.neq(Expression.get("i"), Expression.literal(it)) }.toTypedArray())
                        )
                    }
                }
            }
        }.also { fl -> fl.routeProjector = { a -> NavSession.pointAndBearingAt(a) } }
    }
    // Styl mapy gotowy (albo zmieniony): od razu pokaż znacznik w ostatniej znanej pozycji
    LaunchedEffect(mapStyle) {
        if (mapStyle != null) {
            frameGate.reset()
            follower.refresh()
        }
    }
    DisposableEffect(Unit) {
        follower.start()
        onDispose { follower.stop() }
    }

    /** Czy w ruchu swobodnym (bez trasy) kamera może śledzić pozycję: nic innego nie steruje teraz widokiem mapy. */
    fun freeCameraAllowed() = waypoints.isEmpty() && selectedPlace == null && screen == Screen.MAP && !drawMode &&
            movingIndex == null && poiCategory == null && openRide == null && shownRide == null

    /**
     * Animowany (ok. 600 ms) powrót kamery do pojazdu w trybie [mode]. W czasie animacji klatki followera nie ruszają
     * kamery (inaczej każda kolejna klatka anulowałaby animację), po jej końcu lub przerwaniu wracają do normalnej pracy.
     */
    fun animateToFollow(mode: FollowMode) {
        val m = map
        val fr = lastFrame[0]
        if (m == null || fr == null) return
        val release = {
            returning[0] = false
            frameGate.reset()
            follower.refresh()
        }
        returning[0] = true
        try {
            m.animateCamera(
                CameraUpdateFactory.newCameraPosition(
                    CameraPosition.Builder()
                        .target(LatLng(fr.lat, fr.lon))
                        .zoom(fr.zoom).tilt(if (mode == FollowMode.NORTH_UP) 0.0 else fr.tilt)
                        .bearing(if (mode == FollowMode.NORTH_UP) 0.0 else fr.bearing)
                        .padding(fr.padLeft, fr.padTop, fr.padRight, fr.padBottom)
                        .build()
                ),
                CameraReturn.RETURN_ANIM_MS,
                object : MapLibreMap.CancelableCallback {
                    override fun onFinish() = release()
                    override fun onCancel() = release()
                }
            )
        } catch (e: Exception) {
            release()
        }
    }

    /** Przycisk „Moja pozycja”: wyłączone → śledzenie z północą u góry → śledzenie z kierunkiem jazdy. */
    fun centerOnMe() {
        val loc = nav.location
        if (loc == null) {
            errorText = "Brak sygnału GPS"
            return
        }
        if (!freeCameraAllowed()) {
            moveCameraTo(loc, 15.0)   // planowanie trasy / karta miejsca: jednorazowe wyśrodkowanie, bez śledzenia
            return
        }
        val next = followMode.next()
        followMode = next
        lastInteractionMs[0] = android.os.SystemClock.uptimeMillis()
        animateToFollow(next)
    }

    /** Kompas w nawigacji: przełącza północ u góry / kierunek jazdy i zapamiętuje wybór. */
    fun toggleNavNorth() {
        val next = followMode.toggleCompass()
        followMode = next
        navNorthUp = next == FollowMode.NORTH_UP
        uiPrefs.edit().putBoolean(NAV_NORTH_UP_KEY, navNorthUp).apply()
        animateToFollow(next)
    }

    /** Powrót do śledzenia po ręcznym ruchu mapy: nawigacja po 8 s bezczynności albo gdy manewr jest bliżej niż 150 m. */
    LaunchedEffect(followMode, nav.navigating) {
        if (followMode.tracking) return@LaunchedEffect
        while (isActive) {
            delay(500)
            val st = NavSession.state.value
            val idle = android.os.SystemClock.uptimeMillis() - lastInteractionMs[0]
            if (idle < 300L) continue   // palec jeszcze na mapie
            val due = CameraReturn.due(st.navigating, idle, returnLimitMs[0], st.progress?.distanceToNextM ?: Double.MAX_VALUE, st.speedKmh)
            if (due && (st.navigating || freeCameraAllowed())) {
                val mode = if (st.navigating) FollowMode.forNavigation(navNorthUp) else FollowMode.HEADING
                followMode = mode
                animateToFollow(mode)
                break
            }
        }
    }

    // Własny przycisk północy (w nawigacji) zastępuje systemowy kompas, który i tak znikałby przy kierunku na północ
    LaunchedEffect(map, nav.navigating, followMode) {
        map?.uiSettings?.isCompassEnabled = !(nav.navigating || followMode == FollowMode.HEADING)
    }



    // Cel dla płynnego ruchu: pozycja, obrót i inteligentny zoom (jak w Mapach Google)
    // freeCam: w ruchu swobodnym kamera śledzi tylko wtedy, gdy nic innego nie steruje widokiem (patrz freeCameraAllowed)
    val freeCam = followMode.tracking && waypoints.isEmpty() && selectedPlace == null && screen == Screen.MAP &&
            !drawMode && movingIndex == null && poiCategory == null && openRide == null && shownRide == null
    // Klucze wolno zmienne restartują efekt; szybko zmienne pola GPS płyną przez snapshotFlow + collectLatest
    // (to samo anulowanie poprzedniego ruchu kamery co przy restarcie efektu), bez odświeżania całego MapScreen na każdy odczyt
    LaunchedEffect(nav.navigating, followMode, freeCam, topStackPx, cutoutLeftPx, settings.panelSize) {
        snapshotFlow { FollowInputs(nav.location, nav.bearing, nav.bearingKnown, nav.accuracyM, nav.speedKmh, nav.progress) }
            .collectLatest { inputs ->
            val loc = inputs.location ?: return@collectLatest
            if (!nav.navigating) {
                // Ruch swobodny: znacznik jedzie płynnie między odczytami od ok. 7,6 km/h (histereza w SmoothFollower), a na postoju
                // stoi w martwej strefie (dryf GPS go nie rusza). Czubek strzałki pokazuje kierunek jazdy, a gdy kierunek jest
                // niewiarygodny, rysujemy neutralny znacznik. Kamera (gdy śledzi) ma zoom z tabeli dróg bez manewrów.
                follower.setTarget(
                    // Pojazd niżej przy większej prędkości (więcej drogi przed nim), tylko gdy mapa obraca się z kierunkiem jazdy
                    // Pochylenie 3D takie samo jak na ekranie auta (przy północy u góry mapa zostaje płaska)
                    FollowFrame(loc.lat, loc.lon, nav.bearing, PhoneZoom.freeDrive(nav.speedKmh),
                        if (followMode == FollowMode.HEADING) navTilt(nav.speedKmh, Double.MAX_VALUE) else 0.0, 0.0,
                        if (freeCam && followMode == FollowMode.HEADING) mapView.height * PhoneZoom.freeDriveVehicleShift(nav.speedKmh) * 2.0 else 0.0,
                        0.0, 0.0,
                        moveCamera = freeCam,
                        speedMps = (nav.speedKmh ?: 0) / 3.6,
                        northUp = followMode != FollowMode.HEADING,
                        accuracyM = nav.accuracyM, bearingKnown = nav.bearingKnown)
                )
                return@collectLatest
            }
            // Pojazd 2 cm poniżej środka ekranu (w centymetrach fizycznych)
            val pxPerCm = (context.resources.displayMetrics.ydpi.takeIf { it > 0f } ?: 160f) / 2.54
            // Pionowo znacznik o ok. 2 cm niżej niż dotąd; poziomo bez zmian
            val portraitNow = mapView.height >= mapView.width
            var topPadding = pxPerCm * (if (portraitNow) 8.0 else 4.0)
            var bottomPadding = 0.0
            var leftPadding = 0.0
            if (!portraitNow && nav.navigating) {
                // Poziomo: znacznik na prawo od faktycznej prawej krawędzi lewej kolumny paneli (z wycięciem ekranu), patrz PanelPrefsLogic
                leftPadding = PanelPrefsLogic.landscapeLeftPadding(
                    mapView.width.toFloat(), PanelPrefsLogic.widthFraction(settings.panelSize), cutoutLeftPx.toFloat(), density.density
                ).toDouble()
                // Znacznik nisko (ok. 70% wysokości), żeby było widać jak najwięcej mapy przed nim: margines u góry = (2y − 1) · wysokość
                topPadding = mapView.height * (2.0 * NavTuning.LANDSCAPE_VEHICLE_Y - 1.0)
            }
            if (portraitNow && navPanelPx > 0 && nav.navigating) {
                // Pionowo: znacznik ok. 2,5 cm nad dolnym licznikiem, z widokiem drogi przed sobą
                val h = mapView.height.toDouble()
                bottomPadding = navPanelPx + with(density) { 40.dp.toPx() }.toDouble()
                val gap = pxPerCm * 2.5
                topPadding = (h - bottomPadding - 2 * gap).coerceAtLeast(0.0)
            }
            val toNext = nav.progress?.distanceToNextM ?: Double.MAX_VALUE
            val toCurve = nav.progress?.let { p -> if (p.nextCurve != null) p.distanceToCurveM else null } ?: Double.MAX_VALUE
            val verySharp = nav.progress?.nextCurve?.verySharp == true
            // Zoom jak w Mapach Google: z rodzaju drogi i prędkości, a przy manewrze kadrowanie zależne od CZASU do niego
            // (max(200 m, prędkość × 10 s)); zakręt liczy się tylko, gdy jest bardzo ostry
            // Wspólny wzór z Android Auto (navRoadZoom): domyślnie bez dodatkowego przybliżania przy manewrach
            val zoomForRoad = navRoadZoom(
                nav.speedKmh, nav.progress?.speedLimitKmh, toNext, toCurve, verySharp, nav.lanes,
                nav.progress?.nextInstruction?.sign, nav.progress?.nextInstruction?.text
            )
            // Telefon pokazuje mapę dalej niż tabela dróg (tabela jest dobrana pod widok auta): przesunięcie PHONE_ZOOM_OFFSET (-1,6)
            // stosujemy do wszystkich dróg naraz (pokrętło do strojenia: -0.3 = trochę dalej, +0.3 = trochę bliżej)
            val navZoomOffset = NavTuning.PHONE_ZOOM_OFFSET
            // Ostrzeżenie, pasy ruchu albo seria zakrętów zasłaniają górę mapy. Oddalamy tyle, by między pojazdem a dolną
            // krawędzią górnego stosu mieściło się tyle samo metrów drogi co bez nich (skala: metry/px ~ 2^-zoom).
            var coverComp = 0.0
            if (NavTuning.MANEUVER_ZOOM && portraitNow && nav.navigating && topStackBasePx > 0 && topStackPx > topStackBasePx) {
                val h = mapView.height.toDouble()
                val vehicleY = topPadding + (h - topPadding - bottomPadding) / 2.0
                val stackTop = with(density) { 40.dp.toPx() }.toDouble()                // pasek stanu + margines
                val freeBefore = vehicleY - (stackTop + topStackBasePx)
                val freeNow = freeBefore - (topStackPx - topStackBasePx)
                if (freeBefore > 100.0) coverComp = -kotlin.math.log2(freeBefore / freeNow.coerceAtLeast(freeBefore * 0.45))
            }
            val zoom = (zoomForRoad + navZoomOffset + coverComp).coerceIn(13.0, 20.5)
            // Widok 3D w nawigacji: pochylenie rośnie z prędkością (patrzysz dalej), przed manewrem wraca do 40°
            // Północ u góry (kompas) to płaska mapa; kierunek jazdy ma pochylenie zależne od prędkości
            val tilt = if (followMode == FollowMode.NORTH_UP) 0.0
                else navTilt(nav.speedKmh, if (verySharp) minOf(toNext, toCurve) else toNext)
            follower.setTarget(
                NavSession.snapToRoute(loc).let { snap ->
                    val routeBearing = NavSession.snappedBearing()
                    FollowFrame(snap.lat, snap.lon, routeBearing ?: nav.bearing, zoom, tilt, leftPadding, topPadding, 0.0, bottomPadding,
                        moveCamera = following, along = NavSession.snappedAlong(), routeGen = NavSession.currentRouteGen(),
                        speedMps = (nav.speedKmh ?: 0) / 3.6, northUp = followMode == FollowMode.NORTH_UP,
                        accuracyM = nav.accuracyM, bearingKnown = routeBearing != null || nav.bearingKnown)
                }
            )
    
    }
    }

    // Nazwa najbliższego przystanku pośredniego (np. „⛽ Shell”): skan punktów liczony tylko przy zmianie przystanku,
    // a nie przy każdym odczycie GPS (remember z kluczem stopIdx)
    val stopIdx by remember { derivedStateOf { nav.progress?.stopPointIndex ?: -1 } }
    val stopLabel = remember(stopIdx, nav.route, nav.waypoints) {
        stopIdx.takeIf { it >= 0 }
            ?.let { idx -> nav.route?.points?.getOrNull(idx) }
            ?.let { pt ->
                nav.waypoints.dropLast(1).minByOrNull { Geo.distance(it.point, pt) }
                    ?.takeIf { Geo.distance(it.point, pt) < 400.0 }?.label
            }
    }
    // Dodatki ekranu nawigacji (kompas, brak GPS / sieci, pominięcie przystanku, czas dojazdu z korkami)
    val hasStop by remember { derivedStateOf { nav.progress?.stopDistanceM != null } }
    // Dodatkowa linijka panelu jazdy (pola z Ustawień): odświeżana co 20 s, bo godzina i czas jazdy płyną
    val panelFieldSet = remember(settings.panelFields) { PanelInfo.parse(settings.panelFields) }
    var infoTick by remember { mutableLongStateOf(System.currentTimeMillis()) }
    val tripStartMs = remember(nav.navigating) { System.currentTimeMillis() }
    LaunchedEffect(nav.navigating, panelFieldSet.isEmpty()) {
        while (nav.navigating && panelFieldSet.isNotEmpty()) { infoTick = System.currentTimeMillis(); delay(20_000) }
    }
    // Komunikat błędu / informacji z nawigacji znika po 8 s (z wyjątkiem informacji o dojeździe do startu trasy)
    LaunchedEffect(nav.message) {
        val msg = nav.message ?: return@LaunchedEffect
        if (msg.startsWith("Dojedź do startu trasy")) return@LaunchedEffect
        delay(8000)
        if (NavSession.state.value.message == msg) NavSession.clearMessage()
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
        RecordingDoneDialog(
            track = track,
            onSaveGpx = {
                val stamp = java.time.LocalDateTime.now().toString().take(16).replace(':', '-').replace('T', '_')
                recordExportLauncher.launch("MapZ-przejazd-$stamp.gpx")
            },
            onDiscard = { NavSession.clearFinishedRecording() }
        )
    }

    // Aplikacja zamknięta w trakcie jazdy (np. ubity proces): proponujemy wznowienie do tego samego celu
    var resumeOffer by remember { mutableStateOf(NavSession.pendingResume()) }
    resumeOffer?.takeIf { !nav.navigating }?.let { offer ->
        ResumeNavigationDialog(
            destination = offer.remaining.last().label,
            onResume = {
                resumeOffer = null
                NavSession.resume(offer)
            },
            onDismiss = {
                resumeOffer = null
                NavSession.dismissResume()
            }
        )
    }

    // Potwierdzenie dodania stacji wybranej na mapie w czasie nawigacji
    pendingFuel?.let { (name, pt) ->
        FuelStopConfirmDialog(
            name = name,
            onAdd = {
                NavSession.addStop(pt, "⛽ $name")
                pendingFuel = null
            },
            onDismiss = { pendingFuel = null }
        )
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = drawerState.isOpen,
        drawerContent = {
            // Każda pozycja menu najpierw zamyka szufladę, potem wykonuje akcję
            fun menu(action: () -> Unit) {
                scope.launch { drawerState.close() }
                action()
            }
            MapDrawerContent(
                onSearch = { menu { openSearch(SearchPurpose.DESTINATION) } },
                onSaved = { menu { drawerOrigin = true; screen = Screen.SAVED } },
                onLibrary = { menu { drawerOrigin = true; screen = Screen.LIBRARY } },
                onRides = { menu { drawerOrigin = true; screen = Screen.RIDES } },
                onRecentRoutes = { menu { drawerOrigin = true; screen = Screen.RECENT_ROUTES } },
                onRecentPlaces = { menu { drawerOrigin = true; screen = Screen.RECENT_PLACES } },
                onRoundTrip = { menu { showRoundTrip = true } },
                onImportGpx = { menu { importGpx() } },
                onOffline = { menu { drawerOrigin = true; screen = Screen.OFFLINE } },
                onSettings = { menu { drawerOrigin = true; screen = Screen.SETTINGS } }
            )
        }
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AndroidView(factory = { mapView }, modifier = Modifier.fillMaxSize())

            // Przyciemnienie (jasne w motywie dziennym) pod paskiem stanu: zegar i ikony zawsze czytelne nad etykietami
            // mapy. Wysokość paska + 28 dp zapasu; gradient zostaje mocny przez cały pasek i wygasa dopiero pod nim.
            val statusBarH = with(density) { WindowInsets.statusBars.getTop(this).toDp() }
            val scrimBase = if (CockpitMode.light) Color.White else Color.Black
            Box(
                Modifier.align(Alignment.TopCenter).fillMaxWidth().height(statusBarH + 28.dp)
                    .background(Brush.verticalGradient(listOf(
                        scrimBase.copy(alpha = 0.7f), scrimBase.copy(alpha = 0.55f), Color.Transparent
                    )))
            )

            // Noc: winieta u dołu ekranu (pod dolnymi panelami), żeby karty „unosiły się” nad mapą; dzień bez zmian
            // Szkło: zaciemnienie od koloru ekranu do przezroczystego (u góry 330 dp, u dołu 170 dp), pod panelami;
            // daje wrażenie szronionego szkła nawet bez rozmycia tła
            if (CockpitMode.glass) {
                // Jasny motyw w nawigacji bez okienek: zaciemnienie trzyma się mocno dłużej (plateau), bo napisy leżą wprost
                // na mapie i etykiety ulic prześwitywały pod cyframi
                val plateau = CockpitMode.light && glassFrameless
                val sc = GlassTokens.scrim
                // Ekran poziomy ma tylko ok. 400-450 dp wysokości: stałe 400 + 270 dp zakrywało całą mapę, więc zaciemnienie
                // dostaje górny limit jako ułamek wysokości ekranu
                val screenH = LocalConfiguration.current.screenHeightDp.dp
                val topH = minOf(if (plateau) 400.dp else 330.dp, screenH * 0.45f)
                val botH = minOf(if (plateau) 270.dp else 170.dp, screenH * 0.30f)
                Box(
                    Modifier.align(Alignment.TopCenter).fillMaxWidth().height(topH)
                        .background(if (plateau) Brush.verticalGradient(0f to sc, 0.6f to sc.copy(alpha = sc.alpha * 0.95f), 1f to Color.Transparent)
                            else Brush.verticalGradient(listOf(sc, Color.Transparent)))
                )
                Box(
                    Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(botH)
                        .background(if (plateau) Brush.verticalGradient(0f to Color.Transparent, 0.4f to sc.copy(alpha = sc.alpha * 0.92f), 1f to sc)
                            else Brush.verticalGradient(listOf(Color.Transparent, sc)))
                )
            }

            if (!CockpitMode.light && !CockpitMode.glass) Box(
                Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(260.dp)
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.22f), Color.Black.copy(alpha = 0.45f))))
            )

            // Przełączanie ekranów: nowy ekran wchodzi z krótkim opóźnieniem, stary znika szybko (bez „skoku”)
            AnimatedContent(
                targetState = screen,
                modifier = Modifier.fillMaxSize(),
                transitionSpec = {
                    // Wejście na podekran: wsuwa się z prawej o ok. 1/12 szerokości; powrót na mapę: odjeżdża w prawo.
                    // Jedna krzywa (FastOutSlowIn) dla obu kierunków, więc ruch zawsze wygląda tak samo.
                    if (targetState != Screen.MAP) {
                        (fadeIn(tween(260, delayMillis = 40)) +
                                slideInHorizontally(tween(300, easing = FastOutSlowInEasing)) { it / 12 }) togetherWith
                                fadeOut(motionExit())
                    } else {
                        fadeIn(tween(220, delayMillis = 40)) togetherWith
                                (fadeOut(tween(200)) +
                                        slideOutHorizontally(tween(260, easing = FastOutSlowInEasing)) { it / 12 })
                    }
                },
                label = "screenSwitch"
            ) { shownScreen ->
                when (shownScreen) {
                    Screen.MAP -> {
                        Box(modifier = Modifier.fillMaxSize()) {
                            // Mały przełącznik koloru trasy w rogu (pod kompasem): krętość ↔ ruch (korki)
                            if (shownRouteForLine != null && settings.showTraffic && settings.tomtomKey.isNotBlank()) {
                                val colorModeSource = remember { MutableInteractionSource() }
                                Surface(
                                    onClick = {
                                        updateSettings(settings.copy(routeColorMode = if (trafficColors) "curves" else "traffic"))
                                    },
                                    shape = CockpitShape.Pill,
                                    color = Cockpit.Panel,
                                    border = BorderStroke(1.dp, Cockpit.Line),
                                    shadowElevation = 4.dp,
                                    interactionSource = colorModeSource,
                                    modifier = Modifier.align(Alignment.TopEnd).statusBarsPadding()
                                        .padding(top = 204.dp, end = 12.dp)
                                        .heightIn(min = 40.dp).pressScale(colorModeSource)
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                                        Text(if (trafficColors) "Ruch" else "Krętość", fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold, color = Cockpit.Text)
                                    }
                                }
                            }
                            AnimatedVisibility(
                                visible = nav.navigating,
                                enter = fadeIn(tween(MotionTokens.PANEL_MS, easing = MotionTokens.easing)) + slideInVertically(tween(MotionTokens.PANEL_MS, easing = MotionTokens.easing)) { -it / 8 },
                                exit = fadeOut(motionResize()) + slideOutVertically(motionResize()) { -it / 8 }
                            ) {
                                Box(modifier = Modifier.fillMaxSize()) {
                                    androidx.compose.runtime.CompositionLocalProvider(
                                        LocalPanelPrefs provides PanelPrefs(
                                            PanelPrefsLogic.widthFraction(settings.panelSize), PanelPrefsLogic.opacity(settings.panelOpacity))
                                    ) {
                                // infoLine i navExtras zależą od szybko zmiennych pól (etaMs, accuracyM): liczone tu, w zasięgu tego lambda,
                                // a nie w korzeniu MapScreen (inaczej odświeżałyby cały ekran przy każdym odczycie GPS)
                                    val infoLine = if (!nav.navigating || panelFieldSet.isEmpty()) null else {
                                        val bm = context.getSystemService(android.content.Context.BATTERY_SERVICE) as? android.os.BatteryManager
                                        val bat = bm?.getIntProperty(android.os.BatteryManager.BATTERY_PROPERTY_CAPACITY)?.takeIf { it in 0..100 }
                                        val clock = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()).format(java.util.Date(infoTick))
                                        PanelInfo.line(panelFieldSet, clock, bat, nav.accuracyM, infoTick - tripStartMs)
                                    }
                                    val navExtras = remember(followMode, nav.gpsStale, nav.online, nav.etaMs, hasStop, infoLine) {
                                        NavExtras(
                                            infoLine = infoLine,
                                            northUp = followMode == FollowMode.NORTH_UP,
                                            onToggleNorth = { toggleNavNorth() },
                                            gpsStale = nav.gpsStale,
                                            online = nav.online,
                                            etaMs = nav.etaMs,
                                            onSkipStop = if (hasStop) ({ NavSession.skipNextStop() }) else null
                                        )
                                    }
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
                                            // „Cała trasa” dopasowuje tylko pozostałą część od pozycji i po 10 s sama wraca do śledzenia
                                            returnLimitMs[0] = CameraReturn.OVERVIEW_IDLE_MS
                                            nav.route?.let { r ->
                                                val rest = RouteSlices.remaining(r.points, nav.progress?.alongM ?: 0.0, nav.location)
                                                fitToRoute(r.copy(points = rest))
                                            }
                                        },
                                        onRecenter = {
                                            val mode = FollowMode.forNavigation(navNorthUp)
                                            followMode = mode
                                            animateToFollow(mode)
                                        },
                                        onFuel = { findFuel() },
                                        onStop = { stopNavigation() },
                                        curveProfile = nav.curveProfile,
                                        night = effectiveStyle == "dark",
                                        recording = nav.recording,
                                        recordedM = nav.recordedM,
                                        onRecord = { NavSession.toggleRecording() },
                                        curveSeries = nav.curveSeries,
                                        corners = nav.corners,
                                        altitudeM = nav.altitudeM,
                                        lanes = nav.lanes,
                                        altSavingMin = nav.altOffer?.savingMin,
                                        onAcceptAlt = { NavSession.acceptAlternative() },
                                        onDismissAlt = { NavSession.dismissAlternative() },
                                        onPanelHeight = { navPanelPx = it },
                                        onTopStack = { h ->
                                            topStackPx = h
                                            if (h > 0 && (topStackBasePx == 0 || h < topStackBasePx)) topStackBasePx = h
                                        },
                                        // nazwa najbliższego przystanku pośredniego (np. „⛽ Shell”), żeby licznik wiedział, że to stacja
                                        stopLabel = stopLabel,
                                        trafficHindrance = nav.trafficHindrance,
                                        extras = navExtras,
                                        simSpeedKmh = nav.simSpeedKmh,
                                        onSimSpeed = { NavSession.setSimSpeed(it) }
                                    )
                                    }
                                    // Miejsce stuknięte na mapie w czasie jazdy: dodanie punktu pośredniego albo zmiana celu
                                    val navPlace = selectedPlace
                                    if (navPlace != null) {
                                        val landNav = orientationNow == android.content.res.Configuration.ORIENTATION_LANDSCAPE
                                        NavPlaceCard(
                                            place = navPlace,
                                            distanceFromMeM = nav.location?.let { Geo.distance(it, navPlace.point) },
                                            onAddStop = {
                                                NavSession.addStop(navPlace.point, navPlace.name)
                                                selectedPlace = null
                                            },
                                            onSetDestination = {
                                                NavSession.changeDestination(navPlace.point, navPlace.name)
                                                selectedPlace = null
                                            },
                                            onClose = { selectedPlace = null },
                                            modifier = Modifier
                                                .align(if (landNav) Alignment.BottomEnd else Alignment.BottomCenter)
                                                .then(if (landNav) Modifier.widthIn(max = 380.dp) else Modifier.fillMaxWidth())
                                                .navigationBarsPadding()
                                                .padding(
                                                    start = 8.dp, end = 8.dp,
                                                    bottom = if (landNav) 8.dp else with(density) { navPanelPx.toDp() } + 8.dp
                                                )
                                        )
                                    }
                                }
                            }
                            AnimatedVisibility(
                                visible = !nav.navigating,
                                enter = fadeIn(tween(MotionTokens.PANEL_MS, easing = MotionTokens.easing)) + slideInVertically(tween(MotionTokens.PANEL_MS, easing = MotionTokens.easing)) { it / 8 },
                                exit = fadeOut(motionResize())
                            ) {
                                Box(modifier = Modifier.fillMaxSize()) {
                                    // Podsumowanie po dojechaniu: mała karta w rogu (nie zasłania mapy)
                                    nav.tripSummary?.let { trip ->
                                        TripSummaryCard(
                                            trip = trip,
                                            onExportGpx = {
                                                val safe = trip.destination.replace(Regex("[^A-Za-z0-9ąćęłńóśźżĄĆĘŁŃÓŚŹŻ_ -]"), "")
                                                summaryGpxLauncher.launch("MapZ-$safe.gpx")
                                            },
                                            onClose = { NavSession.dismissTripSummary() },
                                            modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding()
                                                .padding(horizontal = 12.dp, vertical = 16.dp)
                                        )
                                    }
                                    // ---------- Góra ----------
                                    // Zapisany przejazd na mapie: pasek z przyciskiem „Ukryj”
                                    AnimatedVisibility(
                                        visible = shownRide != null && waypoints.isEmpty() && selectedPlace == null,
                                        enter = fadeIn(motionEnter()) + scaleIn(motionEnter(), initialScale = 0.9f),
                                        exit = fadeOut(motionExit()) + scaleOut(motionExit(), targetScale = 0.9f),
                                        modifier = Modifier.align(Alignment.BottomStart).navigationBarsPadding()
                                            .padding(start = 12.dp, bottom = 84.dp)
                                    ) {
                                        val hideRideSource = remember { MutableInteractionSource() }
                                        Surface(
                                            onClick = { shownRide = null },
                                            shape = CockpitShape.Pill,
                                            color = Cockpit.Panel,
                                            border = BorderStroke(1.dp, Cockpit.Line),
                                            shadowElevation = 6.dp,
                                            interactionSource = hideRideSource,
                                            modifier = Modifier.heightIn(min = 48.dp).pressScale(hideRideSource)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.padding(start = 16.dp, end = 12.dp, top = 8.dp, bottom = 8.dp)
                                            ) {
                                                Text("Przejazd na mapie · Ukryj", fontSize = 14.sp,
                                                    fontWeight = FontWeight.SemiBold, color = Cockpit.Text)
                                                Spacer(Modifier.width(6.dp))
                                                Icon(AppIcon.Close, contentDescription = null,
                                                    tint = Cockpit.TextDim, modifier = Modifier.size(16.dp))
                                            }
                                        }
                                    }
                                    // Wysokość nad poziomem morza (lewy dół, podczas oglądania mapy)
                                    // Panel jazdy bez trasy (jak w aucie): prędkość, limit, droga i miejscowość, godzina, wysokość, kierunek
                                    val freeLoc = nav.location
                                    // Podczas karty podsumowania panel jazdy jest ukryty: leżał pod nią i zasłaniał jej przycisk (eksport GPX)
                                    if (freeLoc != null && waypoints.isEmpty() && !drawMode && selectedPlace == null && nav.tripSummary == null) {
                                        val limitSource = remember { FreeDriveLimitSource(scope) }
                                        var freeInfo by remember { mutableStateOf(FreeDriveInfo()) }
                                        // Limit z serwera (/match z krótkiego śladu GPS): pytanie dopiero w ruchu, ważny przez chwilę
                                        LaunchedEffect(freeLoc, nav.speedKmh) {
                                            limitSource.onLocation(freeLoc, nav.speedKmh, nav.online, android.os.SystemClock.uptimeMillis()) {
                                                freeInfo = freeInfo.copy(limitKmh = limitSource.limitKmh)
                                            }
                                            if (freeInfo.limitKmh != limitSource.limitKmh) freeInfo = freeInfo.copy(limitKmh = limitSource.limitKmh)
                                        }
                                        // Droga i miejscowość z cech kafli; co 2 s, bo kafle doładowują się po ustawieniu kamery
                                        val freeLocNow by rememberUpdatedState(freeLoc)
                                        LaunchedEffect(map) {
                                            while (isActive) {
                                                val m = map
                                                if (m != null && mapStyle != null) {
                                                    try {
                                                        val read = readFreeDriveMap(m, freeLocNow, density.density, mapView.width.toFloat(), mapView.height.toFloat())
                                                        // Gdy w kadrze nie ma żadnej nazwy, zostaje ostatnia znana (zamiast migania panelu)
                                                        freeInfo = freeInfo.copy(road = read.road, place = read.place ?: freeInfo.place)
                                                    } catch (e: Exception) {
                                                        // chwilowy błąd zapytania do mapy: panel zostaje ze starymi wartościami
                                                    }
                                                }
                                                delay(2000)
                                            }
                                        }
                                        FreeDrivePanel(
                                            speedKmh = nav.speedKmh,
                                            limitKmh = freeInfo.limitKmh,
                                            road = freeInfo.road,
                                            place = freeInfo.place,
                                            altitudeM = nav.altitudeM,
                                            bearing = nav.bearing,
                                            bearingKnown = nav.bearingKnown,
                                            minuteNow = minuteNow,
                                            modifier = Modifier.align(Alignment.BottomStart).navigationBarsPadding()
                                                .padding(start = 12.dp, bottom = 40.dp)
                                        )
                                    }
                                    Box(modifier = Modifier
                                        .align(if (landPlan) Alignment.TopStart else Alignment.TopCenter)
                                        .then(if (landPlan) Modifier.width(panelW) else Modifier)
                                        .animateContentSize(motionResize())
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
                                                onSaved = { drawerOrigin = false; screen = Screen.SAVED },
                                                onRecent = { drawerOrigin = false; screen = Screen.RECENT_ROUTES },
                                                onRoundTrip = { showRoundTrip = true },
                                                onImportGpx = { importGpx() },
                                                onDrawRoute = {
                                                    selectedPlace = null
                                                    waypoints.clear()
                                                    drawMode = true
                                                },
                                                activeCategory = poiCategory,
                                                onCategory = { searchCategory(it) },
                                                showCategoryChips = settings.showCategoryChips && nav.tripSummary == null,   // chipsy nie nachodzą na kartę podsumowania
                                                recent = recentPlaces.take(3),
                                                collapsed = chipsCollapsed,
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
                                                onProfile = {
                                                    if (importedTrack == null) {
                                                        if (it != profile) hapticFeedback.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
                                                        profile = it
                                                    }
                                                },
                                                onOptions = { showOptions = true },
                                                movingIndex = movingIndex,
                                                onStartMove = { i -> setPointIndex = i; openSearch(SearchPurpose.SET_POINT) },
                                                onMove = { from, to -> moveWaypoint(from, to) }
                                            )
                                        }
                                    }

                                    // ---------- Dół ----------
                                    // Okrągłe przyciski (nagrywanie, moja pozycja, „jedź”):
                                    // pionowo nad dolnym panelem, poziomo przy prawej krawędzi ekranu
                                    val mapButtons: @Composable () -> Unit = {
                                        Column(horizontalAlignment = Alignment.End) {
                                            RecordButton(nav.recording, nav.recordedM, { NavSession.toggleRecording() },
                                                if (CockpitMode.glass) panelColor(PanelKind.Pill) else Cockpit.Panel)
                                            Spacer(Modifier.height(12.dp))
                                            MapRoundButton(onClick = { centerOnMe() }, hint = "Moja pozycja") {
                                                Icon(AppIcon.Locate, contentDescription = "Moja pozycja",
                                                    tint = Cockpit.Accent)
                                            }
                                            AnimatedVisibility(
                                                visible = waypoints.isEmpty() && selectedPlace == null,
                                                enter = fadeIn(motionEnter()) + scaleIn(motionEnter(), initialScale = 0.8f),
                                                exit = fadeOut(motionExit()) + scaleOut(motionExit(), targetScale = 0.8f)
                                            ) {
                                                Column(horizontalAlignment = Alignment.End) {
                                                    Spacer(Modifier.height(12.dp))
                                                    MapRoundButton(
                                                        onClick = { openSearch(SearchPurpose.DESTINATION) },
                                                        size = 52,   // mniejsza, żeby nie konkurowała z wyszukiwarką; strzałka (cel) różni się od celownika (moja pozycja)
                                                        color = Cockpit.AccentFill,
                                                        hint = "Dokąd jedziemy?"
                                                    ) {
                                                        Icon(AppIcon.Navigate, contentDescription = "Dokąd jedziemy?",
                                                            tint = Cockpit.OnAccent, modifier = Modifier.size(24.dp))
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    // Podczas karty podsumowania po dojechaniu przyciski (nagrywanie, moja pozycja, „dokąd jedziemy”) są ukryte
                                    val summaryShown = nav.tripSummary != null
                                    if (landPlan && !summaryShown) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.BottomEnd)
                                                .navigationBarsPadding()
                                                .padding(end = 16.dp, bottom = 20.dp)
                                        ) {
                                            mapButtons()
                                        }
                                    }
                                    Column(
                                        modifier = Modifier
                                            .align(if (landPlan) Alignment.BottomStart else Alignment.BottomCenter)
                                            .then(if (landPlan) Modifier.width(panelW) else Modifier.fillMaxWidth())
                                            .navigationBarsPadding()
                                            .padding(start = 8.dp, end = 8.dp, bottom = 8.dp)
                                            .animateContentSize(motionResize())
                                            .onSizeChanged { bottomPanelPx = it.height },
                                        horizontalAlignment = Alignment.End
                                    ) {
                                        // Pionowo: przy rozwiniętym panelu trasy przyciski (nagrywanie, moja pozycja) schowane,
                                        // bo wędrowałyby w górę i zasłaniały panel z punktami
                                        val sheetExpanded = selectedPlace == null && waypoints.isNotEmpty() &&
                                                !sheetCollapsed && route != null
                                        AnimatedVisibility(
                                            visible = !landPlan && !sheetExpanded && !summaryShown,
                                            enter = fadeIn(motionEnter()),
                                            exit = fadeOut(motionExit())
                                        ) {
                                            Box(modifier = Modifier.padding(end = 8.dp, bottom = 12.dp)) {
                                                mapButtons()
                                            }
                                        }

                                        val place = selectedPlace
                                        val cat = poiCategory
                                        if (place == null && cat != null && waypoints.isEmpty() && !drawMode) {
                                            PanelEnter("poi") { PoiPanel(
                                                category = cat,
                                                places = poiResults.toList(),
                                                loading = poiLoading,
                                                error = poiError,
                                                from = nav.location,
                                                onPick = { p -> rememberPlace(p); showPlace(p) },
                                                onClose = { closeCategory() }
                                            ) }
                                        } else if (place != null) {
                                            PanelEnter("place") { PlaceCard(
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
                                                onClose = { selectedPlace = null },
                                                onSetDestination = { setDestination(place) }
                                            ) }
                                        } else if (waypoints.isNotEmpty()) {
                                            PanelEnter("directions") { DirectionsSheet(
                                                collapsed = sheetCollapsed,
                                                onToggleCollapse = { sheetCollapsed = !sheetCollapsed },
                                                route = route,
                                                profile = profile,
                                                loading = loading,
                                                errorText = errorText,
                                                onRetry = { routeRetry++ },
                                                onSuggestFastest = if (importedTrack == null) ({ profile = "auto" }) else null,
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
                                            ) }
                                        } else if (errorText != null || nav.message != null) {
                                            PanelEnter("message") { BottomPanel {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Text(errorText ?: nav.message ?: "", fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
                                                        color = Cockpit.Danger, modifier = Modifier.weight(1f))
                                                    if (errorText != null) {
                                                        Text("Zamknij", fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
                                                            color = Cockpit.Accent,
                                                            modifier = Modifier.heightIn(min = 48.dp).clickable { errorText = null }
                                                                .padding(horizontal = 12.dp)
                                                                .wrapContentHeight(Alignment.CenterVertically))
                                                    }
                                                }
                                            } }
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

                            // Pasek stacji: mały i nisko, nad dolnymi panelami, żeby nie zasłaniał mapy (także w czasie jazdy)
                            // Wjeżdża i znika płynnie; układ (położenie, szerokość) jest na kontenerze animacji
                            val lowerPanelDp = with(density) { (if (nav.navigating) navPanelPx else bottomPanelPx).toDp() }
                            AnimatedVisibility(
                                visible = showFuel,
                                enter = fadeIn(tween(MotionTokens.PANEL_MS, easing = MotionTokens.easing)) + slideInVertically(tween(MotionTokens.PANEL_MS, easing = MotionTokens.easing)) { it / 2 },
                                exit = fadeOut(motionExit()) + slideOutVertically(motionExit()) { it / 2 },
                                modifier = if (landPlan)
                                    Modifier.align(Alignment.BottomEnd).navigationBarsPadding()
                                        .width((cfgPlan.screenWidthDp * 0.44f).dp).padding(end = 96.dp, bottom = 10.dp)
                                else
                                    Modifier.align(Alignment.BottomCenter).navigationBarsPadding()
                                        .fillMaxWidth().padding(start = 8.dp, end = 8.dp,
                                            // Stałe miejsce: nigdy wyżej niż tuż pod paskiem stanu (wysoki dolny panel wypychał pigułkę w pasek)
                                            bottom = (lowerPanelDp + 18.dp).coerceAtMost((cfgPlan.screenHeightDp.dp - statusBarH - 200.dp).coerceAtLeast(0.dp)))
                            ) {
                                FuelStrip(
                                    stations = if (nav.navigating) nav.fuel else planFuel,
                                    loading = if (nav.navigating) nav.fuelLoading else planFuelLoading,
                                    error = if (nav.navigating) nav.fuelError else planFuelError,
                                    alongM = if (nav.navigating) nav.progress?.alongM ?: 0.0 else 0.0,
                                    onPick = { addFuelStop(it) },
                                    onRetry = { findFuel(force = true) },
                                    onDismiss = { showFuel = false },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    Screen.SEARCH -> SearchScreen(
                        tomtomKey = settings.tomtomKey,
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
                        onBack = { backFromMenuScreen() }
                    )

                    Screen.RECENT_ROUTES -> RecentRoutesScreen(
                        routes = recentRoutes,
                        onPick = { loadSavedRoute(it) },
                        onClear = { storage.clearRecentRoutes(); recentRoutes.clear() },
                        onBack = { backFromMenuScreen() }
                    )

                    Screen.RECENT_PLACES -> RecentPlacesScreen(
                        places = recentPlaces,
                        onPick = { showPlace(it) },
                        onClear = { storage.clearRecentPlaces(); recentPlaces.clear() },
                        onBack = { backFromMenuScreen() }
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
                        onBack = { backFromMenuScreen() }
                    )

                    Screen.RIDES -> RidesScreen(
                        rides = rides,
                        loading = ridesLoading,
                        onOpen = { ride ->
                            openRide = ride
                            screen = Screen.RIDE_DETAIL
                        },
                        onBack = { backFromMenuScreen() }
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
                                offline.download("Obszar $stamp", bounds, 14.0, "auto")
                            }
                        },
                        onDownloadRoute = {
                            route?.let { r ->
                                if (r.points.size >= 2) {
                                    val bounds = LatLngBounds.Builder()
                                        .includes(r.points.map { LatLng(it.lat, it.lon) }).build()
                                    offline.download("Trasa: ${waypoints.lastOrNull()?.label ?: ""}", bounds, 14.0, "auto")
                                }
                            }
                        },
                        onDownloadNetherlands = {
                            offline.download("Holandia", LatLngBounds.from(53.7, 7.3, 50.7, 3.2), 12.0, "auto")
                        },
                        onBack = { backFromMenuScreen() }
                    )

                    Screen.SETTINGS -> SettingsScreen(
                        settings = settings,
                        voiceOptions = remember(shownScreen) { NavSession.voiceOptions() },
                        onTestVoice = { NavSession.testVoice(it) },
                        onSettingsChange = { updateSettings(it) },
                        onClearRoutes = { storage.clearRecentRoutes(); recentRoutes.clear() },
                        onClearPlaces = { storage.clearRecentPlaces(); recentPlaces.clear() },
                        onBack = { backFromMenuScreen() }
                    )
                }
            }
        }
    }
    }
}

/** Szybko zmienne wejścia kamery śledzącej (patrz LaunchedEffect z snapshotFlow w MapScreen). */
private data class FollowInputs(
    val location: GeoPoint?, val bearing: Double, val bearingKnown: Boolean,
    val accuracyM: Float?, val speedKmh: Int?, val progress: NavProgress?
)

/** Prosty stan ekranu mapy (bez zależności od ustawień i pamięci): jedno remember w MapScreen. */
private class MapUiState {
    val favorites = mutableStateListOf<Place>()
    val recentPlaces = mutableStateListOf<Place>()
    val recentRoutes = mutableStateListOf<SavedRoute>()
    var screen by mutableStateOf(Screen.MAP)
    var searchPurpose by mutableStateOf(SearchPurpose.DESTINATION)
    var drawerOrigin by mutableStateOf(false)   // ekran otwarto z menu bocznego: „wstecz” wraca do menu
    var showOptions by mutableStateOf(false)
    var showRoundTrip by mutableStateOf(false)
    var showFuel by mutableStateOf(false)
    var routes by mutableStateOf<Map<String, RouteResult>>(emptyMap())
    var importedTrack by mutableStateOf<RouteResult?>(null) // dokładny ślad z GPX
    var loading by mutableStateOf(false)
    var errorText by mutableStateOf<String?>(null)
    var routeRetry by mutableStateOf(0)   // zmiana wartości ponownie liczy trasę po błędzie
    var pendingStart by mutableStateOf(false)
    var planFuel by mutableStateOf<List<FuelStation>>(emptyList())
    var planFuelLoading by mutableStateOf(false)
    var viewFuel by mutableStateOf<List<FuelStation>>(emptyList())   // stacje z kafelków mapy w widocznym obszarze
    var cameraIdleTick by mutableStateOf(0)                          // zmienia się po każdym zatrzymaniu mapy
    var planFuelError by mutableStateOf<String?>(null)
    val planFuelGen = IntArray(1)   // numer wersji planu: odrzuca spóźnione wyniki stacji
    val planPending = HashMap<String, kotlinx.coroutines.Deferred<RouteResult>>()   // liczone w tle
    var planFitKey by mutableStateOf("")
    val planCache = HashMap<String, RouteResult>()   // trasy już wyznaczone dla bieżącego planu, po rodzaju
    var planCacheKey by mutableStateOf("")            // punkty + opcje, dla których cache jest ważny
    var loopInfo by mutableStateOf<Pair<Int, String>?>(null)   // długość (km) i rodzaj ostatniej pętli
    var movingIndex by mutableStateOf<Int?>(null)              // punkt czekający na nowe miejsce na mapie
    var setPointIndex by mutableStateOf<Int?>(null)            // punkt wpisywany w wyszukiwarce
    var drawnPts by mutableStateOf<List<GeoPoint>>(emptyList())  // punkty ostatniej ręcznie narysowanej trasy (kierunek jazdy z kolejności punktów)
    var drawMode by mutableStateOf(false)                      // własna trasa: stuknięcia dodają punkty
    var poiCategory by mutableStateOf<PoiCategory?>(null)
    val poiResults = mutableStateListOf<Place>()
    var poiLoading by mutableStateOf(false)
    var poiError by mutableStateOf<String?>(null)
    val library = mutableStateListOf<SavedRoute>()
    var showSaveRoute by mutableStateOf(false)
    var routeElevation by mutableStateOf<List<Pair<Double, Double>>>(emptyList())
    var rides by mutableStateOf<List<Ride>>(emptyList())
    var ridesLoading by mutableStateOf(false)
    var openRide by mutableStateOf<Ride?>(null)
    var shownRide by mutableStateOf<List<GeoPoint>?>(null)
    var pendingRideExport by mutableStateOf<Ride?>(null)
    var sheetCollapsed by mutableStateOf(true)                 // dolny panel trasy: domyślnie uproszczony (czas, dystans, Start)
    var topPanelPx by mutableStateOf(0)                         // wysokość górnego panelu
    var navPanelPx by mutableStateOf(0)                         // wysokość licznika w nawigacji
    var topStackPx by mutableStateOf(0)                         // wysokość górnego stosu (karta + pasy + ostrzeżenia)
    var topStackBasePx by mutableStateOf(0)                     // najmniejsza dotąd widziana (sama karta manewru)
    var bottomPanelPx by mutableStateOf(0)                      // wysokość dolnego panelu
    var pendingFuel by mutableStateOf<Pair<String, GeoPoint>?>(null)  // stacja wybrana na mapie w nawigacji
    val loops = mutableStateListOf<SavedRoute>()
    var weather by mutableStateOf<List<WeatherPoint>>(emptyList())
    var planIncidents by mutableStateOf<List<TrafficIncident>>(emptyList())
    var roundTripLoading by mutableStateOf(false)
    var map by mutableStateOf<MapLibreMap?>(null)
    var mapStyle by mutableStateOf<Style?>(null)
    // Start jak w aucie: kamera śledzi pojazd w widoku 3D (kierunek jazdy), a nie płaska mapa z północą u góry
    var followMode by mutableStateOf(FollowMode.HEADING)
    var chipsCollapsed by mutableStateOf(false)                       // skróty nad mapą chowają się na czas przesuwania mapy
    val returning = booleanArrayOf(false)        // trwa animowany powrót do śledzenia: klatki followera nie nadpisują kamery
    val lastFrame = arrayOfNulls<FollowFrame>(1) // ostatnia klatka followera (cel animowanego powrotu)
    val farCtx = arrayOfNulls<FarRouteCtx>(1)    // trasa, przystanki gradientu i kolory dla dalekiej części
    var centeredOnStart by mutableStateOf(false)
    val lastDrawnRoute = arrayOfNulls<RouteResult>(1)
    val beaconPoint = arrayOfNulls<LatLng>(1)
    val beaconHidden = booleanArrayOf(false)
    val beaconSideRef = intArrayOf(0)            // strona, po której latarnia jest teraz narysowana (1 = w prawo, -1 = w lewo)
    val beaconWidthRef = floatArrayOf(0f)
    val beaconForced = arrayOfNulls<Pair<GeoPoint, Int>>(1)   // strona wymuszona, gdy punkt dojechał do krawędzi ekranu
    var beaconFlip by mutableIntStateOf(0)
    val cameraPts = mutableListOf<LatLng>()          // położenia fotoradarów na mapie (do ukrywania ściętych plakietek)
    val cameraAlong = mutableListOf<Double>()        // położenie każdego radaru wzdłuż trasy (okno widoczności)
    val cameraHidden = arrayOf("")                 // aktualnie ukryte indeksy (klucz, by nie ustawiać filtra co klatkę)
    var routeLabelPoints by mutableStateOf<Map<String, GeoPoint>>(emptyMap())
    var routeDups by mutableStateOf<Set<String>>(emptySet())   // warianty praktycznie identyczne z najszybszym (pokrycie > 95%)
    val buildingsOn = booleanArrayOf(false)
    val routeCum = arrayOfNulls<Pair<RouteResult, DoubleArray>>(1)
}
