package com.glucoseforwatch.core.model

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GlucoseFreshnessTest {
    private val now = 1_700_000_000_000L

    @Test
    fun readingWithinThreshold_isFresh() {
        assertFalse(GlucoseFreshness.isStale(now - 6 * 60_000L, now))
        assertFalse(GlucoseFreshness.isStale(now - GlucoseFreshness.STALE_AFTER_MS, now))
    }

    @Test
    fun readingPastThreshold_isStale() {
        assertTrue(GlucoseFreshness.isStale(now - GlucoseFreshness.STALE_AFTER_MS - 1, now))
    }

    @Test
    fun missingTimestamp_isStale() {
        assertTrue(GlucoseFreshness.isStale(0L, now))
    }

    @Test
    fun readingSlightlyAhead_isFresh() {
        assertFalse(GlucoseFreshness.isStale(now + GlucoseFreshness.MAX_FUTURE_SKEW_MS, now))
    }

    @Test
    fun readingFarInFuture_isStale() {
        assertTrue(GlucoseFreshness.isStale(now + GlucoseFreshness.MAX_FUTURE_SKEW_MS + 1, now))
        assertTrue(GlucoseFreshness.isStale(now + 30 * 60_000L, now))
    }

    @Test
    fun olderThanKeptReading_isOutdated() {
        assertTrue(GlucoseFreshness.isOutdated(now - 10 * 60_000L, previousEpochMs = now - 5 * 60_000L, nowEpochMs = now))
        assertFalse(GlucoseFreshness.isOutdated(now - 5 * 60_000L, previousEpochMs = now - 5 * 60_000L, nowEpochMs = now))
        assertFalse(GlucoseFreshness.isOutdated(now, previousEpochMs = now - 5 * 60_000L, nowEpochMs = now))
    }

    @Test
    fun nothingKept_isNeverOutdated() {
        assertFalse(GlucoseFreshness.isOutdated(now - 60 * 60_000L, previousEpochMs = 0L, nowEpochMs = now))
    }

    @Test
    fun keptReadingInFuture_doesNotBlockOlderOnes() {
        assertFalse(GlucoseFreshness.isOutdated(now, previousEpochMs = now + 2 * 60 * 60_000L, nowEpochMs = now))
    }
}
