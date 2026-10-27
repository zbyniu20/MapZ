package com.motonav.app

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** Główny kolor aplikacji: pomarańczowy, jak linia trasy na mapie. */
val MotoOrange = Color(0xFFFF6B1A)
const val MOTO_ORANGE_HEX = "#FF6B1A"

private val MotoColors = darkColorScheme(
    primary = MotoOrange,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF3A2416),
    onPrimaryContainer = Color(0xFFFFD2B8),
    secondary = Color(0xFFFFB066),
    onSecondary = Color(0xFF1C1D20),
    background = Color(0xFF121314),
    onBackground = Color(0xFFF2F2F2),
    surface = Color(0xFF1C1D20),
    onSurface = Color(0xFFF2F2F2),
    surfaceVariant = Color(0xFF2A2C30),
    onSurfaceVariant = Color(0xFFB8BABF),
    outline = Color(0xFF4A4D52),
    error = Color(0xFFFF5A52),
    onError = Color.White
)

private val MotoShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp)
)

/** Ciemny motyw aplikacji: czytelny w słońcu i nie oślepia w nocy. */
@Composable
fun MotoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MotoColors,
        shapes = MotoShapes,
        content = content
    )
}
