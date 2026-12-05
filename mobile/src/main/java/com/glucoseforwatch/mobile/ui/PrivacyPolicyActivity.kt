package com.glucoseforwatch.mobile.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import com.glucoseforwatch.mobile.ui.compose.PrivacyPolicyScreen
import com.glucoseforwatch.mobile.ui.theme.setBleContent

/** Displays the privacy policy. Reading page in the saved Clair / Sombre mode. */
class PrivacyPolicyActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setBleContent {
            PrivacyPolicyScreen(onBackClick = { finish() })
        }
    }
}
