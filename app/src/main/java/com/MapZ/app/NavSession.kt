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
        val roadHazards: List<RoadHazard> = emptyList(),       // przejazdy kolejowe i szkoły przy trasie (OSM)
        val ndwHazards: List<TrafficIncident> = emptyList(),   // wypadki, pojazdy i przeszkody z NDW (Holandia)
        val trafficDelaySec: Int = 0,
        val delayNote: String? = null,  // opóźnienie po przeliczeniu trasy
        val curveLine: List<GeoPoint> = emptyList(),  // odcinek zakrętu przed nami (do podświetlenia)
        val curveColor: String = "#FFB300",
        val curveProfile: List<CurvePoint> = emptyList(),   // pas zakrętów: 2 km przed Tobą
        val corners: List<Corner> = emptyList(),            // kolejne zakręty z geometrii (wstęga w aucie); położenia bezwzględne wzdłuż trasy
        val turnArrows: List<Pair<GeoPoint, Double>> = emptyList(),  // skręty przed Tobą (punkt, kierunek)
        val maneuverLine: List<GeoPoint> = emptyList(),              // strzałka manewru na drodze (jak w Mapach Google)
        val maneuverHead: Pair<GeoPoint, Double>? = null,            // grot tej strzałki (punkt, kierunek)
        // Nagrywanie przejazdu
        val recording: Boolean = false,
        val recordedM: Double = 0.0,
        val recordedCount: Int = 0,   // liczba punktów nagrania (mapa odświeża czerwoną linię, gdy rośnie); sam ślad: recordedTrack()
        val recordStartMs: Long = 0L,
        val finishedRecording: List<Pair<GeoPoint, Long>>? = null,   // gotowe nagranie czekające na zapis
        val curveSeries: CurveSeries? = null,                         // najbliższy zakręt lub seria zakrętów
        val altitudeM: Double? = null,                                // wysokość nad poziomem morza
        val lanes: List<Lane>? = null,                                // pasy ruchu przed manewrem (z OSM)
        val altOffer: AltOffer? = null,                               // propozycja szybszej trasy
        val etaPaceAdjustMs: Long = 0L,                               // o ile tempo jazdy zmieniło czas do celu (już wliczone w progress.remainingTimeMs)
        val tripSummary: TripSummary? = null                          // podsumowanie po dojechaniu (zostaje po zakończeniu nawigacji, do zamknięcia)
    ) {
        /** Korki i utrudnienia przed nami (jak czerwony czas w Mapach Google). */
        private val aheadIncidents: List<TrafficIncident>
            get() { val a = progress?.alongM ?: return emptyList(); return incidents.filter { it.alongM > a } }

        /** Opóźnienie z korków przed nami (ms): doliczamy je do czasu dojazdu. */
        val trafficAheadDelayMs: Long get() = aheadIncidents.sumOf { it.delaySec } * 1000L

        /** Jedyny czas do celu (ms) dla wszystkich ekranów i powiadomienia: czas z trasy i tempa jazdy plus opóźnienie z korków. */
        val etaMs: Long
            get() {
                // Tempo jazdy (progress.remainingTimeMs) już obejmuje to, że korek przed nami spowolnił Cię wcześniej:
                // z opóźnienia z korków doliczamy tylko tyle, ile ponad korektę z tempa (bez liczenia tego samego dwa razy)
                val extra = (trafficAheadDelayMs - etaPaceAdjustMs.coerceAtLeast(0L)).coerceAtLeast(0L)
                return (progress?.remainingTimeMs ?: 0L) + extra
            }

        /** Czy na trasie przed nami są korki, zamknięcia albo inne utrudnienia: czas dojazdu na czerwono. */
        val trafficHindrance: Boolean
            get() = aheadIncidents.any { it.jam || it.closure || it.delaySec >= 60 } || ndwHazards.isNotEmpty()
    }

    // Progi zjechania z trasy i zawracania: patrz OffRouteDetector (NavigationEngine.kt)
    private val REROUTE_BACKOFF_MS = longArrayOf(5_000L, 15_000L, 45_000L, 120_000L)   // przerwy po kolejnych nieudanych przeliczeniach
    private const val MESSAGE_SHOW_MS = 9_000L    // tyle widać komunikat o błędzie przeliczania
    private const val BEARING_MIN_SPEED_MS = 2.5  // kurs z GPS uznajemy od tej prędkości (ok. 9 km/h): poniżej jest losowy
    private const val BEARING_VALID_MS = 20_000L  // tyle kierunek jazdy zostaje „znany” bez nowego wiarygodnego odczytu
    private const val STALE_FIX_MS = 3_000L       // tyle bez odczytu GPS = brak fixa (tunel): liczymy pozycję z prędkości
    private const val DEAD_RECKONING_MAX_MS = 45_000L   // najdłużej tyle przesuwamy postęp po trasie bez GPS
    private const val DEAD_RECKONING_STOP_BEFORE_END_M = 60.0   // pozycji szacowanej nie przesuwamy bliżej celu (nie kończymy jazdy „na oko”)
    private const val LAST_KNOWN_MAX_AGE_MS = 120_000L  // starszej ostatniej pozycji systemu nie używamy
    private const val MAX_FIX_AGE_S = 1.0        // wiek odczytu liczony do wyprzedzenia znacznika najwyżej tyle (przy 30 m/s to już 30 m)
    private const val ALTITUDE_SAMPLE_MS = 5_000L // wysokość przeliczamy co tyle (konwerter jest kosztowny)
    private const val ACTIVE_ROUTE_FILE = "active_route.json"   // trasa aktywnej nawigacji (wznowienie bez sieci)
    private const val RECORDING_TMP_FILE = "recording_tmp.csv"  // przyrostowy zapis nagrywanego przejazdu
    private const val RECORDING_FLUSH_MS = 30_000L
    private const val HEADING_MIN_SPEED_MS = 3.0  // kierunek jazdy do serwera tras tylko powyżej tej prędkości (ok. 11 km/h)
    private const val USED_PATH_MIN_M = 60.0      // przejechanej drogi nie omijamy, dopóki nie ma jej co najmniej tyle (ułamkowy zjazd)
    private const val REUSE_EXTRAS_SHARE = 0.9    // nowa trasa pokrywa się ze starą w tylu procentach: fotoradary, korki i paliwo zostają
    private const val ALT_ROUTE_MAX_DIST_M = 100.0   // szybsza trasa: dalej niż tyle od jej początku oferta jest nieaktualna
    private const val URGENT_MANEUVER_M = 150.0   // zapowiedź manewru bliższego niż tyle przerywa inne komunikaty
    private const val LONG_STRAIGHT_M = 1500.0       // prosta dłuższa niż tyle + ostry zakręt = ostrzeżenie „po długiej prostej”
    private const val URGENT_CAMERA_M = 300.0     // ostrzeżenie o fotoradarze bliższym niż tyle też
    private const val MSG_OFFLINE = "Brak sieci: jedź według mapy, trasa przeliczy się po powrocie zasięgu"
    private const val SIM_SPEED_MS = 16.7         // prędkość symulacji: ok. 60 km/h
    private const val POSITION_LEAD_S = 1.2       // stała część wyprzedzenia znacznika (animacja); do niej dochodzi wiek odczytu GPS
    private const val RESUME_MAX_AGE_MS = 6 * 3_600_000L  // starszej niż 6 godzin nawigacji nie proponujemy wznowić
    private const val MANUAL_START_M = 100.0     // trasa rysowana ręcznie: tak blisko pierwszego punktu zaczyna się nawigacja

    private val _state = MutableStateFlow(State())
    val state: StateFlow<State> = _state

    private lateinit var app: Context
    private lateinit var storage: AppStorage
    private var voice: SpeechOut? = null
    private var locationManager: LocationManager? = null
    // Wyjątek w zadaniu pobocznym (stacje, fotoradary, pasy) ma nie zamykać aplikacji w trakcie jazdy
    private val scope = crashSafeScope(Dispatchers.Main) { e -> android.util.Log.e("NavSession", "Błąd w tle", e) }

    private var engine: NavigationEngine? = null
    private val etaTracker = EtaTracker()   // korekta czasu dojazdu o rzeczywiste tempo jazdy
    private var planner = AnnouncementPlanner()
    private val remaining = mutableListOf<GeoPoint>()   // pozostałe przystanki i cel
    private val offRoute = OffRouteDetector()
    private var rerouteFinishedMs = 0L         // kiedy zakończyło się ostatnie przeliczanie (odstęp liczymy od końca)
    private var rerouteFailures = 0            // ile przeliczeń z rzędu się nie udało (do wydłużania przerw)
    private var rerouteNotBeforeMs = 0L        // wcześniej niż to nie próbujemy ponownie
    private var rerouteWanted = false          // zjechaliśmy z trasy, ale przeliczenie nie wyszło (np. brak sieci): ponów po powrocie sieci
    private var rerouteIsPlain = true          // trwające przeliczanie jest zwykłe (bez dodanego przystanku): wolno je przerwać przy utracie sieci
    private var rerouteErrorText: String? = null
    private var planJob: Job? = null           // trwające wyznaczanie trasy przed startem (planAndStart / startLoop)
    private var altJob: Job? = null            // szukanie szybszej trasy
    private var startJob: Job? = null          // budowa silnika trasy poza głównym wątkiem
    private var deadReckonJob: Job? = null
    private val laneJobs = mutableMapOf<String, Job>()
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
    private val announcedCameras = mutableSetOf<String>()   // klucze ze współrzędnych (po zmianie trasy odległość wzdłuż trasy jest inna)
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
    /** Pada teraz (Open-Meteo): zakręty liczone jak na mokrej drodze, nawet gdy w Ustawieniach nie zaznaczono mokrej nawierzchni. */
    @Volatile private var rainNow = false
    private var roadHazardJob: Job? = null
    private var weatherJob: Job? = null
    private val announcedRoadHazards = HashSet<String>()
    private var lastGlareAnnounceMs = 0L
    private val avoidedClosures = mutableListOf<GeoPoint>()

    private var uiVisible = false
    private var carVisible = false
    private var gpsOn = false
    private var gpsIntervalMs = 0L
    private val recorded = mutableListOf<Pair<GeoPoint, Long>>()
    private var lastFixForBearing: GeoPoint? = null
    private var arrowGen = -1                      // dla której trasy (routeGen) policzono miejsca strzałek kierunku
    private var arrowAlongs = DoubleArray(0)
    private var lastOfflineMsgMs = 0L
    private var lastBearingMs = 0L                 // kiedy ostatnio mieliśmy wiarygodny kierunek jazdy
    private var lastFixPos: GeoPoint? = null       // poprzedni odczyt (do prędkości z przemieszczenia)
    private var lastFixElapsedMs = 0L
    private var lastFixAgeS = 0.0                  // wiek ostatniego odczytu GPS w chwili odbioru (s)
    private var lastSpeedMs = 0.0
    private val speedFilter = SpeedFilter()
    private var lastGpsReconfigMs = 0L
    private var lastAltMs = 0L
    private var altConverter: Any? = null          // jedna instancja AltitudeConverter (API 34+)
    private var pendingRecordFlush = 0             // ile punktów nagrania już zapisano w pliku tymczasowym
    private var lastRecordFlushMs = 0L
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
    private var lastProfileEngine: NavigationEngine? = null   // zmiana silnika (przeliczenie trasy) wymusza nowe zakręty od razu

    /**
     * Kierunek jazdy bez „skakania”: z GPS tylko przy pewnym odczycie i prędkości od [BEARING_MIN_SPEED_MS] (ok. 9 km/h),
     * w innym razie z przesunięcia o co najmniej 8 m, ale tylko gdy prędkość odczytu to potwierdza (na postoju szum
     * GPS „przesuwa” pozycję o kilka metrów i dawałby losowy kierunek). Zwraca null, gdy nie ma świeżego, wiarygodnego kierunku.
     */
    private fun movementBearing(location: Location, here: GeoPoint): Double? {
        val reliable = location.hasBearing() && location.hasSpeed() && location.speed > BEARING_MIN_SPEED_MS &&
                (!location.hasBearingAccuracy() || location.bearingAccuracyDegrees < 25f)
        val prev = lastFixForBearing
        if (reliable) {
            lastFixForBearing = here
            lastBearingMs = System.currentTimeMillis()
            return location.bearing.toDouble()
        }
        if (prev == null) {
            lastFixForBearing = here
            return null
        }
        // Bez potwierdzenia prędkością (lub gdy odczyt jej nie podaje) przesunięcie traktujemy jak szum
        val moving = if (location.hasSpeed()) location.speed > 1.5f else lastSpeedMs > 1.5
        if (moving && Geo.distance(prev, here) >= 8.0) {
            lastFixForBearing = here
            lastBearingMs = System.currentTimeMillis()
            return Geo.bearing(prev, here)
        }
        return null
    }

    /** Czy kierunek jazdy jest wiarygodny: był świeży odczyt, a na postoju zostaje ostatni znany. */
    private fun bearingKnownNow(nowMs: Long, speedKmh: Int?): Boolean {
        if (lastBearingMs == 0L) return false
        return nowMs - lastBearingMs <= BEARING_VALID_MS || (speedKmh ?: 0) < 4
    }

    /** Kierunek drogi w miejscu znacznika (podczas jazdy po trasie), albo null poza trasą. */
    fun snappedBearing(): Double? = lastSnapBearing

    /** Propozycja szybszej trasy, gdy na obecnej jest korek. */
    /** Podsumowanie przejazdu po dojechaniu do celu: dystans, czas, średnia prędkość i krętość trasy. */
    data class TripSummary(
        val destination: String,
        val distanceM: Double,
        val durationMs: Long,
        val avgKmh: Int,
        val curvesText: String,
        val route: RouteResult
    )

    private var tripStartMs = 0L
    private var tripStartDistanceM = 0.0

    /** Zamyka kartę podsumowania po dojechaniu. */
    fun dismissTripSummary() = update { it.copy(tripSummary = null) }

    data class AltOffer(val route: RouteResult, val savingMin: Int, val gen: Int = 0)   // gen: numer trasy (routeGen), dla której policzono ofertę

    private val recordedExtra = mutableListOf<Pair<Double?, Double?>>()   // (wysokość, prędkość) dla punktów nagrania
    private val laneCache = mutableMapOf<String, List<Lane>?>()
    private val viaAlongs = mutableListOf<Double>()   // gdzie na trasie leżą kolejne punkty pośrednie (metry od startu)

    private val laneLoading = mutableSetOf<String>()
    private var altDismissedMs = 0L

    private var gpsFixMs = 0L
    private const val WEAK_FIX_M = 80f   // odczyty gorsze niż tyle pomijamy, gdy dopiero co mieliśmy dobry
    private var altSmoothed: Double? = null   // ostatnia wysokość z filtra (do nagrań)
    private val altFilter = AltitudeFilter()

    /** Wspólna obsługa odczytu pozycji (z systemowego GPS-u albo z Fused Location Provider). */
    private fun onFix(location: Location) {
        if (simJob?.isActive == true) return // w symulacji ignorujemy prawdziwy GPS
        val nowMs = System.currentTimeMillis()
        val acc = if (location.hasAccuracy()) location.accuracy else null
        // Słaby odczyt (tunel, wąskie ulice, sieć zamiast GPS) pomijamy, gdy dopiero co mieliśmy dobry: dotyczy każdego źródła, także poza nawigacją
        if (acc != null && acc > WEAK_FIX_M && nowMs - gpsFixMs < 10_000L) return
        gpsFixMs = nowMs
        val here = GeoPoint(location.latitude, location.longitude)
        // Wiek odczytu: GPS podaje pozycję sprzed kilkudziesięciu do kilkuset ms
        lastFixAgeS = ((android.os.SystemClock.elapsedRealtimeNanos() - location.elapsedRealtimeNanos) / 1e9).coerceIn(0.0, MAX_FIX_AGE_S)
        val elapsedMs = android.os.SystemClock.elapsedRealtime()
        // Prędkość: z odczytu, a gdy odbiornik jej nie podaje, z przemieszczenia od poprzedniego odczytu
        val speedMs: Double? = if (location.hasSpeed()) location.speed.toDouble() else {
            val pp = lastFixPos
            val dt = (elapsedMs - lastFixElapsedMs) / 1000.0
            if (pp != null && dt in 0.4..6.0) Geo.distance(pp, here) / dt else null
        }
        lastFixPos = here
        lastFixElapsedMs = elapsedMs
        lastSpeedMs = speedMs ?: 0.0
        // Licznik pokazuje prędkość wygładzoną (bez wahań ±3 km/h przy tempomacie); logika dalej korzysta z surowej lastSpeedMs
        val s = speedMs?.let { speedFilter.update(it, elapsedMs) }
        handleLocation(here, movementBearing(location, here), s, acc)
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
        try { locationManager?.removeUpdates(fusedListener) } catch (e: Throwable) { logIgnored("NavSession", e) }
        fusedActive = false
    }

    /** Odczyt z Fused: ta sama obsługa co z GPS-u. */
    private fun onFusedFix(location: Location) = onFix(location)   // filtr słabych odczytów jest w onFix (dla każdego źródła)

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
            // Sieć nie zna prędkości: zostaje ostatnia (inaczej licznik by migał, a kierunek tracił sens)
            handleLocation(
                GeoPoint(location.latitude, location.longitude), null, _state.value.speedKmh,
                if (location.hasAccuracy()) location.accuracy else null
            )
        }

        override fun onProviderEnabled(provider: String) {}
        override fun onProviderDisabled(provider: String) {}

        @Deprecated("Wymagane tylko na starszych Androidach")
        override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
    }

    /**
     * Wysokość nad poziomem morza do pola „Wys.” ([AltitudeFilter]): z barometru zakotwiczonego dokładnym GNSS-em,
     * a bez barometru z GNSS bez słabych odczytów (przy braku wiarygodnego odczytu pole znika).
     */
    private fun handleAltitude(location: Location) {
        val tMs = android.os.SystemClock.elapsedRealtime()
        val speedMs = if (location.hasSpeed()) location.speed.toDouble() else lastSpeedMs
        if (android.os.Build.VERSION.SDK_INT >= 34 && location.hasMslAltitude()) {
            altFilter.onGnss(location.mslAltitudeMeters, verticalAccuracy(location), speedMs, tMs)
            publishAltitude(tMs)
            return
        }
        if (!location.hasAltitude() || tMs - lastAltMs < ALTITUDE_SAMPLE_MS) {
            publishAltitude(tMs)   // wysokość zmienia się wolno: nie przeliczamy jej przy każdym odczycie, ale barometr i ukrywanie działają dalej
            return
        }
        lastAltMs = tMs
        val acc = verticalAccuracy(location)
        if (android.os.Build.VERSION.SDK_INT >= 34) {
            // GPS podaje wysokość nad elipsoidą; Android przelicza ją na wysokość nad poziomem morza
            val copy = Location(location)
            val converter = (altConverter as? android.location.altitude.AltitudeConverter)
                ?: android.location.altitude.AltitudeConverter().also { altConverter = it }
            scope.launch(Dispatchers.IO) {
                try {
                    converter.addMslAltitudeToLocation(app, copy)
                    if (copy.hasMslAltitude()) {
                        val m = copy.mslAltitudeMeters
                        withContext(Dispatchers.Main) {
                            altFilter.onGnss(m, acc, speedMs, tMs)
                            publishAltitude(android.os.SystemClock.elapsedRealtime())
                        }
                    }
                } catch (e: Exception) {
                    // brak danych do przeliczenia: wysokość się nie zmienia
                }
            }
        } else {
            // Starsze Androidy: przybliżona poprawka dla Holandii (ok. 43 m różnicy elipsoida–morze)
            altFilter.onGnss(location.altitude - 43.0, acc, speedMs, tMs)
            publishAltitude(tMs)
        }
    }

    /** Niedokładność pionowa odczytu w metrach (null = urządzenie jej nie podaje). */
    private fun verticalAccuracy(location: Location): Float? = when {
        android.os.Build.VERSION.SDK_INT >= 34 && location.hasMslAltitudeAccuracy() -> location.mslAltitudeAccuracyMeters
        location.hasVerticalAccuracy() -> location.verticalAccuracyMeters
        else -> null
    }

    /** Wysokość z filtra do stanu; tylko gdy zmienia się to, co widać (pełne metry), żeby nie budzić interfejsu bez potrzeby. */
    private fun publishAltitude(tMs: Long) {
        val v = altFilter.current(tMs)
        altSmoothed = v
        if (v?.let { Math.round(it) } != _state.value.altitudeM?.let { Math.round(it) }) update { it.copy(altitudeM = v) }
    }

    // --- Barometr (ciśnienie): zmiany wysokości bez szumu GNSS; nie wszystkie telefony go mają ---
    private val pressureListener = object : android.hardware.SensorEventListener {
        override fun onSensorChanged(event: android.hardware.SensorEvent) {
            altFilter.onPressure(event.values[0].toDouble(), android.os.SystemClock.elapsedRealtime())
        }
        override fun onAccuracyChanged(sensor: android.hardware.Sensor?, accuracy: Int) {}
    }
    private var baroOn = false

    private fun startBarometer() {
        if (baroOn) return
        try {
            val sm = app.getSystemService(Context.SENSOR_SERVICE) as? android.hardware.SensorManager ?: return
            val sensor = sm.getDefaultSensor(android.hardware.Sensor.TYPE_PRESSURE) ?: return   // bez barometru zostaje sam GNSS
            baroOn = sm.registerListener(pressureListener, sensor, 1_000_000)   // odczyt co ok. 1 s
        } catch (e: Exception) {
            baroOn = false
        }
    }

    private fun stopBarometer() {
        if (!baroOn) return
        try {
            (app.getSystemService(Context.SENSOR_SERVICE) as? android.hardware.SensorManager)?.unregisterListener(pressureListener)
        } catch (e: Exception) { logIgnored("NavSession", e) }
        baroOn = false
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
        (voice as? VoiceGuide)?.onPolishVoiceMissing = {
            update { it.copy(message = "Brak polskiego głosu: zainstaluj go w ustawieniach syntezatora mowy") }
        }
        locationManager = app.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val s = storage.loadSettings().also { settingsCache = it }
        voice?.setPreferredVoice(s.voiceName)
        RouteApi.serverKey = s.serverKey
        wetRoad = s.wetRoad
        _state.value = _state.value.copy(voiceOn = s.voiceOn, voiceMode = s.voiceMode, simulate = s.simulate, profile = s.defaultProfile)
        registerNetworkCallback()
        recoverRecording()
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
        val wanted = desiredIntervalMs()
        if (need && hasPermission()) {
            if (gpsOn && gpsIntervalMs != wanted) {
                manager.removeUpdates(listener)
                manager.removeUpdates(netListener)
                stopFused()
                gpsOn = false
            }
            if (!gpsOn) {
                try {
                    // Ostatnia pozycja systemu tylko świeża: sprzed godziny pokazałaby znacznik w złym miejscu
                    val fresh = { l: Location? -> l != null && System.currentTimeMillis() - l.time < LAST_KNOWN_MAX_AGE_MS }
                    val last = manager.getLastKnownLocation(LocationManager.GPS_PROVIDER)?.takeIf(fresh)
                        ?: manager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)?.takeIf(fresh)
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
                    startBarometer()
                } catch (e: Exception) {
                    update { it.copy(message = userErrorText(e, "GPS niedostępny")) }
                }
            }
        } else if (!need && gpsOn) {
            manager.removeUpdates(listener)
            manager.removeUpdates(netListener)
            stopFused()
            stopBarometer()
            gpsOn = false
        }
    }

    /**
     * Jak często prosić o pozycję: 500 ms tylko, gdy ekran jest widoczny (telefon albo auto), jedziemy szybciej niż ok. 30 km/h
     * i telefon nie oszczędza baterii; w pozostałych przypadkach co 1000 ms (płynność na ekranie wygaszonym i tak nie jest potrzebna).
     * Histereza: raz włączone 500 ms zostaje do spadku poniżej 20 km/h.
     */
    private fun desiredIntervalMs(): Long {
        val st = _state.value
        if (!st.navigating) return 1000L
        val screenOn = uiVisible || carVisible
        val powerSave = try {
            (app.getSystemService(Context.POWER_SERVICE) as android.os.PowerManager).isPowerSaveMode
        } catch (e: Exception) { false }
        if (!screenOn || powerSave) return 1000L
        val kmh = st.speedKmh ?: 0
        return if (kmh > 30 || (gpsIntervalMs == 500L && kmh > 20)) 500L else 1000L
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
        update { it.copy(voiceOn = s.voiceOn, voiceMode = s.voiceMode, simulate = s.simulate || testRide) }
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
        if (mode == "off") voice?.stopSpeaking()   // wyciszenie przerywa mówione zdanie i czyści kolejkę
    }

    fun clearMessage() = update { it.copy(message = null) }

    /** Start usługi w tle; gdy system go odrzuci (np. start z auta przy zablokowanym telefonie), pokazujemy przyczynę. */
    private fun startForegroundGuard() {
        if (!NavForegroundService.start(app)) {
            NavForegroundService.issue.value?.let { msg -> update { it.copy(message = msg) } }
        }
    }

    // =================================================================
    // Nawigacja
    // =================================================================

    /** Zeruje wszystko, co należy do jednej nawigacji (nowy start i koniec): żeby nic ze starej trasy nie przeciekało do nowej. */
    private fun resetNavFields() {
        offRoute.reset()
        rerouteFinishedMs = 0L
        rerouteFailures = 0
        rerouteNotBeforeMs = 0L
        rerouteWanted = false
        rerouteErrorText = null
        overLimitCount = 0
        nearEndSince = 0L
        curveKeyShown = null
        lastSnapAlong = null
        lastSnapBearing = null
        lastFixForBearing = null
        lastBearingMs = 0L
        snapIn = null
        snapOut = null
        lastProfileAlong = -1e9
        arrowGen = -1
        announcedCurves.clear()
        announcedRoadHazards.clear()
        announcedCameras.clear()
        announcedIncidents.clear()
        avoidedClosures.clear()
        viaAlongs.clear()
    }

    /** Trwa jazda testowa z menu „Tryb testowy ekranu auta” (symulacja niezależna od ustawienia „Tryb testowy”). */
    @Volatile private var testRide = false

    /**
     * Jazda testowa ekranu auta: syntetyczna pętla ok. 6 km od [from] (albo od stałego punktu w Holandii, gdy nie ma GPS),
     * bez serwera tras. Są dwa zakręty i odcinki z limitami 50 oraz 90 km/h, więc suwak prędkości wywołuje ostrzeżenie o
     * przekroczeniu, a zakręty testują kartę manewru i latarnię. Symulacja jedzie po trasie z prędkością z [setSimSpeed].
     */
    fun startTestRide(from: GeoPoint?) {
        val o = from ?: GeoPoint(52.722114, 4.856203)
        val mLat = 1.0 / 111_320.0
        val mLon = 1.0 / (111_320.0 * Math.cos(Math.toRadians(o.lat)))
        fun pt(eastM: Double, northM: Double) = GeoPoint(o.lat + northM * mLat, o.lon + eastM * mLon)
        // Odcinki: wschód 2 km, łuk w lewo na północ 2 km, łuk w prawo na wschód 2 km; punkty co 50 m
        val corners = listOf(0.0 to 0.0, 2000.0 to 0.0, 2000.0 to 2000.0, 4000.0 to 2000.0)
        val pts = ArrayList<GeoPoint>()
        for (i in 0 until corners.size - 1) {
            val (x0, y0) = corners[i]; val (x1, y1) = corners[i + 1]
            val n = (Math.hypot(x1 - x0, y1 - y0) / 50.0).toInt()
            for (k in 0 until n) pts.add(pt(x0 + (x1 - x0) * k / n, y0 + (y1 - y0) * k / n))
        }
        pts.add(pt(corners.last().first, corners.last().second))
        val perLeg = pts.size / 3
        val route = RouteResult(
            points = pts, distanceM = 6000.0, timeMs = 6000_000L / 20,
            instructions = listOf(
                Instruction("Jazda testowa › na wschód", Sign.CONTINUE, 2000.0, 0),
                Instruction("Skręć w lewo na Testowa Północ", Sign.LEFT, 2000.0, perLeg),
                Instruction("Skręć w prawo na Testowa Wschód", Sign.RIGHT, 2000.0, perLeg * 2),
                Instruction("Cel: koniec jazdy testowej", Sign.FINISH, 0.0, pts.lastIndex)
            ),
            speedLimits = listOf(
                SpeedInterval(0, perLeg, 50),
                SpeedInterval(perLeg, pts.size, 90)
            )
        )
        start(route, listOf(Waypoint(pts.first(), "Start testu"), Waypoint(pts.last(), "Koniec testu")), "auto", forceSimulate = true)
    }

    /** Start nawigacji gotową trasą (z telefonu albo z podglądu tras w samochodzie). */
    fun start(route: RouteResult, waypoints: List<Waypoint>, profile: String, manualStart: Boolean = false, forceSimulate: Boolean = false) {
        val s = storage.loadSettings().also { settingsCache = it }
        val sim = s.simulate || forceSimulate
        testRide = forceSimulate
        val loc = _state.value.location
        if (!sim && loc == null) {
            update { it.copy(planning = false, message = "Czekam na sygnał GPS… Wyjdź na zewnątrz albo włącz tryb testowy.") }
            return
        }

        // Zapis w historii
        if (waypoints.size >= 2 && !forceSimulate) {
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
        planJob?.cancel()
        planJob = null
        startJob?.cancel()
        altJob?.cancel()
        cancelLaneJobs()
        engine = null          // silnik powstaje poza głównym wątkiem (kilkadziesiąt tysięcy punktów); do tego czasu telefon pokazuje tylko pozycję
        etaTracker.reset()
        val gen = ++routeGen
        planner = AnnouncementPlanner()
        resetNavFields()
        remaining.clear()
        tripStartMs = System.currentTimeMillis()
        tripStartDistanceM = route.distanceM
        // Jeśli jesteś daleko od startu trasy, nawigacja najpierw doprowadzi Cię do startu
        val farFromStart = !sim && loc != null && waypoints.isNotEmpty() &&
                Geo.distance(loc, waypoints.first().point) > 150
        val points = waypoints.map { it.point }
        // Trasa rysowana ręcznie: pierwszy punkt to start (nie cel dojazdu), więc zostaje poza listą pozostałych punktów
        manualRoute = manualStart && waypoints.size >= 2
        manualStarted = !manualRoute || sim      // w trybie testowym symulacja rusza od razu od startu trasy
        lastApproachText = null
        remaining.addAll(if (farFromStart && !manualRoute) points else points.drop(1))

        update {
            it.withoutRouteExtras().copy(
                navigating = true, arrived = false, progress = null, route = route,
                waypoints = waypoints, stopsAhead = remaining.dropLast(1).toList(), profile = profile, rerouting = false, planning = false,
                message = null, simulate = sim, voiceOn = s.voiceOn, voiceMode = s.voiceMode,
                hazardText = null, hazardKind = null, sectionActive = false, cameras = emptyList(),
                fuel = emptyList(), incidents = emptyList(), ndwHazards = emptyList(), trafficDelaySec = 0,
                maneuverLine = emptyList(), maneuverHead = null, turnArrows = emptyList(), curveSeries = null,
                curveLine = emptyList(), curveProfile = emptyList(), corners = emptyList(), delayNote = null, lanes = null, altOffer = null,
                etaPaceAdjustMs = 0L, gpsStale = false, tripSummary = null
            )
        }
        if (!forceSimulate) {   // jazda testowa nie zostaje w historii ani do wznowienia
            persistActive()
            persistRoute(route)
        }
        say("Nawigacja rozpoczęta")
        if (!androidx.core.app.NotificationManagerCompat.from(app).areNotificationsEnabled()) {
            update {
                it.copy(message = "Powiadomienia MapZ są wyłączone. Włącz je w ustawieniach telefonu, " +
                        "żeby widzieć nawigację na ekranie blokady.")
            }
        }
        startForegroundGuard()
        updateGps()
        startDeadReckoning()
        val targets = remaining.toList()
        startJob = scope.launch {
            val eng = withContext(Dispatchers.Default) { NavigationEngine(route) }
            if (routeGen != gen || !_state.value.navigating) return@launch
            val via = withContext(Dispatchers.Default) { computeViaAlongs(route, targets) }
            if (routeGen != gen || !_state.value.navigating) return@launch
            engine = eng
            viaAlongs.clear()
            viaAlongs.addAll(via)
            loadExtras(route)
            loadRoadHazards(route)   // przejazdy kolejowe i szkoły od pierwszego metra (wcześniej dopiero po przeliczeniu)
            if (sim) startSimulation() else stopSimulation()
        }
    }

    /** Wyznacza trasę i od razu rusza (np. cel wybrany w samochodzie). */
    fun planAndStart(waypoints: List<Waypoint>, profile: String) {
        planJob?.cancel()   // nowe żądanie zastępuje poprzednie
        update { it.copy(planning = true, message = null) }
        val job = scope.launch {
            try {
                val avoid = settings().avoid
                val r = withContext(Dispatchers.IO) { RouteApi.route(waypoints.map { it.point }, profile, avoid) }
                planJob = null   // dalej start() sam ustawia planning = false
                start(r, waypoints, profile)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                update { it.copy(message = userErrorText(e, "Nie udało się wyznaczyć trasy")) }
            } finally {
                // Anulowane (stop/nowe żądanie) wyznaczanie nie zeruje flagi nowego
                if (planJob === coroutineContext[Job]) {
                    planJob = null
                    update { it.copy(planning = false) }
                }
            }
        }
        planJob = job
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
        planJob?.cancel()
        update { it.copy(planning = true, message = null) }
        val job = scope.launch {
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
                val eng = withContext(Dispatchers.Default) { NavigationEngine(loop, computeCurves = false) }
                val waypoints = buildList {
                    add(Waypoint(here, "Moja pozycja"))
                    listOf(0.2, 0.4, 0.6, 0.8).forEachIndexed { i, f -> add(Waypoint(eng.pointAlong(eng.totalM * f), "Pętla ${i + 1}")) }
                    add(Waypoint(here, "Meta (start pętli)"))
                }
                planJob = null
                start(loop, waypoints, profile)
                if (usedKm != distanceKm) {
                    update { it.copy(message = "Z tego miejsca nie ma dość dróg na $distanceKm km — pętla $usedKm km") }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                update { it.copy(message = userErrorText(e, "Nie udało się wyznaczyć pętli")) }
            } finally {
                if (planJob === coroutineContext[Job]) {
                    planJob = null
                    update { it.copy(planning = false) }
                }
            }
        }
        planJob = job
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

    /** Dotychczasowy ślad nagrania (do czerwonej linii na mapie telefonu i auta). Pusty, gdy nie nagrywamy. */
    fun recordedTrack(): List<GeoPoint> = recorded.map { it.first }

    /** Przycisk nagrywania: start albo stop (po stopie nagranie czeka na zapis jako GPX). */
    fun toggleRecording() {
        if (_state.value.recording) stopRecording() else startRecording()
    }

    fun startRecording() {
        recorded.clear()
        recordedExtra.clear()
        deleteRecordingTmp()
        pendingRecordFlush = 0
        lastRecordFlushMs = System.currentTimeMillis()
        update { it.copy(recording = true, recordedM = 0.0, recordStartMs = System.currentTimeMillis(), finishedRecording = null) }
        _state.value.location?.let {
            recorded.add(it to System.currentTimeMillis())
            recordedExtra.add(altSmoothed to null)
        }
        updateGps()
        startForegroundGuard()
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
            val tmpFile = java.io.File(app.filesDir, RECORDING_TMP_FILE)
            // Ta sama kolejka co dopisywanie do pliku roboczego: plik roboczy znika dopiero po udanym zapisie przejazdu,
            // więc ubicie procesu w trakcie zapisu nie gubi przejazdu
            scope.launch(fileDispatcher) {
                try {
                    RideStore.save(app, ride)
                    synchronized(recordFileLock) { tmpFile.delete() }
                } catch (e: Exception) {
                    android.util.Log.w("NavSession", "Zapis przejazdu nieudany, plik roboczy zostaje", e)
                }
            }
        } else {
            deleteRecordingTmp()
        }
        pendingRecordFlush = 0
        update { it.copy(recording = false, recordedCount = 0, finishedRecording = if (track.size >= 2) track else null) }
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
        // Odczyt GPS jest zawsze trochę spóźniony: wiek odczytu w chwili odbioru plus płynne dojście znacznika ok. 1 s.
        // Przesuwamy znacznik do przodu wzdłuż trasy o drogę przejechaną w tym czasie (prędkość × czas, ciągle, bez progu),
        // żeby na skrzyżowaniu był tam, gdzie naprawdę jesteś. Pozycji szacowanej bez GPS nie wyprzedzamy.
        val speedMs = (_state.value.speedKmh ?: 0) / 3.6
        val lead = if (_state.value.gpsStale) 0.0 else speedMs * (POSITION_LEAD_S + lastFixAgeS)
        val along = eng.totalM - pr.remainingM + lead
        // Strzałka wskazuje dokładnie wzdłuż drogi (kierunek odcinka trasy kilka metrów dalej)
        lastSnapAlong = along
        lastSnapBearing = if (speedMs > 1.5) pointAndBearingAt(along)?.second else lastSnapBearing
        return eng.pointAlong(along)
    }

    /** Zapisuje pozostałe punkty trasy, żeby po ubiciu procesu można było wznowić jazdę. */
    private var lastActiveSavedMs = 0L

    private fun persistActive() {
        val st = _state.value
        if (!st.navigating || remaining.isEmpty()) return
        val labelled = remaining.map { p ->
            val w = st.waypoints.minByOrNull { Geo.distance(it.point, p) }
            Waypoint(p, if (w != null && Geo.distance(w.point, p) < 50.0) w.label else "Cel")
        }
        lastActiveSavedMs = System.currentTimeMillis()
        storage.saveActiveNav(ActiveNav(labelled, st.profile, lastActiveSavedMs))
    }

    /** Zapisuje całą trasę aktywnej nawigacji do pliku (w tle): po ubiciu procesu bez sieci wznowimy jazdę bez pytania serwera. */
    private fun persistRoute(route: RouteResult) {
        val file = java.io.File(app.filesDir, ACTIVE_ROUTE_FILE)
        scope.launch(fileDispatcher) {
            try { file.writeText(RouteApi.serialize(route)) } catch (e: Exception) { logIgnored("NavSession", e) }
        }
    }

    private fun deleteRouteFile() {
        val file = java.io.File(app.filesDir, ACTIVE_ROUTE_FILE)
        scope.launch(fileDispatcher) {
            try { file.delete() } catch (e: Exception) { logIgnored("NavSession", e) }
        }
    }

    /**
     * Niedokończona nawigacja z poprzedniego uruchomienia (nie starsza niż 6 godzin) albo null.
     * Nie wymaga sieci: zapisane punkty i profil wystarczą, a [resume] przy braku sieci użyje trasy zapisanej w pliku.
     */
    fun pendingResume(): ActiveNav? {
        if (!::storage.isInitialized || _state.value.navigating) return null
        val a = storage.loadActiveNav() ?: return null
        if (System.currentTimeMillis() - a.savedAt > RESUME_MAX_AGE_MS) {
            storage.saveActiveNav(null)
            deleteRouteFile()
            return null
        }
        return a
    }

    /** Użytkownik nie chce wznawiać: kasujemy zapis. */
    fun dismissResume() {
        resumeAwaitingFix = null
        if (::storage.isInitialized) {
            storage.saveActiveNav(null)
            deleteRouteFile()
        }
    }

    /** Wznowienie, które czeka na pierwszy fiks GPS (patrz [resume]). */
    private var resumeAwaitingFix: ActiveNav? = null

    /**
     * Wznawia jazdę: trasa z bieżącej pozycji przez pozostałe punkty do celu.
     * Bez sieci używa trasy zapisanej w pliku (jeśli jest), a po powrocie sieci i zjechaniu z niej przeliczy się sama.
     * Zwraca true, gdy jazda już się planuje albo startuje; false, gdy czeka na pierwszy fiks GPS (wtedy ruszy sama).
     */
    fun resume(a: ActiveNav, fix: GeoPoint? = null): Boolean {
        val here = fix ?: _state.value.location
        if (here == null && !settings().simulate) {
            // Bez fiksu nie ma skąd liczyć trasy: oferta czeka i rusza sama przy pierwszej lokalizacji (karta w aucie
            // i okno na telefonie są już zamknięte, więc inaczej wznowienie po cichu by przepadło)
            resumeAwaitingFix = a
            update { it.copy(message = "Czekam na sygnał GPS… Nawigacja ruszy z Twojej pozycji.") }
            return false
        }
        resumeAwaitingFix = null
        val from = here ?: a.remaining.first().point
        val waypoints = listOf(Waypoint(from, MY_POSITION_LABEL)) + a.remaining
        if (_state.value.online) {
            planAndStart(waypoints, a.profile)
            return true
        }
        planJob?.cancel()
        update { it.copy(planning = true, message = null) }
        val file = java.io.File(app.filesDir, ACTIVE_ROUTE_FILE)
        val job = scope.launch {
            try {
                val cached = withContext(fileDispatcher) {
                    try { if (file.exists()) RouteApi.deserialize(file.readText()) else null } catch (e: Exception) { null }
                }
                planJob = null
                if (cached != null) {
                    start(cached, waypoints, a.profile)
                    update { it.copy(message = "Brak sieci: wznowiono trasę zapisaną w telefonie") }
                } else {
                    update { it.copy(planning = false, message = "Brak sieci: nie mogę wyznaczyć trasy. Spróbuj, gdy wróci zasięg.") }
                }
            } finally {
                if (planJob === coroutineContext[Job]) {
                    planJob = null
                    update { it.copy(planning = false) }
                }
            }
        }
        planJob = job
        return true
    }

    fun stop() {
        resumeAwaitingFix = null
        testRide = false
        stopSimulation()
        storage.saveActiveNav(null)   // jazda zakończona przez użytkownika albo dojazd: nie ma czego wznawiać
        deleteRouteFile()
        rerouteJob?.cancel()
        rerouteJob = null
        planJob?.cancel()
        planJob = null
        startJob?.cancel()
        startJob = null
        altJob?.cancel()
        altJob = null
        deadReckonJob?.cancel()
        deadReckonJob = null
        cancelLaneJobs()
        engine = null
        etaTracker.reset()
        manualRoute = false
        manualStarted = true
        lastApproachText = null
        remaining.clear()
        fuelJob?.cancel()
        cameraJob?.cancel()
        trafficJob?.cancel()
        ndwJob?.cancel()
        roadHazardJob?.cancel()
        fuelRoute = null
        fuelCoveredToM = 0.0
        resetNavFields()
        routeGen++   // unieważnia wyniki, które dopiero wracają z tła (silnik, stacje, szybsza trasa)
        update {
            it.withoutRouteExtras().copy(navigating = false, arrived = false, progress = null, route = null,
                rerouting = false, planning = false, hazardText = null, hazardKind = null,
                sectionActive = false, cameras = emptyList(), fuel = emptyList(),
                fuelLoading = false, fuelError = null, message = null,
                incidents = emptyList(), ndwHazards = emptyList(), trafficDelaySec = 0, lanes = null, altOffer = null,
                maneuverLine = emptyList(), maneuverHead = null, turnArrows = emptyList(), curveSeries = null,
                curveLine = emptyList(), curveProfile = emptyList(), corners = emptyList(), delayNote = null, etaPaceAdjustMs = 0L,
                stopsAhead = emptyList(), gpsStale = false)
        }
        laneCache.clear()
        laneLoading.clear()
        if (!_state.value.recording) NavForegroundService.stop(app)
        updateGps()
    }

    /**
     * Dodaje przystanek (np. stację paliw) w czasie jazdy.
     * Przystanek trafia we właściwe miejsce trasy, a trasa przelicza się od razu.
     * Lista przystanków i komunikat „Dodano przystanek” zmieniają się dopiero po udanym przeliczeniu:
     * gdy się nie uda (brak sieci), jedziemy dalej starą trasą i nie ma „fantomowego” przystanku.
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
        val newRemaining = remaining.toMutableList().also { it.add(index.coerceAtLeast(0), point) }
        val wps = st.waypoints.toMutableList()
        wps.add((wps.size - 1).coerceAtLeast(0), Waypoint(point, label))
        reroute(from, force = true, newRemaining = newRemaining, newWaypoints = wps, doneSpeech = "Dodano przystanek")
    }

    /**
     * Zmienia cel w czasie jazdy (np. miejsce stuknięte na mapie): przystanki przed celem zostają, ostatni punkt trasy
     * zastępuje [point]. Jak [addStop]: zmiana dopiero po udanym przeliczeniu, a bez sieci jedziemy starą trasą.
     */
    fun changeDestination(point: GeoPoint, label: String) {
        val st = _state.value
        if (!st.navigating || remaining.isEmpty()) return
        val from = st.location ?: return
        if (manualRoute && !manualStarted) {
            update { it.copy(message = "Cel zmienisz po dojechaniu do startu trasy") }
            return
        }
        val newRemaining = remaining.dropLast(1) + point
        val wps = st.waypoints.toMutableList()
        if (wps.isEmpty()) wps.add(Waypoint(point, label)) else wps[wps.lastIndex] = Waypoint(point, label)
        reroute(from, force = true, newRemaining = newRemaining, newWaypoints = wps, doneSpeech = "Zmieniono cel")
    }

    /**
     * Pomija najbliższy przystanek pośredni i przelicza trasę dalej (przycisk „Pomiń” na telefonie i w aucie).
     * Działa tylko, gdy jest jakiś przystanek przed celem; sam cel zostaje. Jak [addStop]: zmiana dopiero po udanym przeliczeniu.
     */
    fun skipNextStop() {
        val st = _state.value
        if (!st.navigating || remaining.size <= 1) return
        val from = st.location ?: return
        if (manualRoute && !manualStarted) return
        val newRemaining = remaining.drop(1)
        val skipped = remaining[0]
        val wps = st.waypoints.toMutableList()
        val at = wps.indexOfFirst { it.point == skipped }
        if (at >= 0) wps.removeAt(at)
        reroute(from, force = true, newRemaining = newRemaining, newWaypoints = wps, doneSpeech = "Pominięto przystanek")
    }

    // =================================================================
    // Wnętrze
    // =================================================================

    /**
     * Obsługa nowej pozycji. [accuracyM] to dokładność odczytu (null = nieznana, np. symulacja), [synthetic] = true dla pozycji
     * policzonej z prędkości po utracie GPS (dead reckoning): taka pozycja nie jest nagrywana i nie służy do wykrywania zjazdu z trasy.
     * Woła ją GPS, symulacja i dead reckoning: błąd przy jednym odczycie pomija ten odczyt, a nawigacja jedzie dalej
     * (zamiast zamknąć aplikację w trakcie jazdy).
     */
    private fun handleLocation(p: GeoPoint, bearing: Double?, speed: Int?, accuracyM: Float? = null, synthetic: Boolean = false) {
        try {
            handleLocationUnsafe(p, bearing, speed, accuracyM, synthetic)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            android.util.Log.e("NavSession", "Błąd obsługi pozycji", e)
        }
    }

    private fun handleLocationUnsafe(p: GeoPoint, bearing: Double?, speed: Int?, accuracyM: Float?, synthetic: Boolean) {
        val st = _state.value
        // Wznowienie czekało na pierwszy fiks GPS (patrz resume): teraz ma skąd liczyć trasę
        resumeAwaitingFix?.let { a ->
            if (!synthetic && !st.navigating) {
                resumeAwaitingFix = null
                scope.launch { resume(a, p) }
            } else if (st.navigating) resumeAwaitingFix = null
        }
        val nowMs = System.currentTimeMillis()
        // Długa jazda: odświeżamy znacznik czasu zapisu wznowienia, żeby po ubiciu procesu oferta nie wygasła po 6 h od startu
        if (st.navigating && !synthetic && resumeStampStale(nowMs, lastActiveSavedMs)) persistActive()
        var next = st.copy(
            // Szum GPS przy postoju (1-2 km/h) pokazywał „jedzie”: poniżej 3 km/h liczymy 0
            location = p, bearing = bearing ?: st.bearing, speedKmh = speed?.let { if (it in 1..2) 0 else it }, accuracyM = accuracyM,
            bearingKnown = bearingKnownNow(nowMs, speed), gpsStale = synthetic
        )

        // Nagrywanie przejazdu: punkt co najmniej co 5 m
        if (st.recording && !synthetic) {
            val last = recorded.lastOrNull()?.first
            if (last == null || Geo.distance(last, p) >= 5.0) {
                val add = if (last == null) 0.0 else Geo.distance(last, p)
                recorded.add(p to nowMs)
                recordedExtra.add(altSmoothed to speed?.toDouble())
                next = next.copy(recordedM = st.recordedM + add, recordedCount = recorded.size)
                flushRecording(false)
            }
        }
        // Interwał GPS zależy od prędkości i widoczności ekranu: zmieniamy go rzadko (zmiana to ponowna rejestracja odbiornika)
        if (!synthetic && st.navigating && nowMs - lastGpsReconfigMs > 20_000L && desiredIntervalMs() != gpsIntervalMs) {
            lastGpsReconfigMs = nowMs
            updateGps()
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
            offRoute.reset()
            rerouteFinishedMs = nowMs
            planner = AnnouncementPlanner()
            next = next.copy(message = null)
            say("Początek trasy")
        }

        val planned = eng.update(p, bearing, skipFullSearch = st.rerouting)   // kierunek jazdy pomaga wybrać właściwy odcinek tam, gdzie trasa się przecina
        // Czas do celu dostosowany do tego, jak naprawdę jedziesz (światła, wolna jazda wydłużają, szybka skraca), jak w Mapach Google
        val before = planned.remainingTimeMs
        // W trybie testowym jedziemy z prędkością suwaka, a nie drogową, więc korekty nie liczymy
        val adjustedMs = if (planned.arrived || st.simulate) before else etaTracker.adjust(nowMs, before)
        val pr = if (adjustedMs == before) planned else planned.copy(
            remainingTimeMs = adjustedMs,
            stopTimeMs = if (planned.stopTimeMs > 0L && before > 0L) planned.stopTimeMs * adjustedMs / before else planned.stopTimeMs
        )
        next = next.copy(progress = pr, etaPaceAdjustMs = if (st.simulate) 0L else etaTracker.adjustmentMs)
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
        } else if (st.maneuverLine.isNotEmpty() || st.maneuverHead != null) {
            next = next.copy(maneuverLine = emptyList(), maneuverHead = null)
        }

        // Strzałki kierunku na najbliższych skrzyżowaniach i zjazdach (do 3 km przed Tobą).
        // Miejsca manewrów liczymy raz na trasę (wg routeGen), a nie przy każdym odczycie
        if (arrowGen != routeGen) {
            arrowAlongs = eng.route.instructions
                .filter { it.sign != Sign.CONTINUE && it.sign != Sign.FINISH }
                .map { eng.alongOfIndex(it.startIndex) }
                .toDoubleArray()
            arrowGen = routeGen
        }
        val arrowList = arrowAlongs.filter { it > pr.alongM + 5 && it < pr.alongM + 3000 }.take(6)
        next = next.copy(turnArrows = arrowList.map { a -> eng.pointAlong(a) to eng.bearingAlong(a + 4.0) })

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
                    // Rondo: pasy dla kierunku zjazdu (z geometrii trasy, patrz Roundabout.lead), bez kierunku nic nie rysujemy
                    val roundDir = if (sign == Sign.ROUNDABOUT) Roundabout.directionOfText(laneMan.text) else 0
                    // Zadanie jest śledzone, żeby stop() mogło je anulować (inaczej wynik starej trasy trafiałby do pamięci nowej)
                    laneJobs[key] = scope.launch {
                        try {
                            laneCache[key] = withContext(Dispatchers.IO) { LaneAssist.lanesFor(qp, qb, sign, roundDir) }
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
        if (Math.abs(pr.alongM - lastProfileAlong) > 25.0 || lastProfileEngine !== eng) {
            lastProfileAlong = pr.alongM
            lastProfileEngine = eng
            // Zakręty do wstęgi: okno z zapasem z tyłu i przed horyzontem, żeby zasięg i ostrość były ostateczne, zanim zakręt się pojawi
            next = next.copy(corners = CornerAhead.detect(
                CurveProfile.buildSigned(eng, pr.alongM - 300.0, pr.alongM + CornerAhead.HORIZON_M + 400.0), eng.maneuverZones
            ))
            next = next.copy(curveProfile = CurveProfile.build(eng, pr.alongM, pr.alongM + 2000.0, CurveProfile.muFor(wetRoad || rainNow), 90.0))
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
        // Warunek „blisko” liczy się tylko, gdy jesteśmy też w pobliżu miejsca tego punktu na trasie (±150 m):
        // trasa potrafi przejść obok punktu, który leży na innym jej odcinku (pętle, powroty), i wtedy to nie jest zaliczenie.
        var passedVia = false
        while (!synthetic && remaining.size > 1) {   // pozycja szacowana bez GPS nie zalicza punktów (tego nie da się cofnąć)
            val viaAlong = viaAlongs.getOrNull(0)
            val passedOnRoute = viaAlong != null && pr.alongM >= viaAlong - 25.0
            val alongNear = viaAlong == null || viaAlong == Double.MAX_VALUE || Math.abs(pr.alongM - viaAlong) <= 150.0
            val near = alongNear && Geo.distance(p, remaining[0]) < 60.0
            if (!passedOnRoute && !near) break
            remaining.removeAt(0)
            if (viaAlongs.isNotEmpty()) viaAlongs.removeAt(0)
            passedVia = true
        }
        if (passedVia) {
            persistActive()   // po minięciu punktu pośredniego wznowienie nie wraca do niego
            say("Punkt pośredni zaliczony")
        }
        if (next.stopsAhead.size != remaining.size - 1) next = next.copy(stopsAhead = remaining.dropLast(1).toList())

        // GPS często staje 30-50 m przed celem: po chwili postoju (albo po dłuższym czasie blisko celu) kończymy nawigację sami
        if (!synthetic) {
            if (pr.remainingM < NavTuning.ARRIVE_NEAR_M) { if (nearEndSince == 0L) nearEndSince = nowMs } else nearEndSince = 0L
        }
        val finishedNear = !synthetic && NavTuning.finishedNearDestination(pr.remainingM, nearEndSince, nowMs, speed)
        if (!synthetic && (pr.arrived || finishedNear)) {
            nearEndSince = 0L
            val tripRoute = next.route
            val summary = if (tripRoute != null && tripStartMs > 0L) {   // także w symulacji (jedzie w czasie rzeczywistym)
                val dur = (nowMs - tripStartMs).coerceAtLeast(1L)
                val dist = tripStartDistanceM.takeIf { it > 0.0 } ?: tripRoute.distanceM
                TripSummary(
                    destination = next.waypoints.lastOrNull()?.label ?: "Cel",
                    distanceM = dist,
                    durationMs = dur,
                    avgKmh = (dist / (dur / 1000.0) * 3.6).toInt(),
                    curvesText = curveSummaryShort(tripRoute),
                    route = tripRoute
                )
            } else null
            _state.value = next.copy(arrived = true, tripSummary = summary)
            say("Jesteś u celu", important = true)
            stopSimulation()
            // Po chwili kończymy nawigację sami (ekran „Jesteś u celu” zdąży się pokazać), także przy wygaszonym ekranie i w aucie
            if (!arrivalStopScheduled) {
                arrivalStopScheduled = true
                scope.launch {
                    delay(NavTuning.ARRIVE_SCREEN_MS)
                    arrivalStopScheduled = false
                    if (_state.value.arrived) stop()
                }
            }
            return
        }
        // Zapowiedź manewru i ostrzeżenia z jednego odczytu łączymy w jedno zdanie (osobne komunikaty przerywałyby się nawzajem)
        beginSpeechBatch()
        try {
            val maneuverText = planner.check(pr, (speed ?: 0) / 3.6)
            if (maneuverText != null) say(maneuverText, urgent = pr.distanceToNextM < URGENT_MANEUVER_M)
            _state.value = checkHazards(next, pr, speed, maneuverText != null)
        } finally {
            flushSpeechBatch()
        }

        // Ostrzeżenie o przekroczeniu prędkości: krótki sygnał (najwyżej co 20 s)
        val limit = pr.speedLimitKmh
        overLimitCount = if (limit != null && speed != null && speed > limit + 5) overLimitCount + 1 else 0
        if (overLimitCount >= 3 && nowMs - lastSpeedWarnMs > 60_000 && _state.value.voiceOn) {
            lastSpeedWarnMs = nowMs
            var tg: ToneGenerator? = null
            try {
                // ToneGenerator trzyma zasób audio do zwolnienia: robimy to po wybrzmieniu sygnału (także gdy start się nie uda)
                tg = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 80)
                tg.startTone(ToneGenerator.TONE_PROP_BEEP2, 400)
                val toRelease = tg
                scope.launch {
                    delay(700)
                    toRelease.release()
                }
            } catch (e: Exception) {
                try { tg?.release() } catch (e2: Exception) { }
            }
        }

        // Zjechanie z trasy i zawracanie (pozycje policzone z prędkości nie biorą udziału: to nie jest pomiar)
        if (!synthetic && !st.rerouting && !(manualRoute && !manualStarted)) {
            val speedMs = speed?.let { it / 3.6 }
            var decision = offRoute.onFix(nowMs, pr.distanceToRouteM, accuracyM, speedMs, p, rerouteFinishedMs)
            var uTurn = false
            if (decision == OffRouteDecision.NONE && bearing != null && pr.distanceToRouteM < OffRouteDetector.OFF_ROUTE_M) {
                // Kierunek GPS ok. 180° względem odcinka trasy: zawróciłeś na trasie (bearing != null to tylko świeży, wiarygodny odczyt)
                var diff = Math.abs(bearing - eng.bearingAlong(pr.alongM)) % 360.0
                if (diff > 180.0) diff = 360.0 - diff
                if (offRoute.onHeading(nowMs, diff, speedMs, p, rerouteFinishedMs)) {
                    decision = OffRouteDecision.REROUTE
                    uTurn = true
                }
            }
            if (decision != OffRouteDecision.NONE) {
                when {
                    !st.online -> {
                        rerouteWanted = true
                        if (nowMs - lastOfflineMsgMs > 30_000L) {
                            lastOfflineMsgMs = nowMs
                            showTimed(MSG_OFFLINE)
                        }
                    }
                    nowMs < rerouteNotBeforeMs -> rerouteWanted = true   // po błędach czekamy (5/15/45/120 s)
                    else -> reroute(p, force = false, certain = decision == OffRouteDecision.REROUTE_CERTAIN, announce = true, uTurn = uTurn)
                }
            } else if (pr.distanceToRouteM < OffRouteDetector.OFF_ROUTE_M) {
                // Wróciłeś na trasę: nie ma czego przeliczać, a komunikat o błędzie przeliczania już nic nie mówi
                rerouteWanted = false
                val err = rerouteErrorText
                if (err != null && _state.value.message == err) {
                    rerouteErrorText = null
                    next = next.copy(message = null)
                    _state.value = _state.value.copy(message = null)
                }
            }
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
        if (cur.sectionActive && !inSection && lastEnd != null && announcedCameras.add(cameraKey(lastEnd, "end"))) {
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
                // Fotoradar nie czeka na koniec zapowiedzi manewru: gdy padają w jednym odczycie, łączymy je w jedno zdanie
                if (dist < 300 && tooFast && announcedCameras.add(cameraKey(cam, "over"))) {
                    say((if (cam.kind == CameraKind.FIXED) "Fotoradar" else "Odcinkowy pomiar") + ", zwolnij do ${cam.maxSpeed}",
                        important = true, urgent = true)
                }
                if (cam.kind == CameraKind.FIXED) {
                    text = "Fotoradar$limitText"
                    kind = "camera"
                    if (dist < sayFrom && announcedCameras.add(cameraKey(cam, "say"))) {
                        say("Fotoradar $inText" + (cam.maxSpeed?.let { ", ograniczenie $it" } ?: ""),
                            important = true, urgent = dist < URGENT_CAMERA_M)
                    }
                } else {
                    text = "Odcinkowy pomiar prędkości$limitText"
                    kind = "section"
                    if (dist < sayFrom && announcedCameras.add(cameraKey(cam, "say"))) {
                        say("Odcinkowy pomiar prędkości $inText", important = true, urgent = dist < URGENT_CAMERA_M)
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

        // Mokro i zakręt: ostrzeżenie mówi o wilgotnej drodze (zalecana prędkość już liczy się z mniejszym przyczepieniem)
        if (kind == "curve" && rainNow && text != null) text += " · mokro"

        // Przejazd kolejowy / szkoła z OSM: pasek od ok. 600 m, głos tylko dla przejazdu (raz)
        val rh = if (!s.roadWarnings) null else cur.roadHazards.firstOrNull { it.alongM > along - 10 && it.alongM - along < 600.0 }
        if (rh != null) {
            val d = rh.alongM - along
            if (kind == null || (kind == "curve" && d < dist)) {
                text = rh.kind.title
                kind = "roadhazard"
                dist = d
            }
            val key = String.format(java.util.Locale.US, "rh:%.5f,%.5f", rh.point.lat, rh.point.lon)
            val phrase = rh.kind.spoken
            if (phrase != null && d < maxOf(300.0, speedMs * 12) && !justSpoke && announcedRoadHazards.add(key)) {
                say("$phrase za ${roundSpeech(d)} metrów", important = true)
            }
        }

        // Słońce nisko w kierunku jazdy: pasek i jednorazowy komunikat co najwyżej raz na 20 minut
        val loc = cur.location
        if (s.roadWarnings && text == null && loc != null && cur.bearingKnown && (speed ?: 0) >= 30 &&
            SunTimes.glaringAhead(System.currentTimeMillis(), loc.lat, loc.lon, cur.bearing)) {
            text = "Słońce w oczy"
            kind = "roadhazard"
            dist = 0.0
            val now = System.currentTimeMillis()
            if (!justSpoke && now - lastGlareAnnounceMs > 20 * 60_000L) {
                lastGlareAnnounceMs = now
                say("Słońce świeci w oczy, zwolnij")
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
            // Klucz ze współrzędnych: po zmianie trasy ten sam korek ma inną odległość wzdłuż trasy, a nie wolno go zapowiadać drugi raz
            val key = "${inc.category}-${String.format(java.util.Locale.US, "%.4f,%.4f", inc.point.lat, inc.point.lon)}"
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

    private fun cameraKey(c: SpeedCamera, kind: String): String =
        kind + ":" + String.format(java.util.Locale.US, "%.5f,%.5f", c.point.lat, c.point.lon)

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
        // Poprzedni zakręt (już przejechany) był daleko: to zakręt po długiej prostej
        val prevEnd = curves.getOrNull(i0 - 1)?.endAlongM
        val afterStraight = prevEnd != null && first.startAlongM - prevEnd >= LONG_STRAIGHT_M && (first.verySharp || first.radiusM < 45.0)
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
        var rec = Math.sqrt(CurveProfile.muFor(wetRoad || rainNow) * 9.81 * minR) * 3.6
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
            shape = seriesShape(eng, first.startAlongM, last.endAlongM),
            afterStraight = afterStraight
        )
    }

    /**
     * Korek na trasie: liczymy trasę omijającą korek. Jeśli jest co najmniej 3 minuty szybsza,
     * proponujemy ją (przycisk „Zmień”), jak w Mapach Google.
     */
    private fun checkFasterRoute(list: List<TrafficIncident>) {
        val st = _state.value
        if (!st.navigating || st.altOffer != null || st.rerouting || !st.online) return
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
        val gen = routeGen   // oferta dotyczy tej trasy: po jej zmianie (przeliczenie) jest nieaktualna
        altJob?.cancel()
        altJob = scope.launch {
            try {
                val r = withContext(Dispatchers.IO) { RouteApi.route(points, profile, avoid, jams.map { it.point }) }
                if (routeGen != gen) return@launch
                val saving = currentSec - r.timeMs / 1000
                if (saving >= 180 && _state.value.navigating) {
                    update { it.copy(altOffer = AltOffer(r, (saving / 60).toInt(), gen)) }
                    say("Dostępna szybsza trasa", important = true)
                    // W aucie propozycja znika po 15 s (kierowca nie ma czasu się zastanawiać), na telefonie po 30 s
                    delay(if (carVisible) NavTuning.ALT_OFFER_CAR_MS else NavTuning.ALT_OFFER_PHONE_MS)
                    if (_state.value.altOffer?.route === r) update { it.copy(altOffer = null) }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // brak szybszej trasy: jedziemy dalej obecną
            }
        }
    }

    /**
     * Przycisk „Zmień”: jedziemy szybszą trasą. Oferta została policzona z miejsca, w którym byłeś wcześniej:
     * jeśli trasa od tego czasu się zmieniła albo odjechałeś od niej, liczymy ofertę od nowa zamiast prowadzić w złą stronę.
     */
    fun acceptAlternative() {
        val offer = _state.value.altOffer ?: return
        update { it.copy(altOffer = null) }
        if (offer.gen != routeGen) return   // trasa zmieniła się po złożeniu oferty
        rerouteJob?.cancel()
        rerouteJob = null
        val wasSimulating = simJob?.isActive == true
        val targets = remaining.toList()
        val gen = routeGen
        scope.launch {
            val prep = prepareRoute(offer.route, targets)
            if (routeGen != gen || !_state.value.navigating) return@launch
            val here = _state.value.location
            if (here != null && !wasSimulating && prep.engine.update(here).distanceToRouteM > ALT_ROUTE_MAX_DIST_M) {
                // Odjechałeś od początku oferowanej trasy: ta oferta jest nieaktualna, szukamy nowej
                altDismissedMs = 0L
                checkFasterRoute(_state.value.incidents)
                return@launch
            }
            update { it.copy(rerouting = false) }
            applyRoute(offer.route, prep, null, null)
            offRoute.reset()
            persistActive()
            persistRoute(offer.route)
            say("Nowa trasa")
            if (wasSimulating) startSimulation()
        }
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
        val here = _state.value.location ?: return
        if (!_state.value.online) return   // bez sieci nie przeliczymy: zamknięcie zostaje „do obsłużenia” przy następnym odświeżeniu
        avoidedClosures.addAll(fresh.map { it.point })
        say("Droga zamknięta, objazd", important = true)
        reroute(here, force = true)
    }

    // --- Pomocnicze: przygotowanie nowej trasy poza głównym wątkiem ---

    /** Silnik, położenie punktów pośrednich i (gdy nowa trasa pokrywa się ze starą) przeliczone dodatki. */
    private class Prepared(
        val engine: NavigationEngine,
        val via: List<Double>,
        val overlap: Double,
        val remap: Remapped?,
        val oldAlongM: Double
    )

    private class Remapped(
        val cameras: List<SpeedCamera>,
        val incidents: List<TrafficIncident>,
        val ndw: List<TrafficIncident>,
        val fuel: List<FuelStation>
    )

    /** Położenie punktów pośrednich na trasie (bez celu), do zaliczania ich po przejechaniu. */
    private fun computeViaAlongs(route: RouteResult, targets: List<GeoPoint>): List<Double> {
        if (targets.size <= 1) return emptyList()
        val measure = NavigationEngine(route, computeCurves = false)
        return (0 until targets.size - 1).map { i ->
            val pr = measure.update(targets[i])
            if (pr.distanceToRouteM < 200.0) measure.totalM - pr.remainingM else Double.MAX_VALUE
        }
    }

    /** Buduje wszystko, czego potrzebuje nowa trasa, poza głównym wątkiem (silnik, zakręty, punkty pośrednie, zgodność ze starą trasą). */
    private suspend fun prepareRoute(r: RouteResult, targets: List<GeoPoint>): Prepared {
        val old = engine?.route
        val st = _state.value
        val cams = st.cameras
        val inc = st.incidents
        val ndw = st.ndwHazards
        val fuel = st.fuel
        val oldAlong = st.progress?.alongM ?: 0.0
        return withContext(Dispatchers.Default) {
            val eng = NavigationEngine(r)
            val via = computeViaAlongs(r, targets)
            val overlap = if (old != null) routeOverlapShare(old, r) else 0.0
            val remap = if (overlap > REUSE_EXTRAS_SHARE) {
                // Nowa trasa to prawie ta sama droga: dodatki zostają, tylko ich odległości liczymy względem nowej trasy
                val m = NavigationEngine(r, computeCurves = false)
                fun alongOf(pt: GeoPoint): Double? {
                    val pr = m.update(pt)
                    return if (pr.distanceToRouteM <= 150.0) m.totalM - pr.remainingM else null
                }
                Remapped(
                    cameras = cams.mapNotNull { c -> alongOf(c.point)?.let { c.copy(alongM = it) } }.sortedBy { it.alongM },
                    incidents = inc.mapNotNull { c -> alongOf(c.point)?.let { c.copy(alongM = it) } }.sortedBy { it.alongM },
                    ndw = ndw.mapNotNull { c -> alongOf(c.point)?.let { c.copy(alongM = it) } }.sortedBy { it.alongM },
                    fuel = fuel.mapNotNull { f -> alongOf(f.point)?.let { f.copy(distanceFromStartM = it) } }.sortedBy { it.distanceFromStartM }
                )
            } else null
            Prepared(eng, via, overlap, remap, oldAlong)
        }
    }

    /** Przełącza nawigację na nową trasę (wywoływane na głównym wątku, bez ciężkich obliczeń). */
    private fun applyRoute(r: RouteResult, prep: Prepared, newRemaining: List<GeoPoint>?, newWaypoints: List<Waypoint>?) {
        if (newRemaining != null) {
            remaining.clear()
            remaining.addAll(newRemaining)
        }
        engine = prep.engine
        etaTracker.onRouteChanged()
        routeGen++
        viaAlongs.clear()
        viaAlongs.addAll(prep.via)
        planner = AnnouncementPlanner()
        lastProfileAlong = -1e9
        curveKeyShown = null
        lastSnapAlong = null
        lastSnapBearing = null
        snapIn = null
        snapOut = null
        arrowGen = -1
        announcedCurves.clear()   // klucze zakrętów to odległości wzdłuż trasy: po zmianie trasy nie mają sensu
        val keep = prep.remap
        val here = _state.value.location
        val progress = here?.let { prep.engine.update(it) }
        // Dodatki starej trasy czyścimy, zanim dociągną się nowe (albo przeliczamy je dla nowej, gdy trasa prawie się nie zmieniła)
        update {
            it.copy(
                route = r, message = null,
                waypoints = newWaypoints ?: it.waypoints,
                stopsAhead = remaining.dropLast(1).toList(),
                progress = progress ?: it.progress, altOffer = null,
                cameras = keep?.cameras ?: emptyList(),
                incidents = keep?.incidents ?: emptyList(),
                ndwHazards = keep?.ndw ?: emptyList(),
                roadHazards = emptyList(),
                fuel = keep?.fuel ?: emptyList(),
                fuelLoading = false, fuelError = null,
                trafficDelaySec = if (keep != null) it.trafficDelaySec else 0,
                hazardText = null, hazardKind = null, sectionActive = false,
                lanes = null, curveSeries = null, curveLine = emptyList(), curveProfile = emptyList(), corners = emptyList(),
                maneuverLine = emptyList(), maneuverHead = null, turnArrows = emptyList()
            )
        }
        loadRoadHazards(r)
        if (keep == null) {
            loadExtras(r)
        } else {
            // Nic nie pobieramy od nowa; tylko dokończenie tego, co było w toku dla starej trasy
            fuelRoute = r
            fuelCoveredToM = (fuelCoveredToM - prep.oldAlongM).coerceAtLeast(0.0)
            if (fuelJob?.isActive == true) loadFuel(r, force = true)
            if (cameraJob?.isActive == true) startCameras(r, settings())
        }
    }

    /** Komunikat, który sam znika po [ms] (o ile nikt go w międzyczasie nie zastąpił). */
    private fun showTimed(text: String, ms: Long = MESSAGE_SHOW_MS) {
        update { it.copy(message = text) }
        scope.launch {
            delay(ms)
            update { if (it.message == text) it.copy(message = null) else it }
        }
    }

    /** Stacje paliw i fotoradary wzdłuż trasy (w tle, nie blokuje nawigacji). */
    /** Przejazdy kolejowe i szkoły przy trasie (OSM): osobno od reszty, bo mapa odległości zależy od konkretnej trasy. */
    private fun loadRoadHazards(route: RouteResult) {
        roadHazardJob?.cancel()
        if (!settings().roadWarnings) return
        roadHazardJob = scope.launch {
            try {
                val list = withContext(Dispatchers.IO) { RoadHazardSearch.alongRoute(route) }
                // Tylko dla tej samej trasy: wynik dla starej trasy miałby odległości liczone od innego startu
                update { if (it.acceptsResultFor(route)) it.copy(roadHazards = list) else it }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // bez tych ostrzeżeń da się jechać: nie przeszkadzamy komunikatem
            }
        }
    }

    /** Czy pada: co 10 minut w trakcie jazdy. Wpływa na zalecaną prędkość w zakrętach i na ostrzeżenie „mokro”. */
    private fun startRainWatch() {
        weatherJob?.cancel()
        weatherJob = scope.launch {
            while (isActive && _state.value.navigating) {
                val loc = _state.value.location
                if (loc != null && _state.value.online) {
                    try {
                        rainNow = withContext(Dispatchers.IO) { WeatherService.isRaining(loc.lat, loc.lon) }
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        // bez pogody zostaje poprzednia wartość
                    }
                }
                delay(10 * 60_000L)
            }
            rainNow = false
        }
    }

    private fun loadExtras(route: RouteResult) {
        val s = settings()
        startRainWatch()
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
        startCameras(route, s)
    }

    private fun startCameras(route: RouteResult, s: AppSettings) {
        cameraJob?.cancel()
        if (!s.cameraWarnings) return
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
                    if (_state.value.route !== route) return@launch   // trasa zmieniła się w międzyczasie: dla nowej szuka nowe zadanie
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
        if (along < USED_PATH_MIN_M) return emptyList()
        return eng.segment((along - 10_000.0).coerceAtLeast(0.0), along)
    }

    /**
     * Przelicza trasę od [from] przez pozostałe punkty ([newRemaining] = zmieniona lista punktów, stosowana dopiero po sukcesie).
     * - [certain]: zjazd z trasy jest pewny (daleko od niej, dobry odczyt): wtedy omijamy przejechane drogi (profile kręte);
     *   przy niepewnym zjeździe (szum GPS) nie, bo to spychałoby trasę na boczne drogi;
     * - [announce]: powiedz „Przeliczam trasę”; [uTurn]: zawrócenie na trasie (przejechane drogi nie są omijane, bo droga powrotna jest właśnie nimi);
     * - [doneSpeech]: komunikat po udanej zmianie (np. „Dodano przystanek”) zamiast „Nowa trasa”.
     * Kierunek jazdy trafia do serwera tylko przy prędkości powyżej ok. 11 km/h i wiarygodnym kierunku, żeby trasa nie startowała pod prąd.
     * Wynik jest sprawdzany po powrocie: gdy w międzyczasie wróciłeś na starą trasę, wynik odrzucamy; gdy odjechałeś od początku nowej, liczymy jeszcze raz od bieżącej pozycji.
     */
    private fun reroute(
        from: GeoPoint,
        force: Boolean,
        certain: Boolean = false,
        announce: Boolean = false,
        uTurn: Boolean = false,
        newRemaining: List<GeoPoint>? = null,
        newWaypoints: List<Waypoint>? = null,
        doneSpeech: String? = null
    ) {
        val targets = newRemaining ?: remaining.toList()
        if (targets.isEmpty()) return
        if (_state.value.rerouting && !force) return
        if (!_state.value.online) {
            rerouteWanted = true
            showTimed(MSG_OFFLINE)
            return
        }
        update { it.copy(rerouting = true) }
        if (announce && certain && !uTurn) say("Przeliczam trasę", important = true)
        val st0 = _state.value
        val profile = st0.profile
        val avoid = settings().avoid
        val wasSimulating = simJob?.isActive == true
        // Bez korekty z tempa jazdy: nowa trasa z serwera jej nie ma, więc porównujemy te same czasy
        val oldRemainingMs = st0.progress?.remainingTimeMs?.minus(etaTracker.adjustmentMs)
        // „Najszybsza” ma zawsze prowadzić głównymi drogami i dopasować się do Twojej jazdy: bez omijania przejechanych
        // dróg (to spychało trasę na boczne drogi i wydłużało zapytanie). Unikanie powtórek tylko dla tras krętych
        // i tylko przy pewnym zjeździe (przejechane co najmniej USED_PATH_MIN_M).
        val usedPath = if (profile == "auto" || !certain || uTurn || force) emptyList() else traveledPath()
        val gen = routeGen
        rerouteJob?.cancel()
        rerouteIsPlain = newRemaining == null && newWaypoints == null
        rerouteJob = scope.launch {
            try {
                val blocked = avoidedClosures.toList()
                var start = from
                var attempt = 0
                var r: RouteResult
                var prep: Prepared
                while (true) {
                    val cur0 = _state.value
                    val h = if (!wasSimulating && (cur0.speedKmh ?: 0) / 3.6 > HEADING_MIN_SPEED_MS && cur0.bearingKnown)
                        listOf(cur0.bearing) else null
                    r = withContext(Dispatchers.IO) { RouteApi.route(listOf(start) + targets, profile, avoid, blocked, usedPath, h) }
                    if (routeGen != gen || !_state.value.navigating) return@launch   // w międzyczasie zmieniła się trasa albo koniec jazdy
                    prep = prepareRoute(r, targets)
                    if (routeGen != gen || !_state.value.navigating) return@launch
                    val cur = _state.value.location
                    if (cur == null || wasSimulating) break
                    // Wróciłeś na starą trasę, zanim serwer odpowiedział: nowa trasa byłaby już zbędna
                    if (!force && !uTurn) {
                        val oldEng = engine
                        if (oldEng != null && oldEng.update(cur).distanceToRouteM < OffRouteDetector.OFF_ROUTE_M) {
                            offRoute.reset()
                            rerouteFailures = 0
                            rerouteWanted = false
                            return@launch
                        }
                    }
                    // Odjechałeś od początku nowej trasy (długie zapytanie): liczymy jeszcze raz od bieżącej pozycji
                    if (attempt == 0 && prep.engine.update(cur).distanceToRouteM > OffRouteDetector.OFF_ROUTE_M + 20.0) {
                        attempt++
                        start = cur
                        continue
                    }
                    break
                }
                applyRoute(r, prep, newRemaining, newWaypoints)
                offRoute.reset()
                persistActive()
                persistRoute(r)
                rerouteFailures = 0
                rerouteNotBeforeMs = 0L
                rerouteWanted = false
                rerouteErrorText = null
                // Ile dłużej (lub krócej) potrwa dojazd po zmianie trasy
                if (oldRemainingMs != null) {
                    update { it.copy(delayNote = delayNoteText(r.timeMs - oldRemainingMs)) }
                    scope.launch {
                        delay(12_000L)
                        update { it.copy(delayNote = null) }
                    }
                }
                say(doneSpeech ?: "Nowa trasa")
                if (wasSimulating) startSimulation()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Błąd sieci albo serwera: komunikat znika po kilku sekundach, a kolejne próby idą z rosnącą przerwą (5/15/45/120 s)
                rerouteFailures++
                rerouteNotBeforeMs = System.currentTimeMillis() +
                        REROUTE_BACKOFF_MS[(rerouteFailures - 1).coerceIn(0, REROUTE_BACKOFF_MS.size - 1)]
                rerouteWanted = true
                val text = RouteApi.rerouteFailureText(e)
                rerouteErrorText = text
                showTimed(text)
            } finally {
                // Anulowane (stop/nowy start) przeliczanie nie zeruje flagi nowego. Odstęp od następnego liczymy od końca przeliczania.
                if (rerouteJob === coroutineContext[Job]) {
                    rerouteFinishedMs = System.currentTimeMillis()
                    update { it.copy(rerouting = false) }
                }
            }
        }
    }

    // =================================================================
    // Sieć
    // =================================================================

    /** Śledzi dostępność internetu (State.online): bez niej nie wysyłamy zapytań o trasę, a po powrocie zasięgu robimy jedną próbę. */
    private fun registerNetworkCallback() {
        try {
            val cm = app.getSystemService(Context.CONNECTIVITY_SERVICE) as android.net.ConnectivityManager
            update { it.copy(online = Net.isOnline(app)) }
            cm.registerDefaultNetworkCallback(object : android.net.ConnectivityManager.NetworkCallback() {
                override fun onCapabilitiesChanged(network: android.net.Network, caps: android.net.NetworkCapabilities) {
                    // Tylko INTERNET (jak Net.isOnline): „zwalidowana” bywa fałszywie niespełniona (prywatny DNS, VPN),
                    // a nieudane zapytanie i tak kończy się przerwą przed kolejną próbą
                    val ok = caps.hasCapability(android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET)
                    scope.launch { setOnline(ok) }
                }

                override fun onLost(network: android.net.Network) {
                    scope.launch { setOnline(false) }
                }
            })
        } catch (e: Exception) {
            // brak usługi albo uprawnienia: zakładamy, że sieć jest (zapytanie samo zgłosi błąd)
        }
    }

    private fun setOnline(value: Boolean) {
        if (_state.value.online == value) return
        update { it.copy(online = value) }
        if (!value) {
            // Zapytanie bez sieci i tak się nie uda, a czekając na limity czasu (do ok. 2 min) blokowałoby
            // nową próbę po powrocie zasięgu. Przerywamy je i zapamiętujemy, że trasę trzeba przeliczyć.
            if (shouldCancelRerouteWhenOffline(rerouteJob?.isActive == true, rerouteIsPlain)) {
                rerouteJob?.cancel()   // finally w reroute zdejmuje flagę „przeliczam”
                rerouteWanted = true
            }
            return
        }
        // Sieć wróciła: kasujemy komunikat o jej braku i próbujemy jeszcze raz, jeśli nadal jesteśmy poza trasą
        update { if (it.message == MSG_OFFLINE || it.message == rerouteErrorText) it.copy(message = null) else it }
        rerouteFailures = 0
        rerouteNotBeforeMs = 0L
        val st = _state.value
        if (rerouteWanted && st.navigating && !st.rerouting) {
            val loc = st.location
            val pr = st.progress
            if (loc != null && pr != null && pr.distanceToRouteM > OffRouteDetector.OFF_ROUTE_M) {
                reroute(loc, force = false, certain = false, announce = false)
            } else {
                rerouteWanted = false
            }
        }
    }

    // =================================================================
    // Pozycja bez GPS (tunel)
    // =================================================================

    /**
     * Gdy GPS milczy dłużej niż [STALE_FIX_MS] (tunel, garaż), przesuwamy postęp po trasie o prędkość × czas (do [DEAD_RECKONING_MAX_MS]),
     * dzięki czemu zapowiedzi manewrów i czas dojazdu idą dalej. State.gpsStale = true pokazuje, że pozycja jest szacowana.
     * Po powrocie GPS pozycja wraca do prawdziwej.
     */
    private fun startDeadReckoning() {
        deadReckonJob?.cancel()
        deadReckonJob = scope.launch {
            var baseAlong: Double? = null
            while (isActive && _state.value.navigating) {
                delay(1000L)
                if (simJob?.isActive == true || _state.value.arrived || gpsFixMs == 0L) continue
                val ageMs = System.currentTimeMillis() - gpsFixMs
                if (ageMs <= STALE_FIX_MS) {
                    baseAlong = null
                    continue
                }
                val eng = engine ?: continue
                val st = _state.value
                if (!st.gpsStale) update { it.copy(gpsStale = true) }
                if (ageMs > DEAD_RECKONING_MAX_MS || lastSpeedMs < 1.0) continue
                if (baseAlong == null) baseAlong = st.progress?.alongM ?: continue
                val along = (baseAlong + lastSpeedMs * ageMs / 1000.0).coerceAtMost((eng.totalM - DEAD_RECKONING_STOP_BEFORE_END_M).coerceAtLeast(0.0))
                handleLocation(eng.pointAlong(along), eng.bearingAlong(along), (lastSpeedMs * 3.6).toInt(), null, synthetic = true)
            }
        }
    }

    // =================================================================
    // Nagrywanie: zapis przyrostowy do pliku (przeżywa ubicie procesu)
    // =================================================================

    private val recordFileLock = Any()

    /** Operacje na plikach (trasa aktywna, nagranie) idą jedna po drugiej: kasowanie po starcie nie może wyprzedzić zapisu. */
    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    private val fileDispatcher = Dispatchers.IO.limitedParallelism(1)

    /** Dopisuje nowe punkty nagrania do pliku tymczasowego (co ok. 30 s albo na żądanie). */
    private fun flushRecording(force: Boolean) {
        val now = System.currentTimeMillis()
        if (!force && now - lastRecordFlushMs < RECORDING_FLUSH_MS) return
        if (pendingRecordFlush >= recorded.size) return
        val sb = StringBuilder()
        for (i in pendingRecordFlush until recorded.size) {
            val (pt, t) = recorded[i]
            val extra = recordedExtra.getOrNull(i)
            sb.append(pt.lat).append(',').append(pt.lon).append(',').append(t).append(',')
                .append(extra?.first ?: "").append(',').append(extra?.second ?: "").append('\n')
        }
        pendingRecordFlush = recorded.size
        lastRecordFlushMs = now
        val file = java.io.File(app.filesDir, RECORDING_TMP_FILE)
        val text = sb.toString()
        scope.launch(fileDispatcher) {
            try { synchronized(recordFileLock) { file.appendText(text) } } catch (e: Exception) { logIgnored("NavSession", e) }
        }
    }

    private fun deleteRecordingTmp() {
        val file = java.io.File(app.filesDir, RECORDING_TMP_FILE)
        scope.launch(fileDispatcher) {
            try { synchronized(recordFileLock) { file.delete() } } catch (e: Exception) { logIgnored("NavSession", e) }
        }
    }

    /** Po ubiciu procesu w trakcie nagrywania: zapisujemy to, co zdążyło trafić do pliku, jako przejazd. */
    private fun recoverRecording() {
        val file = java.io.File(app.filesDir, RECORDING_TMP_FILE)
        scope.launch(fileDispatcher) {
            try {
                if (!file.exists()) return@launch
                val pts = synchronized(recordFileLock) { file.readLines() }.mapNotNull { line ->
                    val f = line.split(',')
                    if (f.size < 5) return@mapNotNull null
                    val lat = f[0].toDoubleOrNull() ?: return@mapNotNull null
                    val lon = f[1].toDoubleOrNull() ?: return@mapNotNull null
                    val t = f[2].toLongOrNull() ?: return@mapNotNull null
                    RidePoint(lat, lon, t, f[3].toDoubleOrNull(), f[4].toDoubleOrNull())
                }
                if (pts.size >= 2) RideStore.save(app, Ride(id = pts.first().t.toString(), name = "Przejazd (odzyskany)", points = pts))
                synchronized(recordFileLock) { file.delete() }
            } catch (e: Exception) { logIgnored("NavSession", e) }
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
                lastBearingMs = System.currentTimeMillis()   // symulacja zna kierunek dokładnie
                lastFixAgeS = 0.0
                lastSpeedMs = kmh / 3.6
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

    private fun cancelLaneJobs() {
        laneJobs.values.forEach { it.cancel() }
        laneJobs.clear()
        laneCache.clear()
        laneLoading.clear()
    }

    private fun delayNoteText(diffMs: Long): String {
        val min = Math.round(diffMs / 60000.0)
        return when {
            Math.abs(diffMs) < 60_000L -> "Po przeliczeniu: czas bez zmian"
            diffMs > 0 -> "Po przeliczeniu: +$min min"
            else -> "Po przeliczeniu: $min min"
        }
    }

    // --- Głos: komunikaty z jednego odczytu łączymy w jedno zdanie ---

    private class Utterance(val text: String, val urgent: Boolean)

    private val speechBatch = ArrayList<Utterance>()
    private var batching = false

    private fun beginSpeechBatch() {
        speechBatch.clear()
        batching = true
    }

    private fun flushSpeechBatch() {
        batching = false
        if (speechBatch.isEmpty()) return
        // Kilka komunikatów z jednego odczytu (np. skręt i fotoradar) czytamy jako jedno zdanie; pilność ma, jeśli którykolwiek jest pilny
        val text = speechBatch.joinToString(". ") { it.text }
        val urgent = speechBatch.any { it.urgent }
        speechBatch.clear()
        voice?.speak(text, urgent)
    }

    /**
     * Mówi komunikat zależnie od trybu głosu:
     * wszystkie dźwięki / tylko ważne alerty (wypadek, objazd, zamknięta droga, korek, fotoradar) / cicho.
     * [urgent] (skręt tuż-tuż, fotoradar blisko) przerywa to, co właśnie mówione; zwykłe komunikaty czekają w kolejce.
     */
    private fun say(text: String, important: Boolean = false, urgent: Boolean = false) {
        val mode = _state.value.voiceMode
        if (mode == "off") return
        if (mode == "important" && !important) return
        if (batching) {
            speechBatch.add(Utterance(text, urgent))
            return
        }
        voice?.speak(text, urgent)
    }

    // Atomowa zmiana: stan współdzielą telefon, auto i usługa, więc odczyt i zapis nie mogą się rozjechać
    private inline fun update(change: (State) -> State) {
        _state.update { change(it) }
    }

}