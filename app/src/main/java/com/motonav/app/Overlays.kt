package com.motonav.app

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.horizontalScroll
import androidx.compose.ui.unit.Dp
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalConfiguration
import android.content.res.Configuration
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// =====================================================================
// Drobne elementy
// =====================================================================

/** Okrągły przycisk na mapie (jak w Mapach Google). */
@Composable
fun MapRoundButton(
    onClick: () -> Unit,
    size: Int = 52,
    color: Color = MaterialTheme.colorScheme.surface,
    content: @Composable () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = color,
        shadowElevation = 8.dp,
        modifier = Modifier.size(size.dp)
    ) {
        Box(contentAlignment = Alignment.Center) { content() }
    }
}

/** Mały zaokrąglony przycisk z ikonką i tekstem (rząd skrótów pod wyszukiwarką). */
@Composable
fun ChipButton(
    label: String,
    icon: ImageVector? = null,
    selected: Boolean = false,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
        contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
        shadowElevation = 4.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
            }
            Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        }
    }
}

/** Dolny panel z zaokrąglonymi rogami. */
@Composable
fun BottomPanel(content: @Composable () -> Unit) {
    Surface(
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp, bottomStart = 20.dp, bottomEnd = 20.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 16.dp,
        modifier = Modifier.fillMaxWidth().enterMotion(fromBottom = true)
    ) {
        Column(modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 18.dp)) {
            // "uchwyt" jak w Mapach Google
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.width(36.dp).height(4.dp)
                ) {}
            }
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}

/** Strzałka manewru rysowana wektorowo (ostra w każdym rozmiarze). */
@Composable
fun ManeuverIcon(sign: Int, sizeDp: Int, color: Color = Color.White) {
    val px = with(LocalDensity.current) { sizeDp.dp.roundToPx() }
    val argb = android.graphics.Color.argb(
        (color.alpha * 255).toInt(), (color.red * 255).toInt(), (color.green * 255).toInt(), (color.blue * 255).toInt()
    )
    val bmp = remember(sign, px, argb) { ManeuverIcons.bitmap(sign, px, argb).asImageBitmap() }
    Image(bitmap = bmp, contentDescription = null, modifier = Modifier.size(sizeDp.dp))
}

fun arrivalClock(remainingMs: Long): String =
    SimpleDateFormat("HH:mm", Locale.forLanguageTag("pl-PL")).format(Date(System.currentTimeMillis() + remainingMs))

// =====================================================================
// 1. Przeglądanie mapy: wyszukiwarka + skróty
// =====================================================================

@Composable
fun BrowseTop(
    hasHome: Boolean,
    hasWork: Boolean,
    onMenu: () -> Unit,
    onSearch: () -> Unit,
    onHome: () -> Unit,
    onWork: () -> Unit,
    onSaved: () -> Unit,
    onRecent: () -> Unit,
    onRoundTrip: () -> Unit,
    onImportGpx: () -> Unit
) {
    Column(modifier = Modifier.statusBarsPadding().padding(horizontal = 12.dp, vertical = 8.dp).enterMotion()) {
        Surface(
            onClick = onSearch,
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 8.dp,
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onMenu) { Icon(AppIcon.Menu, contentDescription = "Menu") }
                Text(
                    "Szukaj tutaj",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        HScrollRow(spacing = 8.dp) {
            ChipButton(if (hasHome) "Dom" else "Ustaw dom", AppIcon.Home, onClick = onHome)
            ChipButton(if (hasWork) "Praca" else "Ustaw pracę", AppIcon.Star, onClick = onWork)
            ChipButton("Zapisane", AppIcon.Star, onClick = onSaved)
            ChipButton("Pętla", AppIcon.Loop, onClick = onRoundTrip)
            ChipButton("Ostatnie trasy", AppIcon.History, onClick = onRecent)
            ChipButton("Import GPX", AppIcon.Add, onClick = onImportGpx)
        }
    }
}

// =====================================================================
// 2. Karta miejsca (po wyszukaniu albo przytrzymaniu palca na mapie)
// =====================================================================

@Composable
fun PlaceCard(
    place: Place,
    distanceFromMeM: Double?,
    isFavorite: Boolean,
    hasRoute: Boolean,
    onDirections: () -> Unit,
    onStart: () -> Unit,
    onAddStop: () -> Unit,
    onToggleFavorite: () -> Unit,
    onSetHome: () -> Unit,
    onSetWork: () -> Unit,
    onClose: () -> Unit
) {
    BottomPanel {
        Row(verticalAlignment = Alignment.Top) {
            Column(modifier = Modifier.weight(1f)) {
                Text(place.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold,
                    maxLines = 2, overflow = TextOverflow.Ellipsis)
                val info = listOfNotNull(
                    distanceFromMeM?.let { formatDistanceShort(it) + " stąd" },
                    place.detail.ifBlank { null }
                ).joinToString(" · ")
                if (info.isNotBlank()) {
                    Text(info, style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2,
                        overflow = TextOverflow.Ellipsis)
                }
            }
            IconButton(onClick = onClose) { Icon(AppIcon.Close, contentDescription = "Zamknij") }
        }
        Spacer(Modifier.height(14.dp))
        HScrollRow(spacing = 8.dp) {
            Button(onClick = onDirections, shape = RoundedCornerShape(50)) {
                Text("Trasa", fontWeight = FontWeight.Bold)
            }
            OutlinedButton(onClick = onStart, shape = RoundedCornerShape(50)) {
                Icon(AppIcon.Play, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Start")
            }
            if (hasRoute) {
                OutlinedButton(onClick = onAddStop, shape = RoundedCornerShape(50)) {
                    Icon(AppIcon.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Przystanek")
                }
            }
            OutlinedButton(onClick = onToggleFavorite, shape = RoundedCornerShape(50)) {
                Icon(AppIcon.Star, contentDescription = null, modifier = Modifier.size(18.dp),
                    tint = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
                Spacer(Modifier.width(4.dp))
                Text(if (isFavorite) "Zapisano" else "Zapisz")
            }
            OutlinedButton(onClick = onSetHome, shape = RoundedCornerShape(50)) { Text("Ustaw jako dom") }
            OutlinedButton(onClick = onSetWork, shape = RoundedCornerShape(50)) { Text("Ustaw jako pracę") }
        }
    }
}

// =====================================================================
// 3. Wyznaczanie trasy (podgląd przed startem)
// =====================================================================

@Composable
fun DirectionsTop(
    waypoints: List<Waypoint>,
    profile: String,
    times: Map<String, Long>,
    avoidCount: Int,
    onBack: () -> Unit,
    onSwap: () -> Unit,
    onAddStop: () -> Unit,
    onRemove: (Int) -> Unit,
    onProfile: (String) -> Unit,
    onOptions: () -> Unit,
    movingIndex: Int? = null,
    onStartMove: (Int) -> Unit = {}
) {
    Column(modifier = Modifier.statusBarsPadding().padding(horizontal = 12.dp, vertical = 8.dp).enterMotion()) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 8.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(modifier = Modifier.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(AppIcon.Back, contentDescription = "Wróć")
                }
                Column(modifier = Modifier.weight(1f)) {
                    waypoints.take(5).forEachIndexed { i, w ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            val isLast = i == waypoints.lastIndex
                            Surface(
                                shape = CircleShape,
                                color = if (isLast) MaterialTheme.colorScheme.primary else Color.Transparent,
                                border = if (isLast) null else BorderStroke(2.dp, MaterialTheme.colorScheme.onSurfaceVariant),
                                modifier = Modifier.size(12.dp)
                            ) {}
                            Spacer(Modifier.width(10.dp))
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (movingIndex == i) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.weight(1f).padding(vertical = 3.dp),
                                onClick = { onStartMove(i) }
                            ) {
                                Text(
                                    w.label,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                            if (waypoints.size > 2) {
                                IconButton(onClick = { onRemove(i) }, modifier = Modifier.size(36.dp)) {
                                    Icon(AppIcon.Close, contentDescription = "Usuń punkt",
                                        modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                    if (waypoints.size > 5) {
                        Text("… i jeszcze ${waypoints.size - 5}", style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(start = 22.dp))
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    IconButton(onClick = onSwap) { Text("⇅", fontSize = 22.sp) }
                    IconButton(onClick = onAddStop) {
                        Icon(AppIcon.Add, contentDescription = "Dodaj przystanek")
                    }
                }
            }
        }
        movingIndex?.let {
            Text("Stuknij na mapie, gdzie ma być punkt ${it + 1}",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 6.dp))
        }
        Spacer(Modifier.height(10.dp))
        HScrollRow(spacing = 8.dp) {
            listOf("kreta", "bardzo", "auto").forEach { prof ->
                ChipButton(
                    profileLabel(prof) + (times[prof]?.let { " · " + formatDuration(it) } ?: ""),
                    selected = profile == prof, onClick = { onProfile(prof) }
                )
            }
            ChipButton(
                if (avoidCount > 0) "Opcje ($avoidCount)" else "Opcje",
                AppIcon.Settings, onClick = onOptions
            )
        }
    }
}

@Composable
fun DirectionsSheet(
    route: RouteResult?,
    profile: String,
    loading: Boolean,
    errorText: String?,
    simulate: Boolean,
    avoid: AvoidOptions,
    weather: List<WeatherPoint>,
    fuelLoading: Boolean,
    trafficNote: String? = null,
    onFuel: () -> Unit,
    onExportGpx: () -> Unit,
    onStart: () -> Unit,
    comparison: String? = null,
    loopActive: Boolean = false,
    onNewLoop: () -> Unit = {},
    onSaveLoop: () -> Unit = {}
) {
    val landscapeNow = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    BottomPanel {
        when {
            loading && route == null -> Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                Spacer(Modifier.width(12.dp))
                Text("Wyznaczam trasy…", style = MaterialTheme.typography.titleMedium)
            }
            route == null -> Text(
                errorText ?: "Dodaj cel, aby wyznaczyć trasę.",
                color = if (errorText != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
            )
            else -> {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(formatDuration(route.timeMs), style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(10.dp))
                    Text("(${formatKm(route.distanceM)})", style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                val notes = mutableListOf("Przyjazd ok. ${arrivalClock(route.timeMs)}", profileLabel(profile))
                val avoided = listOfNotNull(
                    if (avoid.highways) "autostrad" else null,
                    if (avoid.ferries) "promów" else null,
                    if (avoid.unpaved) "szutrów" else null
                )
                if (avoided.isNotEmpty()) notes.add("bez " + avoided.joinToString(", "))
                Text(notes.joinToString(" · "), style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (trafficNote != null) {
                    Text(trafficNote, style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFFF8A50), fontWeight = FontWeight.SemiBold)
                }
                if (simulate) {
                    Text("Tryb testowy: symulacja jazdy", style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary)
                }
                if (errorText != null) {
                    Text(errorText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
            }
        }
        // Pogoda na trasie (w poziomie ukryta, w pionie bez zmian)
        if (route != null && weather.isNotEmpty() && !landscapeNow) {
            Spacer(Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        weather.forEach { w ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(w.label, style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("${WeatherService.icon(w.rainChance)} ${w.temperatureC}°",
                                    style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("deszcz ${w.rainChance}% · ${w.windKmh} km/h",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                    val maxRain = weather.maxOf { it.rainChance }
                    if (maxRain >= 50) {
                        Spacer(Modifier.height(4.dp))
                        Text("Uwaga: na trasie możliwy deszcz ($maxRain%) — weź przeciwdeszczówkę",
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                    }
                }
            }
        }

        // Dodatkowe akcje: stacje paliw, eksport GPX (w poziomie ukryte, w pionie bez zmian)
        if (route != null && !landscapeNow) {
            Spacer(Modifier.height(10.dp))
            HScrollRow(spacing = 8.dp) {
                OutlinedButton(onClick = onFuel, shape = RoundedCornerShape(50)) {
                    if (fuelLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(6.dp))
                    }
                    Text("⛽ Stacje na trasie")
                }
                OutlinedButton(onClick = onExportGpx, shape = RoundedCornerShape(50)) {
                    Text("Eksport GPX")
                }
            }
        }

        if (comparison != null && route != null) {
            Spacer(Modifier.height(8.dp))
            Text("Porównanie: $comparison", style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (loopActive) {
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onNewLoop, shape = RoundedCornerShape(50)) { Text("🔄 Inna pętla") }
                OutlinedButton(onClick = onSaveLoop, shape = RoundedCornerShape(50)) { Text("⭐ Zapisz pętlę") }
            }
        }
        Spacer(Modifier.height(14.dp))
        Button(
            onClick = onStart,
            enabled = route != null && !loading,
            shape = RoundedCornerShape(50),
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            Icon(AppIcon.Play, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Start", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun RouteOptionsDialog(avoid: AvoidOptions, onChange: (AvoidOptions) -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = onDismiss) { Text("Gotowe") } },
        title = { Text("Opcje trasy") },
        text = {
            Column {
                Text("Unikaj:", style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary)
                OptionRow("Autostrad i ekspresówek", avoid.highways) { onChange(avoid.copy(highways = it)) }
                OptionRow("Promów", avoid.ferries) { onChange(avoid.copy(ferries = it)) }
                OptionRow("Dróg nieutwardzonych", avoid.unpaved) { onChange(avoid.copy(unpaved = it)) }
            }
        }
    )
}

/** Planowanie pętli (wycieczka z powrotem do startu). */
@Composable
fun RoundTripDialog(loading: Boolean, onPlan: (Int, String) -> Unit, onDismiss: () -> Unit) {
    var km by remember { mutableFloatStateOf(100f) }
    var curvy by remember { mutableStateOf("kreta") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Zaplanuj pętlę") },
        text = {
            Column {
                Text("Wycieczka z Twojej pozycji z powrotem do startu.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(14.dp))
                Text("Długość: ${km.toInt()} km", style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold)
                Slider(value = km, onValueChange = { km = it }, valueRange = 30f..300f, steps = 26)
                Spacer(Modifier.height(8.dp))
                Text("Rodzaj:", style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ChipButton("Kręta", selected = curvy == "kreta", onClick = { curvy = "kreta" })
                    ChipButton("Bardzo kręta", selected = curvy == "bardzo", onClick = { curvy = "bardzo" })
                }
                if (loading) {
                    Spacer(Modifier.height(14.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(10.dp))
                        Text("Szukam ciekawej pętli…")
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onPlan(km.toInt(), curvy) }, enabled = !loading) {
                Text("Wyznacz")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss, enabled = !loading) { Text("Anuluj") } }
    )
}

/** Lista stacji paliw wzdłuż trasy (jak w ANWB Onderweg). Stuknięcie dodaje stację jako przystanek. */
@Composable
fun FuelDialog(
    stations: List<FuelStation>,
    loading: Boolean,
    error: String?,
    alongM: Double,
    onPick: (FuelStation) -> Unit,
    onRetry: () -> Unit,
    onDismiss: () -> Unit
) {
    // Pokazujemy tylko stacje przed nami
    val ahead = stations.filter { it.distanceFromStartM >= alongM - 200 }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("⛽ Stacje na trasie") },
        text = {
            Column {
                when {
                    loading -> Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(10.dp))
                        Text("Szukam stacji wzdłuż trasy…")
                    }
                    error != null -> Column {
                        Text(error, color = MaterialTheme.colorScheme.error)
                        Spacer(Modifier.height(8.dp))
                        Button(onClick = onRetry, shape = RoundedCornerShape(50)) { Text("Spróbuj ponownie") }
                    }
                    ahead.isEmpty() -> Text("Nie znaleziono stacji w pobliżu trasy.")
                    else -> LazyColumn(modifier = Modifier.heightIn(max = 380.dp)) {
                        items(ahead) { st ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onPick(st) }
                                    .padding(vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("⛽", fontSize = 22.sp)
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(st.name, style = MaterialTheme.typography.bodyLarge,
                                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    val inKm = formatDistanceShort((st.distanceFromStartM - alongM).coerceAtLeast(0.0))
                                    Text(
                                        "za $inKm",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text("Dodaj", color = MaterialTheme.colorScheme.primary,
                                    style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Zamknij") } }
    )
}

@Composable
private fun OptionRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

// =====================================================================
// 4. Nawigacja zakręt po zakręcie
// =====================================================================

@Composable
fun NavigationOverlay(
    progress: NavProgress?,
    arrived: Boolean,
    rerouting: Boolean,
    simulate: Boolean,
    errorText: String?,
    muted: Boolean,
    following: Boolean,
    speedKmh: Int?,
    hazardText: String?,
    hazardKind: String?,
    hazardDistanceM: Double,
    onMute: () -> Unit,
    onOverview: () -> Unit,
    onRecenter: () -> Unit,
    onFuel: () -> Unit,
    onStop: () -> Unit,
    delayNote: String? = null,
    rideMode: Boolean = false,
    curveProfile: List<CurvePoint> = emptyList()
) {
    val next = progress?.nextInstruction
    val then = progress?.thenInstruction
    BoxWithConstraints(modifier = Modifier.fillMaxSize().enterMotion()) {
        val land = maxWidth > maxHeight   // telefon poziomo: karty węższe, jak w Mapach Google

        // ---------- Góra: manewr ----------
        Column(
            modifier = Modifier
                .align(if (land) Alignment.TopStart else Alignment.TopCenter)
                .statusBarsPadding()
                .padding(12.dp)
                .width(if (land) maxWidth * 0.48f else maxWidth)
        ) {
            // Zdecydowanie za szybko: ponad 20 km/h powyżej limitu
            val limitNow = progress?.speedLimitKmh
            if (!arrived && limitNow != null && speedKmh != null && speedKmh > limitNow + 20) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFFD32F2F),
                    shadowElevation = 12.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "⚠ Jedziesz zdecydowanie za szybko",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)
                    )
                }
                Spacer(Modifier.height(8.dp))
            }
            Surface(
                shape = if (then != null && !arrived)
                    RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp, bottomStart = 0.dp, bottomEnd = 0.dp)
                else RoundedCornerShape(24.dp),
                color = Color(0xFF0F5C3A), // zielony pasek manewru, jak w Mapach Google
                shadowElevation = 12.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(if (land) 10.dp else 14.dp), verticalAlignment = Alignment.CenterVertically) {
                    val iconSign = when {
                        arrived -> Sign.FINISH
                        next != null -> next.sign
                        else -> Sign.CONTINUE
                    }
                    ManeuverIcon(iconSign, if (land) 40 else 52)
                    Spacer(Modifier.width(16.dp))
                    Column {
                        when {
                            arrived -> Text("Jesteś u celu", fontSize = 26.sp,
                                fontWeight = FontWeight.Bold, color = Color.White)
                            progress == null -> Text("Szukam pozycji…", fontSize = 20.sp, color = Color.White)
                            else -> {
                                Text(formatDistanceShort(progress.distanceToNextM), fontSize = if (land) 22.sp else if (rideMode) 44.sp else 28.sp,
                                    fontWeight = FontWeight.Bold, color = Color.White)
                                Text(next?.text ?: "Jedź dalej", fontSize = if (land) 14.sp else 17.sp, color = Color(0xFFE3F2EA),
                                    maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        if (rerouting) {
                            Text("Wyznaczam nową trasę…", fontSize = 14.sp, color = Color(0xFFFFD27A))
                        }
                    }
                }
            }
            if (then != null && !arrived) {
                Surface(
                    shape = RoundedCornerShape(bottomStart = 18.dp, bottomEnd = 18.dp),
                    color = Color(0xFF0A4029),
                    shadowElevation = 12.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Potem", color = Color(0xFFE3F2EA), fontSize = 16.sp)
                        Spacer(Modifier.width(8.dp))
                        ManeuverIcon(then.sign, 26)
                    }
                }
            }

            // Ostrzeżenie: ostry zakręt, fotoradar, odcinkowy pomiar
            if (hazardText != null && !arrived) {
                Spacer(Modifier.height(8.dp))
                val (bg, icon) = when (hazardKind) {
                    "camera" -> Color(0xFFC62828) to "📷"
                    "section" -> Color(0xFF6A1B9A) to "📷"
                    "traffic" -> Color(0xFFD84315) to "🚗"
                    else -> Color(0xFFF2A900) to "⚠"
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = bg,
                    shadowElevation = 10.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(icon, fontSize = 18.sp)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            hazardText + if (hazardDistanceM > 5) " · ${formatDistanceShort(hazardDistanceM)}" else "",
                            color = if (hazardKind == "curve" || hazardKind == null) Color.Black else Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                }
            }
        }

        // ---------- Pas zakrętów (nad dolnym panelem, bez kolizji z prędkością po prawej) ----------
        CurveStrip(
            profile = curveProfile,
            speedKmh = speedKmh,
            nextCurve = progress?.nextCurve,
            distanceM = progress?.distanceToCurveM ?: 0.0,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 12.dp)
                .width(if (land) maxWidth * 0.3f else maxWidth * 0.45f)
        )

        // ---------- Prawy dół: ograniczenie i prędkość ----------
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(end = if (land) 12.dp else 16.dp, bottom = if (land) 12.dp else 130.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val limit = progress?.speedLimitKmh
            if (limit != null) {
                Surface(
                    shape = CircleShape,
                    color = Color.White,
                    border = BorderStroke(6.dp, Color(0xFFD32F2F)),
                    shadowElevation = 6.dp,
                    modifier = Modifier.size(72.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("$limit", color = Color.Black, fontSize = 28.sp, fontWeight = FontWeight.Black)
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
            if (speedKmh != null) {
                val tooFast = limit != null && speedKmh > limit + 3
                Surface(
                    shape = CircleShape,
                    color = if (tooFast) Color(0xFFD32F2F) else MaterialTheme.colorScheme.surface,
                    shadowElevation = 6.dp,
                    modifier = Modifier.size(72.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("$speedKmh", fontSize = 30.sp, fontWeight = FontWeight.Black,
                            color = if (tooFast) Color.White else MaterialTheme.colorScheme.onSurface)
                        Text("km/h", fontSize = 10.sp,
                            color = if (tooFast) Color.White else MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        // ---------- Prawa strona: wycisz i podgląd trasy ----------
        // ---------- Prawa strona: przyciski (w poziomie w rzędzie u góry, w pionie w środku) ----------
        Box(
            modifier = Modifier
                .align(if (land) Alignment.TopEnd else Alignment.CenterEnd)
                .then(if (land) Modifier.statusBarsPadding().padding(top = 8.dp) else Modifier)
                .padding(end = 12.dp)
        ) {
            NavRightButtons(
                horizontal = land, following = following, muted = muted,
                onRecenter = onRecenter, onMute = onMute, onOverview = onOverview, onFuel = onFuel
            )
        }

        // ---------- Dół: "Wyśrodkuj" + czas, dystans, przyjazd ----------
        Column(
            modifier = Modifier
                .align(if (land) Alignment.BottomStart else Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(12.dp)
                .width(if (land) maxWidth * 0.48f else maxWidth),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (!following) {
                Surface(
                    onClick = onRecenter,
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 8.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(AppIcon.Locate, contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Wyśrodkuj", fontWeight = FontWeight.SemiBold)
                    }
                }
                Spacer(Modifier.height(10.dp))
            }

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 12.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    MapRoundButton(onClick = onStop, size = 40, color = MaterialTheme.colorScheme.surfaceVariant) {
                        Icon(AppIcon.Close, contentDescription = "Zakończ nawigację")
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        if (progress != null && !arrived) {
                            Text(formatDuration(progress.remainingTimeMs),
                                fontSize = 34.sp, lineHeight = 38.sp,
                                fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onSurface)
                            Text(
                                "${formatDistanceShort(progress.remainingM)} · ${arrivalClock(progress.remainingTimeMs)}",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        } else if (arrived) {
                            Text("Dotarłeś do celu", style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold)
                        }
                        if (delayNote != null) {
                            Text(delayNote, style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFFFB066), fontWeight = FontWeight.SemiBold)
                        }
                        if (simulate) {
                            Text("Tryb testowy", style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.secondary)
                        }
                        if (errorText != null) {
                            Text(errorText, style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center,
                                maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    Spacer(Modifier.width(48.dp)) // równowaga dla przycisku po lewej
                }
            }
        }
    }
}


/** Cztery przyciski po prawej: wyśrodkuj, wycisz, podgląd trasy, stacje. Poziomo w rzędzie, pionowo w kolumnie. */
@Composable
private fun NavRightButtons(
    horizontal: Boolean,
    following: Boolean,
    muted: Boolean,
    onRecenter: () -> Unit,
    onMute: () -> Unit,
    onOverview: () -> Unit,
    onFuel: () -> Unit
) {
    val size = if (horizontal) 44 else 52
    val recenterColor = if (following) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.primaryContainer
    val content: @Composable () -> Unit = {
        MapRoundButton(onClick = onRecenter, size = size, color = recenterColor) {
            Icon(AppIcon.Locate, contentDescription = "Wyśrodkuj na mojej pozycji",
                tint = MaterialTheme.colorScheme.primary)
        }
        MapRoundButton(onClick = onMute, size = size) { Text(if (muted) "🔇" else "🔊", fontSize = 20.sp) }
        MapRoundButton(onClick = onOverview, size = size) { Text("🗺", fontSize = 20.sp) }
        MapRoundButton(onClick = onFuel, size = size) { Text("⛽", fontSize = 20.sp) }
    }
    if (horizontal) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { content() }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) { content() }
    }
}


/**
 * Poziomo przewijany rząd przycisków. Gdy ukryta jest reszta, po prawej pojawia się strzałka:
 * stuknięcie przewija dalej, a użytkownik widzi, że może przesunąć rząd.
 */
@Composable
fun HScrollRow(spacing: Dp = 8.dp, content: @Composable RowScope.() -> Unit) {
    val state = rememberScrollState()
    val scope = rememberCoroutineScope()
    Box {
        Row(
            modifier = Modifier
                .horizontalScroll(state)
                .padding(end = if (state.canScrollForward) 40.dp else 0.dp),
            horizontalArrangement = Arrangement.spacedBy(spacing),
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
        if (state.canScrollForward) {
            Surface(
                onClick = { scope.launch { state.animateScrollTo(state.value + 420) } },
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                shadowElevation = 6.dp,
                modifier = Modifier.align(Alignment.CenterEnd).size(32.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(AppIcon.ChevronRight, contentDescription = "Przewiń dalej",
                        tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}