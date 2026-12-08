package com.glucoseforwatch.wear.ui

import android.content.Context
import com.glucoseforwatch.wear.R
import com.glucoseforwatch.wear.data.GlucoseCache
import com.glucoseforwatch.wear.data.GlucoseKeys
import com.glucoseforwatch.wear.display.WearGlucoseSurfaceModelFactory
import com.glucoseforwatch.wear.sync.WatchSyncHealthMonitor

/** View state for the Wear status screen (tile + sync chrome). */
data class WearStatusUiModel(
    val valueText: String,
    val unitText: String,
    val trendArrow: String,
    val showTrend: Boolean,
    val valueColorArgb: Int,
    val trendColorArgb: Int,
    val stale: Boolean,
    val syncStatusText: String,
    val syncStatusIsError: Boolean,
    val batteryLine: String?,
    val healthMessage: String?,
) {
    val hasReading: Boolean = valueText != "--"
}

/** Builds [WearStatusUiModel] from cache, refresh status, and watch health. */
object WearStatusUiModelFactory {
    fun load(context: Context, nowEpochMs: Long = System.currentTimeMillis()): WearStatusUiModel {
        val cache = GlucoseCache(context)
        val health = WatchSyncHealthMonitor(context).updateAndReport(nowEpochMs)
        val display = WearGlucoseSurfaceModelFactory.fromSnapshot(cache.load())
        val refreshStatus = cache.loadRefreshStatus(nowEpochMs)

        val syncStatusText =
            when {
                refreshStatus != null -> refreshStatus.displayText(context, nowEpochMs)
                display.stale && display.valueText != "--" ->
                    context.getString(R.string.wear_status_stale)
                display.valueText != "--" -> context.getString(R.string.wear_status_refresh_ok)
                else -> context.getString(R.string.wear_status_phone_hint)
            }
        val syncStatusIsError =
            refreshStatus?.status == GlucoseKeys.REFRESH_FAILED ||
                (display.stale && display.valueText != "--")

        val batteryLine =
            if (health.batteryLevel in 0..100) {
                context.getString(R.string.wear_status_battery, health.batteryLevel)
            } else {
                null
            }
        // health.message stays French: it is also reported to the phone. Translate for display only.
        val healthMessage =
            when (health.message) {
                "", "RAS" -> null
                "Batterie faible, sync limitée" -> context.getString(R.string.wear_health_sync_limited)
                "Batterie faible" -> context.getString(R.string.wear_health_low_battery)
                "Batterie faible (en charge)" -> context.getString(R.string.wear_health_low_battery_charging)
                "Mode economie d'energie actif" -> context.getString(R.string.wear_health_power_saver)
                else -> health.message
            }

        return WearStatusUiModel(
            valueText = display.valueText,
            unitText = display.unitLabel,
            trendArrow = display.trendArrow,
            showTrend = display.showTrend,
            valueColorArgb = display.valueColorArgb,
            trendColorArgb = display.trendColorArgb,
            stale = display.stale,
            syncStatusText = syncStatusText,
            syncStatusIsError = syncStatusIsError,
            batteryLine = batteryLine,
            healthMessage = healthMessage,
        )
    }
}
