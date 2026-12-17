package com.MapZ.app

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.compose.ui.graphics.toArgb

/**
 * Wskaźniki na ekranie Android Auto narysowane tak jak na telefonie (Cockpit): dolny panel z przyjazdem,
 * prędkościomierzem z limitem i dystansem oraz karta serii zakrętów. To zwykłe widoki rysowane na tym samym
 * ekranie co mapa, dlatego nie mają nic wspólnego z szablonem hosta.
 */
/**
 * Czcionki jak na telefonie w stylu Bursztyn: Big Shoulders Display (liczby, nagłówki) i Schibsted Grotesk (tekst).
 * W stylu Klasycznym zostaje systemowa pogrubiona.
 */
internal fun carFont(ctx: Context, numbers: Boolean, weight: Int = 700): Typeface {
    if (!CockpitMode.amber && !CockpitMode.glass) return Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    // Szkło: Inter Tight na liczbach i tekście, jak na telefonie
    val base = androidx.core.content.res.ResourcesCompat.getFont(ctx,
        if (CockpitMode.glass) R.font.inter_tight else if (numbers) R.font.big_shoulders_display else R.font.schibsted_grotesk)
        ?: return Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    return if (android.os.Build.VERSION.SDK_INT >= 28) Typeface.create(base, weight, false) else base
}

// Własne rgb/argb zamiast android.graphics.Color: palety da się wtedy sprawdzić w teście jednostkowym (bez Androida).
private fun rgb(r: Int, g: Int, b: Int): Int = (0xFF shl 24) or (r shl 16) or (g shl 8) or b
private fun argb(a: Int, r: Int, g: Int, b: Int): Int = (a shl 24) or (r shl 16) or (g shl 8) or b

internal class CarPalette(val light: Boolean) {
    // Styl Bursztyn: te same kolory co na telefonie (MotoTheme), w obu wariantach
    private val amber = CockpitMode.amber
    // Styl Szkło (motocockpit_*.json): półprzezroczyste panele, pomarańczowy akcent, chłodne szarości. Bez rozmycia tła,
    // więc krycie wyższe niż na telefonie (0,34): mapa za gęstym tekstem w aucie musi być przyciemniona
    private val glass = CockpitMode.glass
    val card = if (glass) (if (light) argb(214, 236, 244, 252) else argb(190, 22, 29, 38))
        else if (amber) (if (light) rgb(252, 249, 243) else rgb(18, 22, 29))
        else if (light) rgb(251, 250, 246) else rgb(28, 29, 32)
    // Cienka bursztynowa obwódka paneli (zamiast szarej): spójna z akcentem aplikacji
    // Szkło: półprzezroczysta (alfa < 255) obwódka gradientowa, rysuje ją GlassCarDrawable; kolor wskazuje wariant jasny/ciemny
    val outline = if (glass) (if (light) argb(150, 120, 140, 165) else argb(160, 255, 255, 255))
        else if (amber) (if (light) argb(150, 140, 82, 0) else argb(150, 246, 181, 60))
        else if (light) rgb(214, 212, 202) else rgb(60, 62, 68)
    val text = if (glass) (if (light) rgb(15, 23, 42) else Color.WHITE)
        else if (amber) (if (light) rgb(10, 15, 22) else rgb(244, 239, 231))
        else if (light) rgb(24, 25, 28) else Color.WHITE
    val sub = if (glass) (if (light) rgb(71, 85, 105) else rgb(154, 165, 177))
        else if (amber) (if (light) rgb(79, 88, 101) else rgb(142, 149, 162))
        else if (light) rgb(85, 87, 92) else rgb(160, 163, 170)
    // Tor łuku i nieaktywne kreski w jasnym trybie: ciemniejsze (≥ 3:1 na panelu, było ok. 1,5:1), w ciemnym bez zmian
    val track = if (glass) (if (light) rgb(130, 142, 158) else rgb(56, 68, 82))
        else if (amber) (if (light) rgb(130, 137, 148) else rgb(35, 41, 51))
        else if (light) rgb(140, 140, 134) else rgb(58, 60, 66)
    // Akcent: w jasnym panelu ciemniejszy (>= 5,5:1; limonka i jasny bursztyn na bieli giną w słońcu), w ciemnym jak na telefonie.
    // Kolory pilnuje ContrastTest.
    val accent: Int = if (glass) (if (light) rgb(168, 67, 0) else rgb(255, 122, 0))
        else if (amber) (if (light) rgb(140, 82, 0) else rgb(246, 181, 60))
        else if (light) rgb(38, 104, 0) else rgb(184, 242, 58)
    /** Kolor ikony manewru: w jasnym Bursztynie ciemniejszy brąz (kontrast ok. 8:1 zamiast 6:1), poza tym [accent]. */
    val maneuver: Int = if (amber && light) rgb(105, 60, 0) else accent
    /** Grubość linii ikony manewru: w jasnym trybie o 20% większa. */
    val maneuverWeight: Float = if (light) 1.2f else 1f
    val danger: Int get() = Cockpit.Danger.toArgb()
    val speedOk: Int = SpeedZones.okArgb(light)
    val speedWarn: Int = SpeedZones.warnArgb(light)

    /** Kolor liczby prędkości w aucie: zielona w limicie, żółta do 10 km/h ponad, czerwona powyżej; bez limitu [text]. */
    fun speedColor(speedKmh: Int?, limitKmh: Int?): Int = when (SpeedZones.zone(speedKmh, limitKmh)) {
        SpeedZone.OK -> speedOk
        SpeedZone.WARN -> speedWarn
        SpeedZone.OVER -> danger
        SpeedZone.NONE -> text
    }
}

/**
 * Tło panelu na ekranie samochodu: zaokrąglone (Klasyczny) albo ze ściętym prawym górnym i lewym dolnym
 * narożnikiem (Bursztyn), jak [ChamferShape] na telefonie.
 */
internal fun carPanelBackground(density: Float, radiusDp: Float, fill: Int, stroke: Int, strokePx: Int): android.graphics.drawable.Drawable =
    // Szkło bez ramek (jak telefon w nawigacji): zwykłe panele to miękka płyta pod tekstem; panele z mocnym kolorem
    // (przyciski, alarmy, obwódka akcentu) zostają szklane z obwódką
    if (CockpitMode.glass && Color.alpha(fill) in 1..254 && Color.alpha(stroke) < 255)
        GlassCarPlate(Color.red(fill) > 128, minOf(radiusDp, 20f) * density, density)
    else if (CockpitMode.glass) GlassCarDrawable(fill, stroke, strokePx.toFloat(), minOf(radiusDp, 20f) * density)
    else if (CockpitMode.amber) ChamferDrawable(fill, stroke, strokePx.toFloat(), radiusDp * 0.6f * density)
    else GradientDrawable().apply {
        cornerRadius = radiusDp * density
        setColor(fill)
        if (strokePx > 0) setStroke(strokePx, stroke)
    }

/**
 * Panel w stylu Szkło na ekranie auta: zaokrąglone, półprzezroczyste tło, obwódka gradientowa (jasny lewy górny róg, ciemny środek,
 * jasny prawy dolny; kolor wariantu bierze z [stroke]) i cienka linia światła przy górnej krawędzi. Bez rozmycia i bez cienia.
 * Pełna, kryjąca obwódka (alarm, akcent) albo przycisk bez obwódki rysują się zwyczajnie.
 */
internal class GlassCarDrawable(private val fill: Int, private val stroke: Int, private val strokeW: Float, private val radius: Float) :
    android.graphics.drawable.Drawable() {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val rect = RectF()
    override fun draw(c: Canvas) {
        val h = strokeW / 2f
        rect.set(bounds.left + h, bounds.top + h, bounds.right - h, bounds.bottom - h)
        val r = minOf(radius, rect.width() / 2f, rect.height() / 2f)
        paint.style = Paint.Style.FILL; paint.shader = null; paint.color = fill
        c.drawRoundRect(rect, r, r, paint)
        if (strokeW <= 0f) return
        paint.style = Paint.Style.STROKE; paint.strokeWidth = strokeW
        if (Color.alpha(stroke) < 255) {
            val lightEdge = (Color.red(stroke) + Color.green(stroke) + Color.blue(stroke)) / 3 < 200   // jasny motyw: stalowa obwódka
            val c1 = if (lightEdge) argb(242, 255, 255, 255) else argb(158, 255, 255, 255)
            val c2 = if (lightEdge) argb(51, 255, 255, 255) else argb(13, 255, 255, 255)
            val c3 = if (lightEdge) argb(115, 120, 140, 165) else argb(56, 255, 255, 255)
            paint.shader = android.graphics.LinearGradient(rect.left, rect.top, rect.right, rect.bottom,
                intArrayOf(c1, c2, c3), floatArrayOf(0f, 0.48f, 1f), android.graphics.Shader.TileMode.CLAMP)
            c.drawRoundRect(rect, r, r, paint)
            paint.shader = null
            // Światło przy górnej krawędzi
            paint.strokeWidth = maxOf(1f, strokeW / 2f); paint.color = if (lightEdge) argb(217, 255, 255, 255) else argb(51, 255, 255, 255)
            c.drawLine(rect.left + r, rect.top + strokeW, rect.right - r, rect.top + strokeW, paint)
        } else {
            paint.color = stroke
            c.drawRoundRect(rect, r, r, paint)
        }
    }
    override fun setAlpha(alpha: Int) { paint.alpha = alpha }
    override fun setColorFilter(cf: android.graphics.ColorFilter?) { paint.colorFilter = cf }
    @Deprecated("Deprecated in Java") override fun getOpacity(): Int = android.graphics.PixelFormat.TRANSLUCENT
}

/**
 * Szkło w aucie bez okienek: miękka płyta pod tekstem. Kilka warstw zaokrąglonego prostokąta zmniejszających się do środka,
 * więc brzeg jest rozmyty i nie wygląda jak ramka, a etykiety mapy pod napisami nie prześwitują (odpowiednik glassPlate na telefonie).
 */
private const val SHOW_PLATE = false

internal class GlassCarPlate(private val light: Boolean, private val radius: Float, private val density: Float) :
    android.graphics.drawable.Drawable() {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val rect = RectF()
    override fun draw(c: Canvas) {
        // Płyta pod tekstem usunięta na życzenie (czarne tło): w aucie sam tekst i cyfry, czytelność daje cień napisów
        if (!SHOW_PLATE) return
        paint.style = Paint.Style.FILL
        paint.color = if (light) argb(46, 255, 255, 255) else argb(36, 0, 0, 0)
        for (i in 0..7) {
            val inset = i * 3.5f * density
            rect.set(bounds.left + inset, bounds.top + inset, bounds.right - inset, bounds.bottom - inset)
            if (rect.width() <= 0f || rect.height() <= 0f) break
            val r = minOf(radius + (7 - i) * 0f, rect.width() / 2f, rect.height() / 2f)
            c.drawRoundRect(rect, r, r, paint)
        }
    }
    override fun setAlpha(alpha: Int) { paint.alpha = alpha }
    override fun setColorFilter(cf: android.graphics.ColorFilter?) { paint.colorFilter = cf }
    @Deprecated("Deprecated in Java") override fun getOpacity(): Int = android.graphics.PixelFormat.TRANSLUCENT
}

/** Szkło w aucie: cień pod każdym napisem w widoku i jego dzieciach (ciemny w ciemnym motywie, jasny w jasnym), czytelny wprost na mapie. */
internal fun View.applyGlassTextShadow(light: Boolean, density: Float) {
    if (this is android.widget.TextView) {
        val col = if (light) argb(255, 255, 255, 255) else argb(255, 0, 0, 0)
        if (shadowColor != col || shadowRadius == 0f) setShadowLayer(12f * density, 0f, 0f, col)   // dzień/noc zmienia kolor cienia
    } else if (this is android.view.ViewGroup) {
        for (i in 0 until childCount) getChildAt(i).applyGlassTextShadow(light, density)
    }
}

internal class ChamferDrawable(private val fill: Int, private val stroke: Int, private val strokeW: Float, private val cut: Float) :
    android.graphics.drawable.Drawable() {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val path = Path()
    override fun draw(c: Canvas) {
        val h = strokeW / 2f
        val l = bounds.left + h; val t = bounds.top + h; val r = bounds.right - h; val b = bounds.bottom - h
        val k = minOf(cut, (r - l) / 2f, (b - t) / 2f)
        path.rewind()
        path.moveTo(l, t); path.lineTo(r - k, t); path.lineTo(r, t + k); path.lineTo(r, b); path.lineTo(l + k, b); path.lineTo(l, b - k); path.close()
        paint.style = Paint.Style.FILL; paint.color = fill; c.drawPath(path, paint)
        if (strokeW > 0f) { paint.style = Paint.Style.STROKE; paint.strokeWidth = strokeW; paint.color = stroke; c.drawPath(path, paint) }
    }
    override fun setAlpha(alpha: Int) { paint.alpha = alpha }
    override fun setColorFilter(cf: android.graphics.ColorFilter?) { paint.colorFilter = cf }
    @Deprecated("Deprecated in Java") override fun getOpacity(): Int = android.graphics.PixelFormat.TRANSLUCENT
    // Kontur ze ściętymi rogami: dzięki niemu panel rzuca cień zgodny z kształtem (elewacja)
    override fun getOutline(outline: android.graphics.Outline) {
        val k = minOf(cut, bounds.width() / 2f, bounds.height() / 2f)
        val l = bounds.left.toFloat(); val t = bounds.top.toFloat(); val r = bounds.right.toFloat(); val b = bounds.bottom.toFloat()
        val o = Path()
        o.moveTo(l, t); o.lineTo(r - k, t); o.lineTo(r, t + k); o.lineTo(r, b); o.lineTo(l + k, b); o.lineTo(l, b - k); o.close()
        outline.setConvexPath(o)
    }
}

/** Tło panelu z miękkim cieniem pod spodem: panele odcinają się od budynków 3D i jasnej mapy. */
/** Wspólne wymiary paneli na ekranie auta: jeden promień i grubość obwódki zamiast osobnych liczb w każdym panelu. */
internal object CarDims {
    const val PANEL_RADIUS_DP = 24f
    const val HAIRLINE_DP = 1
    const val ACCENT_STROKE_DP = 2

    /** Górna karta manewru ma zawsze ten sam rozmiar (dp przy gęstości auta, więc skaluje się z carScale); treść mieści się w ramce. */
    const val TOP_CARD_HEIGHT_DP = 120
    /** Cienka karta (daleki manewr, patrz [TopCardMode]): ta sama szerokość, mniejsza wysokość, jeden wiersz treści. */
    const val TOP_CARD_COMPACT_HEIGHT_DP = 66
    const val TOP_CARD_NAV_WIDTH_DP = 540
    /** Bez trasy host rysuje u góry po prawej pasek Dom/Praca/Pętla/Cel: karta musi skończyć się przed nim. */
    const val TOP_CARD_IDLE_WIDTH_DP = 400

    /** Drugorzędny slot pod kartą (pasy, zagrożenie, zakręt albo uwaga): stała wysokość, żeby reszta układu się nie przesuwała. */
    const val SECONDARY_SLOT_HEIGHT_DP = 112
    // Wstęga zakrętów (CarCornerRibbon): slot dalszych zakrętów, slot najbliższego (większy) i odstęp między slotami
    const val RIBBON_W_DP = 116
    const val RIBBON_H_DP = 76
    const val RIBBON_NEAR_W_DP = 174
    const val RIBBON_NEAR_H_DP = 114
    const val RIBBON_GAP_DP = 6
}

internal fun View.carPanel(density: Float, radiusDp: Float, fill: Int, stroke: Int, strokePx: Int) {
    background = carPanelBackground(density, radiusDp, fill, stroke, strokePx)
    // Szkło: cień platformy prześwitywałby przez półprzezroczyste tło
    elevation = if (CockpitMode.glass) 0f else 12f * density
}

/**
 * Czcionki Bursztynu dla obrazów rysowanych na bitmapach (latarnie, etykiety ulic). Kontekst ustawiają MainActivity
 * i ekran auta; bez niego (albo w stylu Klasycznym) zostaje czcionka systemowa.
 */
object MapFonts {
    @Volatile var appContext: android.content.Context? = null

    fun numbers(weight: Int = 700): Typeface? = load(true, weight)
    fun text(weight: Int = 600): Typeface? = load(false, weight)

    private fun load(numbers: Boolean, weight: Int): Typeface? {
        val c = appContext ?: return null
        if (!CockpitMode.amber && !CockpitMode.glass) return null
        val base = androidx.core.content.res.ResourcesCompat.getFont(c,
            if (CockpitMode.glass) R.font.inter_tight else if (numbers) R.font.big_shoulders_display else R.font.schibsted_grotesk) ?: return null
        return if (android.os.Build.VERSION.SDK_INT >= 28) Typeface.create(base, weight, false) else base
    }
}

/** Pierścień postępu do skrętu: tło, łuk zbliżania się do manewru (czerwony tuż przed skrętem). */
internal class TurnRingView(ctx: Context) : View(ctx) {
    var frac = 0f
    var urgent = false
    var pal = CarPalette(true)
    private val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND }
    private val rect = RectF()

    override fun onDraw(c: Canvas) {
        val w = 7f * resources.displayMetrics.density
        val r = minOf(width, height) / 2f - w
        rect.set(width / 2f - r, height / 2f - r, width / 2f + r, height / 2f + r)
        p.strokeWidth = w
        p.color = pal.track
        c.drawArc(rect, 0f, 360f, false, p)
        if (frac > 0.01f) {
            p.color = if (urgent) pal.danger else pal.accent
            c.drawArc(rect, -90f, 360f * frac.coerceAtMost(1f), false, p)
        }
    }
}

/**
 * Jedna linia tekstu, której czcionka zmniejsza się od [maxSp] do [minSp], aż tekst zmieści się w szerokości widoku.
 * (Wbudowane auto-zmniejszanie TextView na ekranie auta spadało do minimum, więc liczymy sami.)
 */
internal class FitTextView(ctx: Context) : TextView(ctx) {
    var maxSp = 28f
    var minSp = 16f

    fun refit() {
        val w = width - compoundPaddingLeft - compoundPaddingRight
        val t = text?.toString().orEmpty()
        if (w <= 0 || t.isEmpty()) return
        var sp = maxSp
        while (sp > minSp) {
            paint.textSize = android.util.TypedValue.applyDimension(android.util.TypedValue.COMPLEX_UNIT_SP, sp, resources.displayMetrics)
            if (paint.measureText(t) <= w) break
            sp -= 1f
        }
        setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, sp)
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        refit()
    }

    override fun onTextChanged(text: CharSequence?, start: Int, lengthBefore: Int, lengthAfter: Int) {
        super.onTextChanged(text, start, lengthBefore, lengthAfter)
        refit()
    }
}

/**
 * Karta u góry jak na telefonie (Cockpit): pierścień z ikoną manewru, duża odległość do skrętu, nazwa ulicy i kierunek.
 * Zastępuje kartę hosta Android Auto (jej wyglądu nie da się zmienić); ten sam widok pokazuje komunikaty
 * („Dokąd jedziemy?”, „Wyznaczam trasę…”, „Jesteś u celu”).
 */
internal class CarTopCard(private val ctx: Context, private val density: Float) {
    private val ring = TurnRingView(ctx)
    private val icon = android.widget.ImageView(ctx)
    private val dist = TextView(ctx).apply { includeFontPadding = false; typeface = carFont(ctx, true, 800) }
    private val head = FitTextView(ctx).apply {
        includeFontPadding = false; typeface = carFont(ctx, true, 800)
        maxLines = 1; ellipsize = android.text.TextUtils.TruncateAt.END
    }
    private val sub = TextView(ctx).apply {
        includeFontPadding = false; typeface = carFont(ctx, false, 600)
        maxLines = 1; ellipsize = android.text.TextUtils.TruncateAt.END
    }
    /** Uwaga (nowa trasa, opóźnienie) w osobnym wąskim pasku: renderer wstawia go do drugorzędnego slotu pod kartą. */
    val noteView = TextView(ctx).apply {
        includeFontPadding = false; typeface = carFont(ctx, false, 700); textSize = 20f
        maxLines = 1; ellipsize = android.text.TextUtils.TruncateAt.END
        setPadding((16 * density).toInt(), (8 * density).toInt(), (16 * density).toInt(), (8 * density).toInt())
        visibility = View.GONE
    }
    private val limitSign = LimitSignView(ctx)
    private val plaque = RoadPlaqueView(ctx, density).apply { visibility = View.GONE }
    val view = LinearLayout(ctx)
    private val ringBox = android.widget.FrameLayout(ctx)
    private val headBox = android.widget.FrameLayout(ctx)
    private val texts = LinearLayout(ctx)
    private var iconKey = ""
    private var headMaxSp = 0
    private var iconPx = 0

    /** Daleki manewr: cienka karta (histereza w [TopCardMode]). Komunikaty i dojazd zawsze w pełnej. */
    private var compact = false
    private var appliedCompact: Boolean? = null
    private var heightAnim: android.animation.ValueAnimator? = null
    private var animTargetH = -1
    /** Wołane, gdy zmienia się wysokość karty: renderer przelicza wtedy układ płytek i kolizje. */
    var onLayoutChanged: (() -> Unit)? = null

    /** Stały rozmiar karty: wysokość zawsze ta sama, szerokość zależna tylko od trybu (z trasą albo bez, patrz [CarDims]). */
    /** Górny limit szerokości w px: w wąskim układzie (mapa obok odtwarzacza) karta nie może wejść pod przyciski hosta. */
    var maxWidthPx: Int = Int.MAX_VALUE

    fun layoutParams(navigating: Boolean): LinearLayout.LayoutParams = LinearLayout.LayoutParams(
        minOf((((if (navigating) CarDims.TOP_CARD_NAV_WIDTH_DP else CarDims.TOP_CARD_IDLE_WIDTH_DP)) * density).toInt(), maxWidthPx),
        ((if (compact) CarDims.TOP_CARD_COMPACT_HEIGHT_DP else CarDims.TOP_CARD_HEIGHT_DP) * density).toInt()
    )

    /** Szerokość od razu, wysokość płynnie (220 ms): karta zwęża się do cienkiej i rośnie do pełnej bez skoku. */
    private fun fixSize(navigating: Boolean) {
        val want = layoutParams(navigating)
        val lp = view.layoutParams ?: return
        if (lp.width != want.width) { lp.width = want.width; view.layoutParams = lp }
        if (want.height == animTargetH) return
        val first = animTargetH < 0
        animTargetH = want.height
        heightAnim?.cancel()
        if (first || lp.height == want.height) {
            if (lp.height != want.height) { lp.height = want.height; view.layoutParams = lp }
        } else {
            heightAnim = android.animation.ValueAnimator.ofInt(lp.height, want.height).apply {
                duration = 220L
                interpolator = android.view.animation.DecelerateInterpolator()
                addUpdateListener { a ->
                    val l = view.layoutParams ?: return@addUpdateListener
                    l.height = a.animatedValue as Int
                    view.layoutParams = l
                }
                addListener(object : android.animation.AnimatorListenerAdapter() {
                    override fun onAnimationEnd(animation: android.animation.Animator) { onLayoutChanged?.invoke() }
                })
                start()
            }
        }
        onLayoutChanged?.invoke()
    }

    /** Przełącza rozmiary i układ treści między kartą pełną a cienką (jeden wiersz: strzałka, odległość, droga, limit). */
    private fun applyMode(c: Boolean) {
        if (appliedCompact == c) return
        appliedCompact = c
        val d = density
        fun px(dp: Int) = (dp * d).toInt()
        if (c) view.setPadding(px(12), px(6), px(16), px(6)) else view.setPadding(px(14), px(12), px(22), px(12))
        ringBox.layoutParams = LinearLayout.LayoutParams(px(if (c) 50 else 100), px(if (c) 50 else 100))
        iconPx = px(if (c) 34 else 66)
        icon.layoutParams = android.widget.FrameLayout.LayoutParams(iconPx, iconPx, Gravity.CENTER)
        texts.orientation = if (c) LinearLayout.HORIZONTAL else LinearLayout.VERTICAL
        texts.gravity = if (c) Gravity.CENTER_VERTICAL else Gravity.START or Gravity.TOP
        texts.layoutParams = LinearLayout.LayoutParams(0, -2, 1f).apply { leftMargin = px(if (c) 10 else 14) }
        dist.layoutParams = LinearLayout.LayoutParams(if (c) -2 else -1, -2).apply { rightMargin = if (c) px(12) else 0 }
        headBox.layoutParams = if (c) LinearLayout.LayoutParams(0, px(30), 1f) else LinearLayout.LayoutParams(-1, px(36))
        limitSign.layoutParams = LinearLayout.LayoutParams(px(if (c) 50 else 92), px(if (c) 50 else 92)).apply { leftMargin = px(if (c) 12 else 18) }
        iconKey = ""
        headMaxSp = 0
    }

    /** Nazwa drogi w jednej linii: czcionka zmniejsza się do minimum, zamiast zwiększać kartę. */
    private fun fitHead(maxSp: Int) {
        if (maxSp == headMaxSp) return
        headMaxSp = maxSp
        head.maxSp = maxSp.toFloat()
        head.refit()
    }

    init {
        val d = density
        view.orientation = LinearLayout.HORIZONTAL
        view.gravity = Gravity.CENTER_VERTICAL
        view.setPadding((14 * d).toInt(), (12 * d).toInt(), (22 * d).toInt(), (12 * d).toInt())
        iconPx = (66 * d).toInt()
        ringBox.apply {
            addView(ring, android.widget.FrameLayout.LayoutParams(-1, -1))
            addView(icon, android.widget.FrameLayout.LayoutParams(iconPx, iconPx, Gravity.CENTER))
        }
        // Stała wysokość pola: auto-zmniejszanie czcionki potrzebuje ramki, przy wrap_content spadało do minimum
        // Nagłówek: tekst albo (gdy nazwa drogi to numer, np. N240) kolorowa plakietka w tym samym polu
        headBox.apply {
            addView(head, android.widget.FrameLayout.LayoutParams(-1, -1))
            addView(plaque, android.widget.FrameLayout.LayoutParams(-2, -1, Gravity.START or Gravity.CENTER_VERTICAL))
        }
        texts.apply {
            orientation = LinearLayout.VERTICAL
            addView(dist, LinearLayout.LayoutParams(-1, -2))
            addView(headBox, LinearLayout.LayoutParams(-1, (36 * d).toInt()))
            addView(sub, LinearLayout.LayoutParams(-1, -2))
        }
        view.addView(ringBox, LinearLayout.LayoutParams((100 * d).toInt(), (100 * d).toInt()))
        // Teksty zajmują całą resztę szerokości stałej karty (waga 1), więc nic nie rozciąga ramki
        view.addView(texts, LinearLayout.LayoutParams(0, -2, 1f).apply { leftMargin = (14 * d).toInt() })
        // Duży znak ograniczenia prędkości po prawej (tylko w nawigacji, gdy limit jest znany)
        limitSign.visibility = View.GONE
        view.addView(limitSign, LinearLayout.LayoutParams((92 * d).toInt(), (92 * d).toInt()).apply { leftMargin = (18 * d).toInt() })
    }

    private fun setIcon(sign: Int, kind: Int, color: Int, weight: Float) {
        val key = "$sign/$kind/$color/$weight/$iconPx"
        if (key == iconKey) return
        iconKey = key
        icon.setImageBitmap(CockpitManeuverIcons.bitmap(sign, iconPx, color, kind, weight))
    }

    fun update(state: NavSession.State, light: Boolean) {
        val pal = CarPalette(light)
        view.carPanel(density, CarDims.PANEL_RADIUS_DP, pal.card, pal.outline, (CarDims.HAIRLINE_DP * density).toInt().coerceAtLeast(1))
        ring.pal = pal
        dist.setTextColor(pal.text); head.setTextColor(pal.text); sub.setTextColor(pal.sub); noteView.setTextColor(pal.accent)
        val p = state.progress
        // Cienka karta tylko w zwykłej jeździe z trasą i znanym manewrem; komunikaty, planowanie i dojazd zawsze w pełnej
        val driving = state.navigating && !state.arrived && !state.planning && p != null
        compact = driving && TopCardMode.compact(compact, p!!.distanceToNextM)
        applyMode(compact)
        fixSize(state.navigating)
        val signLimit = if (state.navigating && !state.arrived) p?.speedLimitKmh else null
        limitSign.limit = signLimit
        limitSign.speedState = RoadRef.speedState(state.speedKmh, signLimit)
        limitSign.camera = signLimit != null && state.hazardKind == "camera" && state.hazardDistanceM in 5.0..1200.0
        // W nawigacji miejsce na znak limitu jest zawsze zarezerwowane (INVISIBLE), żeby teksty nie zmieniały szerokości
        limitSign.visibility = if (CockpitMode.glass) View.GONE   // Szkło: znak stoi przy prędkości (CarTripPanel), jak na telefonie
            else if (signLimit != null) View.VISIBLE else if (state.navigating) View.INVISIBLE else View.GONE

        fun show(distText: CharSequence?, headline: String, subline: String?, sign: Int, frac: Float, urgent: Boolean = false, kind: Int = 0) {
            dist.visibility = if (distText != null) View.VISIBLE else View.GONE
            if (distText != null) { dist.text = distText; dist.textSize = if (CockpitMode.glass) (if (compact) 36f else 62f) else (if (compact) 30f else 44f) }
            head.text = headline
            val ref = RoadRef.parse(headline)
            plaque.set(ref)
            plaque.visibility = if (ref != null) View.VISIBLE else View.GONE
            head.visibility = if (ref != null) View.INVISIBLE else View.VISIBLE
            fitHead(if (compact) 22 else if (distText != null) 28 else 32)
            // Podpis: jedna linia z wielokropkiem; bez odległości (komunikaty) są dwie, bo jest na nie miejsce
            sub.maxLines = if (distText != null) 1 else 2
            sub.text = subline ?: ""
            sub.textSize = 18f
            sub.visibility = if (compact || subline.isNullOrBlank()) View.GONE else View.VISIBLE
            ring.frac = frac; ring.urgent = urgent; ring.invalidate()
            setIcon(sign, kind, if (urgent) pal.danger else pal.maneuver, pal.maneuverWeight)
        }

        when {
            state.planning -> show(null, "Wyznaczam trasę…", null, Sign.CONTINUE, 0f)
            !state.navigating && state.message != null -> show(null, "Uwaga", state.message, Sign.CONTINUE, 0f)
            !state.navigating -> show(null, "Dokąd jedziemy?", "Przyciski z lewej: Dom, Praca, Pętla (strzałki w kółko) lub Cel. Trasę zaplanujesz też w telefonie", Sign.FINISH, 0f)
            state.arrived -> show(null, "Jesteś u celu", state.waypoints.lastOrNull()?.label, Sign.FINISH, 1f)
            p == null -> show(null, "Szukam pozycji…", null, Sign.CONTINUE, 0f)
            else -> {
                val next = p.nextInstruction
                val d = p.distanceToNextM
                val (num, unit) = formatDistanceShort(d).let { t ->
                    val i = t.lastIndexOf(' ')
                    if (i > 0) t.substring(0, i) to t.substring(i + 1) else t to ""
                }
                val distText = android.text.SpannableString("$num $unit").apply {
                    setSpan(android.text.style.RelativeSizeSpan(0.5f), num.length, length, 0)
                    setSpan(android.text.style.ForegroundColorSpan(pal.sub), num.length, length, 0)
                }
                val parts = parseInstruction(next?.text ?: "Jedź dalej")
                val roundExit = if (next?.sign == Sign.ROUNDABOUT && parts.road != null)
                    Regex("(\\d+)\\.").find(parts.lead ?: "")?.groupValues?.get(1) else null
                val subLine = when {
                    roundExit != null -> "$roundExit. zjazd z ronda" + (parts.sub?.let { " · $it" } ?: "")
                    parts.sub != null -> "w kierunku ${parts.sub}"
                    else -> null
                }
                val exitNo = next?.exitNo
                val headline = when {
                    exitNo != null && parts.lead?.startsWith("Zjedź zjazdem") == true ->
                        if (parts.road != null) "Zjazd $exitNo · ${parts.road}" else "Zjazd $exitNo"
                    parts.lead?.startsWith(RouteApi.ENTRY_LEAD) == true -> RouteApi.ENTRY_LEAD + (parts.road?.let { " $it" } ?: "")
                    else -> parts.headline
                }
                show(distText, headline, subLine, next?.sign ?: Sign.CONTINUE,
                    (1.0 - d.coerceAtMost(600.0) / 600.0).toFloat(), urgent = next != null && d < 150.0,
                    kind = rampKind(next?.text, next?.sign ?: Int.MIN_VALUE))
            }
        }
        // Manewr „Potem” pokazuje latarnia na mapie (CarMapRenderer), nie ta karta
        noteView.text = when {
            state.rerouting && state.navigating -> "Wyznaczam nową trasę…"
            state.navigating && !state.arrived -> state.delayNote?.takeIf { it.isNotBlank() }?.replace('\n', ' ') ?: ""   // opóźnienie po przeliczeniu trasy, jak na telefonie
            else -> ""
        }
        noteView.visibility = if (noteView.text.isEmpty()) View.GONE else View.VISIBLE
        noteView.carPanel(density, 16f, pal.card, pal.accent, (CarDims.ACCENT_STROKE_DP * density).toInt())
    }
}

/** Łuk prędkości (270°): zielony do aktualnej prędkości, czerwony powyżej limitu, czerwony znacznik limitu. */
internal class SpeedGaugeView(ctx: Context) : View(ctx) {
    var speed: Int? = null
    var limit: Int? = null
    var pal = CarPalette(true)
    private val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND }
    private val rect = RectF()
    private val maxKmh = 180f

    override fun onDraw(c: Canvas) {
        val d = resources.displayMetrics.density
        val w = 9f * d
        val r = minOf(width, height) / 2f - w
        rect.set(width / 2f - r, height / 2f - r, width / 2f + r, height / 2f + r)
        p.strokeWidth = w
        val start = 135f
        val sweep = 270f
        val s = (speed ?: 0).coerceAtLeast(0)
        val lim = limit
        if (CockpitMode.amber) {
            // Bursztyn: łuk z ząbkami jak w obrotomierzu
            val n = 36
            for (i in 0..n) {
                val f = i / n.toFloat()
                val v = f * maxKmh
                val major = i % 6 == 0
                val a = Math.toRadians((start + sweep * f).toDouble())
                val ro = r + w * 0.7f
                val ri = r - w * (if (major) 1.2f else 0.7f)
                p.color = when {
                    v <= s && lim != null && v > lim -> pal.danger
                    v <= s -> pal.accent
                    else -> pal.track
                }
                p.strokeWidth = (if (major) 3.4f else 2.4f) * d
                if (pal.light && v <= s) {   // cienki kontur aktywnych kresek w jasnym trybie
                    val keep = p.color
                    p.color = argb(110, 10, 15, 22); p.strokeWidth += 1.6f * d
                    c.drawLine(
                        width / 2f + (ri * Math.cos(a)).toFloat(), height / 2f + (ri * Math.sin(a)).toFloat(),
                        width / 2f + (ro * Math.cos(a)).toFloat(), height / 2f + (ro * Math.sin(a)).toFloat(), p
                    )
                    p.color = keep; p.strokeWidth -= 1.6f * d
                }
                c.drawLine(
                    width / 2f + (ri * Math.cos(a)).toFloat(), height / 2f + (ri * Math.sin(a)).toFloat(),
                    width / 2f + (ro * Math.cos(a)).toFloat(), height / 2f + (ro * Math.sin(a)).toFloat(), p
                )
            }
            if (lim != null) {
                val a = Math.toRadians((start + sweep * (lim / maxKmh).coerceIn(0f, 1f)).toDouble())
                p.color = Color.WHITE; p.strokeWidth = 3f * d
                c.drawLine(
                    width / 2f + ((r - w * 1.6f) * Math.cos(a)).toFloat(), height / 2f + ((r - w * 1.6f) * Math.sin(a)).toFloat(),
                    width / 2f + ((r + w * 0.9f) * Math.cos(a)).toFloat(), height / 2f + ((r + w * 0.9f) * Math.sin(a)).toFloat(), p
                )
            }
            return
        }
        p.color = pal.track
        c.drawArc(rect, start, sweep, false, p)
        if (s > 0 && pal.light) {   // cienki kontur aktywnego łuku w jasnym trybie
            p.color = argb(110, 24, 25, 28); p.strokeWidth = w + 3f * d
            c.drawArc(rect, start, sweep * (s / maxKmh).coerceIn(0f, 1f), false, p)
            p.strokeWidth = w
        }
        if (s > 0) {
            p.color = if (SpeedZones.zone(s.toInt(), lim) == SpeedZone.NONE) pal.accent else pal.speedColor(s.toInt(), lim)
            c.drawArc(rect, start, sweep * (s / maxKmh).coerceIn(0f, 1f), false, p)
        }
        if (lim != null) {
            p.color = pal.danger
            p.strokeWidth = w * 1.5f
            val a = start + sweep * (lim / maxKmh).coerceIn(0f, 1f)
            c.drawArc(rect, a - 1.2f, 2.4f, false, p)
        }
    }
}

private const val SPEED_SP_2 = 86f
private const val SPEED_SP_3 = 66f
private const val SPEED_SP_2_GLASS = 140f
private const val SPEED_SP_3_GLASS = 110f

/** Dolny panel jak na telefonie: PRZYJAZD · prędkościomierz z limitem · DO CELU. */
internal class CarTripPanel(ctx: Context, private val density: Float) {
    private val pal0 = CarPalette(true)
    private val gauge = SpeedGaugeView(ctx)
    private val speedText = text(ctx, SPEED_SP_2, true)
    private val limitText = text(ctx, 16f, true)
    // Ta sama hierarchia co na telefonie: duża godzina przyjazdu, pod nią mniejszy czas do celu; podpisy czytelne z fotela kierowcy
    private val etaLabel = text(ctx, 22f, true)
    private val etaClock = text(ctx, 42f, true)
    private val etaDur = text(ctx, 30f, true)
    private val distLabel = text(ctx, 22f, true)
    private val distValue = text(ctx, 46f, true)
    private val simLabel = text(ctx, 16f, true)
    /** Szkło: podpis „km/h” pod dużą liczbą prędkości (zamiast łuku wokół niej). */
    private val unitText = text(ctx, 20f, true)
    /** Szkło: „Wys. 12 m” pod dystansem, jak na telefonie. */
    private val altText = text(ctx, 24f, true).apply { visibility = View.GONE }
    /** Szkło: znak limitu obok prędkości (jak na telefonie), nie w karcie manewru. */
    private val limitSign = LimitSignView(ctx).apply { visibility = View.GONE }
    private lateinit var gaugeBox: android.widget.FrameLayout
    private lateinit var leftCol: LinearLayout
    private lateinit var rightCol: LinearLayout
    private var glassLayout: Boolean? = null
    val view = LinearLayout(ctx)

    private fun text(ctx: Context, sp: Float, bold: Boolean) = TextView(ctx).apply {
        textSize = sp
        if (bold) typeface = carFont(ctx, true, 700)
        includeFontPadding = false
    }

    init {
        val d = density
        view.orientation = LinearLayout.HORIZONTAL
        view.gravity = Gravity.CENTER_VERTICAL
        view.setPadding((12 * d).toInt(), (2 * d).toInt(), (12 * d).toInt(), (2 * d).toInt())
        view.visibility = View.GONE

        fun col(vararg v: View, gravity: Int) = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            this.gravity = gravity
            v.forEach { addView(it) }
        }
        etaLabel.text = "PRZYJAZD"
        leftCol = col(etaLabel, etaClock, etaDur, simLabel, gravity = Gravity.START)
        val left = leftCol
        gaugeBox = android.widget.FrameLayout(ctx).apply {
            addView(gauge, android.widget.FrameLayout.LayoutParams(-1, -1))
            // Tekst w środku łuku: oba wiersze wycentrowane względem siebie (węższy nie ucieka w lewo)
            listOf(speedText).forEach {
                it.gravity = Gravity.CENTER_HORIZONTAL
                it.textAlignment = View.TEXT_ALIGNMENT_CENTER
                it.layoutParams = LinearLayout.LayoutParams(-2, -2)
            }
            // Dokładnie w środku koła (bez przesunięcia): luka łuku jest na dole, ale koło z ząbkami jest symetryczne
            // Ramka tekstu ma miejsce na descendery, więc same cyfry wypadają ok. 2,5 dp nad środkiem: korekta optyczna
            speedText.translationY = d * 2.5f
            addView(speedText, android.widget.FrameLayout.LayoutParams(-2, -2, Gravity.CENTER))
            unitText.text = "km/h"
            unitText.visibility = View.GONE
            addView(unitText, android.widget.FrameLayout.LayoutParams(-2, -2, Gravity.CENTER).apply { topMargin = (74 * d).toInt() })
        }
        val right = col(distLabel, distValue, altText, gravity = Gravity.END)
        rightCol = right
        // Pola na całą szerokość kolumny, tekst wyśrodkowany: dystans w prawo, ale nie przyklejony do krawędzi
        listOf(distLabel, distValue).forEach {
            it.gravity = Gravity.CENTER_HORIZONTAL
            it.layoutParams = LinearLayout.LayoutParams(-1, -2)
        }
        view.addView(left, LinearLayout.LayoutParams((140 * d).toInt(), -2))
        view.addView(gaugeBox, LinearLayout.LayoutParams((156 * d).toInt(), (156 * d).toInt()))
        // Dystans dalej w prawo: dodatkowy odstęp od prędkościomierza, wyrównany do prawej krawędzi panelu
        view.addView(right, LinearLayout.LayoutParams((140 * d).toInt(), -2).apply { leftMargin = (8 * d).toInt() })
        applyPalette(pal0)
    }

    private var pal = pal0

    private fun applyPalette(p: CarPalette) {
        pal = p
        view.carPanel(density, CarDims.PANEL_RADIUS_DP, p.card, p.outline, (CarDims.HAIRLINE_DP * density).toInt().coerceAtLeast(1))
        gauge.pal = p
        listOf(etaLabel, distLabel, limitText, simLabel, unitText, altText).forEach { it.setTextColor(p.sub) }
        distValue.setTextColor(p.text)
        etaClock.setTextColor(if (CockpitMode.glass) p.sub else p.text)   // Szkło: „przyjazd 10:03” przygaszony jak na telefonie
        etaDur.setTextColor(p.accent)   // czas do celu w kolorze akcentu (jak na telefonie)
    }

    fun update(state: NavSession.State, light: Boolean) {
        val p = state.progress
        val show = state.navigating && !state.arrived && p != null
        view.visibility = if (show) View.VISIBLE else View.GONE
        if (!show || p == null) return
        if (pal.light != light) applyPalette(CarPalette(light))
        applyGlassLayout(CockpitMode.glass)

        // Przystanek pośredni (np. dodana stacja): czas i dystans DO NIEGO, jak na telefonie
        val stopDist = p.stopDistanceM
        val toStop = stopDist != null
        val timeMs = if (toStop) p.stopTimeMs else state.etaMs   // ten sam czas co w powiadomieniu i w hoście
        val distM = stopDist ?: p.remainingM
        etaClock.text = if (CockpitMode.glass) "przyjazd " + arrivalClock(timeMs) else arrivalClock(timeMs)
        etaDur.text = if (CockpitMode.glass) smallUnit(formatDuration(timeMs)) else formatDuration(timeMs)
        // Kolor akcentu motywu bez utrudnień (jak na telefonie), czerwony z korkami
        etaDur.setTextColor(if (state.trafficHindrance) pal.danger else pal.accent)
        distLabel.text = if (toStop) "DO PUNKTU" else "DO CELU"
        distValue.text = if (CockpitMode.glass) smallUnit(formatDistanceShort(distM)) else formatDistanceShort(distM)
        val alt = state.altitudeM
        altText.text = if (alt != null) altitudeLabel(alt) else ""
        simLabel.text = if (state.simulate) "TEST" else ""
        simLabel.visibility = if (state.simulate) View.VISIBLE else View.GONE

        val speed = state.speedKmh
        val limit = p.speedLimitKmh
        speedText.setTextColor(pal.speedColor(speed, limit))
        animateSpeed(speed)
        limitText.text = ""   // limit widać już na znaku u góry
        gauge.limit = limit
        gauge.invalidate()
        limitSign.limit = limit
        limitSign.speedState = RoadRef.speedState(speed, limit)
        limitSign.camera = limit != null && state.hazardKind == "camera" && state.hazardDistanceM in 5.0..1200.0
    }

    /**
     * Szkło: prędkość jako duża sama liczba z podpisem „km/h” (jak na telefonie), bez łuku wokół. Pozostałe style zostają
     * przy prędkościomierzu z łukiem. Przełączane w locie, bo styl można zmienić przy podłączonym aucie.
     */
    private fun applyGlassLayout(glass: Boolean) {
        if (glassLayout == glass) return
        glassLayout = glass
        val d = density
        gauge.visibility = if (glass) View.GONE else View.VISIBLE
        unitText.visibility = if (glass) View.VISIBLE else View.GONE
        speedText.translationY = if (glass) -14f * d else 2.5f * d
        // Układ jak na telefonie: prędkość + znak limitu · DO CELU · POZOSTAŁO (czas) z „przyjazd”, wszystko większe.
        // Inne style: PRZYJAZD · prędkościomierz · DO CELU
        view.removeAllViews()
        leftCol.removeAllViews()
        limitSign.visibility = if (glass) View.VISIBLE else View.GONE
        if (glass) {
            etaLabel.text = "POZOSTAŁO"
            // Jak na telefonie: kolumny wyrównane do lewej, podpis nad dużą liczbą, pod nią drobniejsza linia
            listOf(etaLabel, etaDur, etaClock, simLabel).forEach { it.gravity = Gravity.START; it.layoutParams = LinearLayout.LayoutParams(-1, -2) }
            listOf(distLabel, distValue, altText).forEach { it.gravity = Gravity.START; it.layoutParams = LinearLayout.LayoutParams(-1, -2) }
            leftCol.gravity = Gravity.START; rightCol.gravity = Gravity.START
            altText.visibility = View.VISIBLE
            etaLabel.textSize = 26f; distLabel.textSize = 26f
            etaClock.textSize = 28f; etaDur.textSize = 66f; distValue.textSize = 66f
            unitText.text = "KM/H"
            listOf(etaLabel, etaDur, etaClock, simLabel).forEach { leftCol.addView(it) }
            view.addView(gaugeBox, LinearLayout.LayoutParams((196 * d).toInt(), (176 * d).toInt()))
            view.addView(limitSign, LinearLayout.LayoutParams((84 * d).toInt(), (84 * d).toInt()).apply { leftMargin = (4 * d).toInt() })
            view.addView(android.view.View(view.context), LinearLayout.LayoutParams(0, 1, 1f))   // rozpycha: DO CELU i POZOSTAŁO po prawej
            view.addView(rightCol, LinearLayout.LayoutParams((210 * d).toInt(), -2).apply { leftMargin = (24 * d).toInt() })
            view.addView(leftCol, LinearLayout.LayoutParams((230 * d).toInt(), -2))
        } else {
            etaLabel.text = "PRZYJAZD"
            altText.visibility = View.GONE
            listOf(distLabel, distValue).forEach { it.gravity = Gravity.CENTER_HORIZONTAL; it.layoutParams = LinearLayout.LayoutParams(-1, -2) }
            rightCol.gravity = Gravity.END
            etaLabel.textSize = 22f; distLabel.textSize = 22f
            etaClock.textSize = 42f; etaDur.textSize = 30f; distValue.textSize = 46f
            unitText.text = "km/h"
            listOf(etaLabel, etaClock, etaDur, simLabel).forEach { leftCol.addView(it) }
            view.addView(leftCol, LinearLayout.LayoutParams((140 * d).toInt(), -2))
            view.addView(gaugeBox, LinearLayout.LayoutParams((156 * d).toInt(), (156 * d).toInt()))
            view.addView(rightCol, LinearLayout.LayoutParams((140 * d).toInt(), -2).apply { leftMargin = (8 * d).toInt() })
        }
        speedText.textSize = if (glass) (if (speedDigits == 3) SPEED_SP_3_GLASS else SPEED_SP_2_GLASS) else (if (speedDigits == 3) SPEED_SP_3 else SPEED_SP_2)
    }

    /** „11,9 km” → liczba duża, jednostka o połowę mniejsza (jak na telefonie). */
    private fun smallUnit(t: String): CharSequence {
        val sp = android.text.SpannableString(t)
        var i = 0
        while (i < t.length) {
            if (t[i].isLetter()) {   // jednostka od pierwszej litery do końca; „1 h 05 min” zostaje w całości liczbą
                var j = i
                while (j < t.length && (t[j].isLetter())) j++
                sp.setSpan(android.text.style.RelativeSizeSpan(0.5f), i, j, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                i = j
            } else i++
        }
        return sp
    }

    private var shownSpeed = -1f
    private var speedAnim: android.animation.ValueAnimator? = null
    private var speedDigits = 2

    /** Duże cyfry w kole; trzy cyfry (100+) mniejsze, żeby mieściły się w łuku. */
    private fun setSpeedText(t: String) {
        speedText.text = t
        val digits = if (t.length >= 3) 3 else 2
        if (digits != speedDigits) {
            speedDigits = digits
            speedText.textSize = if (CockpitMode.glass) (if (digits == 3) SPEED_SP_3_GLASS else SPEED_SP_2_GLASS)
                else (if (digits == 3) SPEED_SP_3 else SPEED_SP_2)
        }
    }

    /** Zwolnienie zasobów przy zniszczeniu mapy auta: animacja prędkości nie może żyć dalej bez widoku. */
    fun release() {
        speedAnim?.cancel()
        speedAnim = null
        shownSpeed = -1f
    }

    /** Liczba i łuk dochodzą do prędkości w ok. 250 ms zamiast skakać (subtelnie, bez migania). */
    private fun animateSpeed(target: Int?) {
        if (target == null) {
            speedAnim?.cancel(); shownSpeed = -1f
            setSpeedText("—"); gauge.speed = null; gauge.invalidate()
            return
        }
        if (shownSpeed < 0f) shownSpeed = target.toFloat()
        speedAnim?.cancel()
        speedAnim = android.animation.ValueAnimator.ofFloat(shownSpeed, target.toFloat()).apply {
            duration = 250
            interpolator = android.view.animation.DecelerateInterpolator()
            addUpdateListener {
                shownSpeed = it.animatedValue as Float
                val v = shownSpeed.toInt()
                setSpeedText(v.toString())
                gauge.speed = v
                gauge.invalidate()
            }
            start()
        }
    }
}

/** Karta serii zakrętów jak na telefonie: plan drogi, nazwa, odległość i zalecana prędkość. */
internal class CarCurveCard(ctx: Context, private val density: Float) {
    private val shapeView = ShapeView(ctx)
    private val label = TextView(ctx).apply { textSize = 18f; typeface = carFont(ctx, false, 700); includeFontPadding = false }
    private val main = TextView(ctx).apply { textSize = 30f; typeface = carFont(ctx, true, 800); includeFontPadding = false }
    private val where = TextView(ctx).apply { textSize = 20f; includeFontPadding = false }
    private val rec = TextView(ctx).apply {
        textSize = 28f; typeface = carFont(ctx, true, 800); gravity = Gravity.CENTER
    }
    val view = LinearLayout(ctx)

    init {
        val d = density
        view.orientation = LinearLayout.HORIZONTAL
        view.gravity = Gravity.CENTER_VERTICAL
        view.setPadding((14 * d).toInt(), (10 * d).toInt(), (14 * d).toInt(), (10 * d).toInt())
        view.visibility = View.GONE
        val texts = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            addView(label); addView(main); addView(where)
        }
        view.addView(shapeView, LinearLayout.LayoutParams((110 * d).toInt(), (64 * d).toInt()))
        view.addView(texts, LinearLayout.LayoutParams(-2, -2).apply { leftMargin = (12 * d).toInt(); rightMargin = (12 * d).toInt() })
        view.addView(rec, LinearLayout.LayoutParams((68 * d).toInt(), (68 * d).toInt()))
    }

    fun update(state: NavSession.State, light: Boolean) {
        val s = state.curveSeries
        val show = state.navigating && !state.arrived && s != null && s.distanceM <= 500.0
        view.visibility = if (show) View.VISIBLE else View.GONE
        if (!show || s == null) return
        val pal = CarPalette(light)
        val tone = if (s.verySharp) pal.danger else pal.accent
        label.text = when {
            s.count > 1 -> "SERIA ZAKRĘTÓW"
            s.verySharp -> "BARDZO OSTRY ZAKRĘT"
            else -> "OSTRY ZAKRĘT"
        }
        main.text = if (s.count > 1) {
            val n = s.count
            val word = if (n % 10 in 2..4 && n % 100 !in 12..14) "zakręty" else "zakrętów"
            "$n $word · ${formatDistanceShort(s.lengthM)}"
        } else if (s.firstLeft) "W lewo" else "W prawo"
        where.text = if (s.distanceM <= 20.0) "teraz" else "za ${((s.distanceM / 50.0).toInt() * 50).coerceAtLeast(50)} m"
        label.setTextColor(tone); main.setTextColor(pal.text); where.setTextColor(pal.sub)
        val over = state.speedKmh != null && state.speedKmh > s.recKmh + 5
        rec.text = s.recKmh.toString()
        rec.setTextColor(Color.WHITE)
        rec.background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(if (over) pal.danger else pal.card)
            setStroke((3 * density).toInt(), tone)
        }
        view.carPanel(density, CarDims.PANEL_RADIUS_DP, pal.card, tone, (CarDims.ACCENT_STROKE_DP * density).toInt())
        shapeView.set(s.shape, tone)
    }

    private class ShapeView(ctx: Context) : View(ctx) {
        private var pts: List<GeoPoint> = emptyList()
        private var tone = Color.YELLOW
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND
        }
        private val path = Path()

        fun set(p: List<GeoPoint>, t: Int) {
            if (p !== pts || t != tone) { pts = p; tone = t; invalidate() }
        }

        override fun onDraw(c: Canvas) {
            val d = resources.displayMetrics.density
            path.reset()
            if (pts.size >= 2) {
                val k = Math.cos(Math.toRadians(pts.first().lat))
                val xs = pts.map { it.lon * k }
                val ys = pts.map { it.lat }
                val minX = xs.min(); val maxX = xs.max(); val minY = ys.min(); val maxY = ys.max()
                val span = maxOf(maxX - minX, maxY - minY).coerceAtLeast(1e-9)
                val pad = 6 * d
                val sc = minOf(width - pad * 2, height - pad * 2)
                val offX = (width - (maxX - minX) / span * sc) / 2
                val offY = (height - (maxY - minY) / span * sc) / 2
                pts.indices.forEach { i ->
                    val x = (offX + (xs[i] - minX) / span * sc).toFloat()
                    val y = (offY + (maxY - ys[i]) / span * sc).toFloat()
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
            } else {
                path.moveTo(width * 0.1f, height * 0.85f)
                path.cubicTo(width * 0.3f, height * 0.85f, width * 0.3f, height * 0.2f, width * 0.55f, height * 0.2f)
                path.lineTo(width * 0.9f, height * 0.2f)
            }
            paint.color = Color.argb(70, Color.red(tone), Color.green(tone), Color.blue(tone))
            paint.strokeWidth = 8 * d
            c.drawPath(path, paint)
            paint.color = tone
            paint.strokeWidth = 4 * d
            c.drawPath(path, paint)
        }
    }
}

/**
 * Panel na ekranie startowym (bez trasy): duża prędkość ze znakiem limitu, droga i miejscowość („N242 · Heerhugowaard”),
 * a pod spodem godzina, wysokość i kierunek jazdy.
 */
internal class CarIdlePanel(ctx: Context, private val density: Float) {
    private val speed = TextView(ctx).apply { textSize = 48f; typeface = carFont(ctx, true, 800); includeFontPadding = false }
    private val speedUnit = TextView(ctx).apply { textSize = 20f; typeface = carFont(ctx, false, 600); includeFontPadding = false; text = "km/h" }
    private val limitSign = LimitSignView(ctx)
    private val road = TextView(ctx).apply {
        textSize = 22f; typeface = carFont(ctx, true, 700); includeFontPadding = false
        maxLines = 1; ellipsize = android.text.TextUtils.TruncateAt.END
    }
    private val details = TextView(ctx).apply { textSize = 20f; typeface = carFont(ctx, false, 600); includeFontPadding = false }
    val view = LinearLayout(ctx)
    private var light: Boolean? = null
    private val fmt = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())

    init {
        val d = density
        view.orientation = LinearLayout.VERTICAL
        view.setPadding((18 * d).toInt(), (12 * d).toInt(), (20 * d).toInt(), (12 * d).toInt())
        view.visibility = View.GONE
        val top = LinearLayout(ctx).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val speedBox = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.BOTTOM
            addView(speed); addView(speedUnit, LinearLayout.LayoutParams(-2, -2).apply { leftMargin = (5 * d).toInt(); bottomMargin = (6 * d).toInt() })
        }
        top.addView(speedBox)
        top.addView(limitSign, LinearLayout.LayoutParams((58 * d).toInt(), (58 * d).toInt()).apply { leftMargin = (16 * d).toInt() })
        // Domyślnie wiersz dostałby MATCH_PARENT i karta (szeroka tyle co nazwa drogi) ściskałaby znak limitu
        view.addView(top, LinearLayout.LayoutParams(-2, -2))
        view.addView(road, LinearLayout.LayoutParams(-2, -2).apply { topMargin = (6 * d).toInt() })
        view.addView(details, LinearLayout.LayoutParams(-2, -2).apply { topMargin = (4 * d).toInt() })
        road.maxWidth = (340 * d).toInt()
    }

    fun update(state: NavSession.State, isLight: Boolean, info: FreeDriveInfo = FreeDriveInfo()) {
        val show = !state.navigating && !state.arrived
        view.visibility = if (show) View.VISIBLE else View.GONE
        if (!show) return
        val p = CarPalette(isLight)
        if (light != isLight) {
            light = isLight
            view.carPanel(density, CarDims.PANEL_RADIUS_DP, p.card, p.outline, (CarDims.HAIRLINE_DP * density).toInt().coerceAtLeast(1))
            speedUnit.setTextColor(p.sub); details.setTextColor(p.sub); road.setTextColor(p.text)
        }
        val v = state.speedKmh ?: 0
        speed.text = v.toString()
        // Przekroczenie limitu: prędkość na czerwono, jak ostrzeżenie na telefonie
        speed.setTextColor(p.speedColor(v, info.limitKmh))
        limitSign.limit = info.limitKmh
        limitSign.visibility = if (info.limitKmh != null) View.VISIBLE else View.GONE
        val label = RoadPicker.join(info.road, info.place)
        road.text = label
        road.visibility = if (label.isEmpty()) View.GONE else View.VISIBLE
        val parts = mutableListOf(fmt.format(java.util.Date()))
        if (state.bearingKnown && v >= 5) parts.add(RoadPicker.compass(state.bearing))
        details.text = parts.joinToString("  ·  ")
    }
}

/**
 * Małe powiadomienie „Dodać stację do trasy?” z przyciskami Dodaj / Anuluj, rysowane na mapie auta
 * (zamiast pełnoekranowego szablonu hosta, który zasłaniał całą nawigację). Znika samo po kilkunastu sekundach.
 */
internal class CarStationPrompt(ctx: Context, private val density: Float) {
    val view = LinearLayout(ctx)
    private val title = TextView(ctx).apply { textSize = 22f; typeface = carFont(ctx, false, 700); includeFontPadding = false }
    private val name = TextView(ctx).apply {
        textSize = 30f; typeface = carFont(ctx, true, 800); includeFontPadding = false
        maxLines = 2; ellipsize = android.text.TextUtils.TruncateAt.END
    }
    private val accept = TextView(ctx)
    private val decline = TextView(ctx)
    private var light: Boolean? = null
    private var styledSafe: Boolean? = null   // wygląd przycisków zależy też od tego, który z nich jest bezpieczny

    init {
        val d = density
        view.orientation = LinearLayout.VERTICAL
        view.setPadding((20 * d).toInt(), (16 * d).toInt(), (20 * d).toInt(), (16 * d).toInt())
        view.visibility = View.GONE
        fun button(t: TextView, label: String) = t.apply {
            text = label; textSize = 24f; typeface = carFont(ctx, true, 800)
            gravity = Gravity.CENTER; includeFontPadding = false
            minWidth = (120 * d).toInt(); minHeight = (64 * d).toInt()
        }
        button(accept, "DODAJ"); button(decline, "ANULUJ")
        val row = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            addView(accept, LinearLayout.LayoutParams(0, -2, 1f))
            addView(decline, LinearLayout.LayoutParams(0, -2, 1f).apply { leftMargin = (14 * d).toInt() })
        }
        view.addView(title)
        view.addView(name, LinearLayout.LayoutParams(-1, -2).apply { topMargin = (2 * d).toInt() })
        view.addView(row, LinearLayout.LayoutParams(-1, -2).apply { topMargin = (14 * d).toInt() })
        view.layoutParams = android.widget.FrameLayout.LayoutParams((400 * d).toInt(), android.widget.FrameLayout.LayoutParams.WRAP_CONTENT)
    }

    /** Domyślnie pytanie o stację; z innymi tekstami służy też do potwierdzenia końca nawigacji ([CarMapRenderer.showStopPrompt]). */
    fun show(
        stationName: String,
        isLight: Boolean,
        titleText: String = "Dodać stację do trasy?",
        acceptText: String = "DODAJ",
        declineText: String = "ANULUJ",
        declineIsSafe: Boolean = false
    ) {
        val p = CarPalette(isLight)
        if (light != isLight || styledSafe != declineIsSafe) {
            light = isLight
            styledSafe = declineIsSafe
            view.carPanel(density, CarDims.PANEL_RADIUS_DP, p.card, p.accent, (CarDims.ACCENT_STROKE_DP * density).toInt())
            title.setTextColor(p.sub); name.setTextColor(p.text)
            val onAccent = if (isLight) Color.WHITE else Color.rgb(20, 24, 6)
            val outlineW = (2f * density).toInt()
            if (declineIsSafe) {
                // Czynność niszcząca (ZAKOŃCZ) jest drugorzędna: kontur i czerwony tekst; główny, wypełniony jest bezpieczny WRÓĆ
                accept.setTextColor(p.danger)
                accept.background = carPanelBackground(density, 14f, Color.TRANSPARENT, p.danger, outlineW)
                decline.setTextColor(onAccent)
                decline.background = carPanelBackground(density, 14f, p.accent, p.accent, 0)
            } else {
                accept.setTextColor(onAccent)
                accept.background = carPanelBackground(density, 14f, p.accent, p.accent, 0)
                decline.setTextColor(p.text)
                decline.background = carPanelBackground(density, 14f, Color.TRANSPARENT, p.outline, outlineW)
            }
        }
        title.text = titleText
        accept.text = acceptText
        decline.text = declineText
        name.text = stationName
        view.visibility = View.VISIBLE
    }

    fun hide() { view.visibility = View.GONE }
    val visible get() = view.visibility == View.VISIBLE

    /** Trafienie stuknięcia (we współrzędnych ekranu auta): 1 = Dodaj, 2 = Anuluj, 0 = reszta panelu, -1 = poza panelem. */
    fun hit(x: Float, y: Float): Int {
        if (!visible) return -1
        fun inside(v: View): Boolean {
            val loc = IntArray(2)
            v.getLocationInWindow(loc)
            return x >= loc[0] && x <= loc[0] + v.width && y >= loc[1] && y <= loc[1] + v.height
        }
        return when {
            inside(accept) -> 1
            inside(decline) -> 2
            inside(view) -> 0
            else -> -1
        }
    }
}
