package com.glucoseforwatch.mobile.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OnboardingStateTest {
    @Test
    fun first_launch_starts_on_welcome_reconfigure_on_watch_choice() {
        assertEquals(OnboardingStep.WELCOME, OnboardingFlow.start(reconfigure = false))
        assertEquals(OnboardingStep.CHOOSE_WATCH, OnboardingFlow.start(reconfigure = true))
    }

    @Test
    fun back_walks_the_flow_and_never_replays_an_install() {
        assertNull(OnboardingFlow.back(OnboardingStep.WELCOME, reconfigure = false))
        assertEquals(OnboardingStep.WELCOME, OnboardingFlow.back(OnboardingStep.CHOOSE_WATCH, reconfigure = false))
        assertNull(OnboardingFlow.back(OnboardingStep.CHOOSE_WATCH, reconfigure = true))
        assertEquals(OnboardingStep.CHOOSE_WATCH, OnboardingFlow.back(OnboardingStep.PREPARE_WATCH, reconfigure = false))
        assertEquals(OnboardingStep.PREPARE_WATCH, OnboardingFlow.back(OnboardingStep.READ_CODE, reconfigure = false))
        assertEquals(OnboardingStep.READ_CODE, OnboardingFlow.back(OnboardingStep.CONFIGURING, reconfigure = false))
        assertEquals(OnboardingStep.READ_CODE, OnboardingFlow.back(OnboardingStep.WATCH_DONE, reconfigure = false))
        assertEquals(OnboardingStep.WATCH_DONE, OnboardingFlow.back(OnboardingStep.BLUETOOTH_PERMISSION, reconfigure = false))
        assertEquals(OnboardingStep.BLUETOOTH_PERMISSION, OnboardingFlow.back(OnboardingStep.SEARCHING, reconfigure = false))
        assertEquals(OnboardingStep.SEARCHING, OnboardingFlow.back(OnboardingStep.SENSOR_FOUND, reconfigure = false))
        assertEquals(OnboardingStep.SENSOR_FOUND, OnboardingFlow.back(OnboardingStep.SHARE_ACCOUNT, reconfigure = false))
    }

    @Test
    fun after_watch_reconfigure_ends_else_bluetooth_unless_already_allowed() {
        assertNull(OnboardingFlow.afterWatch(reconfigure = true, bluetoothAllowed = false))
        assertEquals(OnboardingStep.BLUETOOTH_PERMISSION, OnboardingFlow.afterWatch(reconfigure = false, bluetoothAllowed = false))
        assertEquals(OnboardingStep.SEARCHING, OnboardingFlow.afterWatch(reconfigure = false, bluetoothAllowed = true))
    }

    @Test
    fun start_needs_both_boxes() {
        assertFalse(OnboardingUiState(OnboardingStep.WELCOME, understood = true).canStart)
        assertFalse(OnboardingUiState(OnboardingStep.WELCOME, accepted = true).canStart)
        assertTrue(OnboardingUiState(OnboardingStep.WELCOME, understood = true, accepted = true).canStart)
    }

    @Test
    fun valid_fields_are_ready_with_spaces_in_code() {
        val input = WatchPairingValidator.validate(
            WatchPairingFields(address = "192.168.1.42:37415", code = "482 913", adbPort = 41235),
        )

        assertEquals(PairingInput.Ready("192.168.1.42", 37415, "482913", 41235), input)
    }

    @Test
    fun bad_address_code_or_missing_connection_port_are_refused() {
        assertTrue(WatchPairingValidator.validate(WatchPairingFields("192.168.1.42", "482913", 41235)) is PairingInput.Invalid)
        assertTrue(WatchPairingValidator.validate(WatchPairingFields("192.168.1.42:99999", "482913", 41235)) is PairingInput.Invalid)
        assertTrue(WatchPairingValidator.validate(WatchPairingFields("192.168.1.42:37415", "48291", 41235)) is PairingInput.Invalid)

        val noPort = WatchPairingValidator.validate(WatchPairingFields("192.168.1.42:37415", "482913", null))
        assertEquals(
            "Port de connexion non lu : reprenez la photo de l’écran de la montre.",
            (noPort as PairingInput.Invalid).message,
        )
    }

    @Test
    fun photo_fills_fields_and_keeps_typed_parts_it_missed() {
        val typed = WatchPairingFields(address = "10.0.0.2:1111", code = "123456")

        val full = WatchPairingValidator.fromOcr(typed, ip = "192.168.1.42", pairPort = 37415, pairCode = "482913", adbPort = 41235)
        assertEquals(WatchPairingFields("192.168.1.42:37415", "482913", 41235), full)

        val partial = WatchPairingValidator.fromOcr(typed, ip = "192.168.1.42", pairPort = null, pairCode = null, adbPort = 41235)
        assertEquals(WatchPairingFields("10.0.0.2:1111", "123456", 41235), partial)
    }
}
