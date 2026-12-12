package com.glucoseforwatch.mobile.ui

import androidx.test.core.app.ApplicationProvider
import com.glucoseforwatch.core.model.GlucoseReading
import com.glucoseforwatch.mobile.ble.SensorLinkState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE, sdk = [28], qualifiers = "fr")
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
        shareMinutesAgo: Int? = null,
    ) = BleHomeStateMapper.map(
        res = ApplicationProvider.getApplicationContext<android.content.Context>().resources,
        sensor = sensor,

        watchConnected = watchConnected,
        watchName = "Pixel Watch 2",
        watchBatteryPercent = watchBatteryPercent,
        watchPushPending = watchPushPending,
        nowEpochMs = now,
        shareReadingTimestampEpochMs = shareMinutesAgo?.let { now - it * 60_000L },
    )

    @Test
    fun share_relay_shown_when_sensor_out_of_range_and_share_newer() {
        val state = map(SensorLinkState.Lost("DXCMSIM", readingMinutesAgo(20)), shareMinutesAgo = 2)

        assertEquals("Hors de portée · il y a 20 min", state.sensorStatus)
        assertEquals("lecture il y a 2 min", state.relayStatus)
        assertEquals("lecture il y a 3 min", map(SensorLinkState.Searching, shareMinutesAgo = 3).relayStatus)
    }

    @Test
    fun no_share_relay_when_sensor_connected_or_share_old_or_older() {
        assertNull(map(SensorLinkState.Connected("DXCMSIM", readingMinutesAgo(2)), shareMinutesAgo = 1).relayStatus)
        assertNull(map(SensorLinkState.Searching, shareMinutesAgo = 30).relayStatus)
        assertNull(map(SensorLinkState.Lost("DXCMSIM", readingMinutesAgo(20)), shareMinutesAgo = 25).relayStatus)
        assertNull(map(SensorLinkState.Searching).relayStatus)
    }

    @Test
    fun connected_g7_shows_brand_serial_and_reading_age() {
        val state = map(SensorLinkState.Connected("DXCMSIM", readingMinutesAgo(2)))

        assertEquals("Dexcom G7", state.sensorTitle)
        assertEquals("DXCMSIM", state.sensorSerial)
        assertEquals("Connecté · lecture il y a 2 min", state.sensorStatus)
        assertTrue(state.sensorOk)
        assertEquals(BleSensorIcon.SENSOR, state.sensorIcon)
        assertNull(state.sensorAction)
    }

    @Test
    fun reading_under_one_minute_is_just_now() {
        val state = map(SensorLinkState.Connected("DXCMSIM", readingMinutesAgo(0)))

        assertEquals("Connecté · lecture à l'instant", state.sensorStatus)
    }

    @Test
    fun sensor_name_without_g7_prefix_keeps_generic_title() {
        val state = map(SensorLinkState.Connected("OTHER01", readingMinutesAgo(2)))

        assertEquals("Capteur", state.sensorTitle)
        assertEquals("OTHER01", state.sensorSerial)
    }

    @Test
    fun lost_sensor_is_out_of_range_and_not_ok() {
        val state = map(SensorLinkState.Lost("DXCMSIM", readingMinutesAgo(20)))

        assertEquals("Hors de portée · il y a 20 min", state.sensorStatus)
        assertFalse(state.sensorOk)
        assertEquals(BleSensorIcon.SENSOR_OFF, state.sensorIcon)
    }

    @Test
    fun states_without_sensor_name_use_generic_title_icon_and_action() {
        val off = map(SensorLinkState.BluetoothOff)
        assertEquals("Capteur", off.sensorTitle)
        assertNull(off.sensorSerial)
        assertEquals("Bluetooth désactivé", off.sensorStatus)
        assertEquals(BleSensorIcon.BLUETOOTH_OFF, off.sensorIcon)
        assertEquals(BleSensorAction.ENABLE_BLUETOOTH, off.sensorAction)

        val permission = map(SensorLinkState.PermissionMissing)
        assertEquals("Autorisation Bluetooth nécessaire", permission.sensorStatus)
        assertEquals(BleSensorIcon.BLUETOOTH_SEARCHING, permission.sensorIcon)
        assertEquals(BleSensorAction.GRANT_PERMISSION, permission.sensorAction)

        val searching = map(SensorLinkState.Searching)
        assertEquals("Recherche du capteur…", searching.sensorStatus)
        assertFalse(searching.sensorOk)
        assertNull(searching.sensorAction)
    }

    @Test
    fun found_sensor_waits_for_first_reading() {
        val state = map(SensorLinkState.Found("DXCMSIM"))

        assertEquals("Dexcom G7", state.sensorTitle)
        assertEquals("Trouvé · en attente de la première lecture", state.sensorStatus)
        assertFalse(state.sensorOk)
    }

    @Test
    fun watch_card_shows_name_status_and_battery() {
        val connected = map(SensorLinkState.Searching)
        assertEquals("Pixel Watch 2", connected.watchTitle)
        assertEquals("Connectée", connected.watchStatus)
        assertTrue(connected.watchOk)
        assertEquals(80, connected.watchBatteryPercent)

        assertNull(map(SensorLinkState.Searching, watchBatteryPercent = null).watchBatteryPercent)
        assertNull(map(SensorLinkState.Searching, watchBatteryPercent = 140).watchBatteryPercent)

        val offline = map(SensorLinkState.Searching, watchConnected = false)
        assertEquals("Montre", offline.watchTitle)
        assertEquals("Non connectée", offline.watchStatus)
        assertFalse(offline.watchConnected)
        assertFalse(offline.watchOk)
        assertNull(offline.watchBatteryPercent)
    }

    @Test
    fun pending_push_marks_watch_not_answering() {
        val state = map(SensorLinkState.Connected("DXCMSIM", readingMinutesAgo(2)), watchPushPending = true)

        assertEquals("Connectée · ne répond pas", state.watchStatus)
        assertTrue(state.watchConnected)
        assertFalse(state.watchOk)
    }

    @Test
    fun sensorTitle_namesEachDexcomModel() {
        val res = ApplicationProvider.getApplicationContext<android.content.Context>().resources
        assertEquals("Dexcom G7", BleHomeStateMapper.sensorTitle(res, "DXCMAB1234"))
        assertEquals("Dexcom ONE+", BleHomeStateMapper.sensorTitle(res, "DX01AB1234"))
        assertEquals("Dexcom Stelo", BleHomeStateMapper.sensorTitle(res, "DX02AB1234"))
        assertEquals("Capteur", BleHomeStateMapper.sensorTitle(res, null))
    }
}
