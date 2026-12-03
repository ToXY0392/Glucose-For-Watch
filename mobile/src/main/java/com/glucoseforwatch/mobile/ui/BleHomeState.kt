package com.glucoseforwatch.mobile.ui

import android.content.Context
import com.glucoseforwatch.core.model.GlucoseReading
import com.glucoseforwatch.feature.sync.SyncStatusRepository
import com.glucoseforwatch.mobile.ble.SensorLink
import com.glucoseforwatch.mobile.ble.SensorLinkState
import com.glucoseforwatch.mobile.sync.PendingPushQueue
import com.glucoseforwatch.mobile.watch.WatchConnectionRepository
import com.glucoseforwatch.mobile.watch.WatchSyncHealthRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** What the user can do from the sensor card. */
enum class BleSensorAction { ENABLE_BLUETOOTH, GRANT_PERMISSION }

/** Bluetooth-first home: sensor, link to the watch, watch. No glucose value shown. */
data class BleHomeUiState(
    val sensorTitle: String,
    val sensorStatus: String,
    val sensorAction: BleSensorAction?,
    val watchReceives: Boolean,
    val linkLabel: String,
    val watchTitle: String,
    val watchStatus: String,
    val watchConnected: Boolean,
)

/** Pure mapping from sensor and watch state to home texts. */
object BleHomeStateMapper {
    fun map(
        sensor: SensorLinkState,
        watchConnected: Boolean,
        watchName: String,
        watchBatteryPercent: Int?,
        watchPushPending: Boolean,
        nowEpochMs: Long,
    ): BleHomeUiState {
        val watchReceives = sensor is SensorLinkState.Connected && watchConnected && !watchPushPending
        return BleHomeUiState(
            sensorTitle = when (sensor) {
                is SensorLinkState.Found -> sensor.sensorName
                is SensorLinkState.Connected -> sensor.sensorName
                is SensorLinkState.Lost -> sensor.sensorName
                else -> "Capteur"
            },
            sensorStatus = when (sensor) {
                SensorLinkState.BluetoothOff -> "Bluetooth désactivé"
                SensorLinkState.PermissionMissing -> "Autorisation Bluetooth nécessaire"
                SensorLinkState.Searching -> "Recherche du capteur…"
                is SensorLinkState.Found -> "Trouvé · en attente de la première lecture"
                is SensorLinkState.Connected -> "Connecté · ${readingAge(sensor.reading, nowEpochMs)}"
                is SensorLinkState.Lost -> "Hors de portée · ${readingAge(sensor.lastReading, nowEpochMs)}"
            },
            sensorAction = when (sensor) {
                SensorLinkState.BluetoothOff -> BleSensorAction.ENABLE_BLUETOOTH
                SensorLinkState.PermissionMissing -> BleSensorAction.GRANT_PERMISSION
                else -> null
            },
            watchReceives = watchReceives,
            linkLabel = if (watchReceives) {
                "La montre reçoit le capteur"
            } else {
                "La montre ne reçoit pas encore le capteur"
            },
            watchTitle = if (watchConnected) watchName else "Montre",
            watchStatus = when {
                !watchConnected -> "Non connectée"
                watchBatteryPercent != null -> "Connectée · $watchBatteryPercent %"
                else -> "Connectée"
            },
            watchConnected = watchConnected,
        )
    }

    private fun readingAge(reading: GlucoseReading, nowEpochMs: Long): String {
        val minutes = (nowEpochMs - reading.timestampEpochMs) / 60_000L
        return if (minutes < 1) "dernière lecture à l'instant" else "dernière lecture il y a $minutes min"
    }
}

/** Reads watch repositories off the main thread and maps them with the sensor state. */
object BleHomeStateLoader {
    suspend fun load(context: Context, sensorLink: SensorLink): BleHomeUiState = withContext(Dispatchers.IO) {
        val appContext = context.applicationContext
        val watchStatus = WatchConnectionRepository(appContext).loadStatus()
        val watchBattery = WatchSyncHealthRepository(appContext).load()?.batteryLevel
            ?.takeIf { watchStatus.connected && it in 0..100 }
        val pushPending = SyncStatusRepository(appContext).load().watchPushPending ||
            PendingPushQueue(appContext).hasPending()
        BleHomeStateMapper.map(
            sensor = sensorLink.state(),
            watchConnected = watchStatus.connected,
            watchName = watchStatus.displayName,
            watchBatteryPercent = watchBattery,
            watchPushPending = pushPending,
            nowEpochMs = System.currentTimeMillis(),
        )
    }
}
