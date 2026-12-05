package com.glucoseforwatch.mobile.ui.theme

import android.graphics.Color as AndroidColor
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.glucoseforwatch.mobile.settings.AppearanceMode
import com.glucoseforwatch.mobile.settings.DisplaySettingsStore

/**
 * One set of colors of the validated Bluetooth-first mockup. Chrome only: glucose values
 * keep their AGP colors from GlucoseRangeResolver. Green/red here are connection states.
 */
@Immutable
internal class BleColors(
    /** Background gradient stops, top to bottom, spread over 125 % of the screen height. */
    val backgroundStops: List<Pair<Float, Color>>,
    val haloGreen: Color,
    val haloYellow: Color,
    val glass: Color,
    val glassStroke: Color,
    val bubbleStroke: Color,
    val shadow: Color,
    /** Spot shadow: ink 8 % in light mode, black 35 % in dark mode. */
    val shadowSpot: Color,
    val ink: Color,
    val inkSecondary: Color,
    val connected: Color,
    val disconnected: Color,
    /** Bubbles, buttons and fields (plain white in light mode). */
    val surface: Color,
    val segmentSelected: Color,
    val switchThumb: Color,
    val drawerVeil: Color,
)

/** Light mockup, validated 2026-12-02 (v48 → v116). */
internal val LightBleColors =
    BleColors(
        backgroundStops =
            listOf(
                0.00f to Color(0xFFA6D9A0),
                0.18f to Color(0xFFB9E0AE),
                0.34f to Color(0xFFDDF0D2),
                0.48f to Color(0xFFFBFBF2),
                0.56f to Color(0xFFFFF8DC),
                0.70f to Color(0xFFFFF0A8),
                0.86f to Color(0xFFFFEB8C),
                1.00f to Color(0xFFFFE57A),
            ),
        haloGreen = Color(0xFF8FCF86),
        haloYellow = Color(0xFFFFE066),
        glass = Color(0xEBFFFFFF),
        glassStroke = Color(0xA6FFFFFF),
        bubbleStroke = Color(0xE6FFFFFF),
        shadow = Color(0xFF1D1B20),
        shadowSpot = Color(0x141D1B20),
        ink = Color(0xFF1D1B20),
        inkSecondary = Color(0xFF49454F),
        connected = Color(0xFF34A853),
        disconnected = Color(0xFFD93025),
        surface = Color.White,
        segmentSelected = Color.White,
        switchThumb = Color.White,
        drawerVeil = Color(0x61FFFFFF),
    )

/** Dark mockup, validated 2026-12-03 (seq 121 background, seq 122 full glass). */
internal val DarkBleColors =
    BleColors(
        backgroundStops = listOf(0f to Color(0xFF121412), 1f to Color(0xFF121412)),
        haloGreen = Color(0xFF3A8F3F),
        haloYellow = Color(0xFF9C7A00),
        glass = Color(0x12FFFFFF),
        glassStroke = Color(0x24FFFFFF),
        bubbleStroke = Color(0x29FFFFFF),
        shadow = Color(0xFF000000),
        shadowSpot = Color(0x59000000),
        ink = Color(0xFFE6E1E5),
        inkSecondary = Color(0xFFCAC4D0),
        connected = Color(0xFF5BB974),
        disconnected = Color(0xFFF28B82),
        surface = Color(0x1AFFFFFF),
        segmentSelected = Color(0x3DFFFFFF),
        switchThumb = Color(0xFF121412),
        drawerVeil = Color(0x730C0E0C),
    )

internal val LocalBleColors = staticCompositionLocalOf { LightBleColors }

/** Colors of the current mode; same names as before so call sites stay unchanged. */
internal object BlePalette {
    val BackgroundStops: List<Pair<Float, Color>>
        @Composable @ReadOnlyComposable get() = LocalBleColors.current.backgroundStops
    val HaloGreen: Color
        @Composable @ReadOnlyComposable get() = LocalBleColors.current.haloGreen
    val HaloYellow: Color
        @Composable @ReadOnlyComposable get() = LocalBleColors.current.haloYellow

    val Glass: Color
        @Composable @ReadOnlyComposable get() = LocalBleColors.current.glass
    val GlassStroke: Color
        @Composable @ReadOnlyComposable get() = LocalBleColors.current.glassStroke
    val BubbleStroke: Color
        @Composable @ReadOnlyComposable get() = LocalBleColors.current.bubbleStroke
    val Shadow: Color
        @Composable @ReadOnlyComposable get() = LocalBleColors.current.shadow
    val ShadowSpot: Color
        @Composable @ReadOnlyComposable get() = LocalBleColors.current.shadowSpot
    val Surface: Color
        @Composable @ReadOnlyComposable get() = LocalBleColors.current.surface
    val SegmentSelected: Color
        @Composable @ReadOnlyComposable get() = LocalBleColors.current.segmentSelected
    val SwitchThumb: Color
        @Composable @ReadOnlyComposable get() = LocalBleColors.current.switchThumb
    val DrawerVeil: Color
        @Composable @ReadOnlyComposable get() = LocalBleColors.current.drawerVeil

    val Ink: Color
        @Composable @ReadOnlyComposable get() = LocalBleColors.current.ink
    val InkSecondary: Color
        @Composable @ReadOnlyComposable get() = LocalBleColors.current.inkSecondary

    val Connected: Color
        @Composable @ReadOnlyComposable get() = LocalBleColors.current.connected
    val Disconnected: Color
        @Composable @ReadOnlyComposable get() = LocalBleColors.current.disconnected
}

/** True when the screen must be drawn dark for [mode]. */
internal fun AppearanceMode.isDark(): Boolean = this == AppearanceMode.DARK

/** Transparent system bars with icons readable on the light or dark background. */
internal fun bleSystemBarStyle(dark: Boolean): SystemBarStyle =
    if (dark) {
        SystemBarStyle.dark(AndroidColor.TRANSPARENT)
    } else {
        SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
    }

/** Edge-to-edge + [content] in the saved Clair / Sombre mode (screens that do not switch it live). */
internal fun ComponentActivity.setBleContent(content: @Composable () -> Unit) {
    val mode = DisplaySettingsStore(this).loadAppearanceMode()
    val style = bleSystemBarStyle(mode.isDark())
    enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
    setContent {
        BleTheme(mode) {
            MaterialTheme(colorScheme = if (mode.isDark()) darkColorScheme() else lightColorScheme(), content = content)
        }
    }
}

/** Provides the light or dark mockup colors to [content]. */
@Composable
internal fun BleTheme(
    mode: AppearanceMode,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalBleColors provides if (mode.isDark()) DarkBleColors else LightBleColors,
        content = content,
    )
}
