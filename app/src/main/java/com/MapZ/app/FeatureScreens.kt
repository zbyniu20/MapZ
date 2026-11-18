package com.MapZ.app

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.ButtonDefaults
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.luminance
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
import androidx.compose.ui.graphics.asComposePath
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
            ChipButton(cat.label, cat.icon, selected = active == cat, onClick = { onCategory(cat) })
        }
    }
}

/** Do 3 ostatnich celów jako szybkie kafelki. */
@Composable
fun RecentTiles(recent: List<Place>, onPick: (Place) -> Unit) {
    if (recent.isEmpty()) return
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        recent.take(3).forEach { p ->
            val source = remember(p) { MutableInteractionSource() }
            Surface(
                onClick = { onPick(p) },
                shape = CockpitShape.Card,
                color = Cockpit.Panel,
                border = BorderStroke(1.dp, Cockpit.Line),
                shadowElevation = 3.dp,
                interactionSource = source,
                modifier = Modifier.weight(1f).heightIn(min = 48.dp).pressScale(source)
            ) {
                Row(
                    modifier = Modifier.cockpitDepth(16.dp).padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(AppIcon.History, contentDescription = null, modifier = Modifier.size(16.dp),
                        tint = Cockpit.Accent)
                    Spacer(Modifier.width(6.dp))
                    Text(p.name, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Cockpit.Text,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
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
            Column(modifier = Modifier.weight(1f)) {
                CockpitSectionLabel("W POBLIŻU")
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(category.icon, contentDescription = null, tint = Cockpit.Accent, modifier = Modifier.size(24.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(category.label, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Cockpit.Text)
                }
            }
            IconButton(onClick = onClose) { Icon(AppIcon.Close, contentDescription = "Zamknij", tint = Cockpit.Text) }
        }
        when {
            loading && places.isEmpty() -> Column {
                CockpitProgressRow("Szukam w pobliżu…")
                CockpitSkeletonRows(3, withIcon = false)
            }
            error != null -> Text(error, fontSize = 15.sp, color = Cockpit.Danger, modifier = Modifier.padding(vertical = 8.dp))
            places.isEmpty() -> CockpitEmptyState(AppIcon.Search, "Nic w pobliżu",
                "Nic nie znaleziono w promieniu 10 km.", compact = true)
            else -> LazyColumn(modifier = Modifier.heightIn(max = 260.dp)) {
                if (loading) {
                    item {
                        Text("Uzupełniam wyniki…", fontSize = 12.sp, color = Cockpit.TextDim,
                            modifier = Modifier.padding(bottom = 4.dp))
                    }
                }
                items(places) { p ->
                    Column {
                        CockpitRow(onClick = { onPick(p) }) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(p.name, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = Cockpit.Text,
                                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                                if (p.detail.isNotBlank()) {
                                    Text(p.detail, fontSize = 13.sp, color = Cockpit.TextDim,
                                        maxLines = 2, overflow = TextOverflow.Ellipsis)
                                }
                            }
                            if (from != null) {
                                Text(formatDistanceShort(Geo.distance(from, p.point)), fontFamily = NumberFont,
                                    fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Cockpit.Accent,
                                    modifier = Modifier.padding(start = 8.dp))
                            }
                        }
                        CockpitDivider()
                    }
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
    val minH = profile.minOf { it.second }
    val maxH = profile.maxOf { it.second }
    val maxX = profile.last().first.coerceAtLeast(1.0)
    Column(modifier = modifier) {
        // Profil jak linia telemetrii: gradientowe wypełnienie, poświata, linia i znacznik najwyższego punktu.
        // Ścieżki liczone raz w drawWithCache (ponownie tylko przy zmianie rozmiaru lub danych).
        Box(
            modifier = Modifier.fillMaxWidth().height(72.dp).drawWithCache {
                val range = (maxH - minH).coerceAtLeast(10.0)
                fun x(d: Double) = (d / maxX * size.width).toFloat()
                fun y(h: Double) = (size.height - (h - minH) / range * size.height * 0.84 - size.height * 0.08).toFloat()
                val line = Path()
                var peak = Offset.Zero
                var peakH = -Double.MAX_VALUE
                profile.forEachIndexed { i, (d, h) ->
                    val px = x(d)
                    val py = y(h)
                    if (i == 0) line.moveTo(px, py) else line.lineTo(px, py)
                    if (h > peakH) { peakH = h; peak = Offset(px, py) }
                }
                val area = Path().apply {
                    addPath(line)
                    lineTo(size.width, size.height)
                    lineTo(0f, size.height)
                    close()
                }
                val fill = Brush.verticalGradient(listOf(Cockpit.Accent.copy(alpha = 0.38f), Cockpit.Accent.copy(alpha = 0.02f)))
                onDrawBehind {
                    drawPath(area, fill)
                    drawPath(line, Cockpit.Accent.copy(alpha = 0.25f),
                        style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
                    drawPath(line, Cockpit.Accent,
                        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
                    drawCircle(Cockpit.Accent.copy(alpha = 0.30f), 7.dp.toPx(), peak)
                    drawCircle(Color.White, 3.dp.toPx(), peak)
                }
            }
        )
        Row {
            Text("${Math.round(minH)}–${Math.round(maxH)} m n.p.m.", fontSize = 12.sp,
                color = Cockpit.TextDim, modifier = Modifier.weight(1f))
            val (gain, loss) = climbOf(profile)
            Text("↗ ${Math.round(gain)} m   ↘ ${Math.round(loss)} m", fontSize = 12.sp, color = Cockpit.TextDim)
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
                    Text("KRĘTOŚĆ", fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp, color = Cockpit.TextDim)
                    Text("${curv.percent}% krętych odcinków", fontSize = 14.sp, color = Cockpit.Text)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    (1..5).forEach { i ->
                        Box(
                            modifier = Modifier.width(22.dp).height(10.dp).drawBehind {
                                val r = CornerRadius(5.dp.toPx())
                                if (i <= curv.score) {
                                    drawRoundRect(Cockpit.AccentFill, cornerRadius = r)
                                } else {
                                    drawRoundRect(Cockpit.Inset, cornerRadius = r)
                                }
                            }
                        )
                    }
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                // Skala krętości z suwakiem pokazującym, gdzie leży ta trasa
                Canvas(modifier = Modifier.fillMaxWidth().height(18.dp)) {
                    val barH = 8.dp.toPx()
                    val top = (size.height - barH) / 2f
                    drawRoundRect(
                        brush = Brush.horizontalGradient(listOf(Cockpit.Cool, Cockpit.Accent, Cockpit.Danger)),
                        topLeft = Offset(0f, top),
                        size = Size(size.width, barH),
                        cornerRadius = CornerRadius(4.dp.toPx())
                    )
                    val cx = size.width * ((curv.score - 0.5f) / 5f)
                    val cy = size.height / 2f
                    drawCircle(Color.Black.copy(alpha = 0.35f), 9.dp.toPx(), Offset(cx, cy))
                    drawCircle(Color.White, 7.dp.toPx(), Offset(cx, cy))
                    drawCircle(Cockpit.Panel, 2.5.dp.toPx(), Offset(cx, cy))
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
    CockpitDialog(
        kicker = "BIBLIOTEKA",
        title = "Zapisz trasę",
        onDismiss = onDismiss,
        actions = {
            CockpitGhostButton("Anuluj", onDismiss, Modifier.weight(1f))
            CockpitStartButton(
                onClick = { onSave(name.ifBlank { defaultName }, folder.trim()) }, enabled = true,
                modifier = Modifier.weight(1.3f), label = "Zapisz", icon = null
            )
        }
    ) {
        CockpitTextField(value = name, onValueChange = { name = it }, label = "Nazwa", modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(10.dp))
        CockpitTextField(value = folder, onValueChange = { folder = it }, label = "Folder (np. Weekend)",
            modifier = Modifier.fillMaxWidth())
        if (folders.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            HScrollRow(spacing = 6.dp) {
                folders.forEach { f -> ChipButton(f, null, selected = folder == f, onClick = { folder = f }) }
            }
        }
    }
}

/** Miniatura kształtu trasy. */
@Composable
fun RouteThumbnail(shape: List<GeoPoint>, modifier: Modifier = Modifier) {
    val line = Cockpit.Accent
    Box(
        modifier = modifier.size(64.dp).clip(RoundedCornerShape(12.dp))
            .background(Cockpit.PanelHigh),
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
                drawCircle(Color.White, radius = 3.dp.toPx(), center = px(0))
                drawCircle(Cockpit.Danger, radius = 3.dp.toPx(), center = px(shape.lastIndex))
            }
        }
    }
}

// =====================================================================
// Nawigacja: pasy ruchu i szybsza trasa
// =====================================================================

/**
 * Pasy ruchu pod kartą manewru w stylu Cockpit: pasy rozdzielone przerywanymi liniami jak oznakowanie na jezdni,
 * strzałki rysowane wektorowo (zaokrąglone linie i pełny grot). Właściwe pasy mają limonkową poświatę i pełną
 * strzałkę, pozostałe są przygaszone. Kolory dopasowują się do jasnej i ciemnej karty.
 * Kierunki bierzemy ze znaków w [Lane.glyph] (↑ ↖ ↗ ↰ ↱ ↶).
 */
@Composable
fun LaneRow(lanes: List<Lane>, background: Color) {
    val dark = background.luminance() < 0.5f
    val on = if (dark) Color.White else Color(0xFF1B1F24)
    val off = on.copy(alpha = 0.26f)
    val marking = on.copy(alpha = 0.34f)
    val hint = laneHint(lanes)
    Surface(shape = cockpitPanelShape(22.dp), color = background, shadowElevation = 8.dp) {
      Column(
          modifier = Modifier.cockpitDepth(22.dp).padding(horizontal = 10.dp, vertical = 8.dp),
          horizontalAlignment = Alignment.CenterHorizontally
      ) {
        if (hint != null) {
            Text(
                hint, color = Cockpit.Accent, fontWeight = FontWeight.Bold, fontSize = 15.sp,
                modifier = Modifier.padding(bottom = 6.dp)
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            lanes.forEachIndexed { i, lane ->
                if (i > 0) {
                    Box(
                        Modifier.width(2.dp).height(62.dp).drawBehind {
                            drawLine(
                                marking,
                                Offset(size.width / 2f, 0f), Offset(size.width / 2f, size.height),
                                strokeWidth = size.width,
                                cap = StrokeCap.Round,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(9f, 9f))
                            )
                        }
                    )
                }
                Canvas(Modifier.size(width = 56.dp, height = 76.dp)) {
                    if (lane.valid && CockpitMode.amber) {
                        // Bursztyn: fazowany kafel z paskiem światła przy dolnej krawędzi (jak kontrolka na zegarach)
                        val cut = 11.dp.toPx()
                        val p = androidx.compose.ui.graphics.Path().apply {
                            moveTo(0f, 0f); lineTo(size.width - cut, 0f); lineTo(size.width, cut)
                            lineTo(size.width, size.height); lineTo(cut, size.height); lineTo(0f, size.height - cut); close()
                        }
                        drawPath(p, Brush.verticalGradient(listOf(Cockpit.AccentFill.copy(alpha = 0.06f), Cockpit.AccentFill.copy(alpha = 0.38f))))
                        drawPath(p, Cockpit.AccentFill.copy(alpha = 0.95f), style = Stroke(1.6.dp.toPx()))
                        drawLine(Cockpit.AccentFill, Offset(cut, size.height - 3.dp.toPx()), Offset(size.width - 4.dp.toPx(), size.height - 3.dp.toPx()),
                            strokeWidth = 3.dp.toPx(), cap = StrokeCap.Round)
                    } else if (lane.valid) {
                        val r = CornerRadius(13.dp.toPx())
                        drawRoundRect(
                            Brush.verticalGradient(listOf(Cockpit.Accent.copy(alpha = 0.04f), Cockpit.Accent.copy(alpha = 0.32f))),
                            cornerRadius = r
                        )
                        drawRoundRect(Cockpit.Accent.copy(alpha = 0.95f), cornerRadius = r, style = Stroke(1.6.dp.toPx()))
                    }
                    val color = if (lane.valid) on else off
                    lane.glyph.forEach { drawLaneArrow(it, color, size.width, size.height) }
                }
            }
        }
      }
    }
}

/** Jedna strzałka pasa: kształt wspólny z Android Auto ([LaneArrowShape]). */
private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawLaneArrow(g: Char, color: Color, w: Float, h: Float) {
    val head = 8.dp.toPx()
    val shape = LaneArrowShape.shape(g, w, h, head)
    drawPath(
        shape.stem.asComposePath(), color,
        style = Stroke(width = 4.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
    drawPath(LaneArrowShape.headTriangle(shape.head, head).asComposePath(), color)
}

/** Tekstowy przycisk w stylu Cockpit (pigułka, min. 52 dp wysokości, zapada się przy dotyku). */
@Composable
private fun FeatureTextButton(label: String, color: Color, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val source = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .heightIn(min = 52.dp)
            .pressScale(source)
            .clip(CockpitShape.Pill)
            .clickable(interactionSource = source, indication = null, onClick = onClick)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = color, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}

/** Główny przycisk w stylu Cockpit: limonkowa pigułka z ciemnym napisem, min. 52 dp. */
@Composable
private fun FeatureAccentButton(label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val source = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .heightIn(min = 52.dp)
            .pressScale(source)
            .clip(CockpitShape.Pill)
            .background(Cockpit.AccentFill)
            .clickable(interactionSource = source, indication = null, onClick = onClick)
            .padding(horizontal = 22.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = Cockpit.OnAccent, fontSize = 17.sp, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}

/** Propozycja szybszej trasy (korek na obecnej): duża liczba zaoszczędzonych minut i duże przyciski. */
@Composable
fun AltRouteCard(savingMin: Int, background: Color, textColor: Color, onAccept: () -> Unit, onDismiss: () -> Unit) {
    val dark = background.luminance() < 0.5f
    val good = if (dark) Cockpit.Accent else Cockpit.GoodGreen
    Surface(
        shape = cockpitPanelShape(24.dp), color = background, shadowElevation = 10.dp,
        border = BorderStroke(1.dp, good.copy(alpha = 0.45f)), modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.cockpitDepth(24.dp).padding(start = 16.dp, end = 10.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("SZYBSZA TRASA", color = textColor.copy(alpha = 0.7f), fontSize = 12.sp,
                    fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp, maxLines = 1)
                Row(verticalAlignment = Alignment.Bottom) {
                    Text("−$savingMin", color = good, fontFamily = NumberFont, fontSize = 34.sp,
                        fontWeight = FontWeight.Bold, maxLines = 1)
                    Spacer(Modifier.width(4.dp))
                    Text("min", color = good, fontSize = 16.sp, fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(bottom = 5.dp))
                }
                Text("Omija korek", color = textColor.copy(alpha = 0.7f), fontSize = 13.sp, maxLines = 1)
            }
            FeatureTextButton("Ignoruj", textColor, onDismiss)
            FeatureAccentButton("Zmień", onAccept)
        }
    }
}

// =====================================================================
// Ekrany: Moje trasy, Przejazdy, szczegóły przejazdu
// =====================================================================

/**
 * Przycisk „wstecz”: ciemny okrągły przycisk z jasną strzałką, widoczny na każdym tle
 * (wcześniej strzałka dziedziczyła ciemny kolor i na ciemnym tle była niewidoczna). 48 dp, zapada się przy dotyku.
 */
@Composable
fun BackButton(onBack: () -> Unit) {
    val source = remember { MutableInteractionSource() }
    Surface(
        onClick = onBack,
        shape = cockpitRoundShape(48f),
        color = Cockpit.Panel,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
        shadowElevation = 4.dp,
        interactionSource = source,
        modifier = Modifier.size(48.dp).pressScale(source)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize().cockpitDepth(if (CockpitMode.amber) 13.dp else 24.dp)) {
            Icon(AppIcon.Back, contentDescription = "Wstecz", tint = Cockpit.Text, modifier = Modifier.size(24.dp))
        }
    }
}

@Composable
private fun FeatureTopBar(title: String, onBack: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BackButton(onBack)
        Spacer(Modifier.width(12.dp))
        Text(title, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Cockpit.Text)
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
    Column(modifier = Modifier.fillMaxSize().background(Cockpit.Ground)) {
        FeatureTopBar("Moje trasy", onBack)
        if (folders.isNotEmpty()) {
            Box(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                HScrollRow(spacing = 8.dp) {
                    ChipButton("Wszystkie", null, selected = folder == null, onClick = { folder = null })
                    folders.forEach { f -> ChipButton(f, null, selected = folder == f, onClick = { folder = f }) }
                }
            }
        }
        if (shown.isEmpty()) {
            CockpitEmptyState(AppIcon.Route, "Brak zapisanych tras",
                "W podglądzie trasy stuknij „Zapisz w Moich trasach”.")
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(shown) { r ->
                CockpitCardRow(onClick = { onOpen(r) }) {
                    RouteThumbnail(r.shape)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(r.name, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = Cockpit.Text,
                            maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("${formatKm(r.distanceM)} · ${formatDuration(r.timeMs)} · ${profileLabel(r.profile)}",
                            fontSize = 13.sp, color = Cockpit.TextDim)
                        if (r.folder.isNotBlank()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(AppIcon.Folder, contentDescription = null, tint = Cockpit.Accent, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(r.folder, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Cockpit.Accent)
                            }
                        }
                    }
                    IconButton(onClick = { onStart(r) }) {
                        Icon(AppIcon.Play, contentDescription = "Start", tint = Cockpit.Accent)
                    }
                    IconButton(onClick = { onDelete(r) }) {
                        Icon(AppIcon.Delete, contentDescription = "Usuń", tint = Cockpit.TextDim)
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp).navigationBarsPadding()) }
        }
    }
}

@Composable
fun RidesScreen(rides: List<Ride>, loading: Boolean, onOpen: (Ride) -> Unit, onBack: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().background(Cockpit.Ground)) {
        FeatureTopBar("Przejazdy", onBack)
        when {
            loading -> CockpitSkeletonRows(4)
            rides.isEmpty() -> CockpitEmptyState(AppIcon.Play, "Brak nagranych przejazdów",
                "Stuknij czerwony przycisk nagrywania na mapie.")
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(rides) { ride ->
                val st = remember(ride.id) { ride.stats() }
                CockpitCardRow(onClick = { onOpen(ride) }) {
                    RouteThumbnail(simplifyShape(ride.points.map { GeoPoint(it.lat, it.lon) }, 80))
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(dateText(ride.points.firstOrNull()?.t ?: 0L), fontSize = 17.sp,
                            fontWeight = FontWeight.SemiBold, color = Cockpit.Text)
                        Text("${formatKm(st.distanceM)} · ${formatDuration(st.movingMs)} · śr. ${Math.round(st.avgKmh)} km/h",
                            fontSize = 13.sp, color = Cockpit.TextDim)
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp).navigationBarsPadding()) }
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
            BackButton(onBack)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("TELEMETRIA PRZEJAZDU", fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.6.sp,
                    color = Cockpit.Accent)
                Text(dateText(ride.points.firstOrNull()?.t ?: 0L), fontSize = 17.sp, fontWeight = FontWeight.SemiBold,
                    color = Cockpit.Text)
            }
            FeatureTextButton("Usuń", Cockpit.Danger, onDelete)
        }

        // Plan przejazdu jak plan toru, kolorowany krętością
        Box(
            modifier = Modifier.fillMaxWidth().height(230.dp).clip(RoundedCornerShape(24.dp))
                .background(Cockpit.Panel).clickable { onShowOnMap() }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val step = 56.dp.toPx()
                var x = step
                while (x < size.width) { drawLine(Cockpit.PanelHigh, Offset(x, 0f), Offset(x, size.height), 1.dp.toPx()); x += step }
                var y = step
                while (y < size.height) { drawLine(Cockpit.PanelHigh, Offset(0f, y), Offset(size.width, y), 1.dp.toPx()); y += step }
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
                            else -> Cockpit.Cool
                        }
                        drawLine(col, o(i), o(i + 1), 5.dp.toPx(), cap = StrokeCap.Round)
                    }
                    drawCircle(Color.White, radius = 6.dp.toPx(), center = o(0))
                }
            }
            Text("START / META", fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp,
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
                            Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp, color = Cockpit.TextDim)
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
                Text("WYSOKOŚĆ", fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp, color = Cockpit.TextDim)
                ElevationChart(st.profile)
            }
        }

        Spacer(Modifier.weight(1f))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.navigationBarsPadding()) {
            CockpitStartButton(onClick = onShare, enabled = true, modifier = Modifier.weight(2f),
                label = "Udostępnij jako obraz", icon = null)
            CockpitGhostButton("GPX", onExport, Modifier.weight(1f))
        }
    }
}

@Composable
private fun StatRow(l1: String, v1: String, l2: String, v2: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Column(modifier = Modifier.weight(1f)) {
            Text(l1, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp, color = Cockpit.TextDim)
            Text(v1, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Cockpit.Text)
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(l2, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp, color = Cockpit.TextDim)
            Text(v2, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Cockpit.Text)
        }
    }
}