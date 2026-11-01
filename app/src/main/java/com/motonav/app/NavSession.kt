package com.motonav.app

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
        val profile: String = "kreta",
        val location: GeoPoint? = null,
        val bearing: Double = 0.0,
        val speedKmh: Int? = null,
        val rerouting: Boolean = false,
        val planning: Boolean = false,
        val message: String? = null,
        val voiceOn: Boolean = true,
        val voiceMode: String = "all",
        val simulate: Boolean = false,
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
        val finishedRecording: List<Pair<GeoPoint, Long>>? = null    // gotowe nagranie czekające na zapis
    )

    private const val OFF_ROUTE_M = 50.0          // dalej niż tyle od trasy = zjechałeś z trasy
    private const val REROUTE_PAUSE_MS = 15_000L  // minimalny odstęp między przeliczeniami
    private const val SIM_SPEED_MS = 16.7         // prędkość symulacji: ok. 60 km/h
    private const val POSITION_LEAD_S = 1.2       // kompensacja opóźnienia GPS i animacji znacznika

    private val _state = MutableStateFlow(State())
    val state: StateFlow<State> = _state

    private lateinit var app: Context
    private lateinit var storage: AppStorage
    private var voice: VoiceGuide? = null
    private var locationManager: LocationManager? = null
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    private var engine: NavigationEngine? = null
    private var planner = AnnouncementPlanner()
    private val remaining = mutableListOf<GeoPoint>()   // pozostałe przystanki i cel
    private var offRouteCount = 0
    private var lastRerouteMs = 0L
    private var overLimitCount = 0
    private var lastSpeedWarnMs = 0L
    private var simJob: Job? = null

    private val announcedCurves = mutableSetOf<Double>()
    private val announcedCameras = mutableSetOf<Double>()
    private var fuelJob: Job? = null
    private var cameraJob: Job? = null
    private var trafficJob: Job? = null
    private val announcedIncidents = mutableSetOf<String>()
    private var curveKeyShown: Double? = null
    private var wetRoad = false
    private val avoidedClosures = mutableListOf<GeoPoint>()

    private var uiVisible = false
    private var carVisible = false
    private var gpsOn = false
    private var gpsIntervalMs = 0L
    private val recorded = mutableListOf<Pair<GeoPoint, Long>>()

    private val listener = object : LocationListener {
        override fun onLocationChanged(location: Location) {
            if (simJob?.isActive == true) return // w symulacji ignorujemy prawdziwy GPS
            val b = if (location.hasBearing() && location.speed > 2f) location.bearing.toDouble() else null
            val s = if (location.hasSpeed()) (location.speed * 3.6f).toInt() else null
            handleLocation(GeoPoint(location.latitude, location.longitude), b, s)
        }

        override fun onProviderEnabled(provider: String) {}
        override fun onProviderDisabled(provider: String) {}

        @Deprecated("Wymagane tylko na starszych Androidach")
        override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
    }

    // =================================================================
    // Uruchomienie i GPS
    // =================================================================

    /** Wywoływane przy starcie aplikacji i przy starcie Android Auto. Bezpieczne do wielokrotnego wywołania. */
    fun init(context: Context) {
        if (::app.isInitialized) return
        app = context.applicationContext
        storage = AppStorage(app)
        voice = VoiceGuide(app)
        locationManager = app.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val s = storage.loadSettings()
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
        // Podczas jazdy i nagrywania co sekundę, poza tym co 5 sekund (mniej zużycia baterii)
        val wanted = when {
            _state.value.navigating -> 500L      // podczas nawigacji każdy odczyt GPS (najczęściej co 0,5–1 s)
            _state.value.recording -> 1000L
            else -> 5000L
        }
        if (need && hasPermission()) {
            if (gpsOn && gpsIntervalMs != wanted) {
                manager.removeUpdates(listener)
                gpsOn = false
            }
            if (!gpsOn) {
                try {
                    val last = manager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                        ?: manager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                    if (last != null && _state.value.location == null) {
                        update { it.copy(location = GeoPoint(last.latitude, last.longitude)) }
                    }
                    manager.requestLocationUpdates(
                        LocationManager.GPS_PROVIDER, wanted, 0f, listener, Looper.getMainLooper()
                    )
                    gpsOn = true
                    gpsIntervalMs = wanted
                } catch (e: Exception) {
                    update { it.copy(message = "GPS niedostępny: ${e.message}") }
                }
            }
        } else if (!need && gpsOn) {
            manager.removeUpdates(listener)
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
        voice?.setPreferredVoice(s.voiceName)
        RouteApi.serverKey = s.serverKey
        wetRoad = s.wetRoad
        if (!s.showTraffic) update { it.copy(incidents = emptyList(), trafficDelaySec = 0) }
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
        update { it.copy(voiceOn = s.voiceOn, voiceMode = mode) }
    }

    fun clearMessage() = update { it.copy(message = null) }

    // =================================================================
    // Nawigacja
    // =================================================================

    /** Start nawigacji gotową trasą (z telefonu albo z podglądu tras w samochodzie). */
    fun start(route: RouteResult, waypoints: List<Waypoint>, profile: String) {
        val s = storage.loadSettings()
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

        engine = NavigationEngine(route)
        planner = AnnouncementPlanner()
        remaining.clear()
        // Jeśli jesteś daleko od startu trasy, nawigacja najpierw doprowadzi Cię do startu
        val farFromStart = !s.simulate && loc != null && waypoints.isNotEmpty() &&
                Geo.distance(loc, waypoints.first().point) > 150
        val points = waypoints.map { it.point }
        remaining.addAll(if (farFromStart) points else points.drop(1))
        offRouteCount = 0
        lastRerouteMs = 0L
        overLimitCount = 0

        update {
            it.copy(
                navigating = true, arrived = false, progress = null, route = route,
                waypoints = waypoints, profile = profile, rerouting = false, planning = false,
                message = null, simulate = s.simulate, voiceOn = s.voiceOn, voiceMode = s.voiceMode
            )
        }
        announcedCurves.clear()
        announcedCameras.clear()
        announcedIncidents.clear()
        avoidedClosures.clear()
        update {
            it.copy(hazardText = null, hazardKind = null, sectionActive = false, cameras = emptyList(),
                fuel = emptyList(), incidents = emptyList(), trafficDelaySec = 0)
        }
        loadExtras(route)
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
                val avoid = storage.loadSettings().avoid
                val r = withContext(Dispatchers.IO) { RouteApi.route(waypoints.map { it.point }, profile, avoid) }
                update { it.copy(planning = false) }
                start(r, waypoints, profile)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                update { it.copy(planning = false, message = e.message ?: "Nie udało się wyznaczyć trasy") }
            }
        }
    }

    /** Jedź do miejsca z aktualnej pozycji. */
    fun navigateTo(place: Place, profile: String? = null) {
        val here = _state.value.location
        if (here == null && !storage.loadSettings().simulate) {
            update { it.copy(message = "Brak sygnału GPS") }
            return
        }
        val start = here ?: place.point
        planAndStart(
            listOf(Waypoint(start, MY_POSITION_LABEL), Waypoint(place.point, place.name)),
            profile ?: storage.loadSettings().defaultProfile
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
        update { it.copy(recording = true, recordedM = 0.0, recordStartMs = System.currentTimeMillis(), finishedRecording = null) }
        _state.value.location?.let { recorded.add(it to System.currentTimeMillis()) }
        updateGps()
        NavForegroundService.start(app)
    }

    fun stopRecording() {
        val track = recorded.toList()
        recorded.clear()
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
        val pr = eng.update(p)
        if (pr.distanceToRouteM >= 40.0) return p
        // Odczyt GPS jest zawsze trochę spóźniony (opóźnienie odbiornika + płynne dojście znacznika ok. 1 s).
        // Przy prędkości przesuwamy znacznik do przodu wzdłuż trasy o drogę przejechaną w tym czasie,
        // żeby na skrzyżowaniu był tam, gdzie naprawdę jesteś.
        val speedMs = (_state.value.speedKmh ?: 0) / 3.6
        val lead = if (speedMs > 4.0) speedMs * POSITION_LEAD_S else 0.0
        return eng.pointAlong(eng.totalM - pr.remainingM + lead)
    }

    fun stop() {
        stopSimulation()
        engine = null
        remaining.clear()
        fuelJob?.cancel()
        cameraJob?.cancel()
        trafficJob?.cancel()
        update {
            it.copy(navigating = false, arrived = false, progress = null, route = null,
                rerouting = false, planning = false, hazardText = null, hazardKind = null,
                sectionActive = false, cameras = emptyList(), fuel = emptyList(),
                incidents = emptyList(), trafficDelaySec = 0)
        }
        NavForegroundService.stop(app)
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

        val measure = NavigationEngine(route)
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
        update { it.copy(waypoints = wps) }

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
                next = next.copy(recordedM = st.recordedM + add)
            }
        }
        val eng = engine
        if (!st.navigating || st.arrived || eng == null) {
            _state.value = next
            return
        }

        val pr = eng.update(p)
        next = next.copy(progress = pr)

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

        // Pas zakrętów: profil drogi i zalecana prędkość na 2 km przed Tobą
        next = next.copy(curveProfile = CurveProfile.build(eng, pr.alongM, pr.alongM + 2000.0, CurveProfile.muFor(wetRoad), 90.0))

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

        // Zaliczanie przystanków
        val nextStop = remaining.firstOrNull()
        if (nextStop != null && remaining.size > 1 && Geo.distance(p, nextStop) < 60) {
            remaining.removeAt(0)
        }

        if (pr.arrived) {
            _state.value = next.copy(arrived = true)
            say("Jesteś u celu", important = true)
            stopSimulation()
            return
        }
        _state.value = next

        val maneuverText = planner.check(pr, (speed ?: 0) / 3.6)
        if (maneuverText != null) say(maneuverText)
        checkHazards(pr, speed, maneuverText != null)

        // Ostrzeżenie o przekroczeniu prędkości: krótki sygnał (najwyżej co 20 s)
        val limit = pr.speedLimitKmh
        overLimitCount = if (limit != null && speed != null && speed > limit + 5) overLimitCount + 1 else 0
        val nowMs = System.currentTimeMillis()
        if (overLimitCount >= 3 && nowMs - lastSpeedWarnMs > 60_000 && _state.value.voiceOn) {
            lastSpeedWarnMs = nowMs
            try {
                ToneGenerator(AudioManager.STREAM_NOTIFICATION, 80).startTone(ToneGenerator.TONE_PROP_BEEP2, 400)
            } catch (e: Exception) { }
        }

        // Zjechanie z trasy: 3 pozycje z rzędu daleko od linii
        offRouteCount = if (pr.distanceToRouteM > OFF_ROUTE_M) offRouteCount + 1 else 0
        if (offRouteCount >= 3 && nowMs - lastRerouteMs > REROUTE_PAUSE_MS) {
            lastRerouteMs = nowMs
            reroute(p, force = false)
        }
    }

    /** Fotoradary, odcinkowe pomiary i ostre zakręty: komunikat i pasek ostrzeżenia. */
    private fun checkHazards(pr: NavProgress, speed: Int?, justSpoke: Boolean) {
        val s = storage.loadSettings()
        val along = pr.alongM
        val speedMs = (speed ?: 50) / 3.6
        var text: String? = null
        var kind: String? = null
        var dist = 0.0

        // Odcinkowy pomiar: czy jesteśmy między początkiem a końcem
        val cams = _state.value.cameras
        val lastStart = cams.lastOrNull { it.kind == CameraKind.SECTION_START && it.alongM <= along }
        val lastEnd = cams.lastOrNull { it.kind == CameraKind.SECTION_END && it.alongM <= along }
        val inSection = s.cameraWarnings && lastStart != null && (lastEnd == null || lastEnd.alongM < lastStart.alongM)
        if (_state.value.sectionActive && !inSection && lastEnd != null && announcedCameras.add(lastEnd.alongM)) {
            say("Koniec pomiaru", important = true)
        }

        // Fotoradary
        if (s.cameraWarnings) {
            val cam = cams.firstOrNull { it.alongM > along && it.alongM - along < 600 && it.kind != CameraKind.SECTION_END }
            if (cam != null) {
                dist = cam.alongM - along
                val limitText = cam.maxSpeed?.let { ", ograniczenie $it" } ?: ""
                if (cam.kind == CameraKind.FIXED) {
                    text = "Fotoradar$limitText"
                    kind = "camera"
                    if (dist < 400 && announcedCameras.add(cam.alongM) && !justSpoke) {
                        say("Fotoradar" + (cam.maxSpeed?.let { ", $it" } ?: ""), important = true)
                    }
                } else {
                    text = "Odcinkowy pomiar prędkości$limitText"
                    kind = "section"
                    if (dist < 400 && announcedCameras.add(cam.alongM) && !justSpoke) {
                        say("Odcinkowy pomiar prędkości", important = true)
                    }
                }
            }
        }

        // Ostre zakręty (pierwszeństwo ma bliższe zagrożenie)
        val curve = pr.nextCurve
        if (s.curveWarnings && curve != null) {
            val d = pr.distanceToCurveM
            val warnAt = maxOf(120.0, speedMs * 9)  // ok. 9 sekund przed zakrętem
            if (d < warnAt + 150 && (text == null || d < dist)) {
                text = curve.describe().replaceFirstChar { it.uppercase() }
                kind = "curve"
                dist = d
            }
            // Bez komunikatu, gdy tuż obok jest manewr (jego zapowiedź wystarczy)
            val maneuverNear = pr.nextInstruction != null && Math.abs(pr.distanceToNextM - d) < 150.0
            if (d < warnAt && announcedCurves.add(curve.startAlongM) && !justSpoke && !maneuverNear) {
                say(curve.describe().replaceFirstChar { it.uppercase() })
            }
        }

        // Korki, wypadki, roboty drogowe (TomTom)
        val inc = _state.value.incidents.firstOrNull { it.alongM > along - 20 && it.alongM - along < 3000 }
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
        update { it.copy(hazardText = text, hazardKind = kind, hazardDistanceM = dist, sectionActive = inSection) }
    }

    private fun roundSpeech(m: Double): Int = maxOf(50, ((m / 50).toInt()) * 50)

    /** Zamknięta droga na trasie przed nami: wyznaczamy objazd (jak w Mapach Google). */
    private fun avoidClosuresAhead(list: List<TrafficIncident>) {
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
        val s = storage.loadSettings()
        if (s.showFuel) loadFuel(route)
        trafficJob?.cancel()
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
                try {
                    val cams = withContext(Dispatchers.IO) { CameraSearch.alongRoute(route) }
                    update { it.copy(cameras = cams) }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    // brak bazy fotoradarów nie przeszkadza w nawigacji
                }
            }
        }
    }

    /** Stacje paliw wzdłuż aktualnej trasy (także na żądanie, np. przycisk ⛽). */
    fun loadFuel(route: RouteResult? = _state.value.route) {
        val r = route ?: return
        fuelJob?.cancel()
        update { it.copy(fuelLoading = true, fuelError = null) }
        fuelJob = scope.launch {
            try {
                val stations = withContext(Dispatchers.IO) { FuelSearch.alongRoute(r) }
                update { it.copy(fuel = stations, fuelLoading = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                update { it.copy(fuelLoading = false, fuelError = e.message ?: "Nie udało się znaleźć stacji") }
            }
        }
    }

    private fun reroute(from: GeoPoint, force: Boolean) {
        if (remaining.isEmpty()) return
        if (_state.value.rerouting && !force) return
        update { it.copy(rerouting = true) }
        val points = listOf(from) + remaining.toList()
        val profile = _state.value.profile
        val avoid = storage.loadSettings().avoid
        val wasSimulating = simJob?.isActive == true
        val oldRemainingMs = _state.value.progress?.remainingTimeMs
        scope.launch {
            try {
                val blocked = avoidedClosures.toList()
                val r = withContext(Dispatchers.IO) { RouteApi.route(points, profile, avoid, blocked) }
                engine = NavigationEngine(r)
                planner = AnnouncementPlanner()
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
                update { it.copy(message = e.message ?: "Nie udało się przeliczyć trasy") }
            } finally {
                offRouteCount = 0
                update { it.copy(rerouting = false) }
            }
        }
    }

    private fun startSimulation() {
        simJob?.cancel()
        val eng = engine ?: return
        simJob = scope.launch {
            var d = 0.0
            while (isActive && _state.value.navigating && !_state.value.arrived) {
                handleLocation(eng.pointAlong(d), eng.bearingAlong(d), (SIM_SPEED_MS * 3.6).toInt())
                d += SIM_SPEED_MS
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

    private inline fun update(change: (State) -> State) {
        _state.value = change(_state.value)
    }
}