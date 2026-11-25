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
internal class CarPalette(val light: Boolean) {
    // Styl Bursztyn: te same kolory co na telefonie (MotoTheme), w obu wariantach
    private val amber = CockpitMode.amber
    val card = if (amber) (if (light) Color.rgb(255, 255, 255) else Color.rgb(18, 22, 29))
        else if (light) Color.rgb(250, 250, 248) else Color.rgb(28, 29, 32)
    val outline = if (amber) (if (light) Color.rgb(213, 218, 224) else Color.rgb(43, 49, 60))
        else if (light) Color.rgb(214, 214, 208) else Color.rgb(60, 62, 68)
    val text = if (amber) (if (light) Color.rgb(10, 15, 22) else Color.rgb(244, 239, 231))
        else if (light) Color.rgb(24, 25, 28) else Color.WHITE
    val sub = if (amber) (if (light) Color.rgb(90, 99, 112) else Color.rgb(142, 149, 162))
        else if (light) Color.rgb(110, 112, 118) else Color.rgb(160, 163, 170)
    val track = if (amber) (if (light) Color.rgb(213, 218, 224) else Color.rgb(35, 41, 51))
        else if (light) Color.rgb(226, 226, 220) else Color.rgb(58, 60, 66)
    // Zieleń: w jasnym panelu ciemniejsza (limonka na bieli jest prawie niewidoczna), w ciemnym limonkowa jak na telefonie
    val accent: Int = if (amber) (if (light) Color.rgb(154, 91, 0) else Color.rgb(246, 181, 60))
        else if (light) Color.rgb(46, 125, 0) else Color.rgb(184, 242, 58)
    val danger: Int get() = Cockpit.Danger.toArgb()
}

/**
 * Tło panelu na ekranie samochodu: zaokrąglone (Klasyczny) albo ze ściętym prawym górnym i lewym dolnym
 * narożnikiem (Bursztyn), jak [ChamferShape] na telefonie.
 */
internal fun carPanelBackground(density: Float, radiusDp: Float, fill: Int, stroke: Int, strokePx: Int): android.graphics.drawable.Drawable =
    if (CockpitMode.amber) ChamferDrawable(fill, stroke, strokePx.toFloat(), radiusDp * 0.6f * density)
    else GradientDrawable().apply {
        cornerRadius = radiusDp * density
        setColor(fill)
        if (strokePx > 0) setStroke(strokePx, stroke)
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
 * Karta u góry jak na telefonie (Cockpit): pierścień z ikoną manewru, duża odległość do skrętu, nazwa ulicy i kierunek.
 * Zastępuje kartę hosta Android Auto (jej wyglądu nie da się zmienić); ten sam widok pokazuje komunikaty
 * („Dokąd jedziemy?”, „Wyznaczam trasę…”, „Jesteś u celu”).
 */
internal class CarTopCard(private val ctx: Context, private val density: Float) {
    private val ring = TurnRingView(ctx)
    private val icon = android.widget.ImageView(ctx)
    private val dist = TextView(ctx).apply { includeFontPadding = false; setTypeface(typeface, Typeface.BOLD) }
    private val head = TextView(ctx).apply {
        includeFontPadding = false; setTypeface(typeface, Typeface.BOLD)
        maxLines = 2; ellipsize = android.text.TextUtils.TruncateAt.END
    }
    private val sub = TextView(ctx).apply {
        includeFontPadding = false; setTypeface(typeface, Typeface.BOLD)
        maxLines = 3; ellipsize = android.text.TextUtils.TruncateAt.END
    }
    private val note = TextView(ctx).apply { includeFontPadding = false; setTypeface(typeface, Typeface.BOLD) }
    private val limitSign = LimitSignView(ctx)
    val view = LinearLayout(ctx)
    private var iconKey = ""

    init {
        val d = density
        view.orientation = LinearLayout.HORIZONTAL
        view.gravity = Gravity.CENTER_VERTICAL
        view.setPadding((14 * d).toInt(), (12 * d).toInt(), (22 * d).toInt(), (12 * d).toInt())
        listOf(dist, head, sub, note).forEach { it.maxWidth = (400 * d).toInt() }
        val ringBox = android.widget.FrameLayout(ctx).apply {
            addView(ring, android.widget.FrameLayout.LayoutParams(-1, -1))
            addView(icon, android.widget.FrameLayout.LayoutParams((66 * d).toInt(), (66 * d).toInt(), Gravity.CENTER))
        }
        val texts = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            addView(dist); addView(head); addView(sub); addView(note)
        }
        view.addView(ringBox, LinearLayout.LayoutParams((100 * d).toInt(), (100 * d).toInt()))
        view.addView(texts, LinearLayout.LayoutParams(-2, -2).apply { leftMargin = (14 * d).toInt() })
        // Duży znak ograniczenia prędkości po prawej (tylko w nawigacji, gdy limit jest znany)
        limitSign.visibility = View.GONE
        view.addView(limitSign, LinearLayout.LayoutParams((92 * d).toInt(), (92 * d).toInt()).apply { leftMargin = (18 * d).toInt() })
    }

    private fun setIcon(sign: Int, kind: Int, color: Int) {
        val key = "$sign/$kind/$color"
        if (key == iconKey) return
        iconKey = key
        icon.setImageBitmap(CockpitManeuverIcons.bitmap(sign, (66 * density).toInt(), color, kind))
    }

    fun update(state: NavSession.State, light: Boolean) {
        val pal = CarPalette(light)
        view.background = carPanelBackground(density, 24f, pal.card, pal.outline, (1 * density).toInt().coerceAtLeast(1))
        ring.pal = pal
        dist.setTextColor(pal.text); head.setTextColor(pal.text); sub.setTextColor(pal.sub); note.setTextColor(pal.accent)
        val p = state.progress
        val signLimit = if (state.navigating && !state.arrived) p?.speedLimitKmh else null
        limitSign.limit = signLimit
        limitSign.camera = signLimit != null && state.hazardKind == "camera" && state.hazardDistanceM in 5.0..1200.0
        limitSign.visibility = if (signLimit != null) View.VISIBLE else View.GONE

        fun show(distText: CharSequence?, headline: String, subline: String?, sign: Int, frac: Float, urgent: Boolean = false, kind: Int = 0) {
            dist.visibility = if (distText != null) View.VISIBLE else View.GONE
            if (distText != null) { dist.text = distText; dist.textSize = 52f }
            head.text = headline
            head.textSize = if (distText != null) 28f else 32f
            sub.text = subline ?: ""
            sub.textSize = 20f
            sub.visibility = if (subline.isNullOrBlank()) View.GONE else View.VISIBLE
            ring.frac = frac; ring.urgent = urgent; ring.invalidate()
            setIcon(sign, kind, if (urgent) pal.danger else pal.accent)
        }

        when {
            state.planning -> show(null, "Wyznaczam trasę…", null, Sign.CONTINUE, 0f)
            !state.navigating && state.message != null -> show(null, "Uwaga", state.message, Sign.CONTINUE, 0f)
            !state.navigating -> show(null, "Dokąd jedziemy?", "Stuknij „Cel” albo zaplanuj trasę w telefonie", Sign.FINISH, 0f)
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
                    kind = rampKind(next?.text))
            }
        }
        note.text = if (state.rerouting && state.navigating) "Wyznaczam nową trasę…" else ""
        note.textSize = 17f
        note.visibility = if (note.text.isEmpty()) View.GONE else View.VISIBLE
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
        val over = lim != null && s > lim + 3
        if (s > 0) {
            p.color = if (over) pal.danger else pal.accent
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

/** Dolny panel jak na telefonie: PRZYJAZD · prędkościomierz z limitem · DO CELU. */
internal class CarTripPanel(ctx: Context, private val density: Float) {
    private val pal0 = CarPalette(true)
    private val gauge = SpeedGaugeView(ctx)
    private val speedText = text(ctx, 46f, true)
    private val limitText = text(ctx, 12f, true)
    private val etaLabel = text(ctx, 14f, true)
    // Duża liczba minut do końca, pod nią godzina przyjazdu (wcześniej odwrotnie)
    private val etaClock = text(ctx, 28f, true)
    private val etaDur = text(ctx, 46f, true)
    private val distLabel = text(ctx, 14f, true)
    private val distValue = text(ctx, 46f, true)
    private val simLabel = text(ctx, 11f, true)
    val view = LinearLayout(ctx)

    private fun text(ctx: Context, sp: Float, bold: Boolean) = TextView(ctx).apply {
        textSize = sp
        if (bold) setTypeface(typeface, Typeface.BOLD)
        includeFontPadding = false
    }

    init {
        val d = density
        view.orientation = LinearLayout.HORIZONTAL
        view.gravity = Gravity.CENTER_VERTICAL
        view.setPadding((16 * d).toInt(), (8 * d).toInt(), (16 * d).toInt(), (8 * d).toInt())
        view.visibility = View.GONE

        fun col(vararg v: View, gravity: Int) = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            this.gravity = gravity
            v.forEach { addView(it) }
        }
        etaLabel.text = "PRZYJAZD"
        val left = col(etaLabel, etaDur, etaClock, simLabel, gravity = Gravity.START)
        val gaugeBox = android.widget.FrameLayout(ctx).apply {
            addView(gauge, android.widget.FrameLayout.LayoutParams(-1, -1))
            // Tekst w środku łuku: oba wiersze wycentrowane względem siebie (węższy nie ucieka w lewo)
            listOf(speedText, limitText).forEach {
                it.gravity = Gravity.CENTER_HORIZONTAL
                it.textAlignment = View.TEXT_ALIGNMENT_CENTER
                it.layoutParams = LinearLayout.LayoutParams(-2, -2)
            }
            val mid = col(speedText, limitText, gravity = Gravity.CENTER_HORIZONTAL)
            addView(mid, android.widget.FrameLayout.LayoutParams(-2, -2, Gravity.CENTER))
        }
        val right = col(distLabel, distValue, gravity = Gravity.END)
        // Pola na całą szerokość kolumny, tekst wyśrodkowany: dystans w prawo, ale nie przyklejony do krawędzi
        listOf(distLabel, distValue).forEach {
            it.gravity = Gravity.CENTER_HORIZONTAL
            it.layoutParams = LinearLayout.LayoutParams(-1, -2)
        }
        view.addView(left, LinearLayout.LayoutParams((190 * d).toInt(), -2))
        view.addView(gaugeBox, LinearLayout.LayoutParams((124 * d).toInt(), (124 * d).toInt()))
        // Dystans dalej w prawo: dodatkowy odstęp od prędkościomierza, wyrównany do prawej krawędzi panelu
        view.addView(right, LinearLayout.LayoutParams((190 * d).toInt(), -2).apply { leftMargin = (44 * d).toInt() })
        applyPalette(pal0)
    }

    private var pal = pal0

    private fun applyPalette(p: CarPalette) {
        pal = p
        view.background = carPanelBackground(density, 28f, p.card, p.outline, (1 * density).toInt().coerceAtLeast(1))
        gauge.pal = p
        listOf(etaLabel, distLabel, limitText, simLabel).forEach { it.setTextColor(p.sub) }
        listOf(etaClock, distValue).forEach { it.setTextColor(p.text) }
        etaDur.setTextColor(p.accent)   // ciemniejsza zieleń w jasnym panelu: dobrze widoczna
        etaClock.setTextColor(p.sub)    // godzina przyjazdu jest teraz drugorzędna: spokojniejszy kolor
    }

    fun update(state: NavSession.State, light: Boolean) {
        val p = state.progress
        val show = state.navigating && !state.arrived && p != null
        view.visibility = if (show) View.VISIBLE else View.GONE
        if (!show || p == null) return
        if (pal.light != light) applyPalette(CarPalette(light))

        // Przystanek pośredni (np. dodana stacja): czas i dystans DO NIEGO, jak na telefonie
        val stopDist = p.stopDistanceM
        val toStop = stopDist != null
        val timeMs = if (toStop) p.stopTimeMs else p.remainingTimeMs + state.trafficAheadDelayMs
        val distM = stopDist ?: p.remainingM
        etaClock.text = arrivalClock(timeMs)
        etaDur.text = formatDuration(timeMs)
        // Jak w Mapach Google: zielony bez utrudnień, czerwony z korkami (też w jasnym panelu)
        etaDur.setTextColor(if (state.trafficHindrance) Color.rgb(229, 72, 59) else if (light) Color.rgb(24, 128, 56) else Color.rgb(52, 199, 89))
        distLabel.text = if (toStop) "DO PUNKTU" else "DO CELU"
        distValue.text = formatDistanceShort(distM)
        simLabel.text = if (state.simulate) "TEST" else ""
        simLabel.visibility = if (state.simulate) View.VISIBLE else View.GONE

        val speed = state.speedKmh
        val limit = p.speedLimitKmh
        val over = limit != null && speed != null && speed > limit + 3
        speedText.text = speed?.toString() ?: "—"
        speedText.setTextColor(if (over) pal.danger else pal.text)
        limitText.text = if (limit != null) "LIMIT $limit" else "KM/H"
        gauge.speed = speed
        gauge.limit = limit
        gauge.invalidate()
    }
}

/** Karta serii zakrętów jak na telefonie: plan drogi, nazwa, odległość i zalecana prędkość. */
internal class CarCurveCard(ctx: Context, private val density: Float) {
    private val shapeView = ShapeView(ctx)
    private val label = TextView(ctx).apply { textSize = 15f; setTypeface(typeface, Typeface.BOLD); includeFontPadding = false }
    private val main = TextView(ctx).apply { textSize = 30f; setTypeface(typeface, Typeface.BOLD); includeFontPadding = false }
    private val where = TextView(ctx).apply { textSize = 20f; includeFontPadding = false }
    private val rec = TextView(ctx).apply {
        textSize = 28f; setTypeface(typeface, Typeface.BOLD); gravity = Gravity.CENTER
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
        val tone = if (s.verySharp) pal.danger else if (light) Color.rgb(168, 95, 0) else Color.rgb(255, 179, 0)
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
            setColor(if (over) pal.danger else Color.rgb(28, 29, 32))
            setStroke((3 * density).toInt(), tone)
        }
        view.background = carPanelBackground(density, 20f, pal.card, tone, (2 * density).toInt())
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
