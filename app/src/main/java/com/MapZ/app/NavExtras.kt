package com.MapZ.app

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Dodatki ekranu nawigacji wspólne dla ekran nawigacji (GmNav): kompas północ/kierunek jazdy,
 * baner „Brak GPS” / „Brak sieci”, przycisk „Pomiń” przy najbliższym przystanku i czas dojazdu z NavSession.
 * Osobna paczka parametrów, żeby nie rozdymać podpisów obu ekranów.
 */
@Immutable
data class NavExtras(
    val northUp: Boolean = false,
    val onToggleNorth: () -> Unit = {},
    val gpsStale: Boolean = false,
    val online: Boolean = true,
    /** Czas do celu z korkami (State.etaMs): jedno źródło, korków nie doliczamy drugi raz. */
    val etaMs: Long? = null,
    /** Pominięcie najbliższego przystanku pośredniego; null = brak przystanku. */
    val onSkipStop: (() -> Unit)? = null,
    /** Dodatkowa linijka panelu jazdy z pól wybranych w Ustawieniach (godzina, bateria, GPS, czas jazdy); null = brak. */
    val infoLine: String? = null
)

/** Pasek „Brak GPS” / „Brak sieci” (jedna lub dwie małe pastylki). Nic nie rysuje, gdy wszystko działa. */
@Composable
fun NavStatusBanners(extras: NavExtras, modifier: Modifier = Modifier) {
    if (!extras.gpsStale && extras.online) return
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        if (extras.gpsStale) StatusPill("Brak GPS", Cockpit.Danger)
        if (!extras.online) StatusPill("Brak sieci", Color(0xFFB26A00))
    }
}

@Composable
private fun StatusPill(text: String, color: Color) {
    Surface(shape = CockpitShape.Pill, color = color, shadowElevation = 4.dp) {
        Text(text, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp))
    }
}

/**
 * Okrągły przycisk kompasu w nawigacji: „N” (północ u góry) albo strzałka (kierunek jazdy). Stuknięcie przełącza tryb,
 * wybór jest zapamiętywany. Własny przycisk, bo systemowy kompas MapLibre znika, gdy mapa jest skierowana na północ.
 */
@Composable
fun NorthToggleButton(extras: NavExtras, size: Int, buttonColor: Color, iconColor: Color) {
    val desc = if (extras.northUp) "Mapa: północ u góry. Stuknij, aby obracać mapę z kierunkiem jazdy"
    else "Mapa obraca się z kierunkiem jazdy. Stuknij, aby ustawić północ u góry"
    HintBox(if (extras.northUp) "Północ u góry (stuknij: obracaj z jazdą)" else "Mapa obraca się z jazdą (stuknij: północ u góry)") {
        Surface(
            onClick = extras.onToggleNorth,
            shape = cockpitRoundShape(size.toFloat()),
            color = buttonColor,
            shadowElevation = 6.dp,
            modifier = Modifier.size(size.dp).semantics { contentDescription = desc }
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(if (extras.northUp) "N" else "↑", color = if (extras.northUp) Cockpit.Accent else iconColor,
                    fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

/** Przycisk „Pomiń” przy najbliższym przystanku: wywołuje NavSession.skipNextStop(). */
@Composable
fun SkipStopChip(extras: NavExtras, color: Color, textColor: Color, outline: Color) {
    val skip = extras.onSkipStop ?: return
    Surface(onClick = skip, shape = CockpitShape.Pill, color = color, shadowElevation = 6.dp,
        border = BorderStroke(1.dp, outline)) {
        Row(modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Pomiń przystanek", color = textColor, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
