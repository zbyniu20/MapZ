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
 * Łagodne pojawienie się elementu: przesunięcie i zanikanie w ok. 260 ms.
 * Krótki czas, żeby nie przeszkadzać w jeździe.
 */
@Composable
fun Modifier.enterMotion(fromBottom: Boolean = false, durationMs: Int = 260): Modifier {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        progress.animateTo(1f, tween(durationMs, easing = FastOutSlowInEasing))
    }
    // Wartość czytana dopiero w fazie rysowania: animacja nie rekomponuje całego ekranu co klatkę
    return this.graphicsLayer {
        val p = progress.value
        alpha = p
        translationY = if (fromBottom) (1f - p) * 48.dp.toPx() else (1f - p) * -24.dp.toPx()
    }
}
