@file:Suppress("DEPRECATION")

package com.glucoseforwatch.mobile.settings

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.glucoseforwatch.feature.dexcomshare.DexcomShareConfig
import com.glucoseforwatch.mobile.ble.CompanionSensorStore
import java.io.File

/** Dexcom Share account settings and server region. */
data class DexcomUserSettings(
    val username: String,
    val password: String,
    val server: String,
) {
    fun isConfigured(): Boolean = username.isNotBlank() && password.isNotBlank()
}

/**
 * Dexcom sign-in, encrypted value by value with [CredentialCipher] (Android Keystore key) in a
 * plain preferences file; the automatic send switch, not secret, in plain preferences.
 *
 * Migration from the old EncryptedSharedPreferences file runs once. The old file is kept for one
 * release so a failed migration loses nothing; the next release deletes it and drops security-crypto.
 * A value that cannot be decrypted clears the sign-in (the Dexcom sign-in screen shows again):
 * never plain text, never logged.
 */
class AppSettingsStore internal constructor(
    context: Context,
    private val cipher: CredentialCipher,
    legacyPrefs: () -> SharedPreferences?,
) {
    constructor(context: Context) : this(context, KeystoreCredentialCipher, { openLegacyPreferences(context.applicationContext) })

    private val appContext = context.applicationContext
    private val credentials: SharedPreferences = appContext.getSharedPreferences(CREDENTIALS_PREFS, Context.MODE_PRIVATE)
    private val prefs: SharedPreferences = appContext.getSharedPreferences(SETTINGS_PREFS, Context.MODE_PRIVATE)

    init {
        if (!credentials.getBoolean(KEY_MIGRATED, false)) migrate(legacyPrefs)
    }

    fun loadDexcomSettings(): DexcomUserSettings {
        val username = read(KEY_DEXCOM_USERNAME)
        val password = read(KEY_DEXCOM_PASSWORD)
        val server = read(KEY_DEXCOM_SERVER)
        if (username == null || password == null || server == null) {
            clearCredentials()
            return DexcomUserSettings("", "", DEFAULT_SERVER)
        }
        return DexcomUserSettings(username.trim(), password.trim(), server.trim().ifBlank { DEFAULT_SERVER })
    }

    fun saveDexcomSettings(settings: DexcomUserSettings) {
        writeCredentials(settings.username.trim(), settings.password.trim(), settings.server.trim().ifBlank { DEFAULT_SERVER })
    }

    fun clearDexcomSettings() {
        clearCredentials()
        setActiveSyncEnabled(false)
    }

    /** Until the user picks it in the drawer: on as soon as there is a source (Share account, or a sensor found in debug). */
    fun isActiveSyncEnabled(): Boolean =
        prefs.getBoolean(
            KEY_ACTIVE_SYNC_ENABLED,
            defaultActiveSync(
                shareConfigured = loadDexcomSettings().isConfigured(),
                sensorFound = CompanionSensorStore(appContext).load().sensorName != null,
            ),
        )

    fun setActiveSyncEnabled(enabled: Boolean) {
        prefs.edit()
            .putBoolean(KEY_ACTIVE_SYNC_ENABLED, enabled)
            .apply()
    }

    fun toDexcomShareConfig(applicationId: String): DexcomShareConfig {
        val settings = loadDexcomSettings()
        return DexcomShareConfig(
            username = settings.username,
            password = settings.password,
            server = settings.server,
            applicationId = applicationId,
        )
    }

    /** Missing key → its default; unreadable value → null (caller clears the sign-in). */
    private fun read(key: String): String? {
        val stored = credentials.getString(key, null) ?: return if (key == KEY_DEXCOM_SERVER) DEFAULT_SERVER else ""
        return runCatching { cipher.decrypt(stored) }.getOrNull()
    }

    private fun writeCredentials(username: String, password: String, server: String) {
        credentials.edit()
            .putString(KEY_DEXCOM_USERNAME, cipher.encrypt(username))
            .putString(KEY_DEXCOM_PASSWORD, cipher.encrypt(password))
            .putString(KEY_DEXCOM_SERVER, cipher.encrypt(server))
            .commit()
    }

    private fun clearCredentials() {
        credentials.edit()
            .remove(KEY_DEXCOM_USERNAME)
            .remove(KEY_DEXCOM_PASSWORD)
            .remove(KEY_DEXCOM_SERVER)
            .commit()
    }

    private fun migrate(legacyPrefs: () -> SharedPreferences?) {
        runCatching {
            val old = legacyPrefs() ?: return@runCatching
            val username = old.getString(KEY_DEXCOM_USERNAME, "").orEmpty().trim()
            val password = old.getString(KEY_DEXCOM_PASSWORD, "").orEmpty().trim()
            val server = old.getString(KEY_DEXCOM_SERVER, DEFAULT_SERVER).orEmpty().trim().ifBlank { DEFAULT_SERVER }
            if (username.isNotEmpty() || password.isNotEmpty()) writeCredentials(username, password, server)
            if (old.contains(KEY_ACTIVE_SYNC_ENABLED) && !prefs.contains(KEY_ACTIVE_SYNC_ENABLED)) {
                prefs.edit().putBoolean(KEY_ACTIVE_SYNC_ENABLED, old.getBoolean(KEY_ACTIVE_SYNC_ENABLED, false)).commit()
            }
        }
        // Marked done even on failure: the user signs in again instead of retrying every start.
        credentials.edit().putBoolean(KEY_MIGRATED, true).commit()
    }

    companion object {
        /** Default of the automatic send switch: Share is optional, a found sensor is enough. */
        fun defaultActiveSync(shareConfigured: Boolean, sensorFound: Boolean): Boolean = shareConfigured || sensorFound

        /** Old EncryptedSharedPreferences file, or null when it was never created. */
        private fun openLegacyPreferences(context: Context): SharedPreferences? {
            if (!File(context.dataDir, "shared_prefs/$LEGACY_PREFS.xml").exists()) return null
            val masterKey = MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()
            return EncryptedSharedPreferences.create(
                context,
                LEGACY_PREFS,
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
            )
        }

        private const val LEGACY_PREFS = "widget_g7_settings"
        private const val CREDENTIALS_PREFS = "gfw_credentials"
        private const val SETTINGS_PREFS = "gfw_settings"
        private const val KEY_MIGRATED = "migrated_from_encrypted_prefs"
        private const val KEY_DEXCOM_USERNAME = "dexcom_username"
        private const val KEY_DEXCOM_PASSWORD = "dexcom_password"
        private const val KEY_DEXCOM_SERVER = "dexcom_server"
        private const val KEY_ACTIVE_SYNC_ENABLED = "active_sync_enabled"
        private const val DEFAULT_SERVER = "OUS"
    }
}
