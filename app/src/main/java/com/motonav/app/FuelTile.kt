package com.motonav.app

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
 * Kafelek stacji paliw na mapie: grafitowa pigułka z zieloną odznaką (dystrybutor) i nazwą stacji,
 * z ogonkiem wskazującym miejsce stacji. Styl jak dymki wariantów tras (RouteBubbles).
 */
object FuelTile {

    private const val MAX_CHARS = 22

    fun bitmap(context: Context, name: String, density: Float): Bitmap {
        val label = shorten(name.ifBlank { "Stacja paliw" })
        val font = try {
            ResourcesCompat.getFont(context, R.font.inter_medium) ?: Typeface.DEFAULT_BOLD
        } catch (e: Exception) {
            Typeface.DEFAULT_BOLD
        }
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFFFFFFF.toInt()
            textSize = 13f * density
            typeface = font
        }
        val padH = 7f * density
        val padV = 5f * density
        val badgeD = 24f * density
        val gap = 7f * density
        val tail = 6f * density
        val stroke = 1.5f * density
        val radius = 14f * density
        val m = 6f * density
        val mb = 2f * density

        val textW = textPaint.measureText(label)
        val textH = textPaint.fontMetrics.let { it.descent - it.ascent }
        val boxW = padH + badgeD + gap + textW + padH + 2f * density
        val boxH = maxOf(badgeD, textH) + 2 * padV
        val w = (boxW + 2 * stroke + 2 * m).toInt() + 1
        val h = (boxH + tail + 2 * stroke + m + mb).toInt() + 1

        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)

        val box = RectF(m + stroke, m + stroke, m + stroke + boxW, m + stroke + boxH)
        val shape = Path().apply {
            addRoundRect(box, radius, radius, Path.Direction.CW)
            val cx = w / 2f
            moveTo(cx - tail, box.bottom - 1f)
            lineTo(cx, box.bottom + tail)
            lineTo(cx + tail, box.bottom - 1f)
            close()
        }
        val line = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF1F8A4C.toInt()
            style = Paint.Style.STROKE
            strokeWidth = stroke
            setShadowLayer(5f * density, 0f, 1.5f * density, 0x66000000)
        }
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xF21C1F24.toInt()
            style = Paint.Style.FILL
        }
        c.drawPath(shape, line)
        c.drawPath(shape, fill)
        val gloss = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, box.top, 0f, box.bottom, 0x30FFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP)
        }
        c.drawRoundRect(box, radius, radius, gloss)

        // Zielona odznaka z dystrybutorem paliwa (rysowanym, bez emoji)
        val cy = box.centerY()
        val bx = box.left + padH + badgeD / 2f
        val green = 0xFF1F8A4C.toInt()
        val badge = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = green; style = Paint.Style.FILL }
        c.drawCircle(bx, cy, badgeD / 2f, badge)
        val u = badgeD / 24f
        val white = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFFFFF.toInt(); style = Paint.Style.FILL }
        c.drawRoundRect(RectF(bx - 4.5f * u, cy - 6.5f * u, bx + 2.5f * u, cy + 6f * u), 1.2f * u, 1.2f * u, white)
        c.drawRect(RectF(bx - 5.5f * u, cy + 6f * u, bx + 3.5f * u, cy + 7.5f * u), white)
        c.drawRect(RectF(bx - 3f * u, cy - 5f * u, bx + 1f * u, cy - 1.5f * u), badge)
        val hose = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFFFFFFF.toInt(); style = Paint.Style.STROKE
            strokeWidth = 1.4f * u; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND
        }
        val hosePath = Path().apply {
            moveTo(bx + 2.5f * u, cy - 3f * u)
            lineTo(bx + 5.5f * u, cy - 3f * u)
            lineTo(bx + 5.5f * u, cy + 3.5f * u)
        }
        c.drawPath(hosePath, hose)

        // Nazwa stacji
        val ty = cy - (textPaint.fontMetrics.ascent + textPaint.fontMetrics.descent) / 2f
        c.drawText(label, box.left + padH + badgeD + gap, ty, textPaint)
        return bmp
    }

    private fun shorten(s: String): String {
        val t = s.trim()
        return if (t.length <= MAX_CHARS) t else t.take(MAX_CHARS - 1).trimEnd() + "…"
    }
}