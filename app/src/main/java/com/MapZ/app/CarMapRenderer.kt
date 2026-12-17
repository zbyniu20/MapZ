package com.MapZ.app

import android.app.Presentation
import android.graphics.Color
import android.graphics.RectF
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
import org.maplibre.android.style.expressions.Expression
import org.maplibre.android.style.layers.SymbolLayer
import org.maplibre.android.maps.MapLibreMapOptions
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import org.maplibre.android.style.layers.CircleLayer
import org.maplibre.android.style.layers.FillLayer
import org.maplibre.android.style.layers.LineLayer
import org.maplibre.android.style.layers.Property
import org.maplibre.android.style.layers.PropertyFactory
import org.maplibre.android.style.sources.GeoJsonSource
import org.maplibre.geojson.Feature
import org.maplibre.geojson.FeatureCollection
import org.maplibre.geojson.LineString
import org.maplibre.geojson.Point
import java.util.concurrent.Executors

/** Skala mapy w aucie: ekran 1280×720 ma ok. 3,5× mniej pikseli na cal niż telefon, więc linie i ikony rysujemy 2× większe. */
private const val CAR_PIXEL_RATIO = 2f
private const val CAR_LITE_FPS = 20                 // limit klatek w trybie uproszczonym
private const val CAR_LITE_ENTER_FPS = 16.0         // poniżej tylu klatek/s w jeździe włączamy tryb uproszczony

/** Profil jakości z rozmiaru powierzchni: bardzo duże ekrany (ponad ok. 1,4 mln px) renderujemy w 1,5 zamiast 2 piksela na punkt. */
internal fun carPixelRatioFor(width: Int, height: Int): Float =
    if (width.toLong() * height > 1_400_000L) 1.5f else CAR_PIXEL_RATIO
/** Ekran samochodu pokazuje 30 klatek/s: mapa nie rysuje więcej, więc nie męczy układu graficznego telefonu. */
private const val CAR_MAX_FPS = 30
private const val CAR_FRAME_NS = 31_000_000L
/**
 * Ekran auta jest szeroki i niski (okno 640×360 przy skali 2), a telefon wąski i wysoki (384×854), więc przy tym samym
 * zoomie auto widzi ok. 2,4× mniej drogi przed sobą. Oddalamy o log2(854/360) = 1,25 poziomu zoomu: auto pokazuje wtedy
 * tyle samo drogi do przodu co telefon (zoom z tej samej tabeli roadClassZoom).
 */
private const val CAR_ZOOM_OFFSET = NavTuning.CAR_ZOOM_OFFSET
/** Pojazd leży nisko na ekranie auta: większy górny margines kamery (część wysokości), więc widać więcej drogi przed sobą bez dalszego oddalania. */
private const val CAR_LOOKAHEAD_PAD = 0.7
/** Dolny margines kamery w nawigacji (px): pojazd stoi nad panelem z przyjazdem i prędkością, nie pod nim. */
private const val CAR_TRIP_PANEL_PAD_PX = 300.0
/** Latarnia w aucie: mniejsza niż na telefonie, bo ekran jest niski (przy 3,5 zajmowała pół szerokości mapy). */
private const val CAR_BEACON_DENSITY = 1.45f
private val LEFT_SIGNS = setOf(Sign.U_TURN_LEFT, Sign.KEEP_LEFT, Sign.SHARP_LEFT, Sign.LEFT, Sign.SLIGHT_LEFT)
/** Kafelki stacji paliw z nazwą: ta sama wielkość co latarnia, żeby były czytelne z fotela kierowcy. */
private const val CAR_TILE_DENSITY = 2.4f
/** Ile obrazów kafelków stacji trzymamy w stylu, zanim zaczniemy usuwać nieużywane. */
private const val FUEL_IMAGE_KEEP = 24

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
    /** Styl graficzny, z którym zbudowano ekran auta (zmiana w Ustawieniach przeładowuje mapę). */
    private var appliedUiStyle: String? = null
    private var style: Style? = null

    // Nakładki na mapie
    private var topCard: CarTopCard? = null
    private var tripPanel: CarTripPanel? = null
    private var curveCard: CarCurveCard? = null
    private var cornerRibbon: CarCornerRibbon? = null
    private var hazardPill: CarHazardPill? = null
    private var laneRow: CarLaneRow? = null
    private var topStack: LinearLayout? = null
    private var overlayBox: LinearLayout? = null
    private var warnView: TextView? = null
    private var edgeGlow: EdgeGlowView? = null
    private var idlePanel: CarIdlePanel? = null

    // Jazda bez trasy: nazwa drogi i miejscowości z kafli mapy pod pojazdem, limit z /match serwera (patrz FreeDriveInfo.kt)
    private var freeInfo = FreeDriveInfo()
    private var freeQueryAt = 0L
    private val limitSource = FreeDriveLimitSource(
        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.SupervisorJob() + kotlinx.coroutines.Dispatchers.Main)
    )
    private var altCard: CarAltOfferCard? = null
    private var statusBanner: CarStatusBanner? = null
    private val messageFader = MessageFader()
    private val statusRefresh = Runnable { lastState?.let { updateOverlay(it) } }
    // Jazda bez trasy: stojący pojazd nie wywołuje aktualizacji stanu, a kafle mapy doładowują się chwilę po ustawieniu kamery,
    // więc nazwę drogi i miejscowości odświeżamy co 2 s, dopóki nie ma trasy
    private val freeTick = object : Runnable {
        override fun run() {
            val s = lastState ?: return
            if (s.navigating) return
            refreshFreeDrive(s)
            handler.postDelayed(this, 2000L)
        }
    }

    // Motyw (dzień/noc według słońca albo zmiana w ustawieniach) sprawdzamy też bez zmiany stanu nawigacji, np. na postoju
    private val themeCheck = Runnable {
        if (style != null && carNight() != styleDark) lastState?.let { update(it) }
        scheduleThemeCheck()
    }

    private fun scheduleThemeCheck() {
        handler.removeCallbacks(themeCheck)
        handler.postDelayed(themeCheck, 10_000L)
    }

    // Przyciski hosta (stacje, głośnik, zakończ, +/−) chowają się w czasie nawigacji po kilku sekundach bez dotyku.
    // Karta manewru, ostrzeżenia i dolny panel płynnie przesuwają się wtedy w lewo, a dotyk ekranu przywraca wszystko
    // na dawne miejsce.
    var controlsHidden = false
        private set

    /** Przycisk „pokaż przyciski” na pasku hosta (zamiast pustego kółka): przywraca schowane przyciski. */
    fun revealControls() { onUserTouch() }
    var onControlsChanged: (() -> Unit)? = null
    private var controlsShiftPx = 0f
    private val controlsHideMs = 8_000L
    // Czy odliczanie do schowania jest zaplanowane. Handler czyści się przy odtworzeniu mapy (destroyMap), a start jazdy
    // z ekranu auta nie przechodzi przez „navStarted”: wtedy update() planuje odliczanie od nowa (patrz needsHideSchedule)
    private var hidePending = false
    private val hideControls = Runnable {
        hidePending = false
        val busy = !lastNavigating || manualCamera || previewRoutes.isNotEmpty() || stationPrompt?.visible == true
        if (busy) scheduleHideControls() else setControlsHidden(true)
    }

    private fun scheduleHideControls() {
        handler.removeCallbacks(hideControls)
        hidePending = lastNavigating
        if (lastNavigating) handler.postDelayed(hideControls, controlsHideMs)
    }

    private fun cancelHideControls() {
        handler.removeCallbacks(hideControls)
        hidePending = false
    }

    /** Dotyk ekranu (stuknięcie, przesunięcie, szczypanie): pokazuje schowane przyciski i odnawia odliczanie. */
    private fun onUserTouch() {
        if (controlsHidden) setControlsHidden(false)
        scheduleHideControls()
    }

    private fun setControlsHidden(hidden: Boolean) {
        if (controlsHidden == hidden) return
        controlsHidden = hidden
        applyControlsShift(true)
        onControlsChanged?.invoke()
    }

    private var appliedShift = Float.NaN

    private fun applyControlsShift(animate: Boolean) {
        val target = if (controlsHidden) -controlsShiftPx else 0f
        // Ten sam cel co przed chwilą (np. host przeliczył widoczny obszar w trakcie animacji): nie przerywamy jej
        if (target == appliedShift) return
        appliedShift = target
        // Host zawsze rysuje jeden przycisk w lewym górnym rogu (pasek akcji jest wymagany): karta manewru zjeżdża pod niego
        val density = overlayBox?.resources?.displayMetrics?.density ?: 1f
        // Przycisk hosta ma rozmiar zależny od ekranu, a nie od naszej skali: dolna krawędź ok. 14,5% wysokości powierzchni (z odstępem),
        // karta stoi 16 dp od góry, więc zjeżdża o różnicę
        val dropY = if (controlsHidden) (0.145f * surfaceHeight - 16f * density).coerceAtLeast(0f) else 0f
        val items = listOf<Pair<android.view.View?, Float>>(topStack to dropY, tripPanel?.view to 0f, idlePanel?.view to 0f)
        for ((v, dy) in items) {
            v ?: continue
            v.animate().cancel()
            if (animate) {
                v.animate().translationX(target).translationY(dy).setDuration(320L)
                    .setInterpolator(android.view.animation.DecelerateInterpolator(1.8f)).start()
            } else {
                v.translationX = target
                v.translationY = dy
            }
        }
    }
    // Płytki fotoradarów i latarnia: przeliczane tylko, gdy kamera naprawdę się ruszyła (>1 px), obróciła albo zmieniła zoom
    private var motionGate = FrameMotionGate(CAR_PIXEL_RATIO.toDouble())
    private var overlayDirty = true
    // Obrazy kafelków stacji dodane do bieżącego stylu (żeby usuwać nieużywane i nie rosnąć w nieskończoność)
    private val fuelImages = HashSet<String>()
    // Dzień/noc: wynik trzymany krótko w pamięci (zamiast liczyć przy każdym odświeżeniu), unieważniany zmianą konfiguracji auta
    private var nightCache: Boolean? = null
    private var nightCacheAt = 0L
    private var flagKey: String? = null
    private val beaconPlacement = BeaconPlacement()
    private var beaconLatLng: LatLng? = null
    private var beaconSideNow = 1
    private var beaconEstW = 0f
    private var beaconHiddenNow = false
    private var stationPrompt: CarStationPrompt? = null
    private var promptStation: FuelStation? = null
    private val hidePrompt = Runnable { dismissStationPrompt() }

    /** Małe powiadomienie „Dodać stację do trasy?” na mapie (zamiast pełnoekranowego okna hosta). */
    fun showStationPrompt(station: FuelStation) {
        val p = stationPrompt ?: return
        promptStation = station
        p.show(station.name, !carNight())
        handler.removeCallbacks(hidePrompt)
        handler.postDelayed(hidePrompt, 12_000L)
        placeOverlay()
    }

    /** Ta sama karta służy do potwierdzenia końca nawigacji (zamiast pełnoekranowego okna, które zasłaniało mapę). */
    private var stopPromptActive = false

    // Przerwana jazda: pytanie „Kontynuować do…?” też jako mała karta w rogu (zamiast pełnoekranowego okna hosta).
    // Oferta czeka, aż powstanie powierzchnia mapy, i wraca po jej ponownym utworzeniu, dopóki nie padnie odpowiedź.
    private var resumeOffer: ActiveNav? = null
    private var resumePromptActive = false

    fun offerResume(a: ActiveNav) {
        resumeOffer = a
        if (stationPrompt != null) showResumePrompt()
    }

    private fun showResumePrompt() {
        val p = stationPrompt ?: return
        val a = resumeOffer ?: return
        // Trasa już jedzie (np. wznowiona na telefonie przed połączeniem z autem): pytanie jest nieaktualne
        if (NavSession.state.value.navigating) { resumeOffer = null; return }
        resumePromptActive = true
        stopPromptActive = false
        promptStation = null
        val dest = a.remaining.lastOrNull()?.label?.takeIf { it.isNotBlank() } ?: "celu"
        p.show(dest, !carNight(), "Kontynuować do:", "KONTYNUUJ", "NIE")
        handler.removeCallbacks(hidePrompt)
        handler.postDelayed(hidePrompt, 30_000L)
        placeOverlay()
    }

    fun showStopPrompt() {
        resumePromptActive = false
        val p = stationPrompt ?: return
        stopPromptActive = true
        promptStation = null
        val dest = NavSession.state.value.waypoints.lastOrNull()?.label?.takeIf { it.isNotBlank() } ?: "Cel"
        p.show(dest, !carNight(), "Zakończyć nawigację?", "ZAKOŃCZ", "WRÓĆ", declineIsSafe = true)
        handler.removeCallbacks(hidePrompt)
        handler.postDelayed(hidePrompt, 12_000L)
        placeOverlay()
    }

    private fun dismissStationPrompt() {
        handler.removeCallbacks(hidePrompt)
        stopPromptActive = false
        resumePromptActive = false
        promptStation = null
        stationPrompt?.hide()
    }
    private var idleHeading = 0.0       // ostatni pewny kierunek jazdy bez nawigacji (strzałka pojazdu)

    private var lastState: NavSession.State? = null
    private var drawnRoute: List<GeoPoint>? = null

    // Wygląd jak na telefonie: te same warstwy (MapLayers), ten sam gradient trasy, strzałka manewru i latarnia
    private var dark = false
    private var styleDark = false      // tryb, w którym ładujemy (albo załadowaliśmy) styl mapy
    private var gradientStops: List<Pair<Double, Double>>? = null
    private var farB = -1.0            // granica (m) dalekiej części trasy w jeździe; -1 = pełna linia (patrz RouteNear)
    private var carCum: Pair<RouteResult, DoubleArray>? = null
    private var nearColor: Int? = null
    private var nearStyle: Style? = null
    private var drawnManeuver: List<GeoPoint> = emptyList()
    private var carpetOpacity = -1f
    private var beaconKey: String? = null
    private var navLook: Boolean? = null
    private var lastFuel: List<FuelStation>? = null
    // Stacje z kafelków mapy w kadrze (bez nawigacji), jak na telefonie
    private var viewFuel: List<FuelStation> = emptyList()
    private var lastCameras: List<SpeedCamera>? = null
    private var settingsCache: AppSettings? = null
    private var settingsAt = 0L
    // Liczenie gradientu trasy poza głównym wątkiem (jak na telefonie)
    private val background = Executors.newSingleThreadExecutor()
    private var visibleArea: Rect? = null
    private var slotBox: FrameLayout? = null
    private var surfaceWidth = 0
    private var surfaceHeight = 0
    private var carScale = 1f          // skala interfejsu względem 1280x720 (patrz createMap)
    // Fotoradary na mapie: położenia i rozmiary plakietek (do ukrywania tych, które wchodziłyby pod karty)
    private var camPts: List<LatLng> = emptyList()
    private var camAlong = DoubleArray(0)          // położenie każdego radaru wzdłuż trasy (do okna widoczności)
    private var vehicleAlongM: Double? = null      // ile przejechano po trasie (null poza nawigacją)
    private var camSizes: List<Pair<Int, Int>> = emptyList()
    private var camBadgeSizes: List<Pair<Int, Int>> = emptyList()
    private var camFull: List<String> = emptyList()
    private var camBadge: List<String> = emptyList()
    private var camPlacedKey = ""
    private var camMode = IntArray(0)      // 0 ukryty, 1 pełna plakietka, 2 odznaka (z histerezą)

    // Sterowanie kamerą przyciskami i gestami na ekranie samochodu
    private var zoomOffset = 0.0
    /** Czy kamera jedzie za pojazdem. Zmiana (gest, przegląd trasy, powrót) odświeża pasek przycisków mapy w ekranie auta. */
    var following = true
        private set(v) { if (field != v) { field = v; onFollowingChanged?.invoke() } }

    /** Ekran auta odświeża szablon (przycisk „środek” albo „cała trasa”) po zmianie [following]. */
    var onFollowingChanged: (() -> Unit)? = null

    // Podgląd tras przed startem
    private var previewRoutes: List<RouteResult> = emptyList()
    private var previewSelected = 0

    /** Stuknięcie w kafelek stacji na mapie auta: ekran decyduje, czy zapytać o dodanie jej do trasy. */
    var onFuelTap: ((FuelStation) -> Unit)? = null

    // Diagnostyka (ekran „Diagnostyka” w wyborze celu): licznik klatek mapy i dotyków, liczone bez wpływu na rysowanie
    private var diagFrames = 0
    private var diagWindowStartMs = 0L
    private var diagFps = 0.0
    private var diagClicks = 0
    private var diagScrolls = 0
    private var diagScales = 0
    private var diagLastTouch = "brak"
    private var diagMapErrors = 0
    private var diagLastMapError = "brak"

    // Samoleczenie czarnego ekranu (zimny start radia): watchdog klatek i ponawianie tworzenia mapy, patrz CarMapRecovery
    private val diagPrefs by lazy { carContext.getSharedPreferences("car_map_diag", android.content.Context.MODE_PRIVATE) }
    @Volatile private var frameSeen = false
    private var surfaceContainer: SurfaceContainer? = null
    private var mapRetry = 0
    private var mapProblem: String? = null

    /** Test ręczny: tyle najbliższych wywołań createMap rzuci wyjątek (patrz [testRecovery]). */
    @Volatile var testFailCreates = 0

    private val mapWatchdog = Runnable {
        if (frameSeen) return@Runnable
        recordMapError("brak klatek", null, mapRetry + 1)
        if (!scheduleRetry()) {
            // Mapę zostawiamy (klatki mogą jeszcze ruszyć), ale mówimy kierowcy, że coś jest nie tak
            mapProblem = CarMapRecovery.GIVE_UP_MESSAGE
            lastState?.let { updateOverlay(it) }
        }
    }

    private val retryMap = Runnable {
        val c = surfaceContainer ?: return@Runnable
        if (c.surface?.isValid != true) return@Runnable
        startMap(c)
    }

    /** Zapisuje ostatni błąd mapy (klasa, komunikat, godzina, numer próby), żeby było widać go w diagnostyce po fakcie. */
    private fun recordMapError(stage: String, t: Throwable?, attempt: Int) {
        android.util.Log.w("CarMapRenderer", "Błąd mapy ($stage), próba $attempt", t)
        try {
            diagPrefs.edit()
                .putString("cls", t?.javaClass?.name ?: "brak")
                .putString("msg", (t?.message ?: "").take(160))
                .putString("stage", stage)
                .putLong("at", System.currentTimeMillis())
                .putInt("attempt", attempt)
                .apply()
        } catch (e: Throwable) { logIgnored("CarMapRenderer", e) }
    }

    private fun lastMapErrorText(): String = try {
        val at = diagPrefs.getLong("at", 0L)
        if (at == 0L) "brak" else {
            val time = java.text.SimpleDateFormat("d.MM HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date(at))
            val msg = diagPrefs.getString("msg", "").orEmpty()
            "${diagPrefs.getString("stage", "?")}: ${diagPrefs.getString("cls", "?")}" + (if (msg.isNotEmpty()) " ($msg)" else "") +
                " · $time · próba ${diagPrefs.getInt("attempt", 0)}"
        }
    } catch (_: Throwable) { "niedostępny" }

    /** Tworzy mapę; przy wyjątku (także Error) zapisuje przyczynę i planuje ponowienie. Nigdy nie rzuca. */
    private fun startMap(container: SurfaceContainer) {
        frameSeen = false
        try {
            if (testFailCreates > 0) { testFailCreates--; throw IllegalStateException("test: wymuszony błąd createMap") }
            createMap(container)
            handler.removeCallbacks(mapWatchdog)
            handler.postDelayed(mapWatchdog, CarMapRecovery.WATCHDOG_MS)   // po destroyMap, który czyści kolejkę
        } catch (t: Throwable) {
            recordMapError("createMap", t, mapRetry + 1)
            try { destroyMap() } catch (e: Throwable) { logIgnored("CarMapRenderer", e) }
            if (!scheduleRetry()) mapProblem = CarMapRecovery.GIVE_UP_MESSAGE
        }
    }

    /** Niszczy mapę i planuje nową z rosnącym odstępem. False, gdy limit prób wyczerpany (nic wtedy nie niszczy). */
    private fun scheduleRetry(): Boolean {
        val next = mapRetry + 1
        val delay = CarMapRecovery.backoffMs(next) ?: return false
        mapRetry = next
        try { destroyMap() } catch (e: Throwable) { logIgnored("CarMapRenderer", e) }
        handler.postDelayed(retryMap, delay)
        return true
    }

    /** Test ręczny z ekranu „Test”: wymusza dwa błędy tworzenia mapy i sprawdza, że trzecia próba ją odtworzy. */
    fun testRecovery() {
        val c = surfaceContainer ?: return
        testFailCreates = 2
        mapRetry = 0
        mapProblem = null
        startMap(c)
    }

    private fun diagFrameRendered() {
        if (!frameSeen) {
            frameSeen = true
            mapRetry = 0
            handler.removeCallbacks(mapWatchdog)
            if (mapProblem != null) { mapProblem = null; lastState?.let { updateOverlay(it) } }
        }
        val now = android.os.SystemClock.elapsedRealtime()
        if (diagWindowStartMs == 0L) diagWindowStartMs = now
        diagFrames++
        val dt = now - diagWindowStartMs
        if (dt >= 2_000L) {
            diagFps = diagFrames * 1000.0 / dt
            diagFrames = 0
            diagWindowStartMs = now
            checkLiteMode()
        }
    }

    // Tryb uproszczony: na słabym radiu wyłączamy budynki 3D i poświatę oraz obniżamy limit klatek. Włącza się po dwóch
    // kolejnych oknach z za małą liczbą klatek, i to tylko w ruchu (przy stojącym pojeździe mapa rysuje się rzadko).
    // Zostaje do końca sesji, żeby nie migotać tam i z powrotem.
    private var liteMode = false
    private var lowFpsWindows = 0

    private fun checkLiteMode() {
        if (liteMode) return
        val moving = (lastState?.speedKmh ?: 0) >= 15
        lowFpsWindows = if (moving && diagFps < CAR_LITE_ENTER_FPS) lowFpsWindows + 1 else 0
        if (lowFpsWindows >= 2) {
            liteMode = true
            lastState?.let { handler.post { updateOverlay(it) } }   // pasek stanu: komunikat o trybie uproszczonym
            mapView?.setMaximumFps(CAR_LITE_FPS)
            style?.let { MapStyleTweaks.setBuildings(it, false) }
            edgeGlow?.setActive(false)
        }
    }

    /** Ostatni obszar widoczny, który zajmował większość powierzchni: lista hosta potrafi go chwilowo zmniejszyć do paska. */
    private var lastFullArea: Rect? = null

    private fun thermalText(): String = try {
        if (android.os.Build.VERSION.SDK_INT >= 29) {
            val pm = carContext.getSystemService(android.content.Context.POWER_SERVICE) as android.os.PowerManager
            when (pm.currentThermalStatus) {
                android.os.PowerManager.THERMAL_STATUS_NONE -> "normalny"
                android.os.PowerManager.THERMAL_STATUS_LIGHT -> "lekkie nagrzanie"
                android.os.PowerManager.THERMAL_STATUS_MODERATE -> "umiarkowane nagrzanie"
                android.os.PowerManager.THERMAL_STATUS_SEVERE -> "silne nagrzanie"
                else -> "krytyczne"
            }
        } else "niedostępny (Android < 10)"
    } catch (e: Exception) { "niedostępny" }

    /**
     * Dane do ekranu diagnostycznego: kilka zwartych wierszy „nazwa” do „wartość z objaśnieniem”, żeby całość mieściła się
     * bez przewijania. Obszar widoczny pochodzi z ostatniej klatki z mapą na pełnym ekranie, a nie z chwili, gdy lista hosta
     * zasłania mapę.
     */
    fun diagnostics(): List<Pair<String, String>> {
        val area = lastFullArea ?: visibleArea
        val m = carContext.resources.displayMetrics
        val notif = try { androidx.core.app.NotificationManagerCompat.from(carContext).areNotificationsEnabled() } catch (e: Exception) { true }
        return listOf(
            "Ekran" to (if (surfaceWidth > 0) "$surfaceWidth × $surfaceHeight px" else "brak (mapa nie działa)") +
                " · obszar mapy " + (if (area != null) "${area.width()} × ${area.height()}" else "brak") +
                " · gęstość %.2f (użyta %.2f)".format(m.density, carScale),
            "Motyw auta" to nightSignals().let { sg ->
                fun d(b: Boolean?) = when (b) { true -> "noc"; false -> "dzień"; null -> "brak danych" }
                "wybrany: ${when (sg.theme) { "dark" -> "Ciemny"; "light" -> "Jasny"; else -> "Auto" }} · host Android Auto: ${d(sg.hostDark)}" +
                    " · słońce: ${d(sg.sunDark)} → ekran: ${if (carNight()) "ciemny" else "jasny"}"
            },
            "Wersje" to "biblioteka auta API ${carContext.carAppApiLevel} · telefon Android API ${android.os.Build.VERSION.SDK_INT}",
            "Wydajność" to "%.0f klatek/s (limit %d)".format(diagFps, if (liteMode) CAR_LITE_FPS else CAR_MAX_FPS) +
                " · tryb uproszczony: " + (if (liteMode) "włączony (słabe radio)" else "wyłączony") +
                " · telefon: " + thermalText(),
            "Ostatni błąd mapy" to lastMapErrorText(),
            "Mapa" to "błędy ładowania: $diagMapErrors (ostatni: $diagLastMapError) · puste niebieskie pola = brak płytek w tym zoomie, nie tryb uproszczony (ten wyłącza tylko budynki 3D i poświatę)",
            "Dotyk i powiadomienia" to "stuknięcia $diagClicks, przesunięcia $diagScrolls, szczypanie $diagScales (ostatni: $diagLastTouch)" +
                " · powiadomienia " + (if (notif) "włączone" else "WYŁĄCZONE: nawigacja nie pokaże się na ekranie blokady")
        )
    }

    /** Tekst do wklejenia w wiadomość: wszystkie wiersze diagnostyki w osobnych liniach. */
    fun diagnosticsReport(vehicle: String): String =
        (listOf("MapZ · raport diagnostyczny ekranu auta", "Pojazd: $vehicle") + diagnostics().map { "${it.first}: ${it.second}" })
            .joinToString("\n")

    private val surfaceCallback = object : SurfaceCallback {
        override fun onClick(x: Float, y: Float) {
            try {
                diagClicks++; diagLastTouch = "stuknięcie ${x.toInt()},${y.toInt()}"
                onUserTouch()
                // Otwarte powiadomienie ze stacją: przyciski Dodaj / Anuluj, stuknięcie obok je zamyka
                val prompt = stationPrompt
                if (prompt != null && prompt.visible) {
                    when (prompt.hit(x, y)) {
                        1 -> {
                            if (resumePromptActive) {
                                val a = resumeOffer
                                resumeOffer = null
                                dismissStationPrompt()
                                // Bez fiksu GPS wznowienie czeka na pozycję (karta „Uwaga: Czekam na sygnał GPS…”), więc widoku jazdy jeszcze nie przełączamy
                                if (a != null && NavSession.resume(a)) onNavigationStarted()
                            } else if (stopPromptActive) { dismissStationPrompt(); NavSession.stop() }
                            else { promptStation?.let { NavSession.addStop(it.point, "⛽ " + it.name) }; dismissStationPrompt() }
                            return
                        }
                        2 -> {
                            if (resumePromptActive) { resumeOffer = null; NavSession.dismissResume() }
                            dismissStationPrompt()
                            return
                        }
                        0 -> return
                        else -> if (!resumePromptActive) dismissStationPrompt()   // pytanie o wznowienie znika tylko po odpowiedzi
                    }
                }
                // Karta „Szybsza trasa”: Zmień / Ignoruj (stuknięcie obok niej nic nie zmienia, propozycja wygaśnie sama)
                when (altCard?.hit(x, y)) {
                    1 -> { NavSession.acceptAlternative(); return }
                    2 -> { NavSession.dismissAlternative(); return }
                    0 -> return
                    else -> Unit
                }
                val m = map ?: return
                val stations = lastFuel ?: return
                val d = carContext.resources.displayMetrics.density
                // Kafelek stoi nad punktem stacji: trafienie liczymy od środka kafelka (ok. 33 dp nad kotwicą)
                var best: FuelStation? = null
                var bestD = Float.MAX_VALUE
                for (s in stations) {
                    val p = m.projection.toScreenLocation(LatLng(s.point.lat, s.point.lon))
                    val dx = x - p.x
                    val dy = y - (p.y - 33f * d)
                    val dist = kotlin.math.sqrt(dx * dx + dy * dy)
                    if (dist < bestD) { bestD = dist; best = s }
                }
                if (best != null && bestD <= 56f * d) onFuelTap?.invoke(best)
            } catch (e: Exception) { logIgnored("CarMapRenderer", e) }
        }

        override fun onSurfaceAvailable(surfaceContainer: SurfaceContainer) {
            // Błąd przy rysowaniu mapy nie może rozłączyć Android Auto: startMap łapie też Error i ponawia z limitem prób
            try {
                this@CarMapRenderer.surfaceContainer = surfaceContainer
                mapRetry = 0
                mapProblem = null
                handler.removeCallbacks(retryMap)
                startMap(surfaceContainer)
            } catch (t: Throwable) {
                android.util.Log.w("CarMapRenderer", "onSurfaceAvailable", t)
            }
        }

        override fun onSurfaceDestroyed(surfaceContainer: SurfaceContainer) {
            try {
                this@CarMapRenderer.surfaceContainer = null
                mapRetry = 0
                mapProblem = null
                destroyMap()   // czyści też kolejkę: watchdog i ponowienie nie przeżyją powierzchni
            } catch (t: Throwable) {
                android.util.Log.w("CarMapRenderer", "onSurfaceDestroyed", t)
            }
        }

        // Gesty (Android Auto z ekranem dotykowym i tryb przesuwania z przycisku PAN): ręczna kamera wyłącza śledzenie,
        // a po ok. 12 s bez dotyku kamera wraca do jazdy jak po „całej trasie”
        override fun onScroll(distanceX: Float, distanceY: Float) {
            try { diagScrolls++; diagLastTouch = "przesunięcie"; onUserTouch(); panBy(distanceX, distanceY) } catch (e: Exception) { logIgnored("CarMapRenderer", e) }
        }

        override fun onFling(velocityX: Float, velocityY: Float) {
            try { onUserTouch(); flingBy(velocityX, velocityY) } catch (e: Exception) { logIgnored("CarMapRenderer", e) }
        }

        override fun onScale(focusX: Float, focusY: Float, scaleFactor: Float) {
            try { diagScales++; diagLastTouch = "szczypanie"; onUserTouch(); scaleBy(focusX, focusY, scaleFactor) } catch (e: Exception) { logIgnored("CarMapRenderer", e) }
        }

        override fun onVisibleAreaChanged(visibleArea: Rect) {
            this@CarMapRenderer.visibleArea = visibleArea
            if (surfaceWidth > 0 && surfaceHeight > 0 &&
                visibleArea.width().toLong() * visibleArea.height() >= 0.4 * surfaceWidth * surfaceHeight) lastFullArea = Rect(visibleArea)
            overlayDirty = true
            placeOverlay()
            lastState?.let { update(it) }
            if (previewRoutes.isNotEmpty()) {
                handler.removeCallbacks(refitPreview)
                handler.postDelayed(refitPreview, 300L)
            }
        }
    }

    override fun onCreate(owner: LifecycleOwner) {
        carContext.getCarService(AppManager::class.java).setSurfaceCallback(surfaceCallback)
    }

    override fun onDestroy(owner: LifecycleOwner) {
        handler.removeCallbacksAndMessages(null)   // odroczone zadania nie mogą odpalić się na zniszczonym rendererze
        hidePending = false
        surfaceContainer = null
        destroyMap()
        background.shutdownNow()
    }

    /** Samochód zmienił konfigurację (np. tryb dzień/noc): przeliczamy motyw i odświeżamy mapę. */
    fun onCarConfigurationChanged() {
        nightCache = null
        lastState?.let { update(it) }
    }

    /** Ustawienia z pamięci podręcznej (odczyt z dysku co kilka sekund, a nie przy każdym odświeżeniu). */
    private fun settings(force: Boolean = false): AppSettings {
        val now = android.os.SystemClock.uptimeMillis()
        val c = settingsCache
        if (c != null && !force && now - settingsAt < 5000) return c
        return AppStorage(carContext).loadSettings().also { settingsCache = it; settingsAt = now }
    }

    // ---------------------------------------------------------------
    // Sterowanie z przycisków na ekranie samochodu
    // ---------------------------------------------------------------

    /** Przycisk „+”: w jeździe zmienia przesunięcie zoomu śledzenia, przy ręcznej kamerze przybliża wprost mapę. */
    fun zoomIn() = zoomStep(1.0)

    /** Przycisk „−”. */
    fun zoomOut() = zoomStep(-1.0)

    private fun zoomStep(delta: Double) {
        if (following && previewRoutes.isEmpty()) {
            zoomOffset = (zoomOffset + delta).coerceIn(-6.0, 4.0)
            lastState?.let { update(it) }
        } else {
            val m = map ?: return
            if (previewRoutes.isEmpty()) scheduleAutoRecenter()
            m.animateCamera(CameraUpdateFactory.zoomBy(delta), 250)
            overlayDirty = true
        }
    }

    fun recenter() {
        handler.removeCallbacks(autoRecenter)
        following = true
        zoomOffset = 0.0
        lastState?.let { update(it) }
    }

    /** Podgląd całej trasy. Po chwili kamera sama wraca do jazdy, jak w Mapach Google. */
    fun overview() {
        val r = lastState?.route ?: return
        startManualCamera()
        fitBounds(r.points)
    }

    private fun scheduleAutoRecenter() {
        handler.removeCallbacks(autoRecenter)
        handler.postDelayed(autoRecenter, 12_000L)
    }

    /**
     * Przejście na ręczną kamerę: wyłącza śledzenie i od razu przekazuje to followerowi (bez tego jego ostatni cel
     * nadal miałby „ruszaj kamerą” i ciągnął mapę z powrotem pod pojazd), a po 12 s wraca do jazdy.
     */
    private fun startManualCamera() {
        val wasFollowing = following
        following = false
        if (previewRoutes.isEmpty()) scheduleAutoRecenter()
        if (wasFollowing) lastState?.let { update(it) }
    }

    /** Tryb przesuwania z przycisku PAN (auta bez ekranu dotykowego): włączony zwalnia śledzenie, wyłączony wraca do jazdy. */
    fun onPanMode(active: Boolean) {
        if (active) startManualCamera() else recenter()
    }

    /** Środek mapy po przesunięciu o (dx, dy) pikseli ekranu (MapLibre nie ma scrollBy, więc przez rzutowanie). */
    private fun scrolledCenter(m: MapLibreMap, dx: Float, dy: Float): LatLng? {
        val target = m.cameraPosition.target ?: return null
        val c = m.projection.toScreenLocation(target)
        return m.projection.fromScreenLocation(android.graphics.PointF(c.x + dx, c.y + dy))
    }

    private fun panBy(dx: Float, dy: Float) {
        val m = map ?: return
        startManualCamera()
        scrolledCenter(m, dx, dy)?.let { m.moveCamera(CameraUpdateFactory.newLatLng(it)) }
        overlayDirty = true
    }

    private fun flingBy(vx: Float, vy: Float) {
        val m = map ?: return
        startManualCamera()
        // Prędkość w px/s: kamera jedzie w stronę przeciwną do ruchu palca, wyhamowując przez pół sekundy
        scrolledCenter(m, -vx * 0.25f, -vy * 0.25f)?.let { m.animateCamera(CameraUpdateFactory.newLatLng(it), 500) }
        overlayDirty = true
    }

    private fun scaleBy(fx: Float, fy: Float, factor: Float) {
        val m = map ?: return
        if (factor <= 0f || factor.isNaN()) return
        startManualCamera()
        val amount = Math.log(factor.toDouble()) / Math.log(2.0)
        // Brak punktu skupienia (-1) to zoom względem środka widocznego obszaru
        if (fx < 0f || fy < 0f) m.moveCamera(CameraUpdateFactory.zoomBy(amount))
        else m.moveCamera(CameraUpdateFactory.zoomBy(amount, android.graphics.Point(fx.toInt(), fy.toInt())))
        overlayDirty = true
    }

    /** Odczyt dla szablonu: czy auto ma pokazać przycisk „wyśrodkuj” (ręczna kamera) zamiast „cała trasa”. */
    val manualCamera: Boolean get() = !following

    private val handler = android.os.Handler(android.os.Looper.getMainLooper())
    private var lastNavigating = false
    private var declutterOn: Boolean? = null   // czy filtry „mniej etykiet” są założone na bieżący styl
    private val carGate = FrameGate()
    private val follower = SmoothFollower(minFrameNs = CAR_FRAME_NS) { f -> if (carGate.changed(f)) onCarFrame(f) }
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
        // Panel wariantów zmienia widoczny obszar dopiero po załadowaniu tras, więc kadr dopasowujemy jeszcze raz
        handler.removeCallbacks(refitPreview)
        handler.postDelayed(refitPreview, 900L)
    }

    private val refitPreview = Runnable {
        previewRoutes.getOrNull(previewSelected)?.let { fitBounds(it.points) }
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
        // Każdy ekran ma pokazywać to samo: karty, teksty i marginesy zajmują stały ułamek WYSOKOŚCI powierzchni
        // (wzorzec: 1280x720 = gęstość 1,0). Zgłaszane dpi pomijamy, bo zestawy często je zaniżają albo zawyżają,
        // a przy tej samej rozdzielczości dawało to inny wygląd. Podbijamy gęstość wirtualnego ekranu, więc wszystko
        // (karty, teksty w sp, marginesy) rośnie razem; kafelki i latarnia mają tę samą skalę.
        // Mnożnik z Ustawień („Rozmiar interfejsu w aucie”): małe = jak dawniej, normalne = domyślnie większe, duże = największe
        val uiK = when (settings(force = true).carUiSize) { "small" -> 0.72f; "large" -> 1.0f; else -> 0.85f }
        carScale = (container.height / 720f * uiK).coerceIn(0.6f, 3.0f)
        val display = displayManager.createVirtualDisplay(
            "MotoNavCar", container.width, container.height, (160 * carScale).toInt(),
            surface, DisplayManager.VIRTUAL_DISPLAY_FLAG_OWN_CONTENT_ONLY
        )
        virtualDisplay = display

        // Własny motyw: bez niego systemowe "Przyciemnij więcej aplikacji" odwracało jasne panele w aucie na ciemne
        val pres = Presentation(carContext, display.display, R.style.Theme_MotoNav_CarPresentation)
        val ctx = pres.context
        val root = FrameLayout(ctx)
        val pixelRatio = carPixelRatioFor(container.width, container.height)
        motionGate = FrameMotionGate(pixelRatio.toDouble())
        val mv = MapView(ctx, MapLibreMapOptions.createFromAttributes(ctx).pixelRatio(pixelRatio).logoEnabled(false))
        mv.setMaximumFps(if (liteMode) CAR_LITE_FPS else CAR_MAX_FPS)
        mv.addOnDidFinishRenderingFrameListener { _, _, _ -> diagFrameRendered() }
        mv.addOnDidFailLoadingMapListener { msg -> diagMapErrors++; diagLastMapError = msg.take(120) }
        mv.onCreate(null)
        root.addView(mv, FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT))

        // Poświata przy krawędziach przy mocnym przekroczeniu limitu: tuż nad mapą, pod kartami
        MapFonts.appContext = carContext.applicationContext
        // Styl graficzny ustawiamy przed budową widoków (czcionki i kształty powstają w konstruktorach). Bez tego Android Auto
        // uruchomiony bez ekranu telefonu startował w stylu Klasycznym.
        CockpitMode.applyStyle(settings(force = true).uiStyle); appliedUiStyle = settings(force = false).uiStyle
        val glow = EdgeGlowView(ctx).apply { color = CarPalette(false).danger }
        root.addView(glow, FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT))
        edgeGlow = glow
        // Nakładka: ostrzeżenie + ograniczenie + prędkość (lewy dolny róg widocznej części)
        val density = ctx.resources.displayMetrics.density
        val box = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.END
        }
        val curve = CarCurveCard(ctx, density)
        val trip = CarTripPanel(ctx, density)
        val gap = (8 * density).toInt()
        // Ostrzeżenie o zakręcie stoi w drugorzędnym slocie pod kartą manewru (jak na telefonie), nie w prawym dolnym rogu
        root.addView(box, FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT,
            Gravity.BOTTOM or Gravity.END))
        val prompt = CarStationPrompt(ctx, density)
        root.addView(prompt.view)
        (prompt.view.layoutParams as FrameLayout.LayoutParams).gravity = Gravity.TOP or Gravity.END
        stationPrompt = prompt
        if (resumeOffer != null) handler.post { showResumePrompt() }
        val idle = CarIdlePanel(ctx, density)
        root.addView(idle.view, FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT,
            Gravity.BOTTOM or Gravity.START))
        idlePanel = idle
        // Karta manewru / komunikatów u góry jak na telefonie, pod nią pasy ruchu, ostrzeżenie o prędkości i pastylka
        // zagrożenia (fotoradar, odcinek, korek): jeden stos, więc nic na siebie nie nachodzi
        val top = CarTopCard(ctx, density)
        topCard = top
        top.onLayoutChanged = { overlayDirty = true }   // zmiana wysokości karty: przelicz płytki i kolizje
        val lanes = CarLaneRow(ctx, density)
        val hazard = CarHazardPill(ctx, density)
        // Dolny panel jak na telefonie: przyjazd, prędkościomierz z limitem, dystans do celu
        root.addView(trip.view, FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT,
            Gravity.BOTTOM or Gravity.START))

        // Ostrzeżenie na górze: "Jedziesz zdecydowanie za szybko"
        val warn = TextView(ctx).apply {
            textSize = 20f
            maxLines = 2
            typeface = carFont(ctx, false, 700)
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding((22 * density).toInt(), (10 * density).toInt(), (22 * density).toInt(), (10 * density).toInt())
            background = carPanelBackground(density, 24f, CarPalette(false).danger, CarPalette(false).danger, 0)
            visibility = View.GONE
        }
        warnView = warn
        val stack = LinearLayout(ctx).apply { orientation = LinearLayout.VERTICAL }
        val alt = CarAltOfferCard(ctx, density)
        val status = CarStatusBanner(ctx, density)
        stack.addView(top.view, top.layoutParams(false))
        // Ostrzeżenie o prędkości tuż pod kartą manewru: jest w tym samym stosie, więc rusza się razem z nią (np. zjazd pod przycisk hosta)
        stack.addView(warn, LinearLayout.LayoutParams(-2, -2).apply { topMargin = gap })
        // Drugorzędny slot o stałej wysokości: pasy, zagrożenie, ostrzeżenie o zakręcie albo uwaga (jedno naraz, patrz updateOverlay)
        val slot = FrameLayout(ctx).apply { clipChildren = false; clipToPadding = false }
        for (v in listOf(lanes.view, hazard.view, curve.view, top.noteView)) {
            // Wspólna kolumna: slot ma szerokość karty manewru z trasą, a jego zawartość wypełnia ją (ta sama lewa i prawa krawędź)
            slot.addView(v, FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.TOP or Gravity.START))
        }
        slotBox = slot
        stack.addView(slot, LinearLayout.LayoutParams(top.layoutParams(true).width, (CarDims.SECONDARY_SLOT_HEIGHT_DP * density).toInt()).apply { topMargin = gap })
        stack.addView(alt.view, LinearLayout.LayoutParams(-2, -2).apply { topMargin = gap })
        stack.addView(status.view, LinearLayout.LayoutParams(-2, -2).apply { topMargin = gap })
        root.addView(stack, FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT,
            Gravity.TOP or Gravity.START))
        topStack = stack
        val ribbon = CarCornerRibbon(ctx, density).also { it.onLayoutChanged = { overlayDirty = true } }
        // Przy prawej krawędzi widocznego obszaru, nad panelem prędkości; położenie ustawia placeOverlay
        root.addView(ribbon.view, FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT,
            Gravity.TOP or Gravity.END))
        cornerRibbon = ribbon
        laneRow = lanes
        altCard = alt
        statusBanner = status
        motionGate.reset()
        overlayDirty = true

        pres.setContentView(root)
        pres.show()
        mv.onStart()
        mv.onResume()
        presentation = pres
        mapView = mv
        tripPanel = trip
        curveCard = curve
        hazardPill = hazard
        overlayBox = box
        placeOverlay()

        mv.getMapAsync { m ->
            map = m
            m.uiSettings.isCompassEnabled = false
            // Atrybucja „i” (wymóg licencyjny) w prawym górnym rogu: lewy dół zajmuje panel jazdy
            m.uiSettings.isLogoEnabled = false
            m.uiSettings.attributionGravity = android.view.Gravity.TOP or android.view.Gravity.END
            m.uiSettings.setAttributionMargins(0, (8 * mv.resources.displayMetrics.density).toInt(), (8 * mv.resources.displayMetrics.density).toInt(), 0)
            m.addOnCameraIdleListener { scheduleViewFuel() }
            m.addOnCameraMoveListener { try { placementTick(m) } catch (e: Exception) { logIgnored("CarMapRenderer", e) } }
            m.cameraPosition = CameraPosition.Builder().target(LatLng(52.2297, 21.0122)).zoom(8.0).build()

            loadStyle(m)
        }
    }

    /** Wymuszenie dnia albo nocy z „Trybu testowego ekranu auta”: 0 = według motywu, 1 = dzień, 2 = noc. */
    @Volatile var nightOverride = 0
        set(v) { field = v; nightCache = null; handler.post { lastState?.let { update(it) } } }

    /** Trzy sygnały nocy: wybrany motyw z Ustawień, noc zgłoszona przez hosta Android Auto (null = brak danych) i noc według słońca. */
    private class NightSignals(val theme: String, val hostDark: Boolean?, val sunDark: Boolean)

    private fun nightSignals(): NightSignals {
        val wall = System.currentTimeMillis() / 60_000L * 60_000L   // minuta, jak w MapScreen (rememberMinuteNow)
        val loc = lastState?.location
        val hostDark = try { carContext.isDarkMode } catch (e: Exception) { null }
        val sunDark = CarNight.resolve(
            "auto", wall, loc?.lat, loc?.lon,
            java.util.Calendar.getInstance().apply { timeInMillis = wall }.get(java.util.Calendar.HOUR_OF_DAY)
        )
        return NightSignals(settings().theme, hostDark, sunDark)
    }

    /**
     * Noc na ekranie samochodu (mapa, panele, okna). Jawny motyw z Ustawień („Jasny”/„Ciemny”) wygrywa; w trybie „Auto” noc
     * zgłasza host Android Auto ALBO słońce w miejscu pozycji i dniu roku (patrz [CarNight.carDark]), żeby mapa nie była jasna
     * po zmroku, gdy radio nie zgłasza nocy. Wynik jest w pamięci do 1 s; ustawienia odświeżają się co ok. 5 s, więc zmiana
     * motywu w telefonie dociera do auta po chwili.
     */
    private fun carNight(): Boolean {
        if (nightOverride != 0 && settings().carTestMode) return nightOverride == 2   // po wyłączeniu trybu testowego wymuszenie nie działa
        val now = android.os.SystemClock.uptimeMillis()
        val c = nightCache
        if (c != null && now - nightCacheAt < 1000L) return c
        val sig = nightSignals()
        val v = CarNight.carDark(sig.theme, sig.hostDark, sig.sunDark)
        nightCache = v
        nightCacheAt = now
        return v
    }

    private fun loadStyle(m: MapLibreMap) {
        val night = carNight()
        val styleName = if (night) "dark" else "liberty"
        styleDark = night
        m.setStyle(Style.Builder().fromUri(MapLayers.styleUrl(styleName))) { st ->
            val set = settings(force = true)
            dark = night
            declutterOn = null
            MapStyleTweaks.apply(st, styleName, car = true)
            MapLayers.addAppLayers(st)          // te same warstwy co na telefonie
            applyLook(st)
            TrafficLayer.sync(st, set.tomtomKey, set.showTraffic, MapLayers.ALT_LAYER)
            style = st
            scheduleThemeCheck()
            resetDrawn()
            // Od razu pokaż pojazd w ostatniej znanej pozycji
            carGate.reset()
            follower.refresh()
            lastState?.let { update(it) }
            scheduleViewFuel()
            // Podgląd tras przeżywa przeładowanie stylu albo nową powierzchnię: ustawiamy kadr jeszcze raz
            if (previewRoutes.isNotEmpty()) {
                handler.removeCallbacks(refitPreview)
                handler.postDelayed(refitPreview, 300L)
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

        // Pasek przycisków samochodu (oko, głośnik, X) pływa nad mapą po lewej: nie wchodzimy pod niego
        val leftBase = maxOf(area?.left ?: 0, (80 * density).toInt())
        // O tyle karty przesuwają się w lewo, gdy przyciski hosta są schowane (do zwykłego marginesu przy krawędzi)
        controlsShiftPx = (leftBase - margin).toFloat().coerceAtLeast(0f)
        applyControlsShift(false)
        // Dolny panel: lewy dolny róg widocznego obszaru
        tripPanel?.view?.let { tv ->
            val tl = tv.layoutParams as? FrameLayout.LayoutParams ?: return@let
            tl.leftMargin = leftBase
            tl.bottomMargin = lp.bottomMargin
            // Szkło (jak telefon poziomo): prędkość z limitem po lewej, DO CELU i POZOSTAŁO po prawej, panel na całą szerokość
            tl.rightMargin = if (CockpitMode.glass) margin else 0
            tl.width = if (CockpitMode.glass) FrameLayout.LayoutParams.MATCH_PARENT else FrameLayout.LayoutParams.WRAP_CONTENT
            tv.layoutParams = tl
        }
        stationPrompt?.view?.let { pv ->
            val pl = pv.layoutParams as? FrameLayout.LayoutParams ?: return@let
            pl.rightMargin = (if (area != null && surfaceWidth > 0) surfaceWidth - area.right else 0) + margin
            pl.topMargin = (area?.top ?: 0) + margin
            pv.layoutParams = pl
        }
        idlePanel?.view?.let { iv ->
            val il = iv.layoutParams as? FrameLayout.LayoutParams ?: return@let
            il.leftMargin = leftBase
            il.bottomMargin = lp.bottomMargin
            iv.layoutParams = il
        }
        // Wstęga zakrętów: przy prawej krawędzi widocznego obszaru, od góry (pod atrybucją „i”), najbliższy zakręt na górze
        cornerRibbon?.let { rb ->
            val rl = rb.view.layoutParams as? FrameLayout.LayoutParams ?: return@let
            val rightGap = if (area != null && surfaceWidth > 0) surfaceWidth - area.right else 0
            val topReserve = (area?.top ?: 0) + (56 * density).toInt()
            // Nad dolnym marginesem: ok. 90 dp od dołu widocznego obszaru (kółko prędkości i znak limitu)
            val bottomReserve = (if (area != null && surfaceHeight > 0) surfaceHeight - area.bottom else 0) + margin + (90 * density).toInt()
            rl.rightMargin = rightGap + margin
            rl.topMargin = topReserve
            rl.bottomMargin = 0
            rb.view.layoutParams = rl
            rb.fitHeight(surfaceHeight - topReserve - bottomReserve)   // od góry pod atrybucją; dół zostawia zapas
        }
        // Stos u góry po lewej: karta manewru, pasy, ostrzeżenie o prędkości, pastylka zagrożenia
        topStack?.let { s ->
            val sl = s.layoutParams as? FrameLayout.LayoutParams ?: return@let
            sl.leftMargin = leftBase
            sl.topMargin = margin
            s.layoutParams = sl
        }
        // Wąski układ: z prawej zostaje miejsce na 3 przyciski hosta (ok. 210 dp), karta i slot mają jedną, przyciętą szerokość
        topCard?.let { tc ->
            val right = if (area != null && surfaceWidth > 0) area.right else surfaceWidth
            val avail = right - leftBase - margin - (210 * density).toInt()
            tc.maxWidthPx = if (surfaceWidth > 0 && avail > 0) avail else Int.MAX_VALUE
            slotBox?.let { sb ->
                val lp2 = sb.layoutParams
                val w = tc.layoutParams(true).width
                if (lp2 != null && lp2.width != w) { lp2.width = w; sb.layoutParams = lp2 }
            }
            tc.view.requestLayout()
        }

        // Ostrzeżenie o przekroczeniu prędkości: tej samej szerokości co karta manewru (jak na telefonie)
        warnView?.let { w ->
            val cardW = (topCard?.view?.width ?: 0).takeIf { it > 0 } ?: (270 * density).toInt()
            w.minWidth = cardW
            w.maxWidth = cardW
        }
    }

    /** Wygląd pojazdu i trasy jak na telefonie . */
    private fun applyLook(st: Style) {
        val vehicle = settings().vehicleIcon
        st.addImage("me-puck", when {
            vehicle != "arrow" -> CockpitMarker.vehicle(vehicle, 96)
            else -> CockpitMarker.puck(96)
        })
        val haloHex = MapLayers.puckHex()
        st.getLayer("me-halo")?.setProperties(PropertyFactory.circleColor(haloHex))
        st.getLayer("me-halo-outer")?.setProperties(PropertyFactory.circleColor(haloHex))
            st.getLayer("route-line")?.setProperties(
                PropertyFactory.lineColor(curvyColor()),
                PropertyFactory.lineWidth(routeWidth(10f))
            )
            st.getLayer("route-casing")?.setProperties(
                PropertyFactory.lineColor(if (dark) "#020406" else "#FFFFFF"),
                PropertyFactory.lineWidth(routeWidth(17f))
            )
            st.getLayer("route-glow")?.setProperties(PropertyFactory.lineOpacity(0.18f))
            st.getLayer("route-near-line")?.setProperties(
                PropertyFactory.lineColor(curvyColor()),
                PropertyFactory.lineWidth(routeWidth(10f))
            )
            st.getLayer("route-near-casing")?.setProperties(
                PropertyFactory.lineColor(if (dark) "#020406" else "#FFFFFF"),
                PropertyFactory.lineWidth(routeWidth(17f))
            )
    }

    private val refreshViewFuel = Runnable { loadViewFuel(0) }

    /** Po zatrzymaniu kamery (bez nawigacji) szukamy stacji w kadrze, jak na telefonie. */
    private fun scheduleViewFuel() {
        handler.removeCallbacks(refreshViewFuel)
        handler.removeCallbacks(retryViewFuel)
        if (lastNavigating || !settings().showFuel) {
            if (viewFuel.isNotEmpty()) { viewFuel = emptyList(); lastState?.let { update(it) } }
            return
        }
        handler.postDelayed(refreshViewFuel, 300L)
    }

    private fun loadViewFuel(attempt: Int) {
        val st = style ?: return
        val m = map ?: return
        if (lastNavigating) return
        if (m.cameraPosition.zoom < 12.0) {
            if (viewFuel.isNotEmpty()) { viewFuel = emptyList(); lastState?.let { update(it) } }
            return
        }
        val found = try { PoiSearch.fuelInView(st, m.projection.visibleRegion.latLngBounds) } catch (e: Exception) { emptyList() }
        if (found != viewFuel) { viewFuel = found; lastState?.let { update(it) } }
        // Kafelki mogą jeszcze się doczytywać: druga próba po chwili, gdy pierwsza nic nie znalazła
        if (found.isEmpty() && attempt == 0) handler.postDelayed(retryViewFuel, 900L)
    }

    private val retryViewFuel = Runnable { loadViewFuel(1) }

    /** Po nowym stylu wszystko trzeba narysować od zera. */
    private fun resetDrawn() {
        drawnRoute = null
        gradientStops = null
        farB = -1.0
        drawnRecCount = -1
        drawnManeuver = emptyList()
        carpetOpacity = -1f
        beaconKey = null
        flagKey = null
        navLook = null
        lastFuel = null
        lastCameras = null
        fuelImages.clear()      // nowy styl nie ma obrazów poprzedniego
        overlayDirty = true
    }

    // ---------------------------------------------------------------
    // Odświeżanie (co ok. sekundę w czasie jazdy)
    // ---------------------------------------------------------------

    fun update(state: NavSession.State) {
        // Nawigacja ruszyła w międzyczasie (z telefonu albo z auta): zdejmujemy ofertę wznowienia razem z pytaniem na ekranie
        if (state.navigating && resumeOffer != null) {
            resumeOffer = null
            if (resumePromptActive) dismissStationPrompt()
        }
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
        val navEnded = lastNavigating && !state.navigating
        val navStarted = state.navigating && !lastNavigating
        lastNavigating = state.navigating
        if (navEnded) { cancelHideControls(); setControlsHidden(false) }
        else if (navStarted || needsHideSchedule(state.navigating, controlsHidden, hidePending)) scheduleHideControls()
        if (navEnded) scheduleViewFuel()
        updateOverlay(state)
        val st = style ?: return
        val m = map ?: return
        // Samochód przełączył dzień/noc: ładujemy styl od nowa w nowej palecie
        if (carNight() != styleDark) {
            style = null
            loadStyle(m)
            return
        }
        // W nawigacji mapa auta bez ikon POI i z nazwami tylko głównych dróg (mniej drobiazgów pod trasą)
        if (declutterOn != state.navigating) {
            declutterOn = state.navigating
            MapStyleTweaks.setNavigationDeclutter(st, state.navigating)
        }

        // Trasa: w podglądzie wybrana trasa + alternatywy, w czasie jazdy trasa nawigacji
        val mainRoute = if (previewRoutes.isNotEmpty()) previewRoutes.getOrNull(previewSelected) else state.route
        val mainPoints = mainRoute?.points ?: emptyList()
        if (mainPoints !== drawnRoute) {
            drawnRoute = mainPoints
            gradientStops = null
            farB = -1.0
            st.getSourceAs<GeoJsonSource>(MapLayers.ROUTE_SOURCE)?.setGeoJson(RouteGradient.line(mainRoute))
            val alts = previewRoutes.filterIndexed { i, _ -> i != previewSelected }
            st.getSourceAs<GeoJsonSource>(MapLayers.ALT_SOURCE)?.setGeoJson(
                FeatureCollection.fromFeatures(alts.filter { it.points.size >= 2 }.map {
                    Feature.fromGeometry(LineString.fromLngLats(it.points.map { p -> Point.fromLngLat(p.lon, p.lat) }))
                })
            )
            if (mainRoute != null && mainPoints.size >= 2) computeGradient(st, mainRoute)
        }
        updatePassed(st, state)
        updateRecording(st, state)

        val settings = settings()
        // Stacje jak na telefonie: w nawigacji wzdłuż trasy, poza nią te z kafelków mapy w kadrze
        val fuel = when {
            !settings.showFuel -> emptyList()
            // Dodana stacja ma własną pinezkę: kafelek z nazwą by ją zasłaniał
            state.navigating -> state.fuel.filter { s -> state.stopsAhead.none { Geo.distance(it, s.point) < 60.0 } }
            else -> viewFuel
        }
        if (fuel != lastFuel) {
            lastFuel = fuel
            val used = HashSet<String>()
            st.getSourceAs<GeoJsonSource>(MapLayers.FUEL_SOURCE)?.setGeoJson(
                FeatureCollection.fromFeatures(fuel.map { s ->
                    // Kafelek z nazwą stacji: obraz robimy raz na nazwę
                    val img = "fuel-tile-${s.name}"
                    used.add(img)
                    if (st.getImage(img) == null) st.addImage(img, FuelTile.bitmap(carContext, s.name, CAR_TILE_DENSITY * carScale))
                    fuelImages.add(img)
                    Feature.fromGeometry(Point.fromLngLat(s.point.lon, s.point.lat)).also { f ->
                        f.addStringProperty("name", s.name)
                        f.addStringProperty("img", img)
                    }
                })
            )
            // Przy jeździe po wielu miejscowościach obrazów stacji przybywa: nieużywane (poza bieżącym zestawem) usuwamy
            if (fuelImages.size > FUEL_IMAGE_KEEP) {
                val stale = fuelImages.filter { it !in used }
                stale.forEach { try { st.removeImage(it) } catch (e: Exception) { logIgnored("CarMapRenderer", e) } }
                fuelImages.removeAll(stale.toSet())
            }
        }
        val cameras = if (settings.cameraWarnings) state.cameras else emptyList()
        vehicleAlongM = if (state.navigating) state.progress?.alongM else null
        if (cameras != lastCameras) {
            lastCameras = cameras
            camPts = cameras.map { LatLng(it.point.lat, it.point.lon) }
            camAlong = DoubleArray(cameras.size) { cameras[it].alongM }
            val density = CAR_TILE_DENSITY * carScale
            camFull = cameras.map { CameraTile.ensure(st, carContext, it, density) }
            camBadge = cameras.map { CameraTile.ensureBadge(st, it, density) }
            camSizes = camFull.map { n -> st.getImage(n)?.let { b -> Pair(b.width, b.height) } ?: Pair(0, 0) }
            camBadgeSizes = camBadge.map { n -> st.getImage(n)?.let { b -> Pair(b.width, b.height) } ?: Pair(0, 0) }
            camMode = IntArray(cameras.size)
            camPlacedKey = "-"     // wymusza przebudowanie źródła przy najbliższym rozmieszczeniu
            map?.let { updateCameraTiles(it) }
        }

        // Pojazd w nawigacji: większy, ze stożkiem światła (tylko w wyglądzie Cockpit), jak na telefonie
        if (state.navigating != navLook) {
            navLook = state.navigating
            val k = minOf(carScale, 1.6f)    // marker pojazdu rośnie z ekranem, ale nie przesadnie
            st.getLayer(MapLayers.ME_ARROW_LAYER)?.setProperties(
                PropertyFactory.iconSize((if (state.navigating) 1.35f else 1.05f) * k * CockpitMarker.vehicleScale(settings().vehicleIcon)))
            st.getLayer("me-beam")?.setProperties(
                PropertyFactory.iconSize((if (state.navigating) 1f else 0.7f) * k),
                PropertyFactory.iconOpacity(if (state.navigating) 1f else 0f)
            )
        }
        updateCarpet(st, state)
        updateBeacon(st, state)
        updateDestinationFlag(st, state)

        val loc = state.location
        if (loc == null) {
            st.getSourceAs<GeoJsonSource>(MapLayers.ME_SOURCE)?.setGeoJson(FeatureCollection.fromFeatures(emptyList<Feature>()))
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
            // Zoom i pochylenie dokładnie jak na telefonie: zależne od rodzaju drogi, prędkości i zbliżania się do manewru
            val toNext = state.progress?.distanceToNextM ?: Double.MAX_VALUE
            val toCurve = state.progress?.let { p -> if (p.nextCurve != null) p.distanceToCurveM else null } ?: Double.MAX_VALUE
            val nearest = minOf(toNext, toCurve)
            val roadZoom = navRoadZoom(
                state.speedKmh, state.progress?.speedLimitKmh, toNext, toCurve,
                state.progress?.nextCurve?.verySharp == true, state.lanes,
                state.progress?.nextInstruction?.sign, state.progress?.nextInstruction?.text
            )
            val zoom = (roadZoom + CAR_ZOOM_OFFSET + zoomOffset).coerceIn(12.5, 20.5)
            val tilt = navTilt(state.speedKmh, nearest)
            val extraTop = if (area != null) area.height() * CAR_LOOKAHEAD_PAD else 0.0
            val extraLeft = 0.0   // auto ma własny układ hosta: znacznik ok. 50–55%, tak jak na telefonie (PanelPrefsLogic.landscapeLeftPadding)
            val snap = NavSession.snapToRoute(loc)
            follower.setTarget(
                FollowFrame(snap.lat, snap.lon, NavSession.snappedBearing() ?: state.bearing, zoom, tilt, left + extraLeft, top + extraTop, right,
                    bottom + CAR_TRIP_PANEL_PAD_PX * carScale,
                    moveCamera, along = NavSession.snappedAlong(), routeGen = NavSession.currentRouteGen(),
                    speedMps = (state.speedKmh ?: 0) / 3.6)
            )
        } else {
            // Bez trasy kadr jak w nawigacji: mapa obraca się z kierunkiem jazdy, pochylenie zależy od prędkości, pojazd leży nisko
            // (górny margines jak w nawigacji = więcej drogi przed nim), a zoom idzie z tej samej tabeli dróg co w nawigacji,
            // dodatkowo oddalany od 60 km/h (jak w jeździe swobodnej na telefonie). Przy postoju (szum GPS) zostaje ostatni
            // pewny kierunek.
            if ((state.speedKmh ?: 0) >= 5) idleHeading = state.bearing
            val zoom = (roadClassZoom(state.speedKmh, null, Double.MAX_VALUE) + CAR_ZOOM_OFFSET - PhoneZoom.freeDriveWiden(state.speedKmh) +
                zoomOffset).coerceIn(12.5, 20.5)
            val extraTop = if (area != null) area.height() * CAR_LOOKAHEAD_PAD else 0.0
            follower.setTarget(
                FollowFrame(loc.lat, loc.lon, idleHeading, zoom, navTilt(state.speedKmh, Double.MAX_VALUE), left, top + extraTop, right, bottom,
                    moveCamera, speedMps = (state.speedKmh ?: 0) / 3.6)
            )
        }
    }

    // ---------------------------------------------------------------
    // Trasa, strzałka manewru i latarnia: jak na telefonie, tylko prościej
    // ---------------------------------------------------------------

    /** Gradient krętości liczony w tle; po policzeniu trasa dostaje te same kolory co na telefonie. */
    private fun computeGradient(st: Style, route: RouteResult) {
        val points = route.points
        background.execute {
            val stops = try { RouteCalcCache.get("gradient", route) { RouteGradient.stops(route) } } catch (e: Exception) { return@execute }
            handler.post {
                if (style === st && drawnRoute === points) {
                    gradientStops = stops
                    farB = -1.0
                    applyGradient(st, stops)
                    lastState?.let { updatePassed(st, it) }
                }
            }
        }
    }

    private fun applyGradient(st: Style, stops: List<Pair<Double, Double>>) {
        RouteGradient.apply(st, stops, 1.0, dark, vivid = true)
    }

    /** Czerwona linia nagrywanego przejazdu (jak na telefonie): odświeżana tylko, gdy przybywa punktów nagrania. */
    private var drawnRecCount = -1

    private fun updateRecording(st: Style, state: NavSession.State) {
        val count = if (state.recording) state.recordedCount else 0
        if (count == drawnRecCount) return
        drawnRecCount = count
        MapLayers.setRecordedTrack(st, if (count > 0) NavSession.recordedTrack() else emptyList())
    }

    /**
     * Przejechana część trasy znika natychmiast (jak na telefonie, patrz RouteNear): daleka część (gradient) jest skracana, gdy
     * pojazd przekroczy granicę co 60 m, a krótki odcinek bliski (pojazd → granica) odświeżamy przy każdej klatce ruchu.
     * [alongOverride] = pozycja pojazdu z klatki ruchu (płynniejsza niż odczyt GPS ze stanu).
     */
    private fun updatePassed(st: Style, state: NavSession.State, alongOverride: Double? = null) {
        val near = st.getSourceAs<GeoJsonSource>(MapLayers.PASSED_HEAD_SOURCE) ?: return
        val far = st.getSourceAs<GeoJsonSource>(MapLayers.ROUTE_SOURCE) ?: return
        if (nearStyle !== st) { nearStyle = st; farB = -1.0; nearColor = null }
        val stops = gradientStops
        val route = state.route
        val along = alongOverride ?: state.progress?.alongM
        val active = stops != null && state.navigating && previewRoutes.isEmpty() && route != null &&
            route.points === drawnRoute && route.points.size >= 2 && along != null
        if (!active || stops == null || route == null || along == null) {
            if (nearColor != null) {
                near.setGeoJson(FeatureCollection.fromFeatures(emptyList<Feature>()))
                nearColor = null
            }
            if (farB >= 0.0) {
                farB = -1.0
                drawnRoute = null   // pełna linia wróci przy najbliższej aktualizacji (koniec jazdy albo podgląd tras)
            }
            return
        }
        var cached = carCum
        if (cached == null || cached.first !== route) {
            cached = route to RouteSlices.cumulative(route.points)
            carCum = cached
        }
        val cum = cached.second
        val total = cum.last()
        if (total <= 0.0) return
        val b = RouteNear.boundary(along, total)
        if (b != farB) {
            farB = b
            val pts = RouteSlices.slice(route.points, cum, b, total)
            far.setGeoJson(
                if (pts.size >= 2) FeatureCollection.fromFeature(Feature.fromGeometry(LineString.fromLngLats(pts.map { Point.fromLngLat(it.lon, it.lat) })))
                else FeatureCollection.fromFeatures(emptyList<Feature>())
            )
            if (pts.size >= 2) RouteGradient.apply(st, RouteNear.remapStops(stops, total, b), 1.0, dark, vivid = true)
        }
        val seg = RouteSlices.slice(route.points, cum, along, b)
        if (seg.size >= 2) {
            near.setGeoJson(Feature.fromGeometry(LineString.fromLngLats(seg.map { Point.fromLngLat(it.lon, it.lat) })))
            val color = RouteGradient.solidColorAt(stops, (along + b) / 2.0 / total, dark, true, false)
            if (nearColor != color) {
                nearColor = color
                st.getLayer("route-near-line")?.setProperties(PropertyFactory.lineColor(color))
            }
        } else if (nearColor != null) {
            near.setGeoJson(FeatureCollection.fromFeatures(emptyList<Feature>()))
            nearColor = null
        }
    }

    /** Strzałka manewru „jak farba na asfalcie”: wyłania się z drogi od ok. 320 m do skrętu (jak na telefonie). */
    private fun updateCarpet(st: Style, state: NavSession.State) {
        val line = if (state.navigating && previewRoutes.isEmpty()) state.maneuverLine else emptyList()
        val src = st.getSourceAs<GeoJsonSource>(MapLayers.MAN_LINE_SOURCE) ?: return
        if (line != drawnManeuver) {
            drawnManeuver = line
            carpetOpacity = -1f
            if (line.size < 2) {
                src.setGeoJson(ManeuverCarpet.empty())
            } else {
                src.setGeoJson(ManeuverCarpet.build(line))
                val lat = line.first().lat
                (st.getLayer("man-soft") as? LineLayer)?.setProperties(
                    PropertyFactory.lineWidth(ManeuverCarpet.widthExpr(ManeuverCarpet.SOFT_W, lat, ManeuverCarpet.SOFT_MIN_PX)))
                (st.getLayer("man-core") as? LineLayer)?.setProperties(
                    PropertyFactory.lineWidth(ManeuverCarpet.widthExpr(ManeuverCarpet.BODY_W, lat, ManeuverCarpet.BODY_MIN_PX)))
            }
        }
        if (line.size < 2) return
        val appear = ((320.0 - (state.progress?.distanceToNextM ?: 1000.0)) / 120.0).coerceIn(0.0, 1.0).toFloat()
        if (kotlin.math.abs(appear - carpetOpacity) <= 0.02f) return
        carpetOpacity = appear
        (st.getLayer("man-soft") as? LineLayer)?.setProperties(PropertyFactory.lineOpacity(appear))
        (st.getLayer("man-core") as? LineLayer)?.setProperties(PropertyFactory.lineOpacity(appear))
        (st.getLayer("man-head-soft") as? LineLayer)?.setProperties(PropertyFactory.lineOpacity(0.40f * appear))
        (st.getLayer("man-head-edge") as? LineLayer)?.setProperties(PropertyFactory.lineOpacity(0.93f * appear))
        (st.getLayer("man-head-fill") as? FillLayer)?.setProperties(PropertyFactory.fillOpacity(0.93f * appear))
    }

    /**
     * Latarnia przy bieżącym skręcie, opisująca manewr PO nim: ikona, odległość między skrętami i ulica
     * (w stylu klasycznym zostaje dymek z nazwą ulicy). Te same teksty i ten sam rysunek co na telefonie.
     */
    private fun updateBeacon(st: Style, state: NavSession.State) {
        val src = st.getSourceAs<GeoJsonSource>(MapLayers.NEXT_STREET_SOURCE) ?: return
        val p = state.progress
        val thenInstr = p?.thenInstruction?.takeIf { it.sign != Sign.CONTINUE && it.sign != Sign.FINISH }
        val dist = beaconDistanceRounded(p?.thenDistanceM)
        val nextPoint = state.turnArrows.firstOrNull()?.first
        val street = beaconStreetOf(thenInstr)
        val showBeacon = thenInstr != null && dist != null
        val active = state.navigating && previewRoutes.isEmpty() && nextPoint != null && (street != null || showBeacon)
        // Latarnia stoi z boku drogi, po stronie przeciwnej do skrętu (trasa idzie w stronę skrętu), żeby nie zasłaniać
        // nawigacji. Gdy po tej stronie brakuje miejsca na ekranie, przechodzi na drugą.
        var side = 1
        val turn = p?.nextInstruction?.sign
        val turnsLeft = turn != null && turn in LEFT_SIGNS
        side = if (turnsLeft) 1 else -1
        if (active && showBeacon) {
            val m = map
            val mv = mapView
            if (m != null && mv != null && nextPoint != null) {
                val est = mv.width * 0.22f   // przybliżona szerokość latarni
                // Strona przeciwna do skrętu, ale zawsze poza linią dalszej trasy
                side = beaconPlacement.side(m, state.route, nextPoint, turnsLeft, mv.width, est, est * 0.5f)
            }
        }
        val key = if (!active) "-" else
            "${thenInstr?.sign}|${rampKind(thenInstr?.text, thenInstr?.sign ?: Int.MIN_VALUE)}|$dist|$street|${nextPoint?.lat},${nextPoint?.lon}|$dark|$showBeacon|$side"
        if (key == beaconKey) return
        beaconKey = key
        if (!active || nextPoint == null) {
            src.setGeoJson(FeatureCollection.fromFeatures(emptyList<Feature>()))
            return
        }
        val img = if (showBeacon && thenInstr != null && dist != null) {
            ManeuverIcons.beacon(thenInstr.sign, rampKind(thenInstr.text, thenInstr.sign), beaconDistanceText(dist), street, dark, CAR_BEACON_DENSITY * carScale, side, boost = 1.0f)
        } else if (street != null) {
            ManeuverIcons.streetLabel(street, dark, CAR_BEACON_DENSITY * carScale)
        } else {
            src.setGeoJson(FeatureCollection.fromFeatures(emptyList<Feature>()))
            return
        }
        st.addImage("next-street-img", img)
        beaconLatLng = LatLng(nextPoint.lat, nextPoint.lon)
        beaconSideNow = side
        beaconEstW = (mapView?.width ?: 0) * 0.15f
        beaconHiddenNow = false
        st.getLayer("next-street")?.setProperties(PropertyFactory.visibility(Property.VISIBLE))
        src.setGeoJson(Feature.fromGeometry(Point.fromLngLat(nextPoint.lon, nextPoint.lat)).also {
            it.addStringProperty("anchor", if (!showBeacon) "bottom-left" else if (side == 1) "bottom-left" else "bottom-right")
        })
    }

    /** Flaga mety w punkcie końcowym trasy (w nawigacji i w podglądzie trasy), jak na telefonie. */
    private fun updateDestinationFlag(st: Style, state: NavSession.State) {
        val dest = (if (state.navigating) state.route else previewRoutes.firstOrNull())?.points?.lastOrNull()
        val vias = if (state.navigating) state.stopsAhead.map { p -> Waypoint(p, state.waypoints.firstOrNull { it.point == p }?.label ?: "") } else emptyList()
        val key = (dest?.let { "${it.lat},${it.lon}" } ?: "-") + "|" + vias.joinToString(";") { "${it.point.lat},${it.point.lon}" }
        if (key == flagKey) return
        flagKey = key
        // Cel: flaga; dodana stacja: pinezka z dystrybutorem; inne punkty pośrednie: pinezki z numerem
        st.getSourceAs<GeoJsonSource>(MapLayers.WAYPOINT_SOURCE)?.setGeoJson(WaypointMarkers.collection(null, vias, dest))
    }

    /** Jedna klatka ruchu: przesuwa znacznik pojazdu i kamerę mapy. */
    private fun onCarFrame(f: FollowFrame) {
        style?.let { st ->
            // Pozycja i kierunek w jednej aktualizacji (kierunek jako właściwość „b” punktu, warstwa obraca strzałkę sama)
            st.getSourceAs<GeoJsonSource>(MapLayers.ME_SOURCE)?.setGeoJson(
                Feature.fromGeometry(Point.fromLngLat(f.lon, f.lat)).also { it.addNumberProperty("b", f.bearing) }
            )
            MapStyleTweaks.setBuildings(st, f.tilt > 1.0 && !liteMode)
            lastState?.let { updatePassed(st, it, f.along) }   // przejechana trasa znika razem z ruchem pojazdu, bez opóźnienia
        }
        val m = map ?: return
        if (f.moveCamera) {
            m.moveCamera(
                CameraUpdateFactory.newCameraPosition(
                    CameraPosition.Builder()
                        .target(LatLng(f.lat, f.lon))
                        .zoom(f.zoom).tilt(f.tilt).bearing(if (f.northUp) 0.0 else f.bearing)
                        .padding(f.padLeft, f.padTop, f.padRight, f.padBottom)
                        .build()
                )
            )
        }
        placementTick(m)
    }

    /**
     * Płytki fotoradarów i latarnię przeliczamy tylko po realnym ruchu kamery (>1 px, obrót, zoom, pochylenie)
     * albo gdy zmieniły się karty i obszar widoczny (overlayDirty): postój nie kosztuje rzutowania punktów co klatkę.
     * Wołane z klatki ruchu i z odbiornika ruchu kamery (gesty, przybliżanie przyciskami, animacje).
     */
    private fun placementTick(m: MapLibreMap) {
        val cp = m.cameraPosition
        val target = cp.target
        val moved = target != null && motionGate.changed(target.latitude, target.longitude, cp.zoom, cp.bearing, cp.tilt)
        if (moved || overlayDirty) {
            overlayDirty = false
            updateCameraTiles(m)
            updateBeaconVisibility(m)
        }
    }

    /** Latarnia „Potem …” chowa się, gdy wypada pod kartą (manewr, panel, pasy) albo poza ekranem: nigdy ucięta. */
    private fun updateBeaconVisibility(m: MapLibreMap) {
        val st = style ?: return
        val mv = mapView ?: return
        val bp = beaconLatLng ?: return
        val p = m.projection.toScreenLocation(bp)
        val w = beaconEstW.takeIf { it > 0f } ?: return
        val h = w * 0.36f
        val left = if (beaconSideNow == 1) p.x else p.x - w
        val rect = android.graphics.RectF(left, p.y - h, left + w, p.y)
        val origin = IntArray(2).also { mv.getLocationInWindow(it) }
        val pad = if (beaconHiddenNow) 16f * mv.resources.displayMetrics.density else 0f   // histereza: wraca dopiero z zapasem
        val under = listOfNotNull(topCard?.view, altCard?.view, statusBanner?.view, tripPanel?.view, curveCard?.view, cornerRibbon?.view, laneRow?.view, warnView, hazardPill?.view)
            .filter { it.visibility == View.VISIBLE && it.width > 0 }
            .any { v ->
                val l = IntArray(2).also { v.getLocationInWindow(it) }
                val cx0 = l[0] - origin[0] - pad; val cy0 = l[1] - origin[1] - pad
                rect.intersects(cx0, cy0, l[0] - origin[0] + v.width + pad, l[1] - origin[1] + v.height + pad)
            }
        val off = rect.left < 0f || rect.right > mv.width || rect.top < 0f || p.y > mv.height
        val hide = under || off
        if (hide != beaconHiddenNow) {
            beaconHiddenNow = hide
            st.getLayer("next-street")?.setProperties(PropertyFactory.visibility(if (hide) Property.NONE else Property.VISIBLE))
        }
    }

    /**
     * Rozmieszcza fotoradary na mapie tak, żeby żaden nie był ucięty ani zasłonięty przez kartę:
     *  - pełna plakietka („Fotoradar 70”), gdy mieści się w widoku obok kart;
     *  - w przeciwnym razie wąska odznaka (aparat + limit), która mieści się wyżej na ekranie niż plakietka;
     *  - ani jedno, ani drugie: ukryty. Znaczniki zawsze stoją dokładnie na radarze (nigdy nie „pływają” po ekranie),
     *    a zmiana trybu ma histerezę, więc nie migają.
     */
    private fun updateCameraTiles(m: MapLibreMap) {
        val st = style ?: return
        val mv = mapView ?: return
        val src = st.getSourceAs<GeoJsonSource>(MapLayers.CAMERA_SOURCE) ?: return
        if (camPts.isEmpty()) {
            if (camPlacedKey.isNotEmpty()) { camPlacedKey = ""; src.setGeoJson(FeatureCollection.fromFeatures(emptyList<Feature>())) }
            return
        }
        val origin = IntArray(2).also { mv.getLocationInWindow(it) }
        val cards = listOfNotNull(topCard?.view, altCard?.view, statusBanner?.view, tripPanel?.view, curveCard?.view, cornerRibbon?.view, laneRow?.view, warnView, hazardPill?.view)
            .filter { it.visibility == View.VISIBLE && it.width > 0 }
            .map { v ->
                val l = IntArray(2).also { v.getLocationInWindow(it) }
                CameraPlacement.Box(l[0] - origin[0], l[1] - origin[1], l[0] - origin[0] + v.width, l[1] - origin[1] + v.height)
            }
        val margin = (8 * carScale * 2).toInt()
        val keyParts = ArrayList<String>()
        val feats = ArrayList<Feature>()
        camPts.indices.forEach { i ->
            val (w, h) = camSizes.getOrNull(i) ?: return@forEach
            val (bw, bh) = camBadgeSizes.getOrNull(i) ?: return@forEach
            if (w == 0 || bw == 0) return@forEach
            // Okno wokół pojazdu: dalekich i dawno minionych radarów nie rzutujemy w każdej klatce
            if (!CameraPlacement.inWindow(camAlong.getOrElse(i) { 0.0 }, vehicleAlongM)) { camMode[i] = 0; return@forEach }
            val p = m.projection.toScreenLocation(camPts[i])
            if (p.y > mv.height) return@forEach        // już za nami
            val mode = CameraPlacement.chooseMode(
                p.x, p.y, w, h, bw, bh, camMode.getOrNull(i) ?: 0, mv.width, mv.height, cards, margin
            )
            camMode[i] = mode
            if (mode == CameraPlacement.MODE_HIDDEN) return@forEach
            keyParts.add("$i:$mode")
            // Zawsze dokładnie na miejscu radaru (zakotwiczone w świecie, bez przesuwania po ekranie)
            feats.add(Feature.fromGeometry(Point.fromLngLat(camPts[i].longitude, camPts[i].latitude)).also {
                it.addStringProperty("img", if (mode == 1) camFull[i] else camBadge[i])
            })
        }
        val key = keyParts.joinToString("|")
        if (key == camPlacedKey) return
        camPlacedKey = key
        src.setGeoJson(FeatureCollection.fromFeatures(feats))
    }

    /** Droga i miejscowość z cech kafli pod pojazdem (co ok. 1,5 s) oraz limit z serwera; zmiana odświeża panel. */
    private fun refreshFreeDrive(state: NavSession.State) {
        val loc = state.location ?: return
        val nowUp = android.os.SystemClock.uptimeMillis()
        var next = freeInfo
        val density = mapView?.resources?.displayMetrics?.density ?: 1f
        val limitChanged = limitSource.onLocation(loc, state.speedKmh, state.online, nowUp) { onLimitChanged() }
        if (limitChanged || next.limitKmh != limitSource.limitKmh) next = next.copy(limitKmh = limitSource.limitKmh)
        val m = map
        if (m != null && style != null && nowUp - freeQueryAt >= 1500L) {
            freeQueryAt = nowUp
            try {
                val read = readFreeDriveMap(m, loc, density, mapView?.width?.toFloat() ?: 0f, mapView?.height?.toFloat() ?: 0f)
                // Gdy w kadrze nie ma żadnej nazwy, zostaje ostatnia znana (zamiast migania panelu)
                next = next.copy(road = read.road, place = read.place ?: next.place)
            } catch (e: Exception) {
                // chwilowy błąd zapytania do mapy: panel zostaje ze starymi wartościami
            }
        }
        if (next != freeInfo) {
            freeInfo = next
            handler.post { lastState?.let { idlePanel?.update(it, !carNight(), freeInfo) } }
        }
    }

    private fun onLimitChanged() {
        freeInfo = freeInfo.copy(limitKmh = limitSource.limitKmh)
        lastState?.let { idlePanel?.update(it, !carNight(), freeInfo) }
    }

    private fun updateOverlay(state: NavSession.State) {
        val limit = state.progress?.speedLimitKmh
        val speed = state.speedKmh
        // Jasny panel albo ciemny: to samo ustawienie co na telefonie
        // Panele: ciemne w nocy, jasne w dzień (zgodnie z mapą), niezależnie od wyglądu paneli na telefonie
        val light = !carNight()
        // Styl graficzny z Ustawień (Android Auto może działać bez uruchomionego ekranu telefonu).
        // Globalnego CockpitMode.light nie ruszamy: auto ma własny dzień/noc, a widoki auta dostają [light] wprost,
        // więc nie przestawiamy palety telefonu.
        val uiStyle = settings(force = false).uiStyle
        CockpitMode.applyStyle(uiStyle)
        // Styl graficzny zmieniony w Ustawieniach przy podłączonym aucie: przeładuj mapę (paleta, warstwy, obrazy)
        if (appliedUiStyle != uiStyle) {
            val first = appliedUiStyle == null
            appliedUiStyle = uiStyle
            if (!first) map?.let { loadStyle(it) }
        }
        if (CockpitMode.glass) {
            // Szkło bez okienek: cienie pod tekstem we wszystkich elementach HUD (nowe widoki, np. sloty wstęgi, też je dostaną)
            val dens = topStack?.resources?.displayMetrics?.density ?: carScale
            listOf(topCard?.view, altCard?.view, tripPanel?.view, curveCard?.view, cornerRibbon?.view, idlePanel?.view,
                warnView, statusBanner?.view).forEach { it?.applyGlassTextShadow(light, dens) }
        }
        overlayDirty = true     // karty mogły zmienić rozmiar albo widoczność: ponowne rozmieszczenie płytek
        topCard?.update(state, light)
        altCard?.update(state, light)
        // Komunikat sesji (z wygaszaniem po stronie auta), brak GPS, brak sieci, problem z usługą w tle
        val nowMs = android.os.SystemClock.uptimeMillis()
        val visibleMsg = messageFader.visible(state.message ?: NavForegroundService.issue.value, nowMs)
        val banner = mapProblem?.let { CarBanner(it, CarBannerKind.MESSAGE) }
            ?: CarStatusPicker.pick(if (state.navigating) visibleMsg else null, state.navigating, state.gpsStale, state.online, liteMode)
        statusBanner?.update(banner, light, (420 * (topStack?.resources?.displayMetrics?.density ?: carScale)).toInt())
        handler.removeCallbacks(statusRefresh)
        if (visibleMsg != null) handler.postDelayed(statusRefresh, messageFader.remainingMs(nowMs) + 50L)
        // W podglądzie tras panel z wariantami zajmuje lewą stronę, więc karta „Dokąd jedziemy?” wystawałaby zza niego
        topCard?.view?.visibility = if (previewRoutes.isEmpty()) View.VISIBLE else View.GONE
        tripPanel?.update(state, light)
        if (state.navigating) {
            if (freeInfo != FreeDriveInfo()) { freeInfo = FreeDriveInfo(); limitSource.reset() }
            handler.removeCallbacks(freeTick)
        } else {
            refreshFreeDrive(state)
            handler.removeCallbacks(freeTick)
            handler.postDelayed(freeTick, 2000L)
        }
        idlePanel?.update(state, light, freeInfo)
        curveCard?.update(state, light)
        cornerRibbon?.update(state, light)
        // Wstęga pokazuje zakręty, więc karta serii zakrętów po lewej jest wtedy zbędna: chowamy ją całkowicie
        if (cornerRibbon?.view?.visibility == View.VISIBLE) curveCard?.view?.visibility = View.GONE
        // Zdecydowanie za szybko: ponad 20 km/h powyżej limitu
        warnView?.let {
            val tooFarOver = limit != null && speed != null && speed > limit + 20
            val show = state.navigating && tooFarOver
            it.visibility = if (show) View.VISIBLE else View.GONE
            it.text = "Jedziesz zdecydowanie za szybko"
            edgeGlow?.strength = if (light) 0.6f else 1f
            edgeGlow?.setActive(show && !liteMode)
            // Karta manewru zmienia wysokość (dłuższe nazwy ulic), więc baner ustawiamy pod nią po jej pomiarze
            if (show) it.post { placeOverlay() }
        }
        // Pasy ruchu przed manewrem i ostrzeżenie o zagrożeniu (fotoradar, odcinek, korek): jak na telefonie.
        // Zakręty pokazuje karta serii zakrętów.
        laneRow?.update(state, light)
        hazardPill?.update(state, light)
        // Slot pod kartą pokazuje jedno naraz: pasy > zagrożenie > zakręt > uwaga (reszta chowa się, układ się nie przesuwa)
        val shown = listOfNotNull(laneRow?.view, hazardPill?.view, curveCard?.view, topCard?.noteView)
            .firstOrNull { it.visibility == View.VISIBLE }
        for (v in listOfNotNull(laneRow?.view, hazardPill?.view, curveCard?.view, topCard?.noteView)) {
            if (v !== shown && v.visibility == View.VISIBLE) v.visibility = View.GONE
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
        // Jawnie bearing=0 i tilt=0: przy pochylonej kamerze jazdy domyślne dopasowanie liczyło środek z perspektywy
        // i lądowało daleko od trasy (w teście przegląd pokazał jezioro we Francji zamiast trasy w Holandii)
        m.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds, 0.0, 0.0, left, top, right, bottom), 800)
    }

    private fun destroyMap() {
        follower.stop()
        // Odroczone zadania (powiadomienie o stacji, ponowne dopasowanie kadru, autowyśrodkowanie, odświeżenie paska stanu)
        // nie mogą odpalić się na widokach, których już nie ma
        handler.removeCallbacksAndMessages(null)
        hidePending = false   // odliczanie do schowania przycisków zaplanuje od nowa najbliższy update()
        // Animacje widoków zatrzymujemy przed zerowaniem referencji, inaczej żyłyby dalej bez ekranu
        tripPanel?.release()
        hazardPill?.release()
        cornerRibbon?.release()
        edgeGlow?.release()
        stationPrompt?.hide()
        promptStation = null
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
        resetDrawn()
        topCard = null
        tripPanel = null
        curveCard = null
        cornerRibbon = null
        hazardPill = null
        laneRow = null
        topStack = null
        overlayBox = null
        warnView = null
        edgeGlow = null
        stationPrompt = null
        idlePanel = null
        handler.removeCallbacks(freeTick)
        limitSource.reset()
        freeInfo = FreeDriveInfo()
        altCard = null
        statusBanner = null
        beaconLatLng = null
        // Autowyśrodkowanie poszło razem z zadaniami: nowa powierzchnia startuje w trybie jazdy
        following = true
        zoomOffset = 0.0
    }
}
