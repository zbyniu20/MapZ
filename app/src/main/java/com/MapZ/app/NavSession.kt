package com.MapZ.app

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Bundle
import android.os.Looper
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Serce nawigacji. Działa niezależnie od ekranu telefonu:
 * GPS, prowadzenie, głos, przeliczanie trasy i symulacja są tutaj.
 * Telefon i Android Auto tylko czytają stan i wydają polecenia.
 * Dzięki temu nawigacja działa przy zablokowanym telefonie i gdy uruchomisz ją z samochodu.
 */
object NavSession {

    data class State(
        val navigating: Boolean = false,
        val arrived: Boolean = false,
        val progress: NavProgress? = null,
        val route: RouteResult? = null,
        val waypoints: List<Waypoint> = emptyList(),
        val stopsAhead: List<GeoPoint> = emptyList(),   // przystanki pośrednie jeszcze przed nami (bez celu), w kolejności jazdy
        val profile: String = "kreta",
        val location: GeoPoint? = null,
        val bearing: Double = 0.0,
        val speedKmh: Int? = null,
        // Jakość pozycji i sieci (wspólne dla telefonu i auta): wypełnia NavSession
        val accuracyM: Float? = null,          // dokładność ostatniego odczytu GPS w metrach (null = nieznana)
        val bearingKnown: Boolean = false,     // czy kierunek jazdy jest wiarygodny (false = strzałki nie pokazujemy)
        val gpsStale: Boolean = false,         // brak świeżego odczytu GPS (tunel, zasłonięte niebo)
        val online: Boolean = true,            // czy jest połączenie z siecią
        val rerouting: Boolean = false,
        val planning: Boolean = false,
        val message: String? = null,
        val voiceOn: Boolean = true,
        val voiceMode: String = "all",
        val simulate: Boolean = false,
        val simSpeedKmh: Int = 60,             // prędkość jazdy w trybie testowym (suwak na ekranie nawigacji)
        // Ostrzeżenia (zakręty, fotoradary) i stacje paliw na trasie
        val hazardText: String? = null,
        val hazardKind: String? = null,        // "curve", "camera", "section"
        val hazardDistanceM: Double = 0.0,
        val sectionActive: Boolean = false,
        val cameras: List<SpeedCamera> = emptyList(),
        val fuel: List<FuelStation> = emptyList(),
        val fuelLoading: Boolean = false,
        val fuelError: String? = null,
        // Korki i utrudnienia (TomTom)
        val incidents: List<TrafficIncident> = emptyList(),
        val ndwHazards: List<TrafficIncident> = emptyList(),   // wypadki, pojazdy i przeszkody z NDW (Holandia)
        val trafficDelaySec: Int = 0,
        val delayNote: String? = null,  // opóźnienie po przeliczeniu trasy
        val curveLine: List<GeoPoint> = emptyList(),  // odcinek zakrętu przed nami (do podświetlenia)
        val curveColor: String = "#FFB300",
        val curveProfile: List<CurvePoint> = emptyList(),   // pas zakrętów: 2 km przed Tobą
        val turnArrows: List<Pair<GeoPoint, Double>> = emptyList(),  // skręty przed Tobą (punkt, kierunek)
        val maneuverLine: List<GeoPoint> = emptyList(),              // strzałka manewru na drodze (jak w Mapach Google)
        val maneuverHead: Pair<GeoPoint, Double>? = null,            // grot tej strzałki (punkt, kierunek)
        // Nagrywanie przejazdu
        val recording: Boolean = false,
        val recordedM: Double = 0.0,
        val recordStartMs: Long = 0L,
        val finishedRecording: List<Pair<GeoPoint, Long>>? = null,   // gotowe nagranie czekające na zapis
        val curveSeries: CurveSeries? = null,                         // najbliższy zakręt lub seria zakrętów
        val altitudeM: Double? = null,                                // wysokość nad poziomem morza
        val lanes: List<Lane>? = null,                                // pasy ruchu przed manewrem (z OSM)
        val altOffer: AltOffer? = null                                // propozycja szybszej trasy
    ) {
        /** Korki i utrudnienia przed nami (jak czerwony czas w Mapach Google). */
        private val aheadIncidents: List<TrafficIncident>
            get() { val a = progress?.alongM ?: return emptyList(); return incidents.filter { it.alongM > a } }

        /** Opóźnienie z korków przed nami (ms): doliczamy je do czasu dojazdu. */
        val trafficAheadDelayMs: Long get() = aheadIncidents.sumOf { it.delaySec } * 1000L

        /** Jedyny czas do celu (ms) dla wszystkich ekranów i powiadomienia: czas z trasy i tempa jazdy plus opóźnienie z korków. */
        val etaMs: Long get() = (progress?.remainingTimeMs ?: 0L) + trafficAheadDelayMs

        /** Czy na trasie przed nami są korki, zamknięcia albo inne utrudnienia: czas dojazdu na czerwono. */
        val trafficHindrance: Boolean
            get() = aheadIncidents.any { it.jam || it.closure || it.delaySec >= 60 } || ndwHazards.isNotEmpty()
    }

    private const val OFF_ROUTE_M = 40.0          // dalej niż tyle od trasy = zjechałeś z trasy
    private const val OFF_ROUTE_FAR_M = 120.0     // dalej niż tyle: przeliczamy od razu, już po pierwszym odczycie
    private const val REROUTE_PAUSE_MS = 5_000L   // minimalny odstęp między przeliczeniami
    private const val SIM_SPEED_MS = 16.7         // prędkość symulacji: ok. 60 km/h
    private const val POSITION_LEAD_S = 1.2       // kompensacja opóźnienia GPS i animacji znacznika
    private const val RESUME_MAX_AGE_MS = 6 * 3_600_000L  // starszej niż 6 godzin nawigacji nie proponujemy wznowić
    private const val MANUAL_START_M = 100.0     // trasa rysowana ręcznie: tak blisko pierwszego punktu zaczyna się nawigacja

    private val _state = MutableStateFlow(State())
    val state: StateFlow<State> = _state

    private lateinit var app: Context
    private lateinit var storage: AppStorage
    private var voice: SpeechOut? = null
    private var locationManager: LocationManager? = null
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    private var engine: NavigationEngine? = null
    private val etaTracker = EtaTracker()   // korekta czasu dojazdu o rzeczywiste tempo jazdy
    private var planner = AnnouncementPlanner()
    private val remaining = mutableListOf<GeoPoint>()   // pozostałe przystanki i cel
    private var offRouteCount = 0
    private var lastRerouteMs = 0L
    // Ręcznie narysowana trasa: nawigacja zaczyna od pierwszego zaznaczonego punktu (nie od Twojej pozycji)
    // i nie przelicza trasy od Twojej pozycji, dopóki nie dojedziesz do tego startu.
    private var manualRoute = false
    private var manualStarted = true
    private var lastApproachText: String? = null
    private var overLimitCount = 0
    private var lastSpeedWarnMs = 0L
    private var simJob: Job? = null
    private var rerouteJob: Job? = null   // trwające przeliczanie trasy: kończymy je przy stop() i nowym starcie

    private val announcedCurves = mutableSetOf<Double>()
    private val announcedCameras = mutableSetOf<Double>()
    private var arrivalStopScheduled = false
    private var nearEndSince = 0L      // od kiedy jesteśmy mniej niż ARRIVE_NEAR_M od celu (0 = nie jesteśmy)
    private var fuelJob: Job? = null
    private var fuelRoute: RouteResult? = null     // trasa, dla której mamy (lub liczymy) stacje
    private var fuelCoveredToM = 0.0               // do jakiej odległości od startu trasy stacje są już wczytane
    private var cameraJob: Job? = null
    private var trafficJob: Job? = null
    private var ndwJob: Job? = null
    private val announcedIncidents = mutableSetOf<String>()
    private var curveKeyShown: Double? = null
    private var wetRoad = false
    private val avoidedClosures = mutableListOf<GeoPoint>()

    private var uiVisible = false
    private var carVisible = false
    private var gpsOn = false
    private var gpsIntervalMs = 0L
    private val recorded = mutableListOf<Pair<GeoPoint, Long>>()
    private var lastFixForBearing: GeoPoint? = null
    private var lastSnapBearing: Double? = null
    private var lastSnapAlong: Double? = null

    // Ustawienia trzymane w pamięci: odczyt GPS nie czyta ich z dysku (2 razy na sekundę)
    @Volatile
    private var settingsCache: AppSettings? = null
    private fun settings(): AppSettings = settingsCache ?: storage.loadSettings().also { settingsCache = it }

    // Ostatnie przyciągnięcie do trasy: ekran telefonu i auta biorą gotowy wynik zamiast liczyć go ponownie
    private var snapIn: GeoPoint? = null
    private var snapOut: GeoPoint? = null
    private var snapGen = -1
    private var routeGen = 0

    /** Miejsce znacznika na trasie (metry od startu) albo null poza trasą. */
    fun snappedAlong(): Double? = lastSnapAlong
    fun currentRouteGen(): Int = routeGen

    /** Punkt trasy i kierunek drogi w tym miejscu (uśredniony na ok. 18 m, żeby obrót był płynny). */
    fun pointAndBearingAt(along: Double): Pair<GeoPoint, Double>? {
        val eng = engine ?: return null
        val a = along.coerceIn(0.0, eng.totalM)
        val back = eng.pointAlong((a - 6.0).coerceAtLeast(0.0))
        val ahead = eng.pointAlong((a + 12.0).coerceAtMost(eng.totalM))
        val brg = if (Geo.distance(back, ahead) > 1.0) Geo.bearing(back, ahead) else eng.bearingAlong(a)
        return eng.pointAlong(a) to brg
    }
    private var lastProfileAlong = -1e9

    /**
     * Kierunek jazdy bez „skakania”: z GPS tylko przy pewnym odczycie i prędkości powyżej ok. 11 km/h,
     * w innym razie z przesunięcia o co najmniej 8 m. Na postoju kierunek się nie zmienia.
     */
    private fun movementBearing(location: Location, here: GeoPoint): Double? {
        val reliable = location.hasBearing() && location.speed > 2f &&
                (android.os.Build.VERSION.SDK_INT < 26 || !location.hasBearingAccuracy() ||
                        location.bearingAccuracyDegrees < 25f)
        val prev = lastFixForBearing
        if (reliable) {
            lastFixForBearing = here
            return location.bearing.toDouble()
        }
        if (prev == null) {
            lastFixForBearing = here
            return null
        }
        if (Geo.distance(prev, here) >= 8.0) {
            lastFixForBearing = here
            return Geo.bearing(prev, here)
        }
        return null
    }

    /** Kierunek drogi w miejscu znacznika (podczas jazdy po trasie), albo null poza trasą. */
    fun snappedBearing(): Double? = lastSnapBearing

    /** Propozycja szybszej trasy, gdy na obecnej jest korek. */
    data class AltOffer(val route: RouteResult, val savingMin: Int)

    private val recordedExtra = mutableListOf<Pair<Double?, Double?>>()   // (wysokość, prędkość) dla punktów nagrania
    private val laneCache = mutableMapOf<String, List<Lane>?>()
    private val viaAlongs = mutableListOf<Double>()   // gdzie na trasie leżą kolejne punkty pośrednie (metry od startu)

    /** Położenie punktów pośrednich na trasie (bez celu), do zaliczania ich po przejechaniu. */
    private fun recomputeViaAlongs(route: RouteResult) {
        viaAlongs.clear()
        if (remaining.size <= 1) return
        val measure = NavigationEngine(route, computeCurves = false)
        for (i in 0 until remaining.size - 1) {
            val pr = measure.update(remaining[i])
            viaAlongs.add(if (pr.distanceToRouteM < 200.0) measure.totalM - pr.remainingM else Double.MAX_VALUE)
        }
    }
    private val laneLoading = mutableSetOf<String>()
    private var altDismissedMs = 0L

    private var gpsFixMs = 0L
    private var altSmoothed: Double? = null

    /** Wspólna obsługa odczytu pozycji (z systemowego GPS-u albo z Fused Location Provider). */
    private fun onFix(location: Location) {
        if (simJob?.isActive == true) return // w symulacji ignorujemy prawdziwy GPS
        gpsFixMs = System.currentTimeMillis()
        val here = GeoPoint(location.latitude, location.longitude)
        val s = if (location.hasSpeed()) (location.speed * 3.6f).toInt() else null
        handleLocation(here, movementBearing(location, here), s)
        handleAltitude(location)
    }

    // --- Fused provider systemu (Android 12+): GPS + Wi-Fi + sieć komórkowa + czujniki ruchu, bez dodatkowych bibliotek ---
    private var fusedActive = false
    private var fusedBroken = false   // po błędzie wracamy do systemowego GPS-u (do końca działania procesu)

    private val fusedListener = object : LocationListener {
        override fun onLocationChanged(location: Location) = onFusedFix(location)
        override fun onProviderEnabled(provider: String) {}
        override fun onProviderDisabled(provider: String) {}
        @Deprecated("Wymagane tylko na starszych Androidach")
        override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
    }

    /** Uruchamia fused provider. Zwraca false, gdy się nie da (wtedy działa systemowy GPS i sieć jak dotąd). */
    @SuppressLint("MissingPermission")
    private fun startFused(intervalMs: Long): Boolean {
        val manager = locationManager ?: return false
        if (fusedBroken || android.os.Build.VERSION.SDK_INT < 31) return false
        return try {
            if (!manager.isProviderEnabled(LocationManager.FUSED_PROVIDER)) return false
            // Wysoka dokładność (jak dotychczasowy GPS): bez tego fused wybiera oszczędny tryb i gubi precyzję na zakrętach
            val request = android.location.LocationRequest.Builder(intervalMs)
                .setQuality(android.location.LocationRequest.QUALITY_HIGH_ACCURACY)
                .build()
            manager.requestLocationUpdates(LocationManager.FUSED_PROVIDER, request, ContextCompat.getMainExecutor(app), fusedListener)
            fusedActive = true
            true
        } catch (e: Throwable) {
            fusedBroken = true
            fusedActive = false
            false
        }
    }

    private fun stopFused() {
        if (!fusedActive) return
        try { locationManager?.removeUpdates(fusedListener) } catch (e: Throwable) { }
        fusedActive = false
    }

    /** Odczyt z Fused: w nawigacji pomijamy słabe odczyty z sieci (tunel, wąskie ulice), gdy dopiero co mieliśmy dobry. */
    private fun onFusedFix(location: Location) {
        val weak = location.hasAccuracy() && location.accuracy > 80f
        if (_state.value.navigating && weak && System.currentTimeMillis() - gpsFixMs < 10_000L) return
        onFix(location)
    }

    private val listener = object : LocationListener {
        override fun onLocationChanged(location: Location) = onFix(location)

        override fun onProviderEnabled(provider: String) {}
        override fun onProviderDisabled(provider: String) {}

        @Deprecated("Wymagane tylko na starszych Androidach")
        override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
    }

    /**
     * Zapasowe źródło pozycji (sieć komórkowa i Wi-Fi): używane tylko poza nawigacją,
     * gdy GPS nie podał pozycji od 8 sekund (np. w budynku albo zaraz po uruchomieniu).
     */
    private val netListener = object : LocationListener {
        override fun onLocationChanged(location: Location) {
            if (simJob?.isActive == true) return
            if (_state.value.navigating) return
            if (System.currentTimeMillis() - gpsFixMs < 8000L) return
            handleLocation(GeoPoint(location.latitude, location.longitude), null, null)
        }

        override fun onProviderEnabled(provider: String) {}
        override fun onProviderDisabled(provider: String) {}

        @Deprecated("Wymagane tylko na starszych Androidach")
        override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
    }

    /** Wysokość nad poziomem morza (wygładzona, bo GPS podaje ją z wahaniami). */
    private fun handleAltitude(location: Location) {
        if (android.os.Build.VERSION.SDK_INT >= 34 && location.hasMslAltitude()) {
            applyAltitude(location.mslAltitudeMeters)
            return
        }
        if (!location.hasAltitude()) return
        if (android.os.Build.VERSION.SDK_INT >= 34) {
            // GPS podaje wysokość nad elipsoidą; Android przelicza ją na wysokość nad poziomem morza
            val copy = Location(location)
            scope.launch(Dispatchers.IO) {
                try {
                    android.location.altitude.AltitudeConverter().addMslAltitudeToLocation(app, copy)
                    if (copy.hasMslAltitude()) {
                        val m = copy.mslAltitudeMeters
                        withContext(Dispatchers.Main) { applyAltitude(m) }
                    }
                } catch (e: Exception) {
                    // brak danych do przeliczenia: wysokość się nie zmienia
                }
            }
        } else {
            // Starsze Androidy: przybliżona poprawka dla Holandii (ok. 43 m różnicy elipsoida–morze)
            applyAltitude(location.altitude - 43.0)
        }
    }

    private fun applyAltitude(m: Double) {
        val prev = altSmoothed
        val next = if (prev == null) m else prev + (m - prev) * 0.3
        altSmoothed = next
        update { it.copy(altitudeM = next) }
    }

    // =================================================================
    // Uruchomienie i GPS
    // =================================================================

    /** Wywoływane przy starcie aplikacji i przy starcie Android Auto. Bezpieczne do wielokrotnego wywołania. */
    fun init(context: Context, speech: SpeechOut? = null) {
        if (::app.isInitialized) return
        app = context.applicationContext
        storage = AppStorage(app)
        voice = speech ?: VoiceGuide(app)   // [speech]: podstawiony głos (testy, urządzenie bez TTS)
        locationManager = app.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val s = storage.loadSettings().also { settingsCache = it }
        voice?.setPreferredVoice(s.voiceName)
        RouteApi.serverKey = s.serverKey
        wetRoad = s.wetRoad
        _state.value = _state.value.copy(voiceOn = s.voiceOn, voiceMode = s.voiceMode, simulate = s.simulate, profile = s.defaultProfile)
        updateGps()
    }

    /** Lista polskich głosów do wyboru w ustawieniach. */
    fun voiceOptions(): List<Pair<String, String>> = voice?.voiceOptions() ?: emptyList()

    fun testVoice(name: String) {
        voice?.setPreferredVoice(name)
        voice?.speak("Za 300 metrów skręć w prawo. Uwaga, ostry zakręt w lewo.")
    }

    /** Ekran telefonu jest widoczny: GPS potrzebny także bez nawigacji. */
    fun setUiVisible(visible: Boolean) {
        uiVisible = visible
        updateGps()
    }

    /** Aplikacja jest otwarta na ekranie samochodu. */
    fun setCarVisible(visible: Boolean) {
        carVisible = visible
        updateGps()
    }

    /** Włącza GPS tylko wtedy, gdy jest potrzebny (oszczędza baterię). */
    @SuppressLint("MissingPermission")
    fun updateGps() {
        val manager = locationManager ?: return
        val need = uiVisible || carVisible || _state.value.navigating || _state.value.recording
        // Pozycja w czasie rzeczywistym: w nawigacji każdy odczyt, poza nią co sekundę
        val wanted = if (_state.value.navigating) 500L else 1000L
        if (need && hasPermission()) {
            if (gpsOn && gpsIntervalMs != wanted) {
                manager.removeUpdates(listener)
                manager.removeUpdates(netListener)
                stopFused()
                gpsOn = false
            }
            if (!gpsOn) {
                try {
                    val last = manager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                        ?: manager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                    if (last != null && _state.value.location == null) {
                        update { it.copy(location = GeoPoint(last.latitude, last.longitude)) }
                    }
                    // Główne źródło: Fused Location Provider. Gdy go nie ma (brak Usług Google Play) albo zawiedzie,
                    // działa dotychczasowy układ: systemowy GPS, a sieć komórkowa i Wi-Fi jako zapas.
                    if (!startFused(wanted)) {
                        manager.requestLocationUpdates(
                            LocationManager.GPS_PROVIDER, wanted, 0f, listener, Looper.getMainLooper()
                        )
                        if (manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                            manager.requestLocationUpdates(
                                LocationManager.NETWORK_PROVIDER, 2000L, 0f, netListener, Looper.getMainLooper()
                            )
                        }
                    }
                    gpsOn = true
                    gpsIntervalMs = wanted
                } catch (e: Exception) {
                    update { it.copy(message = userErrorText(e, "GPS niedostępny")) }
                }
            }
        } else if (!need && gpsOn) {
            manager.removeUpdates(listener)
            manager.removeUpdates(netListener)
            stopFused()
            gpsOn = false
        }
    }

    private fun hasPermission(): Boolean =
        ContextCompat.checkSelfPermission(app, Manifest.permission.ACCESS_FINE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(app, Manifest.permission.ACCESS_COARSE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED

    /** Zmiana ustawień w telefonie (głos, tryb testowy). */
    fun applySettings(s: AppSettings) {
        settingsCache = s
        voice?.setPreferredVoice(s.voiceName)
        RouteApi.serverKey = s.serverKey
        wetRoad = s.wetRoad
        if (!s.showTraffic) update { it.copy(incidents = emptyList(), ndwHazards = emptyList(), trafficDelaySec = 0) }
        update { it.copy(voiceOn = s.voiceOn, voiceMode = s.voiceMode, simulate = s.simulate) }
        if (!s.showFuel) update { it.copy(fuel = emptyList()) }
        if (!s.cameraWarnings) update { it.copy(cameras = emptyList()) }
    }

    /** Wyciszenie / przywrócenie głosu (przycisk w nawigacji i w aucie). */
    fun toggleVoice() {
        val current = storage.loadSettings()
        val mode = if (current.voiceMode == "off") "all" else "off"
        val s = current.copy(voiceMode = mode, voiceOn = mode != "off")
        storage.saveSettings(s)
        settingsCache = s
        update { it.copy(voiceOn = s.voiceOn, voiceMode = mode) }
    }

    fun clearMessage() = update { it.copy(message = null) }

    // =================================================================
    // Nawigacja
    // =================================================================

    /** Start nawigacji gotową trasą (z telefonu albo z podglądu tras w samochodzie). */
    fun start(route: RouteResult, waypoints: List<Waypoint>, profile: String, manualStart: Boolean = false) {
        val s = storage.loadSettings().also { settingsCache = it }
        val loc = _state.value.location
        if (!s.simulate && loc == null) {
            update { it.copy(message = "Czekam na sygnał GPS… Wyjdź na zewnątrz albo włącz tryb testowy.") }
            return
        }

        // Zapis w historii
        if (waypoints.size >= 2) {
            storage.addRecentRoute(
                SavedRoute(
                    name = "${waypoints.first().label} → ${waypoints.last().label}",
                    waypoints = waypoints,
                    profile = profile,
                    distanceM = route.distanceM,
                    timeMs = route.timeMs,
                    savedAt = System.currentTimeMillis()
                )
            )
        }

        rerouteJob?.cancel()   // stare przeliczanie nie może nadpisać nowej trasy
        rerouteJob = null
        engine = NavigationEngine(route)
        etaTracker.reset()
        routeGen++
        planner = AnnouncementPlanner()
        lastProfileAlong = -1e9
        lastSnapBearing = null
        remaining.clear()
        // Jeśli jesteś daleko od startu trasy, nawigacja najpierw doprowadzi Cię do startu
        val farFromStart = !s.simulate && loc != null && waypoints.isNotEmpty() &&
                Geo.distance(loc, waypoints.first().point) > 150
        val points = waypoints.map { it.point }
        // Trasa rysowana ręcznie: pierwszy punkt to start (nie cel dojazdu), więc zostaje poza listą pozostałych punktów
        manualRoute = manualStart && waypoints.size >= 2
        manualStarted = !manualRoute || s.simulate      // w trybie testowym symulacja rusza od razu od startu trasy
        lastApproachText = null
        remaining.addAll(if (farFromStart && !manualRoute) points else points.drop(1))
        recomputeViaAlongs(route)
        offRouteCount = 0
        lastRerouteMs = 0L
        overLimitCount = 0

        update {
            it.copy(
                navigating = true, arrived = false, progress = null, route = route,
                waypoints = waypoints, stopsAhead = remaining.dropLast(1).toList(), profile = profile, rerouting = false, planning = false,
                message = null, simulate = s.simulate, voiceOn = s.voiceOn, voiceMode = s.voiceMode
            )
        }
        announcedCurves.clear()
        announcedCameras.clear()
        announcedIncidents.clear()
        avoidedClosures.clear()
        update {
            it.copy(hazardText = null, hazardKind = null, sectionActive = false, cameras = emptyList(),
                fuel = emptyList(), incidents = emptyList(), ndwHazards = emptyList(), trafficDelaySec = 0)
        }
        loadExtras(route)
        persistActive()
        say("Nawigacja rozpoczęta")
        if (!androidx.core.app.NotificationManagerCompat.from(app).areNotificationsEnabled()) {
            update {
                it.copy(message = "Powiadomienia MapZ są wyłączone. Włącz je w ustawieniach telefonu, " +
                        "żeby widzieć nawigację na ekranie blokady.")
            }
        }
        NavForegroundService.start(app)
        updateGps()
        if (s.simulate) startSimulation() else stopSimulation()
    }

    /** Wyznacza trasę i od razu rusza (np. cel wybrany w samochodzie). */
    fun planAndStart(waypoints: List<Waypoint>, profile: String) {
        update { it.copy(planning = true, message = null) }
        scope.launch {
            try {
                val avoid = settings().avoid
                val r = withContext(Dispatchers.IO) { RouteApi.route(waypoints.map { it.point }, profile, avoid) }
                update { it.copy(planning = false) }
                start(r, waypoints, profile)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                update { it.copy(planning = false, message = userErrorText(e, "Nie udało się wyznaczyć trasy")) }
            }
        }
    }

    /**
     * Pętla z aktualnej pozycji z powrotem do startu (np. wybrana w samochodzie): wyznacza ją i od razu rusza.
     * Gdy wokół jest woda lub brak dróg, próbuje krótszej pętli (60% długości, do 10 km), jak ekran telefonu.
     */
    fun startLoop(distanceKm: Int, profile: String) {
        val here = _state.value.location
        if (here == null) {
            update { it.copy(message = "Czekam na sygnał GPS… Pętla ruszy z Twojej pozycji.") }
            return
        }
        update { it.copy(planning = true, message = null) }
        scope.launch {
            try {
                val avoid = settings().avoid
                val seed = System.currentTimeMillis() % 100_000
                var usedKm = distanceKm
                val loop = withContext(Dispatchers.IO) {
                    var km = distanceKm
                    var found: RouteResult? = null
                    while (found == null) {
                        try {
                            found = RouteApi.roundTrip(here, km * 1000, seed, profile, avoid)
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
                // Punkty pośrednie na pętli (jak na telefonie): po zjechaniu z trasy przeliczanie prowadzi przez nie z powrotem
                val eng = NavigationEngine(loop, computeCurves = false)
                val waypoints = buildList {
                    add(Waypoint(here, "Moja pozycja"))
                    listOf(0.2, 0.4, 0.6, 0.8).forEachIndexed { i, f -> add(Waypoint(eng.pointAlong(eng.totalM * f), "Pętla ${i + 1}")) }
                    add(Waypoint(here, "Meta (start pętli)"))
                }
                update { it.copy(planning = false) }
                start(loop, waypoints, profile)
                if (usedKm != distanceKm) {
                    update { it.copy(message = "Z tego miejsca nie ma dość dróg na $distanceKm km — pętla $usedKm km") }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                update { it.copy(planning = false, message = userErrorText(e, "Nie udało się wyznaczyć pętli")) }
            }
        }
    }

    /** Jedź do miejsca z aktualnej pozycji. */
    fun navigateTo(place: Place, profile: String? = null) {
        val here = _state.value.location
        if (here == null && !settings().simulate) {
            update { it.copy(message = "Brak sygnału GPS") }
            return
        }
        val start = here ?: place.point
        planAndStart(
            listOf(Waypoint(start, MY_POSITION_LABEL), Waypoint(place.point, place.name)),
            profile ?: settings().defaultProfile
        )
    }

    /** Jedź zapisaną trasą ("Ostatnie trasy"). */
    fun startSaved(saved: SavedRoute) {
        val here = _state.value.location
        val points = saved.waypoints.mapIndexed { i, w ->
            if (i == 0 && w.label == MY_POSITION_LABEL && here != null) Waypoint(here, MY_POSITION_LABEL) else w
        }
        planAndStart(points, saved.profile)
    }

    // =================================================================
    // Nagrywanie przejazdu
    // =================================================================

    /** Przycisk nagrywania: start albo stop (po stopie nagranie czeka na zapis jako GPX). */
    fun toggleRecording() {
        if (_state.value.recording) stopRecording() else startRecording()
    }

    fun startRecording() {
        recorded.clear()
        recordedExtra.clear()
        update { it.copy(recording = true, recordedM = 0.0, recordStartMs = System.currentTimeMillis(), finishedRecording = null) }
        _state.value.location?.let {
            recorded.add(it to System.currentTimeMillis())
            recordedExtra.add(altSmoothed to null)
        }
        updateGps()
        NavForegroundService.start(app)
    }

    fun stopRecording() {
        val track = recorded.toList()
        val extra = recordedExtra.toList()
        recorded.clear()
        recordedExtra.clear()
        // Zapis przejazdu w aplikacji (lista „Przejazdy”, statystyki)
        if (track.size >= 2) {
            val ride = Ride(
                id = track.first().second.toString(),
                name = "Przejazd",
                points = track.mapIndexed { i, (p, t) ->
                    RidePoint(p.lat, p.lon, t, extra.getOrNull(i)?.first, extra.getOrNull(i)?.second)
                }
            )
            scope.launch(Dispatchers.IO) {
                try { RideStore.save(app, ride) } catch (e: Exception) { }
            }
        }
        update { it.copy(recording = false, finishedRecording = if (track.size >= 2) track else null) }
        updateGps()
        if (!_state.value.navigating) NavForegroundService.stop(app)
    }

    /** Po zapisie albo odrzuceniu nagrania. */
    fun clearFinishedRecording() = update { it.copy(finishedRecording = null) }

    /**
     * Pozycja pojazdu przyciągnięta do trasy, gdy jedziesz po niej.
     * Dzięki temu znacznik nie skacze na boki od szumu GPS.
     */
    fun snapToRoute(p: GeoPoint): GeoPoint {
        val eng = engine ?: return p
        if (!_state.value.navigating) return p
        val cached = snapOut
        if (cached != null && p == snapIn && snapGen == routeGen) return cached
        val out = snapWith(eng, p, eng.update(p))
        snapIn = p
        snapOut = out
        snapGen = routeGen
        return out
    }

    private fun snapWith(eng: NavigationEngine, p: GeoPoint, pr: NavProgress): GeoPoint {
        if (pr.distanceToRouteM >= 40.0) {
            lastSnapBearing = null
            lastSnapAlong = null
            return p
        }
        // Odczyt GPS jest zawsze trochę spóźniony (opóźnienie odbiornika + płynne dojście znacznika ok. 1 s).
        // Przy prędkości przesuwamy znacznik do przodu wzdłuż trasy o drogę przejechaną w tym czasie,
        // żeby na skrzyżowaniu był tam, gdzie naprawdę jesteś.
        val speedMs = (_state.value.speedKmh ?: 0) / 3.6
        val lead = if (speedMs > 4.0) speedMs * POSITION_LEAD_S else 0.0
        val along = eng.totalM - pr.remainingM + lead
        // Strzałka wskazuje dokładnie wzdłuż drogi (kierunek odcinka trasy kilka metrów dalej)
        lastSnapAlong = along
        lastSnapBearing = if (speedMs > 1.5) pointAndBearingAt(along)?.second else lastSnapBearing
        return eng.pointAlong(along)
    }

    /** Zapisuje pozostałe punkty trasy, żeby po ubiciu procesu można było wznowić jazdę. */
    private fun persistActive() {
        val st = _state.value
        if (!st.navigating || remaining.isEmpty()) return
        val labelled = remaining.map { p ->
            val w = st.waypoints.minByOrNull { Geo.distance(it.point, p) }
            Waypoint(p, if (w != null && Geo.distance(w.point, p) < 50.0) w.label else "Cel")
        }
        storage.saveActiveNav(ActiveNav(labelled, st.profile, System.currentTimeMillis()))
    }

    /** Niedokończona nawigacja z poprzedniego uruchomienia (nie starsza niż 6 godzin) albo null. */
    fun pendingResume(): ActiveNav? {
        if (!::storage.isInitialized || _state.value.navigating) return null
        val a = storage.loadActiveNav() ?: return null
        if (System.currentTimeMillis() - a.savedAt > RESUME_MAX_AGE_MS) {
            storage.saveActiveNav(null)
            return null
        }
        return a
    }

    /** Użytkownik nie chce wznawiać: kasujemy zapis. */
    fun dismissResume() {
        if (::storage.isInitialized) storage.saveActiveNav(null)
    }

    /** Wznawia jazdę: trasa z bieżącej pozycji przez pozostałe punkty do celu. */
    fun resume(a: ActiveNav) {
        val here = _state.value.location
        if (here == null && !settings().simulate) {
            update { it.copy(message = "Czekam na sygnał GPS… Nawigacja ruszy z Twojej pozycji.") }
            return
        }
        val from = here ?: a.remaining.first().point
        planAndStart(listOf(Waypoint(from, MY_POSITION_LABEL)) + a.remaining, a.profile)
    }

    fun stop() {
        stopSimulation()
        storage.saveActiveNav(null)   // jazda zakończona przez użytkownika albo dojazd: nie ma czego wznawiać
        rerouteJob?.cancel()
        rerouteJob = null
        engine = null
        manualRoute = false
        manualStarted = true
        lastApproachText = null
        remaining.clear()
        fuelJob?.cancel()
        cameraJob?.cancel()
        trafficJob?.cancel()
        ndwJob?.cancel()
        update {
            it.copy(navigating = false, arrived = false, progress = null, route = null,
                rerouting = false, planning = false, hazardText = null, hazardKind = null,
                sectionActive = false, cameras = emptyList(), fuel = emptyList(),
                incidents = emptyList(), ndwHazards = emptyList(), trafficDelaySec = 0, lanes = null, altOffer = null)
        }
        laneCache.clear()
        laneLoading.clear()
        if (!_state.value.recording) NavForegroundService.stop(app)
        updateGps()
    }

    /**
     * Dodaje przystanek (np. stację paliw) w czasie jazdy.
     * Przystanek trafia we właściwe miejsce trasy, a trasa przelicza się od razu.
     */
    fun addStop(point: GeoPoint, label: String) {
        val st = _state.value
        if (!st.navigating) return
        val route = st.route ?: return
        val from = st.location ?: return
        if (manualRoute && !manualStarted) {
            update { it.copy(message = "Przystanek dodasz po dojechaniu do startu trasy") }
            return
        }

        val measure = NavigationEngine(route, computeCurves = false)
        val stopAlong = measure.totalM - measure.update(point).remainingM
        var index = remaining.size - 1
        for (i in remaining.indices) {
            val along = measure.totalM - measure.update(remaining[i]).remainingM
            if (along > stopAlong) {
                index = i
                break
            }
        }
        remaining.add(index.coerceAtLeast(0), point)

        val wps = st.waypoints.toMutableList()
        wps.add((wps.size - 1).coerceAtLeast(0), Waypoint(point, label))
        update { it.copy(waypoints = wps, stopsAhead = remaining.dropLast(1).toList()) }
        persistActive()

        say("Dodano przystanek")
        reroute(from, force = true)
    }

    // =================================================================
    // Wnętrze
    // =================================================================

    private fun handleLocation(p: GeoPoint, bearing: Double?, speed: Int?) {
        val st = _state.value
        var next = st.copy(location = p, bearing = bearing ?: st.bearing, speedKmh = speed)

        // Nagrywanie przejazdu: punkt co najmniej co 5 m
        if (st.recording) {
            val last = recorded.lastOrNull()?.first
            if (last == null || Geo.distance(last, p) >= 5.0) {
                val add = if (last == null) 0.0 else Geo.distance(last, p)
                recorded.add(p to System.currentTimeMillis())
                recordedExtra.add(altSmoothed to speed?.toDouble())
                next = next.copy(recordedM = st.recordedM + add)
            }
        }
        val eng = engine
        if (!st.navigating || st.arrived || eng == null) {
            _state.value = next
            return
        }

        // Trasa rysowana ręcznie, a Ty jesteś jeszcze daleko od jej początku: nie liczymy postępu ani nie przeliczamy trasy,
        // tylko pokazujemy odległość do startu. Nawigacja ruszy po dojechaniu na ok. 100 m od pierwszego punktu.
        if (manualRoute && !manualStarted) {
            val first = st.waypoints.firstOrNull()?.point
            val d = if (first != null) Geo.distance(p, first) else 0.0
            if (d > MANUAL_START_M) {
                val text = "Dojedź do startu trasy: ${formatDistanceShort(d)}"
                val changed = text != lastApproachText
                lastApproachText = text
                _state.value = next.copy(progress = null, rerouting = false, message = if (changed) text else st.message)
                return
            }
            manualStarted = true
            lastApproachText = null
            offRouteCount = 0
            lastRerouteMs = System.currentTimeMillis()
            planner = AnnouncementPlanner()
            next = next.copy(message = null)
            say("Początek trasy")
        }

        val planned = eng.update(p, bearing)   // kierunek jazdy pomaga wybrać właściwy odcinek tam, gdzie trasa się przecina
        // Czas do celu dostosowany do tego, jak naprawdę jedziesz (światła, wolna jazda wydłużają, szybka skraca), jak w Mapach Google
        val before = planned.remainingTimeMs
        // W trybie testowym jedziemy z prędkością suwaka, a nie drogową, więc korekty nie liczymy
        val adjustedMs = if (planned.arrived || st.simulate) before else etaTracker.adjust(System.currentTimeMillis(), before)
        val pr = if (adjustedMs == before) planned else planned.copy(
            remainingTimeMs = adjustedMs,
            stopTimeMs = if (planned.stopTimeMs > 0L && before > 0L) planned.stopTimeMs * adjustedMs / before else planned.stopTimeMs
        )
        next = next.copy(progress = pr)
        // Pozycja na trasie liczona raz i zapamiętana dla ekranu telefonu i auta
        snapOut = snapWith(eng, p, pr)
        snapIn = p
        snapGen = routeGen

        // Strzałka manewru na drodze: odcinek trasy 30 m przed skrętem do 22 m za nim, z grotem na końcu
        val nextMan = pr.nextInstruction
        if (nextMan != null && nextMan.sign != Sign.CONTINUE && nextMan.sign != Sign.FINISH && pr.distanceToNextM < 400.0) {
            val at = pr.alongM + pr.distanceToNextM
            val line = eng.segment(at - 30.0, at + 22.0)
            next = next.copy(
                maneuverLine = line,
                maneuverHead = line.lastOrNull()?.let { it to eng.bearingAlong(at + 20.0) }
            )
        } else {
            next = next.copy(maneuverLine = emptyList(), maneuverHead = null)
        }

        // Strzałki kierunku na najbliższych skrzyżowaniach i zjazdach (do 3 km przed Tobą)
        st.route?.let { route ->
            val arrows = route.instructions
                .filter { it.sign != Sign.CONTINUE && it.sign != Sign.FINISH }
                .map { it to eng.alongOfIndex(it.startIndex) }
                .filter { (_, a) -> a > pr.alongM + 5 && a < pr.alongM + 3000 }
                .take(6)
            next = next.copy(turnArrows = arrows.map { (_, a) -> eng.pointAlong(a) to eng.bearingAlong(a + 4.0) })
        }

        // Pasy ruchu przed manewrem (z OSM, pobierane raz na manewr)
        val laneMan = pr.nextInstruction
        if (laneMan != null && pr.distanceToNextM < NavTuning.LANES_SHOW_M + 400.0) {   // dane pobieramy z zapasem, żeby były gotowe przed pokazaniem
            val key = "$routeGen-${laneMan.startIndex}"
            if (laneCache.containsKey(key)) {
                // Okno pokazu ~30 s jazdy przed manewrem (500 m do LANES_SHOW_M): w mieście pasy nie wyskakują przed
                // pośrednim skrzyżowaniem, a na szybkiej drodze są widoczne wcześnie
                val laneWindowM = ((speed ?: 0) / 3.6 * 30.0).coerceIn(500.0, NavTuning.LANES_SHOW_M)
                next = next.copy(lanes = if (pr.distanceToNextM < laneWindowM) laneCache[key] else null)
            } else {
                next = next.copy(lanes = null)
                if (laneLoading.add(key)) {
                    val at = pr.alongM + pr.distanceToNextM
                    val qp = eng.pointAlong((at - 45.0).coerceAtLeast(0.0))
                    val qb = eng.bearingAlong((at - 45.0).coerceAtLeast(0.0))
                    val sign = laneMan.sign
                    scope.launch {
                        try {
                            laneCache[key] = withContext(Dispatchers.IO) { LaneAssist.lanesFor(qp, qb, sign) }
                        } catch (e: CancellationException) {
                            laneLoading.remove(key)
                            throw e
                        } catch (e: Exception) {
                            // Błąd sieci nie jest „brakiem pasów”: nie zapamiętujemy go, tylko po 15 s pozwalamy spróbować jeszcze raz
                            delay(15_000L)
                            laneLoading.remove(key)
                        }
                    }
                }
            }
        } else if (st.lanes != null) {
            next = next.copy(lanes = null)
        }

        // Najbliższy zakręt albo seria zakrętów (do 600 m przed Tobą)
        next = next.copy(curveSeries = curveSeriesAhead(eng, pr.alongM, pr.speedLimitKmh))

        // Pas zakrętów: profil drogi na 2 km przed Tobą (liczony co 25 m drogi, nie przy każdym odczycie)
        if (Math.abs(pr.alongM - lastProfileAlong) > 25.0) {
            lastProfileAlong = pr.alongM
            next = next.copy(curveProfile = CurveProfile.build(eng, pr.alongM, pr.alongM + 2000.0, CurveProfile.muFor(wetRoad), 90.0))
        }

        // Podświetlenie zakrętu przed nami: czerwony dla bardzo ostrego, bursztynowy dla pozostałych
        val cv = pr.nextCurve
        val key = cv?.startAlongM
        if (key != curveKeyShown) {
            curveKeyShown = key
            next = next.copy(
                curveLine = if (cv == null) emptyList() else eng.segment(cv.startAlongM - 40.0, cv.endAlongM + 20.0),
                curveColor = if (cv != null && cv.verySharp) "#E53935" else "#FFB300"
            )
        }

        // Zaliczanie punktów pośrednich: gdy minąłeś ich miejsce na trasie (albo byłeś bliżej niż 60 m).
        // Dzięki temu po przeliczeniu trasy nawigacja nie każe wracać do punktu, który już przejechałeś.
        var passedVia = false
        while (remaining.size > 1) {
            val passedOnRoute = viaAlongs.isNotEmpty() && pr.alongM >= viaAlongs[0] - 25.0
            val near = Geo.distance(p, remaining[0]) < 60.0
            if (!passedOnRoute && !near) break
            remaining.removeAt(0)
            if (viaAlongs.isNotEmpty()) viaAlongs.removeAt(0)
            passedVia = true
        }
        if (passedVia) persistActive()   // po minięciu punktu pośredniego wznowienie nie wraca do niego
        if (next.stopsAhead.size != remaining.size - 1) next = next.copy(stopsAhead = remaining.dropLast(1).toList())

        // GPS często staje 30-50 m przed celem: po chwili postoju (albo po dłuższym czasie blisko celu) kończymy nawigację sami
        val arriveNowMs = System.currentTimeMillis()
        if (pr.remainingM < NavTuning.ARRIVE_NEAR_M) { if (nearEndSince == 0L) nearEndSince = arriveNowMs } else nearEndSince = 0L
        val finishedNear = NavTuning.finishedNearDestination(pr.remainingM, nearEndSince, arriveNowMs, speed)
        if (pr.arrived || finishedNear) {
            nearEndSince = 0L
            _state.value = next.copy(arrived = true)
            say("Jesteś u celu", important = true)
            stopSimulation()
            // Po chwili kończymy nawigację sami (ekran „Jesteś u celu” zdąży się pokazać), także przy wygaszonym ekranie i w aucie
            if (!arrivalStopScheduled) {
                arrivalStopScheduled = true
                scope.launch {
                    delay(10_000L)
                    arrivalStopScheduled = false
                    if (_state.value.arrived) stop()
                }
            }
            return
        }
        val maneuverText = planner.check(pr, (speed ?: 0) / 3.6)
        if (maneuverText != null) say(maneuverText)
        _state.value = checkHazards(next, pr, speed, maneuverText != null)

        // Ostrzeżenie o przekroczeniu prędkości: krótki sygnał (najwyżej co 20 s)
        val limit = pr.speedLimitKmh
        overLimitCount = if (limit != null && speed != null && speed > limit + 5) overLimitCount + 1 else 0
        val nowMs = System.currentTimeMillis()
        if (overLimitCount >= 3 && nowMs - lastSpeedWarnMs > 60_000 && _state.value.voiceOn) {
            lastSpeedWarnMs = nowMs
            try {
                // ToneGenerator trzyma zasób audio do zwolnienia: robimy to po wybrzmieniu sygnału
                val tg = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 80)
                tg.startTone(ToneGenerator.TONE_PROP_BEEP2, 400)
                scope.launch {
                    delay(700)
                    tg.release()
                }
            } catch (e: Exception) { }
        }

        // Zjechanie z trasy: 2 pozycje z rzędu daleko od linii, a przy dużej odległości (skręt w inną drogę) od razu
        offRouteCount = if (pr.distanceToRouteM > OFF_ROUTE_M) offRouteCount + 1 else 0
        val farOff = pr.distanceToRouteM > OFF_ROUTE_FAR_M
        if ((offRouteCount >= 2 || farOff) && nowMs - lastRerouteMs > REROUTE_PAUSE_MS) {
            lastRerouteMs = nowMs
            reroute(p, force = false)
        }
    }

    /** Fotoradary, odcinkowe pomiary i ostre zakręty: komunikat i pasek ostrzeżenia. */
    private fun checkHazards(cur: State, pr: NavProgress, speed: Int?, justSpoke: Boolean): State {
        val s = settings()
        val along = pr.alongM
        val speedMs = (speed ?: 50) / 3.6
        var text: String? = null
        var kind: String? = null
        var dist = 0.0

        // Odcinkowy pomiar: czy jesteśmy między początkiem a końcem
        val cams = cur.cameras
        val lastStart = cams.lastOrNull { it.kind == CameraKind.SECTION_START && it.alongM <= along }
        val lastEnd = cams.lastOrNull { it.kind == CameraKind.SECTION_END && it.alongM <= along }
        val inSection = s.cameraWarnings && lastStart != null && (lastEnd == null || lastEnd.alongM < lastStart.alongM)
        if (cur.sectionActive && !inSection && lastEnd != null && announcedCameras.add(lastEnd.alongM)) {
            say("Koniec pomiaru", important = true)
        }

        // Fotoradary
        if (s.cameraWarnings) {
            // Baner od ok. 30 s przed radarem (min. 1,2 km), głos od ok. 20 s (min. 900 m), potem krótkie przypomnienie
            val showFrom = maxOf(NavTuning.HAZARD_SHOW_MIN_M, speedMs * NavTuning.HAZARD_SHOW_SEC)
            val sayFrom = maxOf(NavTuning.HAZARD_SAY_MIN_M, speedMs * NavTuning.HAZARD_SAY_SEC)
            val cam = cams.firstOrNull { it.alongM > along && it.alongM - along < showFrom && it.kind != CameraKind.SECTION_END }
            if (cam != null) {
                dist = cam.alongM - along
                val limitText = cam.maxSpeed?.let { ", ograniczenie $it" } ?: ""
                val far = (Math.round(dist / 50.0) * 50).toInt()
                val inText = if (far >= 1000) "za ${String.format(java.util.Locale.US, "%.1f", far / 1000.0).replace('.', ',')} kilometra" else "za $far metrów"
                // Przypomnienie tuż przed radarem tylko przy przekroczeniu limitu (klucz ujemny, by nie zlewał się z pierwszym komunikatem)
                val tooFast = cam.maxSpeed != null && speed != null && speed > cam.maxSpeed + 3
                if (dist < 300 && tooFast && !justSpoke && announcedCameras.add(-cam.alongM - 1.0)) {
                    say((if (cam.kind == CameraKind.FIXED) "Fotoradar" else "Odcinkowy pomiar") + ", zwolnij do ${cam.maxSpeed}", important = true)
                }
                if (cam.kind == CameraKind.FIXED) {
                    text = "Fotoradar$limitText"
                    kind = "camera"
                    if (dist < sayFrom && !justSpoke && announcedCameras.add(cam.alongM)) {
                        say("Fotoradar $inText" + (cam.maxSpeed?.let { ", ograniczenie $it" } ?: ""), important = true)
                    }
                } else {
                    text = "Odcinkowy pomiar prędkości$limitText"
                    kind = "section"
                    if (dist < sayFrom && !justSpoke && announcedCameras.add(cam.alongM)) {
                        say("Odcinkowy pomiar prędkości $inText", important = true)
                    }
                }
            }
        }

        // Ostre zakręty: jedno ostrzeżenie na cały zakręt albo całą serię zakrętów
        val series = cur.curveSeries
        if (s.curveWarnings && series != null) {
            val d = series.distanceM.coerceAtLeast(0.0)
            val warnAt = maxOf(120.0, speedMs * 9)  // ok. 9 sekund przed zakrętem
            if (d < warnAt + 150 && (text == null || d < dist)) {
                text = series.title()
                kind = "curve"
                dist = d
            }
            // Bez komunikatu, gdy tuż obok jest manewr (jego zapowiedź wystarczy)
            val maneuverNear = pr.nextInstruction != null && Math.abs(pr.distanceToNextM - d) < 150.0
            if (d < warnAt && announcedCurves.add(series.startKey) && !justSpoke && !maneuverNear) {
                announcedCurves.addAll(series.curveKeys)   // kolejne zakręty tej serii już bez komunikatu
                say(series.spoken())
            }
        }

        // Korki, wypadki, roboty drogowe (TomTom)
        val inc = (cur.incidents + cur.ndwHazards).filter { it.alongM > along - 20 && it.alongM - along < 3000 }
            .minByOrNull { it.alongM }
        if (inc != null) {
            val d = inc.alongM - along
            val warnAt = if (inc.jam) 2000.0 else 800.0
            if (d < warnAt && (text == null || d < dist)) {
                val extra = if (inc.delaySec >= 60) " · +${inc.delaySec / 60} min" else ""
                text = inc.title + extra
                kind = "traffic"
                dist = d
            }
            val key = "${inc.category}-${inc.alongM.toInt()}"
            if (d < warnAt && !justSpoke && announcedIncidents.add(key)) {
                say(inc.title + if (d >= 300) " za ${roundSpeech(d)} metrów" else "", important = true)
            }
        }

        if (text == null && inSection) {
            text = "Odcinkowy pomiar prędkości"
            kind = "section"
            dist = 0.0
        }
        return cur.copy(hazardText = text, hazardKind = kind, hazardDistanceM = dist, sectionActive = inSection)
    }

    private fun roundSpeech(m: Double): Int = maxOf(50, ((m / 50).toInt()) * 50)

    // Kształt serii zakrętów zależy tylko od trasy i granic serii: liczymy go raz, a nie przy każdym odczycie GPS
    private var shapeEng: NavigationEngine? = null
    private var shapeFrom = Double.NaN
    private var shapeTo = Double.NaN
    private var shapeCache: List<GeoPoint> = emptyList()

    private fun seriesShape(eng: NavigationEngine, from: Double, to: Double): List<GeoPoint> {
        if (shapeEng === eng && shapeFrom == from && shapeTo == to) return shapeCache
        val shape = simplifyShape(eng.segment(from - 30.0, to + 30.0), 60)
        shapeEng = eng
        shapeFrom = from
        shapeTo = to
        shapeCache = shape
        return shape
    }

    /**
     * Najbliższy zakręt albo seria zakrętów: zakręty, między którymi jest mniej niż 300 m prostej,
     * łączymy w jedną serię. Zalecana prędkość liczona dla najostrzejszego zakrętu w serii.
     */
    private fun curveSeriesAhead(eng: NavigationEngine, along: Double, limitKmh: Int?): CurveSeries? {
        val curves = eng.curves
        val i0 = curves.indexOfFirst { it.endAlongM > along }
        if (i0 < 0) return null
        val first = curves[i0]
        if (first.startAlongM - along > 600.0) return null
        var last = first
        var minR = first.radiusM
        var veryS = first.verySharp
        val keys = mutableListOf(first.startAlongM)
        var j = i0 + 1
        while (j < curves.size && curves[j].startAlongM - last.endAlongM < 300.0) {
            last = curves[j]
            minR = minOf(minR, last.radiusM)
            veryS = veryS || last.verySharp
            keys.add(last.startAlongM)
            j++
        }
        var rec = Math.sqrt(CurveProfile.muFor(wetRoad) * 9.81 * minR) * 3.6
        if (limitKmh != null) rec = minOf(rec, limitKmh.toDouble())
        return CurveSeries(
            distanceM = first.startAlongM - along,
            count = keys.size,
            lengthM = last.endAlongM - first.startAlongM,
            firstLeft = first.direction < 0,
            verySharp = veryS,
            recKmh = ((rec / 5.0).toInt() * 5).coerceAtLeast(10),
            startKey = first.startAlongM,
            curveKeys = keys,
            description = first.describe(),
            shape = seriesShape(eng, first.startAlongM, last.endAlongM)
        )
    }

    /**
     * Korek na trasie: liczymy trasę omijającą korek. Jeśli jest co najmniej 3 minuty szybsza,
     * proponujemy ją (przycisk „Zmień”), jak w Mapach Google.
     */
    private fun checkFasterRoute(list: List<TrafficIncident>) {
        val st = _state.value
        if (!st.navigating || st.altOffer != null || st.rerouting) return
        if (System.currentTimeMillis() - altDismissedMs < 10 * 60_000L) return
        if (manualRoute && !manualStarted) return
        val pr = st.progress ?: return
        val jams = list.filter { it.jam && it.delaySec >= 120 && it.alongM > pr.alongM + 300 }
        if (jams.isEmpty()) return
        val here = st.location ?: return
        val points = listOf(here) + remaining.toList()
        if (points.size < 2) return
        // Bez korekty z tempa jazdy: nowa trasa z serwera też jej nie ma, więc porównujemy te same czasy
        val currentSec = (pr.remainingTimeMs - etaTracker.adjustmentMs) / 1000 + jams.sumOf { it.delaySec }
        val profile = st.profile
        val avoid = settings().avoid
        scope.launch {
            try {
                val r = withContext(Dispatchers.IO) { RouteApi.route(points, profile, avoid, jams.map { it.point }) }
                val saving = currentSec - r.timeMs / 1000
                if (saving >= 180 && _state.value.navigating) {
                    update { it.copy(altOffer = AltOffer(r, (saving / 60).toInt())) }
                    say("Dostępna szybsza trasa", important = true)
                    delay(30_000L)
                    if (_state.value.altOffer?.route === r) update { it.copy(altOffer = null) }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // brak szybszej trasy: jedziemy dalej obecną
            }
        }
    }

    /** Przycisk „Zmień”: jedziemy szybszą trasą. */
    fun acceptAlternative() {
        val offer = _state.value.altOffer ?: return
        engine = NavigationEngine(offer.route)
        etaTracker.onRouteChanged()
        routeGen++
        recomputeViaAlongs(offer.route)
        planner = AnnouncementPlanner()
        lastProfileAlong = -1e9
        announcedCurves.clear()
        announcedCameras.clear()
        update { it.copy(route = offer.route, altOffer = null) }
        loadExtras(offer.route)
        say("Nowa trasa")
    }

    /**
     * Pomija najbliższy przystanek pośredni i przelicza trasę dalej (przycisk „Pomiń” na telefonie i w aucie).
     * Szkielet kontraktu: właściwa implementacja należy do właściciela NavSession.
     */
    fun skipNextStop() {
        // do zaimplementowania: usunięcie remaining[0] i viaAlongs[0] (gdy jest więcej niż jeden punkt), persistActive, reroute(force = true)
    }

    /** Przycisk „Ignoruj”: przez 10 minut bez kolejnych propozycji. */
    fun dismissAlternative() {
        altDismissedMs = System.currentTimeMillis()
        update { it.copy(altOffer = null) }
    }

    /** Zamknięta droga na trasie przed nami: wyznaczamy objazd (jak w Mapach Google). */
    private fun avoidClosuresAhead(list: List<TrafficIncident>) {
        if (manualRoute && !manualStarted) return
        val along = _state.value.progress?.alongM ?: 0.0
        val closures = list.filter { it.closure && it.alongM > along + 200 }
        val fresh = closures.filter { c -> avoidedClosures.none { Geo.distance(it, c.point) < 100 } }
        if (fresh.isEmpty()) return
        avoidedClosures.addAll(fresh.map { it.point })
        val here = _state.value.location ?: return
        say("Droga zamknięta, objazd", important = true)
        reroute(here, force = true)
    }

    /** Stacje paliw i fotoradary wzdłuż trasy (w tle, nie blokuje nawigacji). */
    private fun loadExtras(route: RouteResult) {
        val s = settings()
        if (s.showFuel) loadFuel(route)
        trafficJob?.cancel()
        ndwJob?.cancel()
        if (s.showTraffic) {
            // NDW (Holandia): bez klucza, mały plik z własnego serwera, odświeżany co 2 minuty
            ndwJob = scope.launch {
                while (isActive && _state.value.navigating) {
                    try {
                        val r = _state.value.route ?: route
                        val list = withContext(Dispatchers.IO) { NdwHazards.alongRoute(r) }
                        update { it.copy(ndwHazards = list) }
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        // brak danych NDW nie przeszkadza w nawigacji
                    }
                    delay(2 * 60_000L)
                }
            }
        }
        if (s.showTraffic && s.tomtomKey.isNotBlank()) {
            // Utrudnienia odświeżamy co 5 minut, dopóki trwa jazda
            trafficJob = scope.launch {
                while (isActive && _state.value.navigating) {
                    try {
                        val r = _state.value.route ?: route
                        val list = withContext(Dispatchers.IO) { TrafficService.incidentsAlongRoute(r, s.tomtomKey) }
                        val along = _state.value.progress?.alongM ?: 0.0
                        val totalDelay = list.filter { it.alongM > along }.sumOf { it.delaySec }
                        update { it.copy(incidents = list, trafficDelaySec = totalDelay) }
                        avoidClosuresAhead(list)
                        checkFasterRoute(list)
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        // brak danych o ruchu nie przeszkadza w nawigacji
                    }
                    delay(5 * 60_000L)
                }
            }
        }
        cameraJob?.cancel()
        if (s.cameraWarnings) {
            cameraJob = scope.launch {
                // Ponawianie w tle: po 20 s, 1 min, 2 min, potem co 5 min (maks. 10 prób), aż wszystkie odcinki
                // trasy zostaną pobrane na żywo. Wynik z pamięci albo częściowy pokazujemy od razu, a kolejne próby go uzupełniają.
                // Komunikat z przyczyną (znika po 10 s) tylko gdy po dwóch próbach nie ma żadnych danych,
                // żeby było wiadomo, że fotoradarów nie ma, a nie że ich po prostu brak na trasie.
                val cacheFile = java.io.File(app.filesDir, "cameras_cache.json")
                val waits = longArrayOf(20_000L, 60_000L, 120_000L, 300_000L, 300_000L, 300_000L, 300_000L, 300_000L, 300_000L)
                var lastError: Exception? = null
                var gotAny = false
                for (attempt in 0..waits.size) {
                    try {
                        val res = withContext(Dispatchers.IO) { CameraSearch.search(route, cacheFile) }
                        if (_state.value.route == null) return@launch   // trasa już zamknięta
                        update { it.copy(cameras = res.cameras) }
                        gotAny = true
                        lastError = null
                        if (res.complete) break
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        lastError = e
                    }
                    val err = lastError
                    if (attempt == 1 && !gotAny && err != null) {
                        val text = "Fotoradary niedostępne: " + (err.message ?: "błąd").replace('\n', ' ').trim().take(140)
                        update { if (it.message == null) it.copy(message = text) else it }
                        scope.launch {
                            delay(10_000L)
                            update { if (it.message == text) it.copy(message = null) else it }
                        }
                    }
                    if (attempt < waits.size) delay(waits[attempt])
                }
            }
        }
    }

    /**
     * Stacje paliw wzdłuż aktualnej trasy (także na żądanie, np. przycisk ⛽).
     *
     * Szybko i oszczędnie dla serwerów:
     * - jeśli stacje dla tej trasy są już wczytane (albo właśnie się wczytują), nie szukamy od nowa,
     *   tylko korzystamy z tego, co jest (wcześniej każde stuknięcie ⛽ przerywało trwające szukanie);
     * - szukamy odcinkami po ok. 20 km (do 80 km przed Tobą): pierwsze stacje pojawiają się po kilku sekundach,
     *   a lista rośnie na bieżąco; nieudany odcinek nie kasuje już reszty;
     * - błąd pokazujemy dopiero, gdy nie uda się pierwszy odcinek (po jednej ponownej próbie);
     * - [force] = true (np. „Spróbuj ponownie”) wymusza nowe szukanie.
     */
    fun loadFuel(route: RouteResult? = _state.value.route, force: Boolean = false) {
        val r = route ?: return
        val st = _state.value
        val from = st.progress?.alongM ?: 0.0
        if (!force && fuelRoute === r) {
            // trwa szukanie dla tej samej trasy: nie przerywamy go
            if (fuelJob?.isActive == true) return
            // stacje już są i pokrywają okolicę przed Tobą: nic do roboty
            if (st.fuelError == null && st.fuel.isNotEmpty() && fuelCoveredToM >= from + 25_000.0) return
        }
        fuelJob?.cancel()
        fuelRoute = r
        fuelCoveredToM = 0.0
        update { it.copy(fuelLoading = true, fuelError = null) }
        fuelJob = scope.launch {
            try {
                val all = withContext(Dispatchers.IO) {
                    FuelSearch.alongRouteProgressive(
                        r, fromM = from, aheadM = 80_000.0,
                        shouldStop = { !isActive },
                        onPartial = { part ->
                            // wynik cząstkowy na głównym wątku; pomijamy spóźnione wyniki starej trasy
                            scope.launch {
                                if (fuelRoute === r) update { it.copy(fuel = part, fuelLoading = part.isEmpty()) }
                            }
                        }
                    )
                }
                fuelCoveredToM = from + 80_000.0
                update { it.copy(fuel = all, fuelLoading = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                update {
                    it.copy(fuelLoading = false,
                        fuelError = fuelErrorText(e))
                }
            }
        }
    }

    /** Ostatnie ok. 10 km trasy, które już przejechałeś: nowa trasa ma unikać powrotu tą samą drogą. */
    private fun traveledPath(): List<GeoPoint> {
        val eng = engine ?: return emptyList()
        val along = _state.value.progress?.alongM ?: return emptyList()
        if (along < 100.0) return emptyList()
        return eng.segment((along - 10_000.0).coerceAtLeast(0.0), along)
    }

    private fun reroute(from: GeoPoint, force: Boolean) {
        if (remaining.isEmpty()) return
        if (_state.value.rerouting && !force) return
        update { it.copy(rerouting = true) }
        val points = listOf(from) + remaining.toList()
        val profile = _state.value.profile
        val avoid = settings().avoid
        val wasSimulating = simJob?.isActive == true
        // Bez korekty z tempa jazdy: nowa trasa z serwera jej nie ma, więc porównujemy te same czasy
        val oldRemainingMs = _state.value.progress?.remainingTimeMs?.minus(etaTracker.adjustmentMs)
        // „Najszybsza” ma zawsze prowadzić głównymi drogami i dopasować się do Twojej jazdy: bez omijania przejechanych
        // dróg (to spychało trasę na boczne drogi i wydłużało zapytanie). Unikanie powtórek tylko dla tras krętych.
        val usedPath = if (profile == "auto") emptyList() else traveledPath()
        rerouteJob?.cancel()
        rerouteJob = scope.launch {
            try {
                val blocked = avoidedClosures.toList()
                val r = withContext(Dispatchers.IO) { RouteApi.route(points, profile, avoid, blocked, usedPath) }
                val newEngine = withContext(Dispatchers.Default) { NavigationEngine(r) }
                engine = newEngine
                etaTracker.onRouteChanged()
                routeGen++
                recomputeViaAlongs(r)
                planner = AnnouncementPlanner()
                lastProfileAlong = -1e9
                update { it.copy(route = r, message = null) }
                // Ile dłużej (lub krócej) potrwa dojazd po zmianie trasy
                if (oldRemainingMs != null) {
                    update { it.copy(delayNote = delayNoteText(r.timeMs - oldRemainingMs)) }
                    scope.launch {
                        delay(12_000L)
                        update { it.copy(delayNote = null) }
                    }
                }
                announcedCurves.clear()
                announcedCameras.clear()
                loadExtras(r)
                say("Nowa trasa")
                if (wasSimulating) startSimulation()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                update { it.copy(message = userErrorText(e, "Nie udało się przeliczyć trasy")) }
            } finally {
                // Anulowane (stop/nowy start) przeliczanie nie zeruje flagi nowego
                if (rerouteJob === coroutineContext[Job]) {
                    offRouteCount = 0
                    update { it.copy(rerouting = false) }
                }
            }
        }
    }

    /** Prędkość jazdy w trybie testowym (km/h), ustawiana suwakiem. */
    fun setSimSpeed(kmh: Int) {
        val v = kmh.coerceIn(10, 200)
        if (_state.value.simSpeedKmh != v) update { it.copy(simSpeedKmh = v) }
    }

    private fun startSimulation() {
        simJob?.cancel()
        val eng = engine ?: return
        simJob = scope.launch {
            var d = 0.0
            while (isActive && _state.value.navigating && !_state.value.arrived) {
                // Prędkość z suwaka: zmiana działa od następnego kroku (co sekundę)
                val kmh = _state.value.simSpeedKmh
                handleLocation(eng.pointAlong(d), eng.bearingAlong(d), kmh)
                d += kmh / 3.6
                delay(1000)
            }
        }
    }

    private fun stopSimulation() {
        simJob?.cancel()
        simJob = null
    }

    /**
     * Mówi komunikat zależnie od trybu głosu:
     * wszystkie dźwięki / tylko ważne alerty (wypadek, objazd, zamknięta droga, korek, fotoradar) / cicho.
     */
    private fun delayNoteText(diffMs: Long): String {
        val min = Math.round(diffMs / 60000.0)
        return when {
            Math.abs(diffMs) < 60_000L -> "Po przeliczeniu: czas bez zmian"
            diffMs > 0 -> "Po przeliczeniu: +$min min"
            else -> "Po przeliczeniu: $min min"
        }
    }

    private fun say(text: String, important: Boolean = false) {
        val mode = _state.value.voiceMode
        if (mode == "off") return
        if (mode == "important" && !important) return
        voice?.speak(text)
    }

    // Atomowa zmiana: stan współdzielą telefon, auto i usługa, więc odczyt i zapis nie mogą się rozjechać
    private inline fun update(change: (State) -> State) {
        _state.update { change(it) }
    }
}