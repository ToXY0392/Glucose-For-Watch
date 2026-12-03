package com.glucoseforwatch.mobile.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import com.glucoseforwatch.mobile.ui.compose.NoticeScreen
import com.glucoseforwatch.mobile.ui.theme.setBleContent

/** Displays the user notice. Reading page in the saved Clair / Sombre mode. */
class NoticeActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setBleContent {
            NoticeScreen(onBack = { finish() })
        }
    }
}
