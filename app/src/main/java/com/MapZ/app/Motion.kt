package com.MapZ.app

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp

/**
 * Wspólne czasy i krzywa animacji w całej aplikacji (krótko, żeby nie przeszkadzać w jeździe):
 * wejście elementu wolniejsze niż wyjście, zmiana rozmiaru pośrodku.
 */
object MotionTokens {
    const val EXIT_MS = 120
    const val ENTER_MS = 180
    const val RESIZE_MS = 220
    const val PANEL_MS = 260
    val easing = FastOutSlowInEasing
}

/**
 * Jedna wspólna sprężyna w całym interfejsie (krytyczne tłumienie, bez odbić): [follow] = false dla zmian układu (rozmiar
 * karty), true dla wartości, które podążają za danymi (pierścień skrętu, prędkość, poświata, pasek postępu), wolniej i płynniej.
 */
fun <T> motionSpring(follow: Boolean = false) =
    androidx.compose.animation.core.spring<T>(dampingRatio = 1f, stiffness = if (follow) 50f else 300f)

/** Czas i krzywa wejścia / wyjścia / zmiany rozmiaru wg [MotionTokens]. */
fun <T> motionEnter() = tween<T>(MotionTokens.ENTER_MS, easing = MotionTokens.easing)
fun <T> motionExit() = tween<T>(MotionTokens.EXIT_MS, easing = MotionTokens.easing)
fun <T> motionResize() = tween<T>(MotionTokens.RESIZE_MS, easing = MotionTokens.easing)

/**
 * Łagodne pojawienie się elementu: przesunięcie i zanikanie w ok. 260 ms.
 * Krótki czas, żeby nie przeszkadzać w jeździe.
 */
@Composable
fun Modifier.enterMotion(fromBottom: Boolean = false, durationMs: Int = MotionTokens.PANEL_MS): Modifier {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        progress.animateTo(1f, tween(durationMs, easing = MotionTokens.easing))
    }
    // Wartość czytana dopiero w fazie rysowania: animacja nie rekomponuje całego ekranu co klatkę
    return this.graphicsLayer {
        val p = progress.value
        alpha = p
        translationY = if (fromBottom) (1f - p) * 48.dp.toPx() else (1f - p) * -24.dp.toPx()
    }
}
