package com.motonav.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Okna (dialogi) ekranu mapy przeniesione z MapScreen.kt. Styl Cockpit: grafitowy panel, limonkowy przycisk główny.

/** Po zakończeniu nagrywania: zapis jako GPX albo odrzucenie. */
@Composable
fun RecordingDoneDialog(
    track: List<Pair<GeoPoint, Long>>,
    onSaveGpx: () -> Unit,
    onDiscard: () -> Unit
) {
    val distM = track.zipWithNext { a, b -> Geo.distance(a.first, b.first) }.sum()
    val durationMs = if (track.size >= 2) track.last().second - track.first().second else 0L
    CockpitDialog(
        kicker = "NAGRANIE",
        title = "Przejazd nagrany",
        onDismiss = { },
        dismissOnClickOutside = false,
        actions = {
            CockpitGhostButton("Odrzuć", onDiscard, Modifier.weight(1f))
            CockpitStartButton(onClick = onSaveGpx, enabled = true, modifier = Modifier.weight(1f), label = "Zapisz GPX", icon = null)
        }
    ) {
        // Dwa kafelki jak w szczegółach przejazdu: dystans i czas jazdy dużymi cyframi
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            RecordingStat("DYSTANS", formatDistanceShort(distM), Modifier.weight(1f))
            RecordingStat("CZAS", formatDuration(durationMs), Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))
        Text(
            "Przejazd jest w menu „Przejazdy”. Zapisać go też jako plik GPX w pamięci telefonu?",
            fontSize = 15.sp, color = Cockpit.TextDim
        )
    }
}

/** Kafelek z liczbą w oknie po nagraniu: mały podpis, duża wartość. */
@Composable
private fun RecordingStat(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.clip(RoundedCornerShape(16.dp)).background(Cockpit.PanelHigh).padding(12.dp)
    ) {
        Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp, color = Cockpit.TextDim)
        Text(value, fontFamily = NumberFont, fontSize = 26.sp, fontWeight = FontWeight.Bold,
            color = Cockpit.Accent, maxLines = 1)
    }
}

/** Potwierdzenie dodania stacji wybranej na mapie w czasie nawigacji. */
@Composable
fun FuelStopConfirmDialog(
    name: String,
    onAdd: () -> Unit,
    onDismiss: () -> Unit
) {
    CockpitDialog(
        kicker = "PALIWO",
        title = "Dodać przystanek?",
        onDismiss = onDismiss,
        actions = {
            CockpitGhostButton("Anuluj", onDismiss, Modifier.weight(1f))
            CockpitStartButton(onClick = onAdd, enabled = true, modifier = Modifier.weight(1f), label = "Dodaj", icon = null)
        }
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CockpitBadge(AppIcon.Fuel)
            Spacer(Modifier.width(12.dp))
            Text(name, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = Cockpit.Text)
        }
    }
}