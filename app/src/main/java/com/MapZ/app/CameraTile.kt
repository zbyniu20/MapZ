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
import org.maplibre.android.maps.Style

/**
 * Plakietka fotoradaru na mapie: grafitowa pigułka z czerwoną odznaką (aparat) i opisem („Fotoradar 70”,
 * „Odcinek 70”, „Koniec odcinka”), z ogonkiem wskazującym miejsce. Ten sam styl co kafelki stacji (FuelTile).
 */
object CameraTile {

    private val red = 0xFFC62828.toInt()

    fun label(cam: SpeedCamera): String = when (cam.kind) {
        CameraKind.FIXED -> cam.maxSpeed?.let { "Fotoradar $it" } ?: "Fotoradar"
        CameraKind.SECTION_START -> cam.maxSpeed?.let { "Odcinek $it" } ?: "Odcinkowy pomiar"
        CameraKind.SECTION_END -> "Koniec odcinka"
    }

    fun imageName(cam: SpeedCamera) = "cam-tile-${label(cam)}"

    /** Dodaje obraz plakietki do stylu, jeśli go jeszcze nie ma, i zwraca jego nazwę. */
    fun ensure(style: Style, context: Context, cam: SpeedCamera, density: Float): String {
        val name = imageName(cam)
        if (style.getImage(name) == null) style.addImage(name, bitmap(context, label(cam), density))
        return name
    }

    fun badgeName(cam: SpeedCamera) = "cam-badge-${cam.kind}-${cam.maxSpeed}"

    /** Dodaje do stylu wąską odznakę (bez opisu), używaną gdy pełna plakietka nie mieści się na ekranie. */
    fun ensureBadge(style: Style, cam: SpeedCamera, density: Float): String {
        val name = badgeName(cam)
        if (style.getImage(name) == null) style.addImage(name, badgeBitmap(cam, density))
        return name
    }

    /**
     * Wąska odznaka fotoradaru: czerwone kółko z aparatem i, jeśli znany, limit w białej pigułce pod spodem.
     * Mieści się obok kart na ekranie samochodu, więc ostrzeżenie widać z większej odległości niż pełną plakietkę.
     */
    fun badgeBitmap(cam: SpeedCamera, density: Float): Bitmap {
        val d = 54f * density
        val m = 5f * density
        val chipH = if (cam.maxSpeed != null && cam.kind != CameraKind.SECTION_END) 22f * density else 0f
        val w = (d + 2 * m).toInt() + 1
        val h = (d + chipH + 2 * m + 5f * density).toInt() + 1
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val cx = w / 2f
        val cy = m + d / 2f
        val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFFFFFFF.toInt(); style = Paint.Style.FILL
            setShadowLayer(5f * density, 0f, 1.5f * density, 0x66000000)
        }
        c.drawCircle(cx, cy, d / 2f, ring)
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = red; style = Paint.Style.FILL }
        c.drawCircle(cx, cy, d / 2f - 4f * density, fill)
        val u = d / 24f * 0.78f
        val white = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFFFFF.toInt(); style = Paint.Style.FILL }
        c.drawRoundRect(RectF(cx - 7f * u, cy - 4f * u, cx + 7f * u, cy + 5.5f * u), 2f * u, 2f * u, white)
        c.drawRoundRect(RectF(cx - 3.5f * u, cy - 6.5f * u, cx + 0.5f * u, cy - 3.5f * u), 1f * u, 1f * u, white)
        c.drawCircle(cx, cy + 0.8f * u, 3.4f * u, fill)
        c.drawCircle(cx, cy + 0.8f * u, 1.7f * u, white)
        if (chipH > 0f) {
            val txt = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF1C1F24.toInt(); textSize = 17f * density; typeface = Typeface.DEFAULT_BOLD; textAlign = Paint.Align.CENTER
            }
            val label = cam.maxSpeed.toString()
            val cw = txt.measureText(label) + 16f * density
            val top = cy + d / 2f - 4f * density
            val chip = RectF(cx - cw / 2f, top, cx + cw / 2f, top + chipH)
            val chipBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFFFFFFF.toInt(); style = Paint.Style.FILL
                setShadowLayer(4f * density, 0f, 1f * density, 0x55000000)
            }
            c.drawRoundRect(chip, chipH / 2f, chipH / 2f, chipBg)
            c.drawText(label, chip.centerX(), chip.centerY() - (txt.fontMetrics.ascent + txt.fontMetrics.descent) / 2f, txt)
        }
        return bmp
    }

    fun bitmap(context: Context, label: String, density: Float): Bitmap {
        val font = try {
            ResourcesCompat.getFont(context, R.font.inter_medium) ?: Typeface.DEFAULT_BOLD
        } catch (e: Exception) {
            Typeface.DEFAULT_BOLD
        }
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFFFFFFF.toInt()
            textSize = 18f * density
            typeface = Typeface.create(font, Typeface.BOLD)
        }
        // Większa niż plakietka stacji: fotoradar ma być widoczny z daleka
        val padH = 9f * density
        val padV = 7f * density
        val badgeD = 36f * density
        val gap = 9f * density
        val tail = 8f * density
        val stroke = 3f * density
        val radius = 20f * density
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
            color = red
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

        // Czerwona odznaka z aparatem (rysowanym, bez emoji): korpus, soczewka i wizjer
        val cy = box.centerY()
        val bx = box.left + padH + badgeD / 2f
        val badge = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = red; style = Paint.Style.FILL }
        c.drawCircle(bx, cy, badgeD / 2f, badge)
        val u = badgeD / 24f
        val white = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFFFFF.toInt(); style = Paint.Style.FILL }
        c.drawRoundRect(RectF(bx - 7f * u, cy - 4f * u, bx + 7f * u, cy + 5.5f * u), 2f * u, 2f * u, white)
        c.drawRoundRect(RectF(bx - 3.5f * u, cy - 6.5f * u, bx + 0.5f * u, cy - 3.5f * u), 1f * u, 1f * u, white)
        c.drawCircle(bx, cy + 0.8f * u, 3.4f * u, badge)
        c.drawCircle(bx, cy + 0.8f * u, 1.7f * u, white)

        val ty = cy - (textPaint.fontMetrics.ascent + textPaint.fontMetrics.descent) / 2f
        c.drawText(label, box.left + padH + badgeD + gap, ty, textPaint)
        return bmp
    }
}
