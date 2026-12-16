package com.MapZ.app

import androidx.compose.material3.RadioButton
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenu
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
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

/* Ekran ustawień (wyniesiony z Screens.kt). */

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
            var openGroups by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf("") }   // rozwinięte działy (klucze po przecinku)

            SettingsGroupHeader("Trasa", "Rodzaj trasy i czego unikać", groupOpen(openGroups, "trasa")) { openGroups = toggleGroup(openGroups, "trasa") }
            if (groupOpen(openGroups, "trasa")) {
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

            }

            SettingsGroupHeader("Wygląd", "Motyw, styl graficzny", groupOpen(openGroups, "wyglad")) { openGroups = toggleGroup(openGroups, "wyglad") }
            if (groupOpen(openGroups, "wyglad")) {
            SectionTitle("Motyw")
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ProfilePill("Auto", settings.theme != "light" && settings.theme != "dark") {
                    onSettingsChange(settings.copy(theme = "auto"))
                }
                ProfilePill("Jasny", settings.theme == "light") {
                    onSettingsChange(settings.copy(theme = "light"))
                }
                ProfilePill("Ciemny", settings.theme == "dark") {
                    onSettingsChange(settings.copy(theme = "dark"))
                }
            }
            Text(
                "Mapa, panele i ekran Android Auto w jednym motywie. Auto: jasny w dzień, ciemny od zmierzchu do świtu, według słońca w miejscu, w którym jesteś (jak w Mapach Google).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
            )

            SectionTitle("Styl graficzny")
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ProfilePill("Cockpit", settings.uiStyle != "amber" && settings.uiStyle != "glass") {
                    onSettingsChange(settings.copy(uiStyle = "classic"))
                }
                ProfilePill("Bursztyn", settings.uiStyle == "amber") {
                    onSettingsChange(settings.copy(uiStyle = "amber"))
                }
                ProfilePill("Szkło", settings.uiStyle == "glass") {
                    onSettingsChange(settings.copy(uiStyle = "glass"))
                }
            }
            Text(
                "Bursztyn: ciepłe światło jak w zegarach motocykla, fazowane panele i nowe pismo. " +
                        "Szkło: pomarańczowy akcent, chłodne tło i pismo Inter. " +
                        "Style działają razem z motywem (jasny/ciemny) powyżej.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
            )

            }

            SettingsGroupHeader("Nawigacja i ostrzeżenia", "Dźwięk, zakręty, fotoradary, stacje", groupOpen(openGroups, "nawig")) { openGroups = toggleGroup(openGroups, "nawig") }
            if (groupOpen(openGroups, "nawig")) {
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
                title = "Ostrzeżenia drogowe",
                subtitle = "Przejazdy kolejowe i szkoły przy trasie",
                checked = settings.roadWarnings,
                onChange = { onSettingsChange(settings.copy(roadWarnings = it)) }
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

            }

            SettingsGroupHeader("Korki i serwer", "Klucz TomTom, serwer tras", groupOpen(openGroups, "korki")) { openGroups = toggleGroup(openGroups, "korki") }
            if (groupOpen(openGroups, "korki")) {
            SectionTitle("Korki i utrudnienia (TomTom)")
            Text(
                "Wpisz darmowy klucz z developer.tomtom.com (konto → Keys). " +
                        "Bez klucza aplikacja działa normalnie, ale bez korków i bez wyników z bazy sklepów i firm TomTom w wyszukiwarce.",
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

            }

            SettingsGroupHeader("Głos i pojazd", "Głos komunikatów, znacznik pojazdu", groupOpen(openGroups, "glos")) { openGroups = toggleGroup(openGroups, "glos") }
            if (groupOpen(openGroups, "glos")) {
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

            SectionTitle("Znacznik pojazdu")
            listOf(
                Triple("arrow", "Strzałka", "Klasyczny grot kierunku jazdy"),
                Triple("bike", "Motocykl", "Sylwetka motocykla z góry"),
                Triple("car", "Auto", "Sylwetka samochodu z góry")
            ).forEach { (key, label, desc) ->
                Row(
                    modifier = Modifier.fillMaxWidth()
                        .clickable { onSettingsChange(settings.copy(vehicleIcon = key)) }
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = settings.vehicleIcon == key, onClick = { onSettingsChange(settings.copy(vehicleIcon = key)) },
                        colors = RadioButtonDefaults.colors(selectedColor = Cockpit.Accent))
                    Spacer(Modifier.width(6.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(label, style = MaterialTheme.typography.bodyLarge)
                        Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            }

            SettingsGroupHeader("Panele i przejazd", "Panele nawigacji, nagrywanie przejazdu", groupOpen(openGroups, "przejazd")) { openGroups = toggleGroup(openGroups, "przejazd") }
            if (groupOpen(openGroups, "przejazd")) {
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
            SettingSwitch(
                title = "Kategorie pod wyszukiwarką",
                subtitle = "Rząd skrótów: stacje, kawa, warsztaty, parkingi, widoki",
                checked = settings.showCategoryChips,
                onChange = { onSettingsChange(settings.copy(showCategoryChips = it)) }
            )
            // Kategorie świecące na mapie na stałe (od przybliżenia ok. 14, pod linią trasy); wielokrotny wybór, klikalne
            Text("Ikony na mapie na stałe", style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp))
            val pinned = remember(settings.pinnedCategories) { PoiCategory.parseSet(settings.pinnedCategories) }
            @OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
            androidx.compose.foundation.layout.FlowRow(
                modifier = Modifier.padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PoiCategory.values().forEach { cat ->
                    ChipButton(cat.label, cat.icon, selected = cat in pinned, onClick = {
                        val next = if (cat in pinned) pinned - cat else pinned + cat
                        onSettingsChange(settings.copy(pinnedCategories = PoiCategory.encode(next)))
                    })
                }
            }
            // Panele nawigacji: rozmiar w poziomie, przezroczystość i dodatkowe pola (zmiana działa od razu)
            Text("Panele nawigacji", style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp))
            Row(modifier = Modifier.padding(horizontal = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ChipButton("Rozmiar: normalny", null, selected = settings.panelSize != "small",
                    onClick = { onSettingsChange(settings.copy(panelSize = "normal")) })
                ChipButton("Rozmiar: mały (poziomo)", null, selected = settings.panelSize == "small",
                    onClick = { onSettingsChange(settings.copy(panelSize = "small")) })
            }
            // W stylu Szkło nawigacja jest bez okienek, więc przezroczystość paneli nic nie zmienia
            if (!(CockpitMode.glass && GlassTokens.NAV_FRAMELESS)) {
            Text("Przezroczystość paneli: ${100 - settings.panelOpacity}%", color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp))
            androidx.compose.material3.Slider(
                value = (100 - settings.panelOpacity).toFloat(),
                onValueChange = { onSettingsChange(settings.copy(panelOpacity = 100 - it.toInt().coerceIn(0, 40))) },
                valueRange = 0f..40f,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            }
            val fields = remember(settings.panelFields) { PanelInfo.parse(settings.panelFields) }
            Text("Dodatkowe pola w panelu jazdy", color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp))
            @OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
            androidx.compose.foundation.layout.FlowRow(
                modifier = Modifier.padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PanelField.values().forEach { f ->
                    ChipButton(f.label, null, selected = f in fields, onClick = {
                        val next = if (f in fields) fields - f else fields + f
                        onSettingsChange(settings.copy(panelFields = PanelInfo.encode(next)))
                    })
                }
            }
            SettingSwitch(
                title = "Kolor trasy według ruchu",
                subtitle = "Odcinki z utrudnieniami na pomarańczowo i czerwono zamiast krętości (wymaga klucza TomTom)",
                checked = settings.routeColorMode == "traffic",
                onChange = { onSettingsChange(settings.copy(routeColorMode = if (it) "traffic" else "curves")) }
            )

            }

            SettingsGroupHeader("Ekran auta", "Rozmiar interfejsu w Android Auto", groupOpen(openGroups, "auto")) { openGroups = toggleGroup(openGroups, "auto") }
            if (groupOpen(openGroups, "auto")) {
            SectionTitle("Ekran auta")
            Text("Rozmiar interfejsu w aucie (po ponownym połączeniu z autem)", color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp))
            Row(modifier = Modifier.padding(horizontal = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("small" to "Mały", "normal" to "Normalny", "large" to "Duży").forEach { (key, label) ->
                    ChipButton(label, null, selected = (if (settings.carUiSize == "small" || settings.carUiSize == "large") settings.carUiSize else "normal") == key,
                        onClick = { onSettingsChange(settings.copy(carUiSize = key)) })
                }
            }

            }

            SettingsGroupHeader("Zaawansowane", "Tryby testowe, historia", groupOpen(openGroups, "zaaw")) { openGroups = toggleGroup(openGroups, "zaaw") }
            if (groupOpen(openGroups, "zaaw")) {
            SectionTitle("Testy")
            SettingSwitch(
                title = "Tryb testowy (symulacja)",
                subtitle = "Kropka sama jedzie po trasie, do testów przy biurku",
                checked = settings.simulate,
                onChange = { onSettingsChange(settings.copy(simulate = it)) }
            )
            SettingSwitch(
                title = "Tryb testowy ekranu auta",
                subtitle = "W menu auta pojawią się „Test” (jazda testowa, prędkość, dzień i noc) oraz „Diagnostyka”. Nie zmienia zwykłej jazdy",
                checked = settings.carTestMode,
                onChange = { onSettingsChange(settings.copy(carTestMode = it)) }
            )

            SectionTitle("Historia")
            Column(modifier = Modifier.padding(horizontal = 8.dp)) {
                ScreenTextButton("Wyczyść ostatnie trasy", onClearRoutes, color = Cockpit.Danger)
                ScreenTextButton("Wyczyść historię wyszukiwania", onClearPlaces, color = Cockpit.Danger)
            }

            }

            SectionTitle("O aplikacji")
            // Numer wersji i kod kompilacji z pakietu; długie naciśnięcie kopiuje je do schowka (do zgłoszeń błędów)
            val aboutContext = androidx.compose.ui.platform.LocalContext.current
            val versionLabel = remember {
                runCatching {
                    val pi = aboutContext.packageManager.getPackageInfo(aboutContext.packageName, 0)
                    "${pi.versionName} (kod ${androidx.core.content.pm.PackageInfoCompat.getLongVersionCode(pi)})"
                }.getOrDefault("nieznana")
            }
            Text(
                "MapZ · wersja $versionLabel",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .combinedClickable(onClick = {}, onLongClick = {
                        val cm = aboutContext.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                        cm.setPrimaryClip(android.content.ClipData.newPlainText("Wersja MapZ", "MapZ $versionLabel"))
                        android.widget.Toast.makeText(aboutContext, "Skopiowano wersję", android.widget.Toast.LENGTH_SHORT).show()
                    })
            )
            Text(
                "Mapa: OpenFreeMap © OpenMapTiles, dane © OpenStreetMap\nWyszukiwanie: Photon + TomTom · Trasy: GraphHopper",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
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
internal fun SettingSwitch(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    // Cały wiersz jest jednym przełącznikiem dla TalkBack: sam Switch nie ma własnego celu dotyku
    CardRow(
        modifier = Modifier.semantics(mergeDescendants = true) {
            role = Role.Switch
            stateDescription = if (checked) "Włączone" else "Wyłączone"
        },
        onClick = { onChange(!checked) }
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Cockpit.Text)
            Text(subtitle, fontSize = 13.sp, color = Cockpit.TextDim)
        }
        Switch(
            checked = checked, onCheckedChange = null,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Cockpit.OnAccent, checkedTrackColor = Cockpit.AccentFill, checkedBorderColor = Cockpit.Accent,
                uncheckedThumbColor = Cockpit.TextDim, uncheckedTrackColor = Cockpit.Inset,
                uncheckedBorderColor = Color.White.copy(alpha = 0.18f)
            )
        )
    }
}

// =====================================================================
// Formatowanie tekstu
// =====================================================================

private fun toggleGroup(current: String, id: String): String {
    val set = current.split(",").filter { it.isNotEmpty() }.toMutableList()
    if (!set.remove(id)) set.add(id)
    return set.joinToString(",")
}

private fun groupOpen(current: String, id: String): Boolean = current.split(",").contains(id)

/** Nagłówek zwijanego działu ustawień: tytuł, krótki opis zawartości i strzałka (dla czytnika ekranu: rozwinięte/zwinięte). */
@Composable
private fun SettingsGroupHeader(title: String, subtitle: String, open: Boolean, onToggle: () -> Unit) {
    androidx.compose.material3.Surface(
        onClick = onToggle,
        shape = CockpitShape.Card,
        color = Cockpit.Panel,
        border = androidx.compose.foundation.BorderStroke(1.dp, Cockpit.Line),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 5.dp)
            .semantics { role = Role.Button; stateDescription = if (open) "Rozwinięte" else "Zwinięte" }
    ) {
        Row(Modifier.padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Cockpit.Text)
                Text(subtitle, fontSize = 13.sp, color = Cockpit.TextDim)
            }
            Text(if (open) "▾" else "▸", fontSize = 20.sp, color = Cockpit.Accent)
        }
    }
}
