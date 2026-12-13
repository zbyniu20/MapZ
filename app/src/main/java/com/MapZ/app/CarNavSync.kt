package com.MapZ.app

import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import androidx.car.app.CarContext
import androidx.car.app.Session
import androidx.car.app.model.DateTimeWithZone
import androidx.car.app.navigation.NavigationManager
import androidx.car.app.navigation.NavigationManagerCallback
import androidx.car.app.navigation.model.Destination
import androidx.car.app.navigation.model.Maneuver
import androidx.car.app.navigation.model.Step
import androidx.car.app.navigation.model.TravelEstimate
import androidx.car.app.navigation.model.Trip
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import java.util.TimeZone

/**
 * Synchronizacja stanu nawigacji z hostem Android Auto, na poziomie całej SESJI (a nie jednego ekranu).
 * Ekran nawigacji przechodzi w stan „stopped”, gdy ktoś otworzy na nim inny ekran (stacje, podgląd trasy, potwierdzenie),
 * a host musi dostawać dane zawsze: dzięki nim ma manewr, odległość i czas dojazdu także poza naszą mapą (zegary, powiadomienia).
 *
 *  - navigationStarted / navigationEnded przy starcie i końcu jazdy,
 *  - updateTrip tylko przy zmianie manewru, skoku odległości o więcej niż 10 m albo zmianie minuty przyjazdu
 *    (host ogranicza częstość aktualizacji; patrz [TripUpdateGate]),
 *  - „Zakończ nawigację” z hosta ([NavigationManagerCallback.onStopNavigation]).
 */
internal class CarNavigationSync(
    private val carContext: CarContext,
    private val renderer: CarMapRenderer,
    private val session: Session
) {
    private val navigationManager: NavigationManager = carContext.getCarService(NavigationManager::class.java)
    private val tripGate = TripUpdateGate()
    private val alerts = CarHostAlerts(carContext)
    private val handler = Handler(Looper.getMainLooper())
    private var hostKnowsWeNavigate = false
    /** Host kazał zakończyć (inna nawigacja przejęła auto albo stuknięto „X” hosta): nie zgłaszamy się znowu do końca tej jazdy. */
    private var hostStopped = false
    private var pendingStop: Runnable? = null

    init {
        navigationManager.setNavigationManagerCallback(object : NavigationManagerCallback {
            override fun onStopNavigation() = onHostStop()
        })
        session.lifecycle.addObserver(object : DefaultLifecycleObserver {
            // Sesja przestaje być widoczna (rozłączenie, przejście do innej aplikacji): to nie jest polecenie zakończenia jazdy
            override fun onStop(owner: LifecycleOwner) = cancelPendingStop()

            override fun onDestroy(owner: LifecycleOwner) {
                cancelPendingStop()
                if (hostKnowsWeNavigate) {
                    try { navigationManager.navigationEnded() } catch (e: Exception) { logIgnored("CarNavSync", e) }
                    hostKnowsWeNavigate = false
                }
            }
        })
        // Cały czas życia sesji (nie tylko, gdy ekran jest na wierzchu): mapa i host zawsze mają aktualny stan
        session.lifecycleScope.launch {
            NavSession.state.collect { s ->
                // Błąd rysowania albo hosta przy jednym stanie pomija ten stan; kolektor (i cała aplikacja) żyje dalej
                try {
                    renderer.update(s)
                } catch (e: Exception) {
                    android.util.Log.w("MotoNavCar", "renderer", e)
                }
                try {
                    syncNavigationStatus(s)
                } catch (e: Exception) {
                    android.util.Log.w("MotoNavCar", "navigationStatus", e)
                }
                pushTrip(s)
                // Ostrzeżenia także poza naszą mapą: gdy w aucie jest otwarta inna aplikacja, idą jako powiadomienia hosta
                try {
                    alerts.onState(s, session.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED))
                } catch (e: Exception) {
                    android.util.Log.w("MotoNavCar", "alerts", e)
                }
            }
        }
    }

    private fun cancelPendingStop() {
        pendingStop?.let { handler.removeCallbacks(it) }
        pendingStop = null
    }

    /**
     * Host prosi o zakończenie nawigacji. Woła to samo w trzech sytuacjach: stuknięcie „X” hosta, przejęcie auta przez
     * inną nawigację i rozłączenie z samochodem. Tylko pierwsza przerywa jazdę, a na motocyklu jazda na telefonie musi
     * trwać po rozłączeniu. Dlatego stopujemy dopiero po chwili i tylko, jeśli sesja auta nadal jest widoczna;
     * każde zatrzymanie albo zniszczenie sesji (także wolne rozłączanie) anuluje to zadanie.
     */
    private fun onHostStop() {
        hostKnowsWeNavigate = false
        hostStopped = true
        try { navigationManager.navigationEnded() } catch (e: Exception) { logIgnored("CarNavSync", e) }
        cancelPendingStop()
        val r = Runnable {
            pendingStop = null
            if (session.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) NavSession.stop()
        }
        pendingStop = r
        handler.postDelayed(r, STOP_CONFIRM_DELAY_MS)
    }

    private fun syncNavigationStatus(s: NavSession.State) {
        if (s.navigating && !hostKnowsWeNavigate && !hostStopped) {
            try {
                navigationManager.navigationStarted()
                hostKnowsWeNavigate = true
                tripGate.reset()
            } catch (e: Exception) { logIgnored("CarNavSync", e) }
        } else if (!s.navigating) {
            hostStopped = false
            if (hostKnowsWeNavigate) {
                try { navigationManager.navigationEnded() } catch (e: Exception) { logIgnored("CarNavSync", e) }
                hostKnowsWeNavigate = false
            }
        }
    }

    private fun pushTrip(s: NavSession.State) {
        if (!hostKnowsWeNavigate) return
        try {
            val p = s.progress
            val loading = p == null || s.planning || s.rerouting
            val next = p?.nextInstruction
            val key = "${NavSession.currentRouteGen()}|${next?.startIndex}|${next?.sign}"
            val arrivalMinute = (System.currentTimeMillis() + s.etaMs) / 60_000L
            if (!tripGate.shouldUpdate(key, p?.distanceToNextM ?: 0.0, arrivalMinute, loading, SystemClock.elapsedRealtime())) return
            navigationManager.updateTrip(CarTripBuilder.build(s, loading))
        } catch (e: Exception) {
            // Odrzucona aktualizacja nie może zatrzymać nawigacji; następna zmiana ją powtórzy
            android.util.Log.w("MotoNavCar", "updateTrip", e)
        }
    }

    private companion object {
        const val STOP_CONFIRM_DELAY_MS = 1_500L
    }
}

/** Buduje [Trip] dla hosta z bieżącego stanu nawigacji: następny manewr z odległością oraz cel z pozostałym czasem. */
internal object CarTripBuilder {

    fun build(s: NavSession.State, loading: Boolean): Trip {
        val b = Trip.Builder()
        val p = s.progress
        if (loading || p == null) return b.setLoading(true).build()

        val next = p.nextInstruction
        val sign = next?.sign ?: Sign.CONTINUE
        val exit = if (sign == Sign.ROUNDABOUT) CarManeuverMap.roundaboutExit(next?.text) else 0
        val angle = if (sign == Sign.ROUNDABOUT) CarManeuverMap.roundaboutExitAngle(next?.text) else 0
        val type = CarManeuverMap.typeFor(sign, exit, angle)
        val maneuver = Maneuver.Builder(type).apply {
            if (type == Maneuver.TYPE_ROUNDABOUT_ENTER_AND_EXIT_CCW) setRoundaboutExitNumber(exit)
            if (type == Maneuver.TYPE_ROUNDABOUT_ENTER_AND_EXIT_CCW_WITH_ANGLE) setRoundaboutExitAngle(angle)
        }.build()
        val parts = parseInstruction(next?.text ?: "Jedź dalej")
        val step = Step.Builder().setManeuver(maneuver).setCue(next?.text ?: "Jedź dalej").apply {
            parts.road?.takeIf { it.isNotBlank() }?.let { setRoad(it) }
        }.build()

        val now = System.currentTimeMillis()
        val tz = TimeZone.getDefault()
        // Czas do manewru: z czasów odcinków trasy (nie zależy od chwilowej prędkości); gdy ich brak, z prędkości (min. ok. 30 km/h)
        val speedMs = ((s.speedKmh ?: 0) / 3.6).coerceAtLeast(8.3)
        val stepMs = if (p.nextTimeMs > 0L) p.nextTimeMs else (p.distanceToNextM / speedMs * 1000.0).toLong()
        val stepEstimate = TravelEstimate.Builder(carDistance(p.distanceToNextM), DateTimeWithZone.create(now + stepMs, tz))
            .setRemainingTimeSeconds(stepMs / 1000L)
            .build()

        val destName = s.waypoints.lastOrNull()?.label?.takeIf { it.isNotBlank() } ?: "Cel"
        val destination = Destination.Builder().setName(destName).build()
        // Jeden czas do celu (z korkami) wspólny z telefonem i powiadomieniem
        val destEstimate = TravelEstimate.Builder(carDistance(p.remainingM), DateTimeWithZone.create(now + s.etaMs, tz))
            .setRemainingTimeSeconds(s.etaMs / 1000L)
            .build()

        b.addStep(step, stepEstimate)
        // Drugi krok („Potem…”): host może pokazać go w zegarach i powiadomieniach. Odległość i czas liczone od bieżącej pozycji
        p.thenInstruction?.let { then ->
            val thenSign = then.sign
            val thenExit = if (thenSign == Sign.ROUNDABOUT) CarManeuverMap.roundaboutExit(then.text) else 0
            val thenAngle = if (thenSign == Sign.ROUNDABOUT) CarManeuverMap.roundaboutExitAngle(then.text) else 0
            val thenType = CarManeuverMap.typeFor(thenSign, thenExit, thenAngle)
            val thenManeuver = Maneuver.Builder(thenType).apply {
                if (thenType == Maneuver.TYPE_ROUNDABOUT_ENTER_AND_EXIT_CCW) setRoundaboutExitNumber(thenExit)
                if (thenType == Maneuver.TYPE_ROUNDABOUT_ENTER_AND_EXIT_CCW_WITH_ANGLE) setRoundaboutExitAngle(thenAngle)
            }.build()
            val thenStep = Step.Builder().setManeuver(thenManeuver).setCue(then.text).apply {
                parseInstruction(then.text).road?.takeIf { it.isNotBlank() }?.let { setRoad(it) }
            }.build()
            val thenDistM = p.distanceToNextM + p.thenDistanceM
            val thenMs = stepMs + (p.thenDistanceM / speedMs * 1000.0).toLong()
            b.addStep(
                thenStep,
                TravelEstimate.Builder(carDistance(thenDistM), DateTimeWithZone.create(now + thenMs, tz))
                    .setRemainingTimeSeconds(thenMs / 1000L)
                    .build()
            )
        }
        return b.addDestination(destination, destEstimate).setLoading(false).build()
    }
}
