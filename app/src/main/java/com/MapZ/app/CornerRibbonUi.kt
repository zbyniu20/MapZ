package com.MapZ.app

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin

/**
 * Wstęga zakrętów na telefonie (styl Szkło, bez okienek): to samo co na ekranie auta ([CarCornerRibbon]), czyli kolejne zakręty
 * trasy z łukiem w stronę skrętu, dużą cyfrą ostrości 2–6 i odległością. Najbliższy jest największy. Czerwień tylko dla klas 5–6.
 * Pionowo to rząd pod kartą manewru (najbliższy z lewej), poziomo kolumna przy prawej krawędzi (najbliższy na górze).
 * Zalecanej prędkości tu nie ma, tak samo jak w aucie.
 */
@Composable
fun CornerRibbon(corners: List<Corner>, alongM: Double, vertical: Boolean, modifier: Modifier = Modifier) {
    val list = CornerAhead.upcoming(corners, alongM)
    if (list.isEmpty()) return
    DisposableEffect(Unit) { onDispose { CurveLayout.bottomPx = 0 } }
    val nearW = if (vertical) 96.dp else 92.dp
    val nearH = if (vertical) 74.dp else 64.dp
    val farW = if (vertical) 70.dp else 64.dp
    val farH = if (vertical) 54.dp else 46.dp
    GlassTextShadowScope(glassFrameless) {
        val slots: @Composable () -> Unit = {
            list.forEachIndexed { i, c ->
                CornerSlotUi(
                    c, (c.startM - alongM).coerceAtLeast(0.0), near = i == 0,
                    modifier = Modifier.size(if (i == 0) nearW else farW, if (i == 0) nearH else farH)
                )
            }
        }
        val pos = Modifier.onGloballyPositioned { CurveLayout.bottomPx = it.boundsInWindow().bottom.toInt() }
        if (vertical) {
            Row(modifier.then(pos), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.Top) { slots() }
        } else {
            Column(modifier.then(pos), verticalArrangement = Arrangement.spacedBy(6.dp), horizontalAlignment = Alignment.End) { slots() }
        }
    }
}

/** Jeden zakręt: łuk po lewej, cyfra ostrości po prawej, odległość pod spodem. Bez tła i ramki, tylko miękka płyta pod napisami. */
@Composable
private fun CornerSlotUi(c: Corner, distM: Double, near: Boolean, modifier: Modifier) {
    val dangerous = c.severity >= 5
    val tone = if (dangerous) Cockpit.Danger else Cockpit.Accent
    val dist = formatDistanceShort(distM)
    val desc = "${if (c.left) "Lewy" else "Prawy"} zakręt, ostrość ${c.severity}, za $dist"
    Box(modifier.semantics { contentDescription = desc }.glassPlate(16.dp)) {
        Canvas(Modifier.fillMaxSize()) { drawTurnArc(c, tone, near) }
        Row(
            Modifier.fillMaxSize().padding(end = 8.dp, bottom = 14.dp),
            horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                c.severity.toString(), color = tone, fontFamily = NumberFont, style = TabularNums,
                fontSize = if (near) 34.sp else 24.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1
            )
        }
        Text(
            dist, color = Cockpit.Text, fontFamily = NumberFont, style = TabularNums,
            fontSize = if (near) 15.sp else 12.sp, fontWeight = FontWeight.Bold, maxLines = 1,
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 3.dp)
        )
    }
}

/** Łuk skrętu jak w [CarCornerRibbon]: kąt zależy od ostrości, grubość linii od klasy i od tego, czy to najbliższy zakręt. */
private fun DrawScope.drawTurnArc(c: Corner, tone: Color, near: Boolean) {
    val w = size.width; val h = size.height
    val s = if (near) 1f else 0.67f
    val iconW = w * 0.46f
    val iconH = h * 0.62f
    val x0 = w * 0.06f
    val y0 = h * 0.08f
    val sign = if (c.left) -1f else 1f
    val theta = Math.toRadians(when (c.severity) { 2 -> 40.0; 3 -> 62.0; 4 -> 88.0; 5 -> 112.0; else -> 135.0 })
    val r = iconH * 0.32f
    val l1 = iconH * 0.34f
    val sw = (2.2f + 0.95f * c.severity) * density * s
    val spanX = (r * (1 - cos(theta))).toFloat()
    val startX = x0 + iconW / 2f - sign * spanX / 2f
    val startY = y0 + iconH
    val path = Path()
    path.moveTo(startX, startY)
    path.lineTo(startX, startY - l1)
    val steps = 14
    for (i in 1..steps) {
        val t = theta * i / steps
        path.lineTo(startX + sign * (r * (1 - cos(t))).toFloat(), startY - l1 - (r * sin(t)).toFloat())
    }
    drawPath(path, tone, style = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
    // Grot na końcu łuku, w kierunku jazdy po zakręcie
    val ex = startX + sign * spanX
    val ey = startY - l1 - (r * sin(theta)).toFloat()
    val hx = sign * sin(theta).toFloat(); val hy = -cos(theta).toFloat()
    val ah = sw * 1.5f
    val head = Path()
    head.moveTo(ex + hx * ah * 1.3f, ey + hy * ah * 1.3f)
    head.lineTo(ex - hy * ah + hx * 0.1f, ey + hx * ah + hy * 0.1f)
    head.lineTo(ex + hy * ah + hx * 0.1f, ey - hx * ah + hy * 0.1f)
    head.close()
    drawPath(head, tone, style = Fill)
}
