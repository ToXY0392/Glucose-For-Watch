package com.glucoseforwatch.mobile

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import com.glucoseforwatch.mobile.settings.LaunchStateStore
import com.glucoseforwatch.mobile.ui.OnboardingActivity

/** Routes to home on cold start, or to the Bluetooth-first setup until it is completed. */
class SplashActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val targetActivity =
            if (LaunchStateStore(this).hasCompletedOnboarding()) MainActivity::class.java else OnboardingActivity::class.java
        startActivity(
            Intent(this, targetActivity).apply {
                addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION)
            },
        )
        overridePendingTransition(0, 0)
        finish()
    }
}
