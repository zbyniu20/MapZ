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

        val cx = 64f; val cy = 64f
        val rOuter = 52f   // biała obwódka
        val rInner = 46f   // ciemna tarcza

        // Miękki cień pod tarczą
        val shadow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xB0000000.toInt()
            maskFilter = BlurMaskFilter(7f, BlurMaskFilter.Blur.NORMAL)
        }
        c.drawCircle(cx, cy + 4f, rOuter, shadow)
        // Biała obwódka
        c.drawCircle(cx, cy, rOuter, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFFFFF.toInt() })
        // Ciemna tarcza z lekkim rozjaśnieniem u góry (głębia)
        c.drawCircle(cx, cy, rInner, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(cx, cy - 14f, rInner * 1.25f,
                0xFF2E343D.toInt(), 0xFF14171C.toInt(), Shader.TileMode.CLAMP)
        })
        // Cienki limonkowy pierścień przy krawędzi tarczy
        c.drawCircle(cx, cy, rInner - 3f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x55A8DD24
            style = Paint.Style.STROKE
            strokeWidth = 2f
        })

        // Strzałka kierunku jazdy wewnątrz tarczy, z fasetami (lewa ciemniejsza, prawa jaśniejsza)
        val tipX = 64f; val tipY = 22f
        val wlX = 38f; val wrX = 90f; val wingY = 90f
        val notchY = 74f
        val arrow = Path().apply {
            moveTo(tipX, tipY); lineTo(wrX, wingY); lineTo(tipX, notchY); lineTo(wlX, wingY); close()
        }
        val left = Path().apply { moveTo(tipX, tipY); lineTo(tipX, notchY); lineTo(wlX, wingY); close() }
        val right = Path().apply { moveTo(tipX, tipY); lineTo(wrX, wingY); lineTo(tipX, notchY); close() }
        c.drawPath(left, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(wlX, wingY, tipX, tipY, 0xFF7FAA14.toInt(), 0xFFA8DD24.toInt(), Shader.TileMode.CLAMP)
        })
        c.drawPath(right, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(wrX, wingY, tipX, tipY, 0xFFB9EA40.toInt(), 0xFFE2FA8A.toInt(), Shader.TileMode.CLAMP)
        })
        // Jasny kontur strzałki dla ostrości
        c.drawPath(arrow, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x66FFFFFF
            style = Paint.Style.STROKE
            strokeWidth = 1.6f
            strokeJoin = Paint.Join.ROUND
        })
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