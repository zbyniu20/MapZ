package com.motonav.app

import androidx.compose.foundation.background
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
    val shape: List<GeoPoint> = emptyList()   // kształt drogi w serii (do planu „jak tor”)
) {
    fun title(): String =
        if (count == 1) description.replaceFirstChar { it.uppercase() } else "Seria zakrętów ($count)"

    fun spoken(): String = when {
        count == 1 -> description.replaceFirstChar { it.uppercase() }
        verySharp -> "Seria zakrętów, w tym bardzo ostre"
        else -> "Seria zakrętów"
    }
}

/** Karta pod kartą skrętu: plan zakrętów jak tor, liczba zakrętów i odległość. */
@Composable
fun CurveStrip(series: CurveSeries, speedKmh: Int?, modifier: Modifier = Modifier) {
    val accent = Cockpit.Accent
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
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xF012151A))
            .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Plan zakrętów z prawdziwego kształtu drogi
        Canvas(modifier = Modifier.size(width = 96.dp, height = 52.dp)) {
            val pts = series.shape
            if (pts.size >= 2) {
                val k = Math.cos(Math.toRadians(pts.first().lat))
                val xs = pts.map { it.lon * k }
                val ys = pts.map { it.lat }
                val minX = xs.min(); val maxX = xs.max(); val minY = ys.min(); val maxY = ys.max()
                val span = maxOf(maxX - minX, maxY - minY).coerceAtLeast(1e-9)
                val pad = 5.dp.toPx()
                val sc = minOf(size.width - pad * 2, size.height - pad * 2) / span
                val offX = (size.width - ((maxX - minX) * sc).toFloat()) / 2f
                val offY = (size.height - ((maxY - minY) * sc).toFloat()) / 2f
                fun o(i: Int) = Offset(offX + ((xs[i] - minX) * sc).toFloat(), offY + ((maxY - ys[i]) * sc).toFloat())
                val path = Path()
                pts.indices.forEach { i -> val p = o(i); if (i == 0) path.moveTo(p.x, p.y) else path.lineTo(p.x, p.y) }
                drawPath(path, accent, style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round))
                drawCircle(Color.White, radius = 4.dp.toPx(), center = o(0))
            } else {
                val arrowPath = Path().apply {
                    moveTo(size.width * 0.1f, size.height * 0.85f)
                    cubicTo(size.width * 0.3f, size.height * 0.85f, size.width * 0.3f, size.height * 0.2f,
                        size.width * 0.55f, size.height * 0.2f)
                    lineTo(size.width * 0.9f, size.height * 0.2f)
                }
                drawPath(arrowPath, accent, style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round))
            }
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.6.sp,
                color = if (series.verySharp) Cockpit.Danger else accent)
            Text(main, fontFamily = NumberFont, fontSize = 22.sp, fontWeight = FontWeight.SemiBold, color = Cockpit.Text)
            Text(where, fontSize = 13.sp, color = Cockpit.TextDim)
        }
    }
}
