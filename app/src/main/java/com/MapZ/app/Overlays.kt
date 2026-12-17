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
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.material3.PlainTooltip
import androidx.compose.animation.core.tween
import android.content.res.Configuration
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// =====================================================================
// Drobne elementy
// =====================================================================

/**
 * Podpowiedź z nazwą przycisku po długim naciśnięciu (dla przycisków z samą ikoną). Gdy [hint] jest null, nic nie dodaje.
 * Długie naciśnięcie obsługuje TooltipBox, więc zwykłe stuknięcie dalej wywołuje przycisk.
 */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun HintBox(hint: String?, content: @Composable () -> Unit) {
    if (hint == null) { content(); return }
    androidx.compose.material3.TooltipBox(
        positionProvider = androidx.compose.material3.TooltipDefaults.rememberTooltipPositionProvider(),
        tooltip = { PlainTooltip { Text(hint) } },
        state = androidx.compose.material3.rememberTooltipState(),
        content = content
    )
}

/** Okrągły przycisk na mapie (jak w Mapach Google). */
@Composable
fun MapRoundButton(
    onClick: () -> Unit,
    size: Int = 52,
    color: Color = Cockpit.Panel,
    hint: String? = null,
    content: @Composable () -> Unit
) {
    val source = remember { MutableInteractionSource() }
    // Styl Bursztyn: zaokrąglony kwadrat (jak przyciski na desce rozdzielczej) zamiast koła
    val radius = if (CockpitMode.amber) size * 0.47f else size / 2f
    // Szkło: przycisk w domyślnym kolorze panelu to półprzezroczysta kapsuła (przyciski w kolorze akcentu bez zmian)
    val tint = if (CockpitMode.glass && color == Cockpit.Panel) panelColor(PanelKind.Pill) else color
    HintBox(hint) { Surface(
        onClick = onClick,
        shape = cockpitRoundShape(size.toFloat()),
        color = tint,
        shadowElevation = glassElevation(8.dp),
        interactionSource = source,
        modifier = Modifier.glassShadow().size(size.dp).pressScale(source)
    ) {
        // Głębia (jasna krawędź od góry, ciemna od dołu) i zapadanie się przy dotyku
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize().cockpitDepth(radius.dp)) { content() }
    } }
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
    onClick: () -> Unit,
    compact: Boolean = false   // ciaśniejszy chip: rząd skrótów na ekranie głównym mieści więcej pozycji
) {
    val source = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        shape = CockpitShape.Pill,
        color = if (selected) Color.Transparent else if (CockpitMode.glass) panelColor(PanelKind.Pill) else Cockpit.Panel,
        border = if (selected) null else BorderStroke(1.dp,
            if (CockpitMode.glass) GlassTokens.baseBorder else if (CockpitMode.light) Cockpit.Line else Color.White.copy(alpha = 0.14f)),
        interactionSource = source,
        modifier = (if (selected) Modifier else Modifier.cockpitShadow(5.dp, CockpitShape.Pill))
            .pressScale(source, 0.95f).drawBehind {
            if (selected) {
                // Płaskie wypełnienie akcentem (bez halo i połysku)
                (CockpitShape.Pill.createOutline(size, layoutDirection, this) as? androidx.compose.ui.graphics.Outline.Generic)?.let { drawPath(it.path, Cockpit.AccentFill) } ?: drawRoundRect(Cockpit.AccentFill, cornerRadius = CornerRadius(size.height / 2f))
            }
        }
    ) {
        Row(
            modifier = (if (selected) Modifier else Modifier.cockpitDepth(28.dp)).padding(horizontal = if (compact) 12.dp else 16.dp, vertical = if (compact) 10.dp else 12.dp),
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
        color = panelColor(PanelKind.Sheet),
        contentColor = Cockpit.Text,   // domyślny kolor napisów: jasny, czytelny na grafitowym tle
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.10f)),
        shadowElevation = glassElevation(10.dp),
        modifier = Modifier.fillMaxWidth().enterMotion(fromBottom = true).glassShadow()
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
fun ManeuverIcon(sign: Int, sizeDp: Int, color: Color = Color.White, kind: Int = 0) {
    val px = with(LocalDensity.current) { sizeDp.dp.roundToPx() }
    val argb = android.graphics.Color.argb(
        (color.alpha * 255).toInt(), (color.red * 255).toInt(), (color.green * 255).toInt(), (color.blue * 255).toInt()
    )
    // Rondo: numer zjazdu (kind = ROUND_KIND + numer, jak w rampKind) wybiera kąt wyjazdu na ikonie
    // Kierunek z geometrii (kind > ROUND_DIR_KIND) to prawo/prosto/lewo = zjazd 1/2/3 na rondzie czteroramiennym
    val roundExit = when {
        sign != Sign.ROUNDABOUT -> 0
        kind > CockpitManeuverIcons.ROUND_DIR_KIND -> kind - CockpitManeuverIcons.ROUND_DIR_KIND
        kind >= CockpitManeuverIcons.ROUND_KIND -> kind - CockpitManeuverIcons.ROUND_KIND
        else -> 0
    }
    val bmp = remember(sign, px, argb, roundExit) { ManeuverIcons.bitmap(sign, px, argb, roundExit).asImageBitmap() }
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
    showCategoryChips: Boolean = false,
    recent: List<Place> = emptyList(),
    onRecentPlace: (Place) -> Unit = {},
    collapsed: Boolean = false   // przy przesuwaniu mapy zostaje sama wyszukiwarka, rzędy skrótów chowają się
) {
    Column(modifier = Modifier.statusBarsPadding().padding(horizontal = 12.dp, vertical = 8.dp).enterMotion()) {
        val searchSource = remember { MutableInteractionSource() }
        Surface(
            onClick = onSearch,
            shape = cockpitPanelShape(30.dp),
            color = panelColor(PanelKind.Pill),
            border = BorderStroke(1.dp, if (CockpitMode.glass) GlassTokens.baseBorder else if (CockpitMode.light) Cockpit.Line else Color.White.copy(alpha = 0.10f)),
            interactionSource = searchSource,
            modifier = Modifier.cockpitShadow(10.dp, cockpitPanelShape(30.dp)).fillMaxWidth().height(60.dp)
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
                    modifier = Modifier.padding(end = 6.dp).size(48.dp)
                        .background(Cockpit.AccentFill, cockpitRoundShape(48f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(AppIcon.Search, contentDescription = "Szukaj", tint = Cockpit.OnAccent, modifier = Modifier.size(22.dp))
                }
            }
        }
        androidx.compose.animation.AnimatedVisibility(
            visible = !collapsed,
            enter = androidx.compose.animation.fadeIn(motionEnter()) + androidx.compose.animation.expandVertically(),
            exit = androidx.compose.animation.fadeOut(motionExit()) + androidx.compose.animation.shrinkVertically()
        ) {
        Column {
        Spacer(Modifier.height(10.dp))
        HScrollRow(spacing = 8.dp) {
            ChipButton(if (hasHome) "Dom" else "Ustaw dom", AppIcon.Home, onClick = onHome, compact = true)
            ChipButton(if (hasWork) "Praca" else "Ustaw pracę", AppIcon.Work, onClick = onWork, compact = true)
            ChipButton("Zapisane", AppIcon.Star, onClick = onSaved, compact = true)
            ChipButton("Pętla", AppIcon.Loop, onClick = onRoundTrip, compact = true)
            ChipButton("Własna trasa", AppIcon.Route, onClick = onDrawRoute, compact = true)
            ChipButton("Ostatnie trasy", AppIcon.History, onClick = onRecent, compact = true)
            ChipButton("Import GPX", AppIcon.Add, onClick = onImportGpx, compact = true)
        }
        // Rząd kategorii (stacje, kawa, warsztaty, parkingi, widoki…): domyślnie wyłączony (ktoś go celowo usunął),
        // włączany w Ustawieniach. Kafelki ostatnich wyszukiwań (RecentTiles) zostają usunięte.
        if (showCategoryChips) {
            Spacer(Modifier.height(8.dp))
            CategoryChips(activeCategory, onCategory)
        }
        }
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
    onClose: () -> Unit,
    onSetDestination: (() -> Unit)? = null   // przy trasie: zmienia tylko cel (ostatni punkt), bez ruszania startu i przystanków
) {
    BottomPanel {
        Row(verticalAlignment = Alignment.Top) {
            Column(modifier = Modifier.weight(1f)) {
                Text(place.name, fontSize = 24.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold, color = Cockpit.Text,
                    maxLines = 2, overflow = TextOverflow.Ellipsis)
                // Godziny otwarcia (jeśli źródło je podało) w osobnym wierszu, reszta opisu w jednym
                val parts = place.detail.split(" · ").filter { it.isNotBlank() }
                val hours = parts.firstOrNull { it.startsWith("Godziny:") }?.removePrefix("Godziny:")?.trim()
                val info = listOfNotNull(
                    distanceFromMeM?.let { formatDistanceShort(it) + " stąd" },
                    parts.filterNot { it.startsWith("Godziny:") }.joinToString(" · ").ifBlank { null }
                ).joinToString(" · ")
                if (info.isNotBlank()) {
                    Text(info, fontSize = 14.sp,
                        color = Cockpit.TextDim, maxLines = 2,
                        overflow = TextOverflow.Ellipsis)
                }
                if (hours != null) {
                    Text("Otwarte: $hours", fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                        color = Cockpit.Text, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
            // Dom i praca są rzadkie, więc siedzą w menu ⋮, a na wierzchu zostają działania na co dzień
            var menuOpen by remember { mutableStateOf(false) }
            Box {
                IconButton(onClick = { menuOpen = true }) {
                    Icon(AppIcon.Menu, contentDescription = "Więcej", tint = Cockpit.Text)
                }
                androidx.compose.material3.DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    androidx.compose.material3.DropdownMenuItem(
                        text = { Text("Ustaw jako dom") },
                        onClick = { menuOpen = false; onSetHome() }
                    )
                    androidx.compose.material3.DropdownMenuItem(
                        text = { Text("Ustaw jako pracę") },
                        onClick = { menuOpen = false; onSetWork() }
                    )
                }
            }
            IconButton(onClick = onClose) { Icon(AppIcon.Close, contentDescription = "Zamknij", tint = Cockpit.Text) }
        }
        Spacer(Modifier.height(14.dp))
        // Trasa, Start i Zapisz zawsze na wierzchu
        HScrollRow(spacing = 8.dp) {
            CockpitStartButton(onDirections, enabled = true, label = "Trasa", icon = AppIcon.Route)
            CockpitOutlineButton(onClick = onStart) {
                Icon(AppIcon.Play, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Start")
            }
            CockpitOutlineButton(onClick = onToggleFavorite) {
                Icon(AppIcon.Star, contentDescription = null, modifier = Modifier.size(18.dp),
                    tint = if (isFavorite) Cockpit.Accent else Cockpit.Text)
                Spacer(Modifier.width(4.dp))
                Text(if (isFavorite) "Zapisano" else "Zapisz")
            }
            if (hasRoute) {
                CockpitOutlineButton(onClick = onAddStop) {
                    Icon(AppIcon.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Dodaj punkt pośredni")
                }
                if (onSetDestination != null) {
                    CockpitOutlineButton(onClick = onSetDestination) {
                        Icon(AppIcon.Route, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Cel")
                    }
                }
            }
        }
    }
}

/**
 * Karta miejsca stuknętego na mapie w czasie jazdy: dodanie punktu pośredniego albo zmiana celu (trasa przelicza się od razu).
 * Bez „Start” i „Trasa”, bo nawigacja już trwa.
 */
@Composable
fun NavPlaceCard(
    place: Place,
    distanceFromMeM: Double?,
    onAddStop: () -> Unit,
    onSetDestination: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        BottomPanel {
            Row(verticalAlignment = Alignment.Top) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(place.name, fontSize = 22.sp, lineHeight = 26.sp, fontWeight = FontWeight.Bold, color = Cockpit.Text,
                        maxLines = 2, overflow = TextOverflow.Ellipsis)
                    val info = listOfNotNull(
                        distanceFromMeM?.let { formatDistanceShort(it) + " stąd" },
                        place.detail.split(" · ").filter { it.isNotBlank() && !it.startsWith("Godziny:") }
                            .joinToString(" · ").ifBlank { null }
                    ).joinToString(" · ")
                    if (info.isNotBlank()) {
                        Text(info, fontSize = 14.sp, color = Cockpit.TextDim, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                }
                IconButton(onClick = onClose) { Icon(AppIcon.Close, contentDescription = "Zamknij", tint = Cockpit.Text) }
            }
            Spacer(Modifier.height(12.dp))
            HScrollRow(spacing = 8.dp) {
                CockpitStartButton(onAddStop, enabled = true, label = "Dodaj punkt pośredni", icon = AppIcon.Add)
                CockpitOutlineButton(onClick = onSetDestination) {
                    Icon(AppIcon.Route, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Cel")
                }
            }
        }
    }
}

// =====================================================================
// 3. Wyznaczanie trasy (podgląd przed startem)
// =====================================================================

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
                checkedThumbColor = Cockpit.OnAccent, checkedTrackColor = Cockpit.AccentFill,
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
    corners: List<Corner> = emptyList(),
    altitudeM: Double? = null,
    lanes: List<Lane>? = null,
    altSavingMin: Int? = null,
    onAcceptAlt: () -> Unit = {},
    onDismissAlt: () -> Unit = {},
    onPanelHeight: (Int) -> Unit = {},
    onTopStack: (Int) -> Unit = {},
    simSpeedKmh: Int = 60,
    onSimSpeed: (Int) -> Unit = {},
    stopLabel: String? = null,
    trafficHindrance: Boolean = false,
    extras: NavExtras = NavExtras()
) {
    // Cyfry tabelaryczne ("tnum"): wszystkie cyfry mają tę samą szerokość, więc prędkość, dystans i czas dojazdu
    // nie "pływają" przy zmianie wartości (obie czcionki, Barlow Condensed i Inter, mają tę funkcję)
    androidx.compose.material3.ProvideTextStyle(
        androidx.compose.material3.LocalTextStyle.current.merge(TextStyle(fontFeatureSettings = "tnum"))
    ) {
            GmNavigationOverlay(
                progress = progress, arrived = arrived, rerouting = rerouting, simulate = simulate,
                errorText = errorText, muted = muted, following = following, speedKmh = speedKmh,
                hazardText = hazardText, hazardKind = hazardKind, hazardDistanceM = hazardDistanceM,
                onMute = onMute, onOverview = onOverview, onRecenter = onRecenter, onFuel = onFuel,
                onStop = onStop, delayNote = delayNote, rideMode = rideMode,
                curveProfile = curveProfile, night = night,
                recording = recording, recordedM = recordedM, onRecord = onRecord,
                curveSeries = curveSeries, corners = corners, altitudeM = altitudeM,
                lanes = lanes, altSavingMin = altSavingMin, onAcceptAlt = onAcceptAlt, onDismissAlt = onDismissAlt,
                onPanelHeight = onPanelHeight, onTopStack = onTopStack,
                simSpeedKmh = simSpeedKmh, onSimSpeed = onSimSpeed,
                stopLabel = stopLabel,
                trafficHindrance = trafficHindrance, extras = extras
            )
    }
}

/**
 * Płynne pojawienie się panelu dolnego (karta miejsca, arkusz trasy, lista POI, komunikat): krótkie wsunięcie od dołu
 * z rozjaśnieniem, zamiast nagłego „skoku”. Klucz [key] uruchamia animację ponownie, gdy panel zmienia się na inny.
 */
@Composable
fun PanelEnter(key: Any?, content: @Composable () -> Unit) {
    val progress = remember(key) { androidx.compose.animation.core.Animatable(0f) }
    androidx.compose.runtime.LaunchedEffect(key) {
        progress.animateTo(1f, tween(MotionTokens.PANEL_MS, easing = MotionTokens.easing))
    }
    val shift = with(androidx.compose.ui.platform.LocalDensity.current) { 28.dp.toPx() }
    Box(Modifier.graphicsLayer {
        alpha = progress.value
        translationY = (1f - progress.value) * shift
    }) { content() }
}

/**
 * Poziomo przewijany rząd przycisków. Gdy ukryta jest reszta, krawędź delikatnie zanika
 * (bez przycisku, który zasłaniałby chip), więc widać, że rząd da się przewinąć.
 */
@Composable
fun HScrollRow(spacing: Dp = 8.dp, content: @Composable RowScope.() -> Unit) {
    val state = rememberScrollState()
    // Jednorazowe „zerknięcie”: gdy rząd się nie mieści, lekko przesuwa się i wraca, żeby było widać, że chipów jest więcej
    var peeked by remember { mutableStateOf(false) }
    androidx.compose.runtime.LaunchedEffect(state.maxValue) {
        if (!peeked && state.maxValue > 0) {
            peeked = true
            kotlinx.coroutines.delay(500)
            state.animateScrollTo(minOf(state.maxValue, 120), tween(350))
            kotlinx.coroutines.delay(150)
            state.animateScrollTo(0, tween(350))
        }
    }
    // Szkło: cienie chipów wychodzą poza rząd, a przewijanie je ucina, więc rząd dostaje zapas pionowy (14 dp),
    // który nie zajmuje miejsca w układzie (ujemne przesunięcie)
    val shadowRoom = if (CockpitMode.glass) 14.dp else 0.dp
    Box(modifier = if (CockpitMode.glass) Modifier.layout { m, c ->
        val pad = shadowRoom.roundToPx()
        val p = m.measure(c)
        layout(p.width, p.height - 2 * pad) { p.place(0, -pad) }
    } else Modifier) {
        Row(
            modifier = Modifier
                // Płynne zanikanie przy krawędzi, na której rząd da się jeszcze przewinąć (zamiast twardego ucięcia)
                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                .drawWithContent {
                    drawContent()
                    val fade = 32.dp.toPx()
                    if (state.canScrollForward) {
                        // Delikatny zanik na prawej krawędzi zamiast przycisku „dalej”, który zasłaniał ostatni chip
                        drawRect(
                            Brush.horizontalGradient(listOf(Color.Black, Color.Transparent), startX = size.width - fade, endX = size.width),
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
                .padding(vertical = shadowRoom),
            horizontalArrangement = Arrangement.spacedBy(spacing),
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
    }
}


/** Pasek trybu „Własna trasa”: stuknięcia w mapę dodają kolejne punkty. */
@Composable
fun DrawRouteBar(count: Int, onUndo: () -> Unit, onClear: () -> Unit, onDone: () -> Unit, onCancel: () -> Unit) {
    Surface(
        shape = CockpitShape.Sheet,
        color = panelColor(PanelKind.Sheet),
        contentColor = Cockpit.Text,
        border = BorderStroke(1.dp, if (CockpitMode.glass) GlassTokens.baseBorder else Color.White.copy(alpha = 0.10f)),
        shadowElevation = glassElevation(8.dp),
        modifier = Modifier.statusBarsPadding().padding(horizontal = 12.dp, vertical = 8.dp).fillMaxWidth().enterMotion().glassShadow()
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