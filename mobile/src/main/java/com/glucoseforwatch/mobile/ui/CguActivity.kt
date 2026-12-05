package com.glucoseforwatch.mobile.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import com.glucoseforwatch.mobile.ui.compose.CguScreen
import com.glucoseforwatch.mobile.ui.theme.setBleContent

/** Displays terms of use. Reading page in the saved Clair / Sombre mode. */
class CguActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setBleContent {
            CguScreen(onBackClick = { finish() })
        }
    }
}
