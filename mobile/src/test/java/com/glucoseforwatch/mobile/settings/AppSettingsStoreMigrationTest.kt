package com.glucoseforwatch.mobile.settings

import android.content.Context
import android.content.SharedPreferences
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE, sdk = [28])
class AppSettingsStoreMigrationTest {
    /** Reversible stand-in for the Keystore cipher (Robolectric has no Keystore). */
    private object FakeCipher : CredentialCipher {
        override fun encrypt(plain: String) = "enc:" + plain.reversed()

        override fun decrypt(stored: String): String {
            require(stored.startsWith("enc:"))
            return stored.removePrefix("enc:").reversed()
        }
    }

    private lateinit var context: Context
    private lateinit var legacy: SharedPreferences

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        listOf("gfw_credentials", "gfw_settings", "legacy_test").forEach {
            context.getSharedPreferences(it, Context.MODE_PRIVATE).edit().clear().commit()
        }
        legacy = context.getSharedPreferences("legacy_test", Context.MODE_PRIVATE)
    }

    private fun store(old: SharedPreferences? = null) = AppSettingsStore(context, FakeCipher) { old }

    @Test
    fun old_sign_in_and_switch_are_carried_over_and_stored_encrypted() {
        legacy.edit()
            .putString("dexcom_username", "user@example.com")
            .putString("dexcom_password", "secret")
            .putString("dexcom_server", "US")
            .putBoolean("active_sync_enabled", false)
            .commit()

        val settings = store(legacy).loadDexcomSettings()

        assertEquals(DexcomUserSettings("user@example.com", "secret", "US"), settings)
        assertFalse(store().isActiveSyncEnabled())
        val raw = context.getSharedPreferences("gfw_credentials", Context.MODE_PRIVATE).getString("dexcom_password", null)
        assertNotEquals("secret", raw)
        // Old file kept for one release.
        assertEquals("secret", legacy.getString("dexcom_password", null))
    }

    @Test
    fun migration_runs_once() {
        store(legacy)
        legacy.edit().putString("dexcom_username", "late@example.com").putString("dexcom_password", "x").commit()

        assertFalse(store(legacy).loadDexcomSettings().isConfigured())
    }

    @Test
    fun empty_store_gives_empty_sign_in_with_default_server() {
        assertEquals(DexcomUserSettings("", "", "OUS"), store().loadDexcomSettings())
    }

    @Test
    fun save_then_load_round_trips() {
        store().saveDexcomSettings(DexcomUserSettings(" a@b.c ", "pw", ""))

        assertEquals(DexcomUserSettings("a@b.c", "pw", "OUS"), store().loadDexcomSettings())
    }

    @Test
    fun unreadable_value_clears_the_sign_in() {
        store().saveDexcomSettings(DexcomUserSettings("a@b.c", "pw", "US"))
        context.getSharedPreferences("gfw_credentials", Context.MODE_PRIVATE).edit().putString("dexcom_password", "garbage").commit()

        assertFalse(store().loadDexcomSettings().isConfigured())
        assertFalse(context.getSharedPreferences("gfw_credentials", Context.MODE_PRIVATE).contains("dexcom_username"))
    }

    @Test
    fun sign_out_clears_sign_in_and_turns_send_off() {
        val s = store()
        s.saveDexcomSettings(DexcomUserSettings("a@b.c", "pw", "US"))
        s.setActiveSyncEnabled(true)

        s.clearDexcomSettings()

        assertFalse(s.loadDexcomSettings().isConfigured())
        assertFalse(s.isActiveSyncEnabled())
        assertTrue(context.getSharedPreferences("gfw_settings", Context.MODE_PRIVATE).contains("active_sync_enabled"))
    }
}
