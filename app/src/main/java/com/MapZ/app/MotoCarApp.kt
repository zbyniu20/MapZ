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
            "blank" -> {   // prawie niewidoczna kropka: pusta bitmapa bywa odrzucana przez host
                p.style = Paint.Style.FILL
                p.color = android.graphics.Color.argb(24, 255, 255, 255)
                c.drawCircle(s / 2, s / 2, s * 0.03f, p)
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

        // Schowane przyciski (nawigacja bez dotyku od kilku sekund): host wymaga paska akcji, więc zostaje jeden przezroczysty przycisk (bez widocznej ikony),
        // bez przycisków mapy; dotyk ekranu przywraca pełny pasek
        if (s.navigating && renderer.controlsHidden) {
            return NavigationTemplate.Builder()
                .setActionStrip(ActionStrip.Builder().addAction(Action.Builder().setIcon(CarIcons.get("blank"))
                    .setOnClickListener { }.build()).build())
                .build()
        }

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
                // Zakończenie jazdy jednym stuknięciem w aucie łatwo przypadkiem trafić: pytamy o potwierdzenie
                Action.Builder().setIcon(CarIcons.get("close"))
                    .setOnClickListener { screenManager.push(CarConfirmStopScreen(carContext)) }.build()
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

        // Przerwana jazda (np. po ubiciu procesu): wznowienie jednym stuknięciem, na samej górze listy
        val resume = NavSession.pendingResume()
        if (resume != null) {
            val dest = resume.remaining.lastOrNull()?.label?.takeIf { it.isNotBlank() } ?: "cel"
            list.addItem(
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
                .addText(plural(storage.loadFavorites().size, "miejsce", "miejsca", "miejsc"))
                .setBrowsable(true)
                .setOnClickListener { screenManager.push(CarFavoritesScreen(carContext, renderer)) }
                .build()
        )
        list.addItem(
            Row.Builder().setTitle("Ostatnie trasy")
                .addText(plural(storage.loadRecentRoutes().size, "trasa", "trasy", "tras"))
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
            error = "Brak połączenia z internetem. Sprawdź zasięg w telefonie."
            invalidate()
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
                error = "Brak sygnału GPS. Wyjedź na otwartą przestrzeń i spróbuj ponownie."
                invalidate()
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
            error = firstError?.let { userErrorText(it, "Nie udało się wyznaczyć trasy") } ?: "Nie udało się wyznaczyć trasy"
            invalidate()
        } else if (others.any { it.second != null }) {
            publish()   // jedno dodatkowe odświeżenie na wszystkie pozostałe warianty (limity odświeżeń hosta)
        }
    }

    override fun build(): Template {
        val err = error ?: if (waitingForGps) "Czekam na sygnał GPS…" else null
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
// Potwierdzenie zakończenia nawigacji (przycisk X na pasku)
// =====================================================================

class CarConfirmStopScreen(carContext: CarContext) : SafeScreen(carContext) {

    override fun build(): Template =
        MessageTemplate.Builder("Zakończyć nawigację?")
            .setTitle("MapZ")
            .setHeaderAction(Action.BACK)
            .addAction(
                Action.Builder().setTitle("Zakończ")
                    .setBackgroundColor(CarColor.RED)
                    .setOnClickListener {
                        NavSession.stop()
                        screenManager.popToRoot()
                    }.build()
            )
            .addAction(
                Action.Builder().setTitle("Wróć")
                    .setOnClickListener { screenManager.pop() }.build()
            )
            .build()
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