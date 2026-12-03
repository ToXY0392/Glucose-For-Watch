package com.glucoseforwatch.mobile.ui

import android.content.Context
import com.glucoseforwatch.core.model.GlucoseFreshness
import com.glucoseforwatch.core.model.GlucoseReading
import com.glucoseforwatch.feature.sync.SyncStatusRepository
import com.glucoseforwatch.mobile.BuildConfig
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
    /** Bluetooth name prefix seen on the Dexcom G7 sensor of the test phone. To confirm on other sensors. */
    private const val G7_NAME_PREFIX = "DXCM"

    fun map(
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
            watchTitle = if (watchConnected) watchName else "Montre",
            watchStatus = when {
                !watchConnected -> "Non connectée"
                watchPushPending -> "Connectée · ne répond pas"
                else -> "Connectée"
            },
            watchConnected = watchConnected,
            watchOk = watchConnected && !watchPushPending,
            watchBatteryPercent = watchBatteryPercent?.takeIf { watchConnected && it in 0..100 },
            sensorTitle = sensorTitle(sensorName),
            sensorSerial = sensorName,
            sensorStatus = when (sensor) {
                SensorLinkState.BluetoothOff -> "Bluetooth désactivé"
                SensorLinkState.PermissionMissing -> "Autorisation Bluetooth nécessaire"
                SensorLinkState.Searching -> "Recherche du capteur…"
                is SensorLinkState.Found -> "Trouvé · en attente de la première lecture"
                is SensorLinkState.Connected -> "Connecté · ${readingAge(sensor.reading, nowEpochMs, "lecture ")}"
                is SensorLinkState.Lost -> "Hors de portée · ${readingAge(sensor.lastReading, nowEpochMs, "")}"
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
            relayStatus = relayStatus(sensor, shareReadingTimestampEpochMs, nowEpochMs),
        )
    }

    /** Share relay shown only when the sensor gives nothing fresh and Share has a newer, fresh reading. */
    private fun relayStatus(sensor: SensorLinkState, shareTimestamp: Long?, nowEpochMs: Long): String? {
        if (shareTimestamp == null || sensor is SensorLinkState.Connected) return null
        if (GlucoseFreshness.isStale(shareTimestamp, nowEpochMs)) return null
        val sensorTimestamp = (sensor as? SensorLinkState.Lost)?.lastReading?.timestampEpochMs ?: 0L
        return if (shareTimestamp > sensorTimestamp) readingAge(shareTimestamp, nowEpochMs, "lecture ") else null
    }

    /** "Dexcom G7" for a G7 Bluetooth name, else the generic "Capteur". */
    fun sensorTitle(sensorName: String?): String =
        if (sensorName?.startsWith(G7_NAME_PREFIX) == true) "Dexcom G7" else "Capteur"

    private fun readingAge(reading: GlucoseReading, nowEpochMs: Long, prefix: String): String =
        readingAge(reading.timestampEpochMs, nowEpochMs, prefix)

    private fun readingAge(timestampEpochMs: Long, nowEpochMs: Long, prefix: String): String {
        val minutes = (nowEpochMs - timestampEpochMs) / 60_000L
        return if (minutes < 1) "${prefix}à l'instant" else "${prefix}il y a $minutes min"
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
            sensor = sensorLink.state(),
            watchConnected = watchStatus.connected,
            watchName = watchStatus.displayName,
            watchBatteryPercent = watchBattery,
            watchPushPending = pushPending,
            nowEpochMs = System.currentTimeMillis(),
            shareReadingTimestampEpochMs = syncStatus.lastReadingTimestampEpochMs
                .takeIf { BuildConfig.DEBUG && syncStatus.lastSourceName == PhoneGlucoseSourceFactory.SHARE_SOURCE_NAME && it > 0L },
        )
    }
}
