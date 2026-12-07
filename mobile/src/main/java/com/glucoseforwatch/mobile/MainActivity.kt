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
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import com.glucoseforwatch.mobile.ui.compose.IntroScreen
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.glucoseforwatch.mobile.ble.CompanionSensorLink
import com.glucoseforwatch.mobile.ble.CompanionSensorStore
import com.glucoseforwatch.mobile.ble.SensorLink
import com.glucoseforwatch.mobile.settings.AppSettingsStore
import com.glucoseforwatch.mobile.sync.ActiveGlucoseSyncController
import com.glucoseforwatch.mobile.sync.PendingPushQueue
import com.glucoseforwatch.mobile.sync.PhoneAutoSyncScheduler
import com.glucoseforwatch.mobile.sync.PhoneGlucoseSyncEngine
import com.glucoseforwatch.mobile.ui.BleHomeStateLoader
import com.glucoseforwatch.mobile.ui.BleHomeUiState
import com.glucoseforwatch.mobile.ui.BleSensorAction
import com.glucoseforwatch.mobile.ui.ManualSyncFeedbackFormatter
import com.glucoseforwatch.mobile.R
import com.glucoseforwatch.mobile.ui.CguActivity
import com.glucoseforwatch.mobile.ui.DexcomEntryActivity
import com.glucoseforwatch.mobile.ui.MedicalWarningActivity
import com.glucoseforwatch.mobile.ui.NoticeActivity
import com.glucoseforwatch.mobile.ui.OnboardingActivity
import com.glucoseforwatch.mobile.ui.PrivacyPolicyActivity
import com.glucoseforwatch.mobile.ui.SettingsDrawerStateLoader
import com.glucoseforwatch.mobile.ui.SettingsDrawerUiState
import com.glucoseforwatch.mobile.ui.compose.BleHomeScreen
import com.glucoseforwatch.mobile.ui.compose.LegalPage
import com.glucoseforwatch.mobile.ui.compose.SettingsDrawerActions
import com.glucoseforwatch.mobile.settings.AppearanceMode
import com.glucoseforwatch.mobile.settings.DisplaySettingsStore
import com.glucoseforwatch.mobile.ui.theme.BleTheme
import com.glucoseforwatch.mobile.ui.theme.NoTouchHighlight
import com.glucoseforwatch.mobile.ui.theme.bleSystemBarStyle
import com.glucoseforwatch.mobile.ui.theme.isDark
import com.glucoseforwatch.mobile.watch.WatchConnectionRepository
import com.glucoseforwatch.core.model.GlucoseDisplayUnit
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Bluetooth-first home: watch card (with manual send), sensor card, settings drawer. */
class MainActivity : ComponentActivity() {
    // Real sensor in companion mode (readings saved by the sync service).
    private val sensorLink: SensorLink by lazy { CompanionSensorLink.create(this) }
    private val snackbarHostState = SnackbarHostState()
    private var homeState by mutableStateOf<BleHomeUiState?>(null)
    private var syncBusy by mutableStateOf(false)
    private var drawerOpen by mutableStateOf(false)
    private var drawerState by mutableStateOf<SettingsDrawerUiState?>(null)
    private var appearance by mutableStateOf(AppearanceMode.LIGHT)

    /** Intro on top of the home (launch from the icon): it cross-fades into the home, same window. */
    private var introVisible by mutableStateOf(false)

    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { /* denied is OK */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        appearance = DisplaySettingsStore(this).loadAppearanceMode()
        introVisible = savedInstanceState == null && intent.getBooleanExtra(EXTRA_PLAY_INTRO, false)
        // Edge-to-edge from the first frame; bar icons are set to the app mode just below.
        enableEdgeToEdge()
        setContent {
            val dark = appearance.isDark()
            // System bar icons follow the app mode (Clair / Sombre), not the phone theme.
            LaunchedEffect(dark) { applySystemBars(dark) }
            BleTheme(appearance) {
                MaterialTheme(colorScheme = if (dark) darkColorScheme() else lightColorScheme()) {
                    NoTouchHighlight {
                    Box(Modifier.fillMaxSize()) {
                    // The home (and its entrance) starts as the intro begins to fade.
                    if (!introVisible) BleHomeScreen(
                        state = homeState,
                        syncEnabled = !syncBusy,
                        versionName = BuildConfig.VERSION_NAME,
                        snackbarHostState = snackbarHostState,
                        onMenuClick = {
                            drawerOpen = true
                            refreshDrawer()
                        },
                        onSensorActionClick = { action ->
                            when (action) {
                                BleSensorAction.ENABLE_BLUETOOTH -> openBluetoothSettings()
                                BleSensorAction.GRANT_PERMISSION -> openAppDetailsSettings()
                            }
                        },
                        onSyncClick = { lifecycleScope.launch { runManualSync() } },
                        drawerVisible = drawerOpen,
                        drawerState = drawerState?.copy(sensorConnected = homeState?.sensorOk == true),
                        drawerActions = drawerActions,
                    )
                    AnimatedVisibility(
                        visible = introVisible,
                        enter = EnterTransition.None,
                        exit = fadeOut(tween(INTRO_CROSSFADE_MS, easing = LinearOutSlowInEasing)) +
                            scaleOut(tween(INTRO_CROSSFADE_MS, easing = LinearOutSlowInEasing), targetScale = 1.04f),
                    ) {
                        IntroScreen(onDone = { introVisible = false }, fadeOut = false)
                    }
                    }
                    }
                }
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
        // Back from battery, Dexcom or watch screens: show what changed there.
        if (drawerOpen) refreshDrawer()
    }

    private val drawerActions =
        SettingsDrawerActions(
            onClose = { drawerOpen = false },
            onSelectWatch = { watch ->
                WatchConnectionRepository(this).savePreferredWatch(watch)
                refreshDrawer()
                refreshHome()
            },
            onReconfigureWatch = { startActivity(OnboardingActivity.reconfigureIntent(this)) },
            onChangeSensor = {
                CompanionSensorStore(this).forgetCurrentSensor()
                // A reading of the old sensor still waiting for the watch must not be sent after the change.
                PendingPushQueue(this).clear()
                startActivity(OnboardingActivity.changeSensorIntent(this))
            },
            onUnitSelected = { unit -> saveUnit(unit) },
            onAppearanceSelected = { mode -> saveAppearance(mode) },
            onAutoSendChange = { enabled -> setAutoSend(enabled) },
            onOpenBatterySettings = { openBatterySettings() },
            onDexcomLogin = { startActivity(Intent(this, DexcomEntryActivity::class.java)) },
            onDexcomLogout = { logoutDexcom() },
            onOpenLegal = { page -> openLegal(page) },
        )

    private fun refreshDrawer() {
        lifecycleScope.launch {
            drawerState = SettingsDrawerStateLoader.load(this@MainActivity)
        }
    }

    /** Same as the former unit screen: save, then push the current reading in the new unit. */
    private fun saveUnit(unit: GlucoseDisplayUnit) {
        val store = DisplaySettingsStore(this)
        if (store.loadGlucoseDisplayUnit() == unit) return
        store.saveGlucoseDisplayUnit(unit)
        refreshDrawer()
        lifecycleScope.launch {
            PhoneGlucoseSyncEngine(this@MainActivity).run(triggeredFromWatch = false, forcePushCurrentReading = true)
        }
    }

    /** Applied at once: the whole screen switches to the chosen mode. */
    private fun saveAppearance(mode: AppearanceMode) {
        DisplaySettingsStore(this).saveAppearanceMode(mode)
        appearance = mode
        refreshDrawer()
    }

    private fun applySystemBars(dark: Boolean) {
        val style = bleSystemBarStyle(dark)
        enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
    }

    private fun setAutoSend(enabled: Boolean) {
        AppSettingsStore(this).setActiveSyncEnabled(enabled)
        if (enabled) ActiveGlucoseSyncController.start(this) else ActiveGlucoseSyncController.stop(this)
        refreshDrawer()
    }

    /** Forgets the Share credentials only: the Bluetooth sensor keeps sending. */
    private fun logoutDexcom() {
        AppSettingsStore(this).clearDexcomSettings()
        refreshDrawer()
    }

    private fun openLegal(page: LegalPage) {
        val target = when (page) {
            LegalPage.MEDICAL_WARNING -> MedicalWarningActivity::class.java
            LegalPage.NOTICE -> NoticeActivity::class.java
            LegalPage.TERMS -> CguActivity::class.java
            LegalPage.PRIVACY -> PrivacyPolicyActivity::class.java
        }
        startActivity(Intent(this, target))
    }

    private fun refreshHome() {
        lifecycleScope.launch {
            homeState = BleHomeStateLoader.load(this@MainActivity, sensorLink)
        }
    }

    private suspend fun runManualSync() {
        syncBusy = true

        try {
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

    private fun openBatterySettings() {
        runCatching {
            startActivity(com.glucoseforwatch.mobile.battery.BatteryOptimizationHelper(this).buildSettingsIntent())
        }
    }

    private fun scheduleAutoSyncIfReady() {
        if (AppSettingsStore(this).isActiveSyncEnabled()) {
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

    companion object {
        private const val HOME_REFRESH_INTERVAL_MS = 30_000L

        /** Intro → home cross-fade. */
        private const val INTRO_CROSSFADE_MS = 700

        /** Set by [SplashActivity]: play the intro over the home. */
        const val EXTRA_PLAY_INTRO = "play_intro"
    }
}
