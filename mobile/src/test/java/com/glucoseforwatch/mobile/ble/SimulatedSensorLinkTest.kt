package com.glucoseforwatch.mobile.ble

import com.glucoseforwatch.mobile.ble.SimulatedSensorLink.Scenario
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SimulatedSensorLinkTest {
    private val interval = SimulatedSensorLink.READING_INTERVAL_MS

    /** Two minutes after a 5-minute reading boundary. */
    private val now = 1_700_000_000_000L - (1_700_000_000_000L % interval) + 2 * 60_000L
    private val lastSlot = now - (now % interval)

    @Test
    fun connected_scenario_gives_fresh_reading_on_last_five_minute_slot() {
        val state = SimulatedSensorLink(Scenario.CONNECTED) { now }.state()

        assertTrue(state is SensorLinkState.Connected)
        state as SensorLinkState.Connected
        assertEquals(SimulatedSensorLink.SENSOR_NAME, state.sensorName)
        assertEquals(lastSlot, state.reading.timestampEpochMs)
        assertFalse(state.reading.stale)
    }

    @Test
    fun connected_scenario_moves_to_a_new_reading_every_five_minutes() {
        var clock = now
        val link = SimulatedSensorLink(Scenario.CONNECTED) { clock }
        val first = (link.state() as SensorLinkState.Connected).reading

        clock += interval
        val second = (link.state() as SensorLinkState.Connected).reading

        assertEquals(first.timestampEpochMs + interval, second.timestampEpochMs)
        assertNotEquals(first.valueMgDl, second.valueMgDl)
        assertEquals(second.valueMgDl - first.valueMgDl, second.deltaMgDl)
    }

    @Test
    fun connected_scenario_trend_follows_delta() {
        var clock = now
        val link = SimulatedSensorLink(Scenario.CONNECTED) { clock }
        repeat(SimulatedSensorLink.SIMULATED_VALUES_MG_DL.size) {
            val reading = (link.state() as SensorLinkState.Connected).reading
            val expected = when {
                reading.deltaMgDl >= 10 -> "UP"
                reading.deltaMgDl >= 5 -> "UP_RIGHT"
                reading.deltaMgDl <= -10 -> "DOWN"
                reading.deltaMgDl <= -5 -> "DOWN_RIGHT"
                else -> "FLAT"
            }
            assertEquals(expected, reading.trend)
            clock += interval
        }
    }

    @Test
    fun sensor_lost_scenario_keeps_a_stale_last_reading() {
        val state = SimulatedSensorLink(Scenario.SENSOR_LOST) { now }.state()

        assertTrue(state is SensorLinkState.Lost)
        state as SensorLinkState.Lost
        assertEquals(lastSlot - SimulatedSensorLink.LOST_FOR_MS, state.lastReading.timestampEpochMs)
        assertTrue(state.lastReading.stale)
    }

    @Test
    fun other_scenarios_map_to_their_state() {
        assertEquals(SensorLinkState.BluetoothOff, SimulatedSensorLink(Scenario.BLUETOOTH_OFF) { now }.state())
        assertEquals(SensorLinkState.PermissionMissing, SimulatedSensorLink(Scenario.PERMISSION_MISSING) { now }.state())
        assertEquals(SensorLinkState.Searching, SimulatedSensorLink(Scenario.SEARCHING) { now }.state())
        assertEquals(
            SensorLinkState.Found(SimulatedSensorLink.SENSOR_NAME),
            SimulatedSensorLink(Scenario.FOUND) { now }.state(),
        )
    }
}
