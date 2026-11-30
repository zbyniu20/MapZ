package com.MapZ.app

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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyListScope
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

/**
 * Lista ze stabilnymi kluczami wierszy: po usunięciu elementu pozostałe zachowują swój stan (np. animację dotyku).
 * Modele nie mają unikalnego id, więc do powtarzającego się klucza bazowego dopisujemy licznik wystąpień:
 * klucze są unikalne z konstrukcji i LazyColumn nigdy nie dostaje duplikatu (to by go wywróciło).
 */
internal fun <T> LazyListScope.itemsUnique(
    list: List<T>,
    baseKey: (T) -> String,
    itemContent: @Composable LazyItemScope.(T) -> Unit
) {
    val seen = HashMap<String, Int>()
    val keys = list.map {
        val base = baseKey(it)
        val n = (seen[base] ?: 0) + 1
        seen[base] = n
        if (n == 1) base else "$base#$n"
    }
    items(count = list.size, key = { keys[it] }) { i -> itemContent(list[i]) }
}

private fun placeKey(p: Place) = "${p.name}|${p.point.lat}|${p.point.lon}"
private fun routeKey(r: SavedRoute) = "${r.savedAt}|${r.name}"

/** Pełnoekranowa karta z paskiem tytułu i strzałką "wstecz". */
@Composable
fun ScreenScaffold(
    title: String,
    onBack: () -> Unit,
    action: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit
) {
    Surface(modifier = Modifier.fillMaxSize().enterMotion(), color = Cockpit.Ground) {
        // imePadding: przy edge-to-edge klawiatura sama nie podnosi treści i zasłaniałaby wyniki wyszukiwania
        Column(modifier = Modifier.statusBarsPadding().navigationBarsPadding().imePadding()) {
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
internal fun CardRow(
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
            shape = cockpitPanelShape(18.dp), color = Cockpit.Panel,
            border = BorderStroke(1.dp, Cockpit.Line),
            interactionSource = source,
            modifier = outer.pressScale(source)
        ) { inner() }
    } else {
        Surface(
            shape = cockpitPanelShape(18.dp), color = Cockpit.Panel,
            border = BorderStroke(1.dp, Cockpit.Line),
            modifier = outer
        ) { inner() }
    }
}

/** Tekstowy przycisk w stylu Cockpit: pigułka, min. 48 dp wysokości, zapada się przy dotyku. */
@Composable
internal fun ScreenTextButton(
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
internal fun screenFieldColors() = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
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
        shape = cockpitRoundShape(44f),
        color = if (highlighted) Cockpit.Accent.copy(alpha = 0.18f) else Cockpit.PanelHigh,
        modifier = Modifier.size(44.dp).drawBehind {
            if (highlighted && !CockpitMode.amber) drawCircle(Cockpit.Accent.copy(alpha = 0.22f), size.minDimension / 2f + 4.dp.toPx())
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
internal fun SectionTitle(text: String) {
    Row(
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 22.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.width(3.dp).height(14.dp).clip(RoundedCornerShape(2.dp)).background(Cockpit.AccentFill))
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
internal fun EmptyInfo(
    text: String,
    icon: ImageVector = AppIcon.Search,
    title: String = "",
    compact: Boolean = false,
    error: Boolean = false,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    CockpitEmptyState(icon = icon, title = title, text = text, compact = compact, error = error,
        actionLabel = actionLabel, onAction = onAction)
}

// =====================================================================
// Ekran wyszukiwania
// =====================================================================

/** Od ilu znaków szukamy: 2 wystarcza dla „A2”, „N9” i krótkich nazw miejscowości. */
internal const val SEARCH_MIN_CHARS = 2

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
    var retry by remember { mutableStateOf(0) }   // zmiana wartości ponawia wyszukiwanie po błędzie
    var tomtomNote by remember { mutableStateOf<String?>(null) }   // zły klucz / limit TomTom: wyniki tylko z OSM
    val focusRequester = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current

    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    // Podpowiedzi: szukamy 0,35 s po tym, jak przestaniesz pisać
    LaunchedEffect(query, retry) {
        error = null
        val q = query.trim()
        if (q.length < SEARCH_MIN_CHARS) {
            results = emptyList()
            searching = false
            return@LaunchedEffect
        }
        delay(350)
        searching = true
        try {
            results = CombinedSearch.search(q, near, tomtomKey)
            tomtomNote = CombinedSearch.tomtomProblem
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            error = userErrorText(e, "Błąd wyszukiwania")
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
            if (query.trim().length < SEARCH_MIN_CHARS) {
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
                    itemsUnique(recentPlaces, ::placeKey) { p ->
                        PlaceRow(p, AppIcon.History,
                            onClick = { pick(p) }, onAdd = add?.let { a -> { a(p) } })
                    }
                }
            } else {
                error?.let { e ->
                    item {
                        EmptyInfo(e, AppIcon.Search, "Błąd wyszukiwania", error = true,
                            actionLabel = "Spróbuj ponownie", onAction = { retry++ })
                    }
                }
                // Zanim przyjdą wyniki: szkielet listy zamiast pustego ekranu
                if (searching && results.isEmpty() && error == null) item { CockpitSkeletonRows(4) }
                if (!searching && error == null && results.isEmpty()) {
                    item { EmptyInfo("Spróbuj wpisać inaczej.", AppIcon.Search, "Nic nie znaleziono") }
                }
                tomtomNote?.let { note ->
                    item {
                        Text(
                            note,
                            style = MaterialTheme.typography.bodySmall,
                            color = Cockpit.Danger,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                        )
                    }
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
                itemsUnique(results, ::placeKey) { p ->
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
                itemsUnique(routes, ::routeKey) { r ->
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
                itemsUnique(places, ::placeKey) { p ->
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
                itemsUnique(loops, ::routeKey) { r ->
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
                itemsUnique(favorites, ::placeKey) { p ->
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

fun formatKm(meters: Double): String =
    String.format(Locale.forLanguageTag("pl-PL"), "%.1f km", meters / 1000)

fun formatDuration(ms: Long): String {
    // Zaokrąglamy w górę: 40 s do celu to "1 min", a nie "0 min"
    val totalMin = (ms.coerceAtLeast(0L) + 59_999L) / 60_000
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
