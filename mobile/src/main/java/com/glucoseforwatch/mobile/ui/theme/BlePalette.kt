package com.glucoseforwatch.mobile.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Colors of the validated Bluetooth-first mockup (light only). Chrome only: glucose values
 * keep their AGP colors from GlucoseRangeResolver. Green/red here are connection states.
 */
internal object BlePalette {
    /** Background gradient stops, top to bottom, spread over 125 % of the screen height. */
    val BackgroundStops =
        listOf(
            0.00f to Color(0xFFA6D9A0),
            0.18f to Color(0xFFB9E0AE),
            0.34f to Color(0xFFDDF0D2),
            0.48f to Color(0xFFFBFBF2),
            0.56f to Color(0xFFFFF8DC),
            0.70f to Color(0xFFFFF0A8),
            0.86f to Color(0xFFFFEB8C),
            1.00f to Color(0xFFFFE57A),
        )
    val HaloGreen = Color(0xFF8FCF86)
    val HaloYellow = Color(0xFFFFE066)

    val Glass = Color(0xEBFFFFFF)
    val GlassStroke = Color(0xA6FFFFFF)
    val BubbleStroke = Color(0xE6FFFFFF)
    val Shadow = Color(0xFF1D1B20)

    val Ink = Color(0xFF1D1B20)
    val InkSecondary = Color(0xFF49454F)

    val Connected = Color(0xFF34A853)
    val Disconnected = Color(0xFFD93025)
}
