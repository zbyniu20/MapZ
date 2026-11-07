package com.motonav.app

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Kolory ekranu nawigacji w stylu Map Google (tryb jasny i ciemny). */
data class GmPalette(
    val sheet: Color,        // dolny panel
    val sheetText: Color,
    val sheetSub: Color,
    val eta: Color,          // zielony czas dojazdu
    val button: Color,       // okrągłe przyciski
    val buttonIcon: Color,
    val outline: Color,
    val card: Color,         // turkusowa karta manewru
    val cardTab: Color,      // zakładka „Potem”
    val cardSub: Color,
    val speedBg: Color,
    val speedText: Color
)

object GmColors {
    val Light = GmPalette(
        sheet = Color.White, sheetText = Color(0xFF202124), sheetSub = Color(0xFF3C4043),
        eta = Color(0xFF188038),
        button = Color.White, buttonIcon = Color(0xFF3C4043), outline = Color(0xFFDADCE0),
        card = Color(0xFF0B615F), cardTab = Color(0xFF064B4A), cardSub = Color(0xFFCFE8E6),
        speedBg = Color.White, speedText = Color(0xFF202124)
    )
    val Dark = GmPalette(
        sheet = Color(0xFF1F2124), sheetText = Color(0xFFEDEFF2), sheetSub = Color(0xFFDADCE0),
        eta = Color(0xFF81C995),
        button = Color(0xFF26282C), buttonIcon = Color(0xFFEDEFF2), outline = Color(0xFF6E7378),
        card = Color(0xFF0A5755), cardTab = Color(0xFF053F3E), cardSub = Color(0xFFBFDCDA),
        speedBg = Color(0xFF26282C), speedText = Color.White
    )
}

/** Dzieli „Skręć w lewo na Molenstraat” na („Skręć w lewo”, „Molenstraat”). Bez nazwy ulicy: (null, tekst). */
fun splitInstruction(text: String): Pair<String?, String> {
    val idx = text.lastIndexOf(" na ")
    if (idx > 0 && idx + 4 < text.length) return text.substring(0, idx) to text.substring(idx + 4)
    return null to text
}

/** Ekran nawigacji w stylu Map Google: karta manewru, okrągłe przyciski, prędkość i dolny panel. */
@Composable
fun GmNavigationOverlay(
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
    delayNote: String?,
    rideMode: Boolean,
    curveProfile: List<CurvePoint>,
    night: Boolean,
    recording: Boolean = false,
    recordedM: Double = 0.0,
    onRecord: () -> Unit = {},
    curveSeries: CurveSeries? = null,
    altitudeM: Double? = null,
    lanes: List<Lane>? = null,
    altSavingMin: Int? = null,
    onAcceptAlt: () -> Unit = {},
    onDismissAlt: () -> Unit = {}
) {
    val c = if (night) GmColors.Dark else GmColors.Light
    val next = progress?.nextInstruction
    val then = progress?.thenInstruction
    val limit = progress?.speedLimitKmh

    BoxWithConstraints(modifier = Modifier.fillMaxSize().enterMotion()) {
        val land = maxWidth > maxHeight
        val sideW = maxWidth * 0.46f

        // ---------- Góra: karta manewru, ostrzeżenia ----------
        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .statusBarsPadding()
                .padding(horizontal = 10.dp, vertical = 8.dp)
                .then(if (land) Modifier.width(sideW) else Modifier.fillMaxWidth())
        ) {
            GmManeuverCard(next, then, progress, arrived, rerouting, land, rideMode, c)

            // Pasy ruchu przed manewrem
            if (lanes != null && !arrived) {
                Spacer(Modifier.height(8.dp))
                LaneRow(lanes, c.card)
            }

            if (!arrived && limit != null && speedKmh != null && speedKmh > limit + 20) {
                Spacer(Modifier.height(8.dp))
                Surface(shape = RoundedCornerShape(50), color = Color(0xFFD93025), shadowElevation = 6.dp) {
                    Text(
                        "Jedziesz zdecydowanie za szybko",
                        color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }

            if (hazardText != null && !arrived && hazardKind != "curve") {
                Spacer(Modifier.height(8.dp))
                val accent = when (hazardKind) {
                    "camera" -> Color(0xFFD93025)
                    "section" -> Color(0xFF8E24AA)
                    "traffic" -> Color(0xFFE8710A)
                    else -> Color(0xFFF9AB00)
                }
                val icon = when (hazardKind) {
                    "camera", "section" -> "📷"
                    "traffic" -> "🚗"
                    else -> "⚠"
                }
                Surface(shape = RoundedCornerShape(50), color = c.sheet, shadowElevation = 6.dp) {
                    Row(
                        modifier = Modifier.padding(start = 8.dp, end = 16.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(30.dp).clip(CircleShape).background(accent),
                            contentAlignment = Alignment.Center
                        ) { Text(icon, fontSize = 15.sp) }
                        Spacer(Modifier.width(10.dp))
                        Text(
                            hazardText + if (hazardDistanceM > 5) " · ${formatDistanceShort(hazardDistanceM)}" else "",
                            color = c.sheetText, fontWeight = FontWeight.SemiBold, fontSize = 15.sp
                        )
                    }
                }
            }

            // Zakręt albo seria zakrętów: w miejscu dawnego małego powiadomienia, pod kartą manewru
            if (curveSeries != null && !arrived && curveSeries.distanceM <= 500.0) {
                Spacer(Modifier.height(8.dp))
                CurveStrip(curveSeries, speedKmh, Modifier.fillMaxWidth())
            }
        }

        // ---------- Prawa strona: okrągłe przyciski ----------
        Column(
            modifier = Modifier
                .align(if (land) Alignment.TopEnd else Alignment.CenterEnd)
                .then(if (land) Modifier.statusBarsPadding() else Modifier)
                .padding(end = 12.dp, top = if (land) 8.dp else 0.dp),
            verticalArrangement = Arrangement.spacedBy(if (land) 10.dp else 14.dp),
            horizontalAlignment = Alignment.End
        ) {
            val s = if (land) 48 else 56
            RecordButton(recording, recordedM, onRecord, c.button)
            GmRoundButton(c, s, onMute) {
                Icon(if (muted) AppIcon.VolumeOff else AppIcon.Volume, contentDescription = "Głos",
                    tint = c.buttonIcon, modifier = Modifier.size(26.dp))
            }
            GmRoundButton(c, s, onFuel) {
                Icon(AppIcon.Fuel, contentDescription = "Stacje paliw",
                    tint = c.buttonIcon, modifier = Modifier.size(26.dp))
            }
        }

        // ---------- Prędkość i ograniczenie ----------
        val speedContent: @Composable () -> Unit = {
            if (altitudeM != null) {
                AltitudeChip(altitudeM, c.speedBg, c.speedText, c.outline)
            }
            if (limit != null) {
                Surface(
                    shape = CircleShape, color = Color.White,
                    border = BorderStroke(5.dp, Color(0xFFD93025)), shadowElevation = 4.dp,
                    modifier = Modifier.size(if (land) 54.dp else 60.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("$limit", color = Color.Black, fontSize = 22.sp, fontWeight = FontWeight.Black)
                    }
                }
            }
            if (speedKmh != null) {
                val tooFast = limit != null && speedKmh > limit + 3
                Surface(
                    shape = CircleShape, color = c.speedBg,
                    border = BorderStroke(1.dp, c.outline), shadowElevation = 4.dp,
                    modifier = Modifier.size(if (land) 58.dp else 66.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("$speedKmh", fontSize = 24.sp, fontWeight = FontWeight.Bold,
                            color = if (tooFast) Color(0xFFD93025) else c.speedText)
                        Text("km/h", fontSize = 11.sp, color = if (tooFast) Color(0xFFD93025) else c.speedText)
                    }
                }
            }
        }
        if (land) {
            Row(
                modifier = Modifier.align(Alignment.BottomEnd).navigationBarsPadding().padding(end = 12.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) { speedContent() }
        } else {
            Column(
                modifier = Modifier.align(Alignment.BottomStart).navigationBarsPadding().padding(start = 12.dp, bottom = 136.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) { speedContent() }
        }

        // ---------- Dół: „Wyśrodkuj” i panel z czasem dojazdu ----------
        Column(
            modifier = Modifier
                .align(if (land) Alignment.BottomStart else Alignment.BottomCenter)
                .then(
                    if (land) Modifier.navigationBarsPadding().padding(12.dp).width(sideW)
                    else Modifier.fillMaxWidth()
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Szybsza trasa (korek na obecnej)
            if (altSavingMin != null && !arrived) {
                AltRouteCard(altSavingMin, c.sheet, c.sheetText, onAcceptAlt, onDismissAlt)
                Spacer(Modifier.height(10.dp))
            }
            if (!following) {
                Surface(onClick = onRecenter, shape = RoundedCornerShape(50), color = c.button, shadowElevation = 6.dp) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(AppIcon.Locate, contentDescription = null,
                            tint = Color(0xFF1A73E8), modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Wyśrodkuj", color = c.sheetText, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                    }
                }
                Spacer(Modifier.height(10.dp))
            }

            Surface(
                shape = if (land) RoundedCornerShape(28.dp) else RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                color = c.sheet,
                shadowElevation = 16.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .then(if (land) Modifier else Modifier.navigationBarsPadding())
                        .padding(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier.width(36.dp).height(4.dp).clip(RoundedCornerShape(2.dp))
                            .background(c.outline)
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        GmOutlinedCircle(c, if (land) 48 else 56, onStop) {
                            Icon(AppIcon.Close, contentDescription = "Zakończ nawigację",
                                tint = c.sheetText, modifier = Modifier.size(26.dp))
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            when {
                                arrived -> Text("Dotarłeś do celu", color = c.sheetText,
                                    fontSize = 22.sp, fontWeight = FontWeight.Bold)
                                progress != null -> {
                                    Text(formatDuration(progress.remainingTimeMs), color = c.eta,
                                        fontSize = if (land) 26.sp else 32.sp, fontWeight = FontWeight.Bold)
                                    Text(
                                        "${formatDistanceShort(progress.remainingM)} • ${arrivalClock(progress.remainingTimeMs)}",
                                        color = c.sheetSub, fontSize = if (land) 15.sp else 17.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                            if (delayNote != null) {
                                Text(delayNote, color = Color(0xFFE8710A), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            }
                            if (simulate) {
                                Text("Tryb testowy", color = c.sheetSub, fontSize = 12.sp)
                            }
                            if (errorText != null) {
                                Text(errorText, color = Color(0xFFD93025), fontSize = 12.sp,
                                    textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        GmOutlinedCircle(c, if (land) 48 else 56, onOverview) {
                            Icon(AppIcon.Route, contentDescription = "Cała trasa",
                                tint = c.sheetText, modifier = Modifier.size(26.dp))
                        }
                    }
                }
            }
        }
    }
}

/** Turkusowa karta manewru z zakładką „Potem”, jak w Mapach Google. */
@Composable
private fun GmManeuverCard(
    next: Instruction?,
    then: Instruction?,
    progress: NavProgress?,
    arrived: Boolean,
    rerouting: Boolean,
    land: Boolean,
    rideMode: Boolean,
    c: GmPalette
) {
    val showThen = then != null && !arrived
    Column {
        Surface(
            shape = if (showThen) RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp, bottomEnd = 28.dp, bottomStart = 0.dp)
            else RoundedCornerShape(28.dp),
            color = c.card,
            shadowElevation = 8.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = if (land) 10.dp else 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val sign = when {
                    arrived -> Sign.FINISH
                    next != null -> next.sign
                    else -> Sign.CONTINUE
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    ManeuverIcon(sign, if (land) 40 else 56)
                    if (progress != null && !arrived) {
                        Text(
                            formatDistanceShort(progress.distanceToNextM), color = Color.White,
                            fontSize = if (rideMode) 26.sp else if (land) 16.sp else 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(Modifier.width(18.dp))
                Column(modifier = Modifier.weight(1f)) {
                    when {
                        arrived -> Text("Jesteś u celu", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                        progress == null -> Text("Szukam pozycji…", color = Color.White, fontSize = 20.sp)
                        else -> {
                            val (lead, street) = splitInstruction(next?.text ?: "Jedź dalej")
                            if (lead != null) {
                                Text(lead, color = c.cardSub, fontSize = if (land) 13.sp else 16.sp,
                                    fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Text(
                                street, color = Color.White,
                                fontSize = if (land) 20.sp else 28.sp, lineHeight = if (land) 24.sp else 32.sp,
                                fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    if (rerouting) {
                        Text("Wyznaczam nową trasę…", color = Color(0xFFFFD27A), fontSize = 14.sp)
                    }
                }
            }
        }
        if (then != null && !arrived) {
            Surface(
                shape = RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp),
                color = c.cardTab,
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = if (land) 6.dp else 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Potem", color = Color.White, fontSize = if (land) 15.sp else 19.sp)
                    Spacer(Modifier.width(10.dp))
                    ManeuverIcon(then.sign, if (land) 22 else 28)
                }
            }
        }
    }
}

@Composable
private fun GmRoundButton(c: GmPalette, size: Int, onClick: () -> Unit, content: @Composable () -> Unit) {
    Surface(onClick = onClick, shape = CircleShape, color = c.button, shadowElevation = 6.dp,
        modifier = Modifier.size(size.dp)) {
        Box(contentAlignment = Alignment.Center) { content() }
    }
}

@Composable
private fun GmOutlinedCircle(c: GmPalette, size: Int, onClick: () -> Unit, content: @Composable () -> Unit) {
    Surface(onClick = onClick, shape = CircleShape, color = c.sheet, border = BorderStroke(1.5.dp, c.outline),
        modifier = Modifier.size(size.dp)) {
        Box(contentAlignment = Alignment.Center) { content() }
    }
}


/**
 * Przycisk nagrywania przejazdu.
 * Przed nagrywaniem: okrągły przycisk z czerwoną kropką.
 * Podczas nagrywania: czerwona pigułka z białym kwadratem „stop”, pulsującą kropką i przejechanym dystansem.
 */
@Composable
fun RecordButton(recording: Boolean, distanceM: Double, onClick: () -> Unit, buttonColor: Color = Color.White) {
    if (!recording) {
        Surface(onClick = onClick, shape = CircleShape, color = buttonColor, shadowElevation = 6.dp,
            modifier = Modifier.size(52.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Box(Modifier.size(20.dp).clip(CircleShape).background(Color(0xFFD93025)))
            }
        }
    } else {
        val pulse = rememberInfiniteTransition(label = "rec")
        val a by pulse.animateFloat(
            initialValue = 1f, targetValue = 0.25f,
            animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse), label = "recAlpha"
        )
        Surface(onClick = onClick, shape = RoundedCornerShape(50), color = Color(0xFFD93025), shadowElevation = 8.dp) {
            Row(
                modifier = Modifier.padding(start = 14.dp, end = 16.dp, top = 12.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(10.dp).alpha(a).clip(CircleShape).background(Color.White))
                Spacer(Modifier.width(8.dp))
                Text("REC ${formatDistanceShort(distanceM)}", color = Color.White,
                    fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Spacer(Modifier.width(10.dp))
                Box(Modifier.size(14.dp).clip(RoundedCornerShape(2.dp)).background(Color.White))
            }
        }
    }
}


/** Wskaźnik wysokości nad poziomem morza (np. „▲ 12 m”). */
@Composable
fun AltitudeChip(altitudeM: Double, bg: Color, fg: Color, outline: Color) {
    Surface(shape = RoundedCornerShape(50), color = bg, border = BorderStroke(1.dp, outline), shadowElevation = 4.dp) {
        Text(
            "▲ ${Math.round(altitudeM)} m",
            color = fg, fontSize = 14.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}
