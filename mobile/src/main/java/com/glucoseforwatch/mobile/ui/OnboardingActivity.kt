package com.glucoseforwatch.mobile.ui

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.lifecycleScope
import com.glucoseforwatch.feature.watchinstall.WearDirectAdbInstaller
import com.glucoseforwatch.feature.watchinstall.WearEmbeddedApkRepository
import com.glucoseforwatch.feature.watchinstall.WearInstallOcr
import com.glucoseforwatch.feature.watchinstall.WearInstallOcrParser
import com.glucoseforwatch.mobile.MainActivity
import com.glucoseforwatch.mobile.BuildConfig
import com.glucoseforwatch.mobile.ble.CompanionSensorLink
import com.glucoseforwatch.mobile.ble.G7CompanionListener
import com.glucoseforwatch.mobile.ble.SensorLink
import com.glucoseforwatch.mobile.ble.SensorLinkState
import com.glucoseforwatch.mobile.ble.SimulatedSensorLink
import com.glucoseforwatch.mobile.settings.LaunchStateStore
import com.glucoseforwatch.mobile.settings.LegalConsentStore
import com.glucoseforwatch.mobile.ui.compose.OnboardingActions
import com.glucoseforwatch.mobile.ui.compose.OnboardingScreen
import com.glucoseforwatch.mobile.watch.WatchConnectionRepository
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.glucoseforwatch.mobile.ui.theme.setBleContent

/**
 * First launch (validated mockup v114): welcome, the watch part (choose, prepare, read the code
 * from a photo, pair + install over wireless ADB), Bluetooth permission, sensor search, optional
 * Dexcom Share. Leaving towards the home marks it done. Opened with [EXTRA_RECONFIGURE] from the
 * drawer, it runs the watch part only.
 */
class OnboardingActivity : ComponentActivity() {
    private val reconfigure: Boolean
        get() = intent.getBooleanExtra(EXTRA_RECONFIGURE, false)

    private var uiState by mutableStateOf(OnboardingUiState(step = OnboardingStep.WELCOME))
    private var configureJob: Job? = null
    private var searchJob: Job? = null

    // Debug: real sensor in companion mode (same as the home). Release keeps the simulation.
    private val sensorLink: SensorLink by lazy {
        if (BuildConfig.DEBUG) CompanionSensorLink.create(this) else SimulatedSensorLink(SimulatedSensorLink.Scenario.CONNECTED)
    }

    /** Listens while the search screen is shown: the sensor appears when the Dexcom app connects (≤ 5 min). */
    private val sensorListener by lazy { G7CompanionListener(this) {} }
    private var photoUri: Uri? = null
    private var photoFile: File? = null

    private val takePicture =
        registerForActivityResult(ActivityResultContracts.TakePicture()) { saved ->
            val uri = photoUri
            if (saved && uri != null) {
                readCodesFromPhoto(uri, photoFile)
            } else {
                photoFile?.delete()
                showMessage("Photo non prise. Réessayez.", error = true)
            }
        }

    private val requestCamera =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) launchCamera() else showMessage("Autorisez la caméra pour scanner l’écran de la montre.", error = true)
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
        uiState = savedInstanceState?.let(::restore) ?: uiState.copy(step = OnboardingFlow.start(reconfigure))
        if (uiState.step == OnboardingStep.CHOOSE_WATCH || uiState.selectedWatchId.isNotBlank()) loadWatches()
        if (uiState.step == OnboardingStep.SEARCHING) startSearch()
        setBleContent {
            BackHandler(onBack = ::goBack)
            OnboardingScreen(state = uiState, actions = actions)
        }
    }

    // The camera app can make Android recreate this screen: keep the step, the fields and the photo.
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        val state = uiState
        outState.putString(KEY_STEP, (if (state.step == OnboardingStep.CONFIGURING) OnboardingStep.READ_CODE else state.step).name)
        outState.putBoolean(KEY_UNDERSTOOD, state.understood)
        outState.putBoolean(KEY_ACCEPTED, state.accepted)
        outState.putString(KEY_WATCH_ID, state.selectedWatchId)
        outState.putString(KEY_ADDRESS, state.fields.address)
        outState.putString(KEY_CODE, state.fields.code)
        state.fields.adbPort?.let { outState.putInt(KEY_ADB_PORT, it) }
        outState.putString(KEY_DONE_NAME, state.doneWatchName)
        outState.putString(KEY_SENSOR_TITLE, state.sensorTitle)
        outState.putString(KEY_SENSOR_SERIAL, state.sensorSerial)
        photoFile?.let { outState.putString(KEY_PHOTO, it.absolutePath) }
    }

    private fun restore(saved: Bundle): OnboardingUiState {
        saved.getString(KEY_PHOTO)?.let { path ->
            val file = File(path)
            photoFile = file
            photoUri = FileProvider.getUriForFile(this, "${packageName}.fileprovider", file)
        }
        return OnboardingUiState(
            step = saved.getString(KEY_STEP)?.let { runCatching { OnboardingStep.valueOf(it) }.getOrNull() }
                ?: OnboardingFlow.start(reconfigure),
            understood = saved.getBoolean(KEY_UNDERSTOOD),
            accepted = saved.getBoolean(KEY_ACCEPTED),
            selectedWatchId = saved.getString(KEY_WATCH_ID).orEmpty(),
            fields = WatchPairingFields(
                address = saved.getString(KEY_ADDRESS).orEmpty(),
                code = saved.getString(KEY_CODE).orEmpty(),
                adbPort = if (saved.containsKey(KEY_ADB_PORT)) saved.getInt(KEY_ADB_PORT) else null,
            ),
            doneWatchName = saved.getString(KEY_DONE_NAME).orEmpty(),
            sensorTitle = saved.getString(KEY_SENSOR_TITLE).orEmpty(),
            sensorSerial = saved.getString(KEY_SENSOR_SERIAL).orEmpty(),
        )
    }

    private val actions =
        OnboardingActions(
            onBack = ::goBack,
            onUnderstoodChange = { uiState = uiState.copy(understood = it) },
            onAcceptedChange = { uiState = uiState.copy(accepted = it) },
            onOpenTerms = { startActivity(Intent(this, CguActivity::class.java)) },
            onOpenPrivacy = { startActivity(Intent(this, PrivacyPolicyActivity::class.java)) },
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
            onScan = ::openCamera,
            onAddressChange = { uiState = uiState.copy(fields = uiState.fields.copy(address = it)) },
            onCodeChange = { uiState = uiState.copy(fields = uiState.fields.copy(code = it)) },
            onConfigure = ::configureWatch,
            onCancelConfigure = ::cancelConfigure,
            onWatchDone = ::afterWatch,
            onAllowBluetooth = {
                if (bluetoothAllowed()) goTo(OnboardingStep.SEARCHING) else requestBluetooth.launch(BLUETOOTH_PERMISSIONS)
            },
            onBluetoothLater = ::completeToHome,
            onCancelSearch = ::completeToHome,
            onSensorContinue = { goTo(OnboardingStep.SHARE_ACCOUNT) },
            onConnectDexcom = ::completeToDexcom,
            onSkipDexcom = ::completeToHome,
        )

    private fun goTo(step: OnboardingStep) {
        uiState = uiState.copy(step = step, message = null)
        if (step == OnboardingStep.SEARCHING) startSearch() else stopSearch()
    }

    private fun goBack() {
        if (uiState.step == OnboardingStep.CONFIGURING) {
            cancelConfigure()
            return
        }
        val previous = OnboardingFlow.back(uiState.step, reconfigure)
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

    private fun openCamera() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            launchCamera()
        } else {
            requestCamera.launch(Manifest.permission.CAMERA)
        }
    }

    private fun launchCamera() {
        val file = File(cacheDir, "wear_install_ocr_${System.currentTimeMillis()}.jpg")
        val created = runCatching { file.parentFile?.mkdirs(); file.exists() || file.createNewFile() }.getOrDefault(false)
        if (!created) {
            showMessage("Impossible de préparer la photo. Réessayez.", error = true)
            return
        }
        photoFile = file
        photoUri = FileProvider.getUriForFile(this, "${packageName}.fileprovider", file).also { takePicture.launch(it) }
    }

    /** Reads the codes on the device (ML Kit), then deletes our own photo whatever happens. */
    private fun readCodesFromPhoto(uri: Uri, photo: File?) {
        uiState = uiState.copy(readingPhoto = true, message = null)
        lifecycleScope.launch {
            val parsed =
                withContext(Dispatchers.IO) {
                    try {
                        runCatching { WearInstallOcrParser.parse(WearInstallOcr.recognizeText(this@OnboardingActivity, uri)) }
                    } finally {
                        photo?.delete()
                    }
                }
            uiState = uiState.copy(readingPhoto = false)
            parsed.fold(
                onSuccess = { codes ->
                    val fields = WatchPairingValidator.fromOcr(uiState.fields, codes.ip, codes.pairPort, codes.pairCode, codes.adbPort)
                    val complete = WatchPairingValidator.validate(fields) is PairingInput.Ready
                    uiState = uiState.copy(fields = fields, codesDetected = complete)
                    if (!complete) showMessage("Certains codes n’ont pas été lus. Reprenez la photo, bien nette.", error = true)
                },
                onFailure = { showMessage("Impossible de lire la photo. Réessayez.", error = true) },
            )
        }
    }

    /** Pair, then install the embedded watch app; failures come back to the code screen. */
    private fun configureWatch() {
        val input = WatchPairingValidator.validate(uiState.fields)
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
                        val name = uiState.watches.firstOrNull { it.nodeId == uiState.selectedWatchId }?.displayName
                        uiState = uiState.copy(step = OnboardingStep.WATCH_DONE, doneWatchName = name ?: "Votre montre", message = null)
                    },
                    onFailure = { error ->
                        goTo(OnboardingStep.READ_CODE)
                        showMessage("La configuration a échoué : ${error.message ?: error.javaClass.simpleName}", error = true)
                    },
                )
            }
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
        if (BuildConfig.DEBUG) sensorListener.stop()
        super.onDestroy()
    }

    private fun stopSearch() {
        searchJob?.cancel()
        if (BuildConfig.DEBUG) sensorListener.stop()
    }

    /** Waits until the sensor link names a sensor, then shows it. */
    private fun startSearch() {
        searchJob?.cancel()
        if (BuildConfig.DEBUG) sensorListener.start()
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
                    if (BuildConfig.DEBUG) sensorListener.stop()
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
        private const val KEY_WATCH_ID = "watch_id"
        private const val KEY_ADDRESS = "address"
        private const val KEY_CODE = "code"
        private const val KEY_ADB_PORT = "adb_port"
        private const val KEY_DONE_NAME = "done_name"
        private const val KEY_PHOTO = "photo"
        private const val KEY_SENSOR_TITLE = "sensor_title"
        private const val KEY_SENSOR_SERIAL = "sensor_serial"
        private const val SEARCH_POLL_MS = 1_500L
        private val BLUETOOTH_PERMISSIONS =
            arrayOf(Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT)

        /** Watch part only, from the settings drawer. */
        fun reconfigureIntent(context: Context): Intent =
            Intent(context, OnboardingActivity::class.java).putExtra(EXTRA_RECONFIGURE, true)
    }
}
