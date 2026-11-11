package com.motonav.app

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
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
    val minutes = (track.last().second - track.first().second) / 60000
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
        Text("${formatDistanceShort(distM)} · $minutes min", fontSize = 20.sp, color = Cockpit.Text)
        Spacer(Modifier.height(8.dp))
        Text(
            "Przejazd jest w menu „Przejazdy”. Zapisać go też jako plik GPX w pamięci telefonu?",
            fontSize = 15.sp, color = Cockpit.TextDim
        )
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
        Text(name, fontSize = 18.sp, color = Cockpit.Text)
    }
}
