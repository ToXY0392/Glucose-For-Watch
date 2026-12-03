package com.glucoseforwatch.mobile

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import com.glucoseforwatch.mobile.settings.LaunchStateStore
import com.glucoseforwatch.mobile.ui.DexcomEntryActivity

/** Routes to home on cold start; Dexcom entry first only in release until it is set up. */
class SplashActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val targetActivity =
            if (BuildConfig.DEBUG || LaunchStateStore(this).hasCompletedDexcomEntry()) {
                MainActivity::class.java
            } else {
                DexcomEntryActivity::class.java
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
