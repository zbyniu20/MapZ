package com.MapZ.app

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Panel jazdy bez trasy na telefonie (odpowiednik panelu na ekranie auta): prędkość ze znakiem limitu,
 * droga i miejscowość („N242 · Heerhugowaard”), a pod spodem godzina i kierunek jazdy (wysokość to mało użyteczny szum, więc jej tu nie ma).
 */
@Composable
fun FreeDrivePanel(
    speedKmh: Int?,
    limitKmh: Int?,
    road: String?,
    place: String?,
    altitudeM: Double?,
    bearing: Double,
    bearingKnown: Boolean,
    minuteNow: Long,
    modifier: Modifier = Modifier
) {
    val v = speedKmh ?: 0
    val label = RoadPicker.join(road, place)
    val time = remember(minuteNow) { java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()).format(java.util.Date(minuteNow)) }
    val details = buildList {
        add(time)
        if (bearingKnown && v >= 5) add(RoadPicker.compass(bearing))
    }.joinToString("  ·  ")
    val glass = CockpitMode.glass
    Surface(shape = CockpitShape.Card, color = if (glass) panelColor(PanelKind.Pill) else Cockpit.Panel,
        border = BorderStroke(1.dp, if (glass) GlassTokens.baseBorder else Cockpit.Line), shadowElevation = glassElevation(6.dp),
        modifier = modifier.glassShadow()) {
        Column((if (glass) Modifier.cockpitDepth(GlassRadius) else Modifier).padding(horizontal = 16.dp, vertical = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(v.toString(), fontSize = 40.sp, fontWeight = FontWeight.ExtraBold, fontFamily = NumberFont, style = TabularNums,
                    color = speedColor(Cockpit.Text, speedKmh, limitKmh))
                Spacer(Modifier.width(5.dp))
                Text("km/h", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Cockpit.TextDim,
                    modifier = Modifier.padding(top = 14.dp))
                if (limitKmh != null) {
                    Spacer(Modifier.width(14.dp))
                    FreeDriveLimitSign(limitKmh)
                }
            }
            if (label.isNotEmpty()) {
                Text(label, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Cockpit.Text, maxLines = 1,
                    overflow = TextOverflow.Ellipsis, modifier = Modifier.widthIn(max = 280.dp).padding(top = 2.dp))
            }
            Text(details, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Cockpit.TextDim, modifier = Modifier.padding(top = 2.dp))
        }
    }
}

/** Znak ograniczenia prędkości: biała tarcza, czerwone obramowanie, czarna liczba. */
@Composable
private fun FreeDriveLimitSign(limit: Int) {
    Surface(shape = CircleShape, color = Color.White, border = BorderStroke(5.dp, Cockpit.Danger), shadowElevation = 3.dp,
        modifier = Modifier.size(52.dp)) {
        Box(contentAlignment = Alignment.Center) {
            Text(limit.toString(), color = Color(0xFF111111), fontWeight = FontWeight.ExtraBold, fontFamily = NumberFont,
                fontSize = if (limit >= 100) 18.sp else 22.sp, maxLines = 1)
        }
    }
}
