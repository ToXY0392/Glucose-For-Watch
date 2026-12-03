package com.glucoseforwatch.mobile.ui

import com.glucoseforwatch.mobile.watch.ConnectedWatchNode

/** First-launch screens (validated mockup v114): welcome, watch, Bluetooth and sensor, Dexcom Share. */
enum class OnboardingStep(val stepLabel: String?) {
    WELCOME(null),
    CHOOSE_WATCH("Étape 1 sur 3"),
    PREPARE_WATCH("Étape 1 sur 3"),
    READ_CODE("Étape 1 sur 3"),
    CONFIGURING("Étape 1 sur 3"),
    WATCH_DONE("Étape 1 sur 3"),
    BLUETOOTH_PERMISSION("Étape 2 sur 3"),
    SEARCHING("Étape 3 sur 3"),
    SENSOR_FOUND("Étape 3 sur 3"),
    SHARE_ACCOUNT("Facultatif"),
}

/** Pure navigation of the first-launch flow. [reconfigure]: opened from the drawer, watch part only. */
object OnboardingFlow {
    fun start(reconfigure: Boolean): OnboardingStep =
        if (reconfigure) OnboardingStep.CHOOSE_WATCH else OnboardingStep.WELCOME

    /** Step shown by Retour, or null when Retour leaves the flow. */
    fun back(step: OnboardingStep, reconfigure: Boolean): OnboardingStep? =
        when (step) {
            OnboardingStep.WELCOME -> null
            OnboardingStep.CHOOSE_WATCH -> if (reconfigure) null else OnboardingStep.WELCOME
            OnboardingStep.PREPARE_WATCH -> OnboardingStep.CHOOSE_WATCH
            OnboardingStep.READ_CODE -> OnboardingStep.PREPARE_WATCH
            // Going back never replays an install: both return to the code screen.
            OnboardingStep.CONFIGURING -> OnboardingStep.READ_CODE
            OnboardingStep.WATCH_DONE -> OnboardingStep.READ_CODE
            OnboardingStep.BLUETOOTH_PERMISSION -> OnboardingStep.WATCH_DONE
            OnboardingStep.SEARCHING -> OnboardingStep.BLUETOOTH_PERMISSION
            OnboardingStep.SENSOR_FOUND -> OnboardingStep.SEARCHING
            OnboardingStep.SHARE_ACCOUNT -> OnboardingStep.SENSOR_FOUND
        }

    /** After the watch: drawer reconfigure ends there (null); else Bluetooth, skipped when already allowed. */
    fun afterWatch(reconfigure: Boolean, bluetoothAllowed: Boolean): OnboardingStep? =
        when {
            reconfigure -> null
            bluetoothAllowed -> OnboardingStep.SEARCHING
            else -> OnboardingStep.BLUETOOTH_PERMISSION
        }
}

/** Everything the first-launch screens show. */
data class OnboardingUiState(
    val step: OnboardingStep,
    val understood: Boolean = false,
    val accepted: Boolean = false,
    val watches: List<ConnectedWatchNode> = emptyList(),
    val selectedWatchId: String = "",
    val fields: WatchPairingFields = WatchPairingFields(),
    val readingPhoto: Boolean = false,
    val codesDetected: Boolean = false,
    val message: String? = null,
    val messageIsError: Boolean = false,
    val doneWatchName: String = "",
    val sensorTitle: String = "",
    val sensorSerial: String = "",
) {
    val canStart: Boolean
        get() = understood && accepted
}

/** What the code screen holds: typed or read from the watch photo. Connection port is photo-only. */
data class WatchPairingFields(
    val address: String = "",
    val code: String = "",
    val adbPort: Int? = null,
)

/** Checked pairing input, ready for pair then install. */
sealed interface PairingInput {
    data class Ready(val host: String, val pairPort: Int, val code: String, val adbPort: Int) : PairingInput

    data class Invalid(val message: String) : PairingInput
}

object WatchPairingValidator {
    private val addressPattern = Regex("""^\s*(\d{1,3}(?:\.\d{1,3}){3})\s*:\s*(\d{1,5})\s*$""")

    fun validate(fields: WatchPairingFields): PairingInput {
        val match = addressPattern.matchEntire(fields.address)
        val port = match?.groupValues?.get(2)?.toIntOrNull()
        if (match == null || port == null || port !in 1..65535) {
            return PairingInput.Invalid("Saisissez l’adresse et le port affichés sur la montre, par exemple 192.168.1.42:37415.")
        }
        val code = fields.code.filter { !it.isWhitespace() }
        if (code.length != 6 || !code.all { it.isDigit() }) {
            return PairingInput.Invalid("Le code d’association compte 6 chiffres.")
        }
        val adbPort = fields.adbPort
            ?: return PairingInput.Invalid("Port de connexion non lu : reprenez la photo de l’écran de la montre.")
        return PairingInput.Ready(host = match.groupValues[1], pairPort = port, code = code, adbPort = adbPort)
    }

    /** Fields filled from the watch photo; null parts keep what was typed. */
    fun fromOcr(
        current: WatchPairingFields,
        ip: String?,
        pairPort: Int?,
        pairCode: String?,
        adbPort: Int?,
    ): WatchPairingFields =
        current.copy(
            address = if (ip != null && pairPort != null) "$ip:$pairPort" else current.address,
            code = pairCode ?: current.code,
            adbPort = adbPort ?: current.adbPort,
        )
}
