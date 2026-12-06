package com.glucoseforwatch.mobile.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

/** Phone shell: Menthe & Citron chrome (or its dark twin), Plus Jakarta Sans; AGP colors are set per glucose value. */
@Composable
fun GlucoseForWatchTheme(dark: Boolean = false, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (dark) ToxyPhoneDarkColorScheme else ToxyPhoneColorScheme,
        typography = GfwTypography,
    ) {
        NoTouchHighlight(content)
    }
}
