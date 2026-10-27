package com.motonav.app

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

/** Stan nawigacji widoczny na ekranie w samochodzie. */
data class CarNavState(
    val navigating: Boolean = false,
    val arrived: Boolean = false,
    val progress: NavProgress? = null,
    val routePoints: List<GeoPoint> = emptyList(),
    val location: GeoPoint? = null,
    val bearing: Double = 0.0,
    val destinationName: String = "",
    val rerouting: Boolean = false,
    val planning: Boolean = false,      // trwa wyznaczanie trasy wybranej w samochodzie
    val message: String? = null         // np. komunikat o błędzie
)

/** Polecenia z ekranu w samochodzie do aplikacji w telefonie. */
sealed class CarCommand {
    /** Zakończ nawigację. */
    object StopNavigation : CarCommand()

    /** Jedź do miejsca (z Twojej pozycji). */
    data class NavigateTo(val place: Place) : CarCommand()

    /** Jedź zapisaną trasą (z "Ostatnich tras"). */
    data class StartSavedRoute(val route: SavedRoute) : CarCommand()
}

/**
 * "Most" między telefonem a Android Auto.
 * Telefon wysyła tu stan nawigacji, a ekran w samochodzie go czyta i wysyła polecenia.
 */
object CarBridge {
    private val _state = MutableStateFlow(CarNavState())
    val state: StateFlow<CarNavState> = _state

    private val _commands = MutableSharedFlow<CarCommand>(extraBufferCapacity = 8)
    val commands: SharedFlow<CarCommand> = _commands

    fun publish(newState: CarNavState) {
        _state.value = newState
    }

    fun send(command: CarCommand) {
        _commands.tryEmit(command)
    }
}
