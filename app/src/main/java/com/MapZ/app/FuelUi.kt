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

/* Stacje paliw na trasie: okno wyboru i pasek (wyniesione z Overlays.kt). */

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
