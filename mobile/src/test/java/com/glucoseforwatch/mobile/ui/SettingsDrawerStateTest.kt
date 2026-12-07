package com.glucoseforwatch.mobile.ui

import com.glucoseforwatch.core.model.GlucoseDisplayUnit
import com.glucoseforwatch.mobile.settings.AppearanceMode
import com.glucoseforwatch.mobile.watch.ConnectedWatchNode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsDrawerStateTest {
    private val watch = ConnectedWatchNode(nodeId = "node-1", displayName = "Pixel Watch 2")

    private fun state(
        watches: List<ConnectedWatchNode> = listOf(watch),
        unit: GlucoseDisplayUnit = GlucoseDisplayUnit.MG_DL,
        appearance: AppearanceMode = AppearanceMode.LIGHT,
        autoSend: Boolean = true,
        dexcomConfigured: Boolean = true,
    ) = SettingsDrawerUiState.of(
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
        assertEquals("Pixel Watch 2 · Connectée", connected.watchSummary)
        assertTrue(connected.watchConnected)

        val none = state(watches = emptyList())
        assertEquals("Non connectée", none.watchSummary)
        assertFalse(none.watchConnected)
    }

    @Test
    fun remembered_sensor_is_not_shown_connected() {
        val remembered = state().copy(sensorName = "DXCM1A")
        assertFalse(remembered.sensorConnected)
        assertTrue(remembered.copy(sensorConnected = true).sensorConnected)
    }

    @Test
    fun unit_summary_follows_saved_unit() {
        assertEquals("mg/dL", state(unit = GlucoseDisplayUnit.MG_DL).unitLabel)
        assertEquals("mmol/L", state(unit = GlucoseDisplayUnit.MMOL_L).unitLabel)
    }

    @Test
    fun appearance_summary_follows_saved_mode() {
        assertEquals("Clair", state(appearance = AppearanceMode.LIGHT).appearanceLabel)
        assertEquals("Sombre", state(appearance = AppearanceMode.DARK).appearanceLabel)
    }

    @Test
    fun background_summary_follows_auto_send() {
        assertEquals("Envoi automatique activé", state(autoSend = true).backgroundSummary)
        assertEquals("Envoi automatique désactivé", state(autoSend = false).backgroundSummary)
    }

    @Test
    fun dexcom_summary_and_username_only_when_configured() {
        val connected = state(dexcomConfigured = true)
        assertEquals("Connecté", connected.dexcomSummary)
        assertEquals("utilisateur", connected.dexcomUsername)

        val disconnected = state(dexcomConfigured = false)
        assertEquals("Non connecté", disconnected.dexcomSummary)
        assertEquals("", disconnected.dexcomUsername)
    }
}
