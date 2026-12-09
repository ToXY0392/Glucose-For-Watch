package com.glucoseforwatch.wear.display

import androidx.wear.watchface.complications.data.ComplicationType
import com.glucoseforwatch.core.model.GlucoseDisplayUnit
import com.glucoseforwatch.core.model.GlucoseUnitFormatter
import com.glucoseforwatch.wear.complication.GlucoseComplicationDataFactory
import com.glucoseforwatch.wear.data.GlucoseSnapshot
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [30])
class GlucoseComplicationDataFactoryTest {

    @Test
    fun buildsShortTextFromSnapshot() {
        val snapshot =
            GlucoseSnapshot(
                valueMgDl = 166,
                trend = "DOWN",
                deltaMgDl = -5,
                timestampEpochMs = System.currentTimeMillis(),
                stale = false,
            )
        val payload = GlucoseComplicationDataFactory.fromSnapshot(snapshot)

        assertEquals("166", payload.display.valueText)
        assertEquals(166, payload.valueMgDl)
        assertEquals(GlucoseDisplayUnit.MG_DL, payload.displayUnit)
        assertEquals(false, payload.disconnected)
    }

    @Test
    fun complicationAndWearSurfaceUseSameCachedGlucoseText() {
        val snapshot =
            GlucoseSnapshot(
                valueMgDl = 199,
                trend = "UP",
                deltaMgDl = 4,
                timestampEpochMs = System.currentTimeMillis(),
                stale = false,
            )

        val complication = GlucoseComplicationDataFactory.fromSnapshot(snapshot)
        val wearSurface = WearGlucoseSurfaceModelFactory.fromSnapshot(snapshot)

        assertEquals(wearSurface.valueText, complication.display.valueText)
    }

    @Test
    fun fromSnapshot_null_showsDisconnectedPlaceholder() {
        val payload = GlucoseComplicationDataFactory.fromSnapshot(null)
        assertEquals(GlucoseComplicationDataFactory.DISCONNECTED_VALUE, payload.display.valueText)
        assertEquals(true, payload.disconnected)
    }

    @Test
    fun fromSnapshot_olderThanFifteenMinutes_showsDisconnectedPlaceholder() {
        val now = 2_000_000_000L
        val snapshot =
            GlucoseSnapshot(
                valueMgDl = 118,
                trend = "FLAT",
                deltaMgDl = 0,
                timestampEpochMs = now - (16 * 60 * 1000L),
                stale = false,
            )
        val payload = GlucoseComplicationDataFactory.fromSnapshot(snapshot, nowEpochMs = now)
        assertEquals(GlucoseComplicationDataFactory.DISCONNECTED_VALUE, payload.display.valueText)
        assertEquals(true, payload.disconnected)
        assertEquals("", payload.display.trendArrow)
    }

    @Test
    fun rangedValue_uses_mmol_scale_when_display_unit_is_mmol() {
        val snapshot =
            GlucoseSnapshot(
                valueMgDl = 120,
                trend = "FLAT",
                deltaMgDl = 0,
                timestampEpochMs = System.currentTimeMillis(),
                stale = false,
                displayUnit = GlucoseDisplayUnit.MMOL_L,
            )
        val payload = GlucoseComplicationDataFactory.fromSnapshot(snapshot)
        val data =
            GlucoseComplicationDataFactory.buildData(
                type = ComplicationType.RANGED_VALUE,
                payload = payload,
                tapAction = null,
                contentDescription = "Glycémie actuelle",
            )

        assertEquals("6.7", payload.display.valueText)
        assertEquals(GlucoseDisplayUnit.MMOL_L, payload.displayUnit)
        val ranged = data as androidx.wear.watchface.complications.data.RangedValueComplicationData
        assertEquals(
            GlucoseUnitFormatter.toRangedDisplayValue(120, GlucoseDisplayUnit.MMOL_L),
            ranged.value,
            0.001f,
        )
        assertEquals(GlucoseUnitFormatter.rangedMin(GlucoseDisplayUnit.MMOL_L), ranged.min, 0.001f)
        assertEquals(GlucoseUnitFormatter.rangedMax(GlucoseDisplayUnit.MMOL_L), ranged.max, 0.001f)
    }
}
