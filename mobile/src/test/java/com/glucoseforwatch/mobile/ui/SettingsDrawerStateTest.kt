package com.glucoseforwatch.mobile.ui

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.glucoseforwatch.core.model.GlucoseDisplayUnit
import com.glucoseforwatch.mobile.settings.AppearanceMode
import com.glucoseforwatch.mobile.watch.ConnectedWatchNode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE, sdk = [28], qualifiers = "fr")
class SettingsDrawerStateTest {
    private val res = ApplicationProvider.getApplicationContext<Context>().resources
    private val watch = ConnectedWatchNode(nodeId = "node-1", displayName = "Pixel Watch 2")

    private fun state(
        watches: List<ConnectedWatchNode> = listOf(watch),
        unit: GlucoseDisplayUnit = GlucoseDisplayUnit.MG_DL,
        appearance: AppearanceMode = AppearanceMode.LIGHT,
        autoSend: Boolean = true,
        dexcomConfigured: Boolean = true,
    ) = SettingsDrawerUiState.of(
        res = res,
        watches = watches,

        selectedWatchId = if (watches.isEmpty()) "" else "node-1",
        selectedWatchName = if (watches.isEmpty()) "" else "Pixel Watch 2",
        unit = unit,
        appearance = appearance,
        autoSendEnabled = autoSend,
        batteryUnrestricted = true,
        dexcomUsername = "utilisateur",
        dexcomConfigured = dexcomConfigured,
    )

    @Test
    fun watch_summary_names_connected_watch() {
        val connected = state()
        assertEquals("Pixel Watch 2", connected.watchTitle)
        assertEquals("Connectée", connected.watchStatus(res))
        assertTrue(connected.watchConnected)

        val none = state(watches = emptyList())
        assertEquals("Aucune montre", none.watchTitle)
        assertEquals("Non connectée", none.watchStatus(res))
        assertFalse(none.watchConnected)
    }

    @Test
    fun remembered_sensor_is_not_shown_connected() {
        val remembered = state().copy(sensorName = "DXCM1A")
        assertFalse(remembered.sensorConnected)
        assertEquals("N° DXCM1A · Non connecté", remembered.sensorStatus(res))
        assertTrue(remembered.copy(sensorConnected = true).sensorConnected)
        assertEquals("N° DXCM1A · Connecté", remembered.copy(sensorConnected = true).sensorStatus(res))
    }

    @Test
    fun no_sensor_yet() {
        assertEquals("Aucun capteur", state().sensorTitle(res))
        assertEquals("Non connecté", state().sensorStatus(res))
    }

    @Test
    fun unit_summary_follows_saved_unit() {
        assertEquals("mg/dL", state(unit = GlucoseDisplayUnit.MG_DL).unitLabel)
        assertEquals("mmol/L", state(unit = GlucoseDisplayUnit.MMOL_L).unitLabel)
    }

    @Test
    fun appearance_summary_follows_saved_mode() {
        assertEquals("Clair", state(appearance = AppearanceMode.LIGHT).appearanceLabel(res))
        assertEquals("Sombre", state(appearance = AppearanceMode.DARK).appearanceLabel(res))
    }

    @Test
    fun background_labels_follow_settings() {
        assertEquals("Activé", state(autoSend = true).autoSendLabel(res))
        assertEquals("Désactivé", state(autoSend = false).autoSendLabel(res))
        assertEquals("Sans restriction", state().batteryLabel(res))
        assertEquals("Restreinte", state().copy(batteryUnrestricted = false).batteryLabel(res))
    }

    @Test
    fun dexcom_summary_and_username_only_when_configured() {
        val connected = state(dexcomConfigured = true)
        assertEquals("Connecté", connected.dexcomSummary(res))
        assertEquals("utilisateur", connected.dexcomUsername)

        val disconnected = state(dexcomConfigured = false)
        assertEquals("Non connecté", disconnected.dexcomSummary(res))
        assertEquals("", disconnected.dexcomUsername)
    }
}
