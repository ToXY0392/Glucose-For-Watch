package com.glucoseforwatch.mobile.settings

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppSettingsStoreDefaultsTest {
    @Test
    fun automatic_send_is_on_with_a_found_sensor_and_no_share_account() {
        assertTrue(AppSettingsStore.defaultActiveSync(shareConfigured = false, sensorFound = true))
    }

    @Test
    fun automatic_send_is_on_with_a_share_account() {
        assertTrue(AppSettingsStore.defaultActiveSync(shareConfigured = true, sensorFound = false))
    }

    @Test
    fun automatic_send_is_off_without_any_source() {
        assertFalse(AppSettingsStore.defaultActiveSync(shareConfigured = false, sensorFound = false))
    }
}
