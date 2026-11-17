package com.motonav.app

import androidx.compose.material3.RadioButton
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenu
import androidx.compose.foundation.clickable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.SwitchDefaults
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// =====================================================================
// Wspólne elementy wyglądu
// =====================================================================

/** Pełnoekranowa karta z paskiem tytułu i strzałką "wstecz". */
@Composable
fun ScreenScaffold(
    title: String,
    onBack: () -> Unit,
    action: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit
) {
    Surface(modifier = Modifier.fillMaxSize().enterMotion(), color = Cockpit.Ground) {
        Column(modifier = Modifier.statusBarsPadding().navigationBarsPadding()) {
            Row(
                modifier = Modifier.fillMaxWidth()
                    .drawBehind {
                        val h = 1.5.dp.toPx()
                        drawRect(
                            Brush.horizontalGradient(listOf(Cockpit.Accent.copy(alpha = 0.75f), Color.Transparent)),
                            topLeft = Offset(0f, size.height - h), size = Size(size.width, h)
                        )
                    }
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BackButton(onBack)
                Spacer(Modifier.width(12.dp))
                Text(
                    title,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Cockpit.Text,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                action?.invoke()
            }
            content()
        }
    }
}

/**
 * Wiersz-karta w stylu Cockpit: panel z obwódką i głębią, zapada się przy dotyku, min. 64 dp wysokości.
 * Bez [onClick] to zwykła karta (bez reakcji na dotyk).
 */
@Composable
private fun CardRow(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit
) {
    val source = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val outer = modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp)
    val inner: @Composable () -> Unit = {
        Row(
            modifier = Modifier.cockpitDepth(18.dp).heightIn(min = 64.dp).padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
    }
    if (onClick != null) {
        Surface(
            onClick = onClick, enabled = enabled,
            shape = RoundedCornerShape(18.dp), color = Cockpit.Panel,
            border = BorderStroke(1.dp, Cockpit.Line),
            interactionSource = source,
            modifier = outer.pressScale(source)
        ) { inner() }
    } else {
        Surface(
            shape = RoundedCornerShape(18.dp), color = Cockpit.Panel,
            border = BorderStroke(1.dp, Cockpit.Line),
            modifier = outer
        ) { inner() }
    }
}

/** Tekstowy przycisk w stylu Cockpit: pigułka, min. 48 dp wysokości, zapada się przy dotyku. */
@Composable
private fun ScreenTextButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    color: Color = Cockpit.Accent
) {
    val source = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .pressScale(source)
            .clip(CockpitShape.Pill)
            .clickable(enabled = enabled, interactionSource = source, indication = null, onClick = onClick)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            color = if (enabled) color else Cockpit.TextDim.copy(alpha = 0.6f),
            fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 1
        )
    }
}

/** Kolory pól tekstowych w stylu Cockpit (grafitowe tło, limonkowa obwódka po wybraniu). */
@Composable
private fun screenFieldColors() = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
    focusedTextColor = Cockpit.Text, unfocusedTextColor = Cockpit.Text,
    focusedBorderColor = Cockpit.Accent, unfocusedBorderColor = Cockpit.Line,
    focusedLabelColor = Cockpit.Accent, unfocusedLabelColor = Cockpit.TextDim,
    cursorColor = Cockpit.Accent,
    focusedContainerColor = Cockpit.Panel, unfocusedContainerColor = Cockpit.Panel,
    focusedPlaceholderColor = Cockpit.TextDim, unfocusedPlaceholderColor = Cockpit.TextDim,
    focusedLeadingIconColor = Cockpit.Accent, unfocusedLeadingIconColor = Cockpit.Accent,
    focusedTrailingIconColor = Cockpit.TextDim, unfocusedTrailingIconColor = Cockpit.TextDim
)

/** Zaokrąglony przycisk-przełącznik, np. "Najszybsza" / "Kręta": ten sam wygląd co skróty na mapie. */
@Composable
fun ProfilePill(label: String, selected: Boolean, onClick: () -> Unit) {
    ChipButton(label, null, selected, onClick)
}

/** Okrągła ikonka w kolorze aplikacji: wyróżniona świeci limonkową poświatą, każda ma delikatną głębię. */
@Composable
fun RoundIcon(icon: ImageVector, highlighted: Boolean = false) {
    Surface(
        shape = CircleShape,
        color = if (highlighted) Cockpit.Accent.copy(alpha = 0.18f) else Cockpit.PanelHigh,
        modifier = Modifier.size(44.dp).drawBehind {
            if (highlighted) drawCircle(Cockpit.Accent.copy(alpha = 0.22f), size.minDimension / 2f + 4.dp.toPx())
        }
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.cockpitDepth(22.dp)) {
            Icon(
                icon,
                contentDescription = null,
                tint = if (highlighted) Cockpit.Accent else Cockpit.TextDim,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

/** Wiersz z miejscem: ikonka, nazwa, opis i opcjonalny przycisk "+". */
@Composable
fun PlaceRow(
    place: Place,
    icon: ImageVector,
    highlighted: Boolean = false,
    onClick: () -> Unit,
    onAdd: (() -> Unit)? = null
) {
    CardRow(onClick = onClick) {
        RoundIcon(icon, highlighted)
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(place.name, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (place.detail.isNotBlank()) {
                Text(
                    place.detail,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (onAdd != null) {
            IconButton(onClick = onAdd) {
                Icon(AppIcon.Add, contentDescription = "Dodaj jako przystanek", tint = Cockpit.Accent)
            }
        }
    }
}

/** Wiersz podpowiedzi: stuknięcie przenosi tekst do pola, "Wybierz" wybiera miejsce. */
@Composable
fun SuggestionRow(
    place: Place,
    onFill: () -> Unit,
    onSelect: () -> Unit,
    onAdd: (() -> Unit)? = null
) {
    CardRow(onClick = onFill) {
        RoundIcon(AppIcon.Pin)
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(place.name, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (place.detail.isNotBlank()) {
                Text(
                    place.detail,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        ScreenTextButton("Wybierz", onSelect)
        if (onAdd != null) {
            IconButton(onClick = onAdd) {
                Icon(AppIcon.Add, contentDescription = "Dodaj jako przystanek", tint = Cockpit.Accent)
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Row(
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 22.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.width(3.dp).height(14.dp).clip(RoundedCornerShape(2.dp)).background(Cockpit.Accent))
        Spacer(Modifier.width(8.dp))
        Text(
            text.uppercase(),
            fontSize = 12.sp,
            color = Cockpit.Accent,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.4.sp
        )
    }
}

@Composable
private fun EmptyInfo(
    text: String,
    icon: ImageVector = AppIcon.Search,
    title: String = "",
    compact: Boolean = false,
    error: Boolean = false
) {
    CockpitEmptyState(icon = icon, title = title, text = text, compact = compact, error = error)
}

// =====================================================================
// Ekran wyszukiwania
// =====================================================================

enum class SearchPurpose { DESTINATION, ADD_STOP, HOME, WORK, SET_POINT }

@Composable
fun SearchScreen(
    purpose: SearchPurpose,
    near: GeoPoint?,
    home: Place?,
    work: Place?,
    recentPlaces: List<Place>,
    onPick: (Place) -> Unit,
    onAddStop: (Place) -> Unit,
    onBack: () -> Unit,
    tomtomKey: String = ""
) {
    // Pole tekstowe z pozycją kursora (żeby po stuknięciu w podpowiedź kursor stanął przy nazwie ulicy)
    var field by remember { mutableStateOf(TextFieldValue("")) }
    val query = field.text
    var results by remember { mutableStateOf<List<Place>>(emptyList()) }
    var searching by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val focusRequester = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current

    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    // Podpowiedzi: szukamy 0,35 s po tym, jak przestaniesz pisać
    LaunchedEffect(query) {
        error = null
        val q = query.trim()
        if (q.length < 3) {
            results = emptyList()
            searching = false
            return@LaunchedEffect
        }
        delay(350)
        searching = true
        try {
            results = CombinedSearch.search(q, near, tomtomKey)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            error = e.message ?: "Błąd wyszukiwania"
        } finally {
            searching = false
        }
    }

    val title = when (purpose) {
        SearchPurpose.DESTINATION -> "Dokąd jedziemy?"
        SearchPurpose.ADD_STOP -> "Dodaj przystanek"
        SearchPurpose.HOME -> "Adres domowy"
        SearchPurpose.WORK -> "Adres pracy"
        SearchPurpose.SET_POINT -> "Wpisz punkt trasy"
    }

    ScreenScaffold(title = title, onBack = onBack) {
        OutlinedTextField(
            value = field,
            onValueChange = { field = it },
            placeholder = { Text("Wpisz adres, miasto lub miejsce") },
            leadingIcon = { Icon(AppIcon.Search, contentDescription = null) },
            trailingIcon = {
                if (searching) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp,
                        color = Cockpit.Accent, trackColor = Color.Transparent)
                } else if (query.isNotEmpty()) {
                    IconButton(onClick = { field = TextFieldValue("") }) {
                        Icon(AppIcon.Close, contentDescription = "Wyczyść")
                    }
                }
            },
            singleLine = true,
            shape = CockpitShape.Sheet,
            colors = screenFieldColors(),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            // "Szukaj" na klawiaturze wybiera pierwszą podpowiedź
            keyboardActions = KeyboardActions(onSearch = {
                val first = results.firstOrNull()
                keyboard?.hide()
                if (first != null) onPick(first)
            }),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .focusRequester(focusRequester)
        )

        Spacer(Modifier.height(8.dp))

        val pick: (Place) -> Unit = { keyboard?.hide(); onPick(it) }

        // Stuknięcie w podpowiedź: przenosi ją do pola wyszukiwania.
        // Kursor staje zaraz za nazwą ulicy, żeby od razu dopisać numer domu.
        val fill: (Place) -> Unit = { p ->
            val head = p.name + " "
            val tail = if (p.city.isNotBlank() && p.city != p.name) ", ${p.city}" else ""
            field = TextFieldValue(head + tail, selection = TextRange(head.length))
            focusRequester.requestFocus()
            keyboard?.show()
        }
        val add: ((Place) -> Unit)? =
            if (purpose == SearchPurpose.DESTINATION) { p -> keyboard?.hide(); onAddStop(p) } else null

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            if (query.trim().length < 3) {
                val choosingSaved = purpose == SearchPurpose.HOME || purpose == SearchPurpose.WORK
                if (!choosingSaved && (home != null || work != null)) {
                    item { SectionTitle("Zapisane") }
                    if (home != null) item {
                        PlaceRow(home, AppIcon.Home, highlighted = true,
                            onClick = { pick(home) }, onAdd = add?.let { a -> { a(home) } })
                    }
                    if (work != null) item {
                        PlaceRow(work, AppIcon.Work, highlighted = true,
                            onClick = { pick(work) }, onAdd = add?.let { a -> { a(work) } })
                    }
                }
                item { SectionTitle("Ostatnio wyszukiwane") }
                if (recentPlaces.isEmpty()) {
                    item { EmptyInfo("Tu pojawią się miejsca, których szukałeś.", AppIcon.History, "Brak historii", compact = true) }
                } else {
                    items(recentPlaces) { p ->
                        PlaceRow(p, AppIcon.History,
                            onClick = { pick(p) }, onAdd = add?.let { a -> { a(p) } })
                    }
                }
            } else {
                error?.let { e -> item { EmptyInfo(e, AppIcon.Search, "Błąd wyszukiwania", error = true) } }
                // Zanim przyjdą wyniki: szkielet listy zamiast pustego ekranu
                if (searching && results.isEmpty() && error == null) item { CockpitSkeletonRows(4) }
                if (!searching && error == null && results.isEmpty()) {
                    item { EmptyInfo("Spróbuj wpisać inaczej.", AppIcon.Search, "Nic nie znaleziono") }
                }
                if (results.isNotEmpty()) {
                    item {
                        Text(
                            "Stuknij podpowiedź, aby przenieść ją do pola i dopisać numer domu. " +
                                    "„Wybierz” pokazuje miejsce na mapie.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                        )
                    }
                }
                items(results) { p ->
                    SuggestionRow(
                        place = p,
                        onFill = { fill(p) },
                        onSelect = { pick(p) },
                        onAdd = add?.let { a -> { a(p) } }
                    )
                }
            }
        }
    }
}

// =====================================================================
// Ostatnie trasy
// =====================================================================

@Composable
fun RecentRoutesScreen(
    routes: List<SavedRoute>,
    onPick: (SavedRoute) -> Unit,
    onClear: () -> Unit,
    onBack: () -> Unit
) {
    val dateFormat = remember { SimpleDateFormat("d MMM, HH:mm", Locale.forLanguageTag("pl-PL")) }
    ScreenScaffold(
        title = "Ostatnie trasy",
        onBack = onBack,
        action = { if (routes.isNotEmpty()) ScreenTextButton("Wyczyść", onClear, color = Cockpit.Danger) }
    ) {
        if (routes.isEmpty()) {
            EmptyInfo("Trasa zapisuje się tutaj, gdy uruchomisz nawigację.", AppIcon.Route, "Brak tras")
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(routes) { r ->
                    CardRow(onClick = { onPick(r) }) {
                        RoundIcon(AppIcon.Pin, highlighted = r.profile == "kreta")
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(r.name, style = MaterialTheme.typography.bodyLarge,
                                maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                "${formatKm(r.distanceM)} · ${formatDuration(r.timeMs)} · " +
                                        "${profileLabel(r.profile)} · ${dateFormat.format(Date(r.savedAt))}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

// =====================================================================
// Ostatnie miejsca
// =====================================================================

@Composable
fun RecentPlacesScreen(
    places: List<Place>,
    onPick: (Place) -> Unit,
    onClear: () -> Unit,
    onBack: () -> Unit
) {
    ScreenScaffold(
        title = "Ostatnie miejsca",
        onBack = onBack,
        action = { if (places.isNotEmpty()) ScreenTextButton("Wyczyść", onClear, color = Cockpit.Danger) }
    ) {
        if (places.isEmpty()) {
            EmptyInfo("Miejsca, których szukasz, pojawią się tutaj.", AppIcon.History, "Brak miejsc")
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(places) { p ->
                    PlaceRow(p, AppIcon.History, onClick = { onPick(p) })
                }
            }
        }
    }
}

// =====================================================================
// Zapisane miejsca: dom, praca, ulubione
// =====================================================================

@Composable
fun SavedPlacesScreen(
    home: Place?,
    work: Place?,
    favorites: List<Place>,
    onOpen: (Place) -> Unit,
    onSetHome: () -> Unit,
    onSetWork: () -> Unit,
    onRemoveHome: () -> Unit,
    onRemoveWork: () -> Unit,
    onRemoveFavorite: (Place) -> Unit,
    loops: List<SavedRoute> = emptyList(),
    onOpenLoop: (SavedRoute) -> Unit = {},
    onRemoveLoop: (SavedRoute) -> Unit = {},
    onBack: () -> Unit
) {
    ScreenScaffold(title = "Zapisane", onBack = onBack) {
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            item { SectionTitle("Twoje miejsca") }
            item {
                SavedSlot("Dom", home, AppIcon.Home, onOpen, onSetHome, onRemoveHome)
            }
            item {
                SavedSlot("Praca", work, AppIcon.Work, onOpen, onSetWork, onRemoveWork)
            }
            item { SectionTitle("Pętle") }
            if (loops.isEmpty()) {
                item { EmptyInfo("Zaplanuj pętlę i stuknij „Zapisz pętlę”.", AppIcon.Loop, "Brak zapisanych pętli", compact = true) }
            } else {
                items(loops) { r ->
                    CardRow(onClick = { onOpenLoop(r) }) {
                        RoundIcon(AppIcon.Loop, highlighted = true)
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(r.name, style = MaterialTheme.typography.bodyLarge,
                                maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${formatKm(r.distanceM)} · ${formatDuration(r.timeMs)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = { onRemoveLoop(r) }) {
                            Icon(AppIcon.Delete, contentDescription = "Usuń pętlę",
                                tint = Cockpit.TextDim)
                        }
                    }
                }
            }
            item { SectionTitle("Ulubione") }
            if (favorites.isEmpty()) {
                item { EmptyInfo("Wyszukaj miejsce i stuknij „Zapisz”, żeby dodać je do ulubionych.", AppIcon.Star, "Brak ulubionych", compact = true) }
            } else {
                items(favorites) { p ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.weight(1f)) {
                            PlaceRow(p, AppIcon.Star, highlighted = true, onClick = { onOpen(p) })
                        }
                        IconButton(onClick = { onRemoveFavorite(p) }) {
                            Icon(AppIcon.Delete, contentDescription = "Usuń z ulubionych",
                                tint = Cockpit.TextDim)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SavedSlot(
    title: String,
    place: Place?,
    icon: ImageVector,
    onOpen: (Place) -> Unit,
    onSet: () -> Unit,
    onRemove: () -> Unit
) {
    CardRow(onClick = { if (place != null) onOpen(place) else onSet() }) {
        RoundIcon(icon, highlighted = place != null)
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(
                place?.let { it.detail.ifBlank { it.name } } ?: "Stuknij, aby ustawić",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
        }
        ScreenTextButton(if (place == null) "Ustaw" else "Zmień", onSet)
        if (place != null) {
            IconButton(onClick = onRemove) {
                Icon(AppIcon.Delete, contentDescription = "Usuń",
                    tint = Cockpit.TextDim)
            }
        }
    }
}

// =====================================================================
// Ustawienia
// =====================================================================

@Composable
fun SettingsScreen(
    settings: AppSettings,
    voiceOptions: List<Pair<String, String>>,
    onTestVoice: (String) -> Unit,
    onSettingsChange: (AppSettings) -> Unit,
    onClearRoutes: () -> Unit,
    onClearPlaces: () -> Unit,
    onBack: () -> Unit
) {
    ScreenScaffold(title = "Ustawienia", onBack = onBack) {
        Column(modifier = Modifier.verticalScroll(rememberScrollState()).padding(bottom = 24.dp)) {

            SectionTitle("Domyślny rodzaj trasy")
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ProfilePill("Najszybsza", settings.defaultProfile == "auto") {
                    onSettingsChange(settings.copy(defaultProfile = "auto"))
                }
                ProfilePill("Kręta", settings.defaultProfile == "kreta") {
                    onSettingsChange(settings.copy(defaultProfile = "kreta"))
                }
                ProfilePill("Bardzo kręta", settings.defaultProfile == "bardzo") {
                    onSettingsChange(settings.copy(defaultProfile = "bardzo"))
                }
            }

            SectionTitle("Opcje trasy: unikaj")
            SettingSwitch(
                title = "Autostrad i dróg ekspresowych",
                subtitle = "Trasa ominie je, jeśli to tylko możliwe",
                checked = settings.avoid.highways,
                onChange = { onSettingsChange(settings.copy(avoid = settings.avoid.copy(highways = it))) }
            )
            SettingSwitch(
                title = "Promów",
                subtitle = "W Holandii jest ich sporo na rzekach",
                checked = settings.avoid.ferries,
                onChange = { onSettingsChange(settings.copy(avoid = settings.avoid.copy(ferries = it))) }
            )
            SettingSwitch(
                title = "Dróg nieutwardzonych",
                subtitle = "Szuter, ziemia, piach",
                checked = settings.avoid.unpaved,
                onChange = { onSettingsChange(settings.copy(avoid = settings.avoid.copy(unpaved = it))) }
            )

            SectionTitle("Styl mapy")
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ProfilePill("Auto", settings.mapStyle == "auto") {
                    onSettingsChange(settings.copy(mapStyle = "auto"))
                }
                ProfilePill("Kolor", settings.mapStyle == "liberty") {
                    onSettingsChange(settings.copy(mapStyle = "liberty"))
                }
                ProfilePill("Jasna", settings.mapStyle == "positron") {
                    onSettingsChange(settings.copy(mapStyle = "positron"))
                }
                ProfilePill("Ciemna", settings.mapStyle == "dark") {
                    onSettingsChange(settings.copy(mapStyle = "dark"))
                }
            }
            Text(
                "Auto: kolorowa w dzień, ciemna wieczorem i w nocy.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
            )

            SectionTitle("Wygląd paneli")
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ProfilePill("Ciemny", settings.panelTheme != "light") {
                    onSettingsChange(settings.copy(panelTheme = "dark"))
                }
                ProfilePill("Jasny", settings.panelTheme == "light") {
                    onSettingsChange(settings.copy(panelTheme = "light"))
                }
            }
            Text(
                "Menu, ustawienia i panele nawigacji Cockpit. Jasny jest czytelniejszy w pełnym słońcu.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
            )

            SectionTitle("Nawigacja")
            Text(
                "Dźwięk nawigacji",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ProfilePill("Wszystko", settings.voiceMode == "all") {
                    onSettingsChange(settings.copy(voiceMode = "all", voiceOn = true))
                }
                ProfilePill("Tylko ważne", settings.voiceMode == "important") {
                    onSettingsChange(settings.copy(voiceMode = "important", voiceOn = true))
                }
                ProfilePill("Cicho", settings.voiceMode == "off") {
                    onSettingsChange(settings.copy(voiceMode = "off", voiceOn = false))
                }
            }
            Text(
                "Tylko ważne: wypadki, objazdy, zamknięte drogi, korki, fotoradary i odcinkowe pomiary. " +
                        "Reszta wskazówek jest wtedy cicha.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
            )
            SettingSwitch(
                title = "Ostrzeżenia o ostrych zakrętach",
                subtitle = "Komunikat przed ciasnym lub zacieśniającym się łukiem",
                checked = settings.curveWarnings,
                onChange = { onSettingsChange(settings.copy(curveWarnings = it)) }
            )
            SettingSwitch(
                title = "Fotoradary i odcinkowe pomiary",
                subtitle = "Dozwolone w Holandii. W Niemczech, Szwajcarii i Francji wyłącz!",
                checked = settings.cameraWarnings,
                onChange = { onSettingsChange(settings.copy(cameraWarnings = it)) }
            )
            SettingSwitch(
                title = "Stacje paliw na trasie",
                subtitle = "Pokazuj stacje na mapie i szukaj ich automatycznie po starcie",
                checked = settings.showFuel,
                onChange = { onSettingsChange(settings.copy(showFuel = it)) }
            )

            SectionTitle("Korki i utrudnienia (TomTom)")
            Text(
                "Wpisz darmowy klucz z developer.tomtom.com (konto → Keys). " +
                        "Bez klucza aplikacja działa normalnie, tylko bez korków.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
            var keyText by remember { mutableStateOf(settings.tomtomKey) }
            // Klucz jest zasłonięty (kropki), żeby nie wyciekał na zrzutach ekranu i nagraniach; „Pokaż” odsłania go na chwilę
            var keyVisible by remember { mutableStateOf(false) }
            OutlinedTextField(
                value = keyText,
                onValueChange = { keyText = it.trim() },
                label = { Text("Klucz TomTom") },
                singleLine = true,
                visualTransformation = if (keyVisible) androidx.compose.ui.text.input.VisualTransformation.None
                else androidx.compose.ui.text.input.PasswordVisualTransformation(),
                trailingIcon = {
                    Text(
                        if (keyVisible) "Ukryj" else "Pokaż",
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.clickable { keyVisible = !keyVisible }.padding(horizontal = 14.dp, vertical = 12.dp)
                    )
                },
                shape = CockpitShape.Card,
                colors = screenFieldColors(),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
            )
            Row(modifier = Modifier.padding(horizontal = 8.dp)) {
                ScreenTextButton(
                    "Zapisz klucz", { onSettingsChange(settings.copy(tomtomKey = keyText)) },
                    enabled = keyText != settings.tomtomKey
                )
                if (settings.tomtomKey.isNotBlank()) {
                    Text(
                        "✓ klucz zapisany",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.align(Alignment.CenterVertically).padding(start = 8.dp)
                    )
                }
            }
            SettingSwitch(
                title = "Pokazuj korki i utrudnienia",
                subtitle = "Kolorowe drogi na mapie, ostrzeżenia o korkach i wypadkach, objazd zamkniętych dróg",
                checked = settings.showTraffic,
                onChange = { onSettingsChange(settings.copy(showTraffic = it)) }
            )

            SectionTitle("Serwer tras")
            var serverKeyText by remember { mutableStateOf(settings.serverKey) }
            OutlinedTextField(
                value = serverKeyText,
                onValueChange = { serverKeyText = it.trim() },
                label = { Text("Hasło serwera (opcjonalne)") },
                singleLine = true,
                shape = CockpitShape.Card,
                colors = screenFieldColors(),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
            )
            ScreenTextButton(
                "Zapisz hasło", { onSettingsChange(settings.copy(serverKey = serverKeyText)) },
                enabled = serverKeyText != settings.serverKey,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            SectionTitle("Głos")
            Text(
                "Najlepiej brzmią głosy „online”. Więcej głosów: Ustawienia telefonu → System → Języki → " +
                        "Synteza mowy → Usługi Google ⚙ → Zainstaluj dane głosowe → Polski.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
            // Wybór głosu z rozwijanej listy
            var voiceMenu by remember { mutableStateOf(false) }
            val allVoices = listOf("" to "Automatycznie (najlepszy)") + voiceOptions
            val currentVoice = allVoices.firstOrNull { it.first == settings.voiceName }?.second
                ?: "Automatycznie (najlepszy)"
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    val voiceSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                    Surface(
                        onClick = { voiceMenu = true },
                        shape = CockpitShape.Card,
                        color = Cockpit.Panel,
                        border = BorderStroke(1.dp, Cockpit.Line),
                        interactionSource = voiceSource,
                        modifier = Modifier.fillMaxWidth().pressScale(voiceSource)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(currentVoice, modifier = Modifier.weight(1f), maxLines = 1,
                                overflow = TextOverflow.Ellipsis, color = Cockpit.Text, fontSize = 16.sp)
                            Text("▾", color = Cockpit.Accent, fontSize = 16.sp)
                        }
                    }
                    DropdownMenu(
                        expanded = voiceMenu, onDismissRequest = { voiceMenu = false },
                        modifier = Modifier.background(Cockpit.PanelHigh)
                    ) {
                        allVoices.forEach { (name, label) ->
                            DropdownMenuItem(
                                text = { Text(label, color = Cockpit.Text) },
                                onClick = {
                                    onSettingsChange(settings.copy(voiceName = name))
                                    voiceMenu = false
                                }
                            )
                        }
                    }
                }
                Spacer(Modifier.width(8.dp))
                ScreenTextButton("Testuj", { onTestVoice(settings.voiceName) })
            }

            SectionTitle("Wygląd nawigacji")
            listOf(
                Triple("cockpit", "Nowoczesny (MapZ Cockpit)", "Grafit i limonka, licznik z prędkościomierzem, trasa kolorowana krętością"),
                Triple("classic", "Klasyczny (jak Mapy Google)", "Turkusowa karta skrętu, niebieska trasa, jasne panele")
            ).forEach { (key, label, desc) ->
                Row(
                    modifier = Modifier.fillMaxWidth()
                        .clickable { onSettingsChange(settings.copy(navStyle = key)) }
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = settings.navStyle == key, onClick = { onSettingsChange(settings.copy(navStyle = key)) },
                        colors = RadioButtonDefaults.colors(selectedColor = Cockpit.Accent))
                    Spacer(Modifier.width(6.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(label, style = MaterialTheme.typography.bodyLarge)
                        Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            SectionTitle("Przejazd")
            SettingSwitch(
                title = "Tryb przejazdu",
                subtitle = "Większa odległość do skrętu, mniej elementów na ekranie",
                checked = settings.rideMode,
                onChange = { onSettingsChange(settings.copy(rideMode = it)) }
            )
            SettingSwitch(
                title = "Mokra nawierzchnia",
                subtitle = "Pas zakrętów liczy ostrożniejsze prędkości",
                checked = settings.wetRoad,
                onChange = { onSettingsChange(settings.copy(wetRoad = it)) }
            )

            SectionTitle("Testy")
            SettingSwitch(
                title = "Tryb testowy (symulacja)",
                subtitle = "Kropka sama jedzie po trasie, do testów przy biurku",
                checked = settings.simulate,
                onChange = { onSettingsChange(settings.copy(simulate = it)) }
            )

            SectionTitle("Historia")
            Column(modifier = Modifier.padding(horizontal = 8.dp)) {
                ScreenTextButton("Wyczyść ostatnie trasy", onClearRoutes, color = Cockpit.Danger)
                ScreenTextButton("Wyczyść historię wyszukiwania", onClearPlaces, color = Cockpit.Danger)
            }

            SectionTitle("O aplikacji")
            Text(
                "MapZ · wersja testowa\nMapa: OpenFreeMap, dane © OpenStreetMap\nWyszukiwanie: Photon + TomTom · Trasy: GraphHopper",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }
}

@Composable
private fun VoiceRow(label: String, selected: Boolean, onSelect: () -> Unit, onTest: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onSelect)
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        androidx.compose.material3.RadioButton(selected = selected, onClick = onSelect,
            colors = RadioButtonDefaults.colors(selectedColor = Cockpit.Accent))
        Spacer(Modifier.width(8.dp))
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        ScreenTextButton("Posłuchaj", onTest)
    }
}

@Composable
private fun SettingSwitch(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    CardRow(onClick = { onChange(!checked) }) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Cockpit.Text)
            Text(subtitle, fontSize = 13.sp, color = Cockpit.TextDim)
        }
        Switch(
            checked = checked, onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Cockpit.OnAccent, checkedTrackColor = Cockpit.Accent, checkedBorderColor = Cockpit.Accent,
                uncheckedThumbColor = Cockpit.TextDim, uncheckedTrackColor = Cockpit.Inset,
                uncheckedBorderColor = Color.White.copy(alpha = 0.18f)
            )
        )
    }
}

// =====================================================================
// Formatowanie tekstu
// =====================================================================

fun formatKm(meters: Double): String =
    String.format(Locale.forLanguageTag("pl-PL"), "%.1f km", meters / 1000)

fun formatDuration(ms: Long): String {
    val totalMin = ms / 60_000
    val h = totalMin / 60
    val m = totalMin % 60
    return if (h > 0) "$h h ${m.toString().padStart(2, '0')} min" else "$m min"
}

fun profileLabel(profile: String) = when (profile) {
    "auto" -> "Najszybsza"
    "bardzo" -> "Bardzo kręta"
    else -> "Kręta"
}

// =====================================================================
// Mapy offline
// =====================================================================

@Composable
fun OfflineMapsScreen(
    controller: OfflineMapsController,
    hasRoute: Boolean,
    onDownloadVisible: () -> Unit,
    onDownloadRoute: () -> Unit,
    onDownloadNetherlands: () -> Unit,
    onBack: () -> Unit
) {
    val busy = controller.downloadingName != null
    ScreenScaffold(title = "Mapy offline", onBack = onBack) {
        Column(modifier = Modifier.verticalScroll(rememberScrollState()).padding(bottom = 24.dp)) {
            Text(
                "Pobrana mapa działa bez internetu, np. w miejscach bez zasięgu. " +
                        "Trasę wyznacz, mając zasięg — samo prowadzenie po trasie działa już offline. " +
                        "Pobieraj przez Wi-Fi.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            // Trwające pobieranie
            controller.downloadingName?.let { name ->
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Cockpit.Panel,
                    border = BorderStroke(1.dp, Cockpit.Accent.copy(alpha = 0.45f)),
                    modifier = Modifier.padding(16.dp).fillMaxWidth()
                ) {
                    Column(modifier = Modifier.cockpitDepth(20.dp).padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text((if (controller.downloadingUpdate) "Aktualizuję: " else "Pobieram: ") + name, fontSize = 16.sp, fontWeight = FontWeight.SemiBold,
                                color = Cockpit.Text, maxLines = 1, overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f))
                            Text("${controller.downloadPercent}%", fontFamily = NumberFont, fontSize = 22.sp,
                                fontWeight = FontWeight.Bold, color = Cockpit.Accent)
                        }
                        Spacer(Modifier.height(10.dp))
                        androidx.compose.material3.LinearProgressIndicator(
                            progress = { controller.downloadPercent / 100f },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                            color = Cockpit.Accent, trackColor = Cockpit.PanelHigh
                        )
                    }
                }
            }
            controller.message?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = Cockpit.Accent,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp))
            }

            SettingSwitch(
                title = "Aktualizuj mapy automatycznie",
                subtitle = "Gdy pojawi się nowa wersja danych map. Tylko przez Wi-Fi, gdy aplikacja jest otwarta.",
                checked = controller.autoUpdate,
                onChange = { controller.changeAutoUpdate(it) }
            )

            SectionTitle("Pobierz")
            OfflineOption(
                title = "Obszar widoczny na mapie",
                subtitle = "Pełne szczegóły (wszystkie drogi i nazwy ulic). Najpierw ustaw mapę na wybranym obszarze.",
                enabled = !busy,
                onClick = onDownloadVisible
            )
            OfflineOption(
                title = "Okolica aktualnej trasy",
                subtitle = if (hasRoute) "Pełne szczegóły wokół wyznaczonej trasy" else "Najpierw wyznacz trasę",
                enabled = !busy && hasRoute,
                onClick = onDownloadRoute
            )
            OfflineOption(
                title = "Cała Holandia (przegląd)",
                subtitle = "Drogi i miasta w całym kraju, bez najdrobniejszych szczegółów. Zwykle kilkaset MB.",
                enabled = !busy,
                onClick = onDownloadNetherlands
            )

            SectionTitle("Pobrane mapy")
            if (controller.areas.isEmpty()) {
                EmptyInfo("Nie masz jeszcze pobranych map.", AppIcon.Pin, "Brak map", compact = true)
            } else {
                controller.areas.forEach { area ->
                    CardRow {
                        RoundIcon(AppIcon.Pin, highlighted = area.complete)
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(area.name, style = MaterialTheme.typography.bodyLarge)
                            Text(
                                String.format(Locale.US, "%.0f MB", area.sizeBytes / 1_048_576.0) +
                                        (if (area.complete) " · gotowe" else " · ${area.percent}%") +
                                        (area.dataDate?.let { " · dane z $it" } ?: ""),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { controller.delete(area.ids) }) {
                            Icon(AppIcon.Delete, contentDescription = "Usuń",
                                tint = Cockpit.TextDim)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OfflineOption(title: String, subtitle: String, enabled: Boolean, onClick: () -> Unit) {
    CardRow(onClick = onClick, enabled = enabled) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 16.sp, fontWeight = FontWeight.SemiBold,
                color = if (enabled) Cockpit.Text else Cockpit.TextDim)
            Text(subtitle, fontSize = 13.sp, color = Cockpit.TextDim)
        }
        Surface(
            shape = CockpitShape.Pill,
            color = if (enabled) Cockpit.Accent.copy(alpha = 0.16f) else Color.Transparent,
            border = BorderStroke(1.dp, if (enabled) Cockpit.Accent.copy(alpha = 0.7f) else Cockpit.Line)
        ) {
            Text("Pobierz", color = if (enabled) Cockpit.Accent else Cockpit.TextDim,
                fontSize = 14.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
        }
    }
}