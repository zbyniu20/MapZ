package com.motonav.app

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

// =====================================================================
// Wspólne elementy okien dialogowych i list w stylu Cockpit (NOWY plik).
// Grafit zamiast jasnych okien Material, limonkowe akcenty, duże pola dotyku pod rękawice.
// =====================================================================

private val CockpitInset = Color(0xFF2A2F37)   // wgłębienie: tor suwaka, wyłączony przełącznik
private val CockpitRaised = Color(0xFF1D2127)  // wypukły element: odznaka, przycisk dodatkowy

/**
 * Okno dialogowe: grafitowy panel z głębią, limonkowym „kickerem” nad tytułem i przyciskami na dole.
 * Treść przewija się (gdy nie zmieści się na ekranie, np. poziomo), a przyciski zostają zawsze widoczne.
 * Gdy treść sama ma przewijaną listę (LazyColumn), ustaw [scroll] = false.
 * Wejście: krótkie powiększenie + pojawienie się, czytane tylko w fazie rysowania.
 */
@Composable
fun CockpitDialog(
    title: String,
    onDismiss: () -> Unit,
    actions: @Composable RowScope.() -> Unit,
    kicker: String? = null,
    scroll: Boolean = true,
    dismissOnClickOutside: Boolean = true,   // false: stuknięcie obok okna go nie zamyka (np. w czasie szukania)
    content: @Composable ColumnScope.() -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnClickOutside = dismissOnClickOutside)
    ) {
        val enter = remember { Animatable(0f) }
        LaunchedEffect(Unit) { enter.animateTo(1f, tween(220)) }
        val maxH = (LocalConfiguration.current.screenHeightDp * 0.9f).dp
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = Cockpit.Panel,
            contentColor = Cockpit.Text,
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.10f)),
            shadowElevation = 16.dp,
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .heightIn(max = maxH)
                .graphicsLayer {
                    val t = enter.value
                    alpha = t
                    scaleX = 0.92f + 0.08f * t
                    scaleY = 0.92f + 0.08f * t
                }
        ) {
            Column(modifier = Modifier.cockpitDepth(28.dp).padding(horizontal = 20.dp, vertical = 20.dp)) {
                if (kicker != null) {
                    Text(kicker, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.6.sp, color = Cockpit.Accent)
                }
                Text(title, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Cockpit.Text)
                Spacer(Modifier.height(14.dp))
                val body = if (scroll) Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())
                else Modifier.weight(1f, fill = false)
                Column(modifier = body) { content() }
                Spacer(Modifier.height(18.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) { actions() }
            }
        }
    }
}

/** Przycisk dodatkowy (Anuluj, Zamknij, Spróbuj ponownie): grafitowa pigułka z głębią, min. 60 dp. */
@Composable
fun CockpitGhostButton(label: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    val source = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(50),
        color = CockpitRaised,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
        interactionSource = source,
        modifier = modifier.heightIn(min = 60.dp).pressScale(source, 0.96f)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.cockpitDepth(30.dp).padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            Text(label, fontSize = 18.sp, fontWeight = FontWeight.SemiBold,
                color = if (enabled) Cockpit.Text else Cockpit.TextDim, maxLines = 1)
        }
    }
}

/** Mała etykieta sekcji wielkimi literami (jak „KRĘTOŚĆ” w panelu trasy). */
@Composable
fun CockpitSectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(text, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp,
        color = Cockpit.TextDim, modifier = modifier)
}

/** Cienka linia oddzielająca wiersze. */
@Composable
fun CockpitDivider(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxWidth().height(1.dp).background(Color.White.copy(alpha = 0.07f)))
}

/** Wiersz z przełącznikiem: cały wiersz jest polem dotyku (min. 56 dp), przełącznik limonkowy. */
@Composable
fun CockpitSwitchRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .toggleable(value = checked, role = Role.Switch, onValueChange = onChange)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 17.sp, color = Cockpit.Text, modifier = Modifier.weight(1f))
        Spacer(Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = null,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Cockpit.OnAccent,
                checkedTrackColor = Cockpit.Accent,
                checkedBorderColor = Color.Transparent,
                uncheckedThumbColor = Cockpit.TextDim,
                uncheckedTrackColor = CockpitInset,
                uncheckedBorderColor = Color.White.copy(alpha = 0.18f)
            )
        )
    }
}

/** Suwak w kolorach Cockpit: limonkowy kciuk i aktywny tor, ciemny tor nieaktywny, bez kropek kroków. */
@Composable
fun CockpitSlider(
    value: Float,
    onChange: (Float) -> Unit,
    range: ClosedFloatingPointRange<Float>,
    steps: Int = 0,
    modifier: Modifier = Modifier
) {
    Slider(
        value = value,
        onValueChange = onChange,
        valueRange = range,
        steps = steps,
        modifier = modifier,
        colors = SliderDefaults.colors(
            thumbColor = Cockpit.Accent,
            activeTrackColor = Cockpit.Accent,
            inactiveTrackColor = CockpitInset,
            activeTickColor = Color.Transparent,
            inactiveTickColor = Color.Transparent
        )
    )
}

/** Wiersz „ładowanie”: limonkowy wskaźnik i napis. */
@Composable
fun CockpitProgressRow(text: String, modifier: Modifier = Modifier) {
    Row(modifier = modifier.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        CircularProgressIndicator(
            modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp,
            color = Cockpit.Accent, trackColor = Color.Transparent
        )
        Spacer(Modifier.width(12.dp))
        Text(text, fontSize = 15.sp, color = Cockpit.TextDim)
    }
}

/** Pole tekstowe w stylu Cockpit: ciemne, z limonkową ramką i kursorem po zaznaczeniu. */
@Composable
fun CockpitTextField(value: String, onValueChange: (String) -> Unit, label: String, modifier: Modifier = Modifier) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        modifier = modifier,
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Cockpit.Text,
            unfocusedTextColor = Cockpit.Text,
            cursorColor = Cockpit.Accent,
            focusedBorderColor = Cockpit.Accent,
            unfocusedBorderColor = Color.White.copy(alpha = 0.20f),
            focusedLabelColor = Cockpit.Accent,
            unfocusedLabelColor = Cockpit.TextDim
        )
    )
}

/** Okrągła odznaka z ikoną-emoji (np. stacja paliw) na liście. */
@Composable
fun CockpitBadge(emoji: String, modifier: Modifier = Modifier) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(46.dp)
            .background(CockpitRaised, androidx.compose.foundation.shape.CircleShape)
    ) { Text(emoji, fontSize = 22.sp) }
}

/** Wiersz listy w oknie lub panelu: min. 60 dp, zapada się przy dotyku (bez ramki, na tle panelu). */
@Composable
fun CockpitRow(onClick: () -> Unit, modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) {
    val source = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = Color.Transparent,
        interactionSource = source,
        modifier = modifier.fillMaxWidth().pressScale(source, 0.98f)
    ) {
        Row(
            modifier = Modifier.heightIn(min = 60.dp).padding(horizontal = 6.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
    }
}

/** Wiersz-kafel dla pełnoekranowych list (Moje trasy, Przejazdy): grafitowa karta z głębią. */
@Composable
fun CockpitCardRow(onClick: () -> Unit, modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) {
    val source = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = Cockpit.Panel,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.10f)),
        shadowElevation = 3.dp,
        interactionSource = source,
        modifier = modifier.fillMaxWidth().pressScale(source, 0.98f)
    ) {
        Row(
            modifier = Modifier.cockpitDepth(20.dp).padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
    }
}