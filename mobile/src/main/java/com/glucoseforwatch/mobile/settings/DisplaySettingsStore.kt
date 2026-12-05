package com.glucoseforwatch.mobile.settings

import android.content.Context
import com.glucoseforwatch.core.model.GlucoseDisplayUnit

/** Plain prefs for display options (not encrypted — no secrets). */
class DisplaySettingsStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadGlucoseDisplayUnit(): GlucoseDisplayUnit =
        GlucoseDisplayUnit.fromStorage(prefs.getString(KEY_GLUCOSE_DISPLAY_UNIT, null))

    fun saveGlucoseDisplayUnit(unit: GlucoseDisplayUnit) {
        prefs.edit().putString(KEY_GLUCOSE_DISPLAY_UNIT, unit.name).apply()
    }

    fun loadAppearanceMode(): AppearanceMode = AppearanceMode.fromStorage(prefs.getString(KEY_APPEARANCE_MODE, null))

    fun saveAppearanceMode(mode: AppearanceMode) {
        prefs.edit().putString(KEY_APPEARANCE_MODE, mode.name).apply()
    }

    companion object {
        private const val PREFS_NAME = "widget_g7_display_settings"
        private const val KEY_GLUCOSE_DISPLAY_UNIT = "glucose_display_unit"
        private const val KEY_APPEARANCE_MODE = "appearance_mode"
    }
}

/** Light / dark choice of the phone app; light by default (the phone theme is not followed). */
enum class AppearanceMode {
    LIGHT,
    DARK,
    ;

    companion object {
        fun fromStorage(value: String?): AppearanceMode = entries.firstOrNull { it.name == value } ?: LIGHT
    }
}
