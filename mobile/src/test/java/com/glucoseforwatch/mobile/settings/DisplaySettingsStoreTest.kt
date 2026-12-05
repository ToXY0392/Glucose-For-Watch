package com.glucoseforwatch.mobile.settings

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE, sdk = [28])
class DisplaySettingsStoreTest {
    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        context.getSharedPreferences("widget_g7_display_settings", Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
    }

    @Test
    fun appearance_defaults_to_light() {
        assertEquals(AppearanceMode.LIGHT, DisplaySettingsStore(context).loadAppearanceMode())
    }

    @Test
    fun appearance_is_saved_and_reloaded() {
        DisplaySettingsStore(context).saveAppearanceMode(AppearanceMode.DARK)

        assertEquals(AppearanceMode.DARK, DisplaySettingsStore(context).loadAppearanceMode())
    }

    @Test
    fun unknown_stored_appearance_falls_back_to_light() {
        assertEquals(AppearanceMode.LIGHT, AppearanceMode.fromStorage("AUTO"))
        assertEquals(AppearanceMode.LIGHT, AppearanceMode.fromStorage(null))
    }
}
