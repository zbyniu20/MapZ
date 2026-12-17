package com.MapZ.app

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Seria ostrych zakrętów przed Tobą: zakręty oddalone od siebie o mniej niż 300 m
 * są traktowane jako jedna seria (jedno ostrzeżenie zamiast osobnego dla każdego zakrętu).
 */
data class CurveSeries(
    val distanceM: Double,        // do początku pierwszego zakrętu (ujemna = już w zakręcie)
    val count: Int,               // ile zakrętów w serii
    val lengthM: Double,          // długość całego odcinka z zakrętami
    val firstLeft: Boolean,       // kierunek pierwszego zakrętu
    val verySharp: Boolean,       // czy w serii jest bardzo ostry zakręt
    val recKmh: Int,              // zalecana prędkość (dla najostrzejszego zakrętu w serii)
    val startKey: Double,         // identyfikator serii (początek pierwszego zakrętu)
    val curveKeys: List<Double>,  // identyfikatory wszystkich zakrętów w serii
    val description: String,      // opis pojedynczego zakrętu
    val shape: List<GeoPoint> = emptyList(),  // kształt drogi w serii (do planu „jak tor”)
    val afterStraight: Boolean = false        // ostry zakręt tuż po długiej prostej (zaskakuje najbardziej)
) {
    fun title(): String =
        if (count == 1) description.replaceFirstChar { it.uppercase() } + (if (afterStraight) " po długiej prostej" else "")
        else "Seria zakrętów ($count)"

    fun spoken(): String = when {
        count == 1 -> title()
        verySharp -> "Seria zakrętów, w tym bardzo ostre"
        else -> "Seria zakrętów"
    }
}

/** Kształt drogi sprowadzony do jednostkowego kwadratu (większy bok = 1): liczony raz na serię, nie na klatkę. */
private class ShapeNorm(val points: List<Offset>, val w: Float, val h: Float)

private fun normalizeShape(pts: List<GeoPoint>): ShapeNorm? {
    if (pts.size < 2) return null
    val k = Math.cos(Math.toRadians(pts.first().lat))
    val xs = pts.map { it.lon * k }
    val ys = pts.map { it.lat }
    val minX = xs.min(); val maxX = xs.max(); val minY = ys.min(); val maxY = ys.max()
    val span = maxOf(maxX - minX, maxY - minY).coerceAtLeast(1e-9)
    val out = pts.indices.map { i -> Offset(((xs[i] - minX) / span).toFloat(), ((maxY - ys[i]) / span).toFloat()) }
    return ShapeNorm(out, ((maxX - minX) / span).toFloat(), ((maxY - minY) / span).toFloat())
}

/**
 * Gdzie na ekranie kończy się pasek krzywizny (dolna krawędź w px, 0 = pasek niewidoczny).
 * Czyta to MapScreen, żeby kompas leżał pod paskiem, a nie pod nim zasłonięty.
 */
object CurveLayout {
    var bottomPx by mutableIntStateOf(0)
}

// Ciemniejszy bursztyn w jasnym wyglądzie (jasny miałby za słaby kontrast jako tekst na bieli)
private val CurveAmber: Color get() = if (CockpitMode.light) Color(0xFFA85F00) else Color(0xFFFFB300)

/**
 * Karta pod kartą skrętu: plan zakrętów jak tor (świecąca linia), liczba zakrętów, odległość,
 * zalecana prędkość i pasek zbliżania się do zakrętu. Kolor: bursztynowy (ostry) albo czerwony (bardzo ostry),
 * tak jak podświetlenie zakrętu na mapie. Gdy jedziesz szybciej niż zalecana prędkość, plakietka pulsuje na czerwono.
 */
@Composable
fun CurveStrip(series: CurveSeries, speedKmh: Int?, modifier: Modifier = Modifier) {
    val tone = if (series.verySharp) Cockpit.Danger else CurveAmber
    val where = if (series.distanceM <= 20.0) "teraz"
    else "za ${((series.distanceM / 50.0).toInt() * 50).coerceAtLeast(50)} m"
    val label = when {
        series.count > 1 -> "SERIA ZAKRĘTÓW"
        series.verySharp -> "BARDZO OSTRY ZAKRĘT"
        else -> "OSTRY ZAKRĘT"
    }
    val main = if (series.count > 1) {
        val n = series.count
        val word = if (n % 10 in 2..4 && n % 100 !in 12..14) "zakręty" else "zakrętów"
        "$n $word · ${formatDistanceShort(series.lengthM)}"
    } else {
        if (series.firstLeft) "W lewo" else "W prawo"
    }
    val over = speedKmh != null && speedKmh > series.recKmh + 5
    // Zbliżanie się do zakrętu (0 daleko, 1 na miejscu): sprężyna, czytana dopiero przy rysowaniu
    val approach = animateFloatAsState(
        targetValue = (1.0 - series.distanceM.coerceIn(0.0, 500.0) / 500.0).toFloat(),
        animationSpec = motionSpring(follow = true), label = "curveApproach"
    )
    val norm = remember(series.shape) { normalizeShape(series.shape) }

    DisposableEffect(Unit) { onDispose { CurveLayout.bottomPx = 0 } }
    GlassTextShadowScope(glassFrameless) {
    Row(
        modifier = modifier
            .onGloballyPositioned { CurveLayout.bottomPx = it.boundsInWindow().bottom.toInt() }
            .then(
                // Szkło bez okienek: tylko miękka płyta pod napisami, bez ramki, tła i paska zbliżania
                if (glassFrameless) Modifier.glassPlate(20.dp)
                else Modifier
                    .clip(cockpitPanelShape(20.dp))
                    .background(Cockpit.Panel.copy(alpha = 0.94f))
                    .border(1.dp, tone.copy(alpha = 0.55f), cockpitPanelShape(20.dp))
                    .cockpitDepth(20.dp)
                    .drawBehind {
                        // Pasek zbliżania na dolnej krawędzi
                        val h = 3.dp.toPx()
                        drawRect(tone.copy(alpha = 0.14f), Offset(0f, size.height - h), Size(size.width, h))
                        drawRect(tone.copy(alpha = 0.9f), Offset(0f, size.height - h), Size(size.width * approach.value, h))
                    }
            )
            .padding(start = 12.dp, end = 10.dp, top = 8.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Plan zakrętów z prawdziwego kształtu drogi: podkład, poświata, linia i jasny środek
        Box(
            modifier = Modifier
                .size(width = 84.dp, height = 44.dp)
                .drawWithCache {
                    val shape = norm
                    val path = Path()
                    var start = Offset.Zero
                    if (shape != null) {
                        val pad = 6.dp.toPx()
                        val sc = minOf(size.width - pad * 2, size.height - pad * 2)
                        val offX = (size.width - shape.w * sc) / 2f
                        val offY = (size.height - shape.h * sc) / 2f
                        shape.points.forEachIndexed { i, p ->
                            val o = Offset(offX + p.x * sc, offY + p.y * sc)
                            if (i == 0) { path.moveTo(o.x, o.y); start = o } else path.lineTo(o.x, o.y)
                        }
                    } else {
                        path.moveTo(size.width * 0.1f, size.height * 0.85f)
                        path.cubicTo(size.width * 0.3f, size.height * 0.85f, size.width * 0.3f, size.height * 0.2f,
                            size.width * 0.55f, size.height * 0.2f)
                        path.lineTo(size.width * 0.9f, size.height * 0.2f)
                        start = Offset(size.width * 0.1f, size.height * 0.85f)
                    }
                    val cap = StrokeCap.Round
                    val join = StrokeJoin.Round
                    onDrawBehind {
                        drawPath(path, Cockpit.Sunken, style = Stroke(9.dp.toPx(), cap = cap, join = join))
                        drawPath(path, tone.copy(alpha = 0.28f), style = Stroke(8.dp.toPx(), cap = cap, join = join))
                        drawPath(path, tone, style = Stroke(4.dp.toPx(), cap = cap, join = join))
                        drawPath(path, Color.White.copy(alpha = 0.45f), style = Stroke(1.2.dp.toPx(), cap = cap, join = join))
                        drawCircle(Color.White, 4.5.dp.toPx(), start)
                        drawCircle(tone, 2.2.dp.toPx(), start)
                    }
                }
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            // Dwie linie zamiast trzech: odległość dołączona do podpisu
            // Odległość na początku: gdy linia jest za wąska, ucina się koniec etykiety, a nie liczba metrów
            Text("$where · $label", fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp, color = tone, maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
            Text(main, fontFamily = NumberFont, style = TabularNums, fontSize = 24.sp, fontWeight = FontWeight.SemiBold,
                color = Cockpit.Text, maxLines = 1)
        }
        Spacer(Modifier.width(8.dp))
        RecSpeedBadge(series.recKmh, over, tone)
    }
    }
}

/** Zalecana prędkość w zakręcie: ciemna plakietka, a po przekroczeniu pulsująca na czerwono. */
@Composable
private fun RecSpeedBadge(recKmh: Int, over: Boolean, tone: Color) {
    val pulse: State<Float>? = if (over) {
        rememberInfiniteTransition(label = "recBadge").animateFloat(
            initialValue = 0.55f, targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(380), RepeatMode.Reverse), label = "recBadgeValue"
        )
    } else null
    Column(
        modifier = Modifier
            .size(width = 64.dp, height = 66.dp)
            .clip(CockpitShape.Card)
            .drawBehind {
                // Szkło bez okienek: bez wypełnienia, chyba że przekroczono zalecaną prędkość (wtedy pulsuje czerwień)
                val bg = if (over) Cockpit.Danger.copy(alpha = 0.9f * (pulse?.value ?: 1f))
                else if (glassFrameless) Color.Transparent else Cockpit.PanelHigh
                drawRoundRect(bg, cornerRadius = CornerRadius(16.dp.toPx()))
            }
            .border(if (glassFrameless) 2.dp else 1.5.dp, if (over) Cockpit.Danger else tone.copy(alpha = 0.7f), CockpitShape.Card),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center
    ) {
        Text("ZALEC.", fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp,
            color = if (over) Color.White else Cockpit.TextDim, maxLines = 1)
        Text("$recKmh", style = TabularNums, fontFamily = NumberFont, fontSize = 24.sp, fontWeight = FontWeight.Bold,
            color = if (over) Color.White else Cockpit.Text, maxLines = 1)
        Text("km/h", fontSize = 10.sp, color = if (over) Color.White else Cockpit.TextDim, maxLines = 1)
    }
}