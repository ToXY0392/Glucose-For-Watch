package com.glucoseforwatch.feature.dexcomshare

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Test

class DexcomShareReadingTest {
    private val now = 1_700_000_000_000L

    @Test
    fun normal_reading_is_unchanged() {
        val reading = shareReading(value = 123, previousValue = 118, timestampMs = now - 60_000L, trend = "FLAT", nowEpochMs = now)

        assertEquals(123, reading.valueMgDl)
        assertEquals(5, reading.deltaMgDl)
        assertEquals(now - 60_000L, reading.timestampEpochMs)
        assertEquals("FLAT", reading.trend)
        assertFalse(reading.stale)
    }

    @Test
    fun missing_date_is_an_error_never_now() {
        val error = assertThrows(DexcomShareException::class.java) {
            shareReading(value = 123, previousValue = null, timestampMs = null, trend = "FLAT", nowEpochMs = now)
        }
        assertEquals(DexcomShareErrorKind.UNKNOWN, error.kind)
    }

    @Test
    fun missing_zero_or_negative_value_is_an_error() {
        listOf(null, 0, -5).forEach { value ->
            assertThrows(DexcomShareException::class.java) {
                shareReading(value = value, previousValue = null, timestampMs = now, trend = "FLAT", nowEpochMs = now)
            }
        }
    }

    @Test
    fun out_of_range_values_are_kept_at_low_and_high_limits() {
        assertEquals(40, shareReading(30, null, now, "DOWN", now).valueMgDl)
        assertEquals(400, shareReading(500, null, now, "UP", now).valueMgDl)
    }

    @Test
    fun delta_uses_the_limited_values() {
        assertEquals(10, shareReading(value = 520, previousValue = 390, timestampMs = now, trend = "UP", nowEpochMs = now).deltaMgDl)
        assertEquals(0, shareReading(value = 123, previousValue = 0, timestampMs = now, trend = "FLAT", nowEpochMs = now).deltaMgDl)
    }
}
