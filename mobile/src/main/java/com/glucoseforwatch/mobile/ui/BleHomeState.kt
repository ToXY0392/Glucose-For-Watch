package com.glucoseforwatch.mobile.ui

import android.content.Context
import android.content.res.Resources
import com.glucoseforwatch.core.model.GlucoseFreshness
import com.glucoseforwatch.feature.sync.SyncStatusRepository
import com.glucoseforwatch.mobile.R
import com.glucoseforwatch.mobile.ble.SensorLink
import com.glucoseforwatch.mobile.ble.SensorLinkState
import com.glucoseforwatch.mobile.data.PhoneGlucoseSourceFactory
import com.glucoseforwatch.mobile.sync.PendingPushQueue
import com.glucoseforwatch.mobile.watch.WatchConnectionRepository
import com.glucoseforwatch.mobile.watch.WatchSyncHealthRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** What the user can do from the sensor card. */
enum class BleSensorAction { ENABLE_BLUETOOTH, GRANT_PERMISSION }

/** Picture in the sensor disc. */
enum class BleSensorIcon { SENSOR, SENSOR_OFF, BLUETOOTH_OFF, BLUETOOTH_SEARCHING }

/**
 * Bluetooth-first home (validated mockup v114): watch card, then sensor card.
 * No glucose value shown. "Ok" drives the green / red outline of each disc.
 */
data class BleHomeUiState(
    val watchTitle: String,
    val watchStatus: String,
    val watchConnected: Boolean,
    val watchOk: Boolean,
    /** Shown only when the watch is connected and reported a level. */
    val watchBatteryPercent: Int?,
    val sensorTitle: String,
    val sensorSerial: String?,
    val sensorStatus: String,
    val sensorOk: Boolean,
    val sensorIcon: BleSensorIcon,
    val sensorAction: BleSensorAction?,
    /** "lecture il y a 2 min" when Dexcom Share stands in for the sensor, else null. */
    val relayStatus: String? = null,
)

/** Pure mapping from sensor and watch state to home texts. */
object BleHomeStateMapper {

    fun map(
        res: Resources,
        sensor: SensorLinkState,
        watchConnected: Boolean,
        watchName: String,
        watchBatteryPercent: Int?,
        watchPushPending: Boolean,
        nowEpochMs: Long,
        shareReadingTimestampEpochMs: Long? = null,
    ): BleHomeUiState {
        val sensorName = when (sensor) {
            is SensorLinkState.Found -> sensor.sensorName
            is SensorLinkState.Connected -> sensor.sensorName
            is SensorLinkState.Lost -> sensor.sensorName
            else -> null
        }
        return BleHomeUiState(
            watchTitle = if (watchConnected) watchName else res.getString(R.string.watch_title),
            watchStatus = res.getString(
                when {
                    !watchConnected -> R.string.watch_status_not_connected
                    watchPushPending -> R.string.watch_status_not_responding
                    else -> R.string.watch_status_connected
                },
            ),
            watchConnected = watchConnected,
            watchOk = watchConnected && !watchPushPending,
            watchBatteryPercent = watchBatteryPercent?.takeIf { watchConnected && it in 0..100 },
            sensorTitle = sensorTitle(res, sensorName),
            sensorSerial = sensorName,
            sensorStatus = when (sensor) {
                SensorLinkState.BluetoothOff -> res.getString(R.string.sensor_status_bluetooth_off)
                SensorLinkState.PermissionMissing -> res.getString(R.string.sensor_status_permission)
                SensorLinkState.Searching -> res.getString(R.string.sensor_status_searching)
                is SensorLinkState.Found -> res.getString(R.string.sensor_status_found)
                is SensorLinkState.Connected ->
                    res.getString(R.string.sensor_status_connected, readingAge(res, sensor.reading.timestampEpochMs, nowEpochMs, reading = true))
                is SensorLinkState.Lost ->
                    res.getString(R.string.sensor_status_lost, readingAge(res, sensor.lastReading.timestampEpochMs, nowEpochMs, reading = false))
            },
            sensorOk = sensor is SensorLinkState.Connected,
            sensorIcon = when (sensor) {
                SensorLinkState.BluetoothOff -> BleSensorIcon.BLUETOOTH_OFF
                SensorLinkState.PermissionMissing -> BleSensorIcon.BLUETOOTH_SEARCHING
                is SensorLinkState.Lost -> BleSensorIcon.SENSOR_OFF
                else -> BleSensorIcon.SENSOR
            },
            sensorAction = when (sensor) {
                SensorLinkState.BluetoothOff -> BleSensorAction.ENABLE_BLUETOOTH
                SensorLinkState.PermissionMissing -> BleSensorAction.GRANT_PERMISSION
                else -> null
            },
            relayStatus = relayStatus(res, sensor, shareReadingTimestampEpochMs, nowEpochMs),
        )
    }

    /** Share relay shown only when the sensor gives nothing fresh and Share has a newer, fresh reading. */
    private fun relayStatus(res: Resources, sensor: SensorLinkState, shareTimestamp: Long?, nowEpochMs: Long): String? {
        if (shareTimestamp == null || sensor is SensorLinkState.Connected) return null
        if (GlucoseFreshness.isStale(shareTimestamp, nowEpochMs)) return null
        val sensorTimestamp = (sensor as? SensorLinkState.Lost)?.lastReading?.timestampEpochMs ?: 0L
        return if (shareTimestamp > sensorTimestamp) readingAge(res, shareTimestamp, nowEpochMs, reading = true) else null
    }

    /** "Dexcom G7" for a G7 Bluetooth name, else the generic "Capteur" / "Sensor". */
    fun sensorTitle(res: Resources, sensorName: String?): String =
        when {
            sensorName == null -> res.getString(R.string.sensor_title)
            sensorName.startsWith("DXCM") -> "Dexcom G7"
            sensorName.startsWith("DX01") -> "Dexcom ONE+"
            sensorName.startsWith("DX02") -> "Dexcom Stelo"
            else -> res.getString(R.string.sensor_title)
        }

    /** "lecture il y a 2 min" when [reading], else "il y a 2 min". */
    private fun readingAge(res: Resources, timestampEpochMs: Long, nowEpochMs: Long, reading: Boolean): String {
        val minutes = (nowEpochMs - timestampEpochMs) / 60_000L
        return when {
            minutes < 1 -> res.getString(if (reading) R.string.reading_now else R.string.age_now)
            else -> res.getString(if (reading) R.string.reading_minutes_ago else R.string.age_minutes_ago, minutes)
        }
    }
}

/** Reads watch repositories off the main thread and maps them with the sensor state. */
object BleHomeStateLoader {
    suspend fun load(context: Context, sensorLink: SensorLink): BleHomeUiState = withContext(Dispatchers.IO) {
        val appContext = context.applicationContext
        val watchStatus = WatchConnectionRepository(appContext).loadStatus()
        val watchBattery = WatchSyncHealthRepository(appContext).load()?.batteryLevel
        val syncStatus = SyncStatusRepository(appContext).load()
        val pushPending = syncStatus.watchPushPending ||
            PendingPushQueue(appContext).hasPending()
        BleHomeStateMapper.map(
            res = appContext.resources,

            sensor = sensorLink.state(),
            watchConnected = watchStatus.connected,
            watchName = watchStatus.displayName,
            watchBatteryPercent = watchBattery,
            watchPushPending = pushPending,
            nowEpochMs = System.currentTimeMillis(),
            shareReadingTimestampEpochMs = syncStatus.lastReadingTimestampEpochMs
                .takeIf { syncStatus.lastSourceName == PhoneGlucoseSourceFactory.SHARE_SOURCE_NAME && it > 0L },
        )
    }
}
