package com.glucoseforwatch.mobile

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import com.glucoseforwatch.mobile.settings.LaunchStateStore
import com.glucoseforwatch.mobile.ui.OnboardingActivity
import com.glucoseforwatch.mobile.ui.compose.IntroScreen
import com.glucoseforwatch.mobile.ui.theme.setBleContent

/**
 * Plays the animated intro (validated mockup seq 277), then routes to home, or to the
 * Bluetooth-first setup until it is completed. Android only creates this screen for a new task: an
 * app still open in the recents comes back as it was, without it. Swiped away, the task is gone and
 * the intro plays again, even if the sync service kept the process alive.
 */
class SplashActivity : ComponentActivity() {
    private var routed = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Launcher tap while the app is already open in another task: just bring it back.
        if (!isTaskRoot && intent.hasCategory(Intent.CATEGORY_LAUNCHER) && intent.action == Intent.ACTION_MAIN) {
            finish()
            return
        }
        // Set up done: the home plays the intro itself and cross-fades into it (no screen change).
        if (LaunchStateStore(this).hasCompletedOnboarding()) {
            startActivity(Intent(this, MainActivity::class.java).putExtra(MainActivity.EXTRA_PLAY_INTRO, true))
            @Suppress("DEPRECATION")
            overridePendingTransition(0, 0)
            finish()
            return
        }
        // Recreated (rotation…) while the intro runs: keep going rather than replay from the start.
        if (savedInstanceState != null) {
            route()
            return
        }
        setBleContent { IntroScreen(onDone = ::route) }
    }

    private fun route() {
        if (routed || isFinishing) return
        routed = true
        val targetActivity =
            if (LaunchStateStore(this).hasCompletedOnboarding()) MainActivity::class.java else OnboardingActivity::class.java
        startActivity(Intent(this, targetActivity))
        @Suppress("DEPRECATION")
        overridePendingTransition(R.anim.intro_home_in, R.anim.intro_out)
        finish()
    }
}
