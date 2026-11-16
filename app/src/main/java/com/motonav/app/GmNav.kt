package com.motonav.app

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.runtime.State
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.em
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
    // Panele zawsze grafitowe (jak wyświetlacz motocykla); w dzień trochę jaśniejsze (PanelHigh), w nocy Panel,
    // z cieniem na jasnej mapie. Kolory ze wspólnej skali powierzchni Cockpit.
    // Odczyt „na żywo” (get()), żeby zmiana wyglądu paneli w Ustawieniach działała od razu.
    // Ikony przycisków: jasne na grafitowych panelach, ciemne na jasnych.
    private val buttonIcon: Color get() = if (CockpitMode.light) Cockpit.Text else Color(0xFFE6E8EB)

    val Light: GmPalette get() = GmPalette(
        sheet = Cockpit.PanelHigh, sheetText = Cockpit.Text, sheetSub = Cockpit.TextDim,
        eta = if (CockpitMode.light) Cockpit.Accent else Cockpit.AccentSoft,
        button = Cockpit.PanelHigh, buttonIcon = buttonIcon, outline = Cockpit.Line,
        card = Cockpit.PanelHigh, cardTab = Cockpit.Panel, cardSub = Cockpit.TextDim,
        speedBg = Cockpit.PanelHigh, speedText = Cockpit.Text
    )
    val Dark: GmPalette get() = GmPalette(
        sheet = Cockpit.Panel, sheetText = Cockpit.Text, sheetSub = Cockpit.TextDim,
        eta = if (CockpitMode.light) Cockpit.Accent else Cockpit.AccentSoft,
        button = Cockpit.Panel, buttonIcon = buttonIcon, outline = Cockpit.Line,
        card = Cockpit.Panel, cardTab = Cockpit.Sunken, cardSub = Cockpit.TextDim,
        speedBg = Cockpit.Panel, speedText = Cockpit.Text
    )
}

/** Dzieli „Skręć w lewo na Molenstraat” na („Skręć w lewo”, „Molenstraat”). Bez nazwy ulicy: (null, tekst). */
fun splitInstruction(text: String): Pair<String?, String> {
    val p = parseInstruction(text)
    return if (p.road != null) p.lead to p.road else null to (p.lead ?: text)
}

/**
 * Tekst manewru podzielony jak w Mapach Google: polecenie (dla głosu), droga lub ulica, kierunek.
 * Format: „Skręć w prawo na N99 › Den Helder”. Starsze zapisane trasy (bez „›”) też działają.
 */
class InstructionParts(val lead: String?, val road: String?, val sub: String?) {
    /** Główna linia karty: droga lub ulica, a gdy jej nie ma, samo polecenie. */
    val headline: String get() = road ?: lead ?: ""
}

fun parseInstruction(text: String): InstructionParts {
    var rest = text
    var sub: String? = null
    val si = rest.indexOf(" › ")
    if (si >= 0) {
        sub = rest.substring(si + 3).trim().ifEmpty { null }
        rest = rest.substring(0, si)
    }
    val idx = rest.lastIndexOf(" na ")
    return if (idx > 0 && idx + 4 < rest.length) InstructionParts(rest.substring(0, idx), rest.substring(idx + 4), sub)
    else InstructionParts(rest, null, sub)
}

/**
 * Rodzaj ikony manewru: 1 = zjazd z autostrady, 0 = zwykły manewr (po początku tekstu polecenia).
 * Wjazd na autostradę ma zwykłą strzałkę skrętu (pokazuje, w którą stronę skręcasz na rampę), a nie ikonę włączania się do ruchu.
 */
fun rampKind(text: String?): Int {
    val lead = text?.let { parseInstruction(it).lead } ?: return 0
    return if (lead.startsWith("Zjedź zjazdem")) 1 else 0
}

/** Dzieli „350 m” na („350”, „m”). */
private fun splitDistance(text: String): Pair<String, String> {
    val i = text.lastIndexOf(' ')
    return if (i > 0) text.substring(0, i) to text.substring(i + 1) else text to ""
}

/** Ekran nawigacji MapZ Cockpit: HUD skrętu u góry, licznik z prędkością na dole. */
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
    onDismissAlt: () -> Unit = {},
    onPanelHeight: (Int) -> Unit = {},
    simSpeedKmh: Int = 60,
    onSimSpeed: (Int) -> Unit = {},
    stopLabel: String? = null
) {
    val c = if (night) GmColors.Dark else GmColors.Light
    val next = progress?.nextInstruction
    val then = progress?.thenInstruction
    val limit = progress?.speedLimitKmh
    // Ręcznie narysowana trasa, a Ty jesteś jeszcze daleko od jej początku: NavSession podaje odległość w komunikacie
    val approach = if (progress == null) errorText?.takeIf { it.startsWith("Dojedź do startu trasy") } else null

    // Przystanek pośredni (np. dodana stacja): licznik pokazuje czas i dystans DO NIEGO, a po wyjechaniu z niego
    // pozostałą część trasy do celu
    val stopDist = progress?.stopDistanceM
    val toStop = !arrived && stopDist != null
    val panelTimeMs = if (toStop) progress?.stopTimeMs ?: 0L else progress?.remainingTimeMs ?: 0L
    val panelDistM = if (toStop) stopDist ?: 0.0 else progress?.remainingM ?: 0.0
    val panelDistLabel = when {
        !toStop -> "DO CELU"
        stopLabel?.startsWith("⛽") == true -> "DO STACJI"
        else -> "DO PUNKTU"
    }

    // Światło krawędzi ekranu: przed skrętem po stronie skrętu, przy mocnym przekroczeniu prędkości na czerwono
    val edgeDist = progress?.distanceToNextM ?: 1e9
    val edgeTarget = if (arrived || next == null) 0f else {
        val f = (1.0 - edgeDist.coerceIn(0.0, 300.0) / 300.0).toFloat()
        f * f
    }
    val edgeTurn = animateFloatAsState(edgeTarget, spring(dampingRatio = 1f, stiffness = 40f), label = "edgeTurn")
    val speeding = !arrived && limit != null && speedKmh != null && speedKmh > limit + 20
    val edgeDangerBase = animateFloatAsState(if (speeding) 1f else 0f, tween(300), label = "edgeDanger")
    val edgePulse: State<Float>? = if (speeding) {
        rememberInfiniteTransition(label = "edgePulse").animateFloat(
            initialValue = 0.4f, targetValue = 0.75f,   // spokojny puls (wcześniej 0,45–1 co 0,45 s: za agresywny)
            animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "edgePulseValue"
        )
    } else null
    // Postęp trasy (przejechany dystans do całości) na górnej krawędzi dolnego panelu
    val tripTarget = progress?.let {
        val total = it.alongM + it.remainingM
        if (total > 0.0) (it.alongM / total).toFloat() else 0f
    } ?: 0f
    val tripAnim = animateFloatAsState(tripTarget.coerceIn(0f, 1f), spring(dampingRatio = 1f, stiffness = 30f), label = "trip")

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize()
            .cockpitEdgeLight(
                side = turnSide(next?.sign), accent = Cockpit.Accent, danger = Cockpit.Danger,
                turnPower = { edgeTurn.value },
                dangerPower = { edgeDangerBase.value * (edgePulse?.value ?: 1f) }
            )
            .enterMotion()
    ) {
        val land = maxWidth > maxHeight
        val sideW = maxWidth * 0.46f   // poziomo: lewa kolumna (większe napisy), reszta to mapa

        // ---------- Góra: HUD skrętu, ostrzeżenia, seria zakrętów ----------
        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .then(if (land) Modifier.width(sideW) else Modifier.fillMaxWidth()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CockpitTurnCard(next, then, progress, arrived, rerouting, land, rideMode, c, approach)

            if (lanes != null && !arrived) LaneRow(lanes, c.card)

            // Ostrzeżenie o prędkości: mała pigułka, dopiero po 3 s ciągłego przekroczenia, z płynnym wejściem i zanikiem.
            // Główny sygnał niesie i tak tachometr (liczba, łuk) oraz delikatny puls krawędzi ekranu.
            val overSpeed = !arrived && limit != null && speedKmh != null && speedKmh > limit + 20
            var speedWarnShown by remember { mutableStateOf(false) }
            LaunchedEffect(overSpeed) {
                if (overSpeed) { delay(3000); speedWarnShown = true } else speedWarnShown = false
            }
            AnimatedVisibility(
                visible = speedWarnShown,
                enter = fadeIn(tween(250)),
                exit = fadeOut(tween(500))
            ) {
                Surface(
                    shape = CockpitShape.Pill, color = Cockpit.AlertRed, shadowElevation = 3.dp
                ) {
                    Text(
                        "Za szybko",
                        color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = if (land) 14.sp else 15.sp,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = if (land) 4.dp else 5.dp)
                    )
                }
            }

            if (hazardText != null && !arrived && hazardKind != "curve") {
                val accent = when (hazardKind) {
                    "camera" -> Cockpit.Danger
                    "section" -> Color(0xFFB57BFF)
                    "traffic" -> Color(0xFFFF8A3D)
                    else -> Cockpit.Accent
                }
                // Tuż przed zagrożeniem (do 300 m) kropka pulsuje
                val hazardPulse: State<Float>? = if (hazardDistanceM in 5.0..300.0) {
                    rememberInfiniteTransition(label = "hazard").animateFloat(
                        initialValue = 0.25f, targetValue = 1f,
                        animationSpec = infiniteRepeatable(tween(600), RepeatMode.Reverse), label = "hazardPulse"
                    )
                } else null
                Surface(shape = CockpitShape.Pill, color = c.card, border = BorderStroke(1.5.dp, accent.copy(alpha = 0.7f)),
                    shadowElevation = 6.dp) {
                    Row(
                        modifier = Modifier.cockpitDepth(28.dp).padding(start = 12.dp, end = 18.dp,
                            top = if (land) 8.dp else 10.dp, bottom = if (land) 8.dp else 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(Modifier.size(18.dp).drawBehind {
                            val p = hazardPulse?.value ?: 0.5f
                            drawCircle(accent.copy(alpha = 0.35f * p), radius = size.minDimension / 2f)
                            drawCircle(accent, radius = size.minDimension * 0.3f)
                            drawCircle(Color.White.copy(alpha = 0.55f), radius = size.minDimension * 0.1f,
                                center = Offset(size.width * 0.44f, size.height * 0.42f))
                        })
                        Spacer(Modifier.width(8.dp))
                        Text(
                            hazardText + if (hazardDistanceM > 5) " · ${formatDistanceShort(hazardDistanceM)}" else "",
                            color = c.sheetText, fontWeight = FontWeight.SemiBold, fontSize = if (land) 16.sp else 19.sp,
                            maxLines = 2, overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            if (curveSeries != null && !arrived && curveSeries.distanceM <= 500.0) {
                CurveStrip(curveSeries, speedKmh, Modifier.fillMaxWidth())
            }
        }

        // ---------- Prawa strona: przyciski ----------
        Column(
            modifier = Modifier
                .align(if (land) Alignment.TopEnd else Alignment.CenterEnd)
                .then(if (land) Modifier.statusBarsPadding() else Modifier)
                .padding(end = 12.dp, top = if (land) 8.dp else 0.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.End
        ) {
            val s = 60   // większe pola dotyku: obsługa w grubych rękawicach
            RecordButton(recording, recordedM, onRecord, c.button, size = s)
            GmRoundButton(c, s, onMute) {
                Icon(if (muted) AppIcon.VolumeOff else AppIcon.Volume, contentDescription = "Głos",
                    tint = c.buttonIcon, modifier = Modifier.size(26.dp))
            }
            GmRoundButton(c, s, onFuel) {
                Icon(AppIcon.Fuel, contentDescription = "Stacje paliw",
                    tint = c.buttonIcon, modifier = Modifier.size(26.dp))
            }
            if (!land) {
                // Pionowo: „Cała trasa” tutaj, dzięki temu dolny licznik jest niższy i widać więcej mapy
                GmRoundButton(c, s, onOverview) {
                    Icon(AppIcon.Route, contentDescription = "Cała trasa",
                        tint = c.buttonIcon, modifier = Modifier.size(26.dp))
                }
            }
        }

        // ---------- Dół: „Wyśrodkuj”, szybsza trasa i licznik ----------
        Column(
            modifier = Modifier
                .align(if (land) Alignment.BottomStart else Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(12.dp)
                .then(if (land) Modifier.width(sideW) else Modifier.fillMaxWidth()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (altSavingMin != null && !arrived) {
                AltRouteCard(altSavingMin, c.sheet, c.sheetText, onAcceptAlt, onDismissAlt)
            }
            // Tryb testowy: suwak prędkości jazdy (w zwykłej nawigacji go nie ma)
            if (simulate && !arrived) {
                SimSpeedSlider(simSpeedKmh, onSimSpeed, c, land)
            }
            if (!following) {
                val recenterSource = remember { MutableInteractionSource() }
                Surface(onClick = onRecenter, shape = CockpitShape.Pill, color = c.button,
                    border = BorderStroke(1.dp, c.outline), shadowElevation = 6.dp,
                    interactionSource = recenterSource, modifier = Modifier.pressScale(recenterSource, 0.94f)) {
                    Row(
                        modifier = Modifier.cockpitDepth(28.dp).padding(horizontal = 24.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(AppIcon.Locate, contentDescription = null, tint = Cockpit.Accent, modifier = Modifier.size(24.dp))
                        Spacer(Modifier.width(10.dp))
                        Text("Wyśrodkuj", color = c.sheetText, fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
                    }
                }
            }

            // Wysokość licznika (razem z wystającą tarczą): kamera ustawia znacznik pojazdu zawsze nad nim
            Box(modifier = Modifier.fillMaxWidth().onSizeChanged { onPanelHeight(if (land) 0 else it.height) }) {
                Surface(
                    shape = CockpitShape.Sheet,
                    color = c.sheet,
                    border = BorderStroke(1.dp, c.outline),
                    // Pionowo: u góry zostawiamy miejsce na tarczę, która wystaje ponad panel
                    modifier = Modifier.padding(top = if (land) 0.dp else DialOverhang)
                        .cockpitShadow(14.dp, CockpitShape.Sheet).fillMaxWidth()
                ) {
                    if (land) {
                        LandscapeCockpit(progress, arrived, speedKmh, limit, altitudeM, c, onStop, onOverview,
                            panelTimeMs = panelTimeMs, panelDistM = panelDistM, panelDistLabel = panelDistLabel) { tripAnim.value }
                    } else Column(
                        modifier = Modifier.cockpitDepth(28.dp).cockpitTripLine { tripAnim.value }
                            .padding(start = 12.dp, end = 14.dp, top = 12.dp, bottom = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        // Trzy strefy: przyjazd · miejsce na tarczę (rysowana wyżej) · do celu
                        Row(
                            modifier = Modifier.fillMaxWidth().heightIn(min = DialSize - DialOverhang + 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Przyjazd
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Przyjazd", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = c.sheetSub)
                                if (progress != null && !arrived) {
                                    NavFitText(arrivalClock(panelTimeMs), c.sheetText, 32.sp, 22.sp,
                                        fontFamily = NumberFont, fontWeight = FontWeight.SemiBold, lineHeightFactor = 1.0f)
                                    NavFitText(formatDuration(panelTimeMs), c.eta, 17.sp, 13.sp,
                                        fontWeight = FontWeight.SemiBold)
                                } else {
                                    Text("—", fontFamily = NumberFont, fontSize = 34.sp, color = c.sheetText)
                                }
                                if (simulate) {
                                    Text("TEST", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.4.sp, color = c.sheetSub)
                                }
                            }
                            Spacer(Modifier.width(DialSize))
                            // Do celu
                            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                                Text(panelDistLabel.lowercase().replaceFirstChar { it.uppercase() }, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = c.sheetSub)
                                if (progress != null && !arrived) {
                                    val (num, unit) = splitDistance(formatDistanceShort(panelDistM))
                                    NavFitText(numberWithUnit(num, unit, c.sheetSub), c.sheetText, 32.sp, 20.sp,
                                        fontFamily = NumberFont, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.End,
                                        lineHeightFactor = 1.0f)
                                } else {
                                    Text(if (arrived) "u celu" else "—", fontFamily = NumberFont, fontSize = 28.sp, color = c.sheetText)
                                }
                                if (altitudeM != null) {
                                    Text("▲ ${Math.round(altitudeM)} m", fontSize = 15.sp, fontWeight = FontWeight.Medium, color = c.sheetSub)
                                }
                            }
                        }
                        // Komunikaty pod rzędem (u góry zasłaniałaby je tarcza)
                        if (delayNote != null) {
                            Text(delayNote, color = Cockpit.Accent, fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center, maxLines = 1,
                                overflow = TextOverflow.Ellipsis)
                        }
                        if (errorText != null && approach == null) {
                            Text(errorText, color = Cockpit.Danger, fontSize = 14.sp, textAlign = TextAlign.Center,
                                maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.fillMaxWidth())
                        }
                    }
                }
                if (!land) {
                    // Tarcza wystaje ponad panel
                    SpeedDial(speedKmh, limit, c, Modifier.align(Alignment.TopCenter))
                    // Zakończ nawigację: okrągły przycisk w pasie nad panelem (z tłem, bo leży nad mapą)
                    val stopSource = remember { MutableInteractionSource() }
                    Surface(onClick = onStop, shape = CircleShape, color = c.sheet,
                        border = BorderStroke(1.5.dp, Cockpit.Danger.copy(alpha = 0.6f)),
                        shadowElevation = 6.dp,
                        interactionSource = stopSource,
                        modifier = Modifier.align(Alignment.TopStart).padding(start = 4.dp).size(48.dp).pressScale(stopSource)) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(AppIcon.Close, contentDescription = "Zakończ nawigację", tint = Cockpit.SoftRed,
                                modifier = Modifier.size(24.dp))
                        }
                    }
                }
            }
        }
    }
}

private val DialSize = 140.dp
private val DialOverhang = 44.dp

/** Tarcza prędkości: okrągły zegar wystający ponad dolny panel. Prędkość pośrodku, pod nią znak ograniczenia. */
@Composable
private fun SpeedDial(speedKmh: Int?, limit: Int?, c: GmPalette, modifier: Modifier = Modifier) {
    val over = limit != null && speedKmh != null && speedKmh > limit + 3
    Surface(
        shape = CircleShape,
        color = c.sheet,
        border = BorderStroke(1.dp, c.outline),
        modifier = modifier.cockpitShadow(14.dp, CircleShape).size(DialSize)
    ) {
        // Tarcza ma stały rozmiar w dp, więc jej wnętrze nie skaluje się z czcionką systemową (inaczej liczba wchodziłaby na łuk)
        val dens = LocalDensity.current
        CompositionLocalProvider(LocalDensity provides Density(dens.density, fontScale = 1f)) {
            Box(contentAlignment = Alignment.Center) {
                CockpitSpeedGauge(speedKmh, limit, Modifier.fillMaxSize(), strokeDp = 12f, centerFrac = 0.5f)
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(top = 6.dp)) {
                    // Liczba dopasowuje się do wnętrza łuku (ok. 92 dp), nie do całej tarczy
                    Box(modifier = Modifier.width(92.dp), contentAlignment = Alignment.Center) {
                        NavFitText(
                            speedKmh?.toString() ?: "—", if (over) Cockpit.Danger else c.sheetText, 60.sp, 40.sp,
                            fontFamily = NumberFont, fontWeight = FontWeight.Bold, lineHeightFactor = 1.0f
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                    // Ograniczenie jako prawdziwy znak drogowy: rozpoznawalny bez czytania
                    if (limit != null) SpeedLimitSign(limit, 34)
                    else Text("km/h", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = c.sheetSub)
                }
            }
        }
    }
}

/**
 * Poziomo: licznik obok siebie — duży prędkościomierz po lewej, po prawej przyjazd i dystans,
 * a pod nimi przyciski „Zakończ” i „Cała trasa”.
 */
@Composable
private fun LandscapeCockpit(
    progress: NavProgress?,
    arrived: Boolean,
    speedKmh: Int?,
    limit: Int?,
    altitudeM: Double?,
    c: GmPalette,
    onStop: () -> Unit,
    onOverview: () -> Unit,
    panelTimeMs: Long = 0L,
    panelDistM: Double = 0.0,
    panelDistLabel: String = "DO CELU",
    tripFraction: () -> Float = { 0f }
) {
    Row(
        modifier = Modifier.cockpitDepth(28.dp).cockpitTripLine(fraction = tripFraction)
            .padding(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Prędkościomierz
        Box(modifier = Modifier.size(width = 112.dp, height = 96.dp), contentAlignment = Alignment.Center) {
            CockpitSpeedGauge(speedKmh, limit, Modifier.fillMaxSize())
            val over = limit != null && speedKmh != null && speedKmh > limit + 3
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(top = 10.dp)) {
                NavFitText(speedKmh?.toString() ?: "—", if (over) Cockpit.Danger else c.sheetText, 42.sp, 32.sp,
                    fontFamily = NumberFont, fontWeight = FontWeight.Bold, lineHeightFactor = 1.0f)
                Spacer(Modifier.height(2.dp))
                if (limit != null) SpeedLimitSign(limit, 26)
                else Text("km/h", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = c.sheetSub)
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Row {
                // Przyjazd
                Column(modifier = Modifier.weight(1f)) {
                    Text("Przyjazd", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = c.sheetSub)
                    if (progress != null && !arrived) {
                        NavFitText(arrivalClock(panelTimeMs), c.sheetText, 32.sp, 22.sp,
                            fontFamily = NumberFont, fontWeight = FontWeight.SemiBold)
                    } else {
                        Text(if (arrived) "u celu" else "—", fontFamily = NumberFont, fontSize = 28.sp, color = c.sheetText)
                    }
                }
                Spacer(Modifier.width(6.dp))
                // Do celu
                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                    Text(panelDistLabel.lowercase().replaceFirstChar { it.uppercase() }, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = c.sheetSub)
                    if (progress != null && !arrived) {
                        val (num, unit) = splitDistance(formatDistanceShort(panelDistM))
                        NavFitText(numberWithUnit(num, unit, c.sheetSub), c.sheetText, 32.sp, 20.sp,
                            fontFamily = NumberFont, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.End)
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (progress != null && !arrived) {
                    Text(formatDuration(panelTimeMs), fontSize = 16.sp, fontWeight = FontWeight.SemiBold,
                        color = c.eta, maxLines = 1)
                }
                Spacer(Modifier.weight(1f))
                if (altitudeM != null) {
                    Text("▲ ${Math.round(altitudeM)} m", fontSize = 15.sp, fontWeight = FontWeight.Medium, color = c.sheetSub)
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(onClick = onStop, shape = CockpitShape.Pill, color = Color.Transparent,
                    border = BorderStroke(1.5.dp, Cockpit.Danger.copy(alpha = 0.6f)),
                    modifier = Modifier.weight(1f).height(48.dp)) {
                    Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                        Icon(AppIcon.Close, contentDescription = "Zakończ nawigację", tint = Cockpit.SoftRed,
                            modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Zakończ", color = Cockpit.SoftRed, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, maxLines = 1)
                    }
                }
                Surface(onClick = onOverview, shape = CockpitShape.Pill, color = Color.Transparent,
                    border = BorderStroke(1.5.dp, c.outline),
                    modifier = Modifier.weight(1f).height(48.dp)) {
                    Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                        Icon(AppIcon.Route, contentDescription = "Cała trasa", tint = c.sheetText, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Trasa", color = c.sheetText, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, maxLines = 1)
                    }
                }
            }
        }
    }
}

/**
 * Prędkościomierz na łuku (jak obrotomierz): łuk wypełnia się z prędkością, biała kreska to ograniczenie,
 * a część powyżej ograniczenia jest czerwona.
 */
@Composable
private fun SpeedGauge(speedKmh: Int?, limit: Int?, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = 10.dp.toPx()
        val r = minOf(size.width / 2f, size.height * 0.62f) - stroke
        val cx = size.width / 2f
        val cy = size.height * 0.58f
        val topLeft = Offset(cx - r, cy - r)
        val arcSize = Size(r * 2, r * 2)
        val scale = if ((speedKmh ?: 0) > 150) 220.0 else 160.0
        fun sweepFor(v: Double) = (240.0 * (v / scale).coerceIn(0.0, 1.0)).toFloat()
        drawArc(Cockpit.Inset, 150f, 240f, false, topLeft, arcSize, style = Stroke(stroke, cap = StrokeCap.Round))
        if (speedKmh != null && speedKmh > 0) {
            val v = speedKmh.toDouble()
            if (limit != null && v > limit) {
                val limSweep = sweepFor(limit.toDouble())
                drawArc(Cockpit.Accent, 150f, limSweep, false, topLeft, arcSize, style = Stroke(stroke, cap = StrokeCap.Round))
                drawArc(Cockpit.Danger, 150f + limSweep, sweepFor(v) - limSweep, false, topLeft, arcSize,
                    style = Stroke(stroke, cap = StrokeCap.Round))
            } else {
                drawArc(Cockpit.Accent, 150f, sweepFor(v), false, topLeft, arcSize, style = Stroke(stroke, cap = StrokeCap.Round))
            }
        }
        if (limit != null) {
            val ang = Math.toRadians(150.0 + sweepFor(limit.toDouble()))
            val inner = r - stroke * 1.4f
            val outer = r + stroke * 0.8f
            drawLine(
                Color.White,
                Offset(cx + (inner * Math.cos(ang)).toFloat(), cy + (inner * Math.sin(ang)).toFloat()),
                Offset(cx + (outer * Math.cos(ang)).toFloat(), cy + (outer * Math.sin(ang)).toFloat()),
                strokeWidth = 3.dp.toPx(), cap = StrokeCap.Round
            )
        }
    }
}

/** HUD skrętu: strzałka w pierścieniu, który zamyka się w miarę zbliżania do skrętu. */
@Composable
private fun CockpitTurnCard(
    next: Instruction?,
    then: Instruction?,
    progress: NavProgress?,
    arrived: Boolean,
    rerouting: Boolean,
    land: Boolean,
    rideMode: Boolean,
    c: GmPalette,
    approach: String? = null
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = c.card,
        border = BorderStroke(1.dp, c.outline),
        modifier = Modifier.cockpitShadow(10.dp, RoundedCornerShape(24.dp)).fillMaxWidth()
    ) {
        // Poświata od strony skrętu: rośnie w miarę zbliżania się do manewru (czytana tylko przy rysowaniu)
        val glowDist = progress?.distanceToNextM ?: 0.0
        val glowFrac = if (arrived) 1f else (1.0 - glowDist.coerceAtMost(600.0) / 600.0).toFloat()
        val glowPower = animateFloatAsState(
            targetValue = if (arrived || next == null) 0f else glowFrac * glowFrac,
            animationSpec = spring(dampingRatio = 1f, stiffness = 40f), label = "turnGlow"
        )
        Row(
            modifier = Modifier
                .cockpitAurora(side = turnSide(next?.sign), accent = Cockpit.Accent, power = { glowPower.value })
                .cockpitDepth(24.dp)
                .padding(if (land) 10.dp else 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val ring = if (land) 68.dp else 84.dp
            val dist = progress?.distanceToNextM ?: 0.0
            val frac = if (arrived) 1f else if (approach != null) 0f else (1.0 - dist.coerceAtMost(600.0) / 600.0).toFloat()
            Box(modifier = Modifier.size(ring), contentAlignment = Alignment.Center) {
                CockpitTurnRing(
                    frac = frac,
                    urgent = !arrived && next != null && dist < 150.0,
                    stroke = if (land) 6.dp else 8.dp,
                    modifier = Modifier.fillMaxSize()
                )
                val sign = when {
                    arrived -> Sign.FINISH
                    approach != null -> Sign.VIA_REACHED   // pinezka: jedziesz na początek trasy
                    next != null -> next.sign
                    else -> Sign.CONTINUE
                }
                // Własna ikona manewru w stylu Cockpit (limonkowa trasa + drogi skrzyżowania w tle);
                // zjazd i wjazd na autostradę mają osobną ikonę (główna droga prosto, trasa odchodzi lub dołącza)
                // Płynne przejście między ikonami kolejnych manewrów (zamiast skoku)
                val iconKind = if (arrived || approach != null) 0 else rampKind(next?.text)
                Crossfade(targetState = sign to iconKind, animationSpec = tween(250), label = "maneuverIcon") { (s, k) ->
                    CockpitManeuverIcon(s, if (land) 46 else 58, kind = k)
                }
            }
            Spacer(Modifier.width(if (land) 12.dp else 16.dp))
            Column(modifier = Modifier.weight(1f)) {
                when {
                    arrived -> Text("Jesteś u celu", color = c.sheetText, fontSize = if (land) 28.sp else 34.sp,
                        fontWeight = FontWeight.Bold)
                    approach != null -> {
                        // Dojazd do startu ręcznie narysowanej trasy: duża odległość, pod nią krótkie wyjaśnienie
                        val distText = approach.substringAfter(": ", "")
                        if (distText.isNotBlank()) {
                            val (num, unit) = splitDistance(distText)
                            NavFitText(
                                numberWithUnit(num, unit, c.sheetSub), c.sheetText,
                                maxSize = if (land) 48.sp else if (rideMode) 68.sp else 62.sp,
                                minSize = if (land) 34.sp else 44.sp,
                                fontFamily = NumberFont, fontWeight = FontWeight.Bold, lineHeightFactor = 1.0f
                            )
                        }
                        NavFitText(
                            "Dojedź do startu trasy", c.sheetText,
                            maxSize = if (land) 26.sp else 30.sp, minSize = if (land) 17.sp else 20.sp,
                            fontWeight = FontWeight.Bold, maxLines = if (land) 1 else 2
                        )
                        Text("Nawigacja ruszy na początku trasy", color = c.sheetSub, fontSize = if (land) 15.sp else 18.sp,
                            fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    progress == null -> Text("Szukam pozycji…", color = c.sheetText, fontSize = if (land) 20.sp else 24.sp)
                    else -> {
                        // Odległość do skrętu: największa liczba na ekranie
                        // Licznik odlicza płynnie między odczytami GPS; skok w górę (nowy manewr) pokazuje od razu
                        val shownDist = remember { Animatable(dist.toFloat()) }
                        LaunchedEffect(dist) {
                            if (dist > shownDist.value) shownDist.snapTo(dist.toFloat())
                            else shownDist.animateTo(dist.toFloat(), tween(900, easing = LinearEasing))
                        }
                        val (num, unit) = splitDistance(formatDistanceShort(shownDist.value.toDouble()))
                        NavFitText(
                            numberWithUnit(num, unit, c.sheetSub), c.sheetText,
                            maxSize = if (land) 48.sp else if (rideMode) 68.sp else 62.sp,
                            minSize = if (land) 34.sp else 44.sp,
                            fontFamily = NumberFont, fontWeight = FontWeight.Bold, lineHeightFactor = 1.0f
                        )
                        // Jak w Mapach Google: duża nazwa drogi lub ulicy, pod nią kierunek; strzałka mówi, w którą stronę
                        val parts = parseInstruction(next?.text ?: "Jedź dalej")
                        val roundExit = if (next?.sign == Sign.ROUNDABOUT && parts.road != null)
                            Regex("(\\d+)\\.").find(parts.lead ?: "")?.groupValues?.get(1) else null
                        val subLine = when {
                            roundExit != null -> "$roundExit. zjazd z ronda" + (parts.sub?.let { " · $it" } ?: "")
                            parts.sub != null -> "w kierunku ${parts.sub}"
                            else -> null
                        }
                        // Zjazd z autostrady: dokładamy numer zjazdu, gdy już go znamy
                        val exitNo = next?.exitNo
                        val headline = when {
                            exitNo != null && parts.lead?.startsWith("Zjedź zjazdem") == true ->
                                if (parts.road != null) "Zjazd $exitNo · ${parts.road}" else "Zjazd $exitNo"
                            // Wjazd na autostradę: „Wjedź na autostradę A7”
                            parts.lead?.startsWith(RouteApi.ENTRY_LEAD) == true ->
                                RouteApi.ENTRY_LEAD + (parts.road?.let { " $it" } ?: "")
                            else -> parts.headline
                        }
                        Crossfade(targetState = headline, animationSpec = tween(220), label = "headline") { h ->
                            NavFitText(
                                h, c.sheetText,
                                maxSize = if (land) 26.sp else 30.sp,
                                minSize = if (land) 17.sp else 20.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = if (land) 1 else 2
                            )
                        }
                        if (subLine != null) {
                            Text(subLine, color = c.sheetSub, fontSize = if (land) 15.sp else 18.sp,
                                fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        // Następny manewr („Potem…”) pokazuje już latarnia na mapie, więc nie powtarzamy go w karcie
                    }
                }
                if (rerouting) {
                    Text("Wyznaczam nową trasę…", color = Cockpit.Accent, fontSize = if (land) 15.sp else 17.sp,
                        fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

/** Znak ograniczenia prędkości (biały krąg z czerwoną obwódką), taki jak przy drodze. Zawsze biały, także w ciemnym motywie. */
@Composable
private fun SpeedLimitSign(limit: Int, size: Int) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(Color.White)
            .border(BorderStroke((size * 0.13f).dp, Color(0xFFD32F2F)), CircleShape)
            .semantics { contentDescription = "Ograniczenie prędkości $limit" }
    ) {
        Text(
            limit.toString(), color = Color(0xFF111418), fontFamily = NumberFont, fontWeight = FontWeight.Bold,
            fontSize = (size * (if (limit >= 100) 0.36f else 0.46f)).sp, maxLines = 1, softWrap = false
        )
    }
}

@Composable
internal fun GmRoundButton(c: GmPalette, size: Int, onClick: () -> Unit, content: @Composable () -> Unit) {
    val source = remember { MutableInteractionSource() }
    Surface(onClick = onClick, shape = CircleShape, color = c.button,
        interactionSource = source,
        modifier = Modifier.cockpitShadow(8.dp, CircleShape).size(size.dp).pressScale(source)) {
        // Głębia: jasna krawędź od góry, ciemna od dołu (jak światło padające z góry)
        Box(contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize().cockpitDepth((size / 2f).dp)) { content() }
    }
}

@Composable
internal fun GmOutlinedCircle(c: GmPalette, size: Int, onClick: () -> Unit, content: @Composable () -> Unit) {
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
fun RecordButton(
    recording: Boolean,
    distanceM: Double,
    onClick: () -> Unit,
    buttonColor: Color = Color.White,
    size: Int = 52
) {
    if (!recording) {
        Surface(onClick = onClick, shape = CircleShape, color = buttonColor,
            modifier = Modifier.cockpitShadow(8.dp, CircleShape).size(size.dp).semantics { contentDescription = "Nagraj przejazd" }) {
            Box(contentAlignment = Alignment.Center) {
                Box(Modifier.size((size * 0.38f).dp).clip(CircleShape).background(Cockpit.AlertRed))
            }
        }
    } else {
        val pulse = rememberInfiniteTransition(label = "rec")
        val a = pulse.animateFloat(
            initialValue = 1f, targetValue = 0.25f,
            animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse), label = "recAlpha"
        )
        Surface(onClick = onClick, shape = CockpitShape.Pill, color = Cockpit.AlertRed, shadowElevation = 8.dp,
            modifier = Modifier.semantics(mergeDescendants = true) { contentDescription = "Zatrzymaj nagrywanie przejazdu" }) {
            Row(
                modifier = Modifier.padding(start = 14.dp, end = 16.dp, top = 12.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(10.dp).graphicsLayer { alpha = a.value }.clip(CircleShape).background(Color.White))
                Spacer(Modifier.width(6.dp))
                Text("REC ${formatDistanceShort(distanceM)}", color = Color.White,
                    fontWeight = FontWeight.Bold, fontSize = if (size >= 56) 17.sp else 15.sp)
                Spacer(Modifier.width(10.dp))
                Box(Modifier.size(14.dp).clip(RoundedCornerShape(2.dp)).background(Color.White))
            }
        }
    }
}


/** Wskaźnik wysokości nad poziomem morza (np. „▲ 12 m”). */
@Composable
fun AltitudeChip(altitudeM: Double, bg: Color, fg: Color, outline: Color, fontSizeSp: Int = 14) {
    Surface(shape = CockpitShape.Pill, color = bg, border = BorderStroke(1.dp, outline), shadowElevation = 4.dp) {
        Text(
            "▲ ${Math.round(altitudeM)} m",
            color = fg, fontSize = fontSizeSp.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = (fontSizeSp * 0.72f).dp, vertical = (fontSizeSp * 0.36f).dp)
        )
    }
}

/** Tryb testowy: suwak prędkości symulowanej jazdy (10–200 km/h, co 5). Duży uchwyt pod grube rękawice. */
@Composable
private fun SimSpeedSlider(kmh: Int, onChange: (Int) -> Unit, c: GmPalette, land: Boolean) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = c.sheet,
        border = BorderStroke(1.dp, c.outline),
        shadowElevation = 8.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.cockpitDepth(22.dp).padding(start = 16.dp, end = 14.dp, top = if (land) 2.dp else 4.dp,
                bottom = if (land) 2.dp else 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("TEST", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.4.sp, color = c.sheetSub)
            Slider(
                value = kmh.toFloat(),
                onValueChange = { onChange(((it / 5f).toInt() * 5).coerceIn(10, 200)) },
                valueRange = 10f..200f,
                colors = SliderDefaults.colors(
                    thumbColor = Cockpit.Accent,
                    activeTrackColor = Cockpit.Accent,
                    inactiveTrackColor = Cockpit.Inset
                ),
                modifier = Modifier.weight(1f).padding(horizontal = 8.dp)
            )
            Text("$kmh km/h", fontFamily = NumberFont, fontSize = 20.sp, fontWeight = FontWeight.Bold,
                color = c.sheetText, modifier = Modifier.width(92.dp), textAlign = TextAlign.End, maxLines = 1)
        }
    }
}