package com.glucoseforwatch.mobile.ui

import android.content.Context
import android.content.res.Resources
import androidx.annotation.StringRes
import com.glucoseforwatch.core.model.GlucoseDisplayUnit
import com.glucoseforwatch.mobile.R
import com.glucoseforwatch.mobile.battery.BatteryOptimizationHelper
import com.glucoseforwatch.mobile.ble.CompanionSensorStore
import com.glucoseforwatch.mobile.settings.AppSettingsStore
import com.glucoseforwatch.mobile.settings.AppearanceMode
import com.glucoseforwatch.mobile.settings.DisplaySettingsStore
import com.glucoseforwatch.mobile.watch.ConnectedWatchNode
import com.glucoseforwatch.mobile.watch.WatchConnectionRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Réglages page (mockup 2026-12-07): Capteur, Montre, Arrière-plan, Affichage, Dexcom Share, À propos. */
data class SettingsDrawerUiState(
    val watches: List<ConnectedWatchNode>,
    val selectedWatchId: String,
    /** Name of the watch that receives the readings, or « Aucune montre ». */
    val watchTitle: String,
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
    fun sensorTitle(res: Resources): String =
        sensorName?.let { BleHomeStateMapper.sensorTitle(res, it) } ?: res.getString(R.string.settings_no_sensor)

    fun sensorStatus(res: Resources): String =
        listOfNotNull(
            sensorName?.let { res.getString(R.string.sensor_serial, it) },
            res.getString(if (sensorConnected) R.string.status_connected else R.string.status_not_connected),
        ).joinToString(" · ")

    fun watchStatus(res: Resources): String =
        res.getString(if (watchConnected) R.string.watch_status_connected else R.string.watch_status_not_connected)

    val unitLabel: String
        get() = if (unit == GlucoseDisplayUnit.MMOL_L) "mmol/L" else "mg/dL"

    fun appearanceLabel(res: Resources): String = res.getString(appearance.labelRes)

    fun autoSendLabel(res: Resources): String = res.getString(if (autoSendEnabled) R.string.status_on else R.string.status_off)

    fun batteryLabel(res: Resources): String =
        res.getString(if (batteryUnrestricted) R.string.battery_unrestricted else R.string.battery_restricted)

    fun dexcomSummary(res: Resources): String =
        res.getString(if (dexcomConnected) R.string.status_connected else R.string.status_not_connected)

    companion object {
        fun of(
            res: Resources,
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
            watchTitle = if (watches.isEmpty()) res.getString(R.string.settings_no_watch) else selectedWatchName,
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

/** Reads every setting of the page off the main thread. */
object SettingsDrawerStateLoader {
    suspend fun load(context: Context): SettingsDrawerUiState = withContext(Dispatchers.IO) {
        val appContext = context.applicationContext
        val watch = WatchConnectionRepository(appContext).loadStatus()
        val settings = AppSettingsStore(appContext)
        val dexcom = settings.loadDexcomSettings()
        SettingsDrawerUiState.of(
            res = appContext.resources,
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
@get:StringRes
val AppearanceMode.labelRes: Int
    get() =
        when (this) {
            AppearanceMode.LIGHT -> R.string.appearance_light
            AppearanceMode.DARK -> R.string.appearance_dark
        }

