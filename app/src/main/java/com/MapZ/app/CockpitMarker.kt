package com.MapZ.app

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

    private val LIME: Int get() = if (CockpitMode.amber) 0xFFF6B53C.toInt() else 0xFFA8DD24.toInt()
    /** Kolor akcentu z przezroczystością [alpha] (0-255) */
    private fun lime(alpha: Int): Int = (alpha shl 24) or (LIME and 0xFFFFFF)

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
            color = lime(0x55)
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
            shader = LinearGradient(wlX, wingY, tipX, tipY, (if (CockpitMode.amber) 0xFFB87A10.toInt() else 0xFF7FAA14.toInt()), LIME, Shader.TileMode.CLAMP)
        })
        c.drawPath(right, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(wrX, wingY, tipX, tipY, (if (CockpitMode.amber) 0xFFFFC85A.toInt() else 0xFFB9EA40.toInt()), (if (CockpitMode.amber) 0xFFFFE6B0.toInt() else 0xFFE2FA8A.toInt()), Shader.TileMode.CLAMP)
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

    /**
     * Pinezka punktu trasy w stylu Cockpit (czubek na dole, białe obramowanie, cień pod czubkiem).
     * [dest] = cel: limonkowa z szachownicą mety; inaczej punkt pośredni: grafitowa z limonkowym pierścieniem.
     * Szerokość [sizePx], wysokość ok. 1,32 × szerokości; kotwica obrazu to dół (czubek).
     */
    fun pin(sizePx: Int, dest: Boolean): Bitmap {
        val h = (sizePx * 1.32f).toInt()
        val bmp = Bitmap.createBitmap(sizePx, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.scale(sizePx / 100f, sizePx / 100f)
        val cx = 50f; val cy = 46f; val r = 34f; val tipY = 122f

        fun drop(radius: Float, tip: Float): Path {
            val d = tip - cy
            val a = Math.acos((radius / d).toDouble())
            val sx = (radius * Math.sin(a)).toFloat()
            val sy = (radius * Math.cos(a)).toFloat()
            return Path().apply {
                moveTo(cx - sx, cy + sy); lineTo(cx, tip); lineTo(cx + sx, cy + sy); close()
                addCircle(cx, cy, radius, Path.Direction.CW)
            }
        }

        // Cień pod czubkiem
        c.drawOval(RectF(cx - 17f, tipY - 4f, cx + 17f, tipY + 6f), Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xA0000000.toInt()
            maskFilter = BlurMaskFilter(4f, BlurMaskFilter.Blur.NORMAL)
        })
        c.drawPath(drop(r + 5f, tipY + 4f), Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFFFFF.toInt() })
        c.drawPath(drop(r, tipY), Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (dest) LIME else 0xFF1C1F24.toInt()
        })

        if (dest) {
            // Szachownica mety 4 × 4 pośrodku główki
            val n = 4
            val cell = 8f
            val x0 = cx - n * cell / 2f
            val y0 = cy - n * cell / 2f
            val dark = Paint().apply { color = 0xFF141A06.toInt() }
            val light = Paint().apply { color = 0xFFFFFFFF.toInt() }
            for (i in 0 until n) for (j in 0 until n) {
                c.drawRect(x0 + i * cell, y0 + j * cell, x0 + (i + 1) * cell, y0 + (j + 1) * cell,
                    if ((i + j) % 2 == 0) dark else light)
            }
        } else {
            c.drawCircle(cx, cy, 14f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = LIME; style = Paint.Style.STROKE; strokeWidth = 7f
            })
            c.drawCircle(cx, cy, 5f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFFFFF.toInt() })
        }
        return bmp
    }

    /**
     * Okrągły znacznik zapisanego miejsca na mapie: grafitowa tarcza z białą obwódką i limonkową ikoną
     * ([work] = teczka dla pracy, inaczej domek). Kwadrat [sizePx] × [sizePx], kotwica pośrodku.
     */
    fun badge(sizePx: Int, work: Boolean): Bitmap {
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.scale(sizePx / 100f, sizePx / 100f)
        c.drawCircle(50f, 54f, 43f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xA0000000.toInt()
            maskFilter = BlurMaskFilter(5f, BlurMaskFilter.Blur.NORMAL)
        })
        c.drawCircle(50f, 50f, 44f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFFFFF.toInt() })
        c.drawCircle(50f, 50f, 39f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(50f, 38f, 52f, 0xFF2E343D.toInt(), 0xFF14171C.toInt(), Shader.TileMode.CLAMP)
        })
        val line = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = LIME
            style = Paint.Style.STROKE
            strokeWidth = 5.5f
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        val g = Path()
        if (work) {
            g.addRoundRect(RectF(27f, 40f, 73f, 70f), 6f, 6f, Path.Direction.CW)
            g.moveTo(40f, 40f); g.lineTo(40f, 32f); g.lineTo(60f, 32f); g.lineTo(60f, 40f)
            g.moveTo(27f, 55f); g.lineTo(73f, 55f)
        } else {
            g.moveTo(25f, 51f); g.lineTo(50f, 29f); g.lineTo(75f, 51f)
            g.moveTo(32f, 46f); g.lineTo(32f, 70f); g.lineTo(68f, 70f); g.lineTo(68f, 46f)
            g.moveTo(44f, 70f); g.lineTo(44f, 56f); g.lineTo(56f, 56f); g.lineTo(56f, 70f)
        }
        c.drawPath(g, line)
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
                intArrayOf(lime(0x99), lime(0x44), lime(0x00)),
                floatArrayOf(0.12f, 0.55f, 1f), Shader.TileMode.CLAMP
            )
        }
        c.drawPath(wedge, paint)
        return bmp
    }
}