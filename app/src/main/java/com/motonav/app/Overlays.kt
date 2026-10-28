package com.motonav.app

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
        modifier = Modifier.fillMaxWidth()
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
    Column(modifier = Modifier.statusBarsPadding().padding(horizontal = 12.dp, vertical = 8.dp)) {
        Surface(
            onClick = onSearch,
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 8.dp,
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onMenu) { Icon(Icons.Filled.Menu, contentDescription = "Menu") }
                Text(
                    "Szukaj tutaj",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(end = 10.dp).size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("M", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ChipButton(if (hasHome) "Dom" else "Ustaw dom", Icons.Filled.Home, onClick = onHome)
            ChipButton(if (hasWork) "Praca" else "Ustaw pracę", Icons.Filled.Star, onClick = onWork)
            ChipButton("Zapisane", Icons.Filled.Star, onClick = onSaved)
            ChipButton("Pętla", Icons.Filled.Refresh, onClick = onRoundTrip)
            ChipButton("Ostatnie trasy", Icons.Filled.DateRange, onClick = onRecent)
            ChipButton("Import GPX", Icons.Filled.Add, onClick = onImportGpx)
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
            IconButton(onClick = onClose) { Icon(Icons.Filled.Close, contentDescription = "Zamknij") }
        }
        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(onClick = onDirections, shape = RoundedCornerShape(50)) {
                Text("Trasa", fontWeight = FontWeight.Bold)
            }
            OutlinedButton(onClick = onStart, shape = RoundedCornerShape(50)) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Start")
            }
            if (hasRoute) {
                OutlinedButton(onClick = onAddStop, shape = RoundedCornerShape(50)) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Przystanek")
                }
            }
            OutlinedButton(onClick = onToggleFavorite, shape = RoundedCornerShape(50)) {
                Icon(Icons.Filled.Star, contentDescription = null, modifier = Modifier.size(18.dp),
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
    onOptions: () -> Unit
) {
    Column(modifier = Modifier.statusBarsPadding().padding(horizontal = 12.dp, vertical = 8.dp)) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 8.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(modifier = Modifier.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Wróć")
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
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.weight(1f).padding(vertical = 3.dp)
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
                                    Icon(Icons.Filled.Close, contentDescription = "Usuń punkt",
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
                        Icon(Icons.Filled.Add, contentDescription = "Dodaj przystanek")
                    }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("kreta", "bardzo", "auto").forEach { prof ->
                ChipButton(
                    profileLabel(prof) + (times[prof]?.let { " · " + formatDuration(it) } ?: ""),
                    selected = profile == prof, onClick = { onProfile(prof) }
                )
            }
            ChipButton(
                if (avoidCount > 0) "Opcje ($avoidCount)" else "Opcje",
                Icons.Filled.Settings, onClick = onOptions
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
    onStart: () -> Unit
) {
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
        // Pogoda na trasie
        if (route != null && weather.isNotEmpty()) {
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

        // Dodatkowe akcje: stacje paliw, eksport GPX
        if (route != null) {
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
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

        Spacer(Modifier.height(14.dp))
        Button(
            onClick = onStart,
            enabled = route != null && !loading,
            shape = RoundedCornerShape(50),
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            Icon(Icons.Filled.PlayArrow, contentDescription = null)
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
    prices: FuelPrices?,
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
                if (prices != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("Średnia cena w Holandii (CBS)", style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                "Euro95 ${FuelPriceService.format(prices.euro95)} · Diesel ${FuelPriceService.format(prices.diesel)}",
                                style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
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
                                        "za $inKm" + if (st.budgetBrand) " · zwykle taniej niż średnia" else "",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (st.budgetBrand) Color(0xFF4CAF50) else MaterialTheme.colorScheme.onSurfaceVariant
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
    onStop: () -> Unit
) {
    val next = progress?.nextInstruction
    val then = progress?.thenInstruction
    Box(modifier = Modifier.fillMaxSize()) {

        // ---------- Góra: manewr ----------
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(12.dp)
                .fillMaxWidth()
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
                Row(modifier = Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                    val iconSign = when {
                        arrived -> Sign.FINISH
                        next != null -> next.sign
                        else -> Sign.CONTINUE
                    }
                    ManeuverIcon(iconSign, 64)
                    Spacer(Modifier.width(16.dp))
                    Column {
                        when {
                            arrived -> Text("Jesteś u celu", fontSize = 26.sp,
                                fontWeight = FontWeight.Bold, color = Color.White)
                            progress == null -> Text("Szukam pozycji…", fontSize = 20.sp, color = Color.White)
                            else -> {
                                Text(formatDistanceShort(progress.distanceToNextM), fontSize = 32.sp,
                                    fontWeight = FontWeight.Bold, color = Color.White)
                                Text(next?.text ?: "Jedź dalej", fontSize = 18.sp, color = Color(0xFFE3F2EA),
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

        // ---------- Prawy dół: ograniczenie i prędkość ----------
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(end = 16.dp, bottom = 130.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val limit = progress?.speedLimitKmh
            if (limit != null) {
                Surface(
                    shape = CircleShape,
                    color = Color.White,
                    border = BorderStroke(6.dp, Color(0xFFD32F2F)),
                    shadowElevation = 6.dp,
                    modifier = Modifier.size(64.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("$limit", color = Color.Black, fontSize = 22.sp, fontWeight = FontWeight.Bold)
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
                    modifier = Modifier.size(64.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("$speedKmh", fontSize = 22.sp, fontWeight = FontWeight.Bold,
                            color = if (tooFast) Color.White else MaterialTheme.colorScheme.onSurface)
                        Text("km/h", fontSize = 10.sp,
                            color = if (tooFast) Color.White else MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        // ---------- Prawa strona: wycisz i podgląd trasy ----------
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MapRoundButton(onClick = onMute) { Text(if (muted) "🔇" else "🔊", fontSize = 22.sp) }
            MapRoundButton(onClick = onOverview) { Text("🗺", fontSize = 22.sp) }
            MapRoundButton(onClick = onFuel) { Text("⛽", fontSize = 22.sp) }
        }

        // ---------- Dół: "Wyśrodkuj" + czas, dystans, przyjazd ----------
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(12.dp)
                .fillMaxWidth(),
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
                        Icon(Icons.Filled.LocationOn, contentDescription = null,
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
                Row(modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    MapRoundButton(onClick = onStop, size = 48, color = MaterialTheme.colorScheme.surfaceVariant) {
                        Icon(Icons.Filled.Close, contentDescription = "Zakończ nawigację")
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        if (progress != null && !arrived) {
                            Text(formatDuration(progress.remainingTimeMs),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text(
                                "${formatDistanceShort(progress.remainingM)} · ${arrivalClock(progress.remainingTimeMs)}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else if (arrived) {
                            Text("Dotarłeś do celu", style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold)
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
                    Spacer(Modifier.width(62.dp)) // równowaga dla przycisku po lewej
                }
            }
        }
    }
}