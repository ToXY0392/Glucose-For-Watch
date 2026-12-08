package com.glucoseforwatch.mobile.preview

import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import androidx.activity.ComponentActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.platform.ComposeView
import com.glucoseforwatch.mobile.settings.AppearanceMode
import com.glucoseforwatch.mobile.ui.OnboardingStep
import com.glucoseforwatch.mobile.ui.OnboardingUiState
import com.glucoseforwatch.mobile.ui.compose.OnboardingActions
import com.glucoseforwatch.mobile.ui.compose.OnboardingScreen
import com.glucoseforwatch.mobile.ui.theme.BleTheme
import com.glucoseforwatch.mobile.watch.ConnectedWatchNode
import com.glucoseforwatch.mobile.watch.WatchAdbTarget
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream

/** Renders each first-launch screen to build/app-previews/onboarding-*.png (and *-dark.png), no device needed. */
@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE, sdk = [28], qualifiers = "fr-w392dp-h872dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class OnboardingPreviewExporterTest {
    private val watch = ConnectedWatchNode(nodeId = "node-1", displayName = "Pixel Watch 2")

    private val noActions = OnboardingActions(
        onBack = {},
        onUnderstoodChange = {},
        onAcceptedChange = {},
        onPrivacyReadChange = {},
        onStart = {},
        onSelectWatch = {},
        onWatchChosen = {},
        onWatchPrepared = {},
        onCodeChange = {},
        onConfigure = {},
        onCancelConfigure = {},
        onWatchDone = {},
        onAllowBluetooth = {},
        onBluetoothLater = {},
        onCancelSearch = {},
        onSensorContinue = {},
        onAutoSendChange = {},
        onAllowBattery = {},
        onBackgroundContinue = {},
        onConnectDexcom = {},
        onSkipDexcom = {},
    )

    @Test
    fun welcome() = export("onboarding-1-welcome", OnboardingUiState(OnboardingStep.WELCOME, understood = true, accepted = true, privacyRead = true))

    @Test
    fun choose_watch() = export(
        "onboarding-2-choose-watch",
        OnboardingUiState(OnboardingStep.CHOOSE_WATCH, watches = listOf(watch), selectedWatchId = "node-1"),
    )

    @Test
    fun prepare_watch() = export("onboarding-3-prepare-watch", OnboardingUiState(OnboardingStep.PREPARE_WATCH))

    @Test
    fun read_code() = export(
        "onboarding-4-read-code",
        OnboardingUiState(
            OnboardingStep.READ_CODE,
            watches = listOf(watch),
            selectedWatchId = "node-1",
            code = "4829",
            watchTarget = WatchAdbTarget("adb-3A251RTJWWKFFD-DKGmGk", "192.168.1.107", 36841, 45775),
        ),
    )

    @Test
    fun read_code_not_found() = export(
        "onboarding-4-read-code-not-found",
        OnboardingUiState(OnboardingStep.READ_CODE, watchNotFound = true),
    )

    @Test
    fun configuring() = export("onboarding-5-configuring", OnboardingUiState(OnboardingStep.CONFIGURING))

    @Test
    fun watch_done() = export("onboarding-6-watch-done", OnboardingUiState(OnboardingStep.WATCH_DONE, doneWatchName = "Pixel Watch 2"))

    @Test
    fun bluetooth_permission() = export("onboarding-7-bluetooth", OnboardingUiState(OnboardingStep.BLUETOOTH_PERMISSION))

    @Test
    fun searching() = export("onboarding-8-searching", OnboardingUiState(OnboardingStep.SEARCHING))

    @Test
    fun sensor_found() = export(
        "onboarding-9-sensor-found",
        OnboardingUiState(OnboardingStep.SENSOR_FOUND, sensorTitle = "Dexcom G7", sensorSerial = "DXCMSIM"),
    )

    @Test
    fun background_send() = export("onboarding-10-background-send", OnboardingUiState(OnboardingStep.BACKGROUND_SEND))

    @Test
    fun dexcom_share() = export("onboarding-11-dexcom-share", OnboardingUiState(OnboardingStep.SHARE_ACCOUNT))

    private fun export(fileStem: String, state: OnboardingUiState) {
        export(fileStem, state, AppearanceMode.LIGHT)
        export("$fileStem-dark", state, AppearanceMode.DARK)
    }

    private fun export(fileStem: String, state: OnboardingUiState, mode: AppearanceMode) {
        val activity = Robolectric.buildActivity(ComponentActivity::class.java).setup().get()
        val composeView = ComposeView(activity)
        composeView.setContent {
            BleTheme(mode) {
                MaterialTheme(colorScheme = if (mode == AppearanceMode.DARK) darkColorScheme() else lightColorScheme()) {
                    OnboardingScreen(state = state, actions = noActions, motionEnabled = false)
                }
            }
        }
        activity.setContentView(composeView)
        composeView.measure(
            View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(2400, View.MeasureSpec.EXACTLY),
        )
        composeView.layout(0, 0, composeView.measuredWidth, composeView.measuredHeight)
        val bitmap = Bitmap.createBitmap(composeView.measuredWidth, composeView.measuredHeight, Bitmap.Config.ARGB_8888)
        composeView.draw(Canvas(bitmap))
        val outFile = File(File("build/app-previews").also { it.mkdirs() }, "$fileStem.png")
        FileOutputStream(outFile).use { check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) { "PNG encode failed" } }
        println("APP_PREVIEW=${outFile.absolutePath}")
    }
}
