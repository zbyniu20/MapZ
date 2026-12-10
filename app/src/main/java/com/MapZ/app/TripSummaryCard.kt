package com.MapZ.app

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Podsumowanie po dojechaniu: dystans, czas, średnia prędkość, krętość i eksport GPX.
 * Duża karta przy dolnej krawędzi (czytelna z daleka, po zatrzymaniu), górna część mapy zostaje widoczna.
 */
@Composable
fun TripSummaryCard(
    trip: NavSession.TripSummary,
    onExportGpx: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = CockpitShape.Card,
        color = Cockpit.Panel,
        border = BorderStroke(1.dp, Cockpit.Line),
        shadowElevation = 8.dp,
        modifier = modifier.widthIn(max = 460.dp).fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(start = 20.dp, end = 8.dp, top = 10.dp, bottom = 18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("DOJECHANO", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.5.sp,
                        color = Cockpit.TextDim)
                    Text(trip.destination, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Cockpit.Text,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                IconButton(onClick = onClose) {
                    Icon(AppIcon.Close, contentDescription = "Zamknij podsumowanie", tint = Cockpit.Text,
                        modifier = Modifier.size(26.dp))
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(24.dp), modifier = Modifier.padding(end = 12.dp)) {
                Stat("DYSTANS", formatDistanceShort(trip.distanceM))
                Stat("CZAS", formatDuration(trip.durationMs))
                Stat("ŚREDNIA", "${trip.avgKmh} km/h")
            }
            Spacer(Modifier.height(6.dp))
            Text(trip.curvesText, fontSize = 16.sp, fontWeight = FontWeight.Medium, color = Cockpit.TextDim, modifier = Modifier.padding(end = 12.dp))
            Spacer(Modifier.height(14.dp))
            CockpitOutlineButton(onClick = onExportGpx) {
                Text("Eksportuj GPX")
            }
        }
    }
}

@Composable
private fun Stat(label: String, value: String) {
    Column {
        Text(label, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp, color = Cockpit.TextDim)
        Text(value, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Cockpit.Text, maxLines = 1, style = TabularNums)
    }
}
