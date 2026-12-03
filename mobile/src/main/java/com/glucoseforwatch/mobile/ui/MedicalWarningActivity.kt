package com.glucoseforwatch.mobile.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import com.glucoseforwatch.mobile.ui.compose.MedicalWarningScreen
import com.glucoseforwatch.mobile.ui.theme.setBleContent

/** Displays the medical disclaimer. Reading page in the saved Clair / Sombre mode. */
class MedicalWarningActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setBleContent {
            MedicalWarningScreen(onBackClick = { finish() })
        }
    }
}
