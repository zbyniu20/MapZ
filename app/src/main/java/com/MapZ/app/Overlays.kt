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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.layout.PaddingValues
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
    color: Color = Cockpit.Panel,
    content: @Composable () -> Unit
) {
    val source = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = color,
        shadowElevation = 8.dp,
        interactionSource = source,
        modifier = Modifier.size(size.dp).pressScale(source)
    ) {
        // Głębia (jasna krawędź od góry, ciemna od dołu) i zapadanie się przy dotyku
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize().cockpitDepth((size / 2f).dp)) { content() }
    }
}

/**
 * Mały zaokrąglony przycisk z ikonką i tekstem (rząd skrótów pod wyszukiwarką): grafitowa pigułka z głębią,
 * a wybrany jest limonkowy, z poświatą i odblaskiem. Reaguje na dotyk (zapada się), min. ok. 44 dp wysokości.
 */
@Composable
fun ChipButton(
    label: String,
    icon: ImageVector? = null,
    selected: Boolean = false,
    onClick: () -> Unit
) {
    val source = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        shape = CockpitShape.Pill,
        color = if (selected) Color.Transparent else Cockpit.Panel.copy(alpha = 0.97f),
        border = if (selected) null else BorderStroke(1.dp, if (CockpitMode.light) Cockpit.Line else Color.White.copy(alpha = 0.14f)),
        interactionSource = source,
        modifier = (if (selected) Modifier else Modifier.cockpitShadow(5.dp, CockpitShape.Pill))
            .pressScale(source, 0.95f).drawBehind {
            if (selected) {
                // Płaskie wypełnienie akcentem (bez halo i połysku)
                drawRoundRect(Cockpit.Accent, cornerRadius = CornerRadius(size.height / 2f))
            }
        }
    ) {
        Row(
            modifier = (if (selected) Modifier else Modifier.cockpitDepth(28.dp)).padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp),
                    tint = if (selected) Cockpit.OnAccent else Cockpit.Accent)
                Spacer(Modifier.width(7.dp))
            }
            Text(label, fontSize = 15.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = if (selected) Cockpit.OnAccent else Cockpit.Text, maxLines = 1)
        }
    }
}

/**
 * Przycisk z ramką w stylu Cockpit (zamiast OutlinedButton): pigułka z cienką jasną obwódką, min. 52 dp,
 * zapada się przy dotyku. Zawartość (ikona + tekst) dziedziczy jasny kolor tekstu, a po wyłączeniu jest przygaszona.
 */
@Composable
fun CockpitOutlineButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    minHeight: Dp = 52.dp,
    content: @Composable RowScope.() -> Unit
) {
    val source = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = CockpitShape.Pill,
        // Obrys i tło z koloru tekstu motywu: widoczne i na jasnym, i na ciemnym tle (biały obrys znikał na jasnym)
        color = Cockpit.Text.copy(alpha = if (enabled) 0.06f else 0.03f),
        contentColor = if (enabled) Cockpit.Text else Cockpit.TextDim.copy(alpha = 0.5f),
        border = BorderStroke(1.5.dp, Cockpit.Text.copy(alpha = if (enabled) 0.32f else 0.14f)),
        interactionSource = source,
        modifier = modifier.heightIn(min = minHeight).pressScale(source)
    ) {
        androidx.compose.material3.ProvideTextStyle(TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold)) {
            Row(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                content = content
            )
        }
    }
}

/** Dolny panel z zaokrąglonymi rogami. */
/** Przezroczystość paneli nad mapą: mapa prześwituje, a tekst jest nadal czytelny. */
// Panele prawie nieprzezroczyste: mapa nie prześwituje spod tekstu (wcześniej 0.78 — napisy były słabo widoczne)
const val GLASS_ALPHA = 0.97f

/** Jasny szary do drugorzędnych napisów na grafitowych panelach (dobrze czytelny, ale słabszy niż biały). */
val PanelSubText: Color get() = if (CockpitMode.light) Cockpit.TextDim else Color(0xFFD0D5DC)

@Composable
fun BottomPanel(content: @Composable () -> Unit) {
    Surface(
        shape = CockpitShape.Sheet,
        color = Cockpit.Panel.copy(alpha = GLASS_ALPHA),
        contentColor = Cockpit.Text,   // domyślny kolor napisów: jasny, czytelny na grafitowym tle
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.10f)),
        shadowElevation = 10.dp,
        modifier = Modifier.fillMaxWidth().enterMotion(fromBottom = true)
    ) {
        Column(modifier = Modifier.cockpitDepth(28.dp).padding(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 18.dp)) {
            // "uchwyt" jak w Mapach Google
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Surface(
                    shape = CockpitShape.Pill,
                    color = if (CockpitMode.light) Cockpit.TextDim.copy(alpha = 0.4f) else Color.White.copy(alpha = 0.28f),
                    modifier = Modifier.width(40.dp).height(5.dp)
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
        val searchSource = remember { MutableInteractionSource() }
        Surface(
            onClick = onSearch,
            shape = RoundedCornerShape(30.dp),
            color = Cockpit.Panel.copy(alpha = GLASS_ALPHA),
            border = BorderStroke(1.dp, if (CockpitMode.light) Cockpit.Line else Color.White.copy(alpha = 0.10f)),
            interactionSource = searchSource,
            modifier = Modifier.cockpitShadow(10.dp, RoundedCornerShape(30.dp)).fillMaxWidth().height(60.dp)
                .pressScale(searchSource, 0.98f)
        ) {
            Row(modifier = Modifier.cockpitDepth(30.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onMenu) { Icon(AppIcon.Menu, contentDescription = "Menu", tint = Cockpit.Text) }
                Text(
                    "Szukaj tutaj",
                    color = Cockpit.TextDim,
                    fontSize = 17.sp,
                    modifier = Modifier.weight(1f)
                )
                // Limonkowy „guzik” lupy z poświatą
                Box(
                    modifier = Modifier.padding(end = 10.dp).size(42.dp).drawBehind {
                        drawCircle(Cockpit.Accent, size.minDimension / 2f)
                    },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(AppIcon.Search, contentDescription = "Szukaj", tint = Cockpit.OnAccent, modifier = Modifier.size(22.dp))
                }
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
                Text(place.name, fontSize = 24.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold, color = Cockpit.Text,
                    maxLines = 2, overflow = TextOverflow.Ellipsis)
                val info = listOfNotNull(
                    distanceFromMeM?.let { formatDistanceShort(it) + " stąd" },
                    place.detail.ifBlank { null }
                ).joinToString(" · ")
                if (info.isNotBlank()) {
                    Text(info, fontSize = 14.sp,
                        color = Cockpit.TextDim, maxLines = 2,
                        overflow = TextOverflow.Ellipsis)
                }
            }
            IconButton(onClick = onClose) { Icon(AppIcon.Close, contentDescription = "Zamknij", tint = Cockpit.Text) }
        }
        Spacer(Modifier.height(14.dp))
        HScrollRow(spacing = 8.dp) {
            CockpitStartButton(onDirections, enabled = true, label = "Trasa", icon = AppIcon.Route)
            CockpitOutlineButton(onClick = onStart) {
                Icon(AppIcon.Play, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Start")
            }
            if (hasRoute) {
                CockpitOutlineButton(onClick = onAddStop) {
                    Icon(AppIcon.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Przystanek")
                }
            }
            CockpitOutlineButton(onClick = onToggleFavorite) {
                Icon(AppIcon.Star, contentDescription = null, modifier = Modifier.size(18.dp),
                    tint = if (isFavorite) Cockpit.Accent else Cockpit.Text)
                Spacer(Modifier.width(4.dp))
                Text(if (isFavorite) "Zapisano" else "Zapisz")
            }
            CockpitOutlineButton(onClick = onSetHome) { Text("Ustaw jako dom") }
            CockpitOutlineButton(onClick = onSetWork) { Text("Ustaw jako pracę") }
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
    onStartMove: (Int) -> Unit = {},
    onMove: (Int, Int) -> Unit = { _, _ -> }
) {
    Column(modifier = Modifier.statusBarsPadding().padding(horizontal = 12.dp, vertical = 8.dp).enterMotion()) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Cockpit.Panel.copy(alpha = GLASS_ALPHA),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
            shadowElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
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
                                shape = RoundedCornerShape(10.dp),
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
                            modifier = Modifier.padding(start = 22.dp, top = 2.dp).clickable { expanded = false })
                    }
                    if (!collapsedList && waypoints.size > 5) {
                        Text("… i jeszcze ${waypoints.size - 5}", fontSize = 13.sp,
                            color = Cockpit.TextDim,
                            modifier = Modifier.padding(start = 22.dp))
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    IconButton(onClick = onSwap) { Text("⇅", fontSize = 22.sp, color = Cockpit.Text) }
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
                            drawRoundRect(Cockpit.Accent, cornerRadius = CornerRadius(16.dp.toPx()))
                        }
                    }
                ) {
                    Column(
                        modifier = (if (sel) Modifier else Modifier.cockpitDepth(16.dp)).padding(vertical = 10.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            profileLabel(prof).uppercase(), fontSize = 12.sp, fontWeight = FontWeight.Bold,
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
            val optionsSource = remember { MutableInteractionSource() }
            Surface(
                onClick = onOptions,
                shape = CockpitShape.Card,
                color = Cockpit.Panel.copy(alpha = 0.95f),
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
                        style = TextStyle(shadow = Shadow(Cockpit.Accent.copy(alpha = 0.35f), blurRadius = 24f)))
                    Text(
                        if (landscapeNow) "${formatKm(route.distanceM)} · ${arrivalClock(route.timeMs)}"
                        else "${formatKm(route.distanceM)} · przyjazd ${arrivalClock(route.timeMs)}",
                        fontFamily = NumberFont, fontSize = if (landscapeNow) 17.sp else 20.sp,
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
            loading && route == null -> Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp,
                    color = Cockpit.Accent, trackColor = Color.Transparent)
                Spacer(Modifier.width(12.dp))
                Text("Wyznaczam trasy…", fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = Cockpit.Text)
            }
            route == null -> Text(
                errorText ?: "Dodaj cel, aby wyznaczyć trasę.",
                color = if (errorText != null) Cockpit.SoftRed else Cockpit.Text, fontSize = 16.sp
            )
            else -> {
                Text(formatDuration(route.timeMs), fontFamily = NumberFont, fontSize = 50.sp,
                    fontWeight = FontWeight.Bold, lineHeight = 52.sp, color = Cockpit.Text,
                    style = TextStyle(shadow = Shadow(Cockpit.Accent.copy(alpha = 0.30f), blurRadius = 28f)))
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
                shape = RoundedCornerShape(14.dp),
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
                    if (maxRain >= 50) {
                        Spacer(Modifier.height(4.dp))
                        Text("Uwaga: na trasie możliwy deszcz ($maxRain%) — weź przeciwdeszczówkę",
                            fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = if (CockpitMode.light) Color(0xFFB45309) else Color(0xFFFFB74D))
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

@Composable
fun RouteOptionsDialog(avoid: AvoidOptions, onChange: (AvoidOptions) -> Unit, onDismiss: () -> Unit) {
    CockpitDialog(
        kicker = "TRASA",
        title = "Opcje trasy",
        onDismiss = onDismiss,
        actions = {
            CockpitStartButton(onClick = onDismiss, enabled = true, modifier = Modifier.weight(1f), label = "Gotowe", icon = null)
        }
    ) {
        CockpitSectionLabel("UNIKAJ")
        Spacer(Modifier.height(4.dp))
        CockpitSwitchRow("Autostrad i ekspresówek", avoid.highways) { onChange(avoid.copy(highways = it)) }
        CockpitDivider()
        CockpitSwitchRow("Promów", avoid.ferries) { onChange(avoid.copy(ferries = it)) }
        CockpitDivider()
        CockpitSwitchRow("Dróg nieutwardzonych", avoid.unpaved) { onChange(avoid.copy(unpaved = it)) }
    }
}

/** Planowanie pętli (wycieczka z powrotem do startu). */
@Composable
fun RoundTripDialog(loading: Boolean, onPlan: (Int, String) -> Unit, onDismiss: () -> Unit) {
    var km by remember { mutableFloatStateOf(100f) }
    var curvy by remember { mutableStateOf("kreta") }
    CockpitDialog(
        kicker = "PĘTLA",
        title = "Zaplanuj pętlę",
        onDismiss = onDismiss,
        actions = {
            CockpitGhostButton("Anuluj", onDismiss, Modifier.weight(1f), enabled = !loading)
            CockpitStartButton(
                onClick = { onPlan(km.toInt(), curvy) }, enabled = !loading,
                modifier = Modifier.weight(1.3f), label = "Wyznacz", icon = null
            )
        }
    ) {
        Text("Wycieczka z Twojej pozycji z powrotem do startu.", fontSize = 15.sp, color = Cockpit.TextDim)
        Spacer(Modifier.height(14.dp))
        CockpitSectionLabel("DŁUGOŚĆ")
        // Duża liczba, czytelna jednym spojrzeniem; suwak pod nią
        Row(verticalAlignment = Alignment.Bottom) {
            Text("${km.toInt()}", fontFamily = NumberFont, fontSize = 48.sp, fontWeight = FontWeight.Bold,
                color = Cockpit.Accent)
            Spacer(Modifier.width(6.dp))
            Text("km", fontSize = 18.sp, color = Cockpit.TextDim, modifier = Modifier.padding(bottom = 9.dp))
        }
        CockpitSlider(value = km, onChange = { km = it }, range = 30f..300f, steps = 26)
        Spacer(Modifier.height(10.dp))
        CockpitSectionLabel("RODZAJ")
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ChipButton("Kręta", selected = curvy == "kreta", onClick = { curvy = "kreta" })
            ChipButton("Bardzo kręta", selected = curvy == "bardzo", onClick = { curvy = "bardzo" })
        }
        if (loading) {
            Spacer(Modifier.height(10.dp))
            CockpitProgressRow("Szukam ciekawej pętli…")
        }
    }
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
    CockpitDialog(
        kicker = "PALIWO",
        title = "Stacje na trasie",
        onDismiss = onDismiss,
        scroll = false,   // lista stacji sama się przewija
        dismissOnClickOutside = !loading,   // w czasie szukania przypadkowe stuknięcie obok nie zamyka okna
        actions = { CockpitGhostButton("Zamknij", onDismiss, Modifier.weight(1f)) }
    ) {
        when {
            loading -> CockpitProgressRow("Szukam stacji wzdłuż trasy…")
            error != null -> Column {
                Text(error, fontSize = 15.sp, color = Cockpit.Danger)
                Spacer(Modifier.height(10.dp))
                CockpitGhostButton("Spróbuj ponownie", onRetry, Modifier.fillMaxWidth())
            }
            ahead.isEmpty() -> Text("Nie znaleziono stacji w pobliżu trasy.", fontSize = 15.sp, color = Cockpit.TextDim)
            else -> LazyColumn(modifier = Modifier.heightIn(max = 380.dp)) {
                items(ahead) { st ->
                    Column {
                        CockpitRow(onClick = { onPick(st) }) {
                            CockpitBadge(AppIcon.Fuel)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(st.name, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = Cockpit.Text,
                                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                                val inKm = formatDistanceShort((st.distanceFromStartM - alongM).coerceAtLeast(0.0))
                                Text("za $inKm", fontSize = 14.sp, color = Cockpit.TextDim)
                            }
                            Spacer(Modifier.width(8.dp))
                            Text("Dodaj", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Cockpit.Accent)
                        }
                        CockpitDivider()
                    }
                }
            }
        }
    }
}

/**
 * Mały, dyskretny pasek stacji paliw (zamiast dużego okna, które zasłaniało mapę).
 * Szukanie: jedna wąska linijka z kółkiem. Wynik: rząd kart przewijany w bok (nazwa, odległość, „+”);
 * stuknięcie w kartę dodaje stację do trasy. Stacje są też zaznaczone na mapie, więc mapa zostaje widoczna.
 * Pasek nie zamyka się od stuknięcia w mapę, tylko przyciskiem ✕.
 */
@Composable
fun FuelStrip(
    stations: List<FuelStation>,
    loading: Boolean,
    error: String?,
    alongM: Double,
    onPick: (FuelStation) -> Unit,
    onRetry: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ahead = stations.filter { it.distanceFromStartM >= alongM - 200 }.take(12)
    val failed = ahead.isEmpty() && !loading && error != null
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Cockpit.Panel.copy(alpha = 0.95f),
        contentColor = Cockpit.Text,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.10f)),
        shadowElevation = 10.dp,
        modifier = modifier
    ) {
        Column(modifier = Modifier.cockpitDepth(22.dp).padding(start = 14.dp, end = 4.dp, top = 2.dp, bottom = 8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                val headline = when {
                    ahead.isNotEmpty() -> "STACJE NA TRASIE · ${ahead.size}"
                    loading -> "SZUKAM STACJI…"
                    failed -> "BRAK POŁĄCZENIA Z SERWERAMI MAP"
                    else -> "BRAK STACJI PRZY TRASIE"
                }
                Icon(AppIcon.Fuel, contentDescription = null, modifier = Modifier.size(16.dp),
                    tint = if (failed) Cockpit.Danger else Cockpit.Accent)
                Spacer(Modifier.width(6.dp))
                Text(headline, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp,
                    color = if (failed) Cockpit.Danger else Cockpit.TextDim, maxLines = 1, overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f))
                if (loading && ahead.isEmpty()) {
                    androidx.compose.material3.CircularProgressIndicator(
                        modifier = Modifier.size(16.dp), strokeWidth = 2.dp,
                        color = Cockpit.Accent, trackColor = Color.Transparent
                    )
                    Spacer(Modifier.width(6.dp))
                }
                Surface(onClick = onDismiss, shape = CockpitShape.Pill, color = Color.Transparent,
                    modifier = Modifier.size(44.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(AppIcon.Close, contentDescription = "Zamknij", tint = Cockpit.TextDim, modifier = Modifier.size(20.dp))
                    }
                }
            }
            if (failed) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(end = 10.dp)) {
                    Text(error ?: "", fontSize = 12.sp, color = Cockpit.TextDim, maxLines = 3, overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f))
                    Spacer(Modifier.width(10.dp))
                    Surface(onClick = onRetry, shape = CockpitShape.Pill, color = Cockpit.PanelHigh,
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f))) {
                        Text("Ponów", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Cockpit.Accent,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 13.dp))
                    }
                }
            } else if (ahead.isNotEmpty()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(end = 10.dp)) {
                    items(ahead) { st ->
                        val source = remember { MutableInteractionSource() }
                        Surface(
                            onClick = { onPick(st) },
                            shape = CockpitShape.Card,
                            color = Cockpit.PanelHigh,
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                            interactionSource = source,
                            modifier = Modifier.width(158.dp).pressScale(source, 0.97f)
                        ) {
                            Row(
                                modifier = Modifier.heightIn(min = 56.dp).padding(start = 12.dp, end = 10.dp, top = 8.dp, bottom = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(st.name, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Cockpit.Text,
                                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("za " + formatDistanceShort((st.distanceFromStartM - alongM).coerceAtLeast(0.0)),
                                        fontSize = 13.sp, color = Cockpit.TextDim)
                                }
                                Spacer(Modifier.width(6.dp))
                                Text("+", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Cockpit.Accent)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OptionRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, modifier = Modifier.weight(1f), color = Cockpit.Text, fontSize = 16.sp)
        androidx.compose.material3.Switch(
            checked = checked, onCheckedChange = onChange,
            colors = androidx.compose.material3.SwitchDefaults.colors(
                checkedThumbColor = Cockpit.OnAccent, checkedTrackColor = Cockpit.Accent,
                uncheckedThumbColor = Cockpit.TextDim, uncheckedTrackColor = Cockpit.PanelHigh,
                uncheckedBorderColor = Cockpit.Line
            )
        )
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
    onTopStack: (Int) -> Unit = {},
    classic: Boolean = false,
    simSpeedKmh: Int = 60,
    onSimSpeed: (Int) -> Unit = {},
    stopLabel: String? = null
) {
    // Cyfry tabelaryczne ("tnum"): wszystkie cyfry mają tę samą szerokość, więc prędkość, dystans i czas dojazdu
    // nie "pływają" przy zmianie wartości (obie czcionki, Barlow Condensed i Inter, mają tę funkcję)
    androidx.compose.material3.ProvideTextStyle(
        androidx.compose.material3.LocalTextStyle.current.merge(TextStyle(fontFeatureSettings = "tnum"))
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
        } else {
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
                onPanelHeight = onPanelHeight, onTopStack = onTopStack,
                simSpeedKmh = simSpeedKmh, onSimSpeed = onSimSpeed,
                stopLabel = stopLabel
            )
        }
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
                // Płynne zanikanie przy krawędzi, na której rząd da się jeszcze przewinąć (zamiast twardego ucięcia)
                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                .drawWithContent {
                    drawContent()
                    val fade = 44.dp.toPx()
                    if (state.canScrollForward) {
                        // Zanika tuż przed strzałką „dalej” (ona zajmuje ostatnie ok. 44 dp)
                        drawRect(
                            Brush.horizontalGradient(listOf(Color.Black, Color.Transparent), startX = size.width - 96.dp.toPx(), endX = size.width - 40.dp.toPx()),
                            blendMode = BlendMode.DstIn
                        )
                    }
                    if (state.canScrollBackward) {
                        drawRect(
                            Brush.horizontalGradient(listOf(Color.Transparent, Color.Black), startX = 0f, endX = fade),
                            blendMode = BlendMode.DstIn
                        )
                    }
                }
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
                color = Cockpit.Accent,
                shadowElevation = 6.dp,
                modifier = Modifier.align(Alignment.CenterEnd).size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(AppIcon.ChevronRight, contentDescription = "Przewiń dalej",
                        tint = Cockpit.OnAccent, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}


/** Pasek trybu „Własna trasa”: stuknięcia w mapę dodają kolejne punkty. */
@Composable
fun DrawRouteBar(count: Int, onUndo: () -> Unit, onClear: () -> Unit, onDone: () -> Unit, onCancel: () -> Unit) {
    Surface(
        shape = CockpitShape.Sheet,
        color = Cockpit.Panel.copy(alpha = GLASS_ALPHA),
        contentColor = Cockpit.Text,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.10f)),
        shadowElevation = 8.dp,
        modifier = Modifier.statusBarsPadding().padding(horizontal = 12.dp, vertical = 8.dp).fillMaxWidth().enterMotion()
    ) {
        Column(modifier = Modifier.cockpitDepth(28.dp).padding(horizontal = 16.dp, vertical = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onCancel) { Icon(AppIcon.Back, contentDescription = "Anuluj", tint = Cockpit.Text) }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Własna trasa", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Cockpit.Text)
                    Text(
                        if (count == 0) "Stuknij mapę, żeby dodać punkt startu"
                        else "Punkty: $count · stuknij mapę, żeby dodać kolejny",
                        fontSize = 13.sp,
                        color = Cockpit.TextDim
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CockpitOutlineButton(onClick = onUndo, enabled = count > 0) { Text("Cofnij") }
                CockpitOutlineButton(onClick = onClear, enabled = count > 0) { Text("Wyczyść") }
                Spacer(Modifier.weight(1f))
                CockpitStartButton(onDone, enabled = count >= 2, label = "Gotowe", icon = null)
            }
        }
    }
}

/**
 * Lista wszystkich manewrów trasy: numer, kilometr trasy, tekst, kod znaku (z serwera) i współrzędne.
 * Służy do sprawdzenia, gdzie trasa zjeżdża z autostrady, zawraca albo robi dziwne rondo.
 */
@Composable
fun ManeuverListDialog(route: RouteResult, onDismiss: () -> Unit) {
    // Kilometr trasy, na którym zaczyna się każdy manewr: suma długości odcinków poprzednich manewrów
    val atM = remember(route) {
        val out = ArrayList<Double>()
        var acc = 0.0
        for (ins in route.instructions) { out.add(acc); acc += ins.distanceM }
        out
    }
    CockpitDialog(
        kicker = "TRASA",
        title = "Manewry (${route.instructions.size})",
        onDismiss = onDismiss,
        scroll = false,
        actions = { CockpitGhostButton("Zamknij", onDismiss, Modifier.weight(1f)) }
    ) {
        LazyColumn(modifier = Modifier.heightIn(max = 460.dp)) {
            items(route.instructions.size) { i ->
                val ins = route.instructions[i]
                val pt = route.points.getOrNull(ins.startIndex)
                Column(modifier = Modifier.padding(vertical = 6.dp)) {
                    Text(
                        "${i + 1}. ${String.format(java.util.Locale.US, "%.2f", atM[i] / 1000.0)} km · ${ins.text}",
                        fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Cockpit.Text
                    )
                    Text(
                        "znak ${ins.sign} · odcinek ${formatDistanceShort(ins.distanceM)}" +
                                (if (pt != null) " · " + String.format(java.util.Locale.US, "%.5f, %.5f", pt.lat, pt.lon) else ""),
                        fontSize = 12.sp, color = Cockpit.TextDim
                    )
                }
            }
        }
    }
}