package com.glucoseforwatch.mobile.ui

import android.content.Context
import com.glucoseforwatch.core.model.GlucoseDisplayUnit
import com.glucoseforwatch.mobile.battery.BatteryOptimizationHelper
import com.glucoseforwatch.mobile.ble.CompanionSensorStore
import com.glucoseforwatch.mobile.settings.AppSettingsStore
import com.glucoseforwatch.mobile.settings.AppearanceMode
import com.glucoseforwatch.mobile.settings.DisplaySettingsStore
import com.glucoseforwatch.mobile.watch.ConnectedWatchNode
import com.glucoseforwatch.mobile.watch.WatchConnectionRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Settings drawer (validated mockup v100 + dark seq 122, seq 277 order): Capteur, Montre, Unité, Arrière-plan, Apparence, Dexcom Share, À propos. */
data class SettingsDrawerUiState(
    val watches: List<ConnectedWatchNode>,
    val selectedWatchId: String,
    val watchSummary: String,
    val watchConnected: Boolean,
    val unit: GlucoseDisplayUnit,
    val appearance: AppearanceMode,
    val autoSendEnabled: Boolean,
    val batteryUnrestricted: Boolean,
    val dexcomConnected: Boolean,
    val dexcomUsername: String,
    /** Sensor in use (companion mode), null before the Dexcom app connected to one. */
    val sensorName: String? = null,
    /** Same state as the home sensor card: true only while readings arrive (not when only remembered). */
    val sensorConnected: Boolean = false,
) {
    val sensorSummary: String
        get() = sensorName?.let { "${BleHomeStateMapper.sensorTitle(it)} · N° $it" } ?: "Aucun capteur"

    val unitLabel: String
        get() = if (unit == GlucoseDisplayUnit.MMOL_L) "mmol/L" else "mg/dL"

    val appearanceLabel: String
        get() = appearance.label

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
            appearance: AppearanceMode,
            autoSendEnabled: Boolean,
            batteryUnrestricted: Boolean,
            dexcomUsername: String,
            dexcomConfigured: Boolean,
            sensorName: String? = null,
        ) = SettingsDrawerUiState(
            watches = watches,
            selectedWatchId = selectedWatchId,
            watchSummary = if (watches.isEmpty()) "Non connectée" else "$selectedWatchName · Connectée",
            watchConnected = watches.isNotEmpty(),
            unit = unit,
            appearance = appearance,
            autoSendEnabled = autoSendEnabled,
            batteryUnrestricted = batteryUnrestricted,
            dexcomConnected = dexcomConfigured,
            dexcomUsername = if (dexcomConfigured) dexcomUsername else "",
            sensorName = sensorName,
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
            appearance = DisplaySettingsStore(appContext).loadAppearanceMode(),
            autoSendEnabled = settings.isActiveSyncEnabled(),
            batteryUnrestricted = BatteryOptimizationHelper(appContext).loadStatus().isProtectedFromOptimization,
            dexcomUsername = dexcom.username,
            dexcomConfigured = dexcom.isConfigured(),
            sensorName = CompanionSensorStore(appContext).load().sensorName,
        )
    }
}

/** Segment label of the Apparence picker. */
val AppearanceMode.label: String
    get() =
        when (this) {
            AppearanceMode.LIGHT -> "Clair"
            AppearanceMode.DARK -> "Sombre"
        }
