package com.MapZ.app

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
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
        if (extras.gpsStale) StatusPill(EdgeState.NO_GPS, "Brak GPS", Cockpit.Danger)
        if (!extras.online) StatusPill(EdgeState.NO_NET, "Brak sieci", Color(0xFFB26A00))
    }
}

/** Rodzaj stanu brzegowego: ikona rysowana jedną kreską (jak reszta ikon Cockpit), z przekreśleniem dla braku sygnału. */
internal enum class EdgeState { NO_GPS, NO_NET, REROUTING }

/** Spójna grafika stanów brzegowych (brak GPS, brak sieci, przeliczanie trasy): ikona w kółku i podpis, ten sam kształt pigułki. */
@Composable
internal fun EdgeStateGlyph(state: EdgeState, color: Color, modifier: Modifier = Modifier.size(18.dp)) {
    androidx.compose.foundation.Canvas(modifier) {
        val w = size.minDimension
        val stroke = androidx.compose.ui.graphics.drawscope.Stroke(width = w * 0.11f, cap = androidx.compose.ui.graphics.StrokeCap.Round)
        val c = center
        when (state) {
            EdgeState.NO_GPS -> {   // celownik z przekreśleniem
                drawCircle(color, radius = w * 0.28f, center = c, style = stroke)
                drawCircle(color, radius = w * 0.07f, center = c)
                for ((dx, dy) in listOf(0f to -1f, 0f to 1f, -1f to 0f, 1f to 0f)) {
                    drawLine(color, androidx.compose.ui.geometry.Offset(c.x + dx * w * 0.34f, c.y + dy * w * 0.34f),
                        androidx.compose.ui.geometry.Offset(c.x + dx * w * 0.46f, c.y + dy * w * 0.46f), w * 0.11f,
                        androidx.compose.ui.graphics.StrokeCap.Round)
                }
                drawLine(color, androidx.compose.ui.geometry.Offset(w * 0.12f, w * 0.88f),
                    androidx.compose.ui.geometry.Offset(w * 0.88f, w * 0.12f), w * 0.11f, androidx.compose.ui.graphics.StrokeCap.Round)
            }
            EdgeState.NO_NET -> {   // trzy słupki zasięgu z przekreśleniem
                for (i in 0..2) {
                    val x = w * (0.22f + i * 0.28f)
                    val top = w * (0.62f - i * 0.2f)
                    drawLine(color, androidx.compose.ui.geometry.Offset(x, w * 0.8f), androidx.compose.ui.geometry.Offset(x, top),
                        w * 0.13f, androidx.compose.ui.graphics.StrokeCap.Round)
                }
                drawLine(color, androidx.compose.ui.geometry.Offset(w * 0.1f, w * 0.9f),
                    androidx.compose.ui.geometry.Offset(w * 0.9f, w * 0.1f), w * 0.11f, androidx.compose.ui.graphics.StrokeCap.Round)
            }
            EdgeState.REROUTING -> {   // okrągła strzałka (odświeżanie trasy)
                drawArc(color, startAngle = 40f, sweepAngle = 280f, useCenter = false, style = stroke,
                    topLeft = androidx.compose.ui.geometry.Offset(w * 0.18f, w * 0.18f),
                    size = androidx.compose.ui.geometry.Size(w * 0.64f, w * 0.64f))
                drawLine(color, androidx.compose.ui.geometry.Offset(w * 0.78f, w * 0.14f), androidx.compose.ui.geometry.Offset(w * 0.78f, w * 0.36f),
                    w * 0.11f, androidx.compose.ui.graphics.StrokeCap.Round)
                drawLine(color, androidx.compose.ui.geometry.Offset(w * 0.78f, w * 0.36f), androidx.compose.ui.geometry.Offset(w * 0.56f, w * 0.36f),
                    w * 0.11f, androidx.compose.ui.graphics.StrokeCap.Round)
            }
        }
    }
}

@Composable
private fun StatusPill(state: EdgeState, text: String, color: Color) {
    Surface(shape = CockpitShape.Pill, color = color, shadowElevation = 4.dp) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(start = 10.dp, end = 14.dp, top = 6.dp, bottom = 6.dp)) {
            EdgeStateGlyph(state, Color.White)
            Spacer(Modifier.width(6.dp))
            Text(text, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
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
        val frameless = glassFrameless
        Surface(
            onClick = extras.onToggleNorth,
            shape = cockpitRoundShape(size.toFloat()),
            color = if (frameless) androidx.compose.ui.graphics.Color.Transparent else buttonColor,
            shadowElevation = glassElevation(6.dp),
            modifier = (if (frameless) Modifier.glassHalo() else Modifier.glassShadow()).size(size.dp).semantics { contentDescription = desc }
        ) {
            Box(contentAlignment = Alignment.Center,
                modifier = if (CockpitMode.glass && !frameless) Modifier.fillMaxSize().cockpitDepth((size / 2f).dp) else Modifier) {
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
    val frameless = glassFrameless
    GlassTextShadowScope(frameless) {
    Surface(onClick = skip, shape = CockpitShape.Pill, color = if (frameless) androidx.compose.ui.graphics.Color.Transparent else color,
        shadowElevation = glassElevation(6.dp),
        border = if (frameless) null else BorderStroke(1.dp, outline),
        modifier = (if (frameless) Modifier.glassPlate() else Modifier.glassShadow()).heightIn(min = 56.dp)) {
        Row(modifier = Modifier.heightIn(min = 56.dp).padding(horizontal = 20.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Pomiń przystanek", color = textColor, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
    }
    }
}
