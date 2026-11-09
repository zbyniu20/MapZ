package com.motonav.app

import androidx.compose.ui.draw.clip
import androidx.compose.foundation.background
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
        shadowElevation = 3.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp),
                    tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(6.dp))
            }
            Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        }
    }
}

/** Dolny panel z zaokrąglonymi rogami. */
/** Przezroczystość paneli nad mapą: mapa prześwituje, a tekst jest nadal czytelny. */
// Panele prawie nieprzezroczyste: mapa nie prześwituje spod tekstu (wcześniej 0.78 — napisy były słabo widoczne)
const val GLASS_ALPHA = 0.97f

/** Jasny szary do drugorzędnych napisów na grafitowych panelach (dobrze czytelny, ale słabszy niż biały). */
val PanelSubText = Color(0xFFD0D5DC)

@Composable
fun BottomPanel(content: @Composable () -> Unit) {
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = Cockpit.Panel.copy(alpha = GLASS_ALPHA),
        contentColor = Cockpit.Text,   // domyślny kolor napisów: jasny, czytelny na grafitowym tle
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.10f)),
        shadowElevation = 10.dp,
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
    onImportGpx: () -> Unit,
    onDrawRoute: () -> Unit = {},
    activeCategory: PoiCategory? = null,
    onCategory: (PoiCategory) -> Unit = {},
    recent: List<Place> = emptyList(),
    onRecentPlace: (Place) -> Unit = {}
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
                Icon(AppIcon.Search, contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(end = 18.dp).size(22.dp))
            }
        }
        Spacer(Modifier.height(10.dp))
        HScrollRow(spacing = 8.dp) {
            ChipButton(if (hasHome) "Dom" else "Ustaw dom", AppIcon.Home, onClick = onHome)
            ChipButton(if (hasWork) "Praca" else "Ustaw pracę", AppIcon.Work, onClick = onWork)
            ChipButton("Zapisane", AppIcon.Star, onClick = onSaved)
            ChipButton("Pętla", AppIcon.Loop, onClick = onRoundTrip)
            ChipButton("Własna trasa", AppIcon.Route, onClick = onDrawRoute)
            ChipButton("Ostatnie trasy", AppIcon.History, onClick = onRecent)
            ChipButton("Import GPX", AppIcon.Add, onClick = onImportGpx)
        }
        // Rząd kategorii (Stacje, Restauracje…) i kafelki ostatnich wyszukiwań zostały usunięte
        // z ekranu mapy. Funkcje CategoryChips i RecentTiles zostają w projekcie, żeby łatwo je przywrócić.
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
            color = Cockpit.Panel.copy(alpha = GLASS_ALPHA),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
            shadowElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(modifier = Modifier.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(AppIcon.Back, contentDescription = "Wróć")
                }
                Column(modifier = Modifier.weight(1f)) {
                    // Przy wielu punktach (np. pętla) pokazujemy tylko start i metę, resztę po stuknięciu
                    var expanded by remember { mutableStateOf(false) }
                    val collapsedList = waypoints.size > 3 && !expanded
                    val shown = if (collapsedList) listOf(0, waypoints.lastIndex) else (0 until minOf(waypoints.size, 5)).toList()
                    shown.forEachIndexed { pos, i ->
                        val w = waypoints[i]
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
                                else Color(0xFF3A3F47).copy(alpha = 0.92f),
                                border = BorderStroke(1.dp, if (movingIndex == i) Cockpit.Accent else Color.White.copy(alpha = 0.16f)),
                                modifier = Modifier.weight(1f).padding(vertical = 3.dp),
                                onClick = { onStartMove(i) }
                            ) {
                                Text(
                                    w.label,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = Cockpit.Text
                                )
                            }
                            if (waypoints.size > 2) {
                                IconButton(onClick = { onRemove(i) }, modifier = Modifier.size(36.dp)) {
                                    Icon(AppIcon.Close, contentDescription = "Usuń punkt",
                                        modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                        if (collapsedList && pos == 0) {
                            Text(
                                "+${waypoints.size - 2} punkty pośrednie · pokaż",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(start = 22.dp, top = 2.dp, bottom = 2.dp)
                                    .clickable { expanded = true }
                            )
                        }
                    }
                    if (!collapsedList && waypoints.size > 3) {
                        Text("Zwiń punkty", style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(start = 22.dp, top = 2.dp).clickable { expanded = false })
                    }
                    if (!collapsedList && waypoints.size > 5) {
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
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            listOf("kreta", "bardzo", "auto").forEach { prof ->
                val sel = profile == prof
                Surface(
                    onClick = { onProfile(prof) },
                    shape = RoundedCornerShape(14.dp),
                    color = if (sel) Cockpit.Accent else Cockpit.Panel.copy(alpha = 0.95f),
                    border = if (sel) null else BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                    shadowElevation = 4.dp,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            profileLabel(prof).uppercase(), fontSize = 11.sp, fontWeight = FontWeight.Bold,
                            letterSpacing = 0.6.sp, maxLines = 1,
                            color = if (sel) Cockpit.OnAccent else Cockpit.TextDim
                        )
                        Text(
                            times[prof]?.let { formatDuration(it) } ?: "—",
                            fontFamily = NumberFont, fontSize = 19.sp, fontWeight = FontWeight.Bold,
                            color = if (sel) Cockpit.OnAccent else Cockpit.Text
                        )
                    }
                }
            }
            Surface(
                onClick = onOptions,
                shape = RoundedCornerShape(14.dp),
                color = Cockpit.Panel.copy(alpha = 0.95f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                shadowElevation = 4.dp,
                modifier = Modifier.size(52.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(AppIcon.Settings, contentDescription = "Opcje trasy", tint = Cockpit.Text, modifier = Modifier.size(22.dp))
                    if (avoidCount > 0) {
                        Box(
                            modifier = Modifier.align(Alignment.TopEnd).padding(5.dp).size(16.dp)
                                .clip(CircleShape).background(Cockpit.Accent),
                            contentAlignment = Alignment.Center
                        ) { Text("$avoidCount", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Cockpit.OnAccent) }
                    }
                }
            }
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
    onSaveLoop: () -> Unit = {},
    collapsed: Boolean = false,
    onToggleCollapse: () -> Unit = {},
    extra: @Composable () -> Unit = {},
    onSaveRoute: (() -> Unit)? = null
) {
    val landscapeNow = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    BottomPanel {
        if (route != null) {
            Text(
                if (collapsed) "▴ Pokaż szczegóły" else "▾ Zwiń panel",
                fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
                color = Cockpit.Accent,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().clickable { onToggleCollapse() }.padding(bottom = 6.dp)
            )
        }
        if (collapsed && route != null) {
            // Zwinięty panel: tylko czas, dystans i Start, żeby było widać trasę na mapie
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(formatDuration(route.timeMs), fontFamily = NumberFont, fontSize = 40.sp,
                        lineHeight = 42.sp, fontWeight = FontWeight.Bold, color = Cockpit.Accent)
                    Text("${formatKm(route.distanceM)} · przyjazd ${arrivalClock(route.timeMs)}",
                        fontFamily = NumberFont, fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = Cockpit.Text)
                }
                if (loopActive) {
                    OutlinedButton(onClick = onNewLoop, shape = RoundedCornerShape(50),
                        border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.35f))) {
                        Text("Inna", color = Cockpit.Text, fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(Modifier.width(8.dp))
                }
                Button(onClick = onStart, shape = RoundedCornerShape(50)) {
                    Icon(AppIcon.Play, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Start")
                }
            }
            return@BottomPanel
        }
        when {
            loading && route == null -> Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                Spacer(Modifier.width(12.dp))
                Text("Wyznaczam trasy…", style = MaterialTheme.typography.titleMedium, color = Cockpit.Text)
            }
            route == null -> Text(
                errorText ?: "Dodaj cel, aby wyznaczyć trasę.",
                color = if (errorText != null) Color(0xFFFF8A7F) else Cockpit.Text, fontSize = 16.sp
            )
            else -> {
                Text(formatDuration(route.timeMs), fontFamily = NumberFont, fontSize = 50.sp,
                    fontWeight = FontWeight.Bold, lineHeight = 52.sp, color = Cockpit.Text)
                val notes = mutableListOf(formatKm(route.distanceM), "przyjazd ${arrivalClock(route.timeMs)}", profileLabel(profile))
                val avoided = listOfNotNull(
                    if (avoid.highways) "autostrad" else null,
                    if (avoid.ferries) "promów" else null,
                    if (avoid.unpaved) "szutrów" else null
                )
                if (avoided.isNotEmpty()) notes.add("bez " + avoided.joinToString(", "))
                Text(notes.joinToString(" · "), fontFamily = NumberFont, fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold, color = Cockpit.Text)
                if (trafficNote != null) {
                    Text(trafficNote, style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFFF8A50), fontWeight = FontWeight.SemiBold)
                }
                if (simulate) {
                    Text("Tryb testowy: symulacja jazdy", fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                        color = Cockpit.Accent)
                }
                if (errorText != null) {
                    Text(errorText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFFFF8A7F))
                }
            }
        }
        // Pogoda na trasie (w poziomie ukryta, w pionie bez zmian)
        if (route != null && weather.isNotEmpty() && !landscapeNow) {
            Spacer(Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF2A2F37),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.10f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        weather.forEach { w ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(w.label, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = PanelSubText)
                                Text("${WeatherService.icon(w.rainChance)} ${w.temperatureC}°",
                                    fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Cockpit.Text)
                                Text("deszcz ${w.rainChance}% · ${w.windKmh} km/h",
                                    fontSize = 13.sp, fontWeight = FontWeight.Medium, color = PanelSubText)
                            }
                        }
                    }
                    val maxRain = weather.maxOf { it.rainChance }
                    if (maxRain >= 50) {
                        Spacer(Modifier.height(4.dp))
                        Text("Uwaga: na trasie możliwy deszcz ($maxRain%) — weź przeciwdeszczówkę",
                            fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFFFFB74D))
                    }
                }
            }
        }

        // Dodatkowe akcje: stacje paliw, eksport GPX (w poziomie ukryte, w pionie bez zmian)
        if (route != null && !landscapeNow) {
            Spacer(Modifier.height(10.dp))
            HScrollRow(spacing = 8.dp) {
                OutlinedButton(onClick = onFuel, shape = RoundedCornerShape(50),
                    border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.35f))) {
                    if (fuelLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(6.dp))
                    }
                    Text("⛽ Stacje na trasie", color = Cockpit.Text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                }
                OutlinedButton(onClick = onExportGpx, shape = RoundedCornerShape(50),
                    border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.35f))) {
                    Text("Eksport GPX", color = Cockpit.Text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        if (comparison != null && route != null) {
            Spacer(Modifier.height(8.dp))
            Text("Krętość wariantów: $comparison", fontSize = 14.sp, fontWeight = FontWeight.Medium,
                color = PanelSubText)
        }
        if (route != null) extra()
        if (loopActive) {
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onNewLoop, shape = RoundedCornerShape(50),
                    border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.35f))) {
                    Text("🔄 Inna pętla", color = Cockpit.Text, fontWeight = FontWeight.SemiBold)
                }
                OutlinedButton(onClick = onSaveLoop, shape = RoundedCornerShape(50),
                    border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.35f))) {
                    Text("⭐ Zapisz pętlę", color = Cockpit.Text, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = onStart,
                enabled = route != null && !loading,
                shape = RoundedCornerShape(50),
                modifier = Modifier.weight(2f).height(56.dp)
            ) {
                Icon(AppIcon.Play, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Start", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            if (onSaveRoute != null && route != null) {
                OutlinedButton(
                    onClick = onSaveRoute,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.35f)),
                    modifier = Modifier.weight(1f).height(56.dp)
                ) { Text("Zapisz", color = Cockpit.Text, fontWeight = FontWeight.Bold, fontSize = 17.sp) }
            }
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
    curveProfile: List<CurvePoint> = emptyList(),
    night: Boolean = false,
    recording: Boolean = false,
    recordedM: Double = 0.0,
    onRecord: () -> Unit = {},
    curveSeries: CurveSeries? = null,
    altitudeM: Double? = null,
    lanes: List<Lane>? = null,
    altSavingMin: Int? = null,
    onAcceptAlt: () -> Unit = {},
    onDismissAlt: () -> Unit = {},
    onPanelHeight: (Int) -> Unit = {},
    classic: Boolean = false
) {
    if (classic) {
        ClassicNavigationOverlay(
            progress = progress, arrived = arrived, rerouting = rerouting, simulate = simulate,
            errorText = errorText, muted = muted, following = following, speedKmh = speedKmh,
            hazardText = hazardText, hazardKind = hazardKind, hazardDistanceM = hazardDistanceM,
            onMute = onMute, onOverview = onOverview, onRecenter = onRecenter, onFuel = onFuel,
            onStop = onStop, delayNote = delayNote, rideMode = rideMode,
            curveProfile = curveProfile, night = night,
            recording = recording, recordedM = recordedM, onRecord = onRecord,
            curveSeries = curveSeries, altitudeM = altitudeM,
            lanes = lanes, altSavingMin = altSavingMin, onAcceptAlt = onAcceptAlt, onDismissAlt = onDismissAlt
        )
        return
    }
    GmNavigationOverlay(
        progress = progress, arrived = arrived, rerouting = rerouting, simulate = simulate,
        errorText = errorText, muted = muted, following = following, speedKmh = speedKmh,
        hazardText = hazardText, hazardKind = hazardKind, hazardDistanceM = hazardDistanceM,
        onMute = onMute, onOverview = onOverview, onRecenter = onRecenter, onFuel = onFuel,
        onStop = onStop, delayNote = delayNote, rideMode = rideMode,
        curveProfile = curveProfile, night = night,
        recording = recording, recordedM = recordedM, onRecord = onRecord,
        curveSeries = curveSeries, altitudeM = altitudeM,
        lanes = lanes, altSavingMin = altSavingMin, onAcceptAlt = onAcceptAlt, onDismissAlt = onDismissAlt,
        onPanelHeight = onPanelHeight
    )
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


/** Pasek trybu „Własna trasa”: stuknięcia w mapę dodają kolejne punkty. */
@Composable
fun DrawRouteBar(count: Int, onUndo: () -> Unit, onClear: () -> Unit, onDone: () -> Unit, onCancel: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 8.dp,
        modifier = Modifier.statusBarsPadding().padding(horizontal = 12.dp, vertical = 8.dp).fillMaxWidth().enterMotion()
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onCancel) { Icon(AppIcon.Back, contentDescription = "Anuluj") }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Własna trasa", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        if (count == 0) "Stuknij mapę, żeby dodać punkt startu"
                        else "Punkty: $count · stuknij mapę, żeby dodać kolejny",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onUndo, enabled = count > 0, shape = RoundedCornerShape(50)) { Text("Cofnij") }
                OutlinedButton(onClick = onClear, enabled = count > 0, shape = RoundedCornerShape(50)) { Text("Wyczyść") }
                Spacer(Modifier.weight(1f))
                Button(onClick = onDone, enabled = count >= 2, shape = RoundedCornerShape(50)) { Text("Gotowe") }
            }
        }
    }
}