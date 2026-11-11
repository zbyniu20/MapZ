package com.motonav.app

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable

// Okna (dialogi) ekranu mapy przeniesione z MapScreen.kt — wygląd i działanie bez zmian.

/** Po zakończeniu nagrywania: zapis jako GPX albo odrzucenie. */
@Composable
fun RecordingDoneDialog(
    track: List<Pair<GeoPoint, Long>>,
    onSaveGpx: () -> Unit,
    onDiscard: () -> Unit
) {
    val distM = track.zipWithNext { a, b -> Geo.distance(a.first, b.first) }.sum()
    val minutes = (track.last().second - track.first().second) / 60000
    AlertDialog(
        onDismissRequest = { },
        title = { Text("Przejazd nagrany") },
        text = { Text("${formatDistanceShort(distM)} · $minutes min. Przejazd jest w menu „Przejazdy”. Zapisać go też jako plik GPX w pamięci telefonu?") },
        confirmButton = { TextButton(onClick = onSaveGpx) { Text("Zapisz GPX") } },
        dismissButton = { TextButton(onClick = onDiscard) { Text("Odrzuć") } }
    )
}

/** Potwierdzenie dodania stacji wybranej na mapie w czasie nawigacji. */
@Composable
fun FuelStopConfirmDialog(
    name: String,
    onAdd: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Dodać przystanek?") },
        text = { Text(name) },
        confirmButton = { TextButton(onClick = onAdd) { Text("Dodaj") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Anuluj") } }
    )
}
