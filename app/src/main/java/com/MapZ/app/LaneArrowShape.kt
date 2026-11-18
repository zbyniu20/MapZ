package com.MapZ.app

import android.graphics.Path

/**
 * Kształty strzałek pasów ruchu, wspólne dla telefonu (Compose) i Android Auto (Canvas widoków):
 * pień od dołu pasa, zakręt z zaokrągleniem i pełny grot. Telefon zamienia ścieżki na Compose przez asComposePath().
 * Kierunki to znaki z [Lane.glyph]: ↑ ↖ ↗ ↰ ↱ ↶.
 */
object LaneArrowShape {
    /** Grot w punkcie ([x], [y]), skierowany pod kątem [deg] (0° = w górę, dodatnie = w prawo). */
    class Head(val x: Float, val y: Float, val deg: Float)

    /** Pień strzałki (rysowany linią) i jej grot (rysowany wypełnieniem). */
    class Shape(val stem: Path, val head: Head)

    /** Strzałka dla znaku [g] w polu pasa [w] x [h]; [head] to wielkość grotu (px). */
    fun shape(g: Char, w: Float, h: Float, head: Float): Shape {
        val cx = w / 2f
        val y0 = h * 0.86f
        val p = Path()
        return when (g) {
            '↖', '↗' -> {
                val s = if (g == '↗') 1f else -1f
                val tx = cx + s * w * 0.30f
                val ty = h * 0.17f
                val dirx = Math.sin(Math.toRadians(38.0)).toFloat() * s
                val diry = -Math.cos(Math.toRadians(38.0)).toFloat()
                p.moveTo(cx, y0)
                p.lineTo(cx, h * 0.56f)
                p.lineTo(tx - dirx * head * 0.5f, ty - diry * head * 0.5f)
                Shape(p, Head(tx, ty, 38f * s))
            }
            '↰', '↱' -> {
                val s = if (g == '↱') 1f else -1f
                val ym = h * 0.40f
                val r = w * 0.17f
                val endX = cx + s * w * 0.40f
                p.moveTo(cx, y0)
                p.lineTo(cx, ym + r)
                p.quadTo(cx, ym, cx + s * r, ym)
                p.lineTo(endX - s * head * 0.5f, ym)
                Shape(p, Head(endX, ym, 90f * s))
            }
            '↶' -> {
                val xr = cx + w * 0.15f
                val xl = cx - w * 0.15f
                p.moveTo(xr, y0)
                p.lineTo(xr, h * 0.32f)
                p.cubicTo(xr, h * 0.06f, xl, h * 0.06f, xl, h * 0.32f)
                p.lineTo(xl, h * 0.62f)
                Shape(p, Head(xl, h * 0.78f, 180f))
            }
            else -> {   // ↑ prosto
                p.moveTo(cx, y0)
                p.lineTo(cx, h * 0.2f + head * 0.5f)
                Shape(p, Head(cx, h * 0.13f, 0f))
            }
        }
    }

    /** Pełny trójkątny grot o wielkości [size] (px). */
    fun headTriangle(h: Head, size: Float): Path {
        val a = Math.toRadians(h.deg.toDouble())
        val dx = Math.sin(a).toFloat()
        val dy = -Math.cos(a).toFloat()
        val px = -dy
        val py = dx
        val bx = h.x - dx * size
        val by = h.y - dy * size
        return Path().apply {
            moveTo(h.x, h.y)
            lineTo(bx + px * size * 0.74f, by + py * size * 0.74f)
            lineTo(bx - px * size * 0.74f, by - py * size * 0.74f)
            close()
        }
    }
}
