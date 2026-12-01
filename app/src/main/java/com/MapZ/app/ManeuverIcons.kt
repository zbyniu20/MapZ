package com.MapZ.app

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.RectF
import android.graphics.Paint
import android.graphics.Path
import androidx.compose.ui.graphics.toArgb
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/**
 * Rysuje strzałki manewrów (jak w Mapach Google) jako obrazki.
 * Te same strzałki są w telefonie i w Android Auto.
 */
object ManeuverIcons {

    private val cache = mutableMapOf<String, Bitmap>()

    /** [roundExit] > 0: ikona ronda z wyjazdem pod kątem wyliczonym z numeru zjazdu (0 = ogólna ikona ronda). */
    fun bitmap(sign: Int, sizePx: Int, color: Int = android.graphics.Color.WHITE, roundExit: Int = 0): Bitmap =
        cache.getOrPut("$sign-$sizePx-$color-$roundExit") { draw(sign, sizePx, color, roundExit) }

    private fun draw(sign: Int, sizePx: Int, color: Int, roundExit: Int = 0): Bitmap {
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val s = sizePx.toFloat()

        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            style = Paint.Style.STROKE
            strokeWidth = s * 0.12f
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        val faint = Paint(stroke).apply { alpha = 90 }
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            style = Paint.Style.FILL
        }

        // Współrzędne podajemy w ułamkach rozmiaru (0..1), y rośnie w dół
        fun pt(x: Float, y: Float) = floatArrayOf(x * s, y * s)

        fun arrowHead(a: FloatArray, b: FloatArray) {
            val angle = atan2(b[1] - a[1], b[0] - a[0])
            val len = s * 0.26f
            val spread = Math.toRadians(32.0).toFloat()
            val head = Path().apply {
                moveTo(b[0] + cos(angle) * len * 0.35f, b[1] + sin(angle) * len * 0.35f)
                lineTo(b[0] - cos(angle - spread) * len, b[1] - sin(angle - spread) * len)
                lineTo(b[0] - cos(angle + spread) * len, b[1] - sin(angle + spread) * len)
                close()
            }
            c.drawPath(head, fill)
        }

        fun line(points: List<FloatArray>, paint: Paint, arrow: Boolean) {
            val path = Path()
            path.moveTo(points[0][0], points[0][1])
            for (i in 1 until points.size) path.lineTo(points[i][0], points[i][1])
            c.drawPath(path, paint)
            if (arrow) arrowHead(points[points.size - 2], points[points.size - 1])
        }

        fun arc(cx: Float, cy: Float, r: Float, fromDeg: Float, toDeg: Float, steps: Int = 18): List<FloatArray> =
            (0..steps).map { i ->
                val a = Math.toRadians((fromDeg + (toDeg - fromDeg) * i / steps).toDouble())
                pt(cx + r * cos(a).toFloat(), cy + r * sin(a).toFloat())
            }

        when (sign) {
            Sign.RIGHT -> line(listOf(pt(0.36f, 0.92f), pt(0.36f, 0.46f), pt(0.80f, 0.46f)), stroke, true)
            Sign.LEFT -> line(listOf(pt(0.64f, 0.92f), pt(0.64f, 0.46f), pt(0.20f, 0.46f)), stroke, true)
            Sign.SLIGHT_RIGHT -> line(listOf(pt(0.40f, 0.92f), pt(0.40f, 0.58f), pt(0.74f, 0.24f)), stroke, true)
            Sign.SLIGHT_LEFT -> line(listOf(pt(0.60f, 0.92f), pt(0.60f, 0.58f), pt(0.26f, 0.24f)), stroke, true)
            Sign.SHARP_RIGHT -> line(listOf(pt(0.34f, 0.92f), pt(0.34f, 0.30f), pt(0.72f, 0.70f)), stroke, true)
            Sign.SHARP_LEFT -> line(listOf(pt(0.66f, 0.92f), pt(0.66f, 0.30f), pt(0.28f, 0.70f)), stroke, true)
            Sign.KEEP_RIGHT -> {
                line(listOf(pt(0.5f, 0.62f), pt(0.28f, 0.20f)), faint, false)
                line(listOf(pt(0.5f, 0.92f), pt(0.5f, 0.62f), pt(0.70f, 0.24f)), stroke, true)
            }
            Sign.KEEP_LEFT -> {
                line(listOf(pt(0.5f, 0.62f), pt(0.72f, 0.20f)), faint, false)
                line(listOf(pt(0.5f, 0.92f), pt(0.5f, 0.62f), pt(0.30f, 0.24f)), stroke, true)
            }
            Sign.U_TURN_LEFT, Sign.U_TURN_UNKNOWN -> {
                val pts = listOf(pt(0.68f, 0.92f)) + arc(0.5f, 0.42f, 0.18f, 0f, -180f) + listOf(pt(0.32f, 0.66f))
                line(pts, stroke, true)
            }
            Sign.U_TURN_RIGHT -> {
                val pts = listOf(pt(0.32f, 0.92f)) + arc(0.5f, 0.42f, 0.18f, 180f, 360f) + listOf(pt(0.68f, 0.66f))
                line(pts, stroke, true)
            }
            Sign.ROUNDABOUT -> {
                // Rondo (ruch prawostronny): wjazd od dołu, objazd w prawo, wyjazd do góry
                c.drawCircle(0.5f * s, 0.5f * s, 0.2f * s, faint)
                if (roundExit > 0) {
                    // Wyjazd pod prawdziwym kątem: łuk od wjazdu (dół) do zjazdu, potem ramię na zewnątrz ronda
                    val target = Roundabout.iconAngleDeg(roundExit).toFloat()
                    val rad = Math.toRadians(target.toDouble())
                    val out = pt(0.5f + 0.42f * cos(rad).toFloat(), 0.5f + 0.42f * sin(rad).toFloat())
                    line(listOf(pt(0.5f, 0.95f)) + arc(0.5f, 0.5f, 0.2f, 90f, target, 24) + listOf(out), stroke, true)
                } else {
                    val pts = listOf(pt(0.5f, 0.95f)) + arc(0.5f, 0.5f, 0.2f, 90f, -90f) + listOf(pt(0.5f, 0.12f))
                    line(pts, stroke, true)
                }
            }
            Sign.FINISH -> {
                line(listOf(pt(0.32f, 0.92f), pt(0.32f, 0.12f)), stroke, false)
                val flag = Path().apply {
                    moveTo(0.32f * s, 0.12f * s)
                    lineTo(0.82f * s, 0.25f * s)
                    lineTo(0.32f * s, 0.42f * s)
                    close()
                }
                c.drawPath(flag, fill)
            }
            Sign.VIA_REACHED -> {
                c.drawCircle(0.5f * s, 0.38f * s, 0.2f * s, stroke)
                c.drawCircle(0.5f * s, 0.38f * s, 0.07f * s, fill)
                line(listOf(pt(0.5f, 0.6f), pt(0.5f, 0.92f)), stroke, false)
            }
            else -> line(listOf(pt(0.5f, 0.92f), pt(0.5f, 0.18f)), stroke, true)
        }
        return bmp
    }

    /** Znacznik "moja pozycja" jako strzałka kierunku (jak w Mapach Google). */
    /**
     * Grot strzałki manewru na drodze: zaokrąglony grot w kolorze akcentu (limonka) z ciemnozieloną krawędzią
     * i delikatnym białym wcięciem w środku, skierowany w górę. Pasuje do wstęgi manewru (MapLayers).
     */
    fun arrowHead(sizePx: Int): Bitmap = cache.getOrPut("head2-$sizePx") {
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val s = sizePx.toFloat()
        val path = Path().apply {
            moveTo(0.5f * s, 0.10f * s)
            lineTo(0.90f * s, 0.84f * s)
            lineTo(0.5f * s, 0.64f * s)   // wcięcie z tyłu: grot wygląda jak lotka, nie jak płaski trójkąt
            lineTo(0.10f * s, 0.84f * s)
            close()
        }
        c.drawPath(path, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.rgb(16, 52, 24)
            style = Paint.Style.STROKE; strokeWidth = s * 0.13f
            strokeJoin = Paint.Join.ROUND; strokeCap = Paint.Cap.ROUND
        })
        c.drawPath(path, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.rgb(168, 221, 36)
            style = Paint.Style.FILL_AND_STROKE; strokeWidth = s * 0.03f; strokeJoin = Paint.Join.ROUND
        })
        bmp
    }

    /**
     * Kompas na mapie w stylu przycisków bocznych: biały dysk w jasnym wyglądzie, grafitowy w ciemnym,
     * z cienką obwódką, miękkim cieniem i igłą (północ czerwona). MapLibre obraca ten obraz sam.
     */
    fun compassDrawable(resources: android.content.res.Resources, sizePx: Int, light: Boolean): android.graphics.drawable.Drawable {
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val s = sizePx.toFloat()
        val cx = s / 2f
        val r = s * 0.42f
        c.drawCircle(cx, cx + s * 0.015f, r, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (light) android.graphics.Color.WHITE else android.graphics.Color.rgb(30, 34, 40)
            setShadowLayer(s * 0.06f, 0f, s * 0.02f, android.graphics.Color.argb(60, 0, 0, 0))
        })
        c.drawCircle(cx, cx, r, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (light) android.graphics.Color.rgb(208, 213, 219) else android.graphics.Color.rgb(60, 66, 74)
            style = Paint.Style.STROKE; strokeWidth = s * 0.02f
        })
        val north = Path().apply {
            moveTo(cx, cx - r * 0.72f); lineTo(cx + r * 0.26f, cx); lineTo(cx - r * 0.26f, cx); close()
        }
        val south = Path().apply {
            moveTo(cx, cx + r * 0.72f); lineTo(cx + r * 0.26f, cx); lineTo(cx - r * 0.26f, cx); close()
        }
        c.drawPath(south, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (light) android.graphics.Color.rgb(160, 167, 176) else android.graphics.Color.rgb(140, 148, 158)
        })
        c.drawPath(north, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.rgb(217, 48, 37) })
        return android.graphics.drawable.BitmapDrawable(resources, bmp)
    }

    /** Biały szewron „>” (skierowany w prawo = w kierunku linii) powtarzany wzdłuż wstęgi manewru. */
    fun arrowChevron(sizePx: Int): Bitmap = cache.getOrPut("chevron-$sizePx") {
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val s = sizePx.toFloat()
        val path = Path().apply {
            moveTo(0.34f * s, 0.20f * s)
            lineTo(0.68f * s, 0.50f * s)
            lineTo(0.34f * s, 0.80f * s)
        }
        c.drawPath(path, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.WHITE
            style = Paint.Style.STROKE; strokeWidth = s * 0.20f
            strokeJoin = Paint.Join.ROUND; strokeCap = Paint.Cap.ROUND
        })
        bmp
    }

    /** Niebieska strzałka pozycji w stylu Map Google (biała obwódka, lekki cień). */
    fun navChevron(sizePx: Int, classic: Boolean = false): Bitmap = cache.getOrPut("chev-$sizePx-$classic") {
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val s = sizePx.toFloat()
        val path = Path().apply {
            moveTo(0.5f * s, 0.10f * s)
            lineTo(0.84f * s, 0.86f * s)
            lineTo(0.5f * s, 0.68f * s)
            lineTo(0.16f * s, 0.86f * s)
            close()
        }
        c.drawPath(path, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.argb(70, 0, 0, 0)
            style = Paint.Style.STROKE; strokeWidth = s * 0.13f; strokeJoin = Paint.Join.ROUND
        })
        c.drawPath(path, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.WHITE
            style = Paint.Style.STROKE; strokeWidth = s * 0.08f; strokeJoin = Paint.Join.ROUND
        })
        c.drawPath(path, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (classic) android.graphics.Color.rgb(26, 115, 232) else android.graphics.Color.rgb(168, 221, 36)
            style = Paint.Style.FILL
        })
        bmp
    }

    /** Dymek z nazwą następnej ulicy (ogonek w lewym dolnym rogu wskazuje miejsce skrętu). */
    fun streetLabel(text: String, night: Boolean, density: Float, classic: Boolean = false): Bitmap {
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (classic) { if (night) android.graphics.Color.rgb(16, 32, 48) else android.graphics.Color.WHITE } else { if (night) android.graphics.Color.rgb(20, 26, 6) else android.graphics.Color.WHITE }
            textSize = 24f * density   // czytelne z ok. 1 m (wcześniej 17)
            typeface = MapFonts.text(700) ?: android.graphics.Typeface.DEFAULT_BOLD
        }
        val padH = 15f * density
        val padV = 9f * density
        val tail = 13f * density
        val r = 13f * density
        // Dymek nie może wejść pod przyciski z prawej: długą nazwę najpierw zmniejszamy (do 16 dp), potem skracamy wielokropkiem
        val dm = android.content.res.Resources.getSystem().displayMetrics
        val avail = 0.33f * minOf(dm.widthPixels, dm.heightPixels) - 2 * padH
        val fullW = textPaint.measureText(text)
        var shown = text
        if (fullW > avail) {
            textPaint.textSize = maxOf(textPaint.textSize * avail / fullW, 16f * density)
            if (textPaint.measureText(text) > avail) {
                shown = android.text.TextUtils.ellipsize(
                    text, android.text.TextPaint(textPaint), avail, android.text.TextUtils.TruncateAt.END
                ).toString()
            }
        }
        val fm = textPaint.fontMetrics
        val w = (textPaint.measureText(shown) + 2 * padH).toInt() + 4
        val h = ((fm.descent - fm.ascent) + 2 * padV + tail).toInt() + 4
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val bg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (classic) { if (night) android.graphics.Color.rgb(128, 222, 255) else android.graphics.Color.rgb(52, 40, 232) } else { if (night) android.graphics.Color.rgb(168, 221, 36) else android.graphics.Color.rgb(28, 31, 36) }
        }
        val rect = RectF(2f, 2f, w - 2f, h - tail - 2f)
        val tailPath = Path().apply {
            moveTo(10f * density, rect.bottom - 1f)
            lineTo(3f, h - 2f)
            lineTo(28f * density, rect.bottom - 1f)
            close()
        }
        c.drawRoundRect(rect, r, r, bg)
        c.drawPath(tailPath, bg)
        c.drawRoundRect(rect, r, r, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.WHITE; style = Paint.Style.STROKE; strokeWidth = 2.5f * density
        })
        c.drawText(shown, 2f + padH, 2f + padV - fm.ascent, textPaint)
        return bmp
    }

    /**
     * Latarnia przy skrzyżowaniu: szklana plakietka z ikoną skrętu (limonkowe koło), odległością i nazwą ulicy.
     * Ogonek na środku dołu wskazuje miejsce skrętu (kotwica "bottom").
     */
    /** Korpus plakietki: pigułka (Klasyczny) albo ścięty prostokąt (Bursztyn) */
    private fun drawBeaconBody(c: Canvas, rect: RectF, rad: Float, paint: Paint) {
        if (CockpitMode.amber) {
            val k = rad * 0.55f
            val p = Path().apply {
                moveTo(rect.left, rect.top); lineTo(rect.right - k, rect.top); lineTo(rect.right, rect.top + k)
                lineTo(rect.right, rect.bottom); lineTo(rect.left + k, rect.bottom); lineTo(rect.left, rect.bottom - k); close()
            }
            c.drawPath(p, paint)
        } else c.drawRoundRect(rect, rad, rad, paint)
    }

    fun beacon(sign: Int, kind: Int, distText: String, street: String?, night: Boolean, density: Float, side: Int = 0, boost: Float = 0.9f): Bitmap {
        // Telefon: latarnia mniejsza (0,9), żeby nie zasłaniała drogi; Android Auto przekazuje 1,22 (ekran auta jest daleko od oczu)
        val d = density * boost
        val lime = android.graphics.Color.rgb(150, 204, 30)
        val ink = if (night) android.graphics.Color.WHITE else android.graphics.Color.rgb(20, 24, 28)
        val sub = if (night) android.graphics.Color.rgb(190, 198, 206) else android.graphics.Color.rgb(84, 92, 100)
        val bgCol = if (night) android.graphics.Color.argb(235, 28, 32, 38) else android.graphics.Color.argb(240, 255, 255, 255)
        val lineCol = if (night) android.graphics.Color.argb(90, 255, 255, 255) else android.graphics.Color.argb(60, 16, 24, 40)

        val distPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ink; textSize = 23f * d
            typeface = MapFonts.numbers(800) ?: android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.BOLD)
        }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = sub; textSize = 15f * d
            typeface = MapFonts.text(500) ?: android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL)
        }
        val dm = android.content.res.Resources.getSystem().displayMetrics
        val padH = 10f * d
        val padV = 8f * d
        val disc = 40f * d
        val gap = 10f * d
        val tail = 12f * d
        // Całość wyśrodkowana nad skrzyżowaniem, więc max 52% szerokości ekranu nie wchodzi pod przyciski z prawej
        val maxText = 0.52f * minOf(dm.widthPixels, dm.heightPixels) - disc - gap - 2 * padH
        val shownStreet = street?.let {
            android.text.TextUtils.ellipsize(it, android.text.TextPaint(subPaint), maxText, android.text.TextUtils.TruncateAt.END).toString()
        }
        val textW = maxOf(distPaint.measureText(distText), shownStreet?.let { subPaint.measureText(it) } ?: 0f)
        val fmD = distPaint.fontMetrics
        val fmS = subPaint.fontMetrics
        val textH = (fmD.descent - fmD.ascent) + (if (shownStreet != null) (fmS.descent - fmS.ascent) else 0f)
        val bodyH = maxOf(disc, textH) + 2 * padV
        val w = (2 * padH + disc + gap + textW).toInt() + 6
        val h = (bodyH + tail).toInt() + 6
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val rect = RectF(3f, 3f, w - 3f, 3f + bodyH)
        val rad = bodyH / 2f
        // Miękki cień pod plakietką
        drawBeaconBody(c, RectF(rect.left, rect.top + 2f * d, rect.right, rect.bottom + 2f * d), rad,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.argb(if (night) 110 else 45, 0, 0, 0); maskFilter = android.graphics.BlurMaskFilter(4f * d, android.graphics.BlurMaskFilter.Blur.NORMAL) })
        val bg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = bgCol }
        // side: 0 ogonek na środku, 1 przy lewym końcu (plakietka na prawo od punktu), -1 przy prawym (na lewo od punktu)
        val tailX = when (side) { 1 -> rect.left + rad; -1 -> rect.right - rad; else -> rect.centerX() }
        val tailPath = Path().apply {
            moveTo(tailX - 11f * d, rect.bottom - 2f)
            lineTo(tailX, h - 3f)
            lineTo(tailX + 11f * d, rect.bottom - 2f)
            close()
        }
        drawBeaconBody(c, rect, rad, bg)
        c.drawPath(tailPath, bg)
        drawBeaconBody(c, rect, rad, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = lineCol; style = Paint.Style.STROKE; strokeWidth = 1.2f * d
        })
        // Pierścień z ikoną skrętu: wygląd jak na górnej karcie (tor + zielony pierścień, zielona strzałka).
        // Latarnia opisuje manewr „potem”, więc pierścień jest pełny (bez postępu dojazdu).
        val cx = rect.left + padH + disc / 2f
        val cy = rect.centerY()
        val accent = Cockpit.Accent.toArgb()
        val ringW = disc * 0.095f
        val ringRect = RectF(cx - disc / 2f + ringW / 2f, cy - disc / 2f + ringW / 2f, cx + disc / 2f - ringW / 2f, cy + disc / 2f - ringW / 2f)
        c.drawArc(ringRect, 0f, 360f, false, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Cockpit.Inset.toArgb(); style = Paint.Style.STROKE; strokeWidth = ringW
        })
        c.drawArc(ringRect, -90f, 360f, false, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent; style = Paint.Style.STROKE; strokeWidth = ringW; strokeCap = Paint.Cap.ROUND
        })
        val iconSz = (disc * 0.69f).toInt()
        // Te same ikony co na górnej karcie (Cockpit, z rodzajem manewru: zjazd itd.), żeby nie było rozbieżności
        val icon = CockpitManeuverIcons.bitmap(sign, iconSz, accent, kind)
        c.drawBitmap(icon, cx - iconSz / 2f, cy - iconSz / 2f, null)
        // Teksty: odległość nad nazwą ulicy, wyśrodkowane w pionie
        val tx = rect.left + padH + disc + gap
        var ty = cy - textH / 2f - fmD.ascent
        c.drawText(distText, tx, ty, distPaint)
        if (shownStreet != null) {
            ty += fmD.descent - fmS.ascent
            c.drawText(shownStreet, tx, ty, subPaint)
        }
        return bmp
    }

    /** Motocykl widziany z góry, skierowany w górę (obraca się w kierunku jazdy). */
    fun bike(sizePx: Int): Bitmap = cache.getOrPut("bike-$sizePx") {
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val s = sizePx.toFloat()
        fun rect(l: Float, t: Float, r: Float, b: Float, rad: Float, color: Int, style: Paint.Style = Paint.Style.FILL, width: Float = 0f) {
            val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                this.color = color; this.style = style; strokeWidth = width
            }
            c.drawRoundRect(RectF(l * s, t * s, r * s, b * s), rad * s, rad * s, p)
        }
        val white = android.graphics.Color.WHITE
        val blue = android.graphics.Color.rgb(30, 111, 232)
        val dark = android.graphics.Color.rgb(28, 29, 32)
        // obwódka dla czytelności na każdym tle
        rect(0.36f, 0.08f, 0.64f, 0.92f, 0.14f, white, Paint.Style.STROKE, s * 0.06f)
        rect(0.40f, 0.08f, 0.60f, 0.25f, 0.06f, dark)          // przednie koło
        rect(0.40f, 0.75f, 0.60f, 0.92f, 0.06f, dark)          // tylne koło
        rect(0.43f, 0.28f, 0.57f, 0.72f, 0.10f, blue)          // zbiornik i sylwetka
        rect(0.30f, 0.36f, 0.70f, 0.42f, 0.03f, dark)          // kierownica
        bmp
    }

    fun puck(sizePx: Int): Bitmap = cache.getOrPut("puck-$sizePx") {
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val s = sizePx.toFloat()
        val white = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.WHITE }
        val blue = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.rgb(30, 111, 232) }
        val shadow = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.argb(70, 0, 0, 0) }
        c.drawCircle(s / 2, s / 2 + s * 0.03f, s * 0.42f, shadow)
        c.drawCircle(s / 2, s / 2, s * 0.42f, white)
        c.drawCircle(s / 2, s / 2, s * 0.34f, blue)
        val arrow = Path().apply {
            moveTo(s * 0.5f, s * 0.22f)
            lineTo(s * 0.70f, s * 0.70f)
            lineTo(s * 0.5f, s * 0.60f)
            lineTo(s * 0.30f, s * 0.70f)
            close()
        }
        c.drawPath(arrow, white)
        bmp
    }
}