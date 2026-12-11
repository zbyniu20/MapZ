package com.MapZ.app

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import androidx.car.app.CarAppService
import androidx.car.app.CarContext
import androidx.car.app.CarToast
import androidx.car.app.Screen
import androidx.car.app.ScreenManager
import androidx.car.app.Session
import androidx.car.app.constraints.ConstraintManager
import androidx.car.app.model.Action
import androidx.car.app.model.ActionStrip
import androidx.car.app.model.CarColor
import androidx.car.app.model.CarIcon
import androidx.car.app.model.MessageTemplate
import android.text.SpannableString
import android.text.Spanned
import androidx.car.app.model.Distance
import androidx.car.app.model.DistanceSpan
import androidx.car.app.model.DurationSpan
import androidx.car.app.model.ItemList
import androidx.car.app.model.ListTemplate
import androidx.car.app.model.Row
import androidx.car.app.model.SearchTemplate
import androidx.car.app.model.Template
import androidx.car.app.navigation.model.MessageInfo
import androidx.car.app.navigation.model.NavigationTemplate
import androidx.car.app.navigation.model.PlaceListNavigationTemplate
import androidx.car.app.navigation.model.RoutePreviewNavigationTemplate
import androidx.car.app.navigation.model.RoutingInfo
import androidx.car.app.validation.HostValidator
import androidx.core.graphics.drawable.IconCompat
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

// =====================================================================
// Android Auto: wejście do aplikacji w samochodzie
// =====================================================================

class MotoCarAppService : CarAppService() {
    // Aplikacja prywatna: pozwalamy na połączenie z każdym systemem Android Auto
    // Wersja debugowalna (Android Studio, DHU): każdy host. Wersja wydana (Play, „fast”): tylko znane hosty
    // Android Auto z listy dołączonej do biblioteki, żeby obca aplikacja nie mogła podpiąć się pod usługę.
    override fun createHostValidator(): HostValidator =
        if ((applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE) != 0) {
            HostValidator.ALLOW_ALL_HOSTS_VALIDATOR
        } else {
            HostValidator.Builder(applicationContext)
                .addAllowedHosts(androidx.car.app.R.array.hosts_allowlist_sample)
                .build()
        }

    override fun onCreateSession(): Session = MotoCarSession()
}

class MotoCarSession : Session() {

    lateinit var renderer: CarMapRenderer
        private set
    private var sync: CarNavigationSync? = null

    override fun onCreateScreen(intent: Intent): Screen {
        NavSession.init(carContext)
        renderer = CarMapRenderer(carContext)
        lifecycle.addObserver(renderer)
        lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onStart(owner: LifecycleOwner) = NavSession.setCarVisible(true)
            override fun onStop(owner: LifecycleOwner) = NavSession.setCarVisible(false)
        })
        // Stan nawigacji dla hosta (manewr, czas, koniec jazdy) i mapy: na poziomie sesji, nie pojedynczego ekranu
        sync = CarNavigationSync(carContext, renderer, this)
        val root = NavCarScreen(carContext, renderer)
        // Start z intencji nawigacji (np. „Nawiguj do…” z asystenta): ekran mapy pod spodem, na wierzchu podgląd trasy,
        // żeby „Wstecz” wracało na mapę. Ekrany wrzucone tu na stos trafiają pod zwracany ekran.
        screenForIntent(intent)?.let { carContext.getCarService(ScreenManager::class.java).push(root); return it }
        // Przerwana jazda (rozłączenie telefonu, restart radia, ubity proces): pytamy od razu, czy kontynuować do celu
        // Pytanie jako mała karta w rogu mapy, nie pełnoekranowe okno
        NavSession.pendingResume()?.let { renderer.offerResume(it) }
        return root
    }

    /** Kolejna intencja nawigacji przy działającej aplikacji: wracamy na mapę i otwieramy podgląd trasy. */
    override fun onNewIntent(intent: Intent) {
        val screen = screenForIntent(intent) ?: return
        val sm = carContext.getCarService(ScreenManager::class.java)
        sm.popToRoot()
        sm.push(screen)
    }

    override fun onCarConfigurationChanged(newConfiguration: android.content.res.Configuration) {
        // Dzień/noc samochodu: mapa i karty przeliczają motyw
        if (::renderer.isInitialized) renderer.onCarConfigurationChanged()
    }

    /** Ekran dla intencji [CarContext.ACTION_NAVIGATE] z adresem `geo:` albo null, gdy to nie nasz cel. */
    private fun screenForIntent(intent: Intent): Screen? {
        if (intent.action != CarContext.ACTION_NAVIGATE) return null
        val target = GeoUri.fromIntent(intent) ?: return null
        val place = target.toPlace()
        return when {
            place != null -> CarRoutePreviewScreen(carContext, renderer, place)
            // Sam adres tekstowy: otwieramy wyszukiwarkę z wpisanym tekstem (nie zgadujemy pierwszego trafienia)
            !target.query.isNullOrBlank() -> CarSearchScreen(carContext, renderer, target.query)
            else -> null
        }
    }
}

// =====================================================================
// Wspólne drobiazgi
// =====================================================================

/** Najwięcej pozycji na liście, ile pozwala system samochodu. */
private fun listLimit(carContext: CarContext): Int = try {
    carContext.getCarService(ConstraintManager::class.java)
        .getContentLimit(ConstraintManager.CONTENT_LIMIT_TYPE_LIST)
} catch (e: Exception) {
    6
}

internal fun carDistance(meters: Double): Distance =
    if (meters < 1000) {
        Distance.create(((meters / 10).toInt() * 10).toDouble(), Distance.UNIT_METERS)
    } else {
        Distance.create(meters / 1000.0, Distance.UNIT_KILOMETERS_P1)
    }

/** Proste ikonki przycisków mapy (+, −, środek, cała trasa) rysowane w pamięci. */
private object CarIcons {
    private val cache = mutableMapOf<String, CarIcon>()

    fun get(kind: String): CarIcon = cache.getOrPut(kind) {
        val size = 96
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        val s = size.toFloat()
        // Dwa przebiegi: najpierw ciemny, szerszy obrys (ikona odcina się od szarego i od jasnego kółka hosta, w obu motywach),
        // potem biała, pogrubiona ikona. Jedna siatka dla wszystkich ikon: pole robocze 0,2–0,8, linia 0,12
        for (pass in 0..1) {
        val halo = pass == 0
        val extra = if (halo) size * 0.07f else 0f
        p.color = if (halo) android.graphics.Color.argb(210, 0, 0, 0) else android.graphics.Color.WHITE
        p.style = Paint.Style.STROKE
        p.strokeWidth = size * 0.12f + extra
        when (kind) {
            "plus" -> {
                c.drawLine(s * 0.25f, s / 2, s * 0.75f, s / 2, p)
                c.drawLine(s / 2, s * 0.25f, s / 2, s * 0.75f, p)
            }
            "minus" -> c.drawLine(s * 0.25f, s / 2, s * 0.75f, s / 2, p)
            "fuel" -> {
                c.drawRect(s * 0.22f, s * 0.2f, s * 0.6f, s * 0.8f, p)
                c.drawLine(s * 0.6f, s * 0.35f, s * 0.8f, s * 0.45f, p)
                c.drawLine(s * 0.8f, s * 0.45f, s * 0.8f, s * 0.75f, p)
            }
            "places" -> {   // pinezka: miejsca po drodze (paliwo, kawa, parking, WC, sklep)
                c.drawCircle(s / 2, s * 0.4f, s * 0.19f, p)
                c.drawLine(s * 0.36f, s * 0.54f, s / 2, s * 0.8f, p)
                c.drawLine(s * 0.64f, s * 0.54f, s / 2, s * 0.8f, p)
                p.style = Paint.Style.FILL
                c.drawCircle(s / 2, s * 0.4f, s * 0.06f, p)
            }
            "mute", "unmute" -> {
                c.drawRect(s * 0.2f, s * 0.4f, s * 0.35f, s * 0.6f, p)
                c.drawLine(s * 0.35f, s * 0.4f, s * 0.55f, s * 0.25f, p)
                c.drawLine(s * 0.55f, s * 0.25f, s * 0.55f, s * 0.75f, p)
                c.drawLine(s * 0.35f, s * 0.6f, s * 0.55f, s * 0.75f, p)
                if (kind == "mute") c.drawLine(s * 0.7f, s * 0.35f, s * 0.85f, s * 0.65f, p)
                else c.drawLine(s * 0.7f, s * 0.3f, s * 0.7f, s * 0.7f, p)
            }
            "close" -> {
                c.drawLine(s * 0.3f, s * 0.3f, s * 0.7f, s * 0.7f, p)
                c.drawLine(s * 0.7f, s * 0.3f, s * 0.3f, s * 0.7f, p)
            }
            "center" -> {
                c.drawCircle(s / 2, s / 2, s * 0.26f, p)
                p.style = Paint.Style.FILL
                c.drawCircle(s / 2, s / 2, s * 0.09f, p)
            }
            "home" -> {   // domek: dach i ściany
                p.strokeJoin = Paint.Join.ROUND
                c.drawLine(s * 0.18f, s * 0.5f, s * 0.5f, s * 0.2f, p)
                c.drawLine(s * 0.5f, s * 0.2f, s * 0.82f, s * 0.5f, p)
                c.drawRect(s * 0.28f, s * 0.5f, s * 0.72f, s * 0.8f, p)
            }
            "work" -> {   // teczka z rączką
                c.drawRect(s * 0.18f, s * 0.38f, s * 0.82f, s * 0.78f, p)
                c.drawRect(s * 0.38f, s * 0.22f, s * 0.62f, s * 0.38f, p)
            }
            "loop" -> {   // dwie strzałki w kółku (powtórz / pętla), nie litera „C”
                val cx = s / 2
                val cy = s / 2
                val r = s * 0.28f   // zewnętrzny zasięg ok. 0,8 jak reszta ikon (łuk + grot)
                val box = android.graphics.RectF(cx - r, cy - r, cx + r, cy + r)
                for (start in floatArrayOf(200f, 20f)) {
                    c.drawArc(box, start, 120f, false, p)
                    // grot na końcu łuku: styczna zgodna z kierunkiem rysowania (zgodnie z ruchem wskazówek)
                    val end = Math.toRadians((start + 120f).toDouble())
                    val px = cx + r * Math.cos(end).toFloat()
                    val py = cy + r * Math.sin(end).toFloat()
                    val tx = -Math.sin(end).toFloat()
                    val ty = Math.cos(end).toFloat()
                    val nx = Math.cos(end).toFloat()
                    val ny = Math.sin(end).toFloat()
                    val len = s * 0.15f
                    c.drawLine(px, py, px - tx * len + nx * len * 0.7f, py - ty * len + ny * len * 0.7f, p)
                    c.drawLine(px, py, px - tx * len - nx * len * 0.7f, py - ty * len - ny * len * 0.7f, p)
                }
            }
            "more" -> {   // trzy kropki: pokaż schowane przyciski
                p.style = Paint.Style.FILL
                for (i in -1..1) c.drawCircle(s / 2 + i * s * 0.22f, s / 2, s * 0.075f, p)
            }
            "blank" -> {   // prawie niewidoczna kropka: pusta bitmapa bywa odrzucana przez host
                p.style = Paint.Style.FILL
                p.color = android.graphics.Color.argb(24, 255, 255, 255)
                c.drawCircle(s / 2, s / 2, s * 0.03f, p)
            }
            else -> { // cała trasa: kręta ścieżka z początkiem (kółko) i metą (pełna kropka)
                val path = android.graphics.Path().apply {
                    moveTo(s * 0.27f, s * 0.62f)
                    cubicTo(s * 0.27f, s * 0.38f, s * 0.73f, s * 0.62f, s * 0.73f, s * 0.38f)
                }
                c.drawPath(path, p)
                // Początek: puste kółko (obrys cieńszy), meta: pełna kropka, więc da się je odróżnić
                p.strokeWidth = size * 0.07f + extra
                c.drawCircle(s * 0.27f, s * 0.74f, s * 0.10f, p)
                p.style = Paint.Style.FILL
                c.drawCircle(s * 0.73f, s * 0.27f, s * 0.10f + extra / 2, p)
            }
        }
        }   // koniec przebiegów
        CarIcon.Builder(IconCompat.createWithBitmap(bmp)).build()
    }
}

// =====================================================================
// Ekran nawigacji w samochodzie
// =====================================================================

class NavCarScreen(carContext: CarContext, private val renderer: CarMapRenderer) : SafeScreen(carContext) {

    private var state = NavSession.state.value

    init {
        // Stuknięcie w stację na mapie: pytamy, czy dodać ją do trasy (tylko w trakcie nawigacji)
        renderer.onFuelTap = { st ->
            if (NavSession.state.value.navigating) renderer.showStationPrompt(st)
        }
        // Ręczna kamera (gest, „cała trasa”) zamienia przycisk „cała trasa” na „wyśrodkuj” i z powrotem
        renderer.onFollowingChanged = { invalidate() }
        // Przyciski chowają się w czasie nawigacji po kilku sekundach bez dotyku i wracają po dotknięciu ekranu
        renderer.onControlsChanged = { invalidate() }
        lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onDestroy(owner: LifecycleOwner) {
                renderer.onFollowingChanged = null
                renderer.onControlsChanged = null
            }
        })

        // Stan dla hosta i mapy obsługuje sesja ([CarNavigationSync]); ten ekran odświeża tylko własny szablon
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                NavSession.state.collect { newState ->
                    // Szablon zależy tylko od tych dwóch pól; odświeżanie go przy każdym odczycie GPS (kilka razy na sekundę)
                    // przekraczało limit hosta Android Auto i gubiło stuknięcia. Mapę i karty rysuje renderer osobno.
                    val templateChanged = newState.navigating != state.navigating || newState.voiceOn != state.voiceOn
                    state = newState
                    if (templateChanged) invalidate()
                }
            }
        }
    }

    /** Dom / Praca z paska: podgląd trasy do zapisanego miejsca, a gdy go nie ma, krótki komunikat. */
    private fun openQuickPlace(place: Place?, emptyText: String) {
        if (place == null) {
            CarToast.makeText(carContext, emptyText, CarToast.LENGTH_LONG).show()
        } else {
            screenManager.push(CarRoutePreviewScreen(carContext, renderer, place))
        }
    }

    override fun build(): Template {
        val s = state

        // Schowane przyciski (nawigacja bez dotyku od kilku sekund): host wymaga paska akcji i rysuje na nim własne kółko, więc
        // zostaje jeden przycisk „więcej” (trzy kropki), który przywraca pełny pasek (dotyk ekranu też); bez przycisków mapy
        if (s.navigating && renderer.controlsHidden) {
            return NavigationTemplate.Builder()
                .setActionStrip(ActionStrip.Builder().addAction(Action.Builder().setIcon(CarIcons.get("more"))
                    .setOnClickListener { renderer.revealControls() }.build()).build())
                .build()
        }

        // Górne przyciski
        val strip = ActionStrip.Builder()
        if (s.navigating) {
            // Tylko ikony: mniejsze przyciski na ekranie
            strip.addAction(
                Action.Builder().setIcon(CarIcons.get("places"))
                    .setOnClickListener { screenManager.push(CarPoiCategoryScreen(carContext)) }.build()
            )
            strip.addAction(
                Action.Builder().setIcon(CarIcons.get(if (s.voiceOn) "mute" else "unmute"))
                    .setOnClickListener { NavSession.toggleVoice() }.build()
            )
            strip.addAction(
                // Zakończenie jazdy jednym stuknięciem w aucie łatwo przypadkiem trafić: pytamy o potwierdzenie
                Action.Builder().setIcon(CarIcons.get("close"))
                    .setOnClickListener { renderer.showStopPrompt() }.build()
            )
            // Tryb testowy ekranu auta (Ustawienia): skrót do prędkości, dnia i nocy w trakcie jazdy testowej
            if (AppStorage(carContext).loadSettings().carTestMode) {
                strip.addAction(
                    Action.Builder().setTitle("Test")
                        .setOnClickListener { screenManager.push(CarTestScreen(carContext, renderer)) }.build()
                )
            }
        } else {
            // Szybki wybór: Dom, Praca i Pętla jednym stuknięciem (pasek pomieści najwyżej 4 przyciski).
            // „Szukaj adresu” jest pierwszym wierszem po stuknięciu „Cel”.
            strip.addAction(
                Action.Builder().setIcon(CarIcons.get("home"))
                    .setOnClickListener { openQuickPlace(AppStorage(carContext).loadHome(), "Ustaw dom w telefonie") }.build()
            )
            strip.addAction(
                Action.Builder().setIcon(CarIcons.get("work"))
                    .setOnClickListener { openQuickPlace(AppStorage(carContext).loadWork(), "Ustaw pracę w telefonie") }.build()
            )
            strip.addAction(
                Action.Builder().setIcon(CarIcons.get("loop"))
                    .setOnClickListener { screenManager.push(CarLoopScreen(carContext)) }.build()
            )
            strip.addAction(
                Action.Builder().setTitle("Cel")
                    .setOnClickListener { screenManager.push(CarDestinationScreen(carContext, renderer)) }.build()
            )
        }

        // Przyciski mapy (host dopuszcza najwyżej 4): przybliż, oddal, „wyśrodkuj” albo „cała trasa” (zależnie od tego,
        // czy kamera jedzie za pojazdem) i PAN (przesuwanie mapy w autach bez ekranu dotykowego, API 2+)
        val mapStrip = ActionStrip.Builder()
            .addAction(Action.Builder().setIcon(CarIcons.get("plus")).setOnClickListener { renderer.zoomIn() }.build())
            .addAction(Action.Builder().setIcon(CarIcons.get("minus")).setOnClickListener { renderer.zoomOut() }.build())
        if (s.navigating && !renderer.manualCamera) {
            mapStrip.addAction(Action.Builder().setIcon(CarIcons.get("route")).setOnClickListener { renderer.overview() }.build())
        } else {
            mapStrip.addAction(Action.Builder().setIcon(CarIcons.get("center")).setOnClickListener { renderer.recenter() }.build())
        }
        val panSupported = carContext.carAppApiLevel >= 2
        if (panSupported) mapStrip.addAction(Action.PAN)

        val builder = NavigationTemplate.Builder()
            .setActionStrip(strip.build())
            .setMapActionStrip(mapStrip.build())
        if (panSupported) builder.setPanModeListener { active -> renderer.onPanMode(active) }

        // Kartę manewru i komunikaty (jak na telefonie, styl Cockpit) rysuje CarMapRenderer na mapie, więc bez kart hosta
        return builder.build()
    }
}

// =====================================================================
// Wybór celu
// =====================================================================

/** Polska odmiana liczebnika: 1 trasa, 2–4 trasy, 5+ tras (z wyjątkiem 12–14). */
private fun plural(n: Int, one: String, few: String, many: String): String {
    val form = when {
        n == 1 -> one
        n % 10 in 2..4 && n % 100 !in 12..14 -> few
        else -> many
    }
    return "$n $form"
}

class CarDestinationScreen(carContext: CarContext, private val renderer: CarMapRenderer) : SafeScreen(carContext) {

    override fun build(): Template {
        val storage = AppStorage(carContext)
        val home = storage.loadHome()
        val work = storage.loadWork()
        val list = ItemList.Builder()
        val rows = ArrayList<Row>()   // host ogranicza liczbę wierszy: kolejność = ważność, nadmiar odpada

        // Przerwana jazda (np. po ubiciu procesu): wznowienie jednym stuknięciem, na samej górze listy
        val resume = NavSession.pendingResume()
        if (resume != null) {
            val dest = resume.remaining.lastOrNull()?.label?.takeIf { it.isNotBlank() } ?: "cel"
            rows.add(
                Row.Builder().setTitle("Wznów: $dest")
                    .addText("Dokończ przerwaną jazdę z Twojej pozycji")
                    .setOnClickListener {
                        NavSession.resume(resume)
                        renderer.onNavigationStarted()
                        screenManager.popToRoot()
                    }
                    .build()
            )
        }

        // Tryb testowy ekranu auta (Ustawienia → Testy): wpisy Test i Diagnostyka. Po wyłączeniu nie ma ich wcale.
        if (AppStorage(carContext).loadSettings().carTestMode) {
            rows.add(
                Row.Builder().setTitle("Test")
                    .addText("Jazda testowa, prędkość, dzień i noc")
                    .setBrowsable(true)
                    .setOnClickListener { screenManager.push(CarTestScreen(carContext, renderer)) }
                    .build()
            )
            rows.add(
                Row.Builder().setTitle("Diagnostyka")
                    .addText("Rozmiar ekranu, API, klatki, dotyk")
                    .setBrowsable(true)
                    .setOnClickListener { screenManager.push(CarDiagnosticsScreen(carContext, renderer)) }
                    .build()
            )
        }

        rows.add(
            Row.Builder().setTitle("Szukaj adresu")
                .setBrowsable(true)
                .setOnClickListener { screenManager.push(CarSearchScreen(carContext, renderer)) }
                .build()
        )
        rows.add(placeRow("Dom", home, "Ustaw dom w telefonie"))
        rows.add(placeRow("Praca", work, "Ustaw pracę w telefonie"))
        rows.add(
            Row.Builder().setTitle("Ulubione")
                .addText(plural(storage.loadFavorites().size, "miejsce", "miejsca", "miejsc"))
                .setBrowsable(true)
                .setOnClickListener { screenManager.push(CarFavoritesScreen(carContext, renderer)) }
                .build()
        )
        rows.add(
            Row.Builder().setTitle("Ostatnie trasy")
                .addText(plural(storage.loadRecentRoutes().size, "trasa", "trasy", "tras"))
                .setBrowsable(true)
                .setOnClickListener { screenManager.push(CarRecentRoutesScreen(carContext)) }
                .build()
        )

        return ListTemplate.Builder()
            .setTitle("Dokąd jedziemy?")
            .setHeaderAction(Action.BACK)
            .setSingleList(list.apply { rows.take(listLimit(carContext)).forEach { addItem(it) } }.build())
            .build()
    }

    private fun placeRow(title: String, place: Place?, emptyText: String): Row {
        val row = Row.Builder().setTitle(title)
        if (place == null) {
            row.addText(emptyText)
        } else {
            row.addText(place.detail.ifBlank { place.name })
            row.setOnClickListener { screenManager.push(CarRoutePreviewScreen(carContext, renderer, place)) }
        }
        return row.build()
    }
}

/**
 * Ekran „Test” (tylko przy włączonym „Trybie testowym ekranu auta”): jazda testowa po syntetycznej trasie bez serwera
 * (z ograniczeniami 50 i 90 km/h oraz dwoma zakrętami), zmiana prędkości symulacji i wymuszenie dnia albo nocy.
 * Nie zmienia zwykłej jazdy: nic z tego nie jest zapisywane w historii tras.
 */
class CarTestScreen(carContext: CarContext, private val renderer: CarMapRenderer) : SafeScreen(carContext) {
    private var state = NavSession.state.value

    init {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                NavSession.state.collect { n ->
                    val changed = n.navigating != state.navigating || n.simSpeedKmh != state.simSpeedKmh
                    state = n
                    if (changed) invalidate()
                }
            }
        }
    }

    override fun build(): Template {
        val s = state
        val list = ItemList.Builder()
        if (s.navigating && s.simulate) {
            list.addItem(Row.Builder().setTitle("Zakończ jazdę testową")
                .setOnClickListener { NavSession.stop(); invalidate() }.build())
            list.addItem(Row.Builder().setTitle("Szybciej (+10 km/h)").addText("Teraz ${s.simSpeedKmh} km/h")
                .setOnClickListener { NavSession.setSimSpeed(s.simSpeedKmh + 10) }.build())
            list.addItem(Row.Builder().setTitle("Wolniej (−10 km/h)").addText("Teraz ${s.simSpeedKmh} km/h")
                .setOnClickListener { NavSession.setSimSpeed(s.simSpeedKmh - 10) }.build())
        } else {
            list.addItem(Row.Builder().setTitle("Start jazdy testowej")
                .addText("Pętla ok. 6 km z limitami 50 i 90 km/h oraz dwoma zakrętami")
                .setOnClickListener {
                    NavSession.startTestRide(NavSession.state.value.location)
                    renderer.onNavigationStarted()
                    screenManager.popToRoot()
                }.build())
        }
        val look = when (renderer.nightOverride) { 1 -> "dzień"; 2 -> "noc"; else -> "według motywu" }
        list.addItem(Row.Builder().setTitle("Wygląd: $look").addText("Stuknij, aby przełączyć: motyw, dzień, noc")
            .setOnClickListener { renderer.nightOverride = (renderer.nightOverride + 1) % 3; invalidate() }.build())
        list.addItem(Row.Builder().setTitle("Test odtworzenia mapy")
            .addText("Wymusza dwa błędy tworzenia mapy; trzecia próba ma ją odtworzyć (wpis w Diagnostyce)")
            .setOnClickListener { renderer.testRecovery() }.build())
        return ListTemplate.Builder()
            .setTitle("Test")
            .setHeaderAction(Action.BACK)
            .setSingleList(list.build())
            .build()
    }
}

/**
 * Ekran diagnostyczny: rozmiar powierzchni i obszaru widocznego, poziom API, klatki mapy, dotyk oraz próba odczytu danych
 * pojazdu. Odświeża się co 2 s. Dane pojazdu wymagają uprawnień, których nie deklarujemy, więc często pokażą „brak”,
 * ale i to jest informacją o danym zestawie.
 */
class CarDiagnosticsScreen(carContext: CarContext, private val renderer: CarMapRenderer) : SafeScreen(carContext) {
    private var vehicle = "sprawdzam…"

    init {
        vehicle = try {
            val hw = carContext.getCarService(CarContext.HARDWARE_SERVICE) as androidx.car.app.hardware.CarHardwareManager
            hw.carInfo.fetchModel(androidx.core.content.ContextCompat.getMainExecutor(carContext)) { model ->
                val name = model.name.value
                val year = model.year.value
                vehicle = "${model.manufacturer.value ?: "?"} ${name ?: "?"} ${year ?: ""}".trim()
                invalidate()
            }
            "sprawdzam…"
        } catch (e: Exception) {
            "niedostępne (${e.javaClass.simpleName})"
        }
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                while (true) { delay(2_000); invalidate() }
            }
        }
    }

    override fun build(): Template {
        val list = ItemList.Builder()
        val rows = renderer.diagnostics().map { (n, v) -> if (n == "Wersje") n to "$vehicle · $v" else n to v }
        val limit = listLimit(carContext)
        // Host ogranicza liczbę wierszy: nadmiar łączymy w ostatni, żeby nic nie zginęło
        val shown = if (rows.size < limit) rows else rows.take(limit - 2) +
            listOf(rows.drop(limit - 2).joinToString("; ") { "${it.first}: ${it.second}" }.let { "Pozostałe" to it })
        // Raport jednym stuknięciem do schowka telefonu (do wklejenia w wiadomość)
        list.addItem(
            Row.Builder().setTitle("Skopiuj raport do schowka telefonu")
                .setOnClickListener {
                    try {
                        val cm = carContext.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                        cm.setPrimaryClip(android.content.ClipData.newPlainText("Raport MapZ", renderer.diagnosticsReport(vehicle)))
                        CarToast.makeText(carContext, "Raport skopiowany do schowka telefonu", CarToast.LENGTH_SHORT).show()
                    } catch (e: Exception) {
                        CarToast.makeText(carContext, "Nie udało się skopiować raportu", CarToast.LENGTH_LONG).show()
                    }
                }.build()
        )
        shown.take(limit - 1).forEach { (name, value) -> list.addItem(Row.Builder().setTitle(name).addText(value).build()) }
        return ListTemplate.Builder()
            .setTitle("Diagnostyka")
            .setHeaderAction(Action.BACK)
            .setSingleList(list.build())
            .build()
    }
}

/** Szybki wybór pętli w samochodzie: długość jednym stuknięciem, rodzaj (kręta / bardzo kręta) z ustawień trasy. */
class CarLoopScreen(carContext: CarContext) : SafeScreen(carContext) {

    override fun build(): Template {
        val profile = if (NavSession.state.value.profile == "bardzo") "bardzo" else "kreta"
        val list = ItemList.Builder()
        listOf(50, 100, 150, 200).take(listLimit(carContext)).forEach { km ->
            list.addItem(
                Row.Builder()
                    .setTitle("$km km")
                    .addText("${profileLabel(profile)} · z Twojej pozycji z powrotem")
                    .setOnClickListener {
                        NavSession.startLoop(km, profile)
                        screenManager.popToRoot()
                    }
                    .build()
            )
        }
        return ListTemplate.Builder()
            .setTitle("Pętla")
            .setHeaderAction(Action.BACK)
            .setSingleList(list.build())
            .build()
    }
}

class CarFavoritesScreen(carContext: CarContext, private val renderer: CarMapRenderer) : SafeScreen(carContext) {

    override fun build(): Template {
        val favorites = AppStorage(carContext).loadFavorites().take(listLimit(carContext))
        val list = ItemList.Builder().setNoItemsMessage("Brak ulubionych. Dodaj je w telefonie przyciskiem „Zapisz”.")
        favorites.forEach { place ->
            val row = Row.Builder()
                .setTitle(place.name)
                .setOnClickListener { screenManager.push(CarRoutePreviewScreen(carContext, renderer, place)) }
            if (place.detail.isNotBlank()) row.addText(place.detail)
            list.addItem(row.build())
        }
        return ListTemplate.Builder()
            .setTitle("Ulubione")
            .setHeaderAction(Action.BACK)
            .setSingleList(list.build())
            .build()
    }
}

class CarRecentRoutesScreen(carContext: CarContext) : SafeScreen(carContext) {

    override fun build(): Template {
        val routes = AppStorage(carContext).loadRecentRoutes().take(listLimit(carContext))
        val list = ItemList.Builder().setNoItemsMessage("Brak tras. Trasa zapisuje się, gdy uruchomisz nawigację.")
        routes.forEach { r ->
            list.addItem(
                Row.Builder()
                    .setTitle(r.name)
                    .addText("${formatKm(r.distanceM)} · ${formatDuration(r.timeMs)} · ${profileLabel(r.profile)}")
                    .setOnClickListener {
                        NavSession.startSaved(r)
                        screenManager.popToRoot()
                    }
                    .build()
            )
        }
        return ListTemplate.Builder()
            .setTitle("Ostatnie trasy")
            .setHeaderAction(Action.BACK)
            .setSingleList(list.build())
            .build()
    }
}

// =====================================================================
// Wyszukiwanie adresu w samochodzie (klawiatura działa na postoju)
// =====================================================================

class CarSearchScreen(
    carContext: CarContext,
    private val renderer: CarMapRenderer,
    /** Tekst z intencji nawigacji (`geo:0,0?q=adres`): wpisany w pole i od razu wyszukany. */
    private val initialQuery: String? = null
) : SafeScreen(carContext) {

    private var results: List<Place> = emptyList()
    private var loading = false
    private var job: Job? = null
    /** Błąd ostatniego wyszukiwania (brak sieci, awaria serwera): odróżniamy go od pustego wyniku. */
    private var error: String? = null
    /** Tekst, dla którego wyszukiwanie się zakończyło (puste wyniki pokazujemy tylko dla niego). */
    private var searchedFor: String? = null

    init {
        if (!initialQuery.isNullOrBlank()) search(initialQuery)
    }

    private fun emptyMessage(): String = when {
        loading -> "Szukam…"
        error != null -> error!!
        searchedFor != null -> "Brak wyników dla „$searchedFor”"
        else -> "Wpisz co najmniej $SEARCH_MIN_CHARS znaki"
    }

    override fun build(): Template {
        // Stan „Szukam…” to tylko komunikat listy: setLoading(true) podmieniał pole wyszukiwania na spinner
        // i host gubił klawiaturę oraz wpisany tekst (po 2 literach nie dało się pisać dalej).
        val list = ItemList.Builder().setNoItemsMessage(emptyMessage())
        results.take(listLimit(carContext)).forEach { place ->
            val row = Row.Builder().setTitle(place.name)
                .setOnClickListener { screenManager.push(CarRoutePreviewScreen(carContext, renderer, place)) }
            if (place.detail.isNotBlank()) row.addText(place.detail)
            list.addItem(row.build())
        }
        val builder = SearchTemplate.Builder(object : SearchTemplate.SearchCallback {
            override fun onSearchTextChanged(searchText: String) = search(searchText)
            override fun onSearchSubmitted(searchText: String) = search(searchText)
        })
            .setHeaderAction(Action.BACK)
            .setSearchHint("Adres lub miejsce")
            .setShowKeyboardByDefault(initialQuery.isNullOrBlank())
        if (!initialQuery.isNullOrBlank()) builder.setInitialSearchText(initialQuery)
        builder.setItemList(list.build())
        return builder.build()
    }

    private fun search(text: String) {
        job?.cancel()
        if (text.trim().length < SEARCH_MIN_CHARS) {
            // Przebudowujemy szablon tylko, gdy coś się zmienia: każdy invalidate() w trakcie pisania to ryzyko dla pola tekstowego
            val changed = results.isNotEmpty() || loading || error != null || searchedFor != null
            results = emptyList()
            loading = false
            error = null
            searchedFor = null
            if (changed) invalidate()
            return
        }
        job = lifecycleScope.launch {
            delay(500)
            val query = text.trim()
            // Poprzednie wyniki zostają widoczne w trakcie szukania; komunikat „Szukam…” tylko przy pustej liście
            val showLoading = results.isEmpty()
            loading = true
            error = null
            if (showLoading) invalidate()
            if (!Net.isOnline(carContext)) {
                // Bez sieci nie ma sensu czekać na limit czasu: od razu mówimy, co jest nie tak
                results = emptyList()
                error = "Brak połączenia z internetem. Sprawdź zasięg w telefonie."
            } else {
                try {
                    // Te same wyniki co na telefonie (Photon + TomTom), z kluczem TomTom z Ustawień
                    val key = withContext(Dispatchers.IO) { AppStorage(carContext).loadSettings().tomtomKey }
                    results = CombinedSearch.search(query, NavSession.state.value.location, key)
                    searchedFor = query
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    // Błąd to nie „brak wyników”: czyścimy listę, żeby przyczyna była widoczna
                    error = userErrorText(e, "Wyszukiwanie nie powiodło się. Spróbuj ponownie.")
                    results = emptyList()
                }
            }
            loading = false
            invalidate()
        }
    }
}

// =====================================================================
// Podgląd tras przed startem (jak w Mapach Google): trzy warianty do wyboru
// =====================================================================

class CarRoutePreviewScreen(
    carContext: CarContext,
    private val renderer: CarMapRenderer,
    private val place: Place
) : SafeScreen(carContext) {

    private val profiles = listOf("kreta", "bardzo", "auto")
    /** Wyliczone warianty w kolejności [profiles]; wybór trzymamy po nazwie profilu, bo lista rośnie w trakcie liczenia. */
    private var routes: List<Pair<String, RouteResult>> = emptyList()
    private var selectedKey: String = "kreta"
    private var error: String? = null
    private var waitingForGps = false
    private var waypoints: List<Waypoint> = emptyList()

    private val selectedIndex: Int get() = routes.indexOfFirst { it.first == selectedKey }.coerceAtLeast(0)
    /** Zebrane warianty (deklaracja przed init: korutyna z lifecycleScope może ruszyć od razu). */
    private val found = LinkedHashMap<String, RouteResult>()

    init {
        lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onDestroy(owner: LifecycleOwner) = renderer.clearPreview()
        })
        lifecycleScope.launch { loadRoutes() }
    }

    /** Wyznacza trasy: najpierw profil domyślny (jedno zapytanie, szybki pierwszy widok), potem pozostałe razem. */
    private suspend fun loadRoutes() {
        if (!Net.isOnline(carContext)) {
            fail("Brak połączenia z internetem. Sprawdź zasięg w telefonie.")
            return
        }
        var here = NavSession.state.value.location
        if (here == null) {
            // Bez pozycji nie przerywamy: czekamy na pierwszy odczyt GPS i dopiero wtedy liczymy (do 90 s)
            waitingForGps = true
            invalidate()
            here = withTimeoutOrNull(GPS_WAIT_MS) { NavSession.state.first { it.location != null }.location }
            waitingForGps = false
            if (here == null) {
                fail("Brak sygnału GPS. Wyjedź na otwartą przestrzeń i spróbuj ponownie.")
                return
            }
        }
        waypoints = listOf(Waypoint(here, MY_POSITION_LABEL), Waypoint(place.point, place.name))
        val settings = withContext(Dispatchers.IO) { AppStorage(carContext).loadSettings() }
        val pts = waypoints.map { it.point }
        var firstError: Throwable? = null

        suspend fun fetch(prof: String): RouteResult? = try {
            withContext(Dispatchers.IO) { RouteApi.route(pts, prof, settings.avoid) }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (firstError == null) firstError = e
            null
        }

        fun publish() {
            val ordered = found.toList().sortedBy { profiles.indexOf(it.first) }
            routes = ordered
            if (ordered.none { it.first == selectedKey }) selectedKey = ordered.first().first
            renderer.setPreview(ordered.map { it.second }, selectedIndex)
            invalidate()
        }

        val def = settings.defaultProfile.takeIf { it in profiles } ?: "kreta"
        selectedKey = def
        fetch(def)?.let { found[def] = it; publish() }
        val rest = profiles.filter { it != def }
        val others = coroutineScope { rest.map { p -> p to async { fetch(p) } }.map { (p, d) -> p to d.await() } }
        others.forEach { (p, r) -> if (r != null) found[p] = r }
        if (found.isEmpty()) {
            fail(firstError?.let { userErrorText(it, "Nie udało się wyznaczyć trasy") } ?: "Nie udało się wyznaczyć trasy")
        } else if (others.any { it.second != null }) {
            publish()   // jedno dodatkowe odświeżenie na wszystkie pozostałe warianty (limity odświeżeń hosta)
        }
    }

    /**
     * Błąd podglądu: krótki komunikat u dołu (toast) i powrót na mapę, zamiast pełnoekranowej listy z tekstem,
     * która zasłaniała całą mapę. Oczekiwanie na GPS pokazuje zwykły stan ładowania z widoczną mapą.
     */
    private fun fail(message: String) {
        error = message
        if (lifecycle.currentState == Lifecycle.State.DESTROYED) return
        CarToast.makeText(carContext, message, CarToast.LENGTH_LONG).show()
        screenManager.pop()
    }

    override fun build(): Template {
        val builder = RoutePreviewNavigationTemplate.Builder()
            .setTitle(place.name)
            .setHeaderAction(Action.BACK)
        if (routes.isEmpty()) {
            builder.setLoading(true)
        } else {
            val list = ItemList.Builder()
            routes.forEach { (prof, r) ->
                list.addItem(
                    Row.Builder()
                        .setTitle(profileLabel(prof))
                        .addText(durationDistanceText(r.timeMs, r.distanceM))
                        .build()
                )
            }
            list.setSelectedIndex(selectedIndex)
            list.setOnSelectedListener { index ->
                routes.getOrNull(index)?.let { selectedKey = it.first }
                renderer.setPreview(routes.map { it.second }, selectedIndex)
                invalidate()
            }
            builder.setItemList(list.build())
            builder.setNavigateAction(
                Action.Builder().setTitle("Start").setOnClickListener {
                    try {
                        val (prof, r) = routes[selectedIndex]
                        NavSession.start(r, waypoints, prof)
                        renderer.onNavigationStarted()
                        screenManager.popToRoot()
                    } catch (e: Exception) {
                        error = "Nie udało się rozpocząć nawigacji: ${e.message ?: "nieznany błąd"}"
                        invalidate()
                    }
                }.build()
            )
        }
        return builder.build()
    }
}

/** Ile najwyżej czekamy na pierwszy odczyt GPS przy podglądzie trasy. */
private const val GPS_WAIT_MS = 90_000L

// =====================================================================
// Stacje paliw po drodze (jak w ANWB Onderweg): dodaj jednym stuknięciem
// =====================================================================

/** Kategorie miejsc przy trasie: Paliwo (dotychczasowy ekran stacji) i kawa, jedzenie, parking moto, WC, sklep. */
class CarPoiCategoryScreen(carContext: CarContext) : SafeScreen(carContext) {

    override fun build(): Template {
        val list = ItemList.Builder()
        list.addItem(
            Row.Builder().setTitle("Paliwo").setBrowsable(true)
                .setOnClickListener { screenManager.push(CarFuelScreen(carContext)) }.build()
        )
        listOf(PoiCategory.CAFE, PoiCategory.FOOD, PoiCategory.MOTO_PARKING, PoiCategory.TOILET, PoiCategory.SHOP)
            .take(listLimit(carContext) - 1)
            .forEach { cat ->
                list.addItem(
                    Row.Builder().setTitle(cat.label).setBrowsable(true)
                        .setOnClickListener { screenManager.push(CarPoiResultsScreen(carContext, cat)) }.build()
                )
            }
        return ListTemplate.Builder()
            .setTitle("Po drodze")
            .setHeaderAction(Action.BACK)
            .setSingleList(list.build())
            .build()
    }
}

/** Miejsca z kategorii przy trasie przed pojazdem; stuknięcie dodaje je jako przystanek (bez dotykania telefonu). */
class CarPoiResultsScreen(carContext: CarContext, private val category: PoiCategory) : SafeScreen(carContext) {

    private var loading = true
    private var error: String? = null
    private var items: List<RoutePoi> = emptyList()

    init {
        val st = NavSession.state.value
        val route = st.route
        if (route == null) {
            loading = false
            error = "Brak trasy"
        } else {
            val along = st.progress?.alongM ?: 0.0
            lifecycleScope.launch {
                try {
                    items = RoutePoiSearch.ahead(route, along, category)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    error = "Serwery map nie odpowiadają. Spróbuj ponownie za chwilę."
                }
                loading = false
                invalidate()
            }
        }
    }

    private fun mark(): String = when (category) {
        PoiCategory.CAFE -> "☕ "
        PoiCategory.FOOD -> "🍴 "
        PoiCategory.MOTO_PARKING -> "🅿 "
        PoiCategory.TOILET -> "🚻 "
        PoiCategory.SHOP -> "🛒 "
        else -> ""
    }

    override fun build(): Template {
        val builder = PlaceListNavigationTemplate.Builder()
            .setTitle(category.label + " po drodze")
            .setHeaderAction(Action.BACK)
        if (loading) return builder.setLoading(true).build()
        val list = ItemList.Builder().setNoItemsMessage(error ?: "Brak miejsc przy trasie w najbliższych 30 km")
        items.take(listLimit(carContext)).forEach { poi ->
            list.addItem(
                Row.Builder()
                    .setTitle(poi.place.name)
                    .addText(distanceText("za ", poi.aheadM, ""))
                    .setOnClickListener {
                        NavSession.addStop(poi.place.point, mark() + poi.place.name)
                        screenManager.popToRoot()
                    }
                    .build()
            )
        }
        return builder.setItemList(list.build()).build()
    }
}

class CarFuelScreen(carContext: CarContext) : SafeScreen(carContext) {

    private var state = NavSession.state.value

    init {
        if (state.fuel.isEmpty() && !state.fuelLoading) NavSession.loadFuel()
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                NavSession.state.collect { s ->
                    val changed = s.fuel !== state.fuel || s.fuelLoading != state.fuelLoading ||
                            s.fuelError != state.fuelError
                    state = s
                    if (changed) invalidate()
                }
            }
        }
    }

    override fun build(): Template {
        val s = state
        val builder = PlaceListNavigationTemplate.Builder()
            .setTitle("Stacje po drodze")
            .setHeaderAction(Action.BACK)
        if (s.fuelLoading) {
            builder.setLoading(true)
            return builder.build()
        }
        val along = s.progress?.alongM ?: 0.0
        val ahead = s.fuel.filter { it.distanceFromStartM >= along - 100 }.take(listLimit(carContext))
        val list = ItemList.Builder().setNoItemsMessage(s.fuelError ?: "Brak stacji w pobliżu trasy")
        ahead.forEach { st ->
            val tag = ""
            list.addItem(
                Row.Builder()
                    .setTitle(st.name)
                    .addText(distanceText("za ", (st.distanceFromStartM - along).coerceAtLeast(0.0), tag))
                    .setOnClickListener {
                        NavSession.addStop(st.point, "⛽ " + st.name)
                        screenManager.popToRoot()
                    }
                    .build()
            )
        }
        builder.setItemList(list.build())
        return builder.build()
    }
}


/**
 * Bazowy ekran Android Auto. Jeśli budowanie szablonu się nie uda,
 * pokazujemy zwykły komunikat zamiast "W aplikacji wystąpił nieoczekiwany błąd".
 */
abstract class SafeScreen(carContext: CarContext) : Screen(carContext) {

    abstract fun build(): Template

    override fun onGetTemplate(): Template = try {
        build()
    } catch (e: Exception) {
        // Pełna treść błędu trafia do Logcat (filtr: MotoNavCar)
        android.util.Log.e("MotoNavCar", "Błąd budowania ekranu ${this::class.java.simpleName}", e)
        val detail = "${e::class.java.simpleName}: ${e.message ?: "brak opisu"}".take(180)
        ListTemplate.Builder()
            .setTitle("MapZ")
            .setHeaderAction(Action.BACK)
            .setSingleList(
                ItemList.Builder()
                    .setNoItemsMessage("Błąd ekranu: $detail")
                    .build()
            )
            .build()
    }
}


// =====================================================================
// Teksty z oznaczonym czasem i dystansem.
// Samochód wymaga, żeby wiersze podglądu trasy i stacji miały oznaczony
// czas lub odległość (DurationSpan / DistanceSpan), inaczej pokazuje błąd.
// =====================================================================

/** "1 h 09 min · 74,4 km" z oznaczonym czasem i dystansem. */
fun durationDistanceText(timeMs: Long, distanceM: Double): CharSequence {
    val durText = formatDuration(timeMs)
    val distText = formatKm(distanceM)
    val full = SpannableString("$durText · $distText")
    full.setSpan(
        DurationSpan.create(timeMs / 1000),
        0, durText.length,
        Spanned.SPAN_INCLUSIVE_INCLUSIVE
    )
    val start = durText.length + 3
    full.setSpan(
        DistanceSpan.create(Distance.create(distanceM / 1000.0, Distance.UNIT_KILOMETERS)),
        start, start + distText.length,
        Spanned.SPAN_INCLUSIVE_INCLUSIVE
    )
    return full
}

/** "za 350 m · 1,80 €" z oznaczonym dystansem. */
fun distanceText(prefix: String, meters: Double, suffix: String): CharSequence {
    val distText = formatDistanceShort(meters)
    val full = SpannableString("$prefix$distText$suffix")
    val start = prefix.length
    full.setSpan(
        DistanceSpan.create(
            if (meters < 1000) Distance.create(meters, Distance.UNIT_METERS)
            else Distance.create(meters / 1000.0, Distance.UNIT_KILOMETERS)
        ),
        start, start + distText.length,
        Spanned.SPAN_INCLUSIVE_INCLUSIVE
    )
    return full
}