package com.glucoseforwatch.mobile

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.app.LocaleManager
import android.os.Build
import android.os.LocaleList
import androidx.annotation.RequiresApi

import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.addCallback
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.glucoseforwatch.mobile.ui.compose.BleBackground
import kotlin.math.roundToInt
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
import com.glucoseforwatch.mobile.battery.BatteryOptimizationHelper
import com.glucoseforwatch.mobile.ui.compose.AboutPage
import com.glucoseforwatch.mobile.ui.compose.BleHomeScreen
import com.glucoseforwatch.mobile.ui.compose.LegalPage
import com.glucoseforwatch.mobile.ui.compose.LicencesPage
import com.glucoseforwatch.mobile.ui.compose.SettingsActions
import com.glucoseforwatch.mobile.ui.compose.SettingsPage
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

/** Pages shown in this activity: the home, then Réglages → À propos → Licences. */
private enum class MainPage { HOME, SETTINGS, ABOUT, LICENCES }

/** Bluetooth-first home: watch card (with manual send), sensor card, Réglages page. */
class MainActivity : ComponentActivity() {
    // Real sensor in companion mode (readings saved by the sync service).
    private val sensorLink: SensorLink by lazy { CompanionSensorLink.create(this) }
    private val snackbarHostState = SnackbarHostState()
    private var homeState by mutableStateOf<BleHomeUiState?>(null)
    private var syncBusy by mutableStateOf(false)
    private var page by mutableStateOf(MainPage.HOME)
    private var settingsState by mutableStateOf<SettingsDrawerUiState?>(null)
    private var appearance by mutableStateOf(AppearanceMode.LIGHT)

    /** Intro on top of the home (launch from the icon): it cross-fades into the home, same window. */
    private var introVisible by mutableStateOf(false)

    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { /* denied is OK */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        appearance = DisplaySettingsStore(this).loadAppearanceMode()
        introVisible = savedInstanceState == null && intent.getBooleanExtra(EXTRA_PLAY_INTRO, false)
        page = savedInstanceState?.getString(KEY_PAGE)?.let { runCatching { MainPage.valueOf(it) }.getOrNull() } ?: MainPage.HOME
        // Loaded ahead: Réglages opens already filled.
        refreshSettings()
        // Back on home keeps the app alive in the background (the launcher entry is the splash,
        // so the system would otherwise finish this activity and replay the splash next time).
        onBackPressedDispatcher.addCallback(this) { moveTaskToBack(true) }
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
                    // One fixed background under every page: only the content moves.
                    BleBackground()
                    // The home (and its entrance) starts as the intro begins to fade.
                    if (!introVisible) Pages()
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

    /**
     * Home and the Réglages pages. The home stays composed under the pages (hidden, its loops paused)
     * so coming back never replays its entrance. A page slides in from the right with a short fade
     * (Material shared axis X) and leaves the same way back.
     */
    @Composable
    private fun Pages() {
        val onHome = page == MainPage.HOME
        val shift = with(LocalDensity.current) { PAGE_SHIFT.toPx() }
        val homeAlpha by animateFloatAsState(
            targetValue = if (onHome) 1f else 0f,
            animationSpec = if (onHome) tween(210, delayMillis = 90, easing = LinearOutSlowInEasing) else tween(90),
            label = "home-alpha",
        )
        val homeShift by animateFloatAsState(
            targetValue = if (onHome) 0f else -shift,
            animationSpec = tween(PAGE_MS, easing = FastOutSlowInEasing),
            label = "home-shift",
        )
        Box(
            Modifier.fillMaxSize().graphicsLayer {
                alpha = homeAlpha
                translationX = homeShift
            },
        ) {
            BleHomeScreen(
                state = homeState,
                syncEnabled = !syncBusy,
                snackbarHostState = snackbarHostState,
                onSettingsClick = {
                    page = MainPage.SETTINGS
                    refreshSettings()
                },
                onSensorActionClick = { action ->
                    when (action) {
                        BleSensorAction.ENABLE_BLUETOOTH -> openBluetoothSettings()
                        BleSensorAction.GRANT_PERMISSION -> openAppDetailsSettings()
                    }
                },
                onSyncClick = { lifecycleScope.launch { runManualSync() } },
                motionEnabled = onHome,
            )
        }
        val pixels = shift.roundToInt()
        AnimatedContent(
            targetState = page,
            transitionSpec = {
                val forward = targetState.ordinal > initialState.ordinal
                (slideInHorizontally(tween(PAGE_MS, easing = FastOutSlowInEasing)) { if (forward) pixels else -pixels } +
                    fadeIn(tween(210, delayMillis = 90, easing = LinearOutSlowInEasing))) togetherWith
                    (slideOutHorizontally(tween(PAGE_MS, easing = FastOutSlowInEasing)) { if (forward) -pixels else pixels } +
                        fadeOut(tween(90)))
            },
            label = "page",
        ) { shown ->
            if (shown == MainPage.HOME) return@AnimatedContent
            // Covers the hidden home: touches stop here.
            Box(Modifier.fillMaxSize().pointerInput(Unit) { awaitPointerEventScope { while (true) awaitPointerEvent() } }) {
                when (shown) {
                    MainPage.SETTINGS -> SettingsPage(
                        state = settingsState?.copy(sensorConnected = homeState?.sensorOk == true),
                        actions = settingsActions,
                    )
                    MainPage.ABOUT -> AboutPage(
                        versionName = BuildConfig.VERSION_NAME,
                        onBack = { page = MainPage.SETTINGS },
                        onOpenLegal = { legal -> openLegal(legal) },
                        onOpenLicences = { page = MainPage.LICENCES },
                    )
                    MainPage.LICENCES -> LicencesPage(
                        onBack = { page = MainPage.ABOUT },
                        onOpenLicence = { library -> openUrl(library.url) },
                    )
                    MainPage.HOME -> Unit
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        scheduleAutoSyncIfReady()
        // Back from battery, Dexcom or watch screens: show what changed there.
        refreshSettings()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(KEY_PAGE, page.name)
    }

    private val settingsActions =
        SettingsActions(
            onBack = { page = MainPage.HOME },
            onSelectWatch = { watch ->
                WatchConnectionRepository(this).savePreferredWatch(watch)
                refreshSettings()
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
            onOpenAbout = { page = MainPage.ABOUT },
            onLanguageSelected = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) ::setAppLanguage else null,
        )

    private fun refreshSettings() {
        lifecycleScope.launch {
            settingsState = SettingsDrawerStateLoader.load(this@MainActivity)
        }
    }

    /** Same as the former unit screen: save, then push the current reading in the new unit. */
    /** Per-app language (Android 13+); Android saves it and recreates the activity, the page is kept. */
    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private fun setAppLanguage(tag: String) {
        getSystemService(LocaleManager::class.java).applicationLocales = LocaleList.forLanguageTags(tag)
    }

    private fun saveUnit(unit: GlucoseDisplayUnit) {

        val store = DisplaySettingsStore(this)
        if (store.loadGlucoseDisplayUnit() == unit) return
        store.saveGlucoseDisplayUnit(unit)
        refreshSettings()
        lifecycleScope.launch {
            PhoneGlucoseSyncEngine(this@MainActivity).run(triggeredFromWatch = false, forcePushCurrentReading = true)
        }
    }

    /** Applied at once: the whole screen switches to the chosen mode. */
    private fun saveAppearance(mode: AppearanceMode) {
        DisplaySettingsStore(this).saveAppearanceMode(mode)
        appearance = mode
        refreshSettings()
    }

    private fun applySystemBars(dark: Boolean) {
        val style = bleSystemBarStyle(dark)
        enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
    }

    private fun setAutoSend(enabled: Boolean) {
        AppSettingsStore(this).setActiveSyncEnabled(enabled)
        if (enabled) ActiveGlucoseSyncController.start(this) else ActiveGlucoseSyncController.stop(this)
        refreshSettings()
    }

    /** Forgets the Share credentials only: the Bluetooth sensor keeps sending. */
    private fun logoutDexcom() {
        AppSettingsStore(this).clearDexcomSettings()
        refreshSettings()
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

    /**
     * Restricted: Android's « Autoriser » dialog for this app. Already unrestricted (no dialog then):
     * the app's own battery page, else the app info page on phones without it.
     */
    private fun openBatterySettings() {
        val helper = BatteryOptimizationHelper(this)
        val intent =
            if (helper.loadStatus().isProtectedFromOptimization) {
                Intent(ACTION_APP_BATTERY_USAGE, Uri.parse("package:$packageName"))
            } else {
                helper.buildSettingsIntent()
            }
        try {
            startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            openAppDetailsSettings()
        }
    }

    private fun openUrl(url: String) {
        runCatching { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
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
        private const val KEY_PAGE = "page"

        /** Page slide (Material shared axis X): 300 ms over 30 dp. */
        private const val PAGE_MS = 300
        private val PAGE_SHIFT = 30.dp

        /** Per-app battery page of the system settings (not a public constant; resolved on Pixel). */
        private const val ACTION_APP_BATTERY_USAGE = "android.settings.VIEW_ADVANCED_POWER_USAGE_DETAIL"

        /** Intro → home cross-fade. */
        private const val INTRO_CROSSFADE_MS = 700

        /** Set by [SplashActivity]: play the intro over the home. */
        const val EXTRA_PLAY_INTRO = "play_intro"
    }
}
