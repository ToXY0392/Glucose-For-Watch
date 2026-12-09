package com.glucoseforwatch.wear.data

import android.content.Context
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE, sdk = [30])
class PhoneMessageTextTest {
    private val context: Context get() = RuntimeEnvironment.getApplication()

    @Test
    @Config(qualifiers = "en")
    fun known_phone_text_is_translated() {
        assertEquals("Bluetooth is off.", PhoneMessageText.localize(context, "Bluetooth désactivé."))
    }

    @Test
    @Config(qualifiers = "en")
    fun degraded_suffix_is_translated_with_its_base() {
        val message = "Aucune nouvelle mesure Mode dégradé montre actif (< 20 % batterie) : cadence réduite."
        assertEquals("No new reading Watch low-battery mode (< 20%): fewer updates.", PhoneMessageText.localize(context, message))
    }

    @Test
    @Config(qualifiers = "en")
    fun unknown_text_is_kept() {
        assertEquals("Share HTTP 500", PhoneMessageText.localize(context, "Share HTTP 500"))
    }

    @Test
    @Config(qualifiers = "fr")
    fun french_stays_identical() {
        assertEquals("Bluetooth désactivé.", PhoneMessageText.localize(context, "Bluetooth désactivé."))
    }
}
