package com.glucoseforwatch.mobile.sync

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.glucoseforwatch.mobile.BuildConfig
import com.glucoseforwatch.mobile.settings.AppSettingsStore

/** Reschedules sync after boot, package update, or clock/timezone change. */
class PhoneBootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        when (intent?.action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED -> {
                val settingsStore = AppSettingsStore(context)
                // Release needs a Share account; debug reads the Bluetooth sensor.
                if (!BuildConfig.DEBUG && !settingsStore.loadDexcomSettings().isConfigured()) {
                    return
                }
                if (settingsStore.isActiveSyncEnabled()) {
                    ActiveGlucoseSyncController.start(context)
                } else {
                    PhoneAutoSyncScheduler.schedule(context)
                }
            }

            else -> Unit
        }
    }
}
