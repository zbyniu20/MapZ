package com.MapZ.app

import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.wrapContentHeight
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
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalConfiguration
import android.content.res.Configuration
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/* Górny pasek i dolny panel planowania trasy (wyniesione z Overlays.kt). */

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
    onStartMove: (Int) -> Unit = {},
    onMove: (Int, Int) -> Unit = { _, _ -> }
) {
    Column(modifier = Modifier.statusBarsPadding().padding(horizontal = 12.dp, vertical = 8.dp).enterMotion()) {
        Surface(
            shape = cockpitPanelShape(24.dp),
            color = panelColor(PanelKind.Sheet),
            border = BorderStroke(1.dp, if (CockpitMode.glass) GlassTokens.baseBorder else Color.White.copy(alpha = 0.08f)),
            shadowElevation = glassElevation(6.dp),
            modifier = Modifier.fillMaxWidth().glassShadow()
        ) {
            Row(modifier = Modifier.cockpitDepth(24.dp).padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(AppIcon.Back, contentDescription = "Wróć", tint = Cockpit.Text)
                }
                Column(modifier = Modifier.weight(1f)) {
                    // Przy wielu punktach (np. pętla) pokazujemy tylko start i metę, resztę po stuknięciu
                    var expanded by remember { mutableStateOf(false) }
                    val collapsedList = waypoints.size > 3 && !expanded
                    val shown = if (collapsedList) listOf(0, waypoints.lastIndex) else (0 until minOf(waypoints.size, 5)).toList()
                    // Przytrzymanie punktu i przeciąganie w górę lub w dół zmienia jego miejsce na liście
                    var dragIndex by remember { mutableStateOf<Int?>(null) }
                    var dragOffset by remember { mutableStateOf(0f) }
                    var rowH by remember { mutableStateOf(0f) }
                    val moveNow by rememberUpdatedState(onMove)
                    val startMoveNow by rememberUpdatedState(onStartMove)
                    val canDragNow by rememberUpdatedState(waypoints.size > 2 && !collapsedList)
                    val lastDraggableNow by rememberUpdatedState(minOf(waypoints.size, 5) - 1)
                    val haptic = LocalHapticFeedback.current
                    shown.forEachIndexed { pos, i ->
                        val w = waypoints[i]
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.onSizeChanged { if (it.height > 0) rowH = it.height.toFloat() }
                        ) {
                            val isLast = i == waypoints.lastIndex
                            Surface(
                                shape = CircleShape,
                                color = if (isLast) Cockpit.Accent else Color.Transparent,
                                border = if (isLast) null else BorderStroke(2.dp, Cockpit.TextDim),
                                modifier = Modifier.size(12.dp)
                            ) {}
                            Spacer(Modifier.width(10.dp))
                            Surface(
                                shape = CockpitShape.Card,
                                color = when {
                                    movingIndex == i -> Cockpit.Accent.copy(alpha = 0.22f)
                                    dragIndex == i -> if (CockpitMode.light) Cockpit.Inset else Color(0xFF505968).copy(alpha = 0.98f)
                                    else -> if (CockpitMode.light) Cockpit.PanelHigh else Color(0xFF3A3F47).copy(alpha = 0.92f)
                                },
                                border = BorderStroke(
                                    if (dragIndex == i) 2.dp else 1.dp,
                                    if (movingIndex == i || dragIndex == i) Cockpit.Accent
                                    else if (CockpitMode.light) Cockpit.Line else Color.White.copy(alpha = 0.16f)
                                ),
                                shadowElevation = if (dragIndex == i) 8.dp else 0.dp,
                                modifier = Modifier.weight(1f).padding(vertical = 3.dp)
                                    // krótkie stuknięcie: wskaż punkt na mapie (jak dotąd)
                                    .pointerInput(Unit) { detectTapGestures(onTap = { startMoveNow(i) }) }
                                    // długie przytrzymanie i przeciąganie: zmiana kolejności
                                    .pointerInput(Unit) {
                                        detectDragGesturesAfterLongPress(
                                            onDragStart = {
                                                if (canDragNow) {
                                                    dragIndex = i
                                                    dragOffset = 0f
                                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                }
                                            },
                                            onDragEnd = { dragIndex = null; dragOffset = 0f },
                                            onDragCancel = { dragIndex = null; dragOffset = 0f },
                                            onDrag = { change, amount ->
                                                val cur = dragIndex
                                                if (cur != null) {
                                                    change.consume()
                                                    dragOffset += amount.y
                                                    val h = if (rowH > 0f) rowH else 120f
                                                    if (dragOffset > h / 2 && cur < lastDraggableNow) {
                                                        moveNow(cur, cur + 1)
                                                        dragIndex = cur + 1
                                                        dragOffset -= h
                                                    } else if (dragOffset < -h / 2 && cur > 0) {
                                                        moveNow(cur, cur - 1)
                                                        dragIndex = cur - 1
                                                        dragOffset += h
                                                    }
                                                }
                                            }
                                        )
                                    }
                            ) {
                                Text(
                                    w.label,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                                    fontSize = 16.sp,
                                    color = Cockpit.Text
                                )
                            }
                            if (waypoints.size > 2) {
                                IconButton(onClick = { onRemove(i) }, modifier = Modifier.size(48.dp)) {
                                    Icon(AppIcon.Close, contentDescription = "Usuń punkt",
                                        modifier = Modifier.size(18.dp), tint = Cockpit.Text)
                                }
                            }
                        }
                        if (collapsedList && pos == 0) {
                            Text(
                                "+${waypoints.size - 2} punkty pośrednie · pokaż",
                                fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                                color = Cockpit.Accent,
                                modifier = Modifier.padding(start = 22.dp, top = 2.dp, bottom = 2.dp)
                                    .clickable { expanded = true }
                            )
                        }
                    }
                    if (canDragNow) {
                        Text("Przytrzymaj punkt i przeciągnij, aby zmienić kolejność",
                            fontSize = 13.sp, color = Cockpit.TextDim,
                            modifier = Modifier.padding(start = 22.dp, top = 2.dp))
                    }
                    if (!collapsedList && waypoints.size > 3) {
                        Text("Zwiń punkty", fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                            color = Cockpit.Accent,
                            modifier = Modifier.heightIn(min = 48.dp).clickable { expanded = false }
                                .padding(start = 22.dp).wrapContentHeight(Alignment.CenterVertically))
                    }
                    if (!collapsedList && waypoints.size > 5) {
                        Text("… i jeszcze ${waypoints.size - 5}", fontSize = 13.sp,
                            color = Cockpit.TextDim,
                            modifier = Modifier.padding(start = 22.dp))
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    IconButton(onClick = onSwap, modifier = Modifier.semantics { contentDescription = "Zamień start i cel" }) { Text("⇅", fontSize = 22.sp, color = Cockpit.Text) }
                    IconButton(onClick = onAddStop) {
                        Icon(AppIcon.Add, contentDescription = "Dodaj przystanek", tint = Cockpit.Text)
                    }
                }
            }
        }
        movingIndex?.let {
            Text("Stuknij na mapie, gdzie ma być punkt ${it + 1}",
                fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Cockpit.Accent,
                modifier = Modifier.padding(top = 6.dp))
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            listOf("kreta", "bardzo", "auto").forEach { prof ->
                val sel = profile == prof
                val tileSource = remember(prof) { MutableInteractionSource() }
                Surface(
                    onClick = { onProfile(prof) },
                    shape = CockpitShape.Card,
                    color = if (sel) Color.Transparent else Cockpit.Panel.copy(alpha = 0.95f),
                    border = if (sel) null else BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                    shadowElevation = if (sel) 0.dp else 4.dp,
                    interactionSource = tileSource,
                    modifier = Modifier.weight(1f).pressScale(tileSource, 0.95f).drawBehind {
                        if (sel) {
                            // Wybrany wariant: płaskie wypełnienie akcentem
                            (CockpitShape.Card.createOutline(size, layoutDirection, this) as? androidx.compose.ui.graphics.Outline.Generic)?.let { drawPath(it.path, Cockpit.AccentFill) } ?: drawRoundRect(Cockpit.AccentFill, cornerRadius = CornerRadius(16.dp.toPx()))
                        }
                    }
                ) {
                    Column(
                        modifier = (if (sel) Modifier else Modifier.cockpitDepth(16.dp)).padding(vertical = 10.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // Kropka w kolorze wariantu (taki sam jak kropka w dymku na mapie): zakładka i trasa łatwiej się kojarzą
                            Box(
                                Modifier.size(8.dp).clip(CircleShape)
                                    .background(Color(android.graphics.Color.parseColor(RouteBubbles.variantHex(prof))))
                                    .border(1.dp, if (sel) Cockpit.OnAccent else Color.White.copy(alpha = 0.6f), CircleShape)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                profileLabel(prof).uppercase(), fontSize = 12.sp, fontWeight = FontWeight.Bold,
                                letterSpacing = 0.2.sp, maxLines = 1, softWrap = false,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Clip,
                                color = if (sel) Cockpit.OnAccent else Cockpit.TextDim
                            )
                        }
                        Text(
                            times[prof]?.let { formatDuration(it) } ?: "—",
                            fontFamily = NumberFont, style = TabularNums, fontSize = 19.sp, fontWeight = FontWeight.Bold,
                            color = if (sel) Cockpit.OnAccent else Cockpit.Text
                        )
                    }
                }
            }
            val optionsSource = remember { MutableInteractionSource() }
            Surface(
                onClick = onOptions,
                shape = CockpitShape.Card,
                color = Cockpit.Panel,
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                shadowElevation = 4.dp,
                interactionSource = optionsSource,
                modifier = Modifier.size(60.dp).pressScale(optionsSource, 0.93f)
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.cockpitDepth(16.dp)) {
                    Icon(AppIcon.Settings, contentDescription = "Opcje trasy", tint = Cockpit.Text, modifier = Modifier.size(22.dp))
                    if (avoidCount > 0) {
                        Box(
                            modifier = Modifier.align(Alignment.TopEnd).padding(5.dp).size(16.dp)
                                .clip(CircleShape).background(Cockpit.AccentFill),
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
    onSaveRoute: (() -> Unit)? = null,
    onRetry: (() -> Unit)? = null,
    onSuggestFastest: (() -> Unit)? = null
) {
    val landscapeNow = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    // Poziomo zawsze zwarty widok: czas, dystans i Start (bez szczegółów i bez przycisku zwijania)
    val compact = collapsed || landscapeNow
    var showManeuvers by remember { mutableStateOf(false) }   // lista manewrów trasy (do sprawdzania, którędy prowadzi trasa)
    if (showManeuvers && route != null) ManeuverListDialog(route) { showManeuvers = false }
    BottomPanel {
        if (route != null && !landscapeNow) {
            Text(
                if (collapsed) "▴ Pokaż szczegóły" else "▾ Zwiń panel",
                fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
                color = Cockpit.Accent,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().clickable { onToggleCollapse() }.padding(top = 2.dp, bottom = 8.dp)
                    .heightIn(min = 40.dp)
            )
        }
        if (compact && route != null) {
            // Zwinięty panel: tylko czas, dystans i Start, żeby było widać trasę na mapie
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(formatDuration(route.timeMs), fontFamily = NumberFont,
                        fontSize = if (landscapeNow) 34.sp else 40.sp,
                        lineHeight = if (landscapeNow) 36.sp else 42.sp, fontWeight = FontWeight.Bold, color = Cockpit.Accent,
                        style = TabularNums.copy(shadow = Shadow(Cockpit.Accent.copy(alpha = 0.35f), blurRadius = 24f)))
                    Text(
                        if (landscapeNow) "${formatKm(route.distanceM)} · ${arrivalClock(route.timeMs)}"
                        else "${formatKm(route.distanceM)} · przyjazd ${arrivalClock(route.timeMs)}",
                        fontFamily = NumberFont, style = TabularNums, fontSize = if (landscapeNow) 17.sp else 20.sp,
                        fontWeight = FontWeight.SemiBold, color = Cockpit.Text, maxLines = 1)
                }
                if (loopActive) {
                    CockpitOutlineButton(onClick = onNewLoop, minHeight = 48.dp) {
                        Text("Inna", color = Cockpit.Text, fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(Modifier.width(8.dp))
                }
                CockpitStartButton(onStart, enabled = true)
            }
            return@BottomPanel
        }
        when {
            // Kształt wyniku jeszcze przed policzeniem trasy: panel nie skacze, gdy trasa się pojawi
            loading && route == null -> CockpitSkeletonPanel("Wyznaczam trasy…")
            route == null && errorText != null && onRetry != null -> CockpitEmptyState(
                icon = AppIcon.Route, title = "Nie udało się wyznaczyć trasy", text = errorText,
                compact = true, error = true, actionLabel = "Spróbuj ponownie", onAction = onRetry
            )
            route == null -> Text(
                errorText ?: "Dodaj cel, aby wyznaczyć trasę.",
                color = if (errorText != null) Cockpit.SoftRed else Cockpit.Text, fontSize = 16.sp
            )
            else -> {
                Text(formatDuration(route.timeMs), fontFamily = NumberFont, fontSize = 50.sp,
                    fontWeight = FontWeight.Bold, lineHeight = 52.sp, color = Cockpit.Text,
                    style = TabularNums.copy(shadow = Shadow(Cockpit.Accent.copy(alpha = 0.30f), blurRadius = 28f)))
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(AppIcon.Car, contentDescription = null, tint = (if (CockpitMode.light) Color(0xFFC2410C) else Color(0xFFFF8A50)), modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(trafficNote, fontSize = 14.sp,
                            color = (if (CockpitMode.light) Color(0xFFC2410C) else Color(0xFFFF8A50)), fontWeight = FontWeight.SemiBold)
                    }
                }
                if (simulate) {
                    Text("Tryb testowy: symulacja jazdy", fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                        color = Cockpit.Accent)
                }
                if (errorText != null) {
                    Text(errorText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Cockpit.SoftRed)
                }
            }
        }
        // Pogoda na trasie (w poziomie ukryta, w pionie bez zmian)
        if (route != null && weather.isNotEmpty() && !landscapeNow) {
            Spacer(Modifier.height(10.dp))
            Surface(
                shape = CockpitShape.Card,
                color = Cockpit.Inset,
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.10f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.cockpitDepth(14.dp).padding(horizontal = 12.dp, vertical = 8.dp)) {
                    // Trzy równe kolumny: dłuższe opisy nie zlewają się ze sobą
                    Row(modifier = Modifier.fillMaxWidth()) {
                        weather.forEach { w ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                Text(w.label, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = PanelSubText)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(WeatherService.icon(w.rainChance), contentDescription = null,
                                        tint = Cockpit.Accent, modifier = Modifier.size(22.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("${w.temperatureC}°", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Cockpit.Text)
                                }
                                Text("deszcz ${w.rainChance}%",
                                    fontSize = 13.sp, fontWeight = FontWeight.Medium, color = PanelSubText, maxLines = 1)
                                Text("wiatr ${w.windKmh} km/h",
                                    fontSize = 13.sp, fontWeight = FontWeight.Medium, color = PanelSubText, maxLines = 1)
                            }
                        }
                    }
                    val maxRain = weather.maxOf { it.rainChance }
                    if (maxRain >= RAIN_HINT_PERCENT) {
                        Spacer(Modifier.height(4.dp))
                        Text("Uwaga: na trasie możliwy deszcz ($maxRain%) — weź przeciwdeszczówkę",
                            fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = if (CockpitMode.light) Color(0xFFB45309) else Color(0xFFFFB74D))
                        // Kręta trasa na mokrej nawierzchni: podpowiedź i jedno stuknięcie do „Najszybszej”
                        if (onSuggestFastest != null && suggestFastestForRain(profile, maxRain)) {
                            Spacer(Modifier.height(6.dp))
                            CockpitOutlineButton(onClick = onSuggestFastest, minHeight = 48.dp) {
                                Text("Mokro: przełącz na „Najszybszą”", color = Cockpit.Text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }

        // Dodatkowe akcje: stacje paliw, eksport GPX (w poziomie ukryte, w pionie bez zmian)
        if (route != null && !landscapeNow) {
            Spacer(Modifier.height(10.dp))
            HScrollRow(spacing = 8.dp) {
                CockpitOutlineButton(onClick = onFuel, minHeight = 48.dp) {
                    if (fuelLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp,
                            color = Cockpit.Accent, trackColor = Color.Transparent)
                        Spacer(Modifier.width(6.dp))
                    }
                    Icon(AppIcon.Fuel, contentDescription = null, tint = Cockpit.Accent, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Stacje na trasie", color = Cockpit.Text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                }
                CockpitOutlineButton(onClick = onExportGpx, minHeight = 48.dp) {
                    Text("Eksport GPX", color = Cockpit.Text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                }
                CockpitOutlineButton(onClick = { showManeuvers = true }, minHeight = 48.dp) {
                    Text("Manewry", color = Cockpit.Text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        if (comparison != null && route != null) {
            Spacer(Modifier.height(8.dp))
            Text("KRĘTOŚĆ WARIANTÓW", fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp,
                color = Cockpit.TextDim)
            Spacer(Modifier.height(4.dp))
            // Każdy wariant w osobnej kolumnie: nazwa nad kropkami (tekst przychodzi jako „Nazwa ●●○○○” rozdzielone spacjami)
            Row(modifier = Modifier.fillMaxWidth()) {
                comparison.split("   ").filter { it.isNotBlank() }.forEach { item ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                        Text(item.substringBeforeLast(' '), fontSize = 13.sp, fontWeight = FontWeight.Medium,
                            color = PanelSubText, maxLines = 1)
                        Text(item.substringAfterLast(' '), fontSize = 14.sp, color = Cockpit.Accent, maxLines = 1)
                    }
                }
            }
        }
        if (route != null) extra()
        if (loopActive) {
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CockpitOutlineButton(onClick = onNewLoop, minHeight = 48.dp) {
                    Icon(AppIcon.Loop, contentDescription = null, tint = Cockpit.Accent, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Inna pętla", color = Cockpit.Text, fontWeight = FontWeight.SemiBold)
                }
                CockpitOutlineButton(onClick = onSaveLoop, minHeight = 48.dp) {
                    Icon(AppIcon.Star, contentDescription = null, tint = Cockpit.Accent, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Zapisz pętlę", color = Cockpit.Text, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            CockpitStartButton(onStart, enabled = route != null && !loading, modifier = Modifier.weight(2f))
            if (onSaveRoute != null && route != null) {
                CockpitOutlineButton(onClick = onSaveRoute, modifier = Modifier.weight(1f).height(60.dp)) { Text("Zapisz", color = Cockpit.Text, fontWeight = FontWeight.Bold, fontSize = 17.sp) }
            }
        }
    }
}
