package com.motonav.app

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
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

/** Dodatkowe informacje w panelu trasy: krętość (segmenty), legenda kolorów i profil wysokości. */
@Composable
fun RouteExtras(curv: Curviness?, elevation: List<Pair<Double, Double>>, onSave: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (curv != null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("KRĘTOŚĆ", fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp, color = Cockpit.TextDim)
                    Text("${curv.percent}% krętych odcinków", fontSize = 14.sp, color = Cockpit.Text)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    (1..5).forEach { i ->
                        Box(
                            modifier = Modifier.width(20.dp).height(9.dp).clip(RoundedCornerShape(5.dp))
                                .background(if (i <= curv.score) Cockpit.Accent else Color(0xFF2A2F37))
                        )
                    }
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Canvas(modifier = Modifier.fillMaxWidth().height(8.dp)) {
                    drawRoundRect(
                        brush = Brush.horizontalGradient(
                            listOf(Color(0xFF4DA3FF), Cockpit.Accent, Cockpit.Danger)
                        ),
                        cornerRadius = CornerRadius(4.dp.toPx())
                    )
                }
                Row {
                    Text("prosto", fontSize = 12.sp, color = Cockpit.TextDim, modifier = Modifier.weight(1f))
                    Text("kręto", fontSize = 12.sp, color = Cockpit.TextDim, modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center)
                    Text("bardzo kręto", fontSize = 12.sp, color = Cockpit.TextDim, modifier = Modifier.weight(1f),
                        textAlign = TextAlign.End)
                }
            }
        }
        if (elevation.size >= 2) {
            ElevationChart(elevation)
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
fun RideDetailScreen(
    ride: Ride,
    onShowOnMap: () -> Unit,
    onExport: () -> Unit,
    onDelete: () -> Unit,
    onBack: () -> Unit,
    onShare: () -> Unit = {}
) {
    val st = remember(ride.id) { ride.stats() }
    val shape = remember(ride.id) { simplifyShape(ride.points.map { GeoPoint(it.lat, it.lon) }, 300) }
    val cats = remember(ride.id) { rideCurviness(shape) }
    Column(
        modifier = Modifier.fillMaxSize().background(Cockpit.Ground).statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(AppIcon.Back, contentDescription = "Wstecz") }
            Column(modifier = Modifier.weight(1f)) {
                Text("TELEMETRIA PRZEJAZDU", fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.6.sp,
                    color = Cockpit.Accent)
                Text(dateText(ride.points.firstOrNull()?.t ?: 0L), fontSize = 17.sp, fontWeight = FontWeight.SemiBold,
                    color = Cockpit.Text)
            }
            TextButton(onClick = onDelete) { Text("Usuń", color = Cockpit.Danger) }
        }

        // Plan przejazdu jak plan toru, kolorowany krętością
        Box(
            modifier = Modifier.fillMaxWidth().height(230.dp).clip(RoundedCornerShape(24.dp))
                .background(Cockpit.Panel).clickable { onShowOnMap() }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val step = 56.dp.toPx()
                var x = step
                while (x < size.width) { drawLine(Color(0xFF1D2127), Offset(x, 0f), Offset(x, size.height), 1.dp.toPx()); x += step }
                var y = step
                while (y < size.height) { drawLine(Color(0xFF1D2127), Offset(0f, y), Offset(size.width, y), 1.dp.toPx()); y += step }
                if (shape.size >= 2) {
                    val k = Math.cos(Math.toRadians(shape.first().lat))
                    val xs = shape.map { it.lon * k }
                    val ys = shape.map { it.lat }
                    val minX = xs.min(); val maxX = xs.max(); val minY = ys.min(); val maxY = ys.max()
                    val span = maxOf(maxX - minX, maxY - minY).coerceAtLeast(1e-9)
                    val pad = 28.dp.toPx()
                    val sc = minOf(size.width - pad * 2, size.height - pad * 2) / span
                    val offX = (size.width - ((maxX - minX) * sc).toFloat()) / 2f
                    val offY = (size.height - ((maxY - minY) * sc).toFloat()) / 2f
                    fun o(i: Int) = Offset(offX + ((xs[i] - minX) * sc).toFloat(), offY + ((maxY - ys[i]) * sc).toFloat())
                    val glow = Path()
                    shape.indices.forEach { i -> val p = o(i); if (i == 0) glow.moveTo(p.x, p.y) else glow.lineTo(p.x, p.y) }
                    drawPath(glow, Cockpit.Accent.copy(alpha = 0.14f), style = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round))
                    for (i in 0 until shape.size - 1) {
                        val col = when (cats.getOrElse(i) { 0 }) {
                            2 -> Cockpit.Danger
                            1 -> Cockpit.Accent
                            else -> Color(0xFF4DA3FF)
                        }
                        drawLine(col, o(i), o(i + 1), 5.dp.toPx(), cap = StrokeCap.Round)
                    }
                    drawCircle(Color.White, radius = 6.dp.toPx(), center = o(0))
                }
            }
            Text("START / META", fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp,
                color = Cockpit.TextDim, modifier = Modifier.align(Alignment.TopStart).padding(14.dp))
            Text("Pokaż na mapie ›", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Cockpit.Accent,
                modifier = Modifier.align(Alignment.BottomEnd).padding(14.dp))
        }

        // Kafelki z liczbami
        val tiles = listOf(
            Triple("DYSTANS", formatDistanceShort(st.distanceM).substringBeforeLast(' '), formatDistanceShort(st.distanceM).substringAfterLast(' ')),
            Triple("CZAS JAZDY", formatDuration(st.movingMs), ""),
            Triple("ŚREDNIA", "${Math.round(st.avgKmh)}", "km/h"),
            Triple("MAKS.", "${Math.round(st.maxKmh)}", "km/h"),
            Triple("PODJAZDY", "${Math.round(st.gainM)}", "m"),
            Triple("ZAKRĘTY", "${rideCurveCount(cats)}", "")
        )
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            tiles.chunked(3).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    row.forEach { (label, value, unit) ->
                        Column(
                            modifier = Modifier.weight(1f).clip(RoundedCornerShape(18.dp)).background(Cockpit.Panel)
                                .padding(12.dp)
                        ) {
                            Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp, color = Cockpit.TextDim)
                            Text(value, fontFamily = NumberFont, fontSize = 30.sp, fontWeight = FontWeight.Bold,
                                color = if (label == "MAKS.") Cockpit.Accent else Cockpit.Text, maxLines = 1)
                            if (unit.isNotBlank()) Text(unit, fontSize = 12.sp, color = Cockpit.TextDim)
                        }
                    }
                }
            }
        }

        if (st.profile.size >= 2) {
            Column(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Cockpit.Panel).padding(12.dp)
            ) {
                Text("WYSOKOŚĆ", fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp, color = Cockpit.TextDim)
                ElevationChart(st.profile)
            }
        }

        Spacer(Modifier.weight(1f))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.navigationBarsPadding()) {
            Button(onClick = onShare, shape = RoundedCornerShape(50), modifier = Modifier.weight(2f).height(54.dp)) {
                Text("Udostępnij jako obraz", fontWeight = FontWeight.Bold)
            }
            OutlinedButton(onClick = onExport, shape = RoundedCornerShape(50), modifier = Modifier.weight(1f).height(54.dp)) {
                Text("GPX", color = Cockpit.Text, fontWeight = FontWeight.SemiBold)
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
