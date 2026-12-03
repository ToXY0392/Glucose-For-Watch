package com.glucoseforwatch.mobile.data

import android.content.Context
import com.glucoseforwatch.feature.dexcomshare.DexcomShareClient
import com.glucoseforwatch.feature.dexcomshare.DexcomShareConfig
import com.glucoseforwatch.mobile.BuildConfig
import com.glucoseforwatch.mobile.ble.SensorLinkGlucoseSource
import com.glucoseforwatch.mobile.ble.CompanionSensorLink
import com.glucoseforwatch.mobile.settings.AppSettingsStore

/**
 * Creates the [PhoneGlucoseSource]: in debug, real Bluetooth sensor (companion mode) with Dexcom Share
 * as fallback when an account is set; otherwise Dexcom Share.
 */
object PhoneGlucoseSourceFactory {
    const val SHARE_SOURCE_NAME = "dexcom-share"

    fun create(context: Context): PhoneGlucoseSource {
        if (BuildConfig.DEBUG) {
            val sensor = SensorLinkGlucoseSource(CompanionSensorLink.create(context))
            val share = runCatching { createShare(context) }.getOrNull() ?: return sensor
            return FallbackGlucoseSource(sensor, share)
        }
        return createShare(context)
    }

    private fun createShare(context: Context): PhoneGlucoseSource {
        val settingsConfig = AppSettingsStore(context)
            .toDexcomShareConfig(BuildConfig.DEXCOM_SHARE_APPLICATION_ID.trim())
        val buildConfig = DexcomShareConfig(
            username = "",
            password = "",
            server = "OUS",
            applicationId = BuildConfig.DEXCOM_SHARE_APPLICATION_ID.trim(),
        )
        val dexcomShareConfig = if (settingsConfig.isConfigured()) settingsConfig else buildConfig

        return if (dexcomShareConfig.isConfigured()) {
            object : PhoneGlucoseSource {
                override val sourceName: String = SHARE_SOURCE_NAME
                private val client = DexcomShareClient(dexcomShareConfig)

                override suspend fun latest() = client.latest()
            }
        } else {
            throw IllegalStateException("Aucune source glucose configurée.")
        }
    }
}
