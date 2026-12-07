package com.glucoseforwatch.mobile.ui

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.glucoseforwatch.feature.watchinstall.WearDirectAdbInstaller
import com.glucoseforwatch.feature.watchinstall.WearEmbeddedApkRepository
import com.glucoseforwatch.mobile.MainActivity
import com.glucoseforwatch.mobile.battery.BatteryOptimizationHelper
import com.glucoseforwatch.mobile.settings.AppSettingsStore
import com.glucoseforwatch.mobile.sync.ActiveGlucoseSyncController
import com.glucoseforwatch.mobile.ble.CompanionSensorLink
import com.glucoseforwatch.mobile.ble.G7CompanionListener
import com.glucoseforwatch.mobile.ble.SensorLink
import com.glucoseforwatch.mobile.ble.SensorLinkState
import com.glucoseforwatch.mobile.settings.LaunchStateStore
import com.glucoseforwatch.mobile.settings.LegalConsentStore
import com.glucoseforwatch.mobile.ui.compose.OnboardingActions
import com.glucoseforwatch.mobile.ui.compose.OnboardingScreen
import com.glucoseforwatch.mobile.watch.WatchAdbDiscovery
import com.glucoseforwatch.mobile.watch.WatchStatusVerifier
import com.glucoseforwatch.mobile.watch.WatchConnectionRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.glucoseforwatch.mobile.ui.theme.setBleContent

/**
 * First launch (validated mockup v114): welcome, the watch part (choose, prepare, find the watch
 * on the Wi-Fi and type its code, pair + install over wireless ADB), Bluetooth permission, sensor search, optional
 * Dexcom Share. Leaving towards the home marks it done. Opened with [EXTRA_RECONFIGURE] from the
 * drawer, it runs the watch part only.
 */
class OnboardingActivity : ComponentActivity() {
    private val reconfigure: Boolean
        get() = intent.getBooleanExtra(EXTRA_RECONFIGURE, false)

    private val changeSensor: Boolean
        get() = intent.getBooleanExtra(EXTRA_CHANGE_SENSOR, false)

    private var uiState by mutableStateOf(OnboardingUiState(step = OnboardingStep.WELCOME))
    private var configureJob: Job? = null
    private var searchJob: Job? = null

    // Real sensor in companion mode (same as the home).
    private val sensorLink: SensorLink by lazy { CompanionSensorLink.create(this) }

    /** Listens while the search screen is shown: the sensor appears when the Dexcom app connects (≤ 5 min). */
    private val sensorListener by lazy { G7CompanionListener(this) {} }

    /** Finds the watch on the Wi-Fi while the code screen is shown. */
    private val watchDiscovery by lazy {
        WatchAdbDiscovery(this) { target ->
            uiState = uiState.copy(watchTarget = target, watchNotFound = target == null && uiState.watchNotFound)
        }
    }
    private var notFoundJob: Job? = null

    private val requestLocalNetwork =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) {
                startWatchDiscovery()
            } else {
                uiState = uiState.copy(watchNotFound = true)
                showMessage("Autorisez « Appareils à proximité » pour trouver la montre sur le Wi-Fi.", error = true)
            }
        }

    private val requestBluetooth =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { results ->
            if (results.isNotEmpty() && results.values.all { it }) {
                goTo(OnboardingStep.SEARCHING)
            } else {
                showMessage("Autorisation refusée. Vous pourrez l’accorder plus tard depuis l’accueil.", error = true)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        uiState = savedInstanceState?.let(::restore) ?: uiState.copy(step = OnboardingFlow.start(reconfigure, changeSensor))
        if (uiState.step == OnboardingStep.CHOOSE_WATCH || uiState.selectedWatchId.isNotBlank()) loadWatches()
        if (uiState.step == OnboardingStep.SEARCHING) startSearch()
        if (uiState.step == OnboardingStep.READ_CODE) startWatchDiscovery()
        setBleContent {
            BackHandler(onBack = ::goBack)
            OnboardingScreen(state = uiState, actions = actions)
        }
    }

    // Android may recreate this screen (permission dialog, rotation): keep the step and what was typed.
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        val state = uiState
        outState.putString(KEY_STEP, (if (state.step == OnboardingStep.CONFIGURING) OnboardingStep.READ_CODE else state.step).name)
        outState.putBoolean(KEY_UNDERSTOOD, state.understood)
        outState.putBoolean(KEY_ACCEPTED, state.accepted)
        outState.putBoolean(KEY_PRIVACY_READ, state.privacyRead)
        outState.putString(KEY_WATCH_ID, state.selectedWatchId)
        outState.putString(KEY_CODE, state.code)
        outState.putString(KEY_DONE_NAME, state.doneWatchName)
        outState.putString(KEY_SENSOR_TITLE, state.sensorTitle)
        outState.putString(KEY_SENSOR_SERIAL, state.sensorSerial)
    }

    // The watch itself is found again by the search, never saved.
    private fun restore(saved: Bundle): OnboardingUiState =
        OnboardingUiState(
            step = saved.getString(KEY_STEP)?.let { runCatching { OnboardingStep.valueOf(it) }.getOrNull() }
                ?: OnboardingFlow.start(reconfigure, changeSensor),
            understood = saved.getBoolean(KEY_UNDERSTOOD),
            accepted = saved.getBoolean(KEY_ACCEPTED),
            privacyRead = saved.getBoolean(KEY_PRIVACY_READ),
            selectedWatchId = saved.getString(KEY_WATCH_ID).orEmpty(),
            code = saved.getString(KEY_CODE).orEmpty(),
            doneWatchName = saved.getString(KEY_DONE_NAME).orEmpty(),
            sensorTitle = saved.getString(KEY_SENSOR_TITLE).orEmpty(),
            sensorSerial = saved.getString(KEY_SENSOR_SERIAL).orEmpty(),
        )

    private val actions =
        OnboardingActions(
            onBack = ::goBack,
            onUnderstoodChange = { uiState = uiState.copy(understood = it) },
            onAcceptedChange = { uiState = uiState.copy(accepted = it) },
            onPrivacyReadChange = { uiState = uiState.copy(privacyRead = it) },
            onStart = {
                if (uiState.canStart) {
                    LegalConsentStore(this).markAcceptedCurrentVersion()
                    goTo(OnboardingStep.CHOOSE_WATCH)
                    loadWatches()
                }
            },
            onSelectWatch = { watch -> uiState = uiState.copy(selectedWatchId = watch.nodeId) },
            onWatchChosen = {
                uiState.watches.firstOrNull { it.nodeId == uiState.selectedWatchId }
                    ?.let { WatchConnectionRepository(this).savePreferredWatch(it) }
                goTo(OnboardingStep.PREPARE_WATCH)
            },
            onWatchPrepared = { goTo(OnboardingStep.READ_CODE) },
            onCodeChange = { uiState = uiState.copy(code = WatchPairingValidator.cleanCode(it)) },
            onConfigure = ::configureWatch,
            onCancelConfigure = ::cancelConfigure,
            onWatchDone = ::afterWatch,
            onAllowBluetooth = {
                if (bluetoothAllowed()) goTo(OnboardingStep.SEARCHING) else requestBluetooth.launch(BLUETOOTH_PERMISSIONS)
            },
            onBluetoothLater = ::completeToHome,
            onCancelSearch = { if (changeSensor) finish() else completeToHome() },
            onSensorContinue = { if (changeSensor) finish() else goTo(OnboardingStep.BACKGROUND_SEND) },
            onAutoSendChange = { enabled ->
                AppSettingsStore(this).setActiveSyncEnabled(enabled)
                if (enabled) ActiveGlucoseSyncController.start(this) else ActiveGlucoseSyncController.stop(this)
                uiState = uiState.copy(autoSendEnabled = enabled)
            },
            onAllowBattery = ::requestBatteryExemption,
            onBackgroundContinue = { goTo(OnboardingStep.SHARE_ACCOUNT) },
            onConnectDexcom = ::completeToDexcom,
            onSkipDexcom = ::completeToHome,
        )

    private fun goTo(step: OnboardingStep) {
        uiState = uiState.copy(step = step, message = null)
        if (step == OnboardingStep.SEARCHING) startSearch() else stopSearch()
        if (step == OnboardingStep.READ_CODE) startWatchDiscovery() else stopWatchDiscovery()
        if (step == OnboardingStep.BACKGROUND_SEND) loadBackgroundSettings()
    }

    // Back from Android's battery dialog: show the new state.
    override fun onResume() {
        super.onResume()
        if (uiState.step == OnboardingStep.BACKGROUND_SEND) loadBackgroundSettings()
    }

    private fun loadBackgroundSettings() {
        lifecycleScope.launch {
            val (autoSend, unrestricted) =
                withContext(Dispatchers.IO) {
                    AppSettingsStore(this@OnboardingActivity).isActiveSyncEnabled() to
                        BatteryOptimizationHelper(this@OnboardingActivity).loadStatus().isProtectedFromOptimization
                }
            uiState = uiState.copy(autoSendEnabled = autoSend, batteryUnrestricted = unrestricted)
        }
    }

    /** Android's « Autoriser » dialog for this app only; app info page if the phone has none. */
    private fun requestBatteryExemption() {
        try {
            startActivity(BatteryOptimizationHelper(this).buildSettingsIntent())
        } catch (_: ActivityNotFoundException) {
            runCatching {
                startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")))
            }
        }
    }

    private fun goBack() {
        if (uiState.step == OnboardingStep.CONFIGURING) {
            cancelConfigure()
            return
        }
        val previous = OnboardingFlow.back(uiState.step, reconfigure, changeSensor)
        if (previous == null) finish() else goTo(previous)
    }

    private fun loadWatches() {
        lifecycleScope.launch {
            val status = WatchConnectionRepository(this@OnboardingActivity).loadStatus()
            uiState =
                uiState.copy(
                    watches = status.connectedWatches,
                    selectedWatchId = uiState.selectedWatchId.ifBlank { status.nodeId },
                )
        }
    }

    /** Android 17+ blocks the local network until "Appareils à proximité" is allowed. */
    private fun startWatchDiscovery() {
        if (Build.VERSION.SDK_INT >= ANDROID_17 &&
            ContextCompat.checkSelfPermission(this, LOCAL_NETWORK) != PackageManager.PERMISSION_GRANTED
        ) {
            requestLocalNetwork.launch(LOCAL_NETWORK)
            return
        }
        uiState = uiState.copy(watchTarget = null, watchNotFound = false)
        watchDiscovery.start()
        notFoundJob?.cancel()
        notFoundJob =
            lifecycleScope.launch {
                delay(NOT_FOUND_AFTER_MS)
                if (uiState.watchTarget == null) uiState = uiState.copy(watchNotFound = true)
            }
    }

    private fun stopWatchDiscovery() {
        notFoundJob?.cancel()
        watchDiscovery.stop()
    }

    /** Pair, then install the embedded watch app; failures come back to the code screen. */
    private fun configureWatch() {
        val input = WatchPairingValidator.validate(uiState.code, uiState.watchTarget)
        if (input is PairingInput.Invalid) {
            showMessage(input.message, error = true)
            return
        }
        input as PairingInput.Ready
        val apk = WearEmbeddedApkRepository(this).copyToCacheForShare()
        if (apk == null || !apk.exists()) {
            showMessage("Le fichier de l’appli montre manque dans cette version. Réinstallez Glucose For Watch.", error = true)
            return
        }
        goTo(OnboardingStep.CONFIGURING)
        configureJob =
            lifecycleScope.launch {
                val result =
                    withContext(Dispatchers.IO) {
                        runCatching {
                            WearDirectAdbInstaller.pair(input.host, input.pairPort, input.code)
                            WearDirectAdbInstaller.installApk(input.host, input.adbPort, apk)
                        }
                    }
                if (uiState.step != OnboardingStep.CONFIGURING) return@launch
                result.fold(
                    onSuccess = {
                        val confirmed = watchAppConfirmed(uiState.selectedWatchId)
                        if (uiState.step != OnboardingStep.CONFIGURING) return@launch
                        val name = uiState.watches.firstOrNull { it.nodeId == uiState.selectedWatchId }?.displayName
                        uiState =
                            uiState.copy(
                                step = OnboardingStep.WATCH_DONE,
                                doneWatchName = name ?: "Votre montre",
                                message = if (confirmed) null else NOT_CONFIRMED_MESSAGE,
                                messageIsError = !confirmed,
                            )
                    },
                    onFailure = { error ->
                        goTo(OnboardingStep.READ_CODE)
                        showMessage("La configuration a échoué : ${error.message ?: error.javaClass.simpleName}", error = true)
                    },
                )
            }
    }

    /**
     * The install went to a host found on the Wi-Fi: ask the watch chosen on screen 2 (by its Data Layer
     * node) whether the app is now there. Up to ~20 s, since a freshly installed app may answer late.
     */
    private suspend fun watchAppConfirmed(nodeId: String): Boolean {
        if (nodeId.isBlank()) return false
        repeat(STATUS_ATTEMPTS) {
            val status = runCatching { WatchStatusVerifier(this).requestStatus(nodeId) }.getOrNull()
            if (status?.appInstalled == true) return true
        }
        return false
    }

    private fun cancelConfigure() {
        configureJob?.cancel()
        configureJob = null
        goTo(OnboardingStep.READ_CODE)
    }

    private fun afterWatch() {
        val next = OnboardingFlow.afterWatch(reconfigure, bluetoothAllowed())
        if (next == null) finish() else goTo(next)
    }

    /** Android 12+ asks for "Appareils à proximité"; older versions grant Bluetooth at install. */
    private fun bluetoothAllowed(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
            BLUETOOTH_PERMISSIONS.all { ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED }

    override fun onDestroy() {
        stopWatchDiscovery()
        sensorListener.stop()
        super.onDestroy()
    }

    private fun stopSearch() {
        searchJob?.cancel()
        sensorListener.stop()
    }

    /** Waits until the sensor link names a sensor, then shows it. */
    private fun startSearch() {
        searchJob?.cancel()
        sensorListener.start()
        searchJob =
            lifecycleScope.launch {
                while (true) {
                    delay(SEARCH_POLL_MS)
                    val name = when (val link = sensorLink.state()) {
                        is SensorLinkState.Found -> link.sensorName
                        is SensorLinkState.Connected -> link.sensorName
                        is SensorLinkState.Lost -> link.sensorName
                        else -> null
                    } ?: continue
                    uiState = uiState.copy(
                        step = OnboardingStep.SENSOR_FOUND,
                        sensorTitle = BleHomeStateMapper.sensorTitle(name),
                        sensorSerial = name,
                    )
                    sensorListener.stop()
                    break
                }
            }
    }

    private fun completeToHome() {
        LaunchStateStore(this).markOnboardingCompleted()
        startActivity(Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP))
        finish()
    }

    /** Home underneath, the existing Dexcom sign-in on top: backing out of it lands on the home. */
    private fun completeToDexcom() {
        LaunchStateStore(this).markOnboardingCompleted()
        startActivities(
            arrayOf(
                Intent(this, MainActivity::class.java),
                Intent(this, DexcomEntryActivity::class.java),
            ),
        )
        finish()
    }

    private fun showMessage(text: String, error: Boolean) {
        uiState = uiState.copy(message = text, messageIsError = error)
    }

    companion object {
        private const val EXTRA_RECONFIGURE = "reconfigure"
        private const val KEY_STEP = "step"
        private const val KEY_UNDERSTOOD = "understood"
        private const val KEY_ACCEPTED = "accepted"
        private const val KEY_PRIVACY_READ = "privacy_read"
        private const val EXTRA_CHANGE_SENSOR = "change_sensor"
        private const val KEY_WATCH_ID = "watch_id"
        private const val KEY_CODE = "code"
        private const val KEY_DONE_NAME = "done_name"
        private const val KEY_SENSOR_TITLE = "sensor_title"
        private const val KEY_SENSOR_SERIAL = "sensor_serial"
        private const val SEARCH_POLL_MS = 1_500L
        private const val NOT_FOUND_AFTER_MS = 20_000L

        /** WatchStatusVerifier waits 4 s per request: 5 tries ≈ 20 s. */
        private const val STATUS_ATTEMPTS = 5
        private const val NOT_CONFIRMED_MESSAGE =
            "Installée, mais la montre n’a pas encore répondu. Ouvrez l’appli sur la montre."
        private const val ANDROID_17 = 37
        private const val LOCAL_NETWORK = "android.permission.ACCESS_LOCAL_NETWORK"
        private val BLUETOOTH_PERMISSIONS =
            arrayOf(Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT)

        /** Watch part only, from the settings drawer. */
        fun reconfigureIntent(context: Context): Intent =
            Intent(context, OnboardingActivity::class.java).putExtra(EXTRA_RECONFIGURE, true)

        /** Sensor search only, from the drawer Capteur card (the old sensor is already forgotten). */
        fun changeSensorIntent(context: Context): Intent =
            Intent(context, OnboardingActivity::class.java).putExtra(EXTRA_CHANGE_SENSOR, true)
    }
}
