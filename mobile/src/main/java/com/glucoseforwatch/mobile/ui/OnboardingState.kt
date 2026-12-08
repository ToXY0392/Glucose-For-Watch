package com.glucoseforwatch.mobile.ui

import androidx.annotation.StringRes
import com.glucoseforwatch.mobile.R
import com.glucoseforwatch.mobile.watch.ConnectedWatchNode
import com.glucoseforwatch.mobile.watch.WatchAdbTarget

/** First-launch screens (validated mockup v114 + 2026-12-07): welcome, watch, Bluetooth and sensor, background sending, Dexcom Share. */
enum class OnboardingStep(@StringRes val stepLabel: Int?) {
    WELCOME(null),
    CHOOSE_WATCH(R.string.onboarding_step_1),
    PREPARE_WATCH(R.string.onboarding_step_1),
    READ_CODE(R.string.onboarding_step_1),
    CONFIGURING(R.string.onboarding_step_1),
    WATCH_DONE(R.string.onboarding_step_1),
    BLUETOOTH_PERMISSION(R.string.onboarding_step_2),
    SEARCHING(R.string.onboarding_step_3),
    SENSOR_FOUND(R.string.onboarding_step_3),
    BACKGROUND_SEND(null),
    SHARE_ACCOUNT(R.string.onboarding_optional),
}

/**
 * Pure navigation of the first-launch flow. [reconfigure]: opened from the drawer, watch part only.
 * [changeSensor]: opened from the drawer Capteur card, sensor search only.
 */
object OnboardingFlow {
    fun start(reconfigure: Boolean, changeSensor: Boolean = false): OnboardingStep =
        when {
            changeSensor -> OnboardingStep.SEARCHING
            reconfigure -> OnboardingStep.CHOOSE_WATCH
            else -> OnboardingStep.WELCOME
        }

    /** Step shown by Retour, or null when Retour leaves the flow. */
    fun back(step: OnboardingStep, reconfigure: Boolean, changeSensor: Boolean = false): OnboardingStep? =
        when (step) {
            OnboardingStep.WELCOME -> null
            OnboardingStep.CHOOSE_WATCH -> if (reconfigure) null else OnboardingStep.WELCOME
            OnboardingStep.PREPARE_WATCH -> OnboardingStep.CHOOSE_WATCH
            OnboardingStep.READ_CODE -> OnboardingStep.PREPARE_WATCH
            // Going back never replays an install: both return to the code screen.
            OnboardingStep.CONFIGURING -> OnboardingStep.READ_CODE
            OnboardingStep.WATCH_DONE -> OnboardingStep.READ_CODE
            OnboardingStep.BLUETOOTH_PERMISSION -> OnboardingStep.WATCH_DONE
            OnboardingStep.SEARCHING -> if (changeSensor) null else OnboardingStep.BLUETOOTH_PERMISSION
            OnboardingStep.SENSOR_FOUND -> OnboardingStep.SEARCHING
            OnboardingStep.BACKGROUND_SEND -> OnboardingStep.SENSOR_FOUND
            OnboardingStep.SHARE_ACCOUNT -> OnboardingStep.BACKGROUND_SEND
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
    /** Privacy policy read to the end and acknowledged (Welcome reader sheet). */
    val privacyRead: Boolean = false,
    val watches: List<ConnectedWatchNode> = emptyList(),
    val selectedWatchId: String = "",
    val code: String = "",
    /** The watch found on the Wi-Fi while it shows its pairing code; null while searching. */
    val watchTarget: WatchAdbTarget? = null,
    /** Nothing found after a while: the screen says what to check (the search goes on). */
    val watchNotFound: Boolean = false,
    val message: String? = null,
    val messageIsError: Boolean = false,
    val doneWatchName: String = "",
    val sensorTitle: String = "",
    val sensorSerial: String = "",
    /** Background sending screen: saved auto-send setting and battery exemption. */
    val autoSendEnabled: Boolean = true,
    val batteryUnrestricted: Boolean = false,
) {
    val canStart: Boolean
        get() = understood && accepted && privacyRead
}

/** Checked pairing input, ready for pair then install. */
sealed interface PairingInput {
    data class Ready(val host: String, val pairPort: Int, val code: String, val adbPort: Int) : PairingInput

    data class Invalid(@StringRes val message: Int) : PairingInput
}

object WatchPairingValidator {
    const val CODE_LENGTH = 6

    /** Typed text kept as the code: digits only, at most 6. */
    fun cleanCode(typed: String): String = typed.filter { it.isDigit() }.take(CODE_LENGTH)

    fun validate(code: String, target: WatchAdbTarget?): PairingInput {
        if (target == null) {
            return PairingInput.Invalid(R.string.pairing_watch_not_found)
        }
        if (code.length != CODE_LENGTH || !code.all { it.isDigit() }) {
            return PairingInput.Invalid(R.string.pairing_code_length)

        }
        return PairingInput.Ready(host = target.host, pairPort = target.pairPort, code = code, adbPort = target.connectPort)
    }
}
