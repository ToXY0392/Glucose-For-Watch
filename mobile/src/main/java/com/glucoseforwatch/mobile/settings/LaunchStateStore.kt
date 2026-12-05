package com.glucoseforwatch.mobile.settings

import android.content.Context

/** Tracks first-run completion: Dexcom entry (release) and the Bluetooth-first flow (debug). */
class LaunchStateStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun hasCompletedDexcomEntry(): Boolean = prefs.getBoolean(KEY_DEXCOM_ENTRY_DONE, false)

    fun markDexcomEntryCompleted() {
        prefs.edit().putBoolean(KEY_DEXCOM_ENTRY_DONE, true).apply()
    }

    fun resetDexcomEntry() {
        prefs.edit().putBoolean(KEY_DEXCOM_ENTRY_DONE, false).apply()
    }

    fun hasCompletedOnboarding(): Boolean = prefs.getBoolean(KEY_ONBOARDING_DONE, false)

    fun markOnboardingCompleted() {
        prefs.edit().putBoolean(KEY_ONBOARDING_DONE, true).apply()
    }

    companion object {
        private const val PREFS_NAME = "widget_g7_launch_state"
        private const val KEY_DEXCOM_ENTRY_DONE = "dexcom_entry_done"
        private const val KEY_ONBOARDING_DONE = "onboarding_done"
    }
}
