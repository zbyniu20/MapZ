package com.MapZ.app

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
 * Mała karta w rogu mapy, bo nic nie ma zasłaniać całej mapy.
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
        modifier = modifier.widthIn(max = 300.dp)
    ) {
        Column(modifier = Modifier.padding(start = 14.dp, end = 4.dp, top = 6.dp, bottom = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("DOJECHANO", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp,
                        color = Cockpit.TextDim)
                    Text(trip.destination, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Cockpit.Text,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                IconButton(onClick = onClose) {
                    Icon(AppIcon.Close, contentDescription = "Zamknij podsumowanie", tint = Cockpit.Text,
                        modifier = Modifier.size(20.dp))
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.padding(end = 10.dp)) {
                Stat("DYSTANS", formatDistanceShort(trip.distanceM))
                Stat("CZAS", formatDuration(trip.durationMs))
                Stat("ŚREDNIA", "${trip.avgKmh} km/h")
            }
            Spacer(Modifier.height(6.dp))
            Text(trip.curvesText, fontSize = 13.sp, color = Cockpit.TextDim, modifier = Modifier.padding(end = 10.dp))
            Spacer(Modifier.height(10.dp))
            CockpitOutlineButton(onClick = onExportGpx) {
                Text("Eksportuj GPX")
            }
        }
    }
}

@Composable
private fun Stat(label: String, value: String) {
    Column {
        Text(label, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp, color = Cockpit.TextDim)
        Text(value, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Cockpit.Text, maxLines = 1)
    }
}
