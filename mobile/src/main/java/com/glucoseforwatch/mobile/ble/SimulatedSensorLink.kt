package com.glucoseforwatch.mobile.ble

import com.glucoseforwatch.core.model.GlucoseFreshness
import com.glucoseforwatch.core.model.GlucoseReading

/**
 * Scripted [SensorLink] used until a real Bluetooth transport exists.
 * Values are simulated, never taken from a real sensor.
 */
class SimulatedSensorLink(
    private val scenario: Scenario,
    private val nowEpochMs: () -> Long = System::currentTimeMillis,
) : SensorLink {
    enum class Scenario { CONNECTED, FOUND, SENSOR_LOST, BLUETOOTH_OFF, PERMISSION_MISSING, SEARCHING }

    override fun state(): SensorLinkState {
        val now = nowEpochMs()
        val lastSlot = now - (now % READING_INTERVAL_MS)
        return when (scenario) {
            Scenario.CONNECTED -> SensorLinkState.Connected(SENSOR_NAME, readingAt(lastSlot, now))
            Scenario.SENSOR_LOST -> SensorLinkState.Lost(SENSOR_NAME, readingAt(lastSlot - LOST_FOR_MS, now))
            Scenario.FOUND -> SensorLinkState.Found(SENSOR_NAME)
            Scenario.BLUETOOTH_OFF -> SensorLinkState.BluetoothOff
            Scenario.PERMISSION_MISSING -> SensorLinkState.PermissionMissing
            Scenario.SEARCHING -> SensorLinkState.Searching
        }
    }

    private fun readingAt(slotEpochMs: Long, now: Long): GlucoseReading {
        val index = slotEpochMs / READING_INTERVAL_MS
        val value = valueAt(index)
        val delta = value - valueAt(index - 1)
        return GlucoseReading(
            valueMgDl = value,
            trend = trendFor(delta),
            deltaMgDl = delta,
            timestampEpochMs = slotEpochMs,
            stale = GlucoseFreshness.isStale(slotEpochMs, now),
        )
    }

    private fun valueAt(index: Long): Int =
        SIMULATED_VALUES_MG_DL[Math.floorMod(index, SIMULATED_VALUES_MG_DL.size.toLong()).toInt()]

    /** 5-minute delta bands, simulation only. */
    private fun trendFor(delta: Int): String = when {
        delta >= 10 -> "UP"
        delta >= 5 -> "UP_RIGHT"
        delta <= -10 -> "DOWN"
        delta <= -5 -> "DOWN_RIGHT"
        else -> "FLAT"
    }

    companion object {
        const val SENSOR_NAME = "DXCMSIM"
        const val READING_INTERVAL_MS = 5 * 60_000L
        const val LOST_FOR_MS = 20 * 60_000L

        /** One simulated cycle; consecutive values always differ. */
        val SIMULATED_VALUES_MG_DL = listOf(
            110, 114, 121, 132, 145, 158, 168, 176, 183, 188, 190, 186, 178,
            167, 154, 141, 130, 121, 114, 108, 103, 100, 98, 102, 106,
        )
    }
}
