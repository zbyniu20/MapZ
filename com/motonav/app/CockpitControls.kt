package com.motonav.app

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Główny przycisk „Start” ekranu planowania: limonkowa pigułka z jasnym odblaskiem od góry
 * i wolno „oddychającą” poświatą (rysowaną poza granicami przycisku), min. 60 dp wysokości pod rękawice.
 * Poświata jest czytana tylko w fazie rysowania, więc nie wywołuje ponownego składania.
 * Nieaktywny: matowy, bez poświaty i bez animacji.
 */
@Composable
fun CockpitStartButton(
    onClick: () -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    label: String = "Start",
    icon: ImageVector? = AppIcon.Play
) {
    val source = remember { MutableInteractionSource() }
    val glow = if (enabled) {
        rememberInfiniteTransition(label = "startGlow").animateFloat(
            initialValue = 0.16f, targetValue = 0.38f,
            animationSpec = infiniteRepeatable(tween(1400), RepeatMode.Reverse), label = "startGlowValue"
        )
    } else null
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(50),
        color = Color.Transparent,
        interactionSource = source,
        modifier = modifier
            .heightIn(min = 60.dp)
            .pressScale(source, 0.96f)
            .drawBehind {
                val r = size.height / 2f
                if (enabled) {
                    val g = 6.dp.toPx()
                    // Poświata dokładnie wokół przycisku (po tyle samo z każdej strony)
                    drawRoundRect(
                        Cockpit.Accent.copy(alpha = glow?.value ?: 0.2f),
                        topLeft = Offset(-g, -g),
                        size = Size(size.width + 2 * g, size.height + 2 * g),
                        cornerRadius = CornerRadius(r + g)
                    )
                    drawRoundRect(Cockpit.Accent, cornerRadius = CornerRadius(r))
                    drawRoundRect(
                        Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.32f), Color.Transparent)),
                        cornerRadius = CornerRadius(r)
                    )
                } else {
                    drawRoundRect(Color(0xFF2A2F37), cornerRadius = CornerRadius(r))
                }
            }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val fg = if (enabled) Cockpit.OnAccent else Cockpit.TextDim
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(8.dp))
            }
            Text(label, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = fg, maxLines = 1)
        }
    }
}