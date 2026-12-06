package com.glucoseforwatch.mobile.ui.compose

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.glucoseforwatch.mobile.ui.theme.BlePalette
import kotlinx.coroutines.delay

/** Spring-like overshoot of the mockup pop (cubic-bezier(.34,1.56,.64,1)). */
internal val PopEasing = CubicBezierEasing(0.34f, 1.56f, 0.64f, 1f)

/** Whether the screen animates (see [rememberHomeMotion]); off in previews, exports and when animations are removed. */
internal val LocalMotion = compositionLocalOf { false }

/** Hands out the order of each element of a screen so they enter in a wave, 70 ms apart. */
internal class WaveCounter {
    private var next = 0

    fun take(): Int = next++
}

internal val LocalWave = compositionLocalOf<WaveCounter?> { null }

/** One clock (ms, 0 → 5 600) shared by every [PulseRing] of a screen, so all the rings beat together. */
internal val LocalPulseClock = compositionLocalOf<State<Float>?> { null }

/** 5.6 s = 2 green beats (2.8 s) = 4 red beats (1.4 s): the loop never breaks the rhythm. */
private const val PULSE_LOOP_MS = 5_600

/** Gives [content] its own wave, the motion switch and the shared pulse clock. */
@Composable
internal fun MotionScope(motion: Boolean, content: @Composable () -> Unit) {
    val wave = remember { WaveCounter() }
    val clock =
        if (motion) {
            rememberInfiniteTransition(label = "pulse-clock")
                .animateFloat(0f, PULSE_LOOP_MS.toFloat(), infiniteRepeatable(tween(PULSE_LOOP_MS, easing = LinearEasing)), label = "t")
        } else {
            null
        }
    CompositionLocalProvider(LocalMotion provides motion, LocalWave provides wave, LocalPulseClock provides clock, content = content)
}

internal enum class Entrance { RISE, DROP, POP }

/** One-time entrance after [delayMs]: rise (from below), drop (from above) or pop (scale with overshoot). */
@Composable
internal fun Modifier.enter(delayMs: Int, kind: Entrance = Entrance.RISE): Modifier {
    val motion = LocalMotion.current
    val progress = remember { Animatable(if (motion) 0f else 1f) }
    LaunchedEffect(motion) {
        if (!motion) {
            progress.snapTo(1f)
            return@LaunchedEffect
        }
        delay(delayMs.toLong())
        when (kind) {
            Entrance.POP -> progress.animateTo(1f, tween(600, easing = PopEasing))
            else -> progress.animateTo(1f, tween(550, easing = GlassEasing))
        }
    }
    val shift = with(LocalDensity.current) { 14.dp.toPx() }
    return graphicsLayer {
        val p = progress.value
        alpha = p.coerceIn(0f, 1f)
        when (kind) {
            Entrance.RISE -> translationY = (1f - p) * shift
            Entrance.DROP -> translationY = (p - 1f) * shift
            Entrance.POP -> {
                val s = 0.4f + 0.6f * p
                scaleX = s
                scaleY = s
            }
        }
    }
}

/** Next element of the screen wave: rises 70 ms after the previous one. */
@Composable
internal fun Modifier.wave(kind: Entrance = Entrance.RISE): Modifier {
    val counter = LocalWave.current
    val index = remember { counter?.take() ?: 0 }
    return enter(80 + index * 70, kind)
}

/** Buttons: pressed = pushed in (0.96). */
@Composable
internal fun Modifier.pressScale(interaction: InteractionSource): Modifier {
    val pressed by interaction.collectIsPressedAsState()
    val motion = LocalMotion.current
    val scale by animateFloatAsState(if (pressed && motion) 0.96f else 1f, tween(if (pressed) 80 else 200), label = "press")
    return graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/** Slow float (±6 dp, 3.2 s) of the big watch disc. */
@Composable
internal fun Modifier.floating(): Modifier {
    if (!LocalMotion.current) return this
    val t = rememberInfiniteTransition(label = "float")
    val y by t.animateFloat(-1f, 1f, infiniteRepeatable(tween(1600, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "y")
    val shift = with(LocalDensity.current) { 6.dp.toPx() }
    return graphicsLayer { translationY = y * shift }
}

/** Small damped wobble of the watch icon, every 3.6 s (a buzz). */
@Composable
internal fun Modifier.buzz(): Modifier {
    if (!LocalMotion.current) return this
    val t = rememberInfiniteTransition(label = "buzz")
    val angle by t.animateFloat(
        initialValue = 0f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            keyframes {
                durationMillis = 3600
                0f at 0
                -8f at 90
                7f at 180
                -5f at 270
                3f at 360
                0f at 450
            },
        ),
        label = "angle",
    )
    return graphicsLayer { rotationZ = angle }
}

/** Slow heartbeat of the error icon (1.4 s): calls for attention without moving the layout. */
@Composable
internal fun Modifier.beat(): Modifier {
    if (!LocalMotion.current) return this
    val t = rememberInfiniteTransition(label = "beat")
    val s by t.animateFloat(
        initialValue = 1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            keyframes {
                durationMillis = 1400
                1f at 0
                1.15f at 180
                1f at 360
                1.1f at 520
                1f at 700
            },
        ),
        label = "s",
    )
    return graphicsLayer {
        scaleX = s
        scaleY = s
    }
}

/** Turning icon while work runs (sync). */
@Composable
internal fun Modifier.spinning(active: Boolean): Modifier {
    if (!LocalMotion.current || !active) return this
    val t = rememberInfiniteTransition(label = "spin")
    val angle by t.animateFloat(0f, 360f, infiniteRepeatable(tween(1000, easing = LinearEasing)), label = "angle")
    return graphicsLayer { rotationZ = angle }
}

/** Ring that widens and fades around a disc: green every 2.8 s, red every 1.4 s. */
@Composable
internal fun PulseRing(color: Color, periodMs: Int, size: Dp, modifier: Modifier = Modifier) {
    val clock = LocalPulseClock.current ?: return
    Canvas(modifier.size(size)) {
        // Read in the draw phase only: the ring redraws without recomposing the card.
        val p = (clock.value % periodMs) / periodMs
        val r = this.size.minDimension / 2f
        drawCircle(color = color.copy(alpha = 0.55f * (1f - p)), radius = r * (1f + 0.45f * p), style = Stroke(width = 2.dp.toPx()))
    }
}

/** Horizontal shake, replayed each time [key] changes (wrong code). */
@Composable
internal fun Modifier.shake(key: Any?): Modifier {
    val motion = LocalMotion.current
    val offset = remember { Animatable(0f) }
    LaunchedEffect(key) {
        if (!motion || key == null) return@LaunchedEffect
        offset.animateTo(
            0f,
            keyframes {
                durationMillis = 420
                -8f at 60
                8f at 140
                -6f at 220
                4f at 300
                0f at 420
            },
        )
    }
    val unit = with(LocalDensity.current) { 1.dp.toPx() }
    return graphicsLayer { translationX = offset.value * unit }
}

/**
 * G-signal logo (validated mockup seq 277): rounded tile, green → gold outline and a single-stroke
 * G with the same gradient. [drawProgress] traces the G (0 → 1), [outlineProgress] traces the outline
 * around the tile (the intro uses it as its loading cue).
 */
@Composable
internal fun GSignalLogo(
    size: Dp,
    drawProgress: () -> Float = { 1f },
    modifier: Modifier = Modifier,
    outlineProgress: () -> Float = { 1f },
) {
    val tile = BlePalette.LogoTile
    val start = BlePalette.LogoGradientStart
    val end = BlePalette.LogoGradientEnd
    val gPath = remember {
        // Mockup path in a 100-unit box: M67 33 A24 24 0 1 0 74 50 L57 50.
        Path().apply {
            moveTo(67f, 33f)
            arcTo(
                rect = androidx.compose.ui.geometry.Rect(Offset(50f, 50f), 24f),
                startAngleDegrees = -45f,
                sweepAngleDegrees = -315f,
                forceMoveTo = false,
            )
            lineTo(57f, 50f)
        }
    }
    val measure = remember { PathMeasure().apply { setPath(gPath, false) } }
    // Outline in the 100-unit box, starting top-center and running clockwise.
    val outlinePath = remember {
        Path().apply {
            addRoundRect(
                androidx.compose.ui.geometry.RoundRect(
                    left = 3.5f, top = 3.5f, right = 96.5f, bottom = 96.5f,
                    cornerRadius = CornerRadius(24.5f),
                ),
            )
        }
    }
    val outlineMeasure = remember { PathMeasure().apply { setPath(outlinePath, true) } }
    Canvas(modifier.size(size)) {
        val k = this.size.minDimension / 100f
        val brushTile = Brush.linearGradient(listOf(start, end), start = Offset(2f * k, 98f * k), end = Offset(98f * k, 2f * k))
        drawRoundRect(color = tile, topLeft = Offset(2f * k, 2f * k), size = Size(96f * k, 96f * k), cornerRadius = CornerRadius(26f * k))
        val outline = outlineProgress().coerceIn(0f, 1f)
        if (outline >= 1f) {
            drawRoundRect(
                brush = brushTile,
                topLeft = Offset(3.5f * k, 3.5f * k),
                size = Size(93f * k, 93f * k),
                cornerRadius = CornerRadius(24.5f * k),
                style = Stroke(width = 3f * k),
            )
        } else if (outline > 0f) {
            val part = Path()
            outlineMeasure.getSegment(0f, outlineMeasure.length * outline, part, true)
            part.transform(androidx.compose.ui.graphics.Matrix().apply { scale(k, k) })
            drawPath(part, brush = brushTile, style = Stroke(width = 3f * k, cap = StrokeCap.Round))
        }
        val shown = Path()
        measure.getSegment(0f, measure.length * drawProgress().coerceIn(0f, 1f), shown, true)
        val scaled = Path().apply { addPath(shown) }
        scaled.transform(androidx.compose.ui.graphics.Matrix().apply { scale(k, k) })
        drawPath(
            path = scaled,
            brush = Brush.linearGradient(listOf(start, end), start = Offset(26f * k, 74f * k), end = Offset(74f * k, 26f * k)),
            style = Stroke(width = 10f * k, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}

/** Disc with a [PulseRing] behind it, both centered. */
@Composable
internal fun PulsingBox(ringColor: Color?, periodMs: Int, size: Dp, content: @Composable () -> Unit) {
    Box(contentAlignment = Alignment.Center) {
        if (ringColor != null) PulseRing(ringColor, periodMs, size)
        content()
    }
}
