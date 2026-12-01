package com.MapZ.app

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import androidx.core.content.res.ResourcesCompat

/**
 * Dymki z czasem przy wariantach trasy (jak w Mapach Google).
 * Każdy wariant dostaje dymek z czasem przejazdu i nazwą (Najszybsza / Kręta / Bardzo kręta),
 * ustawiony w miejscu, gdzie ten wariant najbardziej odbiega od pozostałych.
 */
object RouteBubbles {

    /**
     * Kolor wariantu trasy (cienka linia na mapie i kropka w dymku): Najszybsza = stalowa szarość, Kręta = pomarańcz,
     * Bardzo kręta = fiolet. Unikamy niebieskiego i limonki, bo tak rysowana jest wybrana trasa (gradient krętości).
     */
    fun variantHex(profile: String): String = when (profile) {
        "kreta" -> "#FF8A3D"
        "bardzo" -> "#B57BFF"
        else -> "#7F8C9E"
    }

    /**
     * Miejsce dymka dla każdego wariantu: punkt trasy najdalej od pozostałych wariantów, a przy tym
     * nie za blisko dymków już ustawionych (inaczej dymki Krętej i Bardzo krętej nachodzą na siebie).
     */
    fun labelPoints(routes: Map<String, RouteResult>): Map<String, GeoPoint> {
        val sampled = routes.mapValues { (_, r) -> sample(r.points, 300) }
        // Minimalny odstęp między dymkami: ok. 20% większego wymiaru obszaru wszystkich tras (dymek ma ok. 1/5 szerokości ekranu)
        val all = sampled.values.flatten()
        val minGap2 = if (all.isEmpty()) 0.0 else {
            val k = Math.cos(Math.toRadians(all.first().lat))
            val spanLat = all.maxOf { it.lat } - all.minOf { it.lat }
            val spanLon = (all.maxOf { it.lon } - all.minOf { it.lon }) * k
            val gap = 0.2 * maxOf(spanLat, spanLon)
            gap * gap
        }
        val out = mutableMapOf<String, GeoPoint>()
        for ((prof, r) in routes) {
            val pts = r.points
            if (pts.size < 2) continue
            val others = sampled.filterKeys { it != prof }.values.flatten()
            val placed = out.values
            var best = pts[pts.size / 2]
            var bestScore = -1.0
            var f = 0.15
            while (f <= 0.851) {
                val p = pts[((pts.size - 1) * f).toInt()]
                val away = if (others.isEmpty()) 0.0 else others.minOf { dist2(p, it) }
                // Odstęp od już ustawionych dymków: poniżej progu mocno obniża ocenę punktu
                val fromBubbles = if (placed.isEmpty()) Double.MAX_VALUE else placed.minOf { dist2(p, it) }
                val score = if (fromBubbles >= minGap2) away + 1.0 else fromBubbles / (minGap2 + 1e-18)
                if (score > bestScore) {
                    bestScore = score
                    best = p
                }
                f += 0.05
            }
            out[prof] = best
        }
        return out
    }

    /** Obrazek dymka: zaokrąglony prostokąt z „ogonkiem” wskazującym trasę. */
    fun bitmap(
        context: Context,
        time: String,
        label: String,
        selected: Boolean,
        classic: Boolean,
        dark: Boolean,
        density: Float,
        profile: String = ""
    ): Bitmap {
        val bg: Int
        val fg: Int
        val sub: Int
        val border: Int
        if (classic) {
            if (selected) {
                bg = if (dark) 0xFF14D4F0.toInt() else 0xFF3B2DE6.toInt()
                fg = if (dark) 0xFF06232A.toInt() else 0xFFFFFFFF.toInt()
                sub = if (dark) 0xFF0B5C70.toInt() else 0xFFD8D4FF.toInt()
                border = 0xFFFFFFFF.toInt()
            } else {
                bg = if (dark) 0xFF2A2D33.toInt() else 0xFFFFFFFF.toInt()
                fg = if (dark) 0xFFFFFFFF.toInt() else 0xFF1C1F24.toInt()
                sub = if (dark) 0xFFB0B4BA.toInt() else 0xFF5F6368.toInt()
                border = if (dark) 0xFF4A4E55.toInt() else 0xFFBDC1C6.toInt()
            }
        } else {
            if (selected) {
                bg = if (CockpitMode.amber) 0xFFF6B53C.toInt() else 0xFFA8DD24.toInt()      // limonka MapZ Cockpit / bursztyn
                fg = 0xFF141A06.toInt()
                sub = 0xFF3A4A10.toInt()
                border = 0xFF141A06.toInt()
            } else {
                bg = 0xF21C1F24.toInt()      // grafit
                fg = 0xFFFFFFFF.toInt()
                sub = 0xFFA9AEB5.toInt()
                border = 0xFF3A3F46.toInt()
            }
        }

        val timeFont = font(context, R.font.barlow_condensed_bold, Typeface.DEFAULT_BOLD)
        val labelFont = font(context, R.font.inter_medium, Typeface.DEFAULT)

        val timePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = fg
            textSize = 17f * density
            typeface = timeFont
        }
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = sub
            textSize = 10.5f * density
            typeface = labelFont
        }

        val padH = 10f * density
        val padV = 6f * density
        val gap = 1f * density
        val tail = 7f * density
        val stroke = 1.5f * density
        val radius = 10f * density

        val timeW = timePaint.measureText(time)
        val labelW = labelPaint.measureText(label)
        val timeH = timePaint.fontMetrics.let { it.descent - it.ascent }
        val labelH = labelPaint.fontMetrics.let { it.descent - it.ascent }

        // Kolorowa kropka przy nazwie wariantu: ten sam kolor co cienka linia wariantu na mapie (variantHex),
        // dzięki temu od razu widać, do której linii należy dymek
        val dotColor = when (profile) {
            "auto", "kreta", "bardzo" -> android.graphics.Color.parseColor(variantHex(profile))
            else -> 0
        }
        val dotR = if (dotColor != 0) 3.4f * density else 0f
        val labelExtra = if (dotColor != 0) 2 * dotR + 4f * density else 0f
        val boxW = maxOf(timeW, labelW + labelExtra) + 2 * padH
        val boxH = timeH + gap + labelH + 2 * padV
        // Zapas na cień (wybrany dymek ma większą poświatę); na dole tylko mały zapas, żeby ogonek zostawał przy trasie
        val m = (if (selected) 9f else 6f) * density
        val mb = 2f * density
        val w = (boxW + 2 * stroke + 2 * m).toInt() + 1
        val h = (boxH + tail + 2 * stroke + m + mb).toInt() + 1

        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)

        // Kształt: prostokąt + ogonek na dole pośrodku
        val box = RectF(m + stroke, m + stroke, m + stroke + boxW, m + stroke + boxH)
        val shape = Path().apply {
            addPath(boxPath(box, radius))
            val cx = w / 2f
            moveTo(cx - tail, box.bottom - 1f)
            lineTo(cx, box.bottom + tail)
            lineTo(cx + tail, box.bottom - 1f)
            close()
        }
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = bg
            style = Paint.Style.FILL
        }
        val line = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = border
            style = Paint.Style.STROKE
            strokeWidth = stroke
            // Cień pod dymkiem; wybrany dymek Cockpit świeci limonką
            if (selected && !classic) setShadowLayer(8f * density, 0f, 0f, (if (CockpitMode.amber) 0xCCF6B53C.toInt() else 0xCCA8DD24.toInt()))
            else setShadowLayer(5f * density, 0f, 1.5f * density, 0x66000000)
        }
        c.drawPath(shape, line)
        c.drawPath(shape, fill)
        // Delikatny jasny odblask od góry (głębia)
        val gloss = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, box.top, 0f, box.bottom, 0x38FFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP)
        }
        c.drawPath(boxPath(box, radius), gloss)

        // Tekst: czas (duży) i nazwa wariantu (mała), wyśrodkowane
        val cx = w / 2f
        var y = box.top + padV - timePaint.fontMetrics.ascent
        c.drawText(time, cx - timeW / 2f, y, timePaint)
        y += timePaint.fontMetrics.descent + gap - labelPaint.fontMetrics.ascent
        val gx = cx - (labelW + labelExtra) / 2f
        if (dotColor != 0) {
            val dy = y + (labelPaint.fontMetrics.ascent + labelPaint.fontMetrics.descent) / 2f
            val dotFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = dotColor; style = Paint.Style.FILL }
            val dotLine = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = border; style = Paint.Style.STROKE; strokeWidth = density }
            c.drawCircle(gx + dotR, dy, dotR, dotFill)
            c.drawCircle(gx + dotR, dy, dotR, dotLine)
        }
        c.drawText(label, gx + labelExtra, y, labelPaint)
        return bmp
    }

    /** Korpus dymka: zaokrąglony (Klasyczny) albo ze ściętym prawym górnym i lewym dolnym narożnikiem (Bursztyn) */
    private fun boxPath(box: RectF, radius: Float): Path = Path().apply {
        if (CockpitMode.amber) {
            val k = radius * 0.9f
            moveTo(box.left, box.top)
            lineTo(box.right - k, box.top)
            lineTo(box.right, box.top + k)
            lineTo(box.right, box.bottom)
            lineTo(box.left + k, box.bottom)
            lineTo(box.left, box.bottom - k)
            close()
        } else addRoundRect(box, radius, radius, Path.Direction.CW)
    }

    private fun font(context: Context, id: Int, fallback: Typeface): Typeface =
        try {
            ResourcesCompat.getFont(context, id) ?: fallback
        } catch (e: Exception) {
            fallback
        }

    private fun sample(points: List<GeoPoint>, max: Int): List<GeoPoint> {
        if (points.size <= max) return points
        val step = points.size.toDouble() / max
        return List(max) { i -> points[(i * step).toInt()] }
    }

    /** Kwadrat odległości (wystarczy do porównań, bez liczenia pierwiastka). */
    private fun dist2(a: GeoPoint, b: GeoPoint): Double {
        val k = Math.cos(Math.toRadians(a.lat))
        val dx = (a.lon - b.lon) * k
        val dy = a.lat - b.lat
        return dx * dx + dy * dy
    }
}