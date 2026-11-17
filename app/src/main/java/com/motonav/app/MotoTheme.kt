package com.motonav.app

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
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

/** Wygląd paneli Cockpit: ciemny (domyślny) albo jasny. Wybierany w Ustawieniach. */
object CockpitMode {
    var light by mutableStateOf(false)
}

/** Zestaw kolorów jednego wyglądu (ciemnego albo jasnego). */
private class CockpitPalette(
    val accent: Color, val accentSoft: Color, val onAccent: Color,
    val sunken: Color, val ground: Color, val panel: Color, val panelHigh: Color,
    val inset: Color, val line: Color, val text: Color, val textDim: Color,
    val danger: Color, val cool: Color, val softRed: Color
)

private val DarkPalette = CockpitPalette(
    accent = Color(0xFFA8DD24), accentSoft = Color(0xFFC3EC6B), onAccent = Color(0xFF141A06),
    sunken = Color(0xFF0B0D10), ground = Color(0xFF0E1115), panel = Color(0xFF15181D),
    panelHigh = Color(0xFF1E2228), inset = Color(0xFF2A2F37), line = Color(0xFF2C3138),
    text = Color(0xFFF2F3F5), textDim = Color(0xFFA9AFB8),
    danger = Color(0xFFFF4D3D), cool = Color(0xFF4DA3FF), softRed = Color(0xFFFF8A7F)
)

// Jasny: ciemniejsza limonka (żeby tekst i ikony w kolorze akcentu miały kontrast na bieli), biały tekst na akcencie.
// Ta sama rodzina barw co limonka #A8DD24 z ciemnego wyglądu (odcień ok. 85°), więc obie wersje to jedna marka.
// Kontrast białego tekstu na akcencie: ok. 4,8:1 (WCAG AA).
private val LightPalette = CockpitPalette(
    accent = Color(0xFF4A8000), accentSoft = Color(0xFF5C8E00), onAccent = Color(0xFFFFFFFF),
    sunken = Color(0xFFE3E6EA), ground = Color(0xFFF4F5F7), panel = Color(0xFFFFFFFF),
    panelHigh = Color(0xFFEEF0F3), inset = Color(0xFFDDE1E6), line = Color(0xFFD0D5DB),
    text = Color(0xFF14181D), textDim = Color(0xFF5A626D),
    danger = Color(0xFFD93025), cool = Color(0xFF1A6FD6), softRed = Color(0xFFC5221F)
)

private val pal: CockpitPalette get() = if (CockpitMode.light) LightPalette else DarkPalette

/**
 * Paleta Cockpit używana w całej aplikacji. Kolory powierzchni i tekstu zależą od [CockpitMode]
 * (odczyt w kompozycji lub rysowaniu odświeża ekran przy zmianie).
 */
object Cockpit {
    val Accent: Color get() = pal.accent
    val AccentSoft: Color get() = pal.accentSoft
    val OnAccent: Color get() = pal.onAccent
    // Skala powierzchni, od najgłębszej do najwyższej (każda rola ma jeden kolor w całej aplikacji):
    // Sunken < Ground < Panel < PanelHigh < Inset
    val Sunken: Color get() = pal.sunken         // najgłębsze: zakładka pod kartą, obrys krzywizny
    val Ground: Color get() = pal.ground         // tło
    val Panel: Color get() = pal.panel           // karty i panele
    val PanelHigh: Color get() = pal.panelHigh   // pola, wyróżnione i wypukłe elementy (odznaki, chipy)
    val Inset: Color get() = pal.inset           // wgłębione: tory suwaków, wyłączone elementy, łuki wskaźników
    val Line: Color get() = pal.line             // obwódki
    val Text: Color get() = pal.text
    val TextDim: Color get() = pal.textDim
    val Danger: Color get() = pal.danger
    val Cool: Color get() = pal.cool             // proste odcinki trasy
    val AlertRed = Color(0xFFD93025)     // alarmy: fotoradar, przekroczenie prędkości, zakończenie
    val SoftRed: Color get() = pal.softRed       // czerwień tekstów błędów (jasna na ciemnym, ciemna na jasnym tle)
    val GoodGreen = Color(0xFF188038)    // zysk czasu, „dobrze” na jasnym tle
}

/** Najczęstsze kształty w aplikacji w jednym miejscu (zmiana tu zmienia wygląd wszędzie). */
object CockpitShape {
    /** Pigułka: przyciski, chipy, paski. */
    val Pill = RoundedCornerShape(50)
    /** Duże zaokrąglenie: okna, arkusze, główne panele. */
    val Sheet = RoundedCornerShape(28.dp)
    /** Karty, kafelki, pola. */
    val Card = RoundedCornerShape(16.dp)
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
    primary = DarkPalette.accent,
    onPrimary = DarkPalette.onAccent,
    primaryContainer = Color(0xFF2A3410),
    onPrimaryContainer = Color(0xFFE8FFB3),
    secondary = DarkPalette.accentSoft,
    onSecondary = DarkPalette.onAccent,
    secondaryContainer = Color(0xFF252D12),
    onSecondaryContainer = Color(0xFFEFFFCC),
    background = DarkPalette.ground,
    onBackground = DarkPalette.text,
    surface = DarkPalette.panel,
    onSurface = DarkPalette.text,
    surfaceVariant = DarkPalette.panelHigh,
    onSurfaceVariant = DarkPalette.textDim,
    outline = DarkPalette.line,
    error = DarkPalette.danger,
    onError = Color.White
)

private val CockpitLightColors = lightColorScheme(
    primary = LightPalette.accent,
    onPrimary = LightPalette.onAccent,
    primaryContainer = Color(0xFFD3EBDA),
    onPrimaryContainer = Color(0xFF0B2A14),
    secondary = LightPalette.accentSoft,
    onSecondary = LightPalette.onAccent,
    secondaryContainer = Color(0xFFE1F0E6),
    onSecondaryContainer = Color(0xFF0B2A14),
    background = LightPalette.ground,
    onBackground = LightPalette.text,
    surface = LightPalette.panel,
    onSurface = LightPalette.text,
    surfaceVariant = LightPalette.panelHigh,
    onSurfaceVariant = LightPalette.textDim,
    outline = LightPalette.line,
    error = LightPalette.danger,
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
        colorScheme = if (CockpitMode.light) CockpitLightColors else CockpitColors,
        shapes = CockpitShapes,
        typography = CockpitTypography,
        content = content
    )
}
