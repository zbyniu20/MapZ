package com.motonav.app

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// =====================================================================
// Ekran startowy: kategorie i ostatnie cele
// =====================================================================

/** Przyciski kategorii pod paskiem wyszukiwania. */
@Composable
fun CategoryChips(active: PoiCategory?, onCategory: (PoiCategory) -> Unit) {
    HScrollRow(spacing = 8.dp) {
        PoiCategory.values().forEach { cat ->
            ChipButton("${cat.icon} ${cat.label}", null, selected = active == cat, onClick = { onCategory(cat) })
        }
    }
}

/** Do 3 ostatnich celów jako szybkie kafelki. */
@Composable
fun RecentTiles(recent: List<Place>, onPick: (Place) -> Unit) {
    if (recent.isEmpty()) return
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        recent.take(3).forEach { p ->
            Surface(
                onClick = { onPick(p) },
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 3.dp,
                modifier = Modifier.weight(1f)
            ) {
                Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(AppIcon.History, contentDescription = null, modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(6.dp))
                    Text(p.name, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

/** Lista miejsc z wybranej kategorii (dolny panel). */
@Composable
fun PoiPanel(
    category: PoiCategory,
    places: List<Place>,
    loading: Boolean,
    error: String?,
    from: GeoPoint?,
    onPick: (Place) -> Unit,
    onClose: () -> Unit
) {
    BottomPanel {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("${category.icon} ${category.label} w pobliżu", style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            IconButton(onClick = onClose) { Icon(AppIcon.Close, contentDescription = "Zamknij") }
        }
        when {
            loading && places.isEmpty() -> Row(modifier = Modifier.padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                Spacer(Modifier.width(12.dp))
                Text("Szukam w pobliżu…")
            }
            error != null -> Text(error, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(vertical = 8.dp))
            places.isEmpty() -> Text("Nic nie znaleziono w promieniu 10 km.",
                color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(vertical = 8.dp))
            else -> LazyColumn(modifier = Modifier.heightIn(max = 260.dp)) {
                if (loading) {
                    item {
                        Text("Uzupełniam wyniki…", style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(bottom = 4.dp))
                    }
                }
                items(places) { p ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { onPick(p) }.padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(p.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold,
                                maxLines = 1, overflow = TextOverflow.Ellipsis)
                            if (p.detail.isNotBlank()) {
                                Text(p.detail, style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        if (from != null) {
                            Text(formatDistanceShort(Geo.distance(from, p.point)), style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(start = 8.dp))
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                }
            }
        }
    }
}

// =====================================================================
// Podgląd trasy: krętość, profil wysokości, zapis do biblioteki
// =====================================================================

@Composable
fun ElevationChart(profile: List<Pair<Double, Double>>, modifier: Modifier = Modifier) {
    if (profile.size < 2) return
    val line = MaterialTheme.colorScheme.primary
    val fill = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
    val minH = profile.minOf { it.second }
    val maxH = profile.maxOf { it.second }
    val maxX = profile.last().first.coerceAtLeast(1.0)
    Column(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxWidth().height(64.dp)) {
            val range = (maxH - minH).coerceAtLeast(10.0)
            fun x(d: Double) = (d / maxX * size.width).toFloat()
            fun y(h: Double) = (size.height - (h - minH) / range * size.height * 0.9 - size.height * 0.05).toFloat()
            val path = Path()
            profile.forEachIndexed { i, (d, h) -> if (i == 0) path.moveTo(x(d), y(h)) else path.lineTo(x(d), y(h)) }
            val area = Path().apply {
                addPath(path)
                lineTo(size.width, size.height)
                lineTo(0f, size.height)
                close()
            }
            drawPath(area, fill)
            drawPath(path, line, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))
        }
        Row {
            Text("${Math.round(minH)}–${Math.round(maxH)} m n.p.m.", style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
            val (gain, loss) = climbOf(profile)
            Text("↗ ${Math.round(gain)} m   ↘ ${Math.round(loss)} m", style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** Dodatkowe informacje w panelu trasy. */
@Composable
fun RouteExtras(curv: Curviness?, elevation: List<Pair<Double, Double>>, onSave: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
        if (curv != null) {
            Text(
                "Krętość ${curvinessDots(curv.score)}  ·  ${curv.percent}% krętych odcinków",
                style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
        }
        if (elevation.size >= 2) {
            Spacer(Modifier.height(6.dp))
            ElevationChart(elevation)
        }
        Spacer(Modifier.height(6.dp))
        OutlinedButton(onClick = onSave, shape = RoundedCornerShape(50)) {
            Icon(AppIcon.Star, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text("Zapisz w Moich trasach")
        }
    }
}

@Composable
fun SaveRouteDialog(defaultName: String, folders: List<String>, onSave: (String, String) -> Unit, onDismiss: () -> Unit) {
    var name by remember { mutableStateOf(defaultName) }
    var folder by remember { mutableStateOf(folders.firstOrNull() ?: "") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Zapisz trasę") },
        text = {
            Column {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nazwa") },
                    singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = folder, onValueChange = { folder = it }, label = { Text("Folder (np. Weekend)") },
                    singleLine = true, modifier = Modifier.fillMaxWidth())
                if (folders.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    HScrollRow(spacing = 6.dp) {
                        folders.forEach { f -> ChipButton(f, null, selected = folder == f, onClick = { folder = f }) }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(name.ifBlank { defaultName }, folder.trim()) }) { Text("Zapisz") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Anuluj") } }
    )
}

/** Miniatura kształtu trasy. */
@Composable
fun RouteThumbnail(shape: List<GeoPoint>, modifier: Modifier = Modifier) {
    val line = MaterialTheme.colorScheme.primary
    Box(
        modifier = modifier.size(64.dp).clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        if (shape.size < 2) {
            Icon(AppIcon.Route, contentDescription = null, tint = line)
        } else {
            Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
                val k = Math.cos(Math.toRadians(shape.first().lat))
                val xs = shape.map { it.lon * k }
                val ys = shape.map { it.lat }
                val minX = xs.min(); val maxX = xs.max(); val minY = ys.min(); val maxY = ys.max()
                val span = maxOf(maxX - minX, maxY - minY).coerceAtLeast(1e-9)
                val offX = (size.width - ((maxX - minX) / span * size.width).toFloat()) / 2f
                val offY = (size.height - ((maxY - minY) / span * size.height).toFloat()) / 2f
                fun px(i: Int) = Offset(
                    offX + ((xs[i] - minX) / span * size.width).toFloat(),
                    size.height - offY - ((ys[i] - minY) / span * size.height).toFloat()
                )
                val path = Path()
                shape.indices.forEach { i -> val o = px(i); if (i == 0) path.moveTo(o.x, o.y) else path.lineTo(o.x, o.y) }
                drawPath(path, line, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))
                drawCircle(Color(0xFF188038), radius = 3.dp.toPx(), center = px(0))
                drawCircle(Color(0xFFD93025), radius = 3.dp.toPx(), center = px(shape.lastIndex))
            }
        }
    }
}

// =====================================================================
// Nawigacja: pasy ruchu i szybsza trasa
// =====================================================================

/** Pasy ruchu pod kartą manewru: właściwe pasy białe, pozostałe przygaszone. */
@Composable
fun LaneRow(lanes: List<Lane>, background: Color) {
    Surface(shape = RoundedCornerShape(16.dp), color = background, shadowElevation = 6.dp) {
        Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            lanes.forEach { lane ->
                Text(
                    lane.glyph,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (lane.valid) Color.White else Color.White.copy(alpha = 0.3f)
                )
            }
        }
    }
}

/** Propozycja szybszej trasy (korek na obecnej). */
@Composable
fun AltRouteCard(savingMin: Int, background: Color, textColor: Color, onAccept: () -> Unit, onDismiss: () -> Unit) {
    Surface(shape = RoundedCornerShape(20.dp), color = background, shadowElevation = 10.dp, modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Szybsza trasa", color = textColor, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text("Omija korek · oszczędzisz $savingMin min", color = Color(0xFF188038), fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold)
            }
            TextButton(onClick = onDismiss) { Text("Ignoruj", color = textColor) }
            Button(onClick = onAccept, shape = RoundedCornerShape(50)) { Text("Zmień") }
        }
    }
}

// =====================================================================
// Ekrany: Moje trasy, Przejazdy, szczegóły przejazdu
// =====================================================================

@Composable
private fun FeatureTopBar(title: String, onBack: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 4.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) { Icon(AppIcon.Back, contentDescription = "Wstecz") }
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    }
}

private fun dateText(ms: Long): String =
    SimpleDateFormat("d MMM yyyy, HH:mm", Locale.forLanguageTag("pl-PL")).format(Date(ms))

@Composable
fun LibraryScreen(
    routes: List<SavedRoute>,
    onOpen: (SavedRoute) -> Unit,
    onStart: (SavedRoute) -> Unit,
    onDelete: (SavedRoute) -> Unit,
    onBack: () -> Unit
) {
    var folder by remember { mutableStateOf<String?>(null) }
    val folders = routes.map { it.folder }.filter { it.isNotBlank() }.distinct().sorted()
    val shown = if (folder == null) routes else routes.filter { it.folder == folder }
    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        FeatureTopBar("Moje trasy", onBack)
        if (folders.isNotEmpty()) {
            Box(modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)) {
                HScrollRow(spacing = 8.dp) {
                    ChipButton("Wszystkie", null, selected = folder == null, onClick = { folder = null })
                    folders.forEach { f -> ChipButton(f, null, selected = folder == f, onClick = { folder = f }) }
                }
            }
        }
        if (shown.isEmpty()) {
            Text("Brak zapisanych tras. W podglądzie trasy stuknij „Zapisz w Moich trasach”.",
                color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(24.dp))
        }
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(shown) { r ->
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { onOpen(r) }.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RouteThumbnail(r.shape)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(r.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold,
                            maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("${formatKm(r.distanceM)} · ${formatDuration(r.timeMs)} · ${profileLabel(r.profile)}",
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (r.folder.isNotBlank()) {
                            Text("📁 ${r.folder}", style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary)
                        }
                    }
                    IconButton(onClick = { onStart(r) }) {
                        Icon(AppIcon.Play, contentDescription = "Start", tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = { onDelete(r) }) {
                        Icon(AppIcon.Delete, contentDescription = "Usuń", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
fun RidesScreen(rides: List<Ride>, loading: Boolean, onOpen: (Ride) -> Unit, onBack: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        FeatureTopBar("Przejazdy", onBack)
        when {
            loading -> CircularProgressIndicator(modifier = Modifier.padding(24.dp))
            rides.isEmpty() -> Text("Brak nagranych przejazdów. Stuknij czerwony przycisk nagrywania na mapie.",
                color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(24.dp))
        }
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(rides) { ride ->
                val st = remember(ride.id) { ride.stats() }
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { onOpen(ride) }.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RouteThumbnail(simplifyShape(ride.points.map { GeoPoint(it.lat, it.lon) }, 80))
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(dateText(ride.points.firstOrNull()?.t ?: 0L), style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold)
                        Text("${formatKm(st.distanceM)} · ${formatDuration(st.movingMs)} · śr. ${Math.round(st.avgKmh)} km/h",
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
fun RideDetailScreen(ride: Ride, onShowOnMap: () -> Unit, onExport: () -> Unit, onDelete: () -> Unit, onBack: () -> Unit) {
    val st = remember(ride.id) { ride.stats() }
    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        FeatureTopBar("Przejazd", onBack)
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Text(dateText(ride.points.firstOrNull()?.t ?: 0L), style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(12.dp))
            StatRow("Dystans", formatKm(st.distanceM), "Czas jazdy", formatDuration(st.movingMs))
            StatRow("Średnia", "${Math.round(st.avgKmh)} km/h", "Maksymalna", "${Math.round(st.maxKmh)} km/h")
            StatRow("Podjazdy", "↗ ${Math.round(st.gainM)} m", "Zjazdy", "↘ ${Math.round(st.lossM)} m")
            StatRow("Czas całkowity", formatDuration(st.totalMs), "Punkty śladu", "${ride.points.size}")
            if (st.profile.size >= 2) {
                Spacer(Modifier.height(12.dp))
                Text("Wysokość", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                ElevationChart(st.profile)
            }
            Spacer(Modifier.height(16.dp))
            Button(onClick = onShowOnMap, shape = RoundedCornerShape(50), modifier = Modifier.fillMaxWidth()) {
                Text("Pokaż na mapie")
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onExport, shape = RoundedCornerShape(50), modifier = Modifier.weight(1f)) {
                    Text("Eksport GPX")
                }
                OutlinedButton(onClick = onDelete, shape = RoundedCornerShape(50), modifier = Modifier.weight(1f)) {
                    Text("Usuń", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
private fun StatRow(l1: String, v1: String, l2: String, v2: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Column(modifier = Modifier.weight(1f)) {
            Text(l1, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(v1, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(l2, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(v2, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
    }
}