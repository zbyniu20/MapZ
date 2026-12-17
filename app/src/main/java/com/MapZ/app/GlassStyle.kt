package com.MapZ.app

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp

// =====================================================================
// Styl „Szkło”: tokeny kolorów spoza palety, rodzaje paneli i ziarno.
// Wartości z docs/styl-szklo/INSTRUKCJA.md (segment 3). Warstwy rysuje cockpitDepth (CockpitFx.kt),
// cienie cockpitShadow, a zaciemnienie nad mapą MapScreen. Wszystko za flagą CockpitMode.glass.
// =====================================================================

/** Wspólny promień zaokrągleń paneli, chipów i przycisków w stylu Szkło. */
val GlassRadius = 16.dp

/** Kolory szkła zależne od motywu (jasny/ciemny z [CockpitMode.light]). Przezroczystości z tabeli instrukcji. */
object GlassTokens {
    /**
     * Próba: karta manewru i kapsuła czasu w nawigacji bez okienka (sam tekst z cieniem na zaciemnionej mapie, jak prędkość).
     * false = dotychczasowe szklane panele.
     */
    const val NAV_FRAMELESS = true

    private val dark: Boolean get() = !CockpitMode.light
    private fun rgba(r: Int, g: Int, b: Int, a: Float) = Color(r, g, b, (a * 255f + 0.5f).toInt())

    /** Karta manewru i ostrzeżenia. */
    val card: Color get() = if (dark) rgba(22, 29, 38, 0.52f) else rgba(232, 242, 252, 0.50f)
    /** Kapsuły, chipy, przyciski, zwarte panele. */
    val pill: Color get() = if (dark) rgba(17, 23, 32, 0.62f) else rgba(232, 242, 252, 0.58f)
    /**
     * Dolny panel jazdy (czas, dystans, prędkość): mocniej kryjący niż [pill], bo pod gęstymi napisami nachodziłyby na nie
     * etykiety ulic z mapy. Do czasu rozbicia bloku na zwarte kapsuły (segment 4).
     */
    val panel: Color get() = if (dark) rgba(17, 23, 32, 0.62f) else rgba(232, 242, 252, 0.66f)
    /**
     * Duże arkusze z dużą ilością tekstu (karta miejsca, planowanie trasy): mocniej kryjące niż [card],
     * bo przy 0,34 długi tekst na jasnej mapie traciłby kontrast. Dolna granica z instrukcji jest tylko dolną granicą.
     */
    val sheet: Color get() = if (dark) rgba(22, 29, 38, 0.95f) else rgba(236, 244, 252, 0.95f)

    val baseBorder: Color get() = if (dark) Color.White.copy(alpha = 0.10f) else Color.White.copy(alpha = 0.35f)
    /** Krawędź gradientowa: start (lewy górny róg), środek 48% i koniec (prawy dolny róg). */
    val edge1: Color get() = if (dark) Color.White.copy(alpha = 0.62f) else Color.White.copy(alpha = 0.95f)
    val edge2: Color get() = if (dark) Color.White.copy(alpha = 0.05f) else Color.White.copy(alpha = 0.20f)
    val edge3: Color get() = if (dark) Color.White.copy(alpha = 0.22f) else rgba(120, 140, 165, 0.45f)
    /** Połysk w rogu. */
    val highlight: Color get() = if (dark) Color.White.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.30f)
    /** Podświetlenie górnej krawędzi (linia 1 dp). */
    val topLine: Color get() = if (dark) Color.White.copy(alpha = 0.20f) else Color.White.copy(alpha = 0.85f)
    /** Zaciemnienie nad mapą (pod panelami): od koloru ekranu do przezroczystego. */
    val scrim: Color get() = if (dark) rgba(11, 16, 23, 0.75f) else rgba(237, 242, 247, if (NAV_FRAMELESS) 0.90f else 0.45f)

    val shadowNear: Color get() = if (dark) Color.Black.copy(alpha = 0.40f) else rgba(0x0F, 0x17, 0x2A, 0.12f)
    val shadowFar: Color get() = if (dark) Color.Black.copy(alpha = 0.45f) else rgba(0x0F, 0x17, 0x2A, 0.14f)

    /** Poświata w karcie manewru (od lewej krawędzi). Telefon; auto ok. 0,3 (segment 8). */
    val maneuverGlow: Color get() = if (dark) rgba(255, 107, 0, 0.60f) else rgba(255, 107, 0, 0.25f)
    val laneInactive: Color get() = if (dark) Color(0xFF64748B) else Color(0xFF94A3B8)
    val iconDefault: Color get() = if (dark) Color(0xFFE2E8F0) else Color(0xFF1E293B)
    val compassDial: Color get() = if (dark) Color(0xFF111720) else Color(0xFFF1F5F9)
    val speedSignBackground = Color(0xFFFFFFFF)
    val speedSignBorder = Color(0xFFD91E2A)
    val speedSignText: Color get() = if (dark) Color(0xFF111827) else Color(0xFF0F172A)
}

/** Rodzaj panelu: karta (manewr, ostrzeżenia), kapsuła (chipy, przyciski) albo duży arkusz z tekstem. */
enum class PanelKind { Card, Pill, Sheet }

/**
 * Kolor tła panelu nad mapą. W Szkle półprzezroczysty wg [GlassTokens]; w pozostałych stylach prawie kryjący
 * panel [Cockpit.Panel] (jak dotąd).
 */
fun panelColor(kind: PanelKind): Color = if (CockpitMode.glass) {
    when (kind) {
        PanelKind.Card -> GlassTokens.card
        PanelKind.Pill -> GlassTokens.pill
        PanelKind.Sheet -> GlassTokens.sheet
    }
} else Cockpit.Panel.copy(alpha = GLASS_ALPHA)

/**
 * Ziarno szkła: kafelek 128 × 128 px z szumem o krytej alfie do ok. 9%, powtarzany pod treścią panelu.
 * Liczone raz (stałe ziarno generatora), nie w czasie rysowania.
 */
val GlassGrain: ImageBitmap by lazy {
    val n = 128
    val rnd = java.util.Random(42)
    val px = IntArray(n * n) {
        val v = rnd.nextInt(256)
        val a = (rnd.nextInt(24) + 1)   // 1..24 z 255 (do ok. 9%)
        (a shl 24) or (v shl 16) or (v shl 8) or v
    }
    android.graphics.Bitmap.createBitmap(px, n, n, android.graphics.Bitmap.Config.ARGB_8888).asImageBitmap()
}

/** Wysokość cienia Material: w Szkle 0, bo cień platformy prześwitywałby przez półprzezroczyste tło (zamiast niego [glassShadow]). */
fun glassElevation(dp: Dp): Dp = if (CockpitMode.glass) 0.dp else dp

/**
 * Cień dwuwarstwowy panelu szkła (ciasny 1 dp i rozległy o wielkości [elevation]), rysowany wyłącznie poza obrysem, więc nie
 * prześwituje przez tło. Poza Szkłem nic nie robi. Od API 28 działa dla dowolnych kształtów; wcześniej brak cienia.
 */
fun Modifier.glassShadow(radius: Dp = GlassRadius, elevation: Dp = 12.dp): Modifier = if (!CockpitMode.glass) this else drawBehind {
    val r = radius.toPx()
    val rect = android.graphics.RectF(0f, 0f, size.width, size.height)
    val hole = android.graphics.Path().apply { addRoundRect(rect, r, r, android.graphics.Path.Direction.CW) }
    drawIntoCanvas { canvas ->
        val n = canvas.nativeCanvas
        n.save()
        n.clipOutPath(hole)
        for ((blur, dy, color) in listOf(
            Triple(elevation.toPx() * 1.15f, elevation.toPx(), GlassTokens.shadowFar),
            Triple(1.5.dp.toPx(), 1.dp.toPx(), GlassTokens.shadowNear)
        )) {
            val p = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
            p.color = android.graphics.Color.BLACK
            p.setShadowLayer(blur, 0f, dy, color.toArgb())
            n.drawRoundRect(rect, r, r, p)
        }
        n.restore()
    }
}

/**
 * Szkło: tekst bez okienka. Dokłada cień do wszystkich napisów w środku (jasny cień w jasnym motywie, ciemny w ciemnym),
 * żeby liczby i nazwy ulic były czytelne wprost na mapie.
 */
@androidx.compose.runtime.Composable
fun GlassTextShadowScope(enabled: Boolean, content: @androidx.compose.runtime.Composable () -> Unit) {
    if (!enabled) { content(); return }
    val shadow = androidx.compose.ui.graphics.Shadow(
        color = if (CockpitMode.light) Color.White.copy(alpha = 0.97f) else Color.Black.copy(alpha = 0.85f),
        offset = androidx.compose.ui.geometry.Offset(0f, 0f), blurRadius = 16f
    )
    androidx.compose.material3.ProvideTextStyle(androidx.compose.ui.text.TextStyle(shadow = shadow), content)
}

/** Szkło, nawigacja bez okienek: dotyczy też przycisków i ostrzeżeń ([GlassTokens.NAV_FRAMELESS]). */
val glassFrameless: Boolean get() = CockpitMode.glass && GlassTokens.NAV_FRAMELESS

/**
 * Miękka poświata za przyciskiem bez tła: ciemna w ciemnym motywie, jasna w jasnym. Zastępuje okienko, bo sama ikona
 * na mapie ginie, a taka plama nie ma krawędzi. Rysowana poza obrysem elementu (promień ok. 0,85 większego boku).
 */
fun Modifier.glassHalo(): Modifier = this.drawBehind {
    val c = if (CockpitMode.light) Color.White else Color.Black
    val r = maxOf(size.width, size.height) * (if (CockpitMode.light) 0.85f else 0.68f)
    drawCircle(
        brush = androidx.compose.ui.graphics.Brush.radialGradient(
            0f to c.copy(alpha = if (CockpitMode.light) 0.88f else 0.52f), 0.55f to c.copy(alpha = if (CockpitMode.light) 0.55f else 0.30f), 1f to Color.Transparent,
            center = center, radius = r
        ),
        radius = r
    )
}

/**
 * Miękka płyta pod napisem bez okienka (np. „Wyśrodkuj”, „Pomiń przystanek”): kilka warstw zaokrąglonego prostokąta
 * o malejącym zasięgu, więc brzeg jest rozmyty i nie wygląda jak okienko, a etykiety mapy pod napisem nie prześwitują.
 */
fun Modifier.glassPlate(radius: Dp = 28.dp): Modifier = this.drawBehind {
    val c = if (CockpitMode.light) Color.White else Color.Black
    // Osiem cienkich warstw zamiast czterech grubych: łączne krycie to samo, ale brzeg jest gładki (bez widocznych schodków)
    val a = if (CockpitMode.light) 0.17f else 0.14f
    val r = radius.toPx()
    for (i in 0..7) {
        val grow = (7 - i) * 3.5.dp.toPx()
        drawRoundRect(
            color = c.copy(alpha = a),
            topLeft = androidx.compose.ui.geometry.Offset(-grow, -grow),
            size = androidx.compose.ui.geometry.Size(size.width + 2 * grow, size.height + 2 * grow),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(r + grow)
        )
    }
}
