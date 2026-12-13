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

/* Ekran map offline (wyniesiony z Screens.kt). */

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
    var areaToDelete by remember { mutableStateOf<OfflineArea?>(null) }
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
                    shape = cockpitPanelShape(20.dp),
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
                        // Mapy ważą setki MB, a ponowne pobranie zwykle wymaga Wi-Fi: usuwamy dopiero po potwierdzeniu
                        IconButton(onClick = { areaToDelete = area }) {
                            Icon(AppIcon.Delete, contentDescription = "Usuń mapę ${area.name}",
                                tint = Cockpit.TextDim)
                        }
                    }
                }
            }
            areaToDelete?.let { area ->
                CockpitDialog(
                    kicker = "MAPY OFFLINE",
                    title = "Usunąć mapę?",
                    onDismiss = { areaToDelete = null },
                    actions = {
                        CockpitGhostButton("Anuluj", { areaToDelete = null }, Modifier.weight(1f))
                        CockpitGhostButton("Usuń", {
                            controller.delete(area.ids)
                            areaToDelete = null
                        }, Modifier.weight(1f))
                    }
                ) {
                    Text(offlineDeleteMessage(area.name, area.sizeBytes), color = Cockpit.TextDim)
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

/** Pytanie przed usunięciem mapy offline: ile miejsca zwolni i że ponowne pobranie wymaga internetu. */
fun offlineDeleteMessage(name: String, sizeBytes: Long): String =
    "„$name” (" + String.format(Locale.US, "%.0f MB", sizeBytes / 1_048_576.0) +
            ") zniknie z telefonu. Ponowne pobranie wymaga internetu, najlepiej Wi-Fi."
