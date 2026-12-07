package com.glucoseforwatch.mobile.preview

import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import androidx.activity.ComponentActivity
import androidx.test.core.app.ApplicationProvider
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.unit.dp
import com.glucoseforwatch.core.model.GlucoseReading
import com.glucoseforwatch.mobile.R
import com.glucoseforwatch.mobile.ble.SensorLinkState
import com.glucoseforwatch.mobile.settings.AppearanceMode
import com.glucoseforwatch.mobile.ui.BleHomeStateMapper
import com.glucoseforwatch.mobile.ui.BleHomeUiState
import com.glucoseforwatch.mobile.ui.SettingsDrawerUiState
import com.glucoseforwatch.mobile.ui.compose.SettingsActions
import com.glucoseforwatch.mobile.ui.compose.SettingsPage
import com.glucoseforwatch.mobile.watch.ConnectedWatchNode
import com.glucoseforwatch.core.model.GlucoseDisplayUnit
import com.glucoseforwatch.mobile.ui.compose.BleBackground
import com.glucoseforwatch.mobile.ui.compose.BleHomeScreen
import com.glucoseforwatch.mobile.ui.compose.GlassIconBubble
import com.glucoseforwatch.mobile.ui.compose.StatusPastille
import com.glucoseforwatch.mobile.ui.compose.WhiteActionButton
import com.glucoseforwatch.mobile.ui.compose.WhiteGlassCard
import com.glucoseforwatch.mobile.ui.theme.BleTheme
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream

/**
 * Renders the Bluetooth-first home (ble-home-*.png) and the glass kit (ble-glass-kit.png) to build/app-previews, no device needed.
 * Light by default; the *-dark files use the dark palette (validated mockup seq 122).
 */
@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE, sdk = [28], qualifiers = "fr-w392dp-h872dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class BleHomePreviewExporterTest {
    private val now = 1_700_000_000_000L
    private val sensorName = "DXCMSIM"

    private fun reading(minutesAgo: Int) = GlucoseReading(
        valueMgDl = 120,
        trend = "FLAT",
        deltaMgDl = 0,
        timestampEpochMs = now - minutesAgo * 60_000L,
        stale = minutesAgo > 15,
    )

    private fun state(
        sensor: SensorLinkState,
        watchConnected: Boolean = true,
        watchPushPending: Boolean = false,
        watchBatteryPercent: Int = 80,
        shareMinutesAgo: Int? = null,
    ) = BleHomeStateMapper.map(
        res = ApplicationProvider.getApplicationContext<android.content.Context>().resources,
        sensor = sensor,
        watchConnected = watchConnected,
        watchName = "Pixel Watch 2",
        watchBatteryPercent = watchBatteryPercent,
        watchPushPending = watchPushPending,
        nowEpochMs = now,
        shareReadingTimestampEpochMs = shareMinutesAgo?.let { now - it * 60_000L },
    )

    @Test
    fun receiving() = export("ble-home-receiving", state(SensorLinkState.Connected(sensorName, reading(2))))

    @Test
    fun push_pending() = export(
        "ble-home-push-pending",
        state(SensorLinkState.Connected(sensorName, reading(2)), watchPushPending = true, watchBatteryPercent = 23),
    )

    @Test
    fun watch_offline() = export(
        "ble-home-watch-offline",
        state(SensorLinkState.Connected(sensorName, reading(2)), watchConnected = false),
    )

    @Test
    fun sensor_lost() = export(
        "ble-home-sensor-lost",
        state(SensorLinkState.Lost(sensorName, reading(20)), watchBatteryPercent = 9),
    )

    @Test
    fun share_relay() = export(
        "ble-home-share-relay",
        state(SensorLinkState.Lost(sensorName, reading(20)), watchBatteryPercent = 9, shareMinutesAgo = 2),
    )

    @Test
    fun sensor_found() = export("ble-home-sensor-found", state(SensorLinkState.Found(sensorName)))

    @Test
    fun searching() = export("ble-home-searching", state(SensorLinkState.Searching))

    @Test
    fun bluetooth_off() = export("ble-home-bluetooth-off", state(SensorLinkState.BluetoothOff))

    @Test
    fun permission_missing() = export("ble-home-permission-missing", state(SensorLinkState.PermissionMissing))

    @Test
    fun glass_kit() = render("ble-glass-kit") {
        Box(Modifier.fillMaxSize()) {
            BleBackground()
            Column(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                GlassIconBubble(R.drawable.ic_menu_24, contentDescription = "Menu", onClick = {})
                WhiteGlassCard(Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        StatusPastille(R.drawable.ic_watch_24, connected = true)
                        Text("Pixel Watch 2")
                        WhiteActionButton("Tester l’envoi", onClick = {}, icon = R.drawable.ic_send_24)
                    }
                }
                WhiteGlassCard(Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        StatusPastille(R.drawable.ic_sensor_glucose, connected = false)
                        Text("Capteur")
                        WhiteActionButton("Activer le Bluetooth", onClick = {})
                    }
                }
            }
        }
    }

    private val settingsState by lazy { settingsStateOf() }

    private fun settingsStateOf() = SettingsDrawerUiState.of(
        res = ApplicationProvider.getApplicationContext<android.content.Context>().resources,
        watches
 = listOf(ConnectedWatchNode(nodeId = "node-1", displayName = "Pixel Watch 2")),
        selectedWatchId = "node-1",
        selectedWatchName = "Pixel Watch 2",
        unit = GlucoseDisplayUnit.MG_DL,
        appearance = AppearanceMode.LIGHT,
        autoSendEnabled = true,
        batteryUnrestricted = true,
        dexcomUsername = "utilisateur",
        dexcomConfigured = true,
        sensorName = sensorName,
    )

    private val noActions = SettingsActions(
        onBack = {},
        onSelectWatch = {},
        onReconfigureWatch = {},
        onChangeSensor = {},
        onUnitSelected = {},
        onAppearanceSelected = {},
        onAutoSendChange = {},
        onOpenBatterySettings = {},
        onDexcomLogin = {},
        onDexcomLogout = {},
        onOpenAbout = {},
    )

    @Test
    fun settings() = exportSettings("ble-settings", dark = false)

    @Test
    fun settings_dark() = exportSettings("ble-settings-dark", dark = true)

    private fun exportSettings(fileStem: String, dark: Boolean) = render(fileStem) {
        BleTheme(if (dark) AppearanceMode.DARK else AppearanceMode.LIGHT) {
            MaterialTheme(colorScheme = if (dark) darkColorScheme() else lightColorScheme()) {
                BleBackground()
                SettingsPage(state = settingsState.copy(sensorConnected = true), actions = noActions, motionEnabled = false)
            }
        }
    }

    @Test
    fun receiving_dark() = export("ble-home-receiving-dark", state(SensorLinkState.Connected(sensorName, reading(2))), dark = true)

    @Test
    fun push_pending_dark() = export(
        "ble-home-push-pending-dark",
        state(SensorLinkState.Connected(sensorName, reading(2)), watchPushPending = true, watchBatteryPercent = 23),
        dark = true,
    )

    @Test
    fun sensor_lost_dark() = export(
        "ble-home-sensor-lost-dark",
        state(SensorLinkState.Lost(sensorName, reading(20)), watchBatteryPercent = 9),
        dark = true,
    )

    @Test
    fun share_relay_dark() = export(
        "ble-home-share-relay-dark",
        state(SensorLinkState.Lost(sensorName, reading(20)), watchBatteryPercent = 9, shareMinutesAgo = 2),
        dark = true,
    )

    @Test
    fun bluetooth_off_dark() = export("ble-home-bluetooth-off-dark", state(SensorLinkState.BluetoothOff), dark = true)

    private fun export(
        fileStem: String,
        state: BleHomeUiState,
        dark: Boolean = false,
    ) = render(fileStem) {
        BleTheme(if (dark) AppearanceMode.DARK else AppearanceMode.LIGHT) {
            MaterialTheme(colorScheme = if (dark) darkColorScheme() else lightColorScheme()) {
                BleBackground()
                BleHomeScreen(
                    state = state,
                    syncEnabled = true,
                    snackbarHostState = SnackbarHostState(),
                    onSettingsClick = {},
                    onSensorActionClick = {},
                    onSyncClick = {},
                    motionEnabled = false,
                )
            }
        }
    }

    private fun render(fileStem: String, content: @Composable () -> Unit) {
        val activity = Robolectric.buildActivity(ComponentActivity::class.java).setup().get()
        val composeView = ComposeView(activity)
        composeView.setContent(content)
        activity.setContentView(composeView)

        val bitmap = captureView(composeView)
        val outFile = File(File("build/app-previews").also { it.mkdirs() }, "$fileStem.png")
        FileOutputStream(outFile).use { stream ->
            check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)) { "PNG encode failed" }
        }
        println("APP_PREVIEW=${outFile.absolutePath}")
    }

    private fun captureView(view: View): Bitmap {
        view.measure(
            View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(2400, View.MeasureSpec.EXACTLY),
        )
        view.layout(0, 0, view.measuredWidth, view.measuredHeight)
        val bitmap = Bitmap.createBitmap(view.measuredWidth, view.measuredHeight, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(bitmap))
        return bitmap
    }
}
