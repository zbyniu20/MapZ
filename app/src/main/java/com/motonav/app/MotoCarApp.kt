package com.motonav.app

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import androidx.car.app.CarAppService
import androidx.car.app.CarContext
import androidx.car.app.Screen
import androidx.car.app.Session
import androidx.car.app.model.Action
import androidx.car.app.model.ActionStrip
import androidx.car.app.model.CarIcon
import androidx.car.app.model.DateTimeWithZone
import androidx.car.app.model.Distance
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
                CarBridge.send(CarCommand.STOP_NAVIGATION)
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
                .setOnClickListener { CarBridge.send(CarCommand.STOP_NAVIGATION) }
                .build()
        } else {
            Action.Builder()
                .setTitle("MotoNav")
                .setOnClickListener { }
                .build()
        }

        val builder = NavigationTemplate.Builder()
            .setActionStrip(ActionStrip.Builder().addAction(mainAction).build())

        val progress = s.progress
        when {
            !s.navigating -> builder.setNavigationInfo(
                MessageInfo.Builder("Zaplanuj trasę w telefonie")
                    .setText("Potem stuknij Start — prowadzenie pojawi się tutaj")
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

    /** Ikona strzałki rysowana w pamięci (bez dodatkowych plików graficznych). */
    private fun arrowIcon(sign: Int): CarIcon = iconCache.getOrPut(sign) {
        val size = 128
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.WHITE
            textSize = 100f
            textAlign = Paint.Align.CENTER
        }
        val y = size / 2f - (paint.descent() + paint.ascent()) / 2f
        canvas.drawText(Sign.arrow(sign), size / 2f, y, paint)
        CarIcon.Builder(IconCompat.createWithBitmap(bitmap)).build()
    }

    private fun carDistance(meters: Double): Distance =
        if (meters < 1000) {
            Distance.create(((meters / 10).toInt() * 10).toDouble(), Distance.UNIT_METERS)
        } else {
            Distance.create(meters / 1000.0, Distance.UNIT_KILOMETERS_P1)
        }
}
