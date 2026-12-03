package com.glucoseforwatch.mobile.preview

import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import androidx.activity.ComponentActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.platform.ComposeView
import com.glucoseforwatch.core.model.GlucoseReading
import com.glucoseforwatch.mobile.ble.SensorLinkState
import com.glucoseforwatch.mobile.ui.BleHomeStateMapper
import com.glucoseforwatch.mobile.ui.BleHomeUiState
import com.glucoseforwatch.mobile.ui.compose.BleHomeScreen
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream

/**
 * Renders the Bluetooth-first home to PNG (build/app-previews/ble-home-*.png), no device needed.
 * SDK 28 has no dynamic color: previews use the Material 3 baseline scheme.
 */
@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE, sdk = [28])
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
    ) = BleHomeStateMapper.map(
        sensor = sensor,
        watchConnected = watchConnected,
        watchName = "Pixel Watch 2",
        watchBatteryPercent = 80,
        watchPushPending = watchPushPending,
        nowEpochMs = now,
    )

    @Test
    fun receiving() = export("ble-home-receiving", state(SensorLinkState.Connected(sensorName, reading(2))))

    @Test
    fun receiving_dark() =
        export("ble-home-receiving-dark", state(SensorLinkState.Connected(sensorName, reading(2))), dark = true)

    @Test
    fun push_pending() = export(
        "ble-home-push-pending",
        state(SensorLinkState.Connected(sensorName, reading(2)), watchPushPending = true),
    )

    @Test
    fun watch_offline() = export(
        "ble-home-watch-offline",
        state(SensorLinkState.Connected(sensorName, reading(2)), watchConnected = false),
    )

    @Test
    fun sensor_lost() = export("ble-home-sensor-lost", state(SensorLinkState.Lost(sensorName, reading(20))))

    @Test
    fun sensor_found() = export("ble-home-sensor-found", state(SensorLinkState.Found(sensorName)))

    @Test
    fun searching() = export("ble-home-searching", state(SensorLinkState.Searching))

    @Test
    fun bluetooth_off() = export("ble-home-bluetooth-off", state(SensorLinkState.BluetoothOff))

    @Test
    fun permission_missing() = export("ble-home-permission-missing", state(SensorLinkState.PermissionMissing))

    private fun export(fileStem: String, state: BleHomeUiState, dark: Boolean = false) {
        val activity = Robolectric.buildActivity(ComponentActivity::class.java).setup().get()
        val composeView = ComposeView(activity)
        composeView.setContent {
            MaterialTheme(colorScheme = if (dark) darkColorScheme() else lightColorScheme()) {
                BleHomeScreen(
                    state = state,
                    syncEnabled = true,
                    snackbarHostState = SnackbarHostState(),
                    onSensorActionClick = {},
                    onSyncClick = {},
                    onWatchClick = {},
                    onUnitClick = {},
                    onBatteryClick = {},
                    onAboutClick = {},
                )
            }
        }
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
