package com.motonav.app

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

/** Kolor akcentu (niebieski jak w Mapach Google). Nazwa zostaje dla zgodności ze starszym kodem. */
val MotoOrange = Color(0xFF1A73E8)
const val MOTO_ORANGE_HEX = "#3B2DE6"   // początkowy kolor linii trasy (zaraz nadpisywany wg trybu dzień/noc)

/** Tryb jasny / ciemny całej aplikacji. Ustawiany przez ekran mapy razem ze stylem mapy (dzień / noc). */
object ThemeState {
    var dark by mutableStateOf(false)
}

/** Kolory jak w Mapach Google: tryb jasny. */
private val GoogleLight = lightColorScheme(
    primary = Color(0xFF1A73E8),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD2E3FC),
    onPrimaryContainer = Color(0xFF174EA6),
    secondary = Color(0xFF188038),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE6F4EA),
    onSecondaryContainer = Color(0xFF0D652D),
    background = Color.White,
    onBackground = Color(0xFF202124),
    surface = Color.White,
    onSurface = Color(0xFF202124),
    surfaceVariant = Color(0xFFF1F3F4),
    onSurfaceVariant = Color(0xFF5F6368),
    outline = Color(0xFFDADCE0),
    error = Color(0xFFD93025),
    onError = Color.White
)

/** Kolory jak w Mapach Google: tryb ciemny. */
private val GoogleDark = darkColorScheme(
    primary = Color(0xFF8AB4F8),
    onPrimary = Color(0xFF062E6F),
    primaryContainer = Color(0xFF1E3A5F),
    onPrimaryContainer = Color(0xFFD2E3FC),
    secondary = Color(0xFF81C995),
    onSecondary = Color(0xFF0D3A1C),
    secondaryContainer = Color(0xFF1E3B28),
    onSecondaryContainer = Color(0xFFCEEAD6),
    background = Color(0xFF202124),
    onBackground = Color(0xFFE8EAED),
    surface = Color(0xFF202124),
    onSurface = Color(0xFFE8EAED),
    surfaceVariant = Color(0xFF303134),
    onSurfaceVariant = Color(0xFFBDC1C6),
    outline = Color(0xFF5F6368),
    error = Color(0xFFF28B82),
    onError = Color(0xFF202124)
)

private val GoogleShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp)
)

/** Motyw aplikacji w stylu Map Google: jasny w dzień, ciemny w nocy (razem z mapą). */
@Composable
fun MotoTheme(content: @Composable () -> Unit) {
    val dark = ThemeState.dark
    val view = LocalView.current
    SideEffect {
        // Ikony paska stanu: ciemne na jasnej mapie, jasne na ciemnej
        val window = (view.context as? Activity)?.window
        if (window != null) {
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !dark
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !dark
        }
    }
    MaterialTheme(
        colorScheme = if (dark) GoogleDark else GoogleLight,
        shapes = GoogleShapes,
        content = content
    )
}
