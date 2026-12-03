package com.glucoseforwatch.mobile.data

import android.content.Context
import com.glucoseforwatch.feature.dexcomshare.DexcomShareClient
import com.glucoseforwatch.feature.dexcomshare.DexcomShareConfig
import com.glucoseforwatch.mobile.BuildConfig
import com.glucoseforwatch.mobile.ble.SensorLinkGlucoseSource
import com.glucoseforwatch.mobile.ble.SimulatedSensorLink
import com.glucoseforwatch.mobile.settings.AppSettingsStore

/** Creates the [PhoneGlucoseSource]: simulated Bluetooth sensor in debug, Dexcom Share otherwise. */
object PhoneGlucoseSourceFactory {
    fun create(context: Context): PhoneGlucoseSource {
        if (BuildConfig.DEBUG) {
            return SensorLinkGlucoseSource(SimulatedSensorLink(SimulatedSensorLink.Scenario.CONNECTED))
        }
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
                override val sourceName: String = "dexcom-share"
                private val client = DexcomShareClient(dexcomShareConfig)

                override suspend fun latest() = client.latest()
            }
        } else {
            throw IllegalStateException("Aucune source glucose configurée.")
        }
    }
}
