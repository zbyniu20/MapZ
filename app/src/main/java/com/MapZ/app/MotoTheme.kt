package com.MapZ.app

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Shapes
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
    /** Styl graficzny: false = Klasyczny (grafit i limonka), true = Bursztyn (nocny bursztyn / dzienne aluminium). */
    var amber by mutableStateOf(false)
    /** Trzeci styl: „Szkło” (półprzezroczyste panele, pomarańcz i cyjan). Wyklucza się z [amber]. */
    var glass by mutableStateOf(false)

    /** Ustawia flagi stylu na podstawie `AppSettings.uiStyle` („classic”, „amber” albo „glass”). */
    fun applyStyle(id: String) {
        amber = id == "amber"
        glass = id == "glass"
    }
}

/** Zestaw kolorów jednego wyglądu (ciemnego albo jasnego). [fill] to kolor wypełnień (przyciski, tory przełączników). */
private class CockpitPalette(
    val accent: Color, val accentSoft: Color, val onAccent: Color, val fill: Color = accent,
    val etaText: Color = accentSoft,
    val sunken: Color, val ground: Color, val panel: Color, val panelHigh: Color,
    val inset: Color, val line: Color, val text: Color, val textDim: Color,
    val danger: Color, val cool: Color, val softRed: Color
)

private val DarkPalette = CockpitPalette(
    accent = Color(0xFFA8DD24), accentSoft = Color(0xFFC3EC6B), onAccent = Color(0xFF141A06),
    sunken = Color(0xFF0B0D10), ground = Color(0xFF0E1115), panel = Color(0xFF15181D),
    panelHigh = Color(0xFF1E2228), inset = Color(0xFF2A2F37), line = Color(0xFF2C3138),
    text = Color(0xFFF2F3F5), textDim = Color(0xFFA9AFB8),
    danger = Color(0xFFFF5F50), cool = Color(0xFF4DA3FF), softRed = Color(0xFFFF8A7F)
)

// Jasny: ciemniejsza limonka (żeby tekst i ikony w kolorze akcentu miały kontrast na bieli), biały tekst na akcencie.
// Ta sama rodzina barw co limonka #A8DD24 z ciemnego wyglądu (odcień ok. 85°), więc obie wersje to jedna marka.
// Kontrast białego tekstu na wypełnieniu [fill]: ok. 4,8:1 (WCAG AA). Akcent jako tekst i ikona oraz czas dojazdu
// są ciemniejsze (>= 5,5:1 na PanelHigh), bo limonka na jasnym panelu ginie w słońcu; pilnuje tego ContrastTest.
private val LightPalette = CockpitPalette(
    accent = Color(0xFF3A6800), accentSoft = Color(0xFF5C8E00), onAccent = Color(0xFFFFFFFF),
    fill = Color(0xFF4A8000), etaText = Color(0xFF386600),
    // Ciepłe tło (lekko kremowe karty zamiast czystej bieli), grafitowy tekst, delikatna ciepła krawędź
    sunken = Color(0xFFE6E4DC), ground = Color(0xFFF1F0EA), panel = Color(0xFFFBFAF6),
    panelHigh = Color(0xFFF2F1EB), inset = Color(0xFFE0DED5), line = Color(0xFFD6D4CA),
    text = Color(0xFF16191D), textDim = Color(0xFF4F5258),
    danger = Color(0xFFB3261E), cool = Color(0xFF0F5CB8), softRed = Color(0xFFB3261E)
)

// Styl Bursztyn, nocny: matowy węgiel, ciepła biel i jedno bursztynowe światło (jak podświetlenie zegarów).
private val AmberDarkPalette = CockpitPalette(
    accent = Color(0xFFF6B53C), accentSoft = Color(0xFFFFD27A), onAccent = Color(0xFF1A1203),
    sunken = Color(0xFF07080B), ground = Color(0xFF0C0F14), panel = Color(0xFF12161D),
    panelHigh = Color(0xFF1B2029), inset = Color(0xFF232933), line = Color(0xFF2B313C),
    text = Color(0xFFF4EFE7), textDim = Color(0xFF9AA1AE),
    danger = Color(0xFFFF5F50), cool = Color(0xFF7D93B2), softRed = Color(0xFFFF8A7F)
)

// Styl Bursztyn, dzienny (aluminium): atrament na chłodnym tle. Bursztyn jako wypełnienie (żółta farba drogowa)
// z czarnym napisem, ok. 10:1; jako tekst i ikona ciemniejszy odcień (>= 5,5:1 na PanelHigh), bo jasny żółty znikałby w słońcu.
private val AmberLightPalette = CockpitPalette(
    accent = Color(0xFF8C5200), accentSoft = Color(0xFFB5710A), onAccent = Color(0xFF0A0F16),
    fill = Color(0xFFF6B53C), etaText = Color(0xFF8C5200),
    // Ciepłe aluminium: lekko kremowa karta, grafitowy tekst, bursztynowy akcent, delikatna krawędź
    sunken = Color(0xFFE4DFD3), ground = Color(0xFFEDE9E0), panel = Color(0xFFFCF9F3),
    panelHigh = Color(0xFFF3EFE6), inset = Color(0xFFDDD7C9), line = Color(0xFFD8D1C2),
    text = Color(0xFF14171C), textDim = Color(0xFF514F4A),
    danger = Color(0xFFB8211A), cool = Color(0xFF3F5F8A), softRed = Color(0xFFB3261E)
)

// Styl Szkło, ciemny (docs/styl-szklo/motocockpit_dark.json). Palety trzymają kolory kryjące; przezroczystość nakłada
// modyfikator panelu szkła (segment 3). Pomarańcz #FF7A00 jako akcent, cyjan jako kolor pasa i prostych odcinków.
// Czerwień ostrzeżeń jaśniejsza niż #EF4444 z JSON (tam ok. 4,5:1), żeby spełnić próg 5,5:1 z ContrastTest.
private val GlassDarkPalette = CockpitPalette(
    accent = Color(0xFFFF7A00), accentSoft = Color(0xFFFFA24D), onAccent = Color(0xFFFFFFFF),
    fill = Color(0xFFFF6B00), etaText = Color(0xFFFFA24D),
    sunken = Color(0xFF0B1017), ground = Color(0xFF0E141C), panel = Color(0xFF161D26),
    panelHigh = Color(0xFF1E2733), inset = Color(0xFF111720), line = Color(0xFF384452),
    text = Color(0xFFFFFFFF), textDim = Color(0xFF9AA5B1),
    danger = Color(0xFFFF5F50), cool = Color(0xFF00E5FF), softRed = Color(0xFFFF8A7F)
)

// Styl Szkło, jasny (motocockpit_light.json). Chłodne, niebieskawe tło zamiast kremowego.
// Kontrast: biały na #FF6B00 ok. 2,9:1 i #FF7A00 na bieli ok. 2,8:1, więc pomarańcz tylko do dużych napisów i ikon;
// drobny tekst (czas dojazdu) ma ciemniejszy #983B00, a akcent jako tekst i ikona to przygaszony pomarańcz #A84300 (ok. 6:1 na bieli). Inset (tory suwaków) to #E2E8F0, a nie biała kapsuła z JSON,
// bo biały tor zniknąłby na białej karcie. Czerwień i niebieski ciemniejsze niż w JSON (próg 5,5:1 na białym).
private val GlassLightPalette = CockpitPalette(
    accent = Color(0xFFA84300), accentSoft = Color(0xFFE56A00), onAccent = Color(0xFFFFFFFF),
    fill = Color(0xFFFF6B00), etaText = Color(0xFF983B00),
    sunken = Color(0xFFE2E8F0), ground = Color(0xFFEDF2F7), panel = Color(0xFFFFFFFF),
    panelHigh = Color(0xFFFFFFFF), inset = Color(0xFFE2E8F0), line = Color(0xFFCBD5E1),
    text = Color(0xFF0F172A), textDim = Color(0xFF475569),
    danger = Color(0xFFB91C1C), cool = Color(0xFF075499), softRed = Color(0xFFB3261E)
)

private val pal: CockpitPalette get() = when {
    CockpitMode.glass && CockpitMode.light -> GlassLightPalette
    CockpitMode.glass -> GlassDarkPalette
    CockpitMode.amber && CockpitMode.light -> AmberLightPalette
    CockpitMode.amber -> AmberDarkPalette
    CockpitMode.light -> LightPalette
    else -> DarkPalette
}

/**
 * Paleta Cockpit używana w całej aplikacji. Kolory powierzchni i tekstu zależą od [CockpitMode]
 * (odczyt w kompozycji lub rysowaniu odświeża ekran przy zmianie).
 */
object Cockpit {
    val Accent: Color get() = pal.accent
    /** Jaśniejszy akcent; sensowny tylko na ciemnych panelach. Na jasnych użyj [EtaText]. */
    val AccentSoft: Color get() = pal.accentSoft
    /** Kolor czasu dojazdu: jasny na ciemnym panelu, ciemny (>= 5,5:1) na jasnym. */
    val EtaText: Color get() = pal.etaText
    val OnAccent: Color get() = pal.onAccent
    /** Kolor wypełnień (przyciski, tory przełączników) z napisem [OnAccent]; w stylu Bursztyn jasnym jaśniejszy niż [Accent]. */
    val AccentFill: Color get() = pal.fill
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
    /** Liczba prędkości w limicie (zielona) i do 10 km/h ponad limit (żółta); powyżej czerwona ([Danger]). Patrz [SpeedZones]. */
    val SpeedOk: Color get() = Color(SpeedZones.okArgb(CockpitMode.light))
    val SpeedWarn: Color get() = Color(SpeedZones.warnArgb(CockpitMode.light))
    val AlertRed = Color(0xFFD93025)     // alarmy: fotoradar, przekroczenie prędkości, zakończenie
    val SoftRed: Color get() = pal.softRed       // czerwień tekstów błędów (jasna na ciemnym, ciemna na jasnym tle)
    val GoodGreen = Color(0xFF188038)    // zysk czasu, „dobrze” na jasnym tle
}

/** Najczęstsze kształty w aplikacji w jednym miejscu (zmiana tu zmienia wygląd wszędzie). */
object CockpitShape {
    /** Pigułka: przyciski, chipy, paski. W stylu Bursztyn ostrzejsza (squircle), jak przyciski na desce rozdzielczej. */
    val Pill: Shape get() = when {
        CockpitMode.glass -> RoundedCornerShape(GlassRadius)   // Szkło: zaokrąglone, bez fazowania
        CockpitMode.amber -> ChamferShape(14.dp)
        else -> RoundedCornerShape(50)
    }
    /** Duże zaokrąglenie: okna, arkusze, główne panele. */
    val Sheet: Shape get() = when {
        CockpitMode.glass -> RoundedCornerShape(GlassRadius)
        CockpitMode.amber -> ChamferShape(16.dp)
        else -> RoundedCornerShape(28.dp)
    }
    /** Karty, kafelki, pola. W stylu Bursztyn z fazowanymi narożnikami (ścięte dwa przeciwległe rogi). */
    val Card: Shape get() = when {
        CockpitMode.glass -> RoundedCornerShape(GlassRadius)
        CockpitMode.amber -> ChamferShape(13.dp)
        else -> RoundedCornerShape(16.dp)
    }
}

/**
 * Kształt głównych paneli nawigacji: zaokrąglony o promieniu [radius] (Klasyczny) albo z fazowanymi narożnikami
 * o ok. 60% tej długości (Bursztyn), żeby panel o tym samym rozmiarze wyglądał na tej samej wielkości.
 */
/** Kształt okrągłych przycisków o boku [sizeDp]: koło (Klasyczny) albo ścięty kwadrat (Bursztyn). */
fun cockpitRoundShape(sizeDp: Float): Shape = when {
    CockpitMode.glass -> RoundedCornerShape(GlassRadius)   // Szkło: zaokrąglony kwadrat (kompas i tak rysuje MapLibre)
    CockpitMode.amber -> ChamferShape((sizeDp * 0.28f).dp)
    else -> androidx.compose.foundation.shape.CircleShape
}

fun cockpitPanelShape(radius: Dp): Shape = when {
    CockpitMode.glass -> RoundedCornerShape(minOf(radius, GlassRadius))
    CockpitMode.amber -> ChamferShape(radius * 0.6f)
    else -> RoundedCornerShape(radius)
}

/** Prostokąt ze ściętym prawym górnym i lewym dolnym narożnikiem (fazowanie o długości [cut]). */
class ChamferShape(private val cut: Dp) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val c = with(density) { cut.toPx() }.coerceAtMost(minOf(size.width, size.height) / 2f)
        val w = size.width
        val h = size.height
        return Outline.Generic(Path().apply {
            moveTo(0f, 0f)
            lineTo(w - c, 0f)
            lineTo(w, c)
            lineTo(w, h)
            lineTo(c, h)
            lineTo(0f, h - c)
            close()
        })
    }
}

private val BarlowFamily = FontFamily(
    Font(R.font.barlow_condensed_medium, FontWeight.Medium),
    Font(R.font.barlow_condensed_semibold, FontWeight.SemiBold),
    Font(R.font.barlow_condensed_bold, FontWeight.Bold)
)

private val InterFamily = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
    Font(R.font.inter_bold, FontWeight.Bold)
)

/** Czcionka zmienna (jeden plik, wiele grubości): dla każdej grubości osobny wpis z osią wght. */
@OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)
private fun variableFamily(res: Int, vararg weights: Int) = FontFamily(
    weights.map { w ->
        Font(res, FontWeight(w), variationSettings = FontVariation.Settings(FontVariation.weight(w)))
    }
)

private val BigShouldersFamily = variableFamily(R.font.big_shoulders_display, 500, 600, 700, 800)
private val SchibstedFamily = variableFamily(R.font.schibsted_grotesk, 400, 500, 600, 700)

/** Inter Tight (czcionka zmienna, OFL): duże liczby stylu Szkło, grubości 700–800. */
private val InterTightFamily = variableFamily(R.font.inter_tight, 600, 700, 800)

/** Cyfry: Barlow Condensed (Klasyczny), Big Shoulders Display (Bursztyn) albo Inter Tight (Szkło). */
val NumberFont: FontFamily get() = when {
    CockpitMode.glass -> InterTightFamily
    CockpitMode.amber -> BigShouldersFamily
    else -> BarlowFamily
}

/** Tekst: Inter (Klasyczny i Szkło) albo Schibsted Grotesk (Bursztyn). */
val TextFont: FontFamily get() = if (CockpitMode.amber) SchibstedFamily else InterFamily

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

private val AmberShapes = Shapes(
    small = RoundedCornerShape(11.dp),
    medium = RoundedCornerShape(14.dp),   // Material przyjmuje tylko kształty zaokrąglone; faza jest w CockpitShape.Card
    large = RoundedCornerShape(26.dp)
)

/**
 * Typografia bez szerokiego śledzenia: domyślne style Material dodają do tekstu 0,1–0,5 sp odstępu między znakami, co w tych
 * krojach rozsuwa litery i kropki („Wys . 3 m”). Szerokie śledzenie zostaje tylko w etykietach kapitalikowych (ustawianych jawnie).
 */
private fun cockpitTypography(number: FontFamily, text: FontFamily, tabular: Boolean = false) = Typography().run {
    copy(
        displayLarge = displayLarge.copy(letterSpacing = 0.sp, fontFamily = number, fontWeight = FontWeight.Bold),
        displayMedium = displayMedium.copy(letterSpacing = 0.sp, fontFamily = number, fontWeight = FontWeight.Bold),
        displaySmall = displaySmall.copy(letterSpacing = 0.sp, fontFamily = number, fontWeight = FontWeight.Bold),
        headlineLarge = headlineLarge.copy(letterSpacing = 0.sp, fontFamily = number, fontWeight = FontWeight.SemiBold),
        headlineMedium = headlineMedium.copy(letterSpacing = 0.sp, fontFamily = number, fontWeight = FontWeight.SemiBold),
        headlineSmall = headlineSmall.copy(letterSpacing = 0.sp, fontFamily = number, fontWeight = FontWeight.SemiBold),
        titleLarge = titleLarge.copy(letterSpacing = 0.sp, fontFamily = text, fontWeight = FontWeight.SemiBold),
        titleMedium = titleMedium.copy(letterSpacing = 0.sp, fontFamily = text, fontWeight = FontWeight.SemiBold),
        titleSmall = titleSmall.copy(letterSpacing = 0.sp, fontFamily = text),
        bodyLarge = bodyLarge.copy(letterSpacing = 0.sp, fontFamily = text),
        bodyMedium = bodyMedium.copy(letterSpacing = 0.sp, fontFamily = text),
        bodySmall = bodySmall.copy(letterSpacing = 0.sp, fontFamily = text),
        labelLarge = labelLarge.copy(letterSpacing = 0.sp, fontFamily = text, fontWeight = FontWeight.SemiBold),
        labelMedium = labelMedium.copy(letterSpacing = 0.sp, fontFamily = text),
        labelSmall = labelSmall.copy(letterSpacing = 0.sp, fontFamily = text)
    ).let { t -> if (tabular) t.withTabularFigures() else t }
}

/** Cyfry tabelaryczne (`tnum`) we wszystkich stylach tekstu, żeby liczby nie „pływały” przy zmianie wartości. */
private fun Typography.withTabularFigures(): Typography {
    fun TextStyle.t() = copy(fontFeatureSettings = "tnum")
    return copy(
        displayLarge = displayLarge.t(), displayMedium = displayMedium.t(), displaySmall = displaySmall.t(),
        headlineLarge = headlineLarge.t(), headlineMedium = headlineMedium.t(), headlineSmall = headlineSmall.t(),
        titleLarge = titleLarge.t(), titleMedium = titleMedium.t(), titleSmall = titleSmall.t(),
        bodyLarge = bodyLarge.t(), bodyMedium = bodyMedium.t(), bodySmall = bodySmall.t(),
        labelLarge = labelLarge.t(), labelMedium = labelMedium.t(), labelSmall = labelSmall.t()
    )
}

private val ClassicTypography = cockpitTypography(BarlowFamily, InterFamily)
private val AmberTypography = cockpitTypography(BigShouldersFamily, SchibstedFamily)
private val GlassTypography = cockpitTypography(InterTightFamily, InterFamily, tabular = true)

private val GlassShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp)
)

/** Schemat Material dla stylu Szkło: pomarańczowe kontenery zamiast zielonych (Klasyczny) i bursztynowych. */
private fun glassScheme(p: CockpitPalette, dark: Boolean): ColorScheme {
    val base = if (dark) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary = p.fill, onPrimary = p.onAccent,
        primaryContainer = if (dark) Color(0xFF4A2406) else Color(0xFFFFE0C7),
        onPrimaryContainer = if (dark) Color(0xFFFFD9B8) else Color(0xFF3A1A00),
        secondary = p.accentSoft, onSecondary = p.onAccent,
        secondaryContainer = if (dark) Color(0xFF33281C) else Color(0xFFFFEAD9),
        onSecondaryContainer = if (dark) Color(0xFFFFE6D1) else Color(0xFF3A1A00),
        background = p.ground, onBackground = p.text,
        surface = p.panel, onSurface = p.text,
        surfaceVariant = p.panelHigh, onSurfaceVariant = p.textDim,
        outline = p.line, error = p.danger, onError = Color.White
    )
}

/** Schemat Material dla stylu Bursztyn (z palety, bez zielonych kontenerów stylu Klasycznego). */
private fun amberScheme(p: CockpitPalette, dark: Boolean): ColorScheme {
    val base = if (dark) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary = p.fill, onPrimary = p.onAccent,
        primaryContainer = if (dark) Color(0xFF3A2C0D) else Color(0xFFFFE6B3),
        onPrimaryContainer = if (dark) Color(0xFFFFE2A6) else Color(0xFF2A1A00),
        secondary = p.accentSoft, onSecondary = p.onAccent,
        secondaryContainer = if (dark) Color(0xFF2D2410) else Color(0xFFFFEFCC),
        onSecondaryContainer = if (dark) Color(0xFFFFEBC2) else Color(0xFF2A1A00),
        background = p.ground, onBackground = p.text,
        surface = p.panel, onSurface = p.text,
        surfaceVariant = p.panelHigh, onSurfaceVariant = p.textDim,
        outline = p.line, error = p.danger, onError = Color.White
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
    val amber = CockpitMode.amber
    val glass = CockpitMode.glass
    val light = CockpitMode.light
    MaterialTheme(
        colorScheme = when {
            glass -> glassScheme(if (light) GlassLightPalette else GlassDarkPalette, dark = !light)
            amber -> amberScheme(if (light) AmberLightPalette else AmberDarkPalette, dark = !light)
            light -> CockpitLightColors
            else -> CockpitColors
        },
        shapes = when { glass -> GlassShapes; amber -> AmberShapes; else -> CockpitShapes },
        typography = when { glass -> GlassTypography; amber -> AmberTypography; else -> ClassicTypography },
        content = content
    )
}
