package com.MapZ.app

import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.graphics.graphicsLayer
import kotlinx.coroutines.launch
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

// =====================================================================
// Efekty graficzne widoku Cockpit: głębia paneli, poświata skrętu, wskaźniki rysowane ręcznie.
// Wszystkie animacje są czytane dopiero w fazie rysowania, więc nie wywołują ponownego składania ekranu.
// =====================================================================

/** Strona skrętu dla efektów świetlnych: -1 = w lewo, +1 = w prawo, 0 = prosto / rondo / cel. */
fun turnSide(sign: Int?): Int = when (sign) {
    Sign.LEFT, Sign.SHARP_LEFT, Sign.SLIGHT_LEFT, Sign.KEEP_LEFT, Sign.U_TURN_LEFT -> -1
    Sign.RIGHT, Sign.SHARP_RIGHT, Sign.SLIGHT_RIGHT, Sign.KEEP_RIGHT, Sign.U_TURN_RIGHT -> 1
    else -> 0
}

/**
 * Miękki, chłodny cień pod panelem (zamiast domyślnego czarnego cienia Material): w jasnym wyglądzie
 * bardzo delikatny i rozproszony, w ciemnym głębszy. Używać na Surface bez własnego shadowElevation.
 */
fun Modifier.cockpitShadow(elevation: Dp, shape: androidx.compose.ui.graphics.Shape): Modifier =
    if (CockpitMode.glass) {
        // Szkło: cień dwuwarstwowy, ciasny (1 dp) i rozległy (12 dp)
        this.glassShadow(elevation = elevation)
    } else this.shadow(
        elevation = elevation, shape = shape, clip = false,
        ambientColor = if (CockpitMode.light) Color(0x14101828) else Color(0x66000000),
        spotColor = if (CockpitMode.light) Color(0x33101828) else Color(0x99000000)
    )

/**
 * Głębia panelu: delikatne rozjaśnienie u góry i przyciemnienie u dołu (pod treścią), a na wierzchu
 * cienka krawędź, jasna od góry i ciemna od dołu, jakby światło padało z góry.
 * Stosować na pierwszym elemencie wewnątrz Surface (przed padding), z tym samym promieniem rogów.
 */
/**
 * Warstwy szkła panelu o promieniu [r] px (kolor tła i cień daje Surface): połysk liniowy 135° i radialny z lewego
 * górnego rogu oraz ziarno pod treścią, a na wierzchu obwódka gradientowa 1 dp i podświetlenie górnej krawędzi.
 * Bez rozmycia tła: wrażenie szronionego szkła daje zaciemnienie nad mapą (MapScreen).
 */
private fun androidx.compose.ui.draw.CacheDrawScope.glassDepth(r: Float): androidx.compose.ui.draw.DrawResult {
    val w = size.width
    val h = size.height
    val sw = 1.dp.toPx()
    val hi = GlassTokens.highlight
    val body = androidx.compose.ui.graphics.Path().apply {
        addRoundRect(androidx.compose.ui.geometry.RoundRect(0f, 0f, w, h, CornerRadius(r)))
    }
    val sheen = Brush.linearGradient(
        0f to hi, 0.55f to Color.White.copy(alpha = 0.02f), 1f to Color.White.copy(alpha = 0.02f),
        start = Offset.Zero, end = Offset(w, h)
    )
    val cornerGlow = Brush.radialGradient(
        0f to hi, 0.6f to Color.Transparent,
        center = Offset.Zero, radius = maxOf(w * 1.3f, h)
    )
    val grain = ShaderBrush(
        androidx.compose.ui.graphics.ImageShader(
            GlassGrain, androidx.compose.ui.graphics.TileMode.Repeated, androidx.compose.ui.graphics.TileMode.Repeated
        )
    )
    val edge = Brush.linearGradient(
        0f to GlassTokens.edge1, 0.48f to GlassTokens.edge2, 1f to GlassTokens.edge3,
        start = Offset.Zero, end = Offset(w, h)
    )
    val topLine = GlassTokens.topLine
    return onDrawWithContent {
        withTransform({ clipPath(body) }) {
            drawRect(sheen)
            drawRect(cornerGlow)
            drawRect(grain)
        }
        drawContent()
        drawRoundRect(
            edge, topLeft = Offset(sw / 2f, sw / 2f), size = Size(w - sw, h - sw),
            cornerRadius = CornerRadius((r - sw / 2f).coerceAtLeast(0f)), style = Stroke(sw)
        )
        if (w > 2f * r) drawLine(topLine, Offset(r, sw / 2f), Offset(w - r, sw / 2f), strokeWidth = sw)
    }
}

/** Prostokąt ze ściętym prawym górnym i lewym dolnym narożnikiem (jak [ChamferShape]) */
private fun chamferPath(l: Float, t: Float, r: Float, b: Float, cut: Float): androidx.compose.ui.graphics.Path =
    androidx.compose.ui.graphics.Path().apply {
        moveTo(l, t); lineTo(r - cut, t); lineTo(r, t + cut); lineTo(r, b); lineTo(l + cut, b); lineTo(l, b - cut); close()
    }

fun Modifier.cockpitDepth(corner: Dp): Modifier = drawWithCache {
    if (CockpitMode.glass) return@drawWithCache glassDepth(minOf(corner, GlassRadius).toPx())
    val r = corner.toPx()
    val sw = 1.dp.toPx()
    val body = Brush.verticalGradient(
        0f to Color.White.copy(alpha = 0.055f),
        0.45f to Color.Transparent,
        1f to Color.Black.copy(alpha = 0.16f)
    )
    val edge = Brush.verticalGradient(
        0f to Color.White.copy(alpha = 0.34f),
        0.35f to Color.White.copy(alpha = 0.05f),
        1f to Color.Black.copy(alpha = 0.30f)
    )
    val edgeTopLeft = Offset(sw / 2f, sw / 2f)
    val edgeSize = Size(size.width - sw, size.height - sw)
    val edgeRadius = CornerRadius((r - sw / 2f).coerceAtLeast(0f))
    // Styl Bursztyn: panele mają ścięte narożniki, więc krawędź i tło rysujemy po tym samym obrysie
    val cut = (r * 0.6f).coerceAtMost(16.dp.toPx())
    val chamferEdge = if (CockpitMode.amber) chamferPath(sw / 2f, sw / 2f, size.width - sw / 2f, size.height - sw / 2f, cut) else null
    val chamferBody = if (CockpitMode.amber) chamferPath(0f, 0f, size.width, size.height, cut) else null
    onDrawWithContent {
        if (chamferEdge != null && chamferBody != null) {
            if (CockpitMode.light) {
                drawContent()
                drawPath(chamferEdge, Cockpit.Line, style = Stroke(sw))
            } else {
                drawPath(chamferBody, body)
                drawContent()
                drawPath(chamferEdge, edge, style = Stroke(sw))
            }
        } else if (CockpitMode.light) {
            // Jasny wygląd: płaska karta z cienką obwódką (bez ciemnego gradientu, który „brudzi” biel)
            drawContent()
            drawRoundRect(Cockpit.Line, topLeft = edgeTopLeft, size = edgeSize, cornerRadius = edgeRadius, style = Stroke(sw))
        } else {
            drawRoundRect(body, cornerRadius = CornerRadius(r))
            drawContent()
            drawRoundRect(edge, topLeft = edgeTopLeft, size = edgeSize, cornerRadius = edgeRadius, style = Stroke(sw))
        }
    }
}

// Shader AGSL (Android 13+): światło wypływające od strony skrętu, z wolno płynącymi falami
private const val AURORA_AGSL = """
uniform float2 iRes;
uniform float iTime;
uniform float iSide;
uniform float iPower;
uniform float3 iAccent;

half4 main(float2 p) {
    float2 uv = p / iRes;
    float aspect = iRes.x / iRes.y;
    float2 src = float2(0.5 + 0.62 * iSide, 0.5);
    float2 d = float2((uv.x - src.x) * aspect, uv.y - src.y);
    float dist = length(d);
    float glow = exp(-dist * 1.35);
    float wave = 0.5 + 0.5 * sin(dist * 9.0 - iTime * 2.6);
    float bands = smoothstep(0.55, 1.0, wave) * exp(-dist * 0.9);
    float a = clamp((glow * 0.55 + bands * 0.22) * iPower, 0.0, 1.0);
    return half4(iAccent * a, a);
}
"""

@RequiresApi(33)
private object AuroraShader {
    fun create(): Any? = try { RuntimeShader(AURORA_AGSL) } catch (e: Exception) { null }

    fun brush(shader: Any, w: Float, h: Float, time: Float, side: Float, power: Float, accent: Color): Brush {
        val s = shader as RuntimeShader
        s.setFloatUniform("iRes", w, h)
        s.setFloatUniform("iTime", time)
        s.setFloatUniform("iSide", side)
        s.setFloatUniform("iPower", power)
        s.setFloatUniform("iAccent", accent.red, accent.green, accent.blue)
        return ShaderBrush(s)
    }
}

/**
 * Poświata skrętu: tło karty rozświetla się od strony, w którą skręcasz, tym mocniej, im bliżej manewru.
 * [power] (0..1) jest czytane tylko podczas rysowania. Animacja czasu działa wyłącznie, gdy poświata jest widoczna.
 * Android 13+: shader AGSL z płynącymi falami. Starsze: zwykły gradient o tym samym znaczeniu.
 */
fun Modifier.cockpitAurora(
    side: Int, accent: Color, power: () -> Float,
    /** Gdy podane: poświata wychodzi wyłącznie spod pierścienia ikony (środek x od lewej krawędzi, promień), bez plamy obok tekstu. */
    ringCenterX: androidx.compose.ui.unit.Dp? = null, ringRadius: androidx.compose.ui.unit.Dp? = null
): Modifier = composed {
    val powerNow by rememberUpdatedState(power)
    val shader: Any? = remember { if (Build.VERSION.SDK_INT >= 33) AuroraShader.create() else null }
    val time = remember { mutableStateOf(0f) }
    val active by remember { derivedStateOf { powerNow() > 0.02f } }
    // Przy wyłączonych animacjach w systemie poświata świeci, ale nie „płynie”
    val context = androidx.compose.ui.platform.LocalContext.current
    val animationsOn = remember {
        android.provider.Settings.Global.getFloat(
            context.contentResolver, android.provider.Settings.Global.ANIMATOR_DURATION_SCALE, 1f
        ) > 0f
    }
    LaunchedEffect(active) {
        if (active && animationsOn) {
            val start = withFrameNanos { it }
            while (true) {
                withFrameNanos { time.value = (it - start) / 1_000_000_000f }
            }
        }
    }
    drawBehind {
        // Jasny wygląd: słabsza poświata, żeby nie „brudziła” białej karty
        val p = powerNow().coerceIn(0f, 1f) * (if (CockpitMode.light) 0.3f else 1f)
        if (p <= 0.02f) return@drawBehind
        if (ringCenterX != null && ringRadius != null) {
            // Poświata przypięta do pierścienia: miękki gradient promienisty wokół jego środka, nic poza nim
            val r = ringRadius.toPx()
            drawCircle(
                Brush.radialGradient(
                    colors = listOf(accent.copy(alpha = 0.5f * p), accent.copy(alpha = 0.18f * p), Color.Transparent),
                    center = Offset(ringCenterX.toPx(), size.height / 2f),
                    radius = r
                ),
                radius = r, center = Offset(ringCenterX.toPx(), size.height / 2f)
            )
            return@drawBehind
        }
        val brush = if (shader != null && Build.VERSION.SDK_INT >= 33) {
            AuroraShader.brush(shader, size.width, size.height, time.value, side.toFloat(), p, accent)
        } else {
            Brush.radialGradient(
                colors = listOf(accent.copy(alpha = 0.45f * p), Color.Transparent),
                center = Offset(size.width * (0.5f + 0.62f * side), size.height / 2f),
                radius = size.width * 0.8f
            )
        }
        drawRect(brush)
    }
}

/**
 * Pierścień odległości do manewru: zamyka się płynnie (sprężyna), świeci poświatą, ma jasną „głowicę”
 * na końcu łuku, a tuż przed manewrem ([urgent]) poświata pulsuje.
 */
@Composable
fun CockpitTurnRing(frac: Float, urgent: Boolean, stroke: Dp, modifier: Modifier = Modifier) {
    val anim = animateFloatAsState(
        targetValue = frac.coerceIn(0f, 1f),
        animationSpec = motionSpring(follow = true), label = "turnRing"
    )
    val pulse: State<Float>? = if (urgent) {
        rememberInfiniteTransition(label = "turnRingPulse").animateFloat(
            initialValue = 0.35f, targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(520), RepeatMode.Reverse), label = "turnRingPulseValue"
        )
    } else null
    Canvas(modifier = modifier) {
        val sw = stroke.toPx()
        val f = anim.value
        val p = pulse?.value ?: 1f
        val tl = Offset(sw / 2f, sw / 2f)
        val sz = Size(size.width - sw, size.height - sw)
        // Tor z rowkiem pośrodku
        drawArc(Cockpit.Inset, 0f, 360f, false, tl, sz, style = Stroke(sw))
        drawArc(Color.Black.copy(alpha = 0.35f), 0f, 360f, false, tl, sz, style = Stroke(sw * 0.3f))
        if (f > 0.002f) {
            val sweep = 360f * f
            // Poświata: trzy coraz szersze i słabsze warstwy
            for (i in 3 downTo 1) {
                drawArc(Cockpit.Accent.copy(alpha = 0.07f * p * (4 - i)), -90f, sweep, false, tl, sz,
                    style = Stroke(sw + i * 5.dp.toPx(), cap = StrokeCap.Round))
            }
            drawArc(Cockpit.Accent, -90f, sweep, false, tl, sz, style = Stroke(sw, cap = StrokeCap.Round))
            // Odblask: wąski jasny pasek, łuk wygląda jak świecąca rurka
            drawArc(Color.White.copy(alpha = 0.28f), -90f, sweep, false, tl, sz,
                style = Stroke(sw * 0.28f, cap = StrokeCap.Round))
            // Głowica na końcu łuku
            val ang = Math.toRadians((-90f + sweep).toDouble())
            val rr = sz.width / 2f
            val head = Offset(size.width / 2f + rr * cos(ang).toFloat(), size.height / 2f + rr * sin(ang).toFloat())
            drawCircle(Cockpit.Accent.copy(alpha = 0.30f * p), sw * 1.25f, head)
            drawCircle(Color.White, sw * 0.32f, head)
        }
    }
}

/**
 * Prędkościomierz Cockpit: ta sama geometria co dotąd (łuk 240°), ale wskazanie dochodzi płynnie (sprężyna),
 * łuk ma poświatę, odblask i jasną głowicę, a tor jest podzielony nacięciami co 20 km/h.
 * Biała kreska to ograniczenie prędkości, część powyżej ograniczenia jest czerwona.
 */
@Composable
fun CockpitSpeedGauge(
    speedKmh: Int?,
    limit: Int?,
    modifier: Modifier = Modifier,
    strokeDp: Float = 10f,      // grubość łuku
    centerFrac: Float = 0.58f   // wysokość środka łuku (ułamek wysokości); 0,5 = środek kwadratowej tarczy
) {
    val scale = if ((speedKmh ?: 0) > 150) 220f else 160f
    val anim = animateFloatAsState(
        targetValue = (speedKmh ?: 0).toFloat(),
        animationSpec = motionSpring(follow = true), label = "speedGauge"
    )
    Canvas(modifier = modifier) {
        val stroke = strokeDp.dp.toPx()
        val r = minOf(size.width / 2f, size.height * 0.62f) - stroke
        val cx = size.width / 2f
        val cy = size.height * centerFrac
        val topLeft = Offset(cx - r, cy - r)
        val arcSize = Size(r * 2f, r * 2f)
        fun sweepFor(v: Float): Float = 240f * (v / scale).coerceIn(0f, 1f)
        fun polar(angDeg: Float, radius: Float): Offset {
            val a = Math.toRadians(angDeg.toDouble())
            return Offset(cx + radius * cos(a).toFloat(), cy + radius * sin(a).toFloat())
        }
        // Styl Bursztyn: łuk z ząbkami jak w obrotomierzu (ta sama geometria 240°, ta sama skala i limit)
        if (CockpitMode.amber) {
            val v = anim.value
            val lim = limit?.toFloat()
            val n = 40
            val lit = Cockpit.Accent
            for (i in 0..n) {
                val f = i / n.toFloat()
                val value = f * scale
                val major = i % 5 == 0
                val a = 150f + 240f * f
                val outer = polar(a, r + stroke * 0.75f)
                val inner = polar(a, r - stroke * (if (major) 1.35f else 0.85f))
                val beyond = lim != null && value > lim
                val on = value <= v
                // Skala neutralna (szare kreski); kolor tylko na wypełnionej części, a przejście w czerwień jest płynne
                // na ostatnich 8 km/h przed limitem, więc czerwień ma znaczenie ostrzeżenia i nie świeci przy 0 km/h
                val toDanger = if (lim == null) 0f else ((value - (lim - 8f)) / 8f).coerceIn(0f, 1f)
                val color = when {
                    on -> androidx.compose.ui.graphics.lerp(lit, Cockpit.Danger, toDanger)
                    beyond -> Cockpit.Danger.copy(alpha = 0.12f)
                    else -> Cockpit.Inset
                }
                if (on) {
                    drawLine(color.copy(alpha = 0.22f), inner, outer, strokeWidth = (if (major) 7f else 5.5f).dp.toPx(), cap = StrokeCap.Round)
                }
                drawLine(color, inner, outer, strokeWidth = (if (major) 3.6f else 2.6f).dp.toPx(), cap = StrokeCap.Round)
            }
            if (lim != null) {
                val a = 150f + sweepFor(lim)
                drawLine(Color.White, polar(a, r - stroke * 1.7f), polar(a, r + stroke * 1.0f),
                    strokeWidth = 3.dp.toPx(), cap = StrokeCap.Round)
            }
            return@Canvas
        }
        // Tor z rowkiem pośrodku
        drawArc(Cockpit.Inset, 150f, 240f, false, topLeft, arcSize, style = Stroke(stroke, cap = StrokeCap.Round))
        drawArc(Color.Black.copy(alpha = 0.30f), 150f, 240f, false, topLeft, arcSize,
            style = Stroke(stroke * 0.3f, cap = StrokeCap.Round))

        // Strefa powyżej ograniczenia prędkości: słaba czerwona poświata na torze
        if (limit != null) {
            val ls = sweepFor(limit.toFloat())
            if (ls < 239f) {
                drawArc(Cockpit.Danger.copy(alpha = 0.10f), 150f + ls, 240f - ls, false, topLeft, arcSize,
                    style = Stroke(stroke, cap = StrokeCap.Butt))
            }
        }

        val v = anim.value
        val vSweep = sweepFor(v)
        if (v > 0.5f) {
            val lim = limit?.toFloat()
            val over = lim != null && v > lim
            val headColor = if (over) Cockpit.Danger else Cockpit.Accent
            for (i in 3 downTo 1) {
                drawArc(headColor.copy(alpha = 0.06f * (4 - i)), 150f, vSweep, false, topLeft, arcSize,
                    style = Stroke(stroke + i * 4.dp.toPx(), cap = StrokeCap.Round))
            }
            if (over && lim != null) {
                val limSweep = sweepFor(lim)
                drawArc(Cockpit.Accent, 150f, limSweep, false, topLeft, arcSize, style = Stroke(stroke, cap = StrokeCap.Round))
                drawArc(Cockpit.Danger, 150f + limSweep, vSweep - limSweep, false, topLeft, arcSize,
                    style = Stroke(stroke, cap = StrokeCap.Round))
            } else {
                drawArc(Cockpit.Accent, 150f, vSweep, false, topLeft, arcSize, style = Stroke(stroke, cap = StrokeCap.Round))
            }
            drawArc(Color.White.copy(alpha = 0.26f), 150f, vSweep, false, topLeft, arcSize,
                style = Stroke(stroke * 0.26f, cap = StrokeCap.Round))
            val head = polar(150f + vSweep, r)
            drawCircle(headColor.copy(alpha = 0.32f), stroke * 1.15f, head)
            drawCircle(Color.White, stroke * 0.30f, head)
        }
        // Nacięcia co 20 km/h
        var t = 20f
        while (t < scale) {
            val a = 150f + sweepFor(t)
            drawLine(Cockpit.Panel.copy(alpha = 0.85f), polar(a, r - stroke * 0.5f), polar(a, r + stroke * 0.5f),
                strokeWidth = 1.5.dp.toPx())
            t += 20f
        }
        // Ograniczenie prędkości: biała kreska z miękką otoczką
        if (limit != null) {
            val a = 150f + sweepFor(limit.toFloat())
            val inner = polar(a, r - stroke * 1.4f)
            val outer = polar(a, r + stroke * 0.8f)
            drawLine(Color.White.copy(alpha = 0.22f), inner, outer, strokeWidth = 7.dp.toPx(), cap = StrokeCap.Round)
            drawLine(Color.White, inner, outer, strokeWidth = 3.dp.toPx(), cap = StrokeCap.Round)
        }
    }
}

/**
 * Reakcja przycisku na dotyk: po wciśnięciu lekko się „zapada”, po puszczeniu odskakuje na sprężynie.
 * Skala jest czytana tylko w fazie rysowania (graphicsLayer), więc dotyk nie wywołuje ponownego składania.
 */
fun Modifier.pressScale(source: MutableInteractionSource, pressed: Float = 0.9f): Modifier =
    this.then(PressScaleElement(source, pressed))

// Modifier.Node zamiast composed{}: composed wyłącza pomijanie rekompozycji i alokuje stan w każdym wierszu listy
private data class PressScaleElement(
    val source: MutableInteractionSource,
    val pressed: Float
) : androidx.compose.ui.node.ModifierNodeElement<PressScaleNode>() {
    override fun create() = PressScaleNode(source, pressed)
    override fun update(node: PressScaleNode) = node.update(source, pressed)
}

private class PressScaleNode(
    private var source: MutableInteractionSource,
    private var pressed: Float
) : Modifier.Node(), androidx.compose.ui.node.DrawModifierNode {
    private val scale = Animatable(1f)
    private var job: kotlinx.coroutines.Job? = null

    override fun onAttach() = listen()

    override fun onDetach() {
        job?.cancel()
        job = null
    }

    fun update(newSource: MutableInteractionSource, newPressed: Float) {
        pressed = newPressed
        if (newSource !== source) {
            source = newSource
            listen()
        }
    }

    private fun listen() {
        job?.cancel()
        job = coroutineScope.launch {
            source.interactions.collect { interaction ->
                when (interaction) {
                    is PressInteraction.Press -> launch {
                        scale.animateTo(pressed, spring(dampingRatio = 0.6f, stiffness = 900f)) { invalidateDrawNow() }
                    }
                    is PressInteraction.Release, is PressInteraction.Cancel -> launch {
                        scale.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = 500f)) { invalidateDrawNow() }
                    }
                }
            }
        }
    }

    private fun invalidateDrawNow() = invalidateDraw()

    // Skala czytana tylko w fazie rysowania: dotyk nie wywołuje ponownego składania
    override fun androidx.compose.ui.graphics.drawscope.ContentDrawScope.draw() {
        val s = scale.value
        withTransform({ scale(s, s, pivot = center) }) {
            this@draw.drawContent()
        }
    }
}

/**
 * Światło krawędzi ekranu: przed skrętem rozświetla się krawędź od strony skrętu (cały ekran, nie tylko karta),
 * a przy mocnym przekroczeniu prędkości pulsują na czerwono obie krawędzie.
 * Moce ([turnPower], [dangerPower]) są czytane tylko w fazie rysowania. Dotyk przechodzi przez efekt bez zmian.
 */
fun Modifier.cockpitEdgeLight(
    side: Int,
    accent: Color,
    danger: Color,
    turnPower: () -> Float,
    dangerPower: () -> Float
): Modifier = drawBehind {
    val t = turnPower().coerceIn(0f, 1f)
    if (t > 0.01f && side != 0) {
        val w = size.width * 0.22f
        if (side > 0) {
            drawRect(
                Brush.horizontalGradient(listOf(Color.Transparent, accent.copy(alpha = 0.42f * t)),
                    startX = size.width - w, endX = size.width),
                topLeft = Offset(size.width - w, 0f), size = Size(w, size.height)
            )
        } else {
            drawRect(
                Brush.horizontalGradient(listOf(accent.copy(alpha = 0.42f * t), Color.Transparent),
                    startX = 0f, endX = w),
                topLeft = Offset(0f, 0f), size = Size(w, size.height)
            )
        }
    }
    val d = dangerPower().coerceIn(0f, 1f)
    if (d > 0.01f) {
        // Jasny wygląd: wąski, delikatny pas przy krawędzi (szeroka poświata dawała różową mgłę na bieli)
        val light = CockpitMode.light
        // Wąski i delikatny pas: ostrzega, ale nie zalewa ekranu czerwienią (na motocyklu liczy się czytelność mapy)
        val w = size.width * (if (light) 0.06f else 0.09f)
        val a = (if (light) 0.28f else 0.32f) * d
        drawRect(
            Brush.horizontalGradient(listOf(danger.copy(alpha = a), Color.Transparent), startX = 0f, endX = w),
            topLeft = Offset(0f, 0f), size = Size(w, size.height)
        )
        drawRect(
            Brush.horizontalGradient(listOf(Color.Transparent, danger.copy(alpha = a)),
                startX = size.width - w, endX = size.width),
            topLeft = Offset(size.width - w, 0f), size = Size(w, size.height)
        )
    }
}

/**
 * Pasek postępu trasy przy górnej krawędzi dolnego panelu: wypełnia się z przejechanym dystansem,
 * ma jasną głowicę z poświatą. Rysowany tuż pod krawędzią (z odsunięciem od zaokrąglonych rogów).
 */
fun Modifier.cockpitTripLine(inset: Dp = 28.dp, fraction: () -> Float): Modifier = drawBehind {
    val f = fraction().coerceIn(0f, 1f)
    val x0 = inset.toPx()
    val x1 = size.width - x0
    val h = 3.dp.toPx()
    val y = 4.dp.toPx()
    if (x1 <= x0) return@drawBehind
    drawRoundRect(Color.White.copy(alpha = 0.08f), Offset(x0, y - h / 2f), Size(x1 - x0, h), CornerRadius(h))
    if (f > 0.002f) {
        val xe = x0 + (x1 - x0) * f
        drawRoundRect(Cockpit.Accent.copy(alpha = 0.9f), Offset(x0, y - h / 2f), Size(xe - x0, h), CornerRadius(h))
        drawCircle(Cockpit.Accent.copy(alpha = 0.35f), 6.dp.toPx(), Offset(xe, y))
        drawCircle(Color.White, 2.dp.toPx(), Offset(xe, y))
    }
}