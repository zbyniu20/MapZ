package com.motonav.app

import android.content.Intent
import androidx.car.app.CarAppService
import androidx.car.app.CarContext
import androidx.car.app.Screen
import androidx.car.app.Session
import androidx.car.app.constraints.ConstraintManager
import androidx.car.app.model.Action
import androidx.car.app.model.ActionStrip
import androidx.car.app.model.CarIcon
import androidx.car.app.model.DateTimeWithZone
import androidx.car.app.model.Distance
import androidx.car.app.model.ItemList
import androidx.car.app.model.ListTemplate
import androidx.car.app.model.Row
import androidx.car.app.model.Template
import androidx.car.app.navigation.NavigationManager
import androidx.car.app.navigation.NavigationManagerCallback
import androidx.car.app.navigation.model.Maneuver
import androidx.car.app.navigation.model.MessageInfo
import androidx.car.app.navigation.model.NavigationTemplate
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
import kotlinx.coroutines.launch
import java.util.TimeZone

// =====================================================================
// Android Auto: wejście do aplikacji w samochodzie
// =====================================================================

/** Usługa, przez którą Android Auto uruchamia MotoNav w samochodzie. */
class MotoCarAppService : CarAppService() {
    // Aplikacja prywatna: pozwalamy na połączenie z każdym systemem Android Auto
    override fun createHostValidator(): HostValidator = HostValidator.ALLOW_ALL_HOSTS_VALIDATOR

    override fun onCreateSession(): Session = MotoCarSession()
}

class MotoCarSession : Session() {
    override fun onCreateScreen(intent: Intent): Screen = MotoCarScreen(carContext)
}

// =====================================================================
// Ekran nawigacji w samochodzie
// =====================================================================

class MotoCarScreen(carContext: CarContext) : Screen(carContext) {

    private val renderer = CarMapRenderer(carContext)
    private val navigationManager = carContext.getCarService(NavigationManager::class.java)
    private var state = CarBridge.state.value
    private var hostKnowsWeNavigate = false
    private val iconCache = mutableMapOf<Int, CarIcon>()

    init {
        lifecycle.addObserver(renderer)

        // "Zakończ nawigację" z systemu samochodu (np. gdy włączysz inną nawigację)
        navigationManager.setNavigationManagerCallback(object : NavigationManagerCallback {
            override fun onStopNavigation() {
                CarBridge.send(CarCommand.StopNavigation)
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

        // Każda zmiana w telefonie od razu odświeża ekran w samochodzie
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                CarBridge.state.collect { newState ->
                    state = newState
                    syncNavigationStatus(newState)
                    renderer.update(newState)
                    invalidate()
                }
            }
        }
    }

    private fun syncNavigationStatus(s: CarNavState) {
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

    override fun onGetTemplate(): Template {
        val s = state

        val mainAction = if (s.navigating) {
            Action.Builder()
                .setTitle("Zakończ")
                .setOnClickListener { CarBridge.send(CarCommand.StopNavigation) }
                .build()
        } else {
            // Wybór celu prosto z ekranu samochodu
            Action.Builder()
                .setTitle("Cel")
                .setOnClickListener { screenManager.push(CarDestinationScreen(carContext)) }
                .build()
        }

        val builder = NavigationTemplate.Builder()
            .setActionStrip(ActionStrip.Builder().addAction(mainAction).build())

        val progress = s.progress
        when {
            s.planning -> builder.setNavigationInfo(
                RoutingInfo.Builder().setLoading(true).build()
            )

            !s.navigating && s.message != null -> builder.setNavigationInfo(
                MessageInfo.Builder("Nie udało się").setText(s.message).build()
            )

            !s.navigating -> builder.setNavigationInfo(
                MessageInfo.Builder("Dokąd jedziemy?")
                    .setText("Stuknij „Cel” albo zaplanuj trasę w telefonie")
                    .build()
            )

            s.arrived -> builder.setNavigationInfo(
                MessageInfo.Builder("Jesteś u celu").setText(s.destinationName).build()
            )

            progress == null -> builder.setNavigationInfo(
                RoutingInfo.Builder().setLoading(true).build()
            )

            else -> {
                val next = progress.nextInstruction
                val sign = next?.sign ?: Sign.CONTINUE
                val maneuver = Maneuver.Builder(maneuverType(sign))
                    .setIcon(arrowIcon(sign))
                    .build()
                val text = if (s.rerouting) "Wyznaczam nową trasę…" else (next?.text ?: "Jedź dalej")
                val step = Step.Builder(text).setManeuver(maneuver).build()

                builder.setNavigationInfo(
                    RoutingInfo.Builder()
                        .setCurrentStep(step, carDistance(progress.distanceToNextM))
                        .build()
                )
                builder.setDestinationTravelEstimate(
                    TravelEstimate.Builder(
                        carDistance(progress.remainingM),
                        DateTimeWithZone.create(
                            System.currentTimeMillis() + progress.remainingTimeMs,
                            TimeZone.getDefault()
                        )
                    ).setRemainingTimeSeconds(progress.remainingTimeMs / 1000).build()
                )
            }
        }
        return builder.build()
    }

    /** Zamiana manewru z GraphHoppera na manewr Android Auto. */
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

    /** Ikona strzałki: ta sama wektorowa strzałka co w telefonie. */
    private fun arrowIcon(sign: Int): CarIcon = iconCache.getOrPut(sign) {
        CarIcon.Builder(IconCompat.createWithBitmap(ManeuverIcons.bitmap(sign, 128))).build()
    }

    private fun carDistance(meters: Double): Distance =
        if (meters < 1000) {
            Distance.create(((meters / 10).toInt() * 10).toDouble(), Distance.UNIT_METERS)
        } else {
            Distance.create(meters / 1000.0, Distance.UNIT_KILOMETERS_P1)
        }
}


// =====================================================================
// Wybór celu w samochodzie
// =====================================================================

/** Najwięcej pozycji na liście, ile pozwala system samochodu. */
private fun listLimit(carContext: CarContext): Int = try {
    carContext.getCarService(ConstraintManager::class.java)
        .getContentLimit(ConstraintManager.CONTENT_LIMIT_TYPE_LIST)
} catch (e: Exception) {
    6
}

/** "Dokąd jedziemy?": Dom, Praca, Ulubione, Ostatnie trasy. */
class CarDestinationScreen(carContext: CarContext) : Screen(carContext) {

    override fun onGetTemplate(): Template {
        val storage = AppStorage(carContext)
        val home = storage.loadHome()
        val work = storage.loadWork()
        val list = ItemList.Builder()

        list.addItem(placeRow("Dom", home, "Ustaw dom w telefonie"))
        list.addItem(placeRow("Praca", work, "Ustaw pracę w telefonie"))
        list.addItem(
            Row.Builder()
                .setTitle("Ulubione")
                .addText("${storage.loadFavorites().size} miejsc")
                .setBrowsable(true)
                .setOnClickListener { screenManager.push(CarFavoritesScreen(carContext)) }
                .build()
        )
        list.addItem(
            Row.Builder()
                .setTitle("Ostatnie trasy")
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
            row.setOnClickListener {
                CarBridge.send(CarCommand.NavigateTo(place))
                screenManager.popToRoot()
            }
        }
        return row.build()
    }
}

/** Ulubione miejsca. */
class CarFavoritesScreen(carContext: CarContext) : Screen(carContext) {

    override fun onGetTemplate(): Template {
        val favorites = AppStorage(carContext).loadFavorites().take(listLimit(carContext))
        val list = ItemList.Builder().setNoItemsMessage("Brak ulubionych. Dodaj je w telefonie przyciskiem „Zapisz”.")
        favorites.forEach { place ->
            val row = Row.Builder()
                .setTitle(place.name)
                .setOnClickListener {
                    CarBridge.send(CarCommand.NavigateTo(place))
                    screenManager.popToRoot()
                }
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

/** Ostatnio przejechane trasy. */
class CarRecentRoutesScreen(carContext: CarContext) : Screen(carContext) {

    override fun onGetTemplate(): Template {
        val routes = AppStorage(carContext).loadRecentRoutes().take(listLimit(carContext))
        val list = ItemList.Builder().setNoItemsMessage("Brak tras. Trasa zapisuje się, gdy uruchomisz nawigację.")
        routes.forEach { r ->
            list.addItem(
                Row.Builder()
                    .setTitle(r.name)
                    .addText("${formatKm(r.distanceM)} · ${formatDuration(r.timeMs)} · ${profileLabel(r.profile)}")
                    .setOnClickListener {
                        CarBridge.send(CarCommand.StartSavedRoute(r))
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
