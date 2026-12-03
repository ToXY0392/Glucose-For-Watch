package com.glucoseforwatch.mobile.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/**
 * Phone chrome palette "Menthe & Citron" (Material 3 light).
 * Aligned with [Theme.GlucoseForWatch.Phone] and the `gfw_*` XML colors.
 * Glucose values never use these colors: they go through GlucoseRangeResolver.
 */
internal val ToxyPhoneColorScheme =
    lightColorScheme(
        primary = GlassPalette.Accent,
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFE3F0E6),
        onPrimaryContainer = GlassPalette.Ink,
        secondary = Color(0xFF3F5B4A),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = GlassPalette.Lemon,
        onSecondaryContainer = GlassPalette.Ink,
        tertiary = Color(0xFF6E5E1C),
        onTertiary = Color(0xFFFFFFFF),
        background = Color(0xFFF1EFD9),
        onBackground = GlassPalette.Ink,
        surface = Color(0xFFFFFFFF),
        onSurface = GlassPalette.Ink,
        surfaceVariant = Color(0xFFEAF0E2),
        onSurfaceVariant = GlassPalette.InkSecondary,
        outline = Color(0xFFC6D0C2),
        outlineVariant = Color(0xFFDCE3D6),
        error = Color(0xFFBE504C),
        onError = Color(0xFFFFFFFF),
        errorContainer = Color(0xFFF9EBEA),
        onErrorContainer = Color(0xFFBE504C),
        surfaceContainer = Color(0xFFEFF3E8),
        surfaceContainerLow = Color(0xFFF6F7EF),
        surfaceContainerHigh = Color(0xFFE6EDE0),
    )

/**
 * Dark twin of [ToxyPhoneColorScheme] (Dexcom Share login screen), built from the validated dark
 * mockup colors: ground #121412, text #E6E1E5 / #CAC4D0, green #5BB974, red #F28B82. No purple.
 */
internal val ToxyPhoneDarkColorScheme =
    darkColorScheme(
        primary = Color(0xFF5BB974),
        onPrimary = Color(0xFF121412),
        primaryContainer = Color(0xFF1F3A26),
        onPrimaryContainer = Color(0xFFE6E1E5),
        secondary = Color(0xFFB6CCBC),
        onSecondary = Color(0xFF121412),
        secondaryContainer = Color(0xFF4A3F10),
        onSecondaryContainer = Color(0xFFE6E1E5),
        tertiary = Color(0xFFD9C27A),
        onTertiary = Color(0xFF121412),
        background = Color(0xFF121412),
        onBackground = Color(0xFFE6E1E5),
        surface = Color(0xFF1E201E),
        onSurface = Color(0xFFE6E1E5),
        surfaceVariant = Color(0xFF2E322E),
        onSurfaceVariant = Color(0xFFCAC4D0),
        outline = Color(0xFF5C625C),
        outlineVariant = Color(0xFF3A3F3A),
        error = Color(0xFFF28B82),
        onError = Color(0xFF121412),
        errorContainer = Color(0xFF3B1F1D),
        onErrorContainer = Color(0xFFF28B82),
        surfaceContainer = Color(0xFF232623),
        surfaceContainerLow = Color(0xFF1A1C1A),
        surfaceContainerHigh = Color(0xFF2A2D2A),
    )
