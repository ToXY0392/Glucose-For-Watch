package com.glucoseforwatch.mobile

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.glucoseforwatch.mobile.ble.SensorLink
import com.glucoseforwatch.mobile.ble.SimulatedSensorLink
import com.glucoseforwatch.mobile.settings.AppSettingsStore
import com.glucoseforwatch.mobile.sync.ActiveGlucoseSyncController
import com.glucoseforwatch.mobile.sync.PhoneAutoSyncScheduler
import com.glucoseforwatch.mobile.sync.PhoneGlucoseSyncEngine
import com.glucoseforwatch.mobile.ui.BleHomeStateLoader
import com.glucoseforwatch.mobile.ui.BleHomeUiState
import com.glucoseforwatch.mobile.ui.BleSensorAction
import com.glucoseforwatch.mobile.ui.ManualSyncFeedbackFormatter
import com.glucoseforwatch.mobile.R
import com.glucoseforwatch.mobile.ui.AboutActivity
import com.glucoseforwatch.mobile.ui.GlucoseUnitSettingsActivity
import com.glucoseforwatch.mobile.ui.WatchSetupActivity
import com.glucoseforwatch.mobile.ui.WearInstallerActivity
import com.glucoseforwatch.mobile.ui.compose.BleHomeScreen
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Bluetooth-first home: sensor, link to the watch, watch, settings rows and manual send. */
class MainActivity : ComponentActivity() {
    // Simulated until a real Bluetooth transport exists.
    private val sensorLink: SensorLink = SimulatedSensorLink(SimulatedSensorLink.Scenario.CONNECTED)
    private val snackbarHostState = SnackbarHostState()
    private var homeState by mutableStateOf<BleHomeUiState?>(null)
    private var syncBusy by mutableStateOf(false)

    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { /* denied is OK */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val dark = isSystemInDarkTheme()
            val colorScheme = when {
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
                    if (dark) dynamicDarkColorScheme(this) else dynamicLightColorScheme(this)
                dark -> darkColorScheme()
                else -> lightColorScheme()
            }
            MaterialTheme(colorScheme = colorScheme) {
                BleHomeScreen(
                    state = homeState,
                    syncEnabled = !syncBusy,
                    snackbarHostState = snackbarHostState,
                    onSensorActionClick = { action ->
                        when (action) {
                            BleSensorAction.ENABLE_BLUETOOTH -> openBluetoothSettings()
                            BleSensorAction.GRANT_PERMISSION -> openAppDetailsSettings()
                        }
                    },
                    onSyncClick = { lifecycleScope.launch { runManualSync() } },
                    onWatchClick = { openWatchSetup() },
                    onUnitClick = { openGlucoseUnitSettings() },
                    onBatteryClick = { openBatterySettings() },
                    onAboutClick = { openAbout() },
                )
            }
        }

        scheduleAutoSyncIfReady()
        requestNotificationPermissionIfNeeded()
        // While visible: reload now, then on a tick so new readings and "N min" ages stay current.
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                while (true) {
                    refreshHome()
                    delay(HOME_REFRESH_INTERVAL_MS)
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        scheduleAutoSyncIfReady()
    }

    private fun refreshHome() {
        lifecycleScope.launch {
            homeState = BleHomeStateLoader.load(this@MainActivity, sensorLink)
        }
    }

    private suspend fun runManualSync() {
        syncBusy = true

        try {
            val settingsStore = AppSettingsStore(this)
            if (!BuildConfig.DEBUG && !settingsStore.loadDexcomSettings().isConfigured()) {
                snackbarHostState.showSnackbar(getString(R.string.manual_sync_dexcom_off))
                return
            }

            // One pass only: the engine is serialized with the foreground service loop.
            val result =
                PhoneGlucoseSyncEngine(this).run(
                    triggeredFromWatch = false,
                    forcePushCurrentReading = true,
                )
            syncBusy = false
            refreshHome()
            snackbarHostState.showSnackbar(ManualSyncFeedbackFormatter.format(this, result))
        } finally {
            refreshHome()
            syncBusy = false
        }
    }

    private fun openBluetoothSettings() {
        runCatching { startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS)) }
    }

    private fun openWatchSetup() {
        startActivity(Intent(this, WatchSetupActivity::class.java))
    }

    private fun openGlucoseUnitSettings() {
        startActivity(Intent(this, GlucoseUnitSettingsActivity::class.java))
    }

    private fun openAbout() {
        startActivity(Intent(this, AboutActivity::class.java))
    }

    private fun openWearInstaller() {
        startActivity(Intent(this, WearInstallerActivity::class.java))
    }

    private fun openBatterySettings() {
        runCatching {
            startActivity(com.glucoseforwatch.mobile.battery.BatteryOptimizationHelper(this).buildSettingsIntent())
        }
    }

    private fun scheduleAutoSyncIfReady() {
        val settingsStore = AppSettingsStore(this)
        if (!BuildConfig.DEBUG && !settingsStore.loadDexcomSettings().isConfigured()) {
            return
        }
        if (settingsStore.isActiveSyncEnabled()) {
            ActiveGlucoseSyncController.start(this)
        } else {
            PhoneAutoSyncScheduler.schedule(this, delayMs = 5_000L)
        }
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return
        }
        if (
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }

    private fun openAppDetailsSettings() {
        val appDetailsIntent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.parse("package:$packageName")
        }

        try {
            startActivity(appDetailsIntent)
        } catch (_: ActivityNotFoundException) {
            // No settings activity available on this device.
        }
    }

    private companion object {
        const val HOME_REFRESH_INTERVAL_MS = 30_000L
    }
}
