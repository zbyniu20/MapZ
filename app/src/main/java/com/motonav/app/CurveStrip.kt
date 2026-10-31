package com.motonav.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
 * Wskazanie zakrętu ok. 500 m przed nim: duża, kontrastowa karta.
 * - żółta ramka i strzałka kierunku,
 * - opis zakrętu i odległość,
 * - znak zalecanej prędkości w stylu tabliczki drogowej (czerwona obwódka).
 * Gdy jedziesz powyżej zalecanej prędkości, znak zmienia się na czerwony.
 */
@Composable
fun CurveStrip(
    profile: List<CurvePoint>,
    speedKmh: Int?,
    nextCurve: Curve?,
    distanceM: Double,
    modifier: Modifier = Modifier
) {
    if (nextCurve == null || distanceM > 500.0 || profile.size < 2) return

    // Zalecana prędkość na odcinku zakrętu: najniższa wartość w tym miejscu
    val rec = profile
        .filter { it.alongM >= nextCurve.startAlongM - 20.0 && it.alongM <= nextCurve.endAlongM }
        .minOfOrNull { it.recKmh }
        ?: profile.first().recKmh
    val recInt = rec.toInt()
    val over = speedKmh != null && speedKmh > recInt + 3

    val left = nextCurve.direction < 0
    val arrow = if (left) "\u21B0" else "\u21B1"
    val side = if (left) "w lewo" else "w prawo"
    val title = if (nextCurve.verySharp) "Bardzo ostry zakręt $side" else "Ostry zakręt $side"
    val dist = ((distanceM / 50.0).toInt() * 50).coerceAtLeast(50)
    val yellow = Color(0xFFFFD600)
    val signBg = if (over) Color(0xFFD32F2F) else Color.White
    val signFg = if (over) Color.White else Color.Black

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Color.Black)
            .border(3.dp, yellow, RoundedCornerShape(20.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(arrow, fontSize = 52.sp, fontWeight = FontWeight.Bold, color = yellow)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text("za $dist m", fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = yellow)
        }
        Spacer(Modifier.width(12.dp))
        // Znak zalecanej prędkości w stylu tabliczki drogowej
        Column(
            modifier = Modifier
                .size(84.dp)
                .clip(CircleShape)
                .background(signBg)
                .border(6.dp, Color(0xFFD32F2F), CircleShape),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("ZALEC.", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = signFg)
            Text("$recInt", fontSize = 30.sp, fontWeight = FontWeight.Black, color = signFg)
            Text("km/h", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = signFg)
        }
    }
}
