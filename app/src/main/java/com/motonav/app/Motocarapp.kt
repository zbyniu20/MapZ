package com.motonav.app

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import androidx.car.app.CarAppService
import androidx.car.app.CarContext
import androidx.car.app.CarToast
import androidx.car.app.Screen
import androidx.car.app.Session
import androidx.car.app.constraints.ConstraintManager
import androidx.car.app.model.Action
import androidx.car.app.model.ActionStrip
import androidx.car.app.model.CarIcon
import androidx.car.app.model.DateTimeWithZone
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
import androidx.car.app.navigation.NavigationManager
import androidx.car.app.navigation.NavigationManagerCallback
import androidx.car.app.navigation.model.Maneuver
import androidx.car.app.navigation.model.MessageInfo
import androidx.car.app.navigation.model.NavigationTemplate
import androidx.car.app.navigation.model.PlaceListNavigationTemplate
import androidx.car.app.navigation.model.RoutePreviewNavigationTemplate
import androidx.car.app.navigation.model.RoutingInfo
import androidx.car.app.navigation.model.Step
import androidx.car.app.navigation.model.TravelEstimate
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
import kotlinx.coroutines.withContext
import java.util.TimeZone

// =====================================================================
// Android Auto: wejście do aplikacji w samochodzie
// =====================================================================

class MotoCarAppService : CarAppService() {
    // Aplikacja prywatna: pozwalamy na połączenie z każdym systemem Android Auto
    override fun createHostValidator(): HostValidator = HostValidator.ALLOW_ALL_HOSTS_VALIDATOR

    override fun onCreateSession(): Session = MotoCarSession()
}

class MotoCarSession : Session() {

    lateinit var renderer: CarMapRenderer
        private set

    override fun onCreateScreen(intent: Intent): Screen {
        NavSession.init(carContext)
        renderer = CarMapRenderer(carContext)
        lifecycle.addObserver(renderer)
        lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onStart(owner: LifecycleOwner) = NavSession.setCarVisible(true)
            override fun onStop(owner: LifecycleOwner) = NavSession.setCarVisible(false)
        })
        return NavCarScreen(carContext, renderer)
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

private fun carDistance(meters: Double): Distance =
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
            color = android.graphics.Color.WHITE
            strokeWidth = size * 0.11f
            strokeCap = Paint.Cap.ROUND
            style = Paint.Style.STROKE
        }
        val s = size.toFloat()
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
            "loop" -> {   // okrąg ze strzałką
                c.drawArc(android.graphics.RectF(s * 0.22f, s * 0.22f, s * 0.78f, s * 0.78f), 40f, 280f, false, p)
                c.drawLine(s * 0.72f, s * 0.32f, s * 0.56f, s * 0.3f, p)
                c.drawLine(s * 0.72f, s * 0.32f, s * 0.75f, s * 0.48f, p)
            }
            else -> { // cała trasa
                p.strokeWidth = size * 0.08f
                c.drawRect(s * 0.2f, s * 0.2f, s * 0.8f, s * 0.8f, p)
                c.drawLine(s * 0.32f, s * 0.68f, s * 0.68f, s * 0.32f, p)
            }
        }
        CarIcon.Builder(IconCompat.createWithBitmap(bmp)).build()
    }
}

// =====================================================================
// Ekran nawigacji w samochodzie
// =====================================================================

class NavCarScreen(carContext: CarContext, private val renderer: CarMapRenderer) : SafeScreen(carContext) {

    private val navigationManager = carContext.getCarService(NavigationManager::class.java)
    private var state = NavSession.state.value
    private var hostKnowsWeNavigate = false
    private val iconCache = mutableMapOf<Int, CarIcon>()

    init {
        // "Zakończ nawigację" z systemu samochodu (np. gdy włączysz inną nawigację)
        navigationManager.setNavigationManagerCallback(object : NavigationManagerCallback {
            override fun onStopNavigation() {
                // Przycisk „X” w karcie czasu (lewy dolny róg) kończy nawigację także w aucie
                NavSession.stop()
                hostKnowsWeNavigate = false
                try { navigationManager.navigationEnded() } catch (e: Exception) { }
                invalidate()
            }
        })

        lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onDestroy(owner: LifecycleOwner) {
                if (hostKnowsWeNavigate) {
                    try { navigationManager.navigationEnded() } catch (e: Exception) { }
                    hostKnowsWeNavigate = false
                }
            }
        })

        // Każda zmiana (GPS, telefon, samochód) od razu odświeża ekran w samochodzie
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                NavSession.state.collect { newState ->
                    state = newState
                    syncNavigationStatus(newState)
                    renderer.update(newState)
                    invalidate()
                }
            }
        }
    }

    private fun syncNavigationStatus(s: NavSession.State) {
        if (s.navigating && !hostKnowsWeNavigate) {
            try {
                navigationManager.navigationStarted()
                hostKnowsWeNavigate = true
            } catch (e: Exception) { }
        } else if (!s.navigating && hostKnowsWeNavigate) {
            try { navigationManager.navigationEnded() } catch (e: Exception) { }
            hostKnowsWeNavigate = false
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

        // Górne przyciski
        val strip = ActionStrip.Builder()
        if (s.navigating) {
            // Tylko ikony: mniejsze przyciski na ekranie
            strip.addAction(
                Action.Builder().setIcon(CarIcons.get("fuel"))
                    .setOnClickListener { screenManager.push(CarFuelScreen(carContext)) }.build()
            )
            strip.addAction(
                Action.Builder().setIcon(CarIcons.get(if (s.voiceOn) "mute" else "unmute"))
                    .setOnClickListener { NavSession.toggleVoice() }.build()
            )
            strip.addAction(
                Action.Builder().setIcon(CarIcons.get("close"))
                    .setOnClickListener { NavSession.stop() }.build()
            )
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

        // Przyciski mapy: przybliż, oddal, wyśrodkuj, cała trasa
        val mapStrip = ActionStrip.Builder()
            .addAction(Action.Builder().setIcon(CarIcons.get("center")).setOnClickListener { renderer.recenter() }.build())
        if (s.navigating) {
            mapStrip.addAction(Action.Builder().setIcon(CarIcons.get("route")).setOnClickListener { renderer.overview() }.build())
        }

        val builder = NavigationTemplate.Builder()
            .setActionStrip(strip.build())
            .setMapActionStrip(mapStrip.build())

        val progress = s.progress
        when {
            s.planning -> builder.setNavigationInfo(RoutingInfo.Builder().setLoading(true).build())

            !s.navigating && s.message != null -> builder.setNavigationInfo(
                MessageInfo.Builder("Uwaga").setText(s.message).build()
            )

            !s.navigating -> builder.setNavigationInfo(
                MessageInfo.Builder("Dokąd jedziemy?")
                    .setText("Stuknij „Cel” albo „Szukaj”, albo zaplanuj trasę w telefonie")
                    .build()
            )

            s.arrived -> builder.setNavigationInfo(
                MessageInfo.Builder("Jesteś u celu").setText(s.waypoints.lastOrNull()?.label ?: "").build()
            )

            progress == null -> builder.setNavigationInfo(RoutingInfo.Builder().setLoading(true).build())

            else -> {
                val p = progress ?: return builder.build()
                val next = p.nextInstruction
                val sign = next?.sign ?: Sign.CONTINUE
                // Krótszy tekst (bez nazwy kierunku), żeby karta manewru była mniejsza
                val baseText = if (s.rerouting) "Wyznaczam nową trasę…" else (next?.text ?: "Jedź dalej")
                val full = s.delayNote?.let { "$it · $baseText" } ?: baseText
                val text = full.substringBefore(" i jedź").substringBefore(" w kierunku")
                val step = Step.Builder(text)
                    .setManeuver(Maneuver.Builder(maneuverType(sign)).setIcon(arrowIcon(sign)).build())
                    .build()
                val routing = RoutingInfo.Builder().setCurrentStep(step, carDistance(p.distanceToNextM))
                builder.setNavigationInfo(routing.build())
                builder.setDestinationTravelEstimate(
                    TravelEstimate.Builder(
                        carDistance(p.remainingM),
                        DateTimeWithZone.create(System.currentTimeMillis() + p.remainingTimeMs, TimeZone.getDefault())
                    ).setRemainingTimeSeconds(p.remainingTimeMs / 1000).build()
                )
            }
        }
        return builder.build()
    }

    private fun maneuverType(sign: Int): Int = when (sign) {
        Sign.LEFT -> Maneuver.TYPE_TURN_NORMAL_LEFT
        Sign.SLIGHT_LEFT -> Maneuver.TYPE_TURN_SLIGHT_LEFT
        Sign.SHARP_LEFT -> Maneuver.TYPE_TURN_SHARP_LEFT
        Sign.RIGHT -> Maneuver.TYPE_TURN_NORMAL_RIGHT
        Sign.SLIGHT_RIGHT -> Maneuver.TYPE_TURN_SLIGHT_RIGHT
        Sign.SHARP_RIGHT -> Maneuver.TYPE_TURN_SHARP_RIGHT
        Sign.KEEP_LEFT -> Maneuver.TYPE_KEEP_LEFT
        Sign.KEEP_RIGHT -> Maneuver.TYPE_KEEP_RIGHT
        Sign.U_TURN_LEFT, Sign.U_TURN_UNKNOWN -> Maneuver.TYPE_U_TURN_LEFT
        Sign.U_TURN_RIGHT -> Maneuver.TYPE_U_TURN_RIGHT
        Sign.ROUNDABOUT -> Maneuver.TYPE_ROUNDABOUT_ENTER_CCW // w Holandii ronda są przeciwnie do wskazówek zegara
        Sign.FINISH -> Maneuver.TYPE_DESTINATION
        else -> Maneuver.TYPE_STRAIGHT
    }

    private fun arrowIcon(sign: Int): CarIcon = iconCache.getOrPut(sign) {
        CarIcon.Builder(IconCompat.createWithBitmap(ManeuverIcons.bitmap(sign, 128))).build()
    }
}

// =====================================================================
// Wybór celu
// =====================================================================

class CarDestinationScreen(carContext: CarContext, private val renderer: CarMapRenderer) : SafeScreen(carContext) {

    override fun build(): Template {
        val storage = AppStorage(carContext)
        val home = storage.loadHome()
        val work = storage.loadWork()
        val list = ItemList.Builder()

        list.addItem(
            Row.Builder().setTitle("Szukaj adresu")
                .setBrowsable(true)
                .setOnClickListener { screenManager.push(CarSearchScreen(carContext, renderer)) }
                .build()
        )
        list.addItem(placeRow("Dom", home, "Ustaw dom w telefonie"))
        list.addItem(placeRow("Praca", work, "Ustaw pracę w telefonie"))
        list.addItem(
            Row.Builder().setTitle("Ulubione")
                .addText("${storage.loadFavorites().size} miejsc")
                .setBrowsable(true)
                .setOnClickListener { screenManager.push(CarFavoritesScreen(carContext, renderer)) }
                .build()
        )
        list.addItem(
            Row.Builder().setTitle("Ostatnie trasy")
                .addText("${storage.loadRecentRoutes().size} tras")
                .setBrowsable(true)
                .setOnClickListener { screenManager.push(CarRecentRoutesScreen(carContext)) }
                .build()
        )

        return ListTemplate.Builder()
            .setTitle("Dokąd jedziemy?")
            .setHeaderAction(Action.BACK)
            .setSingleList(list.build())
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

class CarSearchScreen(carContext: CarContext, private val renderer: CarMapRenderer) : SafeScreen(carContext) {

    private var results: List<Place> = emptyList()
    private var loading = false
    private var job: Job? = null

    override fun build(): Template {
        val list = ItemList.Builder().setNoItemsMessage("Wpisz co najmniej 3 litery")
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
            .setShowKeyboardByDefault(true)
        if (loading) builder.setLoading(true) else builder.setItemList(list.build())
        return builder.build()
    }

    private fun search(text: String) {
        job?.cancel()
        if (text.trim().length < 3) {
            results = emptyList()
            invalidate()
            return
        }
        job = lifecycleScope.launch {
            delay(400)
            loading = true
            invalidate()
            results = try {
                withContext(Dispatchers.IO) { PlaceSearch.search(text.trim(), NavSession.state.value.location) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                emptyList()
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
    private var routes: List<Pair<String, RouteResult>> = emptyList()
    private var selected = 0
    private var error: String? = null
    private var waypoints: List<Waypoint> = emptyList()

    init {
        lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onDestroy(owner: LifecycleOwner) = renderer.clearPreview()
        })
        val here = NavSession.state.value.location
        if (here == null) {
            error = "Brak sygnału GPS"
        } else {
            waypoints = listOf(Waypoint(here, MY_POSITION_LABEL), Waypoint(place.point, place.name))
            lifecycleScope.launch {
                val avoid = AppStorage(carContext).loadSettings().avoid
                val pts = waypoints.map { it.point }
                val result = coroutineScope {
                    profiles.map { prof ->
                        prof to async(Dispatchers.IO) { runCatching { RouteApi.route(pts, prof, avoid) }.getOrNull() }
                    }.mapNotNull { (prof, job) -> job.await()?.let { prof to it } }
                }
                routes = result
                if (result.isEmpty()) error = "Nie udało się wyznaczyć trasy"
                else {
                    val def = AppStorage(carContext).loadSettings().defaultProfile
                    selected = result.indexOfFirst { it.first == def }.coerceAtLeast(0)
                    renderer.setPreview(result.map { it.second }, selected)
                }
                invalidate()
            }
        }
    }

    override fun build(): Template {
        val err = error
        if (err != null) {
            return ListTemplate.Builder()
                .setTitle(place.name)
                .setHeaderAction(Action.BACK)
                .setSingleList(ItemList.Builder().setNoItemsMessage(err).build())
                .build()
        }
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
            list.setSelectedIndex(selected)
            list.setOnSelectedListener { index ->
                selected = index
                renderer.setPreview(routes.map { it.second }, selected)
                invalidate()
            }
            builder.setItemList(list.build())
            builder.setNavigateAction(
                Action.Builder().setTitle("Start").setOnClickListener {
                    try {
                        val (prof, r) = routes[selected]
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

// =====================================================================
// Stacje paliw po drodze (jak w ANWB Onderweg): dodaj jednym stuknięciem
// =====================================================================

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