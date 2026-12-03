package com.glucoseforwatch.mobile.ble

import com.glucoseforwatch.core.model.GlucoseReading
import com.glucoseforwatch.mobile.data.PhoneGlucoseSource

/** Feeds the sync engine from the Bluetooth sensor link. */
class SensorLinkGlucoseSource(private val link: SensorLink) : PhoneGlucoseSource {
    override val sourceName: String = "ble"

    override suspend fun latest(): GlucoseReading = when (val state = link.state()) {
        is SensorLinkState.Connected -> state.reading
        is SensorLinkState.Lost -> state.lastReading
        SensorLinkState.BluetoothOff -> throw IllegalStateException("Bluetooth désactivé.")
        SensorLinkState.PermissionMissing -> throw IllegalStateException("Autorisation Bluetooth manquante.")
        SensorLinkState.Searching -> throw IllegalStateException("Capteur introuvable.")
        is SensorLinkState.Found -> throw IllegalStateException("Capteur trouvé, en attente de la première lecture.")
    }
}
