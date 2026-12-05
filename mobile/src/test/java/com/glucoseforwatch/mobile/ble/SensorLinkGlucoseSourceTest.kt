package com.glucoseforwatch.mobile.ble

import com.glucoseforwatch.core.model.GlucoseReading
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class SensorLinkGlucoseSourceTest {
    private val reading = GlucoseReading(
        valueMgDl = 120,
        trend = "FLAT",
        deltaMgDl = 2,
        timestampEpochMs = 1_000L,
        stale = false,
    )

    private fun sourceFor(state: SensorLinkState) =
        SensorLinkGlucoseSource(object : SensorLink {
            override fun state() = state
        })

    @Test
    fun connected_sensor_gives_its_reading() = runBlocking {
        assertEquals(reading, sourceFor(SensorLinkState.Connected("S", reading)).latest())
    }

    @Test
    fun lost_sensor_gives_its_last_reading() = runBlocking {
        val last = reading.copy(stale = true)
        assertEquals(last, sourceFor(SensorLinkState.Lost("S", last)).latest())
    }

    @Test
    fun no_reading_states_throw() {
        listOf(
            SensorLinkState.BluetoothOff,
            SensorLinkState.PermissionMissing,
            SensorLinkState.Searching,
            SensorLinkState.Found("S"),
        ).forEach { state ->
            assertThrows(IllegalStateException::class.java) {
                runBlocking { sourceFor(state).latest() }
            }
        }
    }

    @Test
    fun source_name_is_ble() {
        assertEquals("ble", sourceFor(SensorLinkState.Searching).sourceName)
    }
}
