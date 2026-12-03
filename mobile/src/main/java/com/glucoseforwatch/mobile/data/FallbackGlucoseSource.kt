package com.glucoseforwatch.mobile.data

import com.glucoseforwatch.core.model.GlucoseReading

/**
 * Bluetooth sensor first; Dexcom Share only when the sensor gives no fresh reading
 * (out of range, Bluetooth off, not found yet). Keeps the newer of the two readings.
 * [sourceName] names the source of the last reading returned (the home shows the Share relay from it).
 */
class FallbackGlucoseSource(
    private val primary: PhoneGlucoseSource,
    private val fallback: PhoneGlucoseSource,
) : PhoneGlucoseSource {
    override var sourceName: String = primary.sourceName
        private set

    override suspend fun latest(): GlucoseReading {
        val fromPrimary = runCatching { primary.latest() }
        fromPrimary.getOrNull()?.let { if (!it.stale) return used(primary, it) }
        val fromFallback = runCatching { fallback.latest() }
        val candidates = listOfNotNull(
            fromPrimary.getOrNull()?.let { primary to it },
            fromFallback.getOrNull()?.let { fallback to it },
        )
        val (source, reading) = candidates.maxByOrNull { it.second.timestampEpochMs }
            ?: throw fromPrimary.exceptionOrNull()!!
        return used(source, reading)
    }

    private fun used(source: PhoneGlucoseSource, reading: GlucoseReading): GlucoseReading {
        sourceName = source.sourceName
        return reading
    }
}
