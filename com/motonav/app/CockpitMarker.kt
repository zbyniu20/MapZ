package com.motonav.app

import android.graphics.Bitmap
import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader

/**
 * Obrazy znacznika pojazdu w wyglądzie Cockpit (rysowane raz przy starcie stylu mapy):
 *  - [puck]: strzałka z fasetami (lewa ciemniejsza, prawa jaśniejsza), białą obwódką, ciemnym konturem i cieniem,
 *  - [beam]: stożek światła przed pojazdem (kierunek jazdy), półprzezroczysty, gaśnie z odległością.
 * Oba obrazy są skierowane „w górę” (północ = 0°); obraca je warstwa mapy na podstawie kierunku jazdy.
 */
object CockpitMarker {

    private const val LIME = 0xFFA8DD24.toInt()

    /** Strzałka pojazdu. Siatka 128 × 128, skalowana do [sizePx]. */
    fun puck(sizePx: Int): Bitmap {
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.scale(sizePx / 128f, sizePx / 128f)

        val tipX = 64f; val tipY = 6f
        val wlX = 22f; val wrX = 106f; val wingY = 112f
        val notchY = 86f

        val outline = Path().apply {
            moveTo(tipX, tipY); lineTo(wrX, wingY); lineTo(tipX, notchY); lineTo(wlX, wingY); close()
        }
        // Cień pod strzałką
        val shadow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x99000000.toInt()
            maskFilter = BlurMaskFilter(6f, BlurMaskFilter.Blur.NORMAL)
        }
        c.save()
        c.translate(0f, 5f)
        c.drawPath(outline, shadow)
        c.restore()
        // Ciemny kontur i biała obwódka
        val dark = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF0B0D10.toInt()
            style = Paint.Style.STROKE
            strokeWidth = 15f
            strokeJoin = Paint.Join.ROUND
        }
        c.drawPath(outline, dark)
        val rim = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFFFFFFF.toInt()
            style = Paint.Style.STROKE
            strokeWidth = 9f
            strokeJoin = Paint.Join.ROUND
        }
        c.drawPath(outline, rim)
        // Fasety: lewa ciemniejsza, prawa jaśniejsza (efekt bryły)
        val left = Path().apply { moveTo(tipX, tipY); lineTo(tipX, notchY); lineTo(wlX, wingY); close() }
        val right = Path().apply { moveTo(tipX, tipY); lineTo(wrX, wingY); lineTo(tipX, notchY); close() }
        val leftPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            shader = LinearGradient(wlX, wingY, tipX, tipY, 0xFF6F9C10.toInt(), 0xFFA8DD24.toInt(), Shader.TileMode.CLAMP)
        }
        val rightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            shader = LinearGradient(wrX, wingY, tipX, tipY, 0xFFB9EA40.toInt(), 0xFFE2FA8A.toInt(), Shader.TileMode.CLAMP)
        }
        c.drawPath(left, leftPaint)
        c.drawPath(right, rightPaint)
        // Grań pośrodku
        val ridge = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x70FFFFFF
            style = Paint.Style.STROKE
            strokeWidth = 2.5f
            strokeCap = Paint.Cap.ROUND
        }
        c.drawLine(tipX, tipY + 6f, tipX, notchY - 2f, ridge)
        return bmp
    }

    /** Stożek światła przed pojazdem (kąt ok. 68°), w limonkowym kolorze, gasnący z odległością. Siatka [sizePx] × [sizePx]. */
    fun beam(sizePx: Int): Bitmap {
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val cx = sizePx / 2f
        val cy = sizePx / 2f
        val r = sizePx * 0.47f
        val wedge = Path().apply {
            moveTo(cx, cy)
            arcTo(RectF(cx - r, cy - r, cx + r, cy + r), -90f - 34f, 68f)
            close()
        }
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                cx, cy, r,
                intArrayOf(0x99A8DD24.toInt(), 0x44A8DD24, 0x00A8DD24),
                floatArrayOf(0.12f, 0.55f, 1f), Shader.TileMode.CLAMP
            )
        }
        c.drawPath(wedge, paint)
        return bmp
    }
}