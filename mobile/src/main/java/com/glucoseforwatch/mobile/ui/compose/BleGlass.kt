package com.glucoseforwatch.mobile.ui.compose

import android.provider.Settings
import androidx.annotation.DrawableRes
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glucoseforwatch.mobile.ui.theme.BlePalette

/** Roboto medium 14/20 of the mockup buttons (Roboto is Android's default family). */
private val ButtonLabelStyle =
    TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp,
    )

/**
 * Fixed green → warm white → yellow background with two soft halos, no motion.
 * The gradient spans 125 % of the height (mockup: `background-size: 100% 125%`).
 */
@Composable
internal fun BleBackground(modifier: Modifier = Modifier) {
    val stops = BlePalette.BackgroundStops
    val haloGreen = BlePalette.HaloGreen
    val haloYellow = BlePalette.HaloYellow
    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(
            brush =
                Brush.verticalGradient(
                    *stops.toTypedArray(),
                    startY = 0f,
                    endY = size.height * 1.25f,
                ),
        )
        // Mockup frame is 390 px wide: halos sit at the same place relative to the width.
        val unit = size.width / 390f
        drawHalo(
            color = haloGreen,
            alpha = 0.6f,
            center = Offset(60f * unit, 70f * unit),
            radius = 190f * unit,
        )
        drawHalo(
            color = haloYellow,
            alpha = 0.6f,
            center = Offset(size.width - 50f * unit, size.height - 60f * unit),
            radius = 190f * unit,
        )
    }
}

/** Light 12 dp glow around cards and buttons (mockup 2026-12-07: grey in light mode, white in dark mode). */
internal fun Modifier.glow(shape: Shape, color: Color): Modifier = dropShadow(shape, Shadow(radius = 12.dp, color = color))

/** White glass card: white 92 %, 1.5 dp white rim, light glow, soft shadow. */
@Composable
internal fun WhiteGlassCard(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier =
            modifier
                .glow(shape, BlePalette.Glow)
                .shadow(12.dp, shape, ambientColor = BlePalette.Shadow, spotColor = BlePalette.ShadowSpot)
                .background(BlePalette.Glass, shape)
                .border(1.5.dp, BlePalette.Rim, shape),
        content = content,
    )
}

/**
 * Pill action button styled like the cards: white rim, glow, transparent fill, grey label (never black).
 * [inCard]: a button inside a white card (Sync) gets a grey outline and no glow, else it would vanish.
 */
@Composable
internal fun WhiteActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    @DrawableRes icon: Int? = null,
    iconTint: Color? = null,
    iconModifier: Modifier = Modifier,
    inCard: Boolean = false,
) {
    val interaction = remember { MutableInteractionSource() }
    Button(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interaction,
        modifier =
            modifier
                .pressScale(interaction)
                .heightIn(min = 44.dp)
                .then(if (inCard) Modifier else Modifier.glow(CircleShape, BlePalette.Glow))
                .background(BlePalette.Fill, CircleShape),
        shape = CircleShape,
        colors =
            ButtonDefaults.buttonColors(
                containerColor = Color.Transparent,
                contentColor = BlePalette.Icon,
                disabledContainerColor = Color.Transparent,
                disabledContentColor = BlePalette.Icon.copy(alpha = 0.38f),
            ),
        border = BorderStroke(1.5.dp, if (inCard) BlePalette.Icon else BlePalette.Rim),
        contentPadding = PaddingValues(horizontal = 24.dp),
    ) {
        if (icon != null) {
            Icon(
                painterResource(icon),
                contentDescription = null,
                tint = iconTint ?: LocalContentColor.current,
                modifier = iconModifier.size(18.dp),
            )
            Spacer(Modifier.size(8.dp))
        }
        Text(text, style = ButtonLabelStyle)
    }
}

/** Round 48 dp glass bubble holding an icon button (menu, back). */
@Composable
internal fun GlassIconBubble(
    @DrawableRes icon: Int,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = BlePalette.Icon,
) {
    val interaction = remember { MutableInteractionSource() }
    IconButton(
        onClick = onClick,
        interactionSource = interaction,
        modifier =
            modifier
                .pressScale(interaction)
                .size(48.dp)
                .shadow(8.dp, CircleShape, ambientColor = BlePalette.Shadow, spotColor = BlePalette.ShadowSpot)
                .background(BlePalette.Fill, CircleShape)
                .border(1.dp, BlePalette.BubbleStroke, CircleShape),
    ) {
        Icon(painterResource(icon), contentDescription = contentDescription, tint = tint)
    }
}

/** 72 dp white disc with a 1.5 dp green (connected) or red (not connected) outline. */
@Composable
internal fun StatusPastille(
    @DrawableRes icon: Int,
    connected: Boolean,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier =
            modifier
                .size(72.dp)
                .background(BlePalette.Fill, CircleShape)
                .border(1.5.dp, if (connected) BlePalette.Connected else BlePalette.Disconnected, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(painterResource(icon), contentDescription = null, tint = BlePalette.Icon, modifier = Modifier.size(36.dp))
    }
}

/** Shared easing of the motion: fast start, soft landing. */
internal val GlassEasing = CubicBezierEasing(0.2f, 0.8f, 0.2f, 1f)

/**
 * Motion is off in Studio previews, in snapshot exports ([enabled] = false) and when the
 * user removed animations (Accessibility or Developer options: animator scale 0).
 */
@Composable
internal fun rememberHomeMotion(enabled: Boolean): Boolean {
    val inspection = LocalInspectionMode.current
    val context = LocalContext.current
    return remember(enabled, inspection, context) {
        val animatorScale =
            runCatching {
                Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
            }.getOrDefault(1f)
        enabled && !inspection && animatorScale > 0f
    }
}

/** Soft blurred-looking disc: the color fades to transparent towards [radius]. */
internal fun DrawScope.drawHalo(color: Color, alpha: Float, center: Offset, radius: Float) {
    drawCircle(
        brush =
            Brush.radialGradient(
                colors = listOf(color.copy(alpha = alpha), color.copy(alpha = alpha * 0.45f), color.copy(alpha = 0f)),
                center = center,
                radius = radius,
            ),
        radius = radius,
        center = center,
    )
}
