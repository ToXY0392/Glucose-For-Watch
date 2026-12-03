package com.glucoseforwatch.mobile.ui

import com.glucoseforwatch.core.model.GlucoseReading
import com.glucoseforwatch.mobile.ble.SensorLinkState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BleHomeStateTest {
    private val now = 1_700_000_000_000L

    private fun readingMinutesAgo(minutes: Int) = GlucoseReading(
        valueMgDl = 120,
        trend = "FLAT",
        deltaMgDl = 0,
        timestampEpochMs = now - minutes * 60_000L,
        stale = minutes > 15,
    )

    private fun map(
        sensor: SensorLinkState,
        watchConnected: Boolean = true,
        watchBatteryPercent: Int? = 80,
        watchPushPending: Boolean = false,
    ) = BleHomeStateMapper.map(
        sensor = sensor,
        watchConnected = watchConnected,
        watchName = "Pixel Watch 2",
        watchBatteryPercent = watchBatteryPercent,
        watchPushPending = watchPushPending,
        nowEpochMs = now,
    )

    @Test
    fun connected_sensor_shows_name_and_reading_age() {
        val state = map(SensorLinkState.Connected("DXCMSIM", readingMinutesAgo(2)))

        assertEquals("DXCMSIM", state.sensorTitle)
        assertEquals("Connecté · dernière lecture il y a 2 min", state.sensorStatus)
        assertNull(state.sensorAction)
    }

    @Test
    fun reading_under_one_minute_is_just_now() {
        val state = map(SensorLinkState.Connected("DXCMSIM", readingMinutesAgo(0)))

        assertEquals("Connecté · dernière lecture à l'instant", state.sensorStatus)
    }

    @Test
    fun lost_sensor_shows_out_of_range_and_last_reading_age() {
        val state = map(SensorLinkState.Lost("DXCMSIM", readingMinutesAgo(20)))

        assertEquals("Hors de portée · dernière lecture il y a 20 min", state.sensorStatus)
        assertFalse(state.watchReceives)
    }

    @Test
    fun states_without_sensor_name_use_generic_title_and_action() {
        val off = map(SensorLinkState.BluetoothOff)
        assertEquals("Capteur", off.sensorTitle)
        assertEquals("Bluetooth désactivé", off.sensorStatus)
        assertEquals(BleSensorAction.ENABLE_BLUETOOTH, off.sensorAction)

        val permission = map(SensorLinkState.PermissionMissing)
        assertEquals("Autorisation Bluetooth nécessaire", permission.sensorStatus)
        assertEquals(BleSensorAction.GRANT_PERMISSION, permission.sensorAction)

        val searching = map(SensorLinkState.Searching)
        assertEquals("Recherche du capteur…", searching.sensorStatus)
        assertNull(searching.sensorAction)
    }

    @Test
    fun found_sensor_waits_for_first_reading() {
        val state = map(SensorLinkState.Found("DXCMSIM"))

        assertEquals("DXCMSIM", state.sensorTitle)
        assertEquals("Trouvé · en attente de la première lecture", state.sensorStatus)
        assertFalse(state.watchReceives)
    }

    @Test
    fun watch_receives_only_when_sensor_and_watch_connected_and_nothing_pending() {
        val connected = SensorLinkState.Connected("DXCMSIM", readingMinutesAgo(2))

        val ok = map(connected)
        assertTrue(ok.watchReceives)
        assertEquals("La montre reçoit le capteur", ok.linkLabel)

        assertFalse(map(connected, watchConnected = false).watchReceives)
        val pending = map(connected, watchPushPending = true)
        assertFalse(pending.watchReceives)
        assertEquals("La montre ne reçoit pas encore le capteur", pending.linkLabel)
    }

    @Test
    fun watch_card_shows_name_status_and_battery() {
        val connected = map(SensorLinkState.Searching)
        assertEquals("Pixel Watch 2", connected.watchTitle)
        assertEquals("Connectée · 80 %", connected.watchStatus)

        assertEquals("Connectée", map(SensorLinkState.Searching, watchBatteryPercent = null).watchStatus)

        val offline = map(SensorLinkState.Searching, watchConnected = false)
        assertEquals("Montre", offline.watchTitle)
        assertEquals("Non connectée", offline.watchStatus)
        assertFalse(offline.watchConnected)
    }
}
