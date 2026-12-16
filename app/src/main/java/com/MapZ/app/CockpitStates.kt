package com.MapZ.app

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Pusty stan w stylu Cockpit: ikona w kółku z lekką poświatą, krótki tytuł i jedno zdanie wyjaśnienia.
 * [compact] to mniejsza wersja do wnętrza list i paneli, [error] zmienia limonkę na czerwień.
 */
@Composable
fun CockpitEmptyState(
    icon: ImageVector,
    title: String,
    text: String,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    error: Boolean = false,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    val tint = if (error) Cockpit.Danger else Cockpit.Accent
    val ring = if (compact) 44.dp else 64.dp
    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = if (compact) 12.dp else 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(ring).drawBehind {
                if (!CockpitMode.amber) drawCircle(tint.copy(alpha = 0.10f), radius = size.minDimension * 0.62f)
            },
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier.size(ring).clip(cockpitRoundShape(ring.value)).background(Cockpit.PanelHigh)
                    .border(1.dp, tint.copy(alpha = 0.35f), cockpitRoundShape(ring.value)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(if (compact) 22.dp else 30.dp))
            }
        }
        if (title.isNotBlank()) {
            Spacer(Modifier.height(if (compact) 8.dp else 14.dp))
            Text(title, fontSize = if (compact) 16.sp else 18.sp, fontWeight = FontWeight.Bold,
                color = Cockpit.Text, textAlign = TextAlign.Center)
        }
        if (text.isNotBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(text, fontSize = 14.sp, color = Cockpit.TextDim, textAlign = TextAlign.Center)
        }
        // Jedna główna akcja pod komunikatem (np. „Spróbuj ponownie”), żeby błąd nie kończył się ślepą uliczką
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(if (compact) 10.dp else 16.dp))
            CockpitOutlineButton(onClick = onAction, minHeight = 48.dp) {
                Text(actionLabel, color = Cockpit.Text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

/**
 * Szkielet panelu trasy (czas dojazdu, dwie linie szczegółów i przycisk): pokazuje kształt wyniku
 * jeszcze przed jego policzeniem, więc panel nie skacze, gdy trasa się pojawi. Tak samo pulsuje jak [CockpitSkeletonRows].
 */
@Composable
fun CockpitSkeletonPanel(label: String, modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "skeletonPanel")
    val pulse = transition.animateFloat(
        initialValue = 0.35f, targetValue = 0.85f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "skeletonPanelPulse"
    )
    Column(modifier = modifier.fillMaxWidth()) {
        Text(label, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Cockpit.TextDim)
        Spacer(Modifier.height(10.dp))
        Column(modifier = Modifier.graphicsLayer { alpha = pulse.value }) {
            Box(Modifier.fillMaxWidth(0.46f).height(44.dp).clip(RoundedCornerShape(10.dp)).background(Cockpit.PanelHigh))
            Spacer(Modifier.height(12.dp))
            Box(Modifier.fillMaxWidth(0.70f).height(14.dp).clip(RoundedCornerShape(7.dp)).background(Cockpit.PanelHigh))
            Spacer(Modifier.height(8.dp))
            Box(Modifier.fillMaxWidth(0.52f).height(12.dp).clip(RoundedCornerShape(6.dp)).background(Cockpit.PanelHigh.copy(alpha = 0.7f)))
            Spacer(Modifier.height(16.dp))
            Box(Modifier.fillMaxWidth().height(52.dp).clip(CockpitShape.Pill).background(Cockpit.PanelHigh))
        }
    }
}

/**
 * Szkielet ładowania listy: ciemne prostokąty (kółko i dwie linie) lekko pulsują.
 * Puls jest czytany w fazie rysowania (graphicsLayer), więc nie wywołuje rekompozycji.
 */
@Composable
fun CockpitSkeletonRows(count: Int = 4, modifier: Modifier = Modifier, withIcon: Boolean = true) {
    val transition = rememberInfiniteTransition(label = "skeleton")
    val pulse = transition.animateFloat(
        initialValue = 0.35f, targetValue = 0.85f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "skeletonPulse"
    )
    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
            .graphicsLayer { alpha = pulse.value },
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        repeat(count) { i ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (withIcon) {
                    Box(Modifier.size(44.dp).clip(cockpitRoundShape(44f)).background(Cockpit.PanelHigh))
                    Spacer(Modifier.width(14.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Box(
                        Modifier.fillMaxWidth(if (i % 2 == 0) 0.62f else 0.48f).height(14.dp)
                            .clip(RoundedCornerShape(7.dp)).background(Cockpit.PanelHigh)
                    )
                    Spacer(Modifier.height(8.dp))
                    Box(
                        Modifier.fillMaxWidth(if (i % 2 == 0) 0.40f else 0.55f).height(11.dp)
                            .clip(RoundedCornerShape(6.dp)).background(Cockpit.PanelHigh.copy(alpha = 0.7f))
                    )
                }
            }
        }
    }
}