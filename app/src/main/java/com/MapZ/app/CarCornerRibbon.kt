package com.MapZ.app

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import kotlin.math.cos
import kotlin.math.sin

/**
 * Wstęga zakrętów na ekranie auta („Pilot”): pionowa kolumna przy prawej krawędzi z kolejnymi zakrętami trasy.
 * Najbliższy jest na dole (nad pojazdem) i trochę większy, dalsze wyżej. Zakręt to łuk w stronę skrętu (grubszy i
 * ostrzejszy przy większej klasie), duża cyfra 2–6 i odległość. Czerwień tylko dla klas 5–6; ostrość mówi też kształt
 * łuku i cyfra, nie sam kolor. Zalecanej prędkości tu nie ma (zostaje w [CarCurveCard]).
 */
internal class CarCornerRibbon(private val ctx: Context, private val density: Float) {
    val view = LinearLayout(ctx)
    private val slots = List(CornerAhead.MAX_SHOWN) { CornerSlot(ctx, density) }   // [0] = najdalszy, ostatni = najbliższy
    private var shownKeys: List<Long> = emptyList()
    /** Wywoływane, gdy zmienia się rozmiar lub widoczność (kolizje kamer fotoradarów liczą się z geometrii widoku). */
    var onLayoutChanged: () -> Unit = {}
    private var scale = 1f

    init {
        view.orientation = LinearLayout.VERTICAL
        view.gravity = Gravity.END
        view.visibility = View.GONE
        for (s in slots) view.addView(s, LinearLayout.LayoutParams(-2, -2).apply { topMargin = (CarDims.RIBBON_GAP_DP * density).toInt() })
        applySizes()
    }

    /** Wysokość, jaką wstęga może zająć (px): przy niskim ekranie slot się zmniejsza, żeby cztery się zmieściły. */
    fun fitHeight(availablePx: Int) {
        val need = (CarDims.RIBBON_NEAR_H_DP + 3 * CarDims.RIBBON_H_DP + 4 * CarDims.RIBBON_GAP_DP) * density
        val sc = if (availablePx > 0) (availablePx / need).coerceIn(0.6f, 1f) else 1f
        if (sc != scale) {
            scale = sc
            applySizes()
        }
    }

    private fun applySizes() {
        slots.forEachIndexed { i, s ->
            val near = i == slots.lastIndex
            val lp = s.layoutParams as LinearLayout.LayoutParams
            lp.width = ((if (near) CarDims.RIBBON_NEAR_W_DP else CarDims.RIBBON_W_DP) * density * scale).toInt()
            lp.height = ((if (near) CarDims.RIBBON_NEAR_H_DP else CarDims.RIBBON_H_DP) * density * scale).toInt()
            lp.topMargin = (CarDims.RIBBON_GAP_DP * density * scale).toInt()
            s.layoutParams = lp
        }
    }

    fun update(state: NavSession.State, light: Boolean) {
        val along = state.progress?.alongM
        val list = if (state.navigating && !state.arrived && along != null) CornerAhead.upcoming(state.corners, along) else emptyList()
        val visible = list.isNotEmpty()
        val wasVisible = view.visibility == View.VISIBLE
        view.visibility = if (visible) View.VISIBLE else View.GONE
        if (visible != wasVisible) onLayoutChanged()
        if (!visible || along == null) { shownKeys = emptyList(); return }
        val pal = CarPalette(light)
        val keys = list.map { it.key }
        val changed = keys != shownKeys
        // Najbliższy zakręt zawsze w ostatnim slocie, puste sloty (gdy zakrętów mniej niż 4) znikają od góry
        val offset = slots.size - list.size
        val prevOffset = slots.size - shownKeys.size
        slots.forEachIndexed { i, slot ->
            // list jest w kolejności jazdy (najbliższy pierwszy), a slot 0 jest na górze: układ odwrócony
            val c = list.getOrNull(list.size - 1 - (i - offset)).takeIf { i >= offset }
            if (c == null) {
                if (slot.visibility != View.GONE) { slot.visibility = View.GONE; onLayoutChanged() }
                return@forEachIndexed
            }
            if (slot.visibility != View.VISIBLE) { slot.visibility = View.VISIBLE; onLayoutChanged() }
            // Zakręt, który już był na liście w innym slocie, przesuwa się płynnie ze starego miejsca (bez migania)
            val prevIdx = shownKeys.indexOf(c.key).let { if (it < 0) -1 else prevOffset + (shownKeys.size - 1 - it) }
            val newIdx = i
            val keep = changed && prevIdx >= 0 && prevIdx != newIdx
            slot.bind(c, (c.startM - along).coerceAtLeast(0.0), pal, near = i == slots.lastIndex)
            if (keep) slot.slideFrom((prevIdx - newIdx) * (CarDims.RIBBON_H_DP + CarDims.RIBBON_GAP_DP) * density * scale)
            else if (changed && prevIdx < 0 && shownKeys.isNotEmpty()) slot.fadeIn()
        }
        shownKeys = keys
    }

    fun release() {
        for (s in slots) s.animate().cancel()
    }
}

/** Jeden zakręt na wstędze: panel z łukiem, cyfrą ostrości i odległością. */
private class CornerSlot(ctx: Context, private val d: Float) : View(ctx) {
    private var corner: Corner? = null
    private var distanceM = 0.0
    private var tone = 0
    private var textColor = 0
    private var subColor = 0
    private var near = false
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND
    }
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val digit = Paint(Paint.ANTI_ALIAS_FLAG).apply { typeface = carFont(ctx, true, 800); textAlign = Paint.Align.CENTER }
    private val dist = Paint(Paint.ANTI_ALIAS_FLAG).apply { typeface = carFont(ctx, false, 700); textAlign = Paint.Align.CENTER }
    private val path = Path()

    fun bind(c: Corner, distM: Double, pal: CarPalette, near: Boolean) {
        val dangerous = c.severity >= 5
        tone = if (dangerous) pal.danger else pal.accent
        textColor = pal.text
        subColor = pal.sub
        this.near = near
        corner = c
        distanceM = distM
        background = carPanelBackground(d, 14f, pal.card, if (dangerous) pal.danger else pal.outline, (if (dangerous) 3 else 2) * d.toInt().coerceAtLeast(1))
        contentDescription = "${if (c.left) "Lewy" else "Prawy"} zakręt, ostrość ${c.severity}, za ${distText(distM)}"
        invalidate()
    }

    fun slideFrom(dyPx: Float) {
        animate().cancel()
        translationY = dyPx
        animate().translationY(0f).setDuration(220).start()
    }

    fun fadeIn() {
        animate().cancel()
        alpha = 0f
        animate().alpha(1f).setDuration(220).start()
    }

    override fun onDraw(canvas: Canvas) {
        val c = corner ?: return
        val w = width.toFloat(); val h = height.toFloat()
        val s = if (near) 1f else 0.9f
        // Łuk po lewej stronie slotu, cyfra po prawej, odległość u dołu
        val iconW = w * 0.46f
        val iconH = h * 0.62f
        val x0 = w * 0.06f
        val y0 = h * 0.08f
        val sign = if (c.left) -1f else 1f
        val theta = Math.toRadians(when (c.severity) { 2 -> 40.0; 3 -> 62.0; 4 -> 88.0; 5 -> 112.0; else -> 135.0 })
        val r = iconH * 0.32f
        val l1 = iconH * 0.34f
        val sw = (2.2f + 0.95f * c.severity) * d * s
        stroke.color = tone; stroke.strokeWidth = sw
        // Środek ikony: łuk wyśrodkowany w poziomie według rozpiętości skrętu
        val spanX = (r * (1 - cos(theta))).toFloat()
        val startX = x0 + iconW / 2f - sign * spanX / 2f
        val startY = y0 + iconH
        path.rewind()
        path.moveTo(startX, startY)
        path.lineTo(startX, startY - l1)
        val steps = 14
        for (i in 1..steps) {
            val t = theta * i / steps
            path.lineTo(startX + sign * (r * (1 - cos(t))).toFloat(), startY - l1 - (r * sin(t)).toFloat())
        }
        canvas.drawPath(path, stroke)
        // Grot na końcu łuku, w kierunku jazdy po zakręcie
        val ex = startX + sign * spanX
        val ey = startY - l1 - (r * sin(theta)).toFloat()
        val hx = sign * sin(theta).toFloat(); val hy = -cos(theta).toFloat()
        val ah = sw * 1.5f
        fill.color = tone
        path.rewind()
        path.moveTo(ex + hx * ah * 1.3f, ey + hy * ah * 1.3f)
        path.lineTo(ex - hy * ah + hx * 0.1f, ey + hx * ah + hy * 0.1f)
        path.lineTo(ex + hy * ah + hx * 0.1f, ey - hx * ah + hy * 0.1f)
        path.close()
        canvas.drawPath(path, fill)
        // Cyfra ostrości
        digit.color = tone
        digit.textSize = h * (if (near) 0.52f else 0.48f)
        canvas.drawText(c.severity.toString(), w * 0.74f, y0 + iconH * 0.86f, digit)
        // Odległość
        dist.color = textColor
        dist.textSize = h * (if (near) 0.27f else 0.25f)
        canvas.drawText(distText(distanceM), w / 2f, h - h * 0.08f, dist)
    }

    private fun distText(m: Double): String = formatDistanceShort(m)
}
