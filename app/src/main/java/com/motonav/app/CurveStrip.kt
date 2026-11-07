package com.motonav.app

import androidx.compose.foundation.background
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
    val description: String       // opis pojedynczego zakrętu
) {
    fun title(): String =
        if (count == 1) description.replaceFirstChar { it.uppercase() } else "Seria zakrętów ($count)"

    fun spoken(): String = when {
        count == 1 -> description.replaceFirstChar { it.uppercase() }
        verySharp -> "Seria zakrętów, w tym bardzo ostre"
        else -> "Seria zakrętów"
    }
}

/** Karta pod kartą manewru: ostrzeżenie o zakręcie albo serii zakrętów i odległość do nich. */
@Composable
fun CurveStrip(series: CurveSeries, speedKmh: Int?, modifier: Modifier = Modifier) {
    val yellow = Color(0xFFFFD600)
    val arrow = if (series.firstLeft) "\u21B0" else "\u21B1"
    val where = if (series.distanceM <= 20.0) "teraz"
    else "za ${((series.distanceM / 50.0).toInt() * 50).coerceAtLeast(50)} m"
    val sub = if (series.count > 1) "$where · odcinek ${formatDistanceShort(series.lengthM)}" else where

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xF2000000))
            .border(3.dp, yellow, RoundedCornerShape(20.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(arrow, fontSize = 40.sp, fontWeight = FontWeight.Bold, color = yellow)
            if (series.count > 1) {
                Text("×${series.count}", fontSize = 14.sp, fontWeight = FontWeight.Black, color = yellow)
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(series.title(), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text(sub, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = yellow)
        }
    }
}