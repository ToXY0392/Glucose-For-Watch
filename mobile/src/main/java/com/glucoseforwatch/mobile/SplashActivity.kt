package com.glucoseforwatch.mobile

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import com.glucoseforwatch.mobile.settings.LaunchStateStore
import com.glucoseforwatch.mobile.ui.DexcomEntryActivity
import com.glucoseforwatch.mobile.ui.OnboardingActivity

/** Routes to home on cold start; Dexcom entry first only in release until it is set up. */
class SplashActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Debug reads the (simulated) Bluetooth sensor: Bluetooth-first flow. Release still reads Share.
        val launchState = LaunchStateStore(this)
        val targetActivity =
            when {
                BuildConfig.DEBUG ->
                    if (launchState.hasCompletedOnboarding()) MainActivity::class.java else OnboardingActivity::class.java
                launchState.hasCompletedDexcomEntry() -> MainActivity::class.java
                else -> DexcomEntryActivity::class.java
            }
        startActivity(
            Intent(this, targetActivity).apply {
                addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION)
            },
        )
        overridePendingTransition(0, 0)
        finish()
    }
}
