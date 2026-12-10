package com.MapZ.app

import android.graphics.Bitmap
import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import kotlin.math.hypot

/**
 * Ikony manewrów w stylu MapZ Cockpit: gruba, zaokrąglona linia trasy z ostrym grotem,
 * a w tle (półprzezroczyście) pozostałe drogi skrzyżowania — od razu widać, w którą drogę skręcasz.
 * Klasyczny wygląd i Android Auto dalej używają strzałek z ManeuverIcons.
 */
object CockpitManeuverIcons {

    private val cache = mutableMapOf<String, Bitmap>()

    /** Rodzaj ikony ≥ tej wartości na rondzie oznacza numer zjazdu: kind = ROUND_KIND + numer. */
    const val ROUND_KIND = 10

    /** Rondo z samym kierunkiem zjazdu (bez numeru w ikonie): kind = ROUND_DIR_KIND + [Roundabout.DIR_RIGHT]/[Roundabout.DIR_STRAIGHT]/[Roundabout.DIR_LEFT]. */
    const val ROUND_DIR_KIND = 100

    /** Kształt manewru w ułamkach rozmiaru (0..1, y w dół): trasa, drogi w tle, ewentualne rondo (x, y, promień). */
    private class Shape(val route: String, val context: List<String>, val ring: FloatArray?)

    private fun shapeFor(sign: Int): Shape? = when (sign) {
        Sign.CONTINUE -> Shape("M 0.5 0.92 L 0.5 0.42", listOf(), null)
        Sign.RIGHT -> Shape("M 0.4 0.92 L 0.4 0.6 Q 0.4 0.44 0.56 0.44 L 0.64 0.44", listOf("M 0.4 0.6 L 0.4 0.1", "M 0.4 0.44 L 0.12 0.44"), null)
        Sign.LEFT -> Shape("M 0.6 0.92 L 0.6 0.6 Q 0.6 0.44 0.44 0.44 L 0.36 0.44", listOf("M 0.6 0.6 L 0.6 0.1", "M 0.6 0.44 L 0.88 0.44"), null)
        Sign.SLIGHT_RIGHT -> Shape("M 0.4 0.92 L 0.4 0.62 Q 0.4 0.52 0.48 0.45 L 0.58 0.36", listOf("M 0.4 0.62 L 0.4 0.1"), null)
        Sign.SLIGHT_LEFT -> Shape("M 0.6 0.92 L 0.6 0.62 Q 0.6 0.52 0.52 0.45 L 0.42 0.36", listOf("M 0.6 0.62 L 0.6 0.1"), null)
        Sign.SHARP_RIGHT -> Shape("M 0.3 0.92 L 0.3 0.4 Q 0.3 0.22 0.46 0.3 L 0.54 0.38", listOf("M 0.3 0.4 L 0.3 0.08"), null)
        Sign.SHARP_LEFT -> Shape("M 0.7 0.92 L 0.7 0.4 Q 0.7 0.22 0.54 0.3 L 0.46 0.38", listOf("M 0.7 0.4 L 0.7 0.08"), null)
        Sign.KEEP_RIGHT -> Shape("M 0.5 0.92 L 0.5 0.64 Q 0.5 0.52 0.58 0.44 L 0.64 0.36", listOf("M 0.5 0.64 Q 0.5 0.52 0.42 0.44 L 0.3 0.24"), null)
        Sign.KEEP_LEFT -> Shape("M 0.5 0.92 L 0.5 0.64 Q 0.5 0.52 0.42 0.44 L 0.36 0.36", listOf("M 0.5 0.64 Q 0.5 0.52 0.58 0.44 L 0.7 0.24"), null)
        Sign.U_TURN_LEFT, Sign.U_TURN_UNKNOWN -> Shape("M 0.66 0.92 L 0.66 0.48 C 0.66 0.18 0.3 0.18 0.3 0.48 L 0.3 0.52", listOf(), null)
        Sign.U_TURN_RIGHT -> Shape("M 0.34 0.92 L 0.34 0.48 C 0.34 0.18 0.7 0.18 0.7 0.48 L 0.7 0.52", listOf(), null)
        Sign.ROUNDABOUT -> Shape("M 0.5 0.95 L 0.5 0.74 C 0.59 0.74 0.66 0.67 0.66 0.58 C 0.66 0.49 0.59 0.42 0.5 0.42 L 0.5 0.28", listOf(), floatArrayOf(0.5f, 0.58f, 0.16f))
        else -> null
    }

    /**
     * Rondo z zaznaczonym zjazdem [exit]: wjazd od dołu, objazd w prawo (ruch prawostronny) i wyjazd pod kątem
     * wyliczonym z numeru zjazdu ([Roundabout.sweepDeg]: 1-3 to 90°/180°/270° na rondzie czteroramiennym,
     * większe numery to rondo z więcej ramionami, np. 4. zjazd = 288°).
     */
    private fun roundaboutShape(exit: Int): Shape {
        // Duży pierścień (r = 0,24): przy mniejszym grubość linii zamieniała objazd w „esowatą” falkę, a numer zjazdu nie miał miejsca
        val cx = 0.5f; val cy = 0.55f; val r = 0.24f
        val target = Roundabout.iconAngleDeg(exit)
        val sb = StringBuilder("M 0.5 0.97 L 0.5 ").append(cy + r)
        var a = 90.0
        while (a > target) {
            a = (a - 12.0).coerceAtLeast(target)
            val rad = Math.toRadians(a)
            sb.append(" L ").append(cx + r * Math.cos(rad).toFloat()).append(' ').append(cy + r * Math.sin(rad).toFloat())
        }
        val rad = Math.toRadians(target)
        sb.append(" L ").append(cx + (r + 0.08f) * Math.cos(rad).toFloat()).append(' ').append(cy + (r + 0.08f) * Math.sin(rad).toFloat())
        return Shape(sb.toString(), listOf(), floatArrayOf(cx, cy, r))
    }

    /** Zjazd z autostrady (kind = 1) i wjazd na nią (kind = 2): główna droga biegnie prosto, a trasa odchodzi od niej lub dołącza do niej. */
    private fun rampShape(kind: Int, left: Boolean): Shape {
        val right = if (kind == 1)
            Shape("M 0.34 0.94 L 0.34 0.66 Q 0.34 0.50 0.46 0.38 L 0.62 0.20", listOf("M 0.34 0.66 L 0.34 0.06"), null)
        else
            Shape("M 0.72 0.94 L 0.72 0.74 Q 0.72 0.54 0.56 0.40 L 0.40 0.20", listOf("M 0.30 0.94 L 0.30 0.06"), null)
        return if (left) Shape(mirror(right.route), right.context.map { mirror(it) }, null) else right
    }

    /** Odbicie zapisu ścieżki w poziomie (x → 1 − x): liczby w zapisie to na przemian x i y. */
    private fun mirror(d: String): String {
        var isX = true
        return d.trim().split(Regex("\\s+")).joinToString(" ") { tok ->
            val v = tok.toFloatOrNull()
            if (v == null) tok else {
                val out = if (isX) (1f - v) else v
                isX = !isX
                out.toString()
            }
        }
    }

    /** [weight] mnoży grubość linii trasy (auto w jasnym trybie: 1,2, bo cienka kreska słabo świeci na matowym ekranie radia). */
    fun bitmap(sign: Int, sizePx: Int, color: Int, kind: Int = 0, weight: Float = 1f): Bitmap =
        cache.getOrPut("$sign-$sizePx-$color-$kind-${CockpitMode.amber}-$weight") { draw(sign, sizePx, color, kind, weight) }

    private fun draw(sign: Int, sizePx: Int, color: Int, kind: Int = 0, weight: Float = 1f): Bitmap {
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val s = sizePx.toFloat()
        val width = s * 0.15f * weight

        val route = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            style = Paint.Style.STROKE
            strokeWidth = width
            // Bursztyn: równo ucięty początek jak malowany pas, a nie zaokrąglona rurka
            strokeCap = if (CockpitMode.amber) Paint.Cap.BUTT else Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        // Drogi, w które nie skręcasz: cienkie i bardzo blade (ok. 20%), tylko jako podpowiedź rozwidlenia
        val context = Paint(route).apply {
            this.color = android.graphics.Color.WHITE
            alpha = 52
            strokeWidth = width * 0.7f
        }
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            style = Paint.Style.FILL_AND_STROKE
            strokeWidth = s * 0.03f
            strokeJoin = Paint.Join.ROUND
        }

        when (sign) {
            Sign.FINISH -> drawFinish(c, s, color, route)
            Sign.VIA_REACHED -> drawVia(c, s, color, route)
            else -> {
                // Rondo zawsze z pełnym pierścieniem i łukiem do zjazdu (ogólne rondo = zjazd na wprost), nie esowata strzałka
                // Kierunek z geometrii (kind ≥ ROUND_DIR_KIND): prawo/prosto/lewo to zjazdy 1/2/3 na rondzie czteroramiennym, ale bez numeru w ikonie
                val roundDir = if (sign == Sign.ROUNDABOUT && kind > ROUND_DIR_KIND) kind - ROUND_DIR_KIND else 0
                val roundExitNo = if (sign == Sign.ROUNDABOUT && kind >= ROUND_KIND && roundDir == 0) kind - ROUND_KIND else 0
                val shape = (if (sign == Sign.ROUNDABOUT && kind < 1) roundaboutShape(2)
                    else if (sign == Sign.ROUNDABOUT && roundDir > 0) roundaboutShape(roundDir)
                    else if (sign == Sign.ROUNDABOUT && kind >= ROUND_KIND) roundaboutShape(roundExitNo)
                    else if (kind != 0) rampShape(kind, sign < 0) else shapeFor(sign)) ?: shapeFor(Sign.CONTINUE) ?: return bmp
                shape.ring?.let { r ->
                    // Pierścień wyraźniejszy niż drogi w tle (ok. 45% zamiast 20%): ma się czytać jako rondo
                    val ringPaint = Paint(context).apply { strokeWidth = width * 0.8f; alpha = 115 }
                    c.drawCircle(r[0] * s, r[1] * s, r[2] * s, ringPaint)
                    // Numer zjazdu w środku ronda
                    if (roundExitNo > 0) {
                        val txt = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            this.color = color; textAlign = Paint.Align.CENTER; textSize = s * 0.2f
                            typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD)
                        }
                        c.drawText(roundExitNo.toString(), r[0] * s, r[1] * s - (txt.ascent() + txt.descent()) / 2f, txt)
                    }
                }
                // Zwykłe skręty (lewo, prawo, lekko, ostro) są czystą strzałką bez dróg w tle: tylko by zaśmiecały ikonę.
                // Drogi w tle zostają tam, gdzie samo rozwidlenie jest informacją: „trzymaj się lewej/prawej” i zjazdy/wjazdy.
                val fork = (kind != 0 && kind < ROUND_KIND) || sign == Sign.KEEP_LEFT || sign == Sign.KEEP_RIGHT
                if (fork) shape.context.forEach { c.drawPath(parse(it, s).path, context) }
                val parsed = parse(shape.route, s)
                // Grot strzałki na końcu trasy, w kierunku ostatniego odcinka
                val ex = parsed.endX
                val ey = parsed.endY
                var dx = ex - parsed.prevX
                var dy = ey - parsed.prevY
                val len = hypot(dx, dy).coerceAtLeast(0.0001f)
                dx /= len
                dy /= len
                val nx = -dy
                val ny = dx
                val amber = CockpitMode.amber
                val al = s * (if (amber) 0.26f else 0.22f)
                val aw = s * (if (amber) 0.19f else 0.17f)
                val head = Path().apply {
                    moveTo(ex + dx * al, ey + dy * al)
                    lineTo(ex + nx * aw, ey + ny * aw)
                    // Bursztyn: grot z wcięciem (jak strzałka pojazdu na mapie)
                    if (amber) lineTo(ex + dx * al * 0.18f, ey + dy * al * 0.18f)
                    lineTo(ex - nx * aw, ey - ny * aw)
                    close()
                }
                // Poświata pod trasą i grotem (rozmyta), potem ostra trasa i jasny odblask pośrodku:
                // strzałka wygląda jak świecąca rurka, a nie płaski rysunek
                val glow = Paint(route).apply {
                    strokeWidth = width * (if (amber) 1.5f else 1.7f)
                    alpha = if (amber) 60 else 80
                    maskFilter = BlurMaskFilter(s * 0.05f, BlurMaskFilter.Blur.NORMAL)
                }
                val glowHead = Paint(fill).apply {
                    alpha = 80
                    maskFilter = BlurMaskFilter(s * 0.05f, BlurMaskFilter.Blur.NORMAL)
                }
                c.drawPath(parsed.path, glow)
                c.drawPath(head, glowHead)
                c.drawPath(parsed.path, route)
                c.drawPath(head, fill)
                if (amber) return bmp   // bez białego odblasku: płaska, ostra linia jak farba drogowa
                val shine = Paint(route).apply {
                    this.color = android.graphics.Color.WHITE
                    alpha = 85
                    strokeWidth = width * 0.22f
                }
                c.drawPath(parsed.path, shine)
            }
        }
        return bmp
    }

    /** Meta: szachownica na maszcie. */
    private fun drawFinish(c: Canvas, s: Float, color: Int, pole: Paint) {
        c.drawLine(0.30f * s, 0.90f * s, 0.30f * s, 0.16f * s, pole)
        val left = 0.30f * s
        val top = 0.14f * s
        val cols = 4
        val rows = 3
        val cw = (0.82f - 0.30f) * s / cols
        val rh = (0.50f - 0.14f) * s / rows
        val sq = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        for (i in 0 until cols) for (j in 0 until rows) {
            sq.color = if ((i + j) % 2 == 0) color else android.graphics.Color.WHITE
            c.drawRect(RectF(left + i * cw, top + j * rh, left + (i + 1) * cw, top + (j + 1) * rh), sq)
        }
    }

    /** Punkt pośredni: pinezka. */
    private fun drawVia(c: Canvas, s: Float, color: Int, line: Paint) {
        val ring = Paint(line).apply { strokeWidth = s * 0.12f }
        c.drawCircle(0.5f * s, 0.38f * s, 0.18f * s, ring)
        c.drawLine(0.5f * s, 0.62f * s, 0.5f * s, 0.90f * s, line)
        c.drawCircle(0.5f * s, 0.38f * s, 0.06f * s,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = android.graphics.Color.WHITE })
    }

    /** Wynik odczytu ścieżki: sama ścieżka oraz koniec i punkt przed końcem (do kierunku grotu). */
    private class Parsed(val path: Path, val endX: Float, val endY: Float, val prevX: Float, val prevY: Float)

    /** Odczytuje prosty zapis ścieżki: „M x y L x y Q cx cy x y C c1x c1y c2x c2y x y”. */
    private fun parse(d: String, s: Float): Parsed {
        val t = d.trim().split(Regex("\\s+"))
        val p = Path()
        var i = 0
        var x = 0f
        var y = 0f
        var px = 0f
        var py = 0f
        fun num() = t[i++].toFloat() * s
        while (i < t.size) {
            when (t[i++]) {
                "M" -> { x = num(); y = num(); px = x; py = y; p.moveTo(x, y) }
                "L" -> { px = x; py = y; x = num(); y = num(); p.lineTo(x, y) }
                "Q" -> {
                    val cx = num(); val cy = num()
                    x = num(); y = num()
                    px = cx; py = cy
                    p.quadTo(cx, cy, x, y)
                }
                "C" -> {
                    val c1x = num(); val c1y = num(); val c2x = num(); val c2y = num()
                    x = num(); y = num()
                    px = c2x; py = c2y
                    p.cubicTo(c1x, c1y, c2x, c2y, x, y)
                }
            }
        }
        return Parsed(p, x, y, px, py)
    }
}

/** Ikona manewru w stylu Cockpit (domyślnie w kolorze limonki). */
@Composable
fun CockpitManeuverIcon(sign: Int, sizeDp: Int, color: Color = Cockpit.Accent, kind: Int = 0) {
    val px = with(LocalDensity.current) { sizeDp.dp.roundToPx() }
    val argb = android.graphics.Color.argb(
        (color.alpha * 255).toInt(), (color.red * 255).toInt(), (color.green * 255).toInt(), (color.blue * 255).toInt()
    )
    val bmp = remember(sign, px, argb, kind) { CockpitManeuverIcons.bitmap(sign, px, argb, kind).asImageBitmap() }
    // Przy zmianie manewru ikona „wskakuje” na sprężynie (skala czytana tylko przy rysowaniu)
    val pop = remember(sign, kind) { Animatable(0.78f) }
    LaunchedEffect(sign, kind) { pop.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = 400f)) }
    Image(
        bitmap = bmp, contentDescription = null,
        modifier = Modifier.size(sizeDp.dp).graphicsLayer {
            scaleX = pop.value
            scaleY = pop.value
        }
    )
}