package com.MapZ.app

import android.animation.ValueAnimator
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
import android.view.animation.LinearInterpolator
import android.widget.LinearLayout
import android.widget.TextView
import androidx.compose.ui.graphics.toArgb

/**
 * Pasy ruchu na ekranie Android Auto, takie same jak na telefonie (LaneRow): rząd osobnych kafli, strzałki rysowane
 * wektorowo, właściwe pasy jako pełny akcentowy kafel z ciemną strzałką, pozostałe przygaszone.
 * Dane z [NavSession.State.lanes] (OSM turn:lanes, pokazywane do [NavTuning.LANES_SHOW_M] przed manewrem).
 */
internal class CarLaneRow(ctx: Context, density: Float) {
    private val laneView = LaneView(ctx, density)
    val view: View get() = laneView

    init { laneView.visibility = View.GONE }

    fun update(state: NavSession.State, light: Boolean) {
        val lanes = state.lanes
        val show = state.navigating && !state.arrived && !lanes.isNullOrEmpty()
        laneView.visibility = if (show) View.VISIBLE else View.GONE
        if (show && lanes != null) laneView.set(lanes, CarPalette(light))
    }

    private class LaneView(ctx: Context, private val d: Float) : View(ctx) {
        private var lanes: List<Lane> = emptyList()
        private var pal = CarPalette(true)
        private val laneW = 62f * d
        private val laneH = 80f * d
        private val sepW = 5f * d
        private val pad = 10f * d
        private var hint: String? = null
        private val hintPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = carFont(ctx, false, 700)
            textSize = 20f * d
        }
        private val hintH get() = if (hint != null) 30f * d else 0f
        private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND
        }
        private val rect = RectF()

        fun set(l: List<Lane>, p: CarPalette) {
            if (l != lanes || p.light != pal.light) {
                lanes = l
                pal = p
                hint = laneHintOrAny(l)
                requestLayout()
                invalidate()
            }
        }

        override fun onMeasure(wSpec: Int, hSpec: Int) {
            val n = lanes.size
            val lanesW = pad * 2 + n * laneW + (n - 1).coerceAtLeast(0) * sepW
            val hintW = hint?.let { hintPaint.measureText(it) + pad * 2 } ?: 0f
            // W slocie pod kartą manewru dostajemy jej szerokość (EXACTLY): kafle zostają wyśrodkowane, krawędzie karty się zgadzają
            val natural = maxOf(lanesW, hintW).toInt() + 1
            val w = if (MeasureSpec.getMode(wSpec) == MeasureSpec.EXACTLY) maxOf(natural, MeasureSpec.getSize(wSpec)) else natural
            setMeasuredDimension(w, (laneH + pad * 2 + hintH).toInt() + 1)
        }

        override fun onDraw(c: Canvas) {
            // Karta jak reszta HUD-u
            rect.set(0f, 0f, width.toFloat(), height.toFloat())
            fill.color = pal.card
            stroke.strokeWidth = 1f * d
            stroke.color = pal.outline
            stroke.pathEffect = null
            if (CockpitMode.amber) {
                chamfer(c, 0.5f * d, 0.5f * d, width - 0.5f * d, height - 0.5f * d, 13f * d, fill, stroke)
            } else {
                c.drawRoundRect(rect, 22f * d, 22f * d, fill)
                rect.inset(0.5f * d, 0.5f * d)
                c.drawRoundRect(rect, 22f * d, 22f * d, stroke)
            }

            val on = if (pal.light) Color.rgb(27, 31, 36) else Color.WHITE
            val off = Color.argb(66, Color.red(on), Color.green(on), Color.blue(on))
            // Strzałka na właściwym (pełnym) kaflu: ciemna na jasnym akcencie, biała na ciemnym (jasny panel ma ciemny akcent)
            val accentLum = (0.299f * Color.red(pal.accent) + 0.587f * Color.green(pal.accent) + 0.114f * Color.blue(pal.accent)) / 255f
            val ink = if (accentLum > 0.5f) Color.rgb(20, 23, 28) else Color.WHITE
            // Podpowiedź, którego pasa się trzymać, nad pasami
            val top = pad + hintH
            hint?.let {
                hintPaint.color = pal.accent
                hintPaint.textAlign = Paint.Align.CENTER
                c.drawText(it, width / 2f, pad + 21f * d, hintPaint)
            }
            val lanesW = lanes.size * laneW + (lanes.size - 1).coerceAtLeast(0) * sepW
            var x = (width - lanesW) / 2f
            lanes.forEachIndexed { i, lane ->
                if (i > 0) x += sepW
                c.save()
                c.translate(x, top)
                rect.set(0f, 0f, laneW, laneH)
                stroke.strokeWidth = 0f
                if (lane.valid) {
                    // Właściwy pas: pełny akcentowy kafel (jak na telefonie), Bursztyn ma ścięte rogi
                    fill.color = pal.accent
                    if (CockpitMode.amber) {
                        chamferPath.rewind()
                        val k = 11f * d
                        chamferPath.moveTo(0f, 0f); chamferPath.lineTo(laneW - k, 0f); chamferPath.lineTo(laneW, k)
                        chamferPath.lineTo(laneW, laneH); chamferPath.lineTo(k, laneH); chamferPath.lineTo(0f, laneH - k); chamferPath.close()
                        c.drawPath(chamferPath, fill)
                    } else c.drawRoundRect(rect, 14f * d, 14f * d, fill)
                } else {
                    fill.color = Color.argb(18, Color.red(on), Color.green(on), Color.blue(on))
                    c.drawRoundRect(rect, 14f * d, 14f * d, fill)
                }
                lane.glyph.forEach { drawArrow(c, it, if (lane.valid) ink else off, laneW, laneH) }
                c.restore()
                x += laneW
            }
        }

        private val chamferPath = Path()

        /** Prostokąt ze ściętym prawym górnym i lewym dolnym narożnikiem: wypełnienie [f] i obrys [s] */
        private fun chamfer(c: Canvas, l: Float, t: Float, r: Float, b: Float, k: Float, f: Paint, s: Paint) {
            chamferPath.rewind()
            chamferPath.moveTo(l, t); chamferPath.lineTo(r - k, t); chamferPath.lineTo(r, t + k)
            chamferPath.lineTo(r, b); chamferPath.lineTo(l + k, b); chamferPath.lineTo(l, b - k); chamferPath.close()
            c.drawPath(chamferPath, f)
            c.drawPath(chamferPath, s)
        }

        /** Jedna strzałka pasa: kształt wspólny z telefonem ([LaneArrowShape]). */
        private fun drawArrow(c: Canvas, g: Char, color: Int, w: Float, h: Float) {
            val head = 8f * d
            stroke.color = color
            stroke.strokeWidth = 4.4f * d
            fill.color = color
            val shape = LaneArrowShape.shape(g, w, h, head)
            c.drawPath(shape.stem, stroke)
            c.drawPath(LaneArrowShape.headTriangle(shape.head, head), fill)
        }
    }
}

/**
 * Duży znak ograniczenia prędkości w karcie manewru (jak na telefonie): biała tarcza, czerwony pierścień, czarna liczba.
 * Przy zbliżającym się fotoradarze z tym samym limitem w prawym dolnym rogu pojawia się czerwona odznaka aparatu.
 */
internal class LimitSignView(ctx: Context) : View(ctx) {
    var limit: Int? = null
        set(v) { if (v != field) { field = v; invalidate() } }
    var camera = false
        set(v) { if (v != field) { field = v; invalidate() } }
    /** Stan prędkości względem limitu: kolor obwódki wokół znaku (zielony / bursztynowy / czerwony). */
    var speedState = SpeedState.NONE
        set(v) { if (v != field) { field = v; invalidate() } }
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val tmp = RectF()   // wielokrotnego użytku, żeby onDraw nie alokował

    override fun onDraw(c: Canvas) {
        val lim = limit ?: return
        val s = minOf(width, height).toFloat()
        val cx = width / 2f
        val cy = height / 2f
        // Znak ma stały rozmiar; obwódka stanu leży na zewnątrz niego, w zarezerwowanym pierścieniu
        val r = s / 2f * 0.84f
        if (speedState != SpeedState.NONE) {
            val hw = s * 0.055f
            p.style = Paint.Style.STROKE
            p.strokeWidth = hw
            p.color = RoadRef.stateColor(speedState)
            c.drawCircle(cx, cy, s / 2f - hw / 2f - s * 0.01f, p)
        }
        p.style = Paint.Style.FILL
        p.color = Color.WHITE
        p.setShadowLayer(s * 0.05f, 0f, s * 0.015f, 0x55000000)
        c.drawCircle(cx, cy, r, p)
        p.clearShadowLayer()
        p.style = Paint.Style.STROKE
        p.strokeWidth = r * 0.17f
        p.color = Cockpit.Danger.toArgb()
        c.drawCircle(cx, cy, r - p.strokeWidth / 2f, p)
        p.style = Paint.Style.FILL
        p.color = Color.rgb(20, 24, 28)
        p.typeface = carFont(context, true, 800)
        p.textAlign = Paint.Align.CENTER
        val txt = lim.toString()
        p.textSize = r * if (txt.length >= 3) 0.78f else 1.0f
        c.drawText(txt, cx, cy - (p.fontMetrics.ascent + p.fontMetrics.descent) / 2f, p)
        if (camera) {
            val br = s * 0.17f
            val bx = cx + r * 0.72f
            val by = cy + r * 0.72f
            p.color = Color.WHITE
            c.drawCircle(bx, by, br * 1.12f, p)
            p.color = Cockpit.Danger.toArgb()
            c.drawCircle(bx, by, br, p)
            val u = br / 12f
            p.color = Color.WHITE
            tmp.set(bx - 7f * u, by - 4f * u, bx + 7f * u, by + 5.5f * u); c.drawRoundRect(tmp, 2f * u, 2f * u, p)
            tmp.set(bx - 3.5f * u, by - 6.5f * u, bx + 0.5f * u, by - 3.5f * u); c.drawRoundRect(tmp, u, u, p)
            p.color = Cockpit.Danger.toArgb()
            c.drawCircle(bx, by + 0.8f * u, 3.4f * u, p)
            p.color = Color.WHITE
            c.drawCircle(bx, by + 0.8f * u, 1.7f * u, p)
        }
    }
}

/**
 * Ostrzeżenie o zagrożeniu na ekranie Android Auto, takie samo jak na telefonie (WarningBanners): pastylka z ikoną
 * w kolorowym kółku (fotoradar i odcinkowy pomiar: aparat w czerwonym, tuż przed radarem pulsuje), tekstem
 * i odległością. Większa niż dawniej, żeby była czytelna także na 8 calach.
 */
internal class CarHazardPill(ctx: Context, private val density: Float) {
    val view = LinearLayout(ctx)
    private val badge = BadgeView(ctx)
    private val label = TextView(ctx).apply {
        textSize = 24f
        typeface = carFont(ctx, false, 700)
        includeFontPadding = false
        maxLines = 2
        ellipsize = android.text.TextUtils.TruncateAt.END
    }
    private var pulser: ValueAnimator? = null

    init {
        val d = density
        view.orientation = LinearLayout.HORIZONTAL
        view.gravity = Gravity.CENTER_VERTICAL
        view.setPadding((10 * d).toInt(), (9 * d).toInt(), (24 * d).toInt(), (9 * d).toInt())
        view.visibility = View.GONE
        label.maxWidth = (420 * d).toInt()
        view.addView(badge, LinearLayout.LayoutParams((52 * d).toInt(), (52 * d).toInt()))
        view.addView(label, LinearLayout.LayoutParams(-2, -2).apply { leftMargin = (12 * d).toInt() })
    }

    fun update(state: NavSession.State, light: Boolean) {
        val text = state.hazardText
        val show = state.navigating && !state.arrived && text != null && state.hazardKind != "curve"
        view.visibility = if (show) View.VISIBLE else View.GONE
        if (!show || text == null) { stopPulse(); return }
        val pal = CarPalette(light)
        val kind = state.hazardKind
        val accent = when (kind) {
            "camera", "section" -> Cockpit.Danger.toArgb()
            "traffic", "roadhazard" -> Color.rgb(255, 138, 61)
            else -> pal.accent
        }
        val dist = if (state.hazardDistanceM > 5) " · ${formatDistanceShort(state.hazardDistanceM)}" else ""
        label.text = "$text$dist"
        label.setTextColor(pal.text)
        val hazardLine = Color.argb(184, Color.red(accent), Color.green(accent), Color.blue(accent))
        view.elevation = 12f * density
        view.background = if (CockpitMode.amber) carPanelBackground(density, 16f, pal.card, hazardLine, (2 * density).toInt())
        else GradientDrawable().apply {
            cornerRadius = 200f
            setColor(pal.card)
            setStroke((2 * density).toInt(), hazardLine)
        }
        badge.set(accent, if (kind == "camera" || kind == "section") BadgeKind.CAMERA else if (kind == "traffic" || kind == "roadhazard") BadgeKind.WARNING else BadgeKind.DOT)
        // Tuż przed zagrożeniem (do 300 m) kółko pulsuje
        if (state.hazardDistanceM in 5.0..300.0) startPulse() else stopPulse()
    }

    private fun startPulse() {
        if (pulser != null) return
        pulser = ValueAnimator.ofFloat(0.25f, 1f).apply {
            duration = 600
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.REVERSE
            interpolator = LinearInterpolator()
            addUpdateListener { badge.pulse = it.animatedValue as Float; badge.invalidate() }
            start()
        }
    }

    private fun stopPulse() {
        pulser?.cancel()
        pulser = null
        badge.pulse = 0.5f
    }

    /** Zwolnienie zasobów przy zniszczeniu mapy auta: nieskończona animacja pulsu musi się zatrzymać. */
    fun release() = stopPulse()

    private enum class BadgeKind { CAMERA, WARNING, DOT }

    private class BadgeView(ctx: Context) : View(ctx) {
        var pulse = 0.5f
        private var color = Color.RED
        private var kind = BadgeKind.CAMERA
        private val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        private val tmp = RectF()

        fun set(c: Int, k: BadgeKind) {
            if (c != color || k != kind) { color = c; kind = k; invalidate() }
        }

        override fun onDraw(c: Canvas) {
            val r = minOf(width, height) / 2f
            val cx = width / 2f
            val cy = height / 2f
            // Poświata (pulsuje) i pełne kółko
            p.color = Color.argb((90 * pulse).toInt(), Color.red(color), Color.green(color), Color.blue(color))
            c.drawCircle(cx, cy, r, p)
            p.color = color
            c.drawCircle(cx, cy, r * 0.84f, p)
            val u = r * 0.84f * 2f / 24f
            p.color = Color.WHITE
            when (kind) {
                BadgeKind.CAMERA -> {
                    // Aparat: korpus, wizjer i soczewka (jak na plakietce na mapie)
                    tmp.set(cx - 7.5f * u, cy - 4f * u, cx + 7.5f * u, cy + 6f * u); c.drawRoundRect(tmp, 2f * u, 2f * u, p)
                    tmp.set(cx - 3.5f * u, cy - 6.8f * u, cx + 0.8f * u, cy - 3.6f * u); c.drawRoundRect(tmp, 1f * u, 1f * u, p)
                    p.color = color
                    c.drawCircle(cx, cy + 1f * u, 3.6f * u, p)
                    p.color = Color.WHITE
                    c.drawCircle(cx, cy + 1f * u, 1.8f * u, p)
                }
                BadgeKind.WARNING -> {
                    // Wykrzyknik
                    tmp.set(cx - 1.6f * u, cy - 7f * u, cx + 1.6f * u, cy + 2.5f * u); c.drawRoundRect(tmp, 1.6f * u, 1.6f * u, p)
                    c.drawCircle(cx, cy + 6f * u, 1.9f * u, p)
                }
                BadgeKind.DOT -> c.drawCircle(cx, cy, 3f * u, p)
            }
        }
    }
}

/**
 * Czerwona poświata przy krawędziach mapy przy mocnym przekroczeniu limitu (jak na telefonie).
 * Statyczny gradient, tylko płynnie wchodzi i znika: nic nie pulsuje ani nie miga.
 */
internal class EdgeGlowView(ctx: Context) : View(ctx) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    var color: Int = Color.rgb(229, 57, 53)
        set(v) { field = v; shaderW = -1 }
    /** Jasny motyw: poświata słabsza, bo na jasnej mapie czerwień łatwo robi się różowa i męcząca. */
    var strength = 1f
        set(v) { if (v != field) { field = v; shaderW = -1; invalidate() } }
    private var shaderW = -1
    private var shaderH = -1

    init { alpha = 0f; visibility = GONE }

    /** Zatrzymuje trwającą animację i chowa poświatę (zniszczenie mapy auta). */
    fun release() {
        animate().cancel()
        alpha = 0f
        visibility = GONE
    }

    /** Pokazuje albo chowa poświatę z krótką animacją. */
    fun setActive(on: Boolean) {
        if (on) {
            if (visibility != VISIBLE) visibility = VISIBLE
            animate().alpha(1f).setDuration(300).start()
        } else if (visibility == VISIBLE) {
            animate().alpha(0f).setDuration(400).withEndAction { visibility = GONE }.start()
        }
    }

    override fun onDraw(c: Canvas) {
        if (shaderW != width || shaderH != height) {
            shaderW = width; shaderH = height
            val r = Math.hypot(width / 2.0, height / 2.0).toFloat()
            paint.shader = android.graphics.RadialGradient(
                width / 2f, height / 2f, r,
                intArrayOf(Color.TRANSPARENT, Color.TRANSPARENT, Color.argb((125 * strength).toInt(), Color.red(color), Color.green(color), Color.blue(color))),
                floatArrayOf(0f, 0.5f, 1f), android.graphics.Shader.TileMode.CLAMP
            )
        }
        c.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
    }
}

/**
 * Plakietka numeru drogi jak na tablicach (A7, N240, E22): kolorowe pole z jasną ramką wewnątrz.
 * Zastępuje zwykły tekst nagłówka karty, gdy nazwa drogi to sam numer.
 */
internal class RoadPlaqueView(ctx: Context, private val density: Float) : View(ctx) {
    private var info: RoadRefInfo? = null
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val rect = RectF()

    init { p.typeface = carFont(ctx, true, 800) }

    fun set(i: RoadRefInfo?) {
        if (i == info) return
        info = i
        requestLayout(); invalidate()
    }

    private fun textSizePx() = 26f * density

    override fun onMeasure(widthSpec: Int, heightSpec: Int) {
        val i = info
        p.textSize = textSizePx()
        val w = if (i == null) 0 else (p.measureText(i.label) + 28f * density).toInt()
        val h = MeasureSpec.getSize(heightSpec).takeIf { it > 0 } ?: (36f * density).toInt()
        setMeasuredDimension(w, h)
    }

    override fun onDraw(c: Canvas) {
        val i = info ?: return
        val r = 8f * density
        rect.set(0f, 0f, width.toFloat(), height.toFloat())
        p.style = Paint.Style.FILL
        p.color = RoadRef.background(i.kind)
        c.drawRoundRect(rect, r, r, p)
        // Cienka jasna ramka wewnątrz, jak na tablicach drogowych
        p.style = Paint.Style.STROKE
        p.strokeWidth = 1.6f * density
        p.color = RoadRef.foreground(i.kind)
        p.alpha = 190
        val inset = 3f * density
        rect.inset(inset, inset)
        c.drawRoundRect(rect, r - inset * 0.6f, r - inset * 0.6f, p)
        p.alpha = 255
        p.style = Paint.Style.FILL
        p.color = RoadRef.foreground(i.kind)
        p.textAlign = Paint.Align.CENTER
        p.textSize = textSizePx()
        c.drawText(i.label, width / 2f, height / 2f - (p.fontMetrics.ascent + p.fontMetrics.descent) / 2f, p)
    }
}
