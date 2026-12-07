package com.glucoseforwatch.mobile.preview

import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import androidx.activity.ComponentActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.ComposeView
import com.glucoseforwatch.mobile.settings.AppearanceMode
import com.glucoseforwatch.mobile.ui.compose.CguScreen
import com.glucoseforwatch.mobile.ui.compose.MedicalWarningScreen
import com.glucoseforwatch.mobile.ui.compose.NoticeScreen
import com.glucoseforwatch.mobile.ui.compose.PrivacyPolicyScreen
import com.glucoseforwatch.mobile.ui.theme.BleTheme
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream

/** Renders the four À propos reading pages to build/app-previews/legal-*.png (and *-dark.png), no device needed. */
@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE, sdk = [28], qualifiers = "fr-w392dp-h872dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class LegalPreviewExporterTest {
    @Test
    fun medical_warning() = export("legal-medical-warning") { MedicalWarningScreen(onBackClick = {}) }

    @Test
    fun notice() = export("legal-notice") { NoticeScreen(onBack = {}) }

    @Test
    fun terms() = export("legal-terms") { CguScreen(onBackClick = {}) }

    @Test
    fun privacy() = export("legal-privacy") { PrivacyPolicyScreen(onBackClick = {}) }

    private fun export(fileStem: String, content: @Composable () -> Unit) {
        export(fileStem, AppearanceMode.LIGHT, content)
        export("$fileStem-dark", AppearanceMode.DARK, content)
    }

    private fun export(fileStem: String, mode: AppearanceMode, content: @Composable () -> Unit) {
        val activity = Robolectric.buildActivity(ComponentActivity::class.java).setup().get()
        val composeView = ComposeView(activity)
        composeView.setContent {
            BleTheme(mode) {
                MaterialTheme(colorScheme = if (mode == AppearanceMode.DARK) darkColorScheme() else lightColorScheme()) { content() }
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
