package com.glucoseforwatch.mobile.data

import com.glucoseforwatch.core.model.GlucoseReading
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class FallbackGlucoseSourceTest {
    private fun reading(at: Long, stale: Boolean = false) = GlucoseReading(120, "FLAT", 0, at, stale)

    private class Fake(override val sourceName: String, private val result: () -> GlucoseReading) : PhoneGlucoseSource {
        var calls = 0
        override suspend fun latest(): GlucoseReading {
            calls++
            return result()
        }
    }

    private fun failing(name: String, message: String) = Fake(name) { throw IllegalStateException(message) }

    @Test
    fun fresh_sensor_reading_wins_without_calling_share() = runBlocking {
        val share = Fake("dexcom-share") { reading(2_000L) }
        val source = FallbackGlucoseSource(Fake("ble") { reading(1_000L) }, share)

        assertEquals(1_000L, source.latest().timestampEpochMs)
        assertEquals(0, share.calls)
        assertEquals("ble", source.sourceName)
    }

    @Test
    fun share_used_when_sensor_has_no_reading() = runBlocking {
        val source = FallbackGlucoseSource(failing("ble", "Capteur introuvable."), Fake("dexcom-share") { reading(2_000L) })

        assertEquals(2_000L, source.latest().timestampEpochMs)
        assertEquals("dexcom-share", source.sourceName)
    }

    @Test
    fun newer_reading_kept_when_sensor_is_out_of_range() = runBlocking {
        val newerShare = FallbackGlucoseSource(Fake("ble") { reading(1_000L, stale = true) }, Fake("dexcom-share") { reading(2_000L) })
        assertEquals(2_000L, newerShare.latest().timestampEpochMs)
        assertEquals("dexcom-share", newerShare.sourceName)

        val olderShare = FallbackGlucoseSource(Fake("ble") { reading(3_000L, stale = true) }, Fake("dexcom-share") { reading(2_000L) })
        assertEquals(3_000L, olderShare.latest().timestampEpochMs)
        assertEquals("ble", olderShare.sourceName)
    }

    @Test
    fun sensor_error_reported_when_both_fail() {
        val source = FallbackGlucoseSource(failing("ble", "Bluetooth désactivé."), failing("dexcom-share", "réseau"))

        val error = assertThrows(IllegalStateException::class.java) { runBlocking { source.latest() } }
        assertEquals("Bluetooth désactivé.", error.message)
    }
}
