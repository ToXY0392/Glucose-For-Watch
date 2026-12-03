package com.glucoseforwatch.mobile.ui

import android.content.Context
import com.glucoseforwatch.core.model.GlucoseDisplayUnit
import com.glucoseforwatch.mobile.battery.BatteryOptimizationHelper
import com.glucoseforwatch.mobile.settings.AppSettingsStore
import com.glucoseforwatch.mobile.settings.DisplaySettingsStore
import com.glucoseforwatch.mobile.watch.ConnectedWatchNode
import com.glucoseforwatch.mobile.watch.WatchConnectionRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Settings drawer (validated mockup v100): Montre, Unité, Arrière-plan, Dexcom Share, À propos. */
data class SettingsDrawerUiState(
    val watches: List<ConnectedWatchNode>,
    val selectedWatchId: String,
    val watchSummary: String,
    val watchConnected: Boolean,
    val unit: GlucoseDisplayUnit,
    val autoSendEnabled: Boolean,
    val batteryUnrestricted: Boolean,
    val dexcomConnected: Boolean,
    val dexcomUsername: String,
) {
    val unitLabel: String
        get() = if (unit == GlucoseDisplayUnit.MMOL_L) "mmol/L" else "mg/dL"

    val backgroundSummary: String
        get() = if (autoSendEnabled) "Envoi automatique activé" else "Envoi automatique désactivé"

    val dexcomSummary: String
        get() = if (dexcomConnected) "Connecté" else "Non connecté"

    companion object {
        fun of(
            watches: List<ConnectedWatchNode>,
            selectedWatchId: String,
            selectedWatchName: String,
            unit: GlucoseDisplayUnit,
            autoSendEnabled: Boolean,
            batteryUnrestricted: Boolean,
            dexcomUsername: String,
            dexcomConfigured: Boolean,
        ) = SettingsDrawerUiState(
            watches = watches,
            selectedWatchId = selectedWatchId,
            watchSummary = if (watches.isEmpty()) "Non connectée" else "$selectedWatchName · Connectée",
            watchConnected = watches.isNotEmpty(),
            unit = unit,
            autoSendEnabled = autoSendEnabled,
            batteryUnrestricted = batteryUnrestricted,
            dexcomConnected = dexcomConfigured,
            dexcomUsername = if (dexcomConfigured) dexcomUsername else "",
        )
    }
}

/** Reads every drawer setting off the main thread. */
object SettingsDrawerStateLoader {
    suspend fun load(context: Context): SettingsDrawerUiState = withContext(Dispatchers.IO) {
        val appContext = context.applicationContext
        val watch = WatchConnectionRepository(appContext).loadStatus()
        val settings = AppSettingsStore(appContext)
        val dexcom = settings.loadDexcomSettings()
        SettingsDrawerUiState.of(
            watches = watch.connectedWatches,
            selectedWatchId = watch.nodeId,
            selectedWatchName = watch.displayName,
            unit = DisplaySettingsStore(appContext).loadGlucoseDisplayUnit(),
            autoSendEnabled = settings.isActiveSyncEnabled(),
            batteryUnrestricted = BatteryOptimizationHelper(appContext).loadStatus().isProtectedFromOptimization,
            dexcomUsername = dexcom.username,
            dexcomConfigured = dexcom.isConfigured(),
        )
    }
}
