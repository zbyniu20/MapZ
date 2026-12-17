package com.MapZ.app

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.Canvas
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.windowInsetsPadding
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
import androidx.compose.ui.text.TextStyle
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

/** Kolor liczby prędkości: zielona w limicie, żółta do 10 km/h ponad, czerwona powyżej ([SpeedZones]); bez limitu [base]. */
fun speedColor(base: Color, speedKmh: Int?, limitKmh: Int?): Color = when (SpeedZones.zone(speedKmh, limitKmh)) {
    SpeedZone.OK -> Cockpit.SpeedOk
    SpeedZone.WARN -> Cockpit.SpeedWarn
    SpeedZone.OVER -> Cockpit.Danger
    SpeedZone.NONE -> base
}

/** Delikatny cień liczby prędkości po przekroczeniu limitu: czerwień trzyma kontrast także na jasnej mapie w słońcu. */
private val OverSpeedShadow = androidx.compose.ui.graphics.Shadow(
    color = Color.Black.copy(alpha = 0.35f), offset = Offset(0f, 2f), blurRadius = 4f)

object GmColors {
    // Panele zależą od wyglądu z Ustawień: ciemny używa Panel (grafit jak wyświetlacz motocykla), jasny PanelHigh
    // (jasny panel, z cieniem na mapie). Kolory ze wspólnej skali powierzchni Cockpit.
    // Palety są getterami (nie jednorazowymi wartościami): kolory Cockpit zależą od wyglądu paneli z Ustawień,
    // więc zmiana motywu musi działać od razu, bez restartu aplikacji.
    // Szkło: karta manewru to Card, dolny panel i przyciski to Pill (półprzezroczyste), prędkość bez tła (tylko cień tekstu).
    // speedBg ma alfę 0, ale kolor ekranu: ContrastTest liczy kontrast z samego RGB.
    private val Glass: GmPalette get() = GmPalette(
        // Bez okienek podpisy leżą wprost na mapie: mocniejszy kolor niż przygaszony TextDim (czytelność)
        sheet = GlassTokens.panel, sheetText = Cockpit.Text,
        sheetSub = if (glassFrameless) Cockpit.Text.copy(alpha = 0.88f) else Cockpit.TextDim,
        eta = Cockpit.EtaText,
        button = GlassTokens.pill, buttonIcon = GlassTokens.iconDefault, outline = GlassTokens.baseBorder,
        card = GlassTokens.card, cardTab = Cockpit.Panel,
        cardSub = if (glassFrameless) Cockpit.Text.copy(alpha = 0.88f) else Cockpit.TextDim,
        speedBg = Cockpit.Ground.copy(alpha = 0f), speedText = Cockpit.Text
    )
    val Light: GmPalette get() = if (CockpitMode.glass) Glass else GmPalette(
        sheet = Cockpit.PanelHigh, sheetText = Cockpit.Text, sheetSub = Cockpit.TextDim,
        eta = Cockpit.EtaText,
        button = Cockpit.PanelHigh, buttonIcon = Cockpit.Text, outline = Cockpit.Line,
        card = Cockpit.PanelHigh, cardTab = Cockpit.Panel, cardSub = Cockpit.TextDim,
        speedBg = Cockpit.PanelHigh, speedText = Cockpit.Text
    )
    val Dark: GmPalette get() = if (CockpitMode.glass) Glass else GmPalette(
        sheet = Cockpit.Panel, sheetText = Cockpit.Text, sheetSub = Cockpit.TextDim,
        eta = Cockpit.EtaText,
        button = Cockpit.Panel, buttonIcon = Cockpit.Text, outline = Cockpit.Line,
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
fun rampKind(text: String?, sign: Int = Int.MIN_VALUE): Int {
    val lead = text?.let { parseInstruction(it).lead } ?: return 0
    // Rondo: numer zjazdu wybiera kształt ikony (w kind, od ROUND_KIND)
    if (sign == Sign.ROUNDABOUT) {
        val dir = Roundabout.directionFromLead(lead)
        if (dir != 0) return CockpitManeuverIcons.ROUND_DIR_KIND + dir   // sam kierunek z geometrii, bez numeru w ikonie
        val n = Regex("(\\d+)\\.").find(lead)?.groupValues?.get(1)?.toIntOrNull()
        return if (n != null) CockpitManeuverIcons.ROUND_KIND + n else 0
    }
    return if (lead.startsWith("Zjedź zjazdem")) 1 else 0
}

/** Dzieli „350 m” na („350”, „m”). */
private fun splitDistance(text: String): Pair<String, String> {
    val i = text.lastIndexOf(' ')
    return if (i > 0) text.substring(0, i) to text.substring(i + 1) else text to ""
}

/** Ostrzeżenia na ekranie nawigacji: baner przekroczenia prędkości i pastylka zagrożenia (fotoradar, korek...). */
@Composable
private fun WarningBanners(
    limit: Int?,
    speedKmh: Int?,
    arrived: Boolean,
    hazardText: String?,
    hazardKind: String?,
    hazardDistanceM: Double,
    land: Boolean,
    c: GmPalette
) {
    if (!arrived && limit != null && speedKmh != null && speedKmh > limit + 20) {
        val warn = rememberInfiniteTransition(label = "overspeed").animateFloat(
            initialValue = 0.15f, targetValue = 0.6f,
            animationSpec = infiniteRepeatable(tween(450), RepeatMode.Reverse), label = "overspeedGlow"
        )
        val frameless = glassFrameless
        GlassTextShadowScope(frameless) {
        Surface(
            shape = CockpitShape.Pill, color = if (frameless) Color.Transparent else Cockpit.Danger,
            shadowElevation = if (frameless) 0.dp else 6.dp,
            // Czerwona poświata wokół pigułki pulsuje (rysowana poza granicami, czytana tylko przy rysowaniu).
            // Odstęp w pionie rezerwuje na nią miejsce: inaczej przykrywała ostrzeżenie pod spodem (np. „Słońce w oczy”)
            modifier = Modifier.padding(vertical = 6.dp).drawBehind {
                if (frameless) {
                    // Bez okienka: miękki pas zaciemnienia (jasny w jasnym motywie) pod napisem, pulsuje czerwoną krawędzią
                    val base = if (CockpitMode.light) Color.White else Color.Black
                    val padX = 28.dp.toPx(); val padY = 10.dp.toPx()
                    val tl = Offset(-padX, -padY); val sz = Size(size.width + 2 * padX, size.height + 2 * padY)
                    drawRoundRect(
                        androidx.compose.ui.graphics.Brush.verticalGradient(
                            0f to Color.Transparent, 0.3f to base.copy(alpha = 0.72f), 0.7f to base.copy(alpha = 0.72f), 1f to Color.Transparent,
                            startY = tl.y, endY = tl.y + sz.height
                        ),
                        topLeft = tl, size = sz, cornerRadius = CornerRadius(sz.height / 2f)
                    )
                    drawRoundRect(
                        Cockpit.Danger.copy(alpha = 0.05f + warn.value * 0.30f),
                        topLeft = Offset(-padX * 0.6f, -padY * 0.2f), size = Size(size.width + padX * 1.2f, size.height + padY * 0.4f),
                        cornerRadius = CornerRadius(size.height / 2f)
                    )
                    return@drawBehind
                }
                val g = 9.dp.toPx()
                drawRoundRect(
                    Cockpit.Danger.copy(alpha = warn.value),
                    topLeft = Offset(-g, -g),
                    size = Size(size.width + 2 * g, size.height + 2 * g),
                    cornerRadius = CornerRadius(size.height / 2f + g)
                )
            }
        ) {
            Text(
                "Jedziesz zdecydowanie za szybko",
                // Bez okienka: czerwony napis z cieniem, pulsuje jasnością
                color = if (frameless) (if (CockpitMode.light) Color(0xFF8E1410) else Color.White) else Color.White,
                fontWeight = if (frameless) FontWeight.ExtraBold else FontWeight.Bold,
                fontSize = if (frameless) (if (land) 20.sp else 24.sp) else (if (land) 17.sp else 20.sp),
                modifier = Modifier.padding(horizontal = 20.dp, vertical = if (land) 8.dp else 10.dp)
            )
        }
        }
    }

    if (hazardText != null && !arrived && hazardKind != "curve") {
        val accent = when (hazardKind) {
            "camera", "section" -> Cockpit.Danger
            "traffic", "roadhazard" -> Color(0xFFFF8A3D)
            else -> Cockpit.Accent
        }
        // Tuż przed zagrożeniem (do 300 m) kropka pulsuje
        val hazardPulse: State<Float>? = if (hazardDistanceM in 5.0..300.0) {
            rememberInfiniteTransition(label = "hazard").animateFloat(
                initialValue = 0.25f, targetValue = 1f,
                animationSpec = infiniteRepeatable(tween(600), RepeatMode.Reverse), label = "hazardPulse"
            )
        } else null
        val frameless = glassFrameless
        GlassTextShadowScope(frameless) {
        Surface(shape = CockpitShape.Pill, color = if (frameless) Color.Transparent else c.card,
            border = if (frameless) null else BorderStroke(1.5.dp, accent.copy(alpha = 0.7f)),
            shadowElevation = glassElevation(6.dp), modifier = if (frameless) Modifier else Modifier.glassShadow()) {
            Row(
                modifier = (if (frameless) Modifier else Modifier.cockpitDepth(28.dp)).padding(start = 12.dp, end = 18.dp,
                    top = if (land) 8.dp else 10.dp, bottom = if (land) 8.dp else 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (hazardKind == "camera" || hazardKind == "section") {
                    // Fotoradar / odcinkowy pomiar: wyraźna ikona aparatu w kolorowym kółku (pulsuje tuż przed radarem)
                    Box(Modifier.size(if (land) 34.dp else 40.dp).drawBehind {
                        val p = hazardPulse?.value ?: 0.5f
                        drawCircle(accent.copy(alpha = 0.35f * p), radius = size.minDimension / 2f)
                        drawCircle(accent, radius = size.minDimension * 0.42f)
                    }, contentAlignment = Alignment.Center) {
                        Icon(AppIcon.Camera, contentDescription = "Fotoradar", tint = Color.White,
                            modifier = Modifier.size(if (land) 20.dp else 24.dp))
                    }
                } else {
                    Box(Modifier.size(18.dp).drawBehind {
                        val p = hazardPulse?.value ?: 0.5f
                        drawCircle(accent.copy(alpha = 0.35f * p), radius = size.minDimension / 2f)
                        drawCircle(accent, radius = size.minDimension * 0.3f)
                        drawCircle(Color.White.copy(alpha = 0.55f), radius = size.minDimension * 0.1f,
                            center = Offset(size.width * 0.44f, size.height * 0.42f))
                    })
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    hazardText + if (hazardDistanceM > 5) " · ${formatDistanceShort(hazardDistanceM)}" else "",
                    color = c.sheetText, fontWeight = FontWeight.Bold, fontSize = if (land) 18.sp else 21.sp,
                    maxLines = 2, overflow = TextOverflow.Ellipsis
                )
            }
        }
        }
    }
}

/**
 * Zakończenie nawigacji w dwóch krokach, żeby w rękawicach i na wybojach nie dało się jej przerwać przypadkiem:
 * pierwsze dotknięcie „uzbraja” przycisk na 3 s, drugie kończy. Po dojechaniu do celu kończy od razu.
 * Zwraca (czy uzbrojone, akcja do podpięcia pod przycisk).
 */
@Composable
fun rememberStopConfirm(arrived: Boolean, onStop: () -> Unit): Pair<Boolean, () -> Unit> {
    var armed by remember { mutableStateOf(false) }
    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
    LaunchedEffect(armed) {
        if (armed) { delay(3000); armed = false }
    }
    return armed to {
        // Krótkie drgnięcie przy uzbrojeniu, mocniejsze przy zakończeniu (czuć w rękawicach)
        if (arrived || armed) {
            haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
            armed = false; onStop()
        } else {
            haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
            armed = true
        }
    }
}

/** Czerwień czasu dojazdu z korkami i utrudnieniami (jak w Mapach Google). */
val TRAFFIC_RED = Color(0xFFE5483B)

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
    corners: List<Corner> = emptyList(),
    altitudeM: Double? = null,
    lanes: List<Lane>? = null,
    altSavingMin: Int? = null,
    onAcceptAlt: () -> Unit = {},
    onDismissAlt: () -> Unit = {},
    onPanelHeight: (Int) -> Unit = {},
    onTopStack: (Int) -> Unit = {},
    simSpeedKmh: Int = 60,
    onSimSpeed: (Int) -> Unit = {},
    stopLabel: String? = null,
    trafficHindrance: Boolean = false,
    extras: NavExtras = NavExtras()
) {
    // Przezroczystość paneli z Ustawień (dolny panel i karta manewru); rozmiar w poziomie niżej (sideW)
    val panelPrefs = LocalPanelPrefs.current
    val c = (if (night) GmColors.Dark else GmColors.Light).let {
        if (panelPrefs.opacity >= 0.999f) it
        else it.copy(sheet = it.sheet.copy(alpha = panelPrefs.opacity), card = it.card.copy(alpha = panelPrefs.opacity))
    }
    val (stopArmed, requestStop) = rememberStopConfirm(arrived, onStop)
    val next = progress?.nextInstruction
    val limit = progress?.speedLimitKmh
    // Ręcznie narysowana trasa, a Ty jesteś jeszcze daleko od jej początku: NavSession podaje odległość w komunikacie
    val approach = if (progress == null) errorText?.takeIf { it.startsWith("Dojedź do startu trasy") } else null

    // Przystanek pośredni (np. dodana stacja): licznik pokazuje czas i dystans DO NIEGO, a po wyjechaniu z niego
    // pozostałą część trasy do celu
    val stopDist = progress?.stopDistanceM
    val toStop = !arrived && stopDist != null
    // Czas jak w Mapach Google: zielony bez utrudnień, czerwony z korkami (korki doliczone do czasu)
    val panelTimeMs = if (toStop) progress?.stopTimeMs ?: 0L
        else extras.etaMs ?: progress?.remainingTimeMs ?: 0L   // etaMs z NavSession już zawiera korki
    val etaColor = if (trafficHindrance) TRAFFIC_RED else c.eta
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
    val edgeTurn = animateFloatAsState(edgeTarget, motionSpring(follow = true), label = "edgeTurn")
    val speeding = !arrived && limit != null && speedKmh != null && speedKmh > limit + 20
    val edgeDangerBase = animateFloatAsState(if (speeding) 1f else 0f, tween(300), label = "edgeDanger")
    val edgePulse: State<Float>? = if (speeding) {
        rememberInfiniteTransition(label = "edgePulse").animateFloat(
            initialValue = 0.55f, targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse), label = "edgePulseValue"
        )
    } else null
    // Postęp trasy (przejechany dystans do całości) na górnej krawędzi dolnego panelu
    // Licony od początku podróży (nie od ostatniego przeliczenia trasy), więc pasek tylko rośnie; zerowany przy końcu nawigacji
    val tripProgress = remember { TripProgress() }
    val tripTarget = progress?.let { tripProgress.update(NavSession.currentRouteGen(), it.alongM, it.remainingM) }
        ?: run { tripProgress.reset(); 0f }
    val tripAnim = animateFloatAsState(tripTarget.coerceIn(0f, 1f), motionSpring(follow = true), label = "trip")

    // Znak: przy fotoradarze/odcinkowym pomiarze jego limit (z tekstu ostrzeżenia), inaczej ograniczenie na drodze
    val camAhead = !arrived && (hazardKind == "camera" || hazardKind == "section")
    val camLimit = if (camAhead) hazardText?.let { Regex("ograniczenie (\\d+)").find(it)?.groupValues?.get(1)?.toIntOrNull() } else null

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
        val sideW = PanelPrefsLogic.panelWidthDp(maxWidth.value, panelPrefs.widthFraction).dp   // poziomo: wąska lewa kolumna (do ok. 40% i max 380 dp), reszta to mapa
        // Wycięcie aparatu (poziomo): panele i przyciski nie chowają się pod nim
        val cutout = WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal)

        // ---------- Góra: HUD skrętu, ostrzeżenia, seria zakrętów ----------
        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .windowInsetsPadding(cutout)
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .then(if (land) Modifier.width(sideW) else Modifier.fillMaxWidth())
                // Wysokość całego górnego stosu: MapScreen dobiera zoom tak, by przy ostrzeżeniu widać było tyle samo drogi
                .onSizeChanged { onTopStack(if (land) 0 else it.height) },
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Szkło w pionie: znak limitu jest mały, obok prędkości na dole (patrz GlassPortraitBottom), a nie na karcie manewru
            CockpitTurnCard(next, progress, arrived, rerouting, land, rideMode, c, approach,
                signLimit = camLimit ?: limit, signCamera = camAhead, speedKmh = speedKmh,
                showSign = !CockpitMode.glass)

            if (lanes != null && !arrived) LaneRow(lanes, c.card)


            // „Brak GPS” / „Brak sieci”: widoczne od razu, ale bez zasłaniania manewru
            if (!arrived) NavStatusBanners(extras, Modifier.align(Alignment.CenterHorizontally))

            // Pionowo ostrzeżenia są w tej kolumnie; poziomo stoją po stronie mapy (patrz niżej), bo dolny stos lewej kolumny
            // przykrywał je przy małej wysokości ekranu
            // Ostrzeżenia są wyśrodkowane (Column nie ma wspólnego wyrównania, więc pigułka lądowała przy lewej krawędzi);
            // opakowanie tylko wtedy, gdy coś się pokazuje, żeby pusta kolumna nie dokładała odstępu
            val bannerShown = !arrived && ((limit != null && speedKmh != null && speedKmh > limit + 20) ||
                (hazardText != null && hazardKind != "curve"))
            if (!land && bannerShown) Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) { WarningBanners(limit, speedKmh, arrived, hazardText, hazardKind, hazardDistanceM, false, c) }

            // Pod kartą manewru naraz jeden dodatkowy element: pasy ruchu, potem ostrzeżenie (prędkość, fotoradar, korek),
            // dopiero potem pasek zakrętów. Dzięki temu stos u góry nie zasłania drogi.
            val warningShown = (limit != null && speedKmh != null && speedKmh > limit + 20) ||
                (hazardText != null && hazardKind != "curve")
            // Szkło: wstęga zakrętów jak w aucie (kolejne zakręty trasy); inaczej, albo gdy zakrętów z geometrii brak, karta serii
            val ribbonAlong = progress?.alongM
            val ribbonOn = glassFrameless && !arrived && ribbonAlong != null && CornerAhead.upcoming(corners, ribbonAlong).isNotEmpty()
            if (!land && !arrived && lanes == null && !warningShown) {
                if (ribbonOn && ribbonAlong != null) {
                    CornerRibbon(corners, ribbonAlong, vertical = true)
                } else if (curveSeries != null && curveSeries.distanceM <= 400.0) {
                    CurveStrip(curveSeries, speedKmh, Modifier.fillMaxWidth())
                }
            }
        }

        // ---------- Poziomo: ostrzeżenia po stronie mapy, obok lewej kolumny (nigdy pod dolnym panelem) ----------
        if (land) {
            val landAlong = progress?.alongM
            val landRibbon = glassFrameless && !arrived && landAlong != null && CornerAhead.upcoming(corners, landAlong).isNotEmpty()
            // Szkło: wstęga zakrętów przy prawej krawędzi, od góry (jak w aucie), z lewej strony kolumny przycisków
            if (landRibbon && landAlong != null) {
                Box(
                    Modifier.align(Alignment.TopEnd).windowInsetsPadding(cutout).statusBarsPadding()
                        .padding(end = 84.dp, top = 60.dp)
                ) { CornerRibbon(corners, landAlong, vertical = false) }
            }
            Column(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    // Ten sam odstęp od wycięcia aparatu co lewa kolumna: bez niego banery wchodziły na znak ograniczenia na karcie manewru
                    .windowInsetsPadding(cutout)
                    .statusBarsPadding()
                    .padding(start = sideW + 24.dp, end = 84.dp, top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                WarningBanners(limit, speedKmh, arrived, hazardText, hazardKind, hazardDistanceM, true, c)
                // Poziomo seria zakrętów jak w aucie: od 500 m, niezależnie od pasów i ostrzeżeń (stoi pod ostrzeżeniem, nie zasłania karty)
                if (curveSeries != null && !arrived && curveSeries.distanceM <= 500.0 && !landRibbon) {
                    CurveStrip(curveSeries, speedKmh, Modifier.widthIn(max = 440.dp))
                }
            }
        }

        // ---------- Prawa strona: przyciski ----------
        Column(
            modifier = Modifier
                .align(if (land) Alignment.TopEnd else Alignment.CenterEnd)
                .windowInsetsPadding(cutout)
                .then(if (land) Modifier.statusBarsPadding() else Modifier)
                .padding(end = 12.dp, top = if (land) 8.dp else 0.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.End
        ) {
            val s = 60   // większe pola dotyku: obsługa w grubych rękawicach
            RecordButton(recording, recordedM, onRecord, c.button, size = s)
            GmRoundButton(c, s, onMute, hint = if (muted) "Włącz głos" else "Wycisz głos") {
                Icon(if (muted) AppIcon.VolumeOff else AppIcon.Volume, contentDescription = "Głos",
                    tint = c.buttonIcon, modifier = Modifier.size(26.dp))
            }
            GmRoundButton(c, s, onFuel, hint = "Stacje paliw na trasie") {
                Icon(AppIcon.Fuel, contentDescription = "Stacje paliw",
                    tint = c.buttonIcon, modifier = Modifier.size(26.dp))
            }
            // Kompas: północ u góry / kierunek jazdy (wybór jest zapamiętywany)
            NorthToggleButton(extras, s, c.button, c.buttonIcon)
            // Przycisk „Cała trasa” (ikona trasy) usunięty z pionowego widoku jazdy: nie był potrzebny, a zajmował miejsce
            // przy dymku „Potem…”. Poziomo „Trasa” zostaje w dolnym panelu (LandscapeCockpit).
        }

        // ---------- Szkło, poziom: zwarta kapsuła czasu i dystansu w prawym dolnym rogu ----------
        if (CockpitMode.glass && land) {
            GlassTripCapsule(progress, arrived, c, panelDistLabel, panelDistM, panelTimeMs, etaColor,
                altitudeM, { tripAnim.value }, labelSp = 17, valueSp = 42, padH = 28, padV = 12, minWidthDp = 380,
                modifier = Modifier.align(Alignment.BottomEnd).windowInsetsPadding(cutout).navigationBarsPadding().padding(12.dp))
        }

        // ---------- Dół: „Wyśrodkuj”, szybsza trasa i licznik ----------
        Column(
            modifier = Modifier
                .align(if (land) Alignment.BottomStart else Alignment.BottomCenter)
                .windowInsetsPadding(cutout)
                .navigationBarsPadding()
                .padding(12.dp)
                .then(if (land) Modifier.width(sideW) else Modifier.fillMaxWidth()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Propozycja szybszej trasy nie wchodzi w drogę przy skrzyżowaniu z pasami ani tuż przed manewrem
            if (altSavingMin != null && !arrived && lanes == null && (progress?.distanceToNextM ?: 1e9) > 300.0) {
                AltRouteCard(altSavingMin, c.sheet, c.sheetText, onAcceptAlt, onDismissAlt)
            }
            // Przystanek pośredni: można go pominąć (np. stacja, na którą jednak nie jedziemy)
            if (toStop) SkipStopChip(extras, c.button, c.sheetText, c.outline)
            // Tryb testowy: suwak prędkości jazdy (w zwykłej nawigacji go nie ma)
            if (simulate && !arrived) {
                SimSpeedSlider(simSpeedKmh, onSimSpeed, c, land)
            }
            if (!following) {
                val recenterSource = remember { MutableInteractionSource() }
                val frameless = glassFrameless
                GlassTextShadowScope(frameless) {
                Surface(onClick = onRecenter, shape = CockpitShape.Pill, color = if (frameless) Color.Transparent else c.button,
                    border = if (frameless) null else BorderStroke(1.dp, c.outline), shadowElevation = glassElevation(6.dp),
                    interactionSource = recenterSource,
                    modifier = (if (frameless) Modifier.glassPlate() else Modifier.glassShadow()).heightIn(min = 56.dp).pressScale(recenterSource, 0.94f)) {
                    Row(
                        modifier = (if (frameless) Modifier else Modifier.cockpitDepth(28.dp)).padding(horizontal = 24.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(AppIcon.Locate, contentDescription = null, tint = Cockpit.Accent, modifier = Modifier.size(24.dp))
                        Spacer(Modifier.width(10.dp))
                        Text("Wyśrodkuj", color = c.sheetText, fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
                    }
                }
                }
            }

            if (CockpitMode.glass) GlassPortraitBottom(
                progress = progress, arrived = arrived, speedKmh = speedKmh, c = c,
                signLimit = camLimit ?: limit, signCamera = camAhead, showSign = approach == null,
                altitudeM = altitudeM, stopArmed = stopArmed, requestStop = requestStop, onOverview = onOverview,
                panelTimeMs = panelTimeMs, panelDistM = panelDistM, panelDistLabel = panelDistLabel, etaColor = etaColor,
                notes = listOfNotNull(
                    delayNote?.let { it to Cockpit.Accent },
                    if (stopArmed) "Stuknij jeszcze raz, aby zakończyć nawigację" to Cockpit.Danger else null,
                    extras.infoLine?.let { it to c.sheetSub },
                    errorText?.takeIf { approach == null }?.let { it to Cockpit.Danger }
                ),
                tripFraction = { tripAnim.value }, land = land,
                modifier = Modifier.fillMaxWidth().onSizeChanged { onPanelHeight(if (land) 0 else it.height) }
            ) else Surface(
                shape = cockpitPanelShape(28.dp),
                color = c.sheet,
                border = BorderStroke(1.dp, c.outline),
                shadowElevation = glassElevation(16.dp),
                // Wysokość licznika: kamera ustawia znacznik pojazdu zawsze nad nim
                modifier = Modifier.glassShadow().fillMaxWidth().onSizeChanged { onPanelHeight(if (land) 0 else it.height) }
            ) {
                if (land) {
                    LandscapeCockpit(progress, arrived, speedKmh, limit, altitudeM, c, requestStop, onOverview, stopArmed = stopArmed,
                        panelTimeMs = panelTimeMs, panelDistM = panelDistM, panelDistLabel = panelDistLabel,
                        etaColor = etaColor, infoLine = extras.infoLine) { tripAnim.value }
                } else Column(
                    modifier = Modifier.cockpitDepth(28.dp).cockpitTripLine { tripAnim.value }
                        .padding(start = 12.dp, end = 14.dp, top = 12.dp, bottom = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (delayNote != null) {
                        Text(delayNote, color = Cockpit.Accent, fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center, maxLines = 1,
                            overflow = TextOverflow.Ellipsis)
                    }
                    if (stopArmed) {
                        Text("Stuknij jeszcze raz, aby zakończyć nawigację", color = Cockpit.Danger, fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                    }
                    // Dodatkowe pola wybrane w Ustawieniach (godzina, bateria, GPS, czas jazdy)
                    if (extras.infoLine != null) {
                        Text(extras.infoLine, color = c.sheetSub, fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center, maxLines = 1,
                            overflow = TextOverflow.Ellipsis)
                    }
                    if (errorText != null && approach == null) {
                        Text(errorText, color = Cockpit.Danger, fontSize = 14.sp, textAlign = TextAlign.Center,
                            maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.fillMaxWidth())
                    }
                    // Jeden niski rząd: Zakończ · przyjazd · prędkość · do celu
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val stopSource = remember { MutableInteractionSource() }
                        Surface(onClick = requestStop, shape = cockpitRoundShape(56f),
                            color = if (stopArmed) Cockpit.Danger else Color.Transparent,
                            border = BorderStroke(1.5.dp, Cockpit.Danger.copy(alpha = if (stopArmed) 1f else 0.6f)),
                            interactionSource = stopSource,
                            modifier = Modifier.size(56.dp).pressScale(stopSource)) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(AppIcon.Close, contentDescription = if (stopArmed) "Potwierdź zakończenie nawigacji" else "Zakończ nawigację",
                                    tint = if (stopArmed) Color.White else Color(0xFFFF8A7F),
                                    modifier = Modifier.size(24.dp))
                            }
                        }
                        Spacer(Modifier.width(6.dp))
                        // Przyjazd
                        Column(modifier = Modifier.width(78.dp)) {
                            Text("PRZYJAZD", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp, color = c.sheetSub)
                            if (progress != null && !arrived) {
                                NavFitText(arrivalClock(panelTimeMs), c.sheetText, 28.sp, 20.sp,
                                    fontFamily = NumberFont, fontWeight = FontWeight.SemiBold, lineHeightFactor = 1.0f)
                                NavFitText(formatDuration(panelTimeMs), etaColor, 16.sp, 12.sp,
                                    fontWeight = FontWeight.SemiBold)
                            } else {
                                Text("—", fontFamily = NumberFont, fontSize = 26.sp, color = c.sheetText)
                            }
                            if (simulate) {
                                Text("TEST", fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp, color = c.sheetSub)
                            }
                        }
                        // Prędkościomierz
                        // Prędkość jest największym elementem panelu; limit pokazuje karta u góry, więc tu zostaje samo „KM/H”
                        // Długie przytrzymanie licznika: „Cała trasa” (przegląd pozostałej części, po chwili wraca śledzenie)
                        Box(
                            modifier = Modifier.weight(1f).height(136.dp)
                                .pointerInput(onOverview) { detectTapGestures(onLongPress = { onOverview() }) }
                                .semantics { contentDescription = "Prędkość. Przytrzymaj, aby zobaczyć całą trasę" },
                            contentAlignment = Alignment.Center
                        ) {
                            CockpitSpeedGauge(speedKmh, limit, Modifier.fillMaxSize())
                            val over = SpeedZones.zone(speedKmh, limit) == SpeedZone.OVER
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(top = 22.dp)) {
                                NavFitText(
                                    speedKmh?.toString() ?: "—", speedColor(c.sheetText, speedKmh, limit), 76.sp, 50.sp,
                                    fontFamily = NumberFont, fontWeight = FontWeight.Bold, lineHeightFactor = 1.0f,
                                    shadow = if (over) OverSpeedShadow else null
                                )
                                Text(
                                    "KM/H",
                                    fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp, color = c.sheetSub,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                        // Do celu
                        Column(modifier = Modifier.widthIn(min = 78.dp), horizontalAlignment = Alignment.End) {
                            Text(panelDistLabel, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp, color = c.sheetSub)
                            if (progress != null && !arrived) {
                                val (num, unit) = splitDistance(formatDistanceShort(panelDistM))
                                NavFitText(numberWithUnit(num, unit, c.sheetSub), c.sheetText, 28.sp, 18.sp,
                                    fontFamily = NumberFont, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.End,
                                    lineHeightFactor = 1.0f)
                            } else {
                                Text(if (arrived) "u celu" else "—", fontFamily = NumberFont, fontSize = 22.sp, color = c.sheetText)
                            }
                            if (altitudeM != null) {
                                Text(altitudeLabel(altitudeM), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = c.sheetSub)
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Szkło, pion i poziom: dolny blok bez wspólnego panelu (poziom: bez kapsuły, ta stoi w lewej kolumnie pod kartą). Po lewej duża prędkość z małym znakiem limitu (38 dp), po prawej zwarta
 * kapsuła „Do celu” / „Pozostało”. Komunikaty (opóźnienie, potwierdzenie zakończenia, błąd) w osobnej kapsule nad rzędem.
 * Logika jak w zwykłym panelu: te same dane, to samo przytrzymanie prędkości (cała trasa) i ten sam przycisk zakończenia.
 */
@Composable
private fun GlassPortraitBottom(
    progress: NavProgress?, arrived: Boolean, speedKmh: Int?, c: GmPalette,
    signLimit: Int?, signCamera: Boolean, showSign: Boolean, altitudeM: Double?,
    stopArmed: Boolean, requestStop: () -> Unit, onOverview: () -> Unit,
    panelTimeMs: Long, panelDistM: Double, panelDistLabel: String, etaColor: Color,
    notes: List<Pair<String, Color>>, tripFraction: () -> Float, land: Boolean = false, modifier: Modifier = Modifier
) {
    val limit = progress?.speedLimitKmh
    val over = SpeedZones.zone(speedKmh, limit) == SpeedZone.OVER
    // Prędkość leży bezpośrednio na mapie: delikatny cień tekstu zapewnia czytelność
    val textShadow = if (over) OverSpeedShadow else androidx.compose.ui.graphics.Shadow(
        color = if (CockpitMode.light) Color.White.copy(alpha = 0.97f) else Color.Black.copy(alpha = 0.7f),
        offset = Offset(0f, 0f), blurRadius = 16f
    )
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        if (notes.isNotEmpty()) {
            Column(
                modifier = Modifier.glassShadow().clip(cockpitPanelShape(GlassRadius))
                    .background(panelColor(PanelKind.Pill)).border(1.dp, GlassTokens.baseBorder, cockpitPanelShape(GlassRadius))
                    .cockpitDepth(GlassRadius).padding(horizontal = 14.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                notes.forEach { (t, col) ->
                    Text(t, color = col, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1,
                        overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
                }
            }
        }
        // Przycisk zakończenia sam się chowa po 5 s (żeby nie zajmował miejsca ani nie dało się go trafić przypadkiem);
        // wraca po stuknięciu prędkości albo kapsuły i zostaje, gdy czeka na drugie stuknięcie
        var reveal by remember { mutableIntStateOf(0) }
        var stopShown by remember { mutableStateOf(true) }
        LaunchedEffect(reveal, stopArmed) {
            stopShown = true
            if (!stopArmed) { delay(5_000); stopShown = false }
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            // Zakończ nawigację (dwa stuknięcia)
            val stopSource = remember { MutableInteractionSource() }
            AnimatedVisibility(visible = stopShown || stopArmed, enter = fadeIn() + expandHorizontally(), exit = fadeOut() + shrinkHorizontally()) {
            Surface(onClick = requestStop, shape = cockpitRoundShape(48f),
                // Jasny motyw: kapsuła kryje mocniej, a krzyżyk i obwódka są pełną czerwienią (blady róż ginął na mapie)
                color = if (stopArmed) Cockpit.Danger else if (CockpitMode.light) Color.White.copy(alpha = 0.82f) else panelColor(PanelKind.Pill),
                border = BorderStroke(1.5.dp, Cockpit.Danger.copy(alpha = if (stopArmed || CockpitMode.light) 1f else 0.6f)),
                shadowElevation = glassElevation(6.dp), interactionSource = stopSource,
                modifier = Modifier.glassShadow().size(48.dp).pressScale(stopSource)) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize().cockpitDepth(24.dp)) {
                    Icon(AppIcon.Close, contentDescription = if (stopArmed) "Potwierdź zakończenie nawigacji" else "Zakończ nawigację",
                        tint = if (stopArmed) Color.White else if (CockpitMode.light) Cockpit.Danger else Color(0xFFFF8A7F), modifier = Modifier.size(22.dp))
                }
            }
            }
            // Prędkość z małym znakiem limitu; przytrzymanie = cała trasa
            Row(
                modifier = Modifier.pointerInput(onOverview) { detectTapGestures(onTap = { reveal++ }, onLongPress = { onOverview() }) }
                    .semantics { contentDescription = "Prędkość. Stuknij, aby pokazać przycisk zakończenia, przytrzymaj, aby zobaczyć całą trasę" },
                verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(speedKmh?.toString() ?: "—", color = speedColor(c.sheetText, speedKmh, limit), fontFamily = NumberFont,
                        style = TabularNums.copy(shadow = textShadow), fontSize = if (land) 96.sp else 84.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    Text("KM/H", fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp, color = c.sheetSub,
                        style = TextStyle(shadow = textShadow))
                }
                if (showSign && !arrived && progress != null && (signLimit != null || signCamera)) {
                    Box(Modifier.padding(bottom = if (land) 20.dp else 24.dp)) { SpeedSign(signLimit, signCamera, false, speedKmh, mini = true) }
                }
            }
            if (land) Spacer(Modifier.weight(1f))
            if (!land) {
                // Zajmuje całe wolne miejsce obok prędkości (szersza); bez rozpychacza, bo ten zabierał połowę miejsca
                GlassTripCapsule(progress, arrived, c, panelDistLabel, panelDistM, panelTimeMs, etaColor, altitudeM, tripFraction,
                    labelSp = 14, valueSp = 34, padH = 8, padV = 9, onTap = { reveal++ },
                    modifier = Modifier.weight(1f), minWidthDp = 1)
            }
        }
    }
}

/**
 * Szkło: zwarta kapsuła „Do celu” / „Pozostało” (z godziną przyjazdu), pasek postępu trasy u góry. Pion: pod prędkością,
 * po prawej; poziom: w lewej kolumnie pod kartą manewru (mniejsze liczby).
 */
@Composable
private fun GlassTripCapsule(
    progress: NavProgress?, arrived: Boolean, c: GmPalette, panelDistLabel: String, panelDistM: Double, panelTimeMs: Long,
    etaColor: Color, altitudeM: Double?, tripFraction: () -> Float,
    labelSp: Int, valueSp: Int, padH: Int, padV: Int, onTap: (() -> Unit)? = null, modifier: Modifier = Modifier,
    minWidthDp: Int = 0
) {
    val shape = cockpitPanelShape(14.dp)
    val frameless = GlassTokens.NAV_FRAMELESS
    GlassTextShadowScope(frameless) {
    Row(
        modifier = modifier.widthIn(min = minWidthDp.dp).then(if (frameless) Modifier else Modifier.glassShadow(radius = 14.dp, elevation = 8.dp).clip(shape)
            .background(panelColor(PanelKind.Card)).border(1.dp, GlassTokens.baseBorder, shape)
            .cockpitDepth(14.dp).cockpitTripLine(14.dp) { tripFraction() })
            .then(if (onTap != null) Modifier.pointerInput(Unit) { detectTapGestures(onTap = { onTap() }) } else Modifier)
            .padding(horizontal = padH.dp, vertical = padV.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (minWidthDp > 0) Arrangement.SpaceEvenly else Arrangement.Start
    ) {
        val has = progress != null && !arrived
        Column {
            Text(panelDistLabel, fontSize = labelSp.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp, color = c.sheetSub, maxLines = 1, softWrap = false)
            if (has) {
                val (num, unit) = splitDistance(formatDistanceShort(panelDistM))
                Text(numberWithUnit(num, unit, c.sheetSub), color = c.sheetText, fontFamily = NumberFont, fontSize = valueSp.sp,
                    fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
            } else Text(if (arrived) "u celu" else "—", color = c.sheetText, fontFamily = NumberFont, fontSize = valueSp.sp,
                fontWeight = FontWeight.Bold)
            if (altitudeM != null) Text(altitudeLabel(altitudeM), fontSize = labelSp.sp, color = c.sheetSub, maxLines = 1)
        }
        Box(Modifier.padding(horizontal = 6.dp).width(1.dp).height((valueSp + labelSp + 8).dp).background(GlassTokens.baseBorder))
        Column {
            Text("POZOSTAŁO", fontSize = labelSp.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp, color = c.sheetSub, maxLines = 1, softWrap = false)
            if (has) {
                Text(formatDuration(panelTimeMs), color = etaColor, fontFamily = NumberFont, fontSize = valueSp.sp,
                    fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                Text("przyjazd " + arrivalClock(panelTimeMs), fontSize = labelSp.sp, color = c.sheetSub, maxLines = 1)
            } else Text("—", color = c.sheetText, fontFamily = NumberFont, fontSize = valueSp.sp, fontWeight = FontWeight.Bold)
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
    etaColor: Color = c.eta,
    stopArmed: Boolean = false,
    infoLine: String? = null,
    tripFraction: () -> Float = { 0f }
) {
    Row(
        modifier = Modifier.cockpitDepth(28.dp).cockpitTripLine(fraction = tripFraction)
            .padding(start = 10.dp, end = 10.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Prędkościomierz
        Box(modifier = Modifier.size(width = 104.dp, height = 90.dp), contentAlignment = Alignment.Center) {
            CockpitSpeedGauge(speedKmh, limit, Modifier.fillMaxSize())
            val over = SpeedZones.zone(speedKmh, limit) == SpeedZone.OVER
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(top = 18.dp)) {
                // Trzy cyfry (100+) mniejsze: przy 60 sp „100” dotykało kresek skali po bokach tarczy
                val threeDigits = (speedKmh ?: 0) >= 100
                NavFitText(speedKmh?.toString() ?: "—", speedColor(c.sheetText, speedKmh, limit),
                    if (threeDigits) 36.sp else 46.sp, if (threeDigits) 26.sp else 32.sp,
                    fontFamily = NumberFont, fontWeight = FontWeight.Bold, lineHeightFactor = 1.0f,
                    shadow = if (over) OverSpeedShadow else null)
                Text("KM/H", fontSize = 12.sp, fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp, color = c.sheetSub,
                    textAlign = TextAlign.Center)
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Row {
                // Przyjazd
                Column(modifier = Modifier.weight(1f)) {
                    Text("PRZYJAZD", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp, color = c.sheetSub)
                    if (progress != null && !arrived) {
                        NavFitText(arrivalClock(panelTimeMs), c.sheetText, 30.sp, 20.sp,
                            fontFamily = NumberFont, fontWeight = FontWeight.SemiBold)
                    } else {
                        Text(if (arrived) "u celu" else "—", fontFamily = NumberFont, fontSize = 24.sp, color = c.sheetText)
                    }
                }
                Spacer(Modifier.width(6.dp))
                // Do celu
                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                    Text(panelDistLabel, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp, color = c.sheetSub)
                    if (progress != null && !arrived) {
                        val (num, unit) = splitDistance(formatDistanceShort(panelDistM))
                        NavFitText(numberWithUnit(num, unit, c.sheetSub), c.sheetText, 30.sp, 20.sp,
                            fontFamily = NumberFont, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.End)
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (progress != null && !arrived) {
                    Text(formatDuration(panelTimeMs), fontSize = 20.sp, fontWeight = FontWeight.SemiBold,
                        color = etaColor, maxLines = 1)
                }
                Spacer(Modifier.weight(1f))
                if (altitudeM != null) {
                    Text(altitudeLabel(altitudeM), fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = c.sheetSub)
                }
            }
            if (infoLine != null) {
                Text(infoLine, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = c.sheetSub, maxLines = 1,
                    overflow = TextOverflow.Ellipsis)
            }
            Spacer(Modifier.height(6.dp))
            // Dwa podłużne przyciski pod „Przyjazd” i „Do celu” (te same szerokości kolumn): „Cała trasa” i „Zakończ”. Zakończenie
            // wymaga drugiego stuknięcia: pierwsze zmienia przycisk w czerwone „Potwierdź”.
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()) {
                Surface(onClick = onOverview, shape = CockpitShape.Pill, color = Color.Transparent,
                    border = BorderStroke(1.dp, c.outline), modifier = Modifier.weight(1f).heightIn(min = 56.dp)) {
                    Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                        Icon(AppIcon.Route, contentDescription = null, tint = c.sheetText, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Cała trasa", color = c.sheetText, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, maxLines = 1)
                    }
                }
                Surface(onClick = onStop, shape = CockpitShape.Pill,
                    color = if (stopArmed) Cockpit.Danger else Color.Transparent,
                    border = BorderStroke(1.dp, Cockpit.Danger.copy(alpha = if (stopArmed) 1f else 0.6f)),
                    modifier = Modifier.weight(1f).heightIn(min = 56.dp)) {
                    Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                        val fg = if (stopArmed) Color.White else Cockpit.SoftRed
                        Icon(AppIcon.Close, contentDescription = null, tint = fg, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(if (stopArmed) "Potwierdź" else "Zakończ", color = fg, fontWeight = FontWeight.Bold,
                            fontSize = 14.sp, maxLines = 1)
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

/**
 * Znak w prawym górnym rogu karty manewru: ograniczenie prędkości (biała tarcza z czerwonym obramowaniem).
 * Przy fotoradarze lub odcinkowym pomiarze dochodzi czerwona odznaka z aparatem; bez znanego limitu jest sam aparat.
 */
@Composable
private fun SpeedSign(limit: Int?, camera: Boolean, land: Boolean, speedKmh: Int? = null, mini: Boolean = false) {
    val d = if (mini) 38.dp else if (land) 58.dp else 72.dp
    // Obwódka wokół znaku w kolorze stanu prędkości: zielona w limicie, bursztynowa powyżej, czerwona przy dużym przekroczeniu
    val state = if (camera && limit == null) SpeedState.NONE else RoadRef.speedState(speedKmh, limit)
    val ringMod = if (state == SpeedState.NONE) Modifier else Modifier.border(if (mini) 2.dp else 3.dp, Color(RoadRef.stateColor(state)), CircleShape)
    Box(Modifier.size(d + (if (mini) 8.dp else 12.dp)).then(ringMod), contentAlignment = Alignment.Center) {
        Surface(shape = CircleShape, color = Color.White, border = BorderStroke(if (mini) 5.dp else if (land) 5.dp else 6.dp, Cockpit.Danger),
            shadowElevation = 4.dp, modifier = Modifier.size(d)) {
            Box(contentAlignment = Alignment.Center) {
                if (limit != null) {
                    Text(limit.toString(), color = Color(0xFF111111), fontWeight = FontWeight.ExtraBold,
                        fontFamily = NumberFont, style = TabularNums, fontSize = if (mini) (if (limit >= 100) 12.sp else 14.sp)
                            else if (limit >= 100) (if (land) 20.sp else 26.sp) else (if (land) 24.sp else 32.sp),
                        maxLines = 1)
                } else {
                    Icon(AppIcon.Camera, contentDescription = "Fotoradar", tint = Cockpit.Danger, modifier = Modifier.size(if (mini) 16.dp else 28.dp))
                }
            }
        }
        if (camera && limit != null) {
            Surface(shape = CircleShape, color = Cockpit.Danger, border = BorderStroke(1.5.dp, Color.White),
                modifier = Modifier.align(Alignment.BottomEnd).size(if (mini) 18.dp else 34.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(AppIcon.Camera, contentDescription = "Fotoradar", tint = Color.White, modifier = Modifier.size(if (mini) 11.dp else 21.dp))
                }
            }
        }
    }
}

/** Plakietka numeru drogi jak na tablicy (A7, N240, E22): kolorowe pole z jasną ramką; zastępuje tekst nagłówka. */
@Composable
private fun RoadPlaque(info: RoadRefInfo, land: Boolean) {
    val bg = Color(RoadRef.background(info.kind))
    val fg = Color(RoadRef.foreground(info.kind))
    Box(
        Modifier.background(bg, RoundedCornerShape(7.dp)).padding(2.5.dp)
            .border(1.dp, fg.copy(alpha = 0.75f), RoundedCornerShape(5.dp))
            .padding(horizontal = if (land) 8.dp else 11.dp, vertical = 1.dp)
    ) {
        Text(info.label, color = fg, fontWeight = FontWeight.ExtraBold, fontFamily = NumberFont,
            fontSize = if (land) 17.sp else 24.sp, maxLines = 1)
    }
}

/** „Wyznaczam nową trasę…” w jednej linii (zajmuje miejsce podpisu na karcie manewru). */
@Composable
private fun RerouteLine(land: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        EdgeStateGlyph(EdgeState.REROUTING, Cockpit.Accent, Modifier.size(if (land) 16.dp else 18.dp))
        Spacer(Modifier.width(6.dp))
        Text("Wyznaczam nową trasę…", color = Cockpit.Accent, fontSize = if (land) 15.sp else 17.sp,
            fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** HUD skrętu: strzałka w pierścieniu, który zamyka się w miarę zbliżania do skrętu. */
@Composable
private fun CockpitTurnCard(
    next: Instruction?,
    progress: NavProgress?,
    arrived: Boolean,
    rerouting: Boolean,
    land: Boolean,
    rideMode: Boolean,
    c: GmPalette,
    approach: String? = null,
    signLimit: Int? = null,      // limit na znaku (ograniczenie na drodze albo przy fotoradarze)
    signCamera: Boolean = false, // fotoradar / odcinkowy pomiar przed nami
    speedKmh: Int? = null,       // prędkość: od niej zależy, jak wcześnie karta rozwija się do pełnej
    showSign: Boolean = true     // false: znak limitu pokazuje inny element (Szkło w pionie: obok prędkości)
) {
    // Karta ma zawsze jedną wielkość (NavTuning.TURN_CARD_HEIGHT_*): nie zwija się już przy dalekim manewrze, a treść
    // (nazwa drogi, podpis, „Wyznaczam nową trasę…”) dopasowuje się do ramki zamiast ją zmieniać.
    val compact = false
    // Szkło, próba: karta bez okienka (sam tekst z cieniem na zaciemnionej mapie), patrz GlassTokens.NAV_FRAMELESS
    val frameless = CockpitMode.glass && GlassTokens.NAV_FRAMELESS
    GlassTextShadowScope(frameless) {
    Surface(
        shape = cockpitPanelShape(24.dp),
        color = if (frameless) Color.Transparent else c.card,
        border = if (frameless) null else BorderStroke(1.dp, c.outline),
        shadowElevation = glassElevation(8.dp),
        modifier = (if (frameless) Modifier else Modifier.glassShadow()).fillMaxWidth()
            .height((if (land) NavTuning.TURN_CARD_HEIGHT_LANDSCAPE_DP else NavTuning.TURN_CARD_HEIGHT_PORTRAIT_DP).dp)
    ) {
        // Poświata od strony skrętu: rośnie w miarę zbliżania się do manewru (czytana tylko przy rysowaniu)
        val glowDist = progress?.distanceToNextM ?: 0.0
        val glowFrac = if (arrived) 1f else (1.0 - glowDist.coerceAtMost(600.0) / 600.0).toFloat()
        val glowPower = animateFloatAsState(
            targetValue = if (arrived || next == null) 0f else glowFrac * glowFrac,
            animationSpec = motionSpring(follow = true), label = "turnGlow"
        )
        Row(
            modifier = Modifier
                // Poświata tylko spod pierścienia ikony (lewy skraj karty: padding + połowa pierścienia), nie plama obok tekstu
                .then(if (frameless) Modifier else Modifier.cockpitAurora(
                    side = turnSide(next?.sign), accent = Cockpit.Accent, power = { glowPower.value },
                    ringCenterX = if (land) 8.dp + 28.dp else 12.dp + 42.dp,
                    ringRadius = if (land) 56.dp else 84.dp
                ))
                .then(if (frameless) Modifier else Modifier.cockpitDepth(24.dp))
                // Szkło (pion): pomarańczowy pasek 5 dp u góry karty (przycina go kształt karty)
                .then(if (CockpitMode.glass && !land && !frameless) Modifier.drawBehind {
                    drawRect(Cockpit.Accent, size = Size(size.width, 5.dp.toPx()))
                } else Modifier)
                .padding(if (compact) 6.dp else if (land) 8.dp else 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val ring = if (compact) 44.dp else if (land) 56.dp else 84.dp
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
                CockpitManeuverIcon(sign, if (compact) 30 else if (land) 38 else 58, kind = if (arrived || approach != null) 0 else rampKind(next?.text, sign))
            }
            Spacer(Modifier.width(if (land || compact) 10.dp else 16.dp))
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
                            fontWeight = FontWeight.Bold, maxLines = 1
                        )
                        Text("Nawigacja ruszy na początku trasy", color = c.sheetSub, fontSize = if (land) 15.sp else 18.sp,
                            fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    progress == null -> Text("Szukam pozycji…", color = c.sheetText, fontSize = if (land) 20.sp else 24.sp)
                    else -> {
                        // Odległość do skrętu: największa liczba na ekranie
                        val (num, unit) = splitDistance(formatDistanceShort(dist))
                        NavFitText(
                            numberWithUnit(num, unit, c.sheetSub), c.sheetText,
                            maxSize = if (compact) 26.sp else if (land) 38.sp else if (rideMode) 68.sp else 62.sp,
                            minSize = if (compact) 20.sp else if (land) 26.sp else 44.sp,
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
                        val roadRef = RoadRef.parse(headline)
                        if (roadRef != null) {
                            RoadPlaque(roadRef, land)
                        } else {
                            NavFitText(
                                headline, c.sheetText,
                                maxSize = if (compact) 18.sp else if (land) 21.sp else 30.sp,
                                minSize = if (compact) 14.sp else if (land) 15.sp else 20.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                        // Linia podpisu jest zawsze zarezerwowana (nawet pusta), więc nazwa drogi nie skacze w pionie.
                        // W trakcie przeliczania trasy zajmuje ją „Wyznaczam nową trasę…”
                        if (rerouting) {
                            RerouteLine(land)
                        } else {
                            Text(subLine ?: " ", color = c.sheetSub, fontSize = if (land) 14.sp else 18.sp,
                                fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        // Kolejny manewr („Potem”) pokazuje latarnia na mapie przy bieżącym skręcie,
                        // więc na karcie nie powtarzamy go w osobnym wierszu.
                    }
                }
                // Poza zwykłym stanem nawigacji (np. dojazd do startu) komunikat o nowej trasie idzie pod treścią
                if (rerouting && (approach != null || arrived || progress == null)) RerouteLine(land)
            }
            // Wolne miejsce po prawej: znak ograniczenia / fotoradaru (nazwa ulicy w razie potrzeby się skraca)
            if (showSign && !arrived && approach == null && progress != null && (signLimit != null || signCamera)) {
                Spacer(Modifier.width(8.dp))
                SpeedSign(signLimit, signCamera, land, speedKmh)
            }
        }
    }
    }
}

@Composable
internal fun GmRoundButton(c: GmPalette, size: Int, onClick: () -> Unit, hint: String? = null, content: @Composable () -> Unit) {
    val source = remember { MutableInteractionSource() }
    HintBox(hint) {
        val frameless = glassFrameless
        Surface(onClick = onClick, shape = cockpitRoundShape(size.toFloat()),
            color = if (frameless) Color.Transparent else c.button, shadowElevation = glassElevation(6.dp),
            interactionSource = source,
            modifier = (if (frameless) Modifier.glassHalo() else Modifier.glassShadow()).size(size.dp).pressScale(source)) {
            // Głębia: jasna krawędź od góry, ciemna od dołu (jak światło padające z góry)
            Box(contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize().then(if (frameless) Modifier else Modifier.cockpitDepth((size / 2f).dp))) { content() }
        }
    }
}

@Composable
internal fun GmOutlinedCircle(c: GmPalette, size: Int, onClick: () -> Unit, content: @Composable () -> Unit) {
    Surface(onClick = onClick, shape = cockpitRoundShape(size.toFloat()), color = c.sheet, border = BorderStroke(1.5.dp, c.outline),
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
        // Spoczynek: sam obrys w kolorze akcentu (pełna czerwień i pulsowanie dopiero podczas nagrywania),
        // bo duża czerwona kropka wyglądała, jakby nagrywanie już trwało, i odciągała wzrok od manewru
        HintBox("Nagraj przejazd") {
            val frameless = glassFrameless
            GlassTextShadowScope(frameless) {
            Surface(onClick = onClick, shape = cockpitRoundShape(size.toFloat()),
                color = if (frameless) Color.Transparent else buttonColor, shadowElevation = glassElevation(6.dp),
                border = if (frameless) null else BorderStroke(1.5.dp, Cockpit.Accent.copy(alpha = 0.7f)),
                modifier = (if (frameless) Modifier.glassHalo() else Modifier.glassShadow()).size(size.dp)
                    .semantics { contentDescription = "Nagraj przejazd" }) {
                // Pierścień z podpisem „REC”: jednoznacznie „nagraj przejazd”, a nie pusty znak bez znaczenia
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxSize()) {
                    Box(Modifier.size((size * 0.30f).dp).clip(CircleShape).border(2.5.dp, Cockpit.Accent, CircleShape))
                    Text("REC", fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp, color = Cockpit.Accent,
                        modifier = Modifier.padding(top = 2.dp))
                }
            }
            }
        }
    } else {
        val pulse = rememberInfiniteTransition(label = "rec")
        val a = pulse.animateFloat(
            initialValue = 1f, targetValue = 0.25f,
            animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse), label = "recAlpha"
        )
        Surface(onClick = onClick, shape = CockpitShape.Pill, color = Color(0xFFD93025), shadowElevation = 8.dp,
            modifier = Modifier.heightIn(min = 56.dp).semantics(mergeDescendants = true) { contentDescription = "Zatrzymaj nagrywanie przejazdu" }) {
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


/** Wskaźnik wysokości nad poziomem morza (np. „Wys. 12 m”; trójkąt w górę przy wartości ujemnej wprowadzał w błąd). */
@Composable
fun AltitudeChip(altitudeM: Double, bg: Color, fg: Color, outline: Color, fontSizeSp: Int = 14) {
    Surface(shape = CockpitShape.Pill, color = bg, border = BorderStroke(1.dp, outline), shadowElevation = glassElevation(4.dp),
        modifier = Modifier.glassShadow()) {
        Text(
            altitudeLabel(altitudeM),
            color = fg, fontSize = fontSizeSp.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = (fontSizeSp * 0.72f).dp, vertical = (fontSizeSp * 0.36f).dp)
        )
    }
}

/** Tryb testowy: suwak prędkości symulowanej jazdy (10–200 km/h, co 5). Duży uchwyt pod grube rękawice. */
@Composable
private fun SimSpeedSlider(kmh: Int, onChange: (Int) -> Unit, c: GmPalette, land: Boolean) {
    Surface(
        shape = cockpitPanelShape(22.dp),
        color = c.sheet,
        border = BorderStroke(1.dp, c.outline),
        shadowElevation = glassElevation(8.dp),
        modifier = Modifier.glassShadow().fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.cockpitDepth(22.dp).padding(start = 16.dp, end = 14.dp, top = if (land) 2.dp else 4.dp,
                bottom = if (land) 2.dp else 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("TEST", fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp, color = c.sheetSub)
            Slider(
                value = kmh.toFloat(),
                onValueChange = { onChange(((it / 5f).toInt() * 5).coerceIn(10, 200)) },
                valueRange = 10f..200f,
                colors = SliderDefaults.colors(
                    thumbColor = Cockpit.AccentFill,
                    activeTrackColor = Cockpit.AccentFill,
                    inactiveTrackColor = Cockpit.Inset
                ),
                modifier = Modifier.weight(1f).padding(horizontal = 8.dp)
            )
            Text("$kmh km/h", fontFamily = NumberFont, fontSize = 20.sp, fontWeight = FontWeight.Bold,
                color = c.sheetText, modifier = Modifier.width(92.dp), textAlign = TextAlign.End, maxLines = 1)
        }
    }
}