package com.motonav.app

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

// =====================================================================
// MapZ Cockpit: wygląd w stylu deski rozdzielczej motocykla
// grafit + jeden akcent (bursztyn), cyfry w wąskiej czcionce jak na zegarach
// =====================================================================

/** Kolor akcentu (limonka #A8DD24). Nazwa zostaje dla zgodności ze starszym kodem. */
val MotoOrange = Color(0xFFA8DD24)
const val MOTO_ORANGE_HEX = "#A8DD24"

/** Paleta Cockpit używana w całej aplikacji. */
object Cockpit {
    val Accent = Color(0xFFA8DD24)
    val AccentSoft = Color(0xFFC3EC6B)
    val OnAccent = Color(0xFF141A06)
    // Skala powierzchni, od najgłębszej do najwyższej (każda rola ma jeden kolor w całej aplikacji):
    // Sunken < Ground < Panel < PanelHigh < Inset
    val Sunken = Color(0xFF0B0D10)       // najgłębsze: zakładka pod kartą, obrys krzywizny
    val Ground = Color(0xFF0E1115)       // tło
    val Panel = Color(0xFF15181D)        // karty i panele
    val PanelHigh = Color(0xFF1E2228)    // pola, wyróżnione i wypukłe elementy (odznaki, chipy)
    val Inset = Color(0xFF2A2F37)        // wgłębione: tory suwaków, wyłączone elementy, łuki wskaźników
    val Line = Color(0xFF2C3138)         // obwódki
    val Text = Color(0xFFF2F3F5)
    val TextDim = Color(0xFFA9AFB8)
    val Danger = Color(0xFFFF4D3D)
    val Cool = Color(0xFF4DA3FF)         // proste odcinki trasy
}

/** Cyfry jak na zegarach motocykla (Barlow Condensed). */
val NumberFont = FontFamily(
    Font(R.font.barlow_condensed_medium, FontWeight.Medium),
    Font(R.font.barlow_condensed_semibold, FontWeight.SemiBold),
    Font(R.font.barlow_condensed_bold, FontWeight.Bold)
)

/** Tekst (Inter). */
val TextFont = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
    Font(R.font.inter_bold, FontWeight.Bold)
)

/** Tryb mapy (dzień / noc). Panele aplikacji są zawsze grafitowe; tryb zmienia mapę i ikony paska stanu. */
object ThemeState {
    var dark by mutableStateOf(false)
}

private val CockpitColors = darkColorScheme(
    primary = Cockpit.Accent,
    onPrimary = Cockpit.OnAccent,
    primaryContainer = Color(0xFF2A3410),
    onPrimaryContainer = Color(0xFFE8FFB3),
    secondary = Cockpit.AccentSoft,
    onSecondary = Cockpit.OnAccent,
    secondaryContainer = Color(0xFF252D12),
    onSecondaryContainer = Color(0xFFEFFFCC),
    background = Cockpit.Ground,
    onBackground = Cockpit.Text,
    surface = Cockpit.Panel,
    onSurface = Cockpit.Text,
    surfaceVariant = Cockpit.PanelHigh,
    onSurfaceVariant = Cockpit.TextDim,
    outline = Cockpit.Line,
    error = Cockpit.Danger,
    onError = Color.White
)

private val CockpitShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp)
)

private val CockpitTypography = Typography().run {
    copy(
        displayLarge = displayLarge.copy(fontFamily = NumberFont, fontWeight = FontWeight.Bold),
        displayMedium = displayMedium.copy(fontFamily = NumberFont, fontWeight = FontWeight.Bold),
        displaySmall = displaySmall.copy(fontFamily = NumberFont, fontWeight = FontWeight.Bold),
        headlineLarge = headlineLarge.copy(fontFamily = NumberFont, fontWeight = FontWeight.SemiBold),
        headlineMedium = headlineMedium.copy(fontFamily = NumberFont, fontWeight = FontWeight.SemiBold),
        headlineSmall = headlineSmall.copy(fontFamily = NumberFont, fontWeight = FontWeight.SemiBold),
        titleLarge = titleLarge.copy(fontFamily = TextFont, fontWeight = FontWeight.SemiBold),
        titleMedium = titleMedium.copy(fontFamily = TextFont, fontWeight = FontWeight.SemiBold),
        titleSmall = titleSmall.copy(fontFamily = TextFont),
        bodyLarge = bodyLarge.copy(fontFamily = TextFont),
        bodyMedium = bodyMedium.copy(fontFamily = TextFont),
        bodySmall = bodySmall.copy(fontFamily = TextFont),
        labelLarge = labelLarge.copy(fontFamily = TextFont, fontWeight = FontWeight.SemiBold),
        labelMedium = labelMedium.copy(fontFamily = TextFont),
        labelSmall = labelSmall.copy(fontFamily = TextFont)
    )
}

/** Motyw aplikacji MapZ Cockpit. */
@Composable
fun MotoTheme(content: @Composable () -> Unit) {
    val mapDark = ThemeState.dark
    val view = LocalView.current
    SideEffect {
        // Ikony paska stanu: ciemne na jasnej mapie (dzień), jasne na ciemnej (noc)
        val window = (view.context as? Activity)?.window
        if (window != null) {
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !mapDark
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = false
        }
    }
    MaterialTheme(
        colorScheme = CockpitColors,
        shapes = CockpitShapes,
        typography = CockpitTypography,
        content = content
    )
}
