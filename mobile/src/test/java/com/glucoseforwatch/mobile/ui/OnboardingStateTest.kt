package com.glucoseforwatch.mobile.ui

import com.glucoseforwatch.mobile.watch.WatchAdbTarget
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OnboardingStateTest {
    @Test
    fun first_launch_starts_on_welcome_reconfigure_on_watch_choice_sensor_change_on_search() {
        assertEquals(OnboardingStep.WELCOME, OnboardingFlow.start(reconfigure = false))
        assertEquals(OnboardingStep.CHOOSE_WATCH, OnboardingFlow.start(reconfigure = true))
        assertEquals(OnboardingStep.SEARCHING, OnboardingFlow.start(reconfigure = false, changeSensor = true))
    }

    @Test
    fun sensor_change_leaves_from_the_search() {
        assertNull(OnboardingFlow.back(OnboardingStep.SEARCHING, reconfigure = false, changeSensor = true))
        assertEquals(OnboardingStep.SEARCHING, OnboardingFlow.back(OnboardingStep.SENSOR_FOUND, reconfigure = false, changeSensor = true))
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
        assertEquals(OnboardingStep.SENSOR_FOUND, OnboardingFlow.back(OnboardingStep.BACKGROUND_SEND, reconfigure = false))
        assertEquals(OnboardingStep.BACKGROUND_SEND, OnboardingFlow.back(OnboardingStep.SHARE_ACCOUNT, reconfigure = false))
    }

    @Test
    fun after_watch_reconfigure_ends_else_bluetooth_unless_already_allowed() {
        assertNull(OnboardingFlow.afterWatch(reconfigure = true, bluetoothAllowed = false))
        assertEquals(OnboardingStep.BLUETOOTH_PERMISSION, OnboardingFlow.afterWatch(reconfigure = false, bluetoothAllowed = false))
        assertEquals(OnboardingStep.SEARCHING, OnboardingFlow.afterWatch(reconfigure = false, bluetoothAllowed = true))
    }

    @Test
    fun start_needs_all_three() {
        assertFalse(OnboardingUiState(OnboardingStep.WELCOME, understood = true, accepted = true).canStart)
        assertFalse(OnboardingUiState(OnboardingStep.WELCOME, accepted = true, privacyRead = true).canStart)
        assertFalse(OnboardingUiState(OnboardingStep.WELCOME, understood = true, privacyRead = true).canStart)
        assertTrue(OnboardingUiState(OnboardingStep.WELCOME, understood = true, accepted = true, privacyRead = true).canStart)
    }

    private val target = WatchAdbTarget("adb-3A251RTJWWKFFD-DKGmGk", "192.168.1.107", 36841, 45775)

    @Test
    fun found_watch_and_six_digits_are_ready() {
        assertEquals(PairingInput.Ready("192.168.1.107", 36841, "482913", 45775), WatchPairingValidator.validate("482913", target))
    }

    @Test
    fun no_watch_or_short_code_are_refused() {
        val noWatch = WatchPairingValidator.validate("482913", null)
        assertEquals(
            "Montre introuvable sur le Wi-Fi : sur la montre, touchez « Associer un nouvel appareil ».",
            (noWatch as PairingInput.Invalid).message,
        )
        assertTrue(WatchPairingValidator.validate("48291", target) is PairingInput.Invalid)
    }

    @Test
    fun typed_code_keeps_six_digits_only() {
        assertEquals("482913", WatchPairingValidator.cleanCode("48 29-13 7"))
        assertEquals("", WatchPairingValidator.cleanCode("abc"))
    }
}
