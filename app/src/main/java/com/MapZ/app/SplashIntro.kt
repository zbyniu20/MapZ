package com.MapZ.app

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Ekran powitalny MapZ (ok. 1,6 s): kręta droga rysuje się od dołu do góry ze świecącą „głowicą”,
 * na końcu pojawia się strzałka nawigacji z falą świetlną, a pod spodem napis „MapZ”.
 * Tło ma delikatną limonkową poświatę, a u dołu cienki pasek postępu.
 * W tym czasie pod spodem ładuje się mapa, więc po zniknięciu ekranu jest już gotowa.
 * Wszystkie animacje są czytane dopiero w fazie rysowania, więc nie wywołują ponownego składania.
 */
@Composable
fun SplashIntro(onFinished: () -> Unit) {
    // Splash zawsze ciemny (jak okno startowe Androida), niezależnie od wyglądu paneli
    // Kolor drogi i poświaty: limonka (Klasyczny) albo bursztyn (styl Bursztyn)
    val lime = if (CockpitMode.amber) androidx.compose.ui.graphics.Color(0xFFF6B53C) else androidx.compose.ui.graphics.Color(0xFFA8DD24)
    val bg = if (CockpitMode.amber) androidx.compose.ui.graphics.Color(0xFF0C0F14) else androidx.compose.ui.graphics.Color(0xFF0E1115)
    val road = remember { Animatable(0f) }     // ile drogi jest narysowane (0..1)
    val arrow = remember { Animatable(0f) }    // pojawienie się strzałki
    val title = remember { Animatable(0f) }    // pojawienie się napisu
    val pulse = remember { Animatable(0f) }    // fala świetlna wokół strzałki
    val progress = remember { Animatable(0f) } // pasek postępu u dołu

    LaunchedEffect(Unit) {
        launch { road.animateTo(1f, tween(750, easing = FastOutSlowInEasing)) }
        launch { delay(600); arrow.animateTo(1f, tween(320, easing = FastOutSlowInEasing)) }
        launch { delay(760); pulse.animateTo(1f, tween(620, easing = FastOutSlowInEasing)) }
        launch { delay(700); title.animateTo(1f, tween(450, easing = FastOutSlowInEasing)) }
        launch { progress.animateTo(1f, tween(1550, easing = LinearEasing)) }
        delay(1600)
        onFinished()
    }

    // Kształt drogi i strzałki w układzie 108 × 108 (ten sam co w ikonie aplikacji)
    val roadPath = remember {
        Path().apply {
            moveTo(42f, 84f)
            cubicTo(33f, 71f, 45f, 65f, 55f, 61f)
            cubicTo(67f, 56f, 66f, 50f, 66f, 42f)
        }
    }
    val arrowPath = remember {
        Path().apply {
            moveTo(66f, 19f)
            lineTo(75f, 37f)
            lineTo(66f, 32f)
            lineTo(57f, 37f)
            close()
        }
    }
    val measure = remember { PathMeasure().apply { setPath(roadPath, false) } }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
            .drawBehind {
                // Limonkowa poświata za logo (rośnie razem z drogą) i cienki pasek postępu u dołu
                drawRect(
                    Brush.radialGradient(
                        colors = listOf(lime.copy(alpha = 0.17f * road.value), Color.Transparent),
                        center = Offset(size.width / 2f, size.height * 0.44f),
                        radius = size.minDimension * 0.8f
                    )
                )
                val barW = size.width * 0.32f
                val barH = 3.dp.toPx()
                val left = (size.width - barW) / 2f
                val top = size.height - 56.dp.toPx()
                drawRoundRect(Color.White.copy(alpha = 0.08f), Offset(left, top), Size(barW, barH), CornerRadius(barH))
                drawRoundRect(lime.copy(alpha = 0.85f), Offset(left, top), Size(barW * progress.value, barH), CornerRadius(barH))
            },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Canvas(modifier = Modifier.size(168.dp)) {
                val k = size.minDimension / 108f
                scale(k, k, pivot = Offset.Zero) {
                    // Część drogi narysowana do tej pory: poświata, linia, przerywana oś
                    val part = Path()
                    measure.getSegment(0f, measure.length * road.value, part, true)
                    drawPath(part, lime.copy(alpha = 0.10f), style = Stroke(width = 24f, cap = StrokeCap.Round))
                    drawPath(part, lime.copy(alpha = 0.22f), style = Stroke(width = 15f, cap = StrokeCap.Round))
                    drawPath(part, lime, style = Stroke(width = 8.5f, cap = StrokeCap.Round))
                    drawPath(
                        part, bg,
                        style = Stroke(width = 1.6f, cap = StrokeCap.Round,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(3.2f, 3.6f), 0f))
                    )
                    val a = arrow.value
                    // Świecąca głowica na końcu rysowanej drogi (gaśnie, gdy pojawia się strzałka)
                    if (road.value in 0.02f..0.999f) {
                        val head = measure.getPosition(measure.length * road.value)
                        val fade = 1f - a
                        drawCircle(lime.copy(alpha = 0.30f * fade), 9f, head)
                        drawCircle(Color.White.copy(alpha = 0.9f * fade), 3f, head)
                    }
                    // Strzałka nawigacji: „wyskakuje” na końcu drogi
                    if (a > 0f) {
                        scale(0.6f + 0.4f * a, 0.6f + 0.4f * a, pivot = Offset(66f, 30f)) {
                            drawPath(arrowPath, Color.White.copy(alpha = a))
                            drawPath(arrowPath, Color.White.copy(alpha = a), style = Stroke(width = 1.5f))
                        }
                    }
                    // Fala świetlna rozchodząca się od strzałki
                    val p = pulse.value
                    if (p > 0f && p < 1f) {
                        drawCircle(
                            lime.copy(alpha = 0.55f * (1f - p)), radius = 6f + 30f * p,
                            center = Offset(66f, 30f), style = Stroke(width = 1.8f)
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.graphicsLayer {
                    alpha = title.value
                    translationY = (1f - title.value) * 24.dp.toPx()
                }
            ) {
                Text("MapZ", color = Color.White, fontFamily = NumberFont, fontSize = 56.sp,
                    fontWeight = FontWeight.Bold, lineHeight = 58.sp,
                    style = TextStyle(shadow = Shadow(lime.copy(alpha = 0.40f), blurRadius = 32f)))
                Text("KRĘTE TRASY MOTOCYKLOWE", color = Color(0xFFA9AEB5), fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold, letterSpacing = 2.sp)
            }
        }
    }
}