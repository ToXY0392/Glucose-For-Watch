package com.glucoseforwatch.wear.data

import android.content.Context
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE, sdk = [30])
class GlucoseCacheTest {
    private lateinit var cache: GlucoseCache

    private fun snapshot(value: Int, timestampEpochMs: Long) =
        GlucoseSnapshot(valueMgDl = value, trend = "FLAT", deltaMgDl = 0, timestampEpochMs = timestampEpochMs, stale = false)

    @Before
    fun setUp() {
        val context: Context = RuntimeEnvironment.getApplication()
        context.getSharedPreferences("glucose_cache", Context.MODE_PRIVATE).edit().clear().commit()
        cache = GlucoseCache(context)
    }

    @Test
    fun older_reading_does_not_replace_the_cached_one() {
        val now = System.currentTimeMillis()
        assertTrue(cache.save(snapshot(120, now), now))

        assertFalse(cache.save(snapshot(95, now - 10 * 60_000L), now))

        assertEquals(120, cache.load()?.valueMgDl)
        assertEquals(now, cache.load()?.timestampEpochMs)
    }

    @Test
    fun same_reading_sent_again_is_kept() {
        val now = System.currentTimeMillis()
        cache.save(snapshot(120, now), now)

        assertTrue(cache.save(snapshot(120, now), now))
    }

    @Test
    fun reading_far_in_future_is_stale() {
        val now = System.currentTimeMillis()
        cache.save(snapshot(120, now + 30 * 60_000L), now)

        assertTrue(cache.load()!!.stale)
    }

    @Test
    fun cached_reading_in_future_does_not_block_current_one() {
        val now = System.currentTimeMillis()
        cache.save(snapshot(120, now + 2 * 60 * 60_000L), now)

        assertTrue(cache.save(snapshot(110, now), now))
        assertEquals(110, cache.load()?.valueMgDl)
        assertFalse(cache.load()!!.stale)
    }
}
