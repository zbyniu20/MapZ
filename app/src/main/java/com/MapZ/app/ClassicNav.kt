package com.MapZ.app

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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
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


/** Kolory klasycznego wyglądu (jak Mapy Google). */
object ClassicColors {
    val Light = GmPalette(
        sheet = Color.White, sheetText = Color(0xFF202124), sheetSub = Color(0xFF3C4043),
        eta = Cockpit.GoodGreen,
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


/** Klasyczny ekran nawigacji (jak Mapy Google): karta manewru, okrągłe przyciski, prędkość i dolny panel. */
@Composable
fun ClassicNavigationOverlay(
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
    onDismissAlt: () -> Unit = {},
    onPanelHeight: (Int) -> Unit = {},   // wysokość dolnego panelu: kamera ustawia pojazd i zoom jak w Cockpit
    onTopStack: (Int) -> Unit = {},      // wysokość górnego stosu (karta, pasy, ostrzeżenia)
    trafficHindrance: Boolean = false,
    extras: NavExtras = NavExtras()
) {
    val c = if (night) ClassicColors.Dark else ClassicColors.Light
    val (stopArmed, requestStop) = rememberStopConfirm(arrived, onStop)
    val next = progress?.nextInstruction
    val then = progress?.thenInstruction
    val limit = progress?.speedLimitKmh

    // Wysokość dolnego panelu: prędkość i limit stoją zawsze tuż nad nim (pionowo)
    var sheetPx by remember { mutableStateOf(0) }
    val density = LocalDensity.current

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
                .onSizeChanged { onTopStack(if (land) 0 else it.height) }
        ) {
            ClassicManeuverCard(next, then, progress, arrived, rerouting, land, rideMode, c)

            // Pasy ruchu przed manewrem
            if (lanes != null && !arrived) {
                Spacer(Modifier.height(8.dp))
                LaneRow(lanes, c.card)
            }

            // „Brak GPS” / „Brak sieci”
            if (!arrived && (extras.gpsStale || !extras.online)) {
                Spacer(Modifier.height(8.dp))
                NavStatusBanners(extras, Modifier.align(Alignment.CenterHorizontally))
            }

            if (!arrived && limit != null && speedKmh != null && speedKmh > limit + 20) {
                Spacer(Modifier.height(8.dp))
                Surface(shape = CockpitShape.Pill, color = Cockpit.AlertRed, shadowElevation = 6.dp) {
                    Text(
                        "Jedziesz zdecydowanie za szybko",
                        color = Color.White, fontWeight = FontWeight.Bold, fontSize = if (land) 17.sp else 20.sp,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = if (land) 8.dp else 10.dp)
                    )
                }
            }

            if (hazardText != null && !arrived && hazardKind != "curve") {
                Spacer(Modifier.height(8.dp))
                val accent = when (hazardKind) {
                    "camera", "section" -> Cockpit.AlertRed
                    "traffic", "roadhazard" -> Color(0xFFE8710A)
                    else -> Color(0xFFF9AB00)
                }
                val icon = when (hazardKind) {
                    "camera", "section" -> AppIcon.Camera
                    "traffic" -> AppIcon.Car
                    "roadhazard" -> AppIcon.Warning
                    else -> AppIcon.Warning
                }
                Surface(shape = CockpitShape.Pill, color = c.sheet, shadowElevation = 6.dp) {
                    Row(
                        modifier = Modifier.padding(start = 8.dp, end = 18.dp, top = 7.dp, bottom = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(if (land) 32.dp else 36.dp).clip(CircleShape).background(accent),
                            contentAlignment = Alignment.Center
                        ) { Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(if (land) 18.dp else 20.dp)) }
                        Spacer(Modifier.width(10.dp))
                        Text(
                            hazardText + if (hazardDistanceM > 5) " · ${formatDistanceShort(hazardDistanceM)}" else "",
                            color = c.sheetText, fontWeight = FontWeight.SemiBold, fontSize = if (land) 16.sp else 19.sp,
                            maxLines = 2, overflow = TextOverflow.Ellipsis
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
            val s = if (land) 54 else 62
            RecordButton(recording, recordedM, onRecord, c.button, size = s)
            GmRoundButton(c, s, onMute) {
                Icon(if (muted) AppIcon.VolumeOff else AppIcon.Volume, contentDescription = "Głos",
                    tint = c.buttonIcon, modifier = Modifier.size(30.dp))
            }
            NorthToggleButton(extras, s, c.button, c.buttonIcon)
            GmRoundButton(c, s, onFuel) {
                Icon(AppIcon.Fuel, contentDescription = "Stacje paliw",
                    tint = c.buttonIcon, modifier = Modifier.size(30.dp))
            }
        }

        // ---------- Prędkość i ograniczenie ----------
        val speedContent: @Composable () -> Unit = {
            if (altitudeM != null) {
                AltitudeChip(altitudeM, c.speedBg, c.speedText, c.outline, fontSizeSp = if (land) 15 else 17)
            }
            if (limit != null) {
                Surface(
                    shape = CircleShape, color = Color.White,
                    border = BorderStroke(if (land) 6.dp else 7.dp, Cockpit.AlertRed), shadowElevation = 4.dp,
                    modifier = Modifier.size(if (land) 66.dp else 78.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("$limit", color = Color.Black, fontSize = if (land) 26.sp else 32.sp,
                            fontWeight = FontWeight.Black, lineHeight = if (land) 26.sp else 32.sp)
                    }
                }
            }
            if (speedKmh != null) {
                val tooFast = limit != null && speedKmh > limit + 3
                Surface(
                    shape = CircleShape, color = c.speedBg,
                    border = BorderStroke(1.dp, c.outline), shadowElevation = 4.dp,
                    modifier = Modifier.size(if (land) 72.dp else 86.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("$speedKmh", style = TabularNums, fontFamily = NumberFont, fontSize = if (land) 32.sp else 40.sp,
                            fontWeight = FontWeight.Bold, lineHeight = if (land) 32.sp else 40.sp,
                            color = if (tooFast) Cockpit.AlertRed else c.speedText)
                        Text("km/h", fontSize = if (land) 12.sp else 13.sp, fontWeight = FontWeight.SemiBold,
                            color = if (tooFast) Cockpit.AlertRed else c.speedText)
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
            // Pionowo: nad dolnym panelem (jego wysokość jest mierzona, więc nic na siebie nie wchodzi)
            val sheetDp = with(density) { sheetPx.toDp() }
            Column(
                modifier = Modifier.align(Alignment.BottomStart)
                    .padding(start = 12.dp, bottom = if (sheetPx > 0) sheetDp + 14.dp else 190.dp),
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
            if (progress?.stopDistanceM != null && !arrived) {
                SkipStopChip(extras, c.button, c.sheetText, c.outline)
                Spacer(Modifier.height(10.dp))
            }
            if (!following) {
                Surface(onClick = onRecenter, shape = CockpitShape.Pill, color = c.button, shadowElevation = 6.dp) {
                    Row(
                        modifier = Modifier.padding(horizontal = 22.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(AppIcon.Locate, contentDescription = null,
                            tint = Color(0xFF1A73E8), modifier = Modifier.size(24.dp))
                        Spacer(Modifier.width(10.dp))
                        Text("Wyśrodkuj", color = c.sheetText, fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
                    }
                }
                Spacer(Modifier.height(10.dp))
            }

            Surface(
                shape = if (land) CockpitShape.Sheet else RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                color = c.sheet,
                shadowElevation = 16.dp,
                modifier = Modifier.fillMaxWidth().onSizeChanged { if (!land) sheetPx = it.height; onPanelHeight(if (land) 0 else it.height) }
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
                        GmOutlinedCircle(c, if (land) 52 else 60, requestStop) {
                            Icon(AppIcon.Close, contentDescription = if (stopArmed) "Potwierdź zakończenie nawigacji" else "Zakończ nawigację",
                                tint = if (stopArmed) Cockpit.AlertRed else c.sheetText, modifier = Modifier.size(30.dp))
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            when {
                                arrived -> Text("Dotarłeś do celu", color = c.sheetText,
                                    fontSize = if (land) 24.sp else 28.sp, fontWeight = FontWeight.Bold)
                                progress != null -> {
                                    NavFitText(formatDuration(extras.etaMs ?: progress.remainingTimeMs), if (trafficHindrance) TRAFFIC_RED else c.eta,
                                        maxSize = if (land) 34.sp else 42.sp, minSize = if (land) 24.sp else 30.sp,
                                        fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                                    NavFitText(
                                        "${formatDistanceShort(progress.remainingM)} • ${arrivalClock(extras.etaMs ?: progress.remainingTimeMs)}",
                                        c.sheetSub, maxSize = if (land) 19.sp else 22.sp, minSize = 15.sp,
                                        fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center
                                    )
                                }
                            }
                            if (delayNote != null) {
                                Text(delayNote, color = Color(0xFFE8710A), fontSize = 16.sp, fontWeight = FontWeight.SemiBold,
                                    textAlign = TextAlign.Center)
                            }
                            if (stopArmed) {
                                Text("Stuknij jeszcze raz, aby zakończyć", color = Cockpit.AlertRed, fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
                            }
                            if (simulate) {
                                Text("Tryb testowy", color = c.sheetSub, fontSize = 14.sp)
                            }
                            if (errorText != null) {
                                Text(errorText, color = Cockpit.AlertRed, fontSize = 15.sp,
                                    textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        GmOutlinedCircle(c, if (land) 52 else 60, onOverview) {
                            Icon(AppIcon.Route, contentDescription = "Cała trasa",
                                tint = c.sheetText, modifier = Modifier.size(30.dp))
                        }
                    }
                }
            }
        }
    }
}

/** Turkusowa karta manewru z zakładką „Potem”, jak w Mapach Google. */
@Composable
private fun ClassicManeuverCard(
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
            else CockpitShape.Sheet,
            color = c.card,
            shadowElevation = 8.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = if (land) 14.dp else 18.dp, vertical = if (land) 10.dp else 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val sign = when {
                    arrived -> Sign.FINISH
                    next != null -> next.sign
                    else -> Sign.CONTINUE
                }
                // Strzałka i pod nią odległość do skrętu (duża, czytelna z daleka)
                Column(horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.width(if (land) 84.dp else 108.dp)) {
                    ManeuverIcon(sign, if (land) 46 else 64, kind = if (arrived) 0 else rampKind(next?.text, sign))
                    if (progress != null && !arrived) {
                        NavFitText(
                            formatDistanceShort(progress.distanceToNextM), Color.White,
                            maxSize = if (land) 28.sp else if (rideMode) 40.sp else 36.sp,
                            minSize = if (land) 20.sp else 26.sp,
                            fontFamily = NumberFont, fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center, lineHeightFactor = 1.0f
                        )
                    }
                }
                Spacer(Modifier.width(if (land) 12.dp else 16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    when {
                        arrived -> Text("Jesteś u celu", color = Color.White, fontSize = if (land) 28.sp else 34.sp,
                            fontWeight = FontWeight.Bold)
                        progress == null -> Text("Szukam pozycji…", color = Color.White, fontSize = if (land) 20.sp else 24.sp)
                        else -> {
                            val (lead, street) = splitInstruction(next?.text ?: "Jedź dalej")
                            if (lead != null) {
                                Text(lead, color = c.cardSub, fontSize = if (land) 16.sp else 20.sp,
                                    fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            NavFitText(
                                street, Color.White,
                                maxSize = if (land) 28.sp else 36.sp,
                                minSize = if (land) 18.sp else 24.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 2
                            )
                        }
                    }
                    if (rerouting) {
                        Text("Wyznaczam nową trasę…", color = Color(0xFFFFD27A), fontSize = if (land) 15.sp else 17.sp,
                            fontWeight = FontWeight.SemiBold)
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
                    Text("Potem", color = Color.White, fontSize = if (land) 18.sp else 23.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.width(12.dp))
                    ManeuverIcon(then.sign, if (land) 28 else 36, kind = rampKind(then.text, then.sign))
                }
            }
        }
    }
}