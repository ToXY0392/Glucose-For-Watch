package com.glucoseforwatch.mobile.ui.compose

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glucoseforwatch.mobile.R
import com.glucoseforwatch.mobile.ui.theme.BlePalette
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Android 12+ start screen color (res gfw_intro_start): the intro opens on it, without a jump. */
private val IntroStartColor = androidx.compose.ui.graphics.Color(0xFFFBFBF2)

/** Total length of the intro sequence; the flow moves on a little after it. */
private const val INTRO_DONE_MS = 3_600L

/** Fade of the intro content before the home fades in (same background behind both). */
private const val INTRO_EXIT_MS = 450

/**
 * « Glucose » ink + « For Watch » green → gold (mockup wordmark). The mockup font is Outfit; the app
 * uses the system font until Outfit is bundled.
 */
@Composable
internal fun Wordmark(fontSize: TextUnit, modifier: Modifier = Modifier) {
    val brush = Brush.linearGradient(listOf(BlePalette.WordmarkStart, BlePalette.WordmarkEnd))
    Text(
        buildAnnotatedString {
            withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) { append("Glucose ") }
            withStyle(SpanStyle(fontWeight = FontWeight.Medium, brush = brush)) { append("For Watch") }
        },
        style = TextStyle(fontSize = fontSize, lineHeight = fontSize * 1.2f, letterSpacing = (-0.6).sp),
        color = BlePalette.Ink,
        maxLines = 1,
        modifier = modifier,
    )
}

private const val BRAND_NAME = "Glucose For Watch"

/** [text] with the wordmark gradient on each « For Watch » of « Glucose For Watch » (mockup 2026-12-07). */
@Composable
internal fun withBrandGradient(text: AnnotatedString): AnnotatedString {
    val brush = Brush.linearGradient(listOf(BlePalette.WordmarkStart, BlePalette.WordmarkEnd))
    return buildAnnotatedString {
        append(text)
        var start = text.text.indexOf(BRAND_NAME)
        while (start >= 0) {
            addStyle(SpanStyle(brush = brush), start + "Glucose ".length, start + BRAND_NAME.length)
            start = text.text.indexOf(BRAND_NAME, start + BRAND_NAME.length)
        }
    }
}

@Composable
internal fun brandText(text: String): AnnotatedString = withBrandGradient(AnnotatedString(text))

/**
 * Intro (validated mockup seq 277): the tile pops, the G traces itself, the name and the tagline
 * rise, then the green → gold outline runs around the tile as the loading cue. Played once; a tap or the end of the sequence calls [onDone].
 */
@Composable
fun IntroScreen(
    onDone: () -> Unit,
    motionEnabled: Boolean = true,
    /** False when the caller cross-fades the intro itself (home): [onDone] then comes at once. */
    fadeOut: Boolean = true,
) {
    val motion = rememberHomeMotion(motionEnabled)
    val latestOnDone by rememberUpdatedState(onDone)
    val draw = remember { Animatable(if (motion) 0f else 1f) }
    val bar = remember { Animatable(if (motion) 0f else 1f) }
    val backdrop = remember { Animatable(if (motion) 0f else 1f) }
    // Content fades out (logo, name, bar), the background stays: the home then fades in on the same background.
    val shown = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()
    var leaving by remember { mutableStateOf(false) }
    val leave: suspend () -> Unit = {
        if (!leaving) {
            leaving = true
            if (motion && fadeOut) shown.animateTo(0f, tween(INTRO_EXIT_MS, easing = GlassEasing))
            latestOnDone()
        }
    }
    LaunchedEffect(motion) {
        if (motion) {
            launch { backdrop.animateTo(1f, tween(600, easing = GlassEasing)) }
            launch {
                delay(350)
                draw.animateTo(1f, tween(1100, easing = CubicBezierEasing(0.6f, 0f, 0.2f, 1f)))
            }
            launch {
                delay(1500)
                bar.animateTo(1f, tween(1300, easing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)))
            }
        }
        delay(if (motion) INTRO_DONE_MS - (if (fadeOut) INTRO_EXIT_MS else 0) else 1_500L)
        leave()
    }
    val introDescription = stringResource(R.string.intro_description)
    MotionScope(motion) {
        Box(

            modifier =
                Modifier
                    .fillMaxSize()
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, role = Role.Button) { scope.launch { leave() } }
                    .semantics { contentDescription = introDescription },
        ) {
            // Starts on the flat warm white of the Android start screen, the gradient fades in over it.
            Box(Modifier.fillMaxSize().background(IntroStartColor))
            BleBackground(Modifier.graphicsLayer { alpha = backdrop.value })
            Box(Modifier.fillMaxSize().graphicsLayer { alpha = shown.value; val s = 0.96f + 0.04f * shown.value; scaleX = s; scaleY = s }) {
            Column(
                modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(28.dp, Alignment.CenterVertically),
            ) {
                GSignalLogo(
                    size = 132.dp,
                    drawProgress = { draw.value },
                    outlineProgress = { bar.value },
                    modifier = Modifier.enter(100, Entrance.POP).shadow(20.dp, androidx.compose.foundation.shape.RoundedCornerShape(34.dp), ambientColor = BlePalette.Shadow, spotColor = BlePalette.ShadowSpot),
                )
                Wordmark(32.sp, Modifier.enter(1150))
                Text(
                    stringResource(R.string.onboarding_welcome_title),
                    style = TextStyle(fontSize = 16.sp, lineHeight = 24.sp),
                    color = BlePalette.InkSecondary,
                    modifier = Modifier.padding(top = 0.dp).enter(1350),
                )
            }
            }
        }
    }
}
