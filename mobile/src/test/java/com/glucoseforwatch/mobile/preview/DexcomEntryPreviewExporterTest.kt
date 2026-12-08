package com.glucoseforwatch.mobile.preview

import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import com.glucoseforwatch.mobile.ui.compose.DexcomEntryScreen
import com.glucoseforwatch.mobile.ui.compose.DexcomEntryUiState
import com.glucoseforwatch.mobile.ui.theme.GlucoseForWatchTheme
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream

/** Renders the Dexcom Share login screen to build/app-previews/dexcom-entry*.png (light and dark), no device needed. */
@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE, sdk = [28], qualifiers = "fr-w392dp-h872dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class DexcomEntryPreviewExporterTest {
    private val state =
        DexcomEntryUiState(
            username = "utilisateur",
            serverLabel = "Europe",
            connectButtonLabel = "Connecter",
        )

    @Test
    fun light() = export("dexcom-entry", dark = false)

    @Test
    fun dark() = export("dexcom-entry-dark", dark = true)

    private fun export(fileStem: String, dark: Boolean) {
        val activity = Robolectric.buildActivity(ComponentActivity::class.java).setup().get()
        val composeView = ComposeView(activity)
        composeView.setContent {
            GlucoseForWatchTheme(dark = dark) {
                DexcomEntryScreen(
                    state = state,
                    serverOptions = listOf("Europe", "États-Unis"),
                    onUsernameChange = {},
                    onPasswordChange = {},
                    onServerChange = {},
                    onLegalTermsChange = {},
                    onMedicalWarningChange = {},
                    onConnect = {},
                    onDisconnect = {},
                    onConfirmDisconnect = {},
                    onDismissDisconnect = {},
                    onDocumentClick = {},
                    onBack = {},
                    modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
                )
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
