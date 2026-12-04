package com.c3.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.c3.app.ui.C3App
import com.c3.app.ui.theme.C3Theme

/** Deep-link targets used by the home-screen widget's quick-launch buttons. */
object LaunchTargets {
    const val EXTRA = "c3_launch_target"
    const val CALC = "calc"
    const val CAL = "cal"
    const val TIMER = "timer"
    const val ALARM = "alarm"
}

class MainActivity : ComponentActivity() {
    private var launchTarget by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (savedInstanceState == null) launchTarget = intent?.getStringExtra(LaunchTargets.EXTRA)
        setContent {
            C3Theme {
                C3App(
                    launchTarget = launchTarget,
                    onLaunchTargetConsumed = {
                        launchTarget = null
                        intent?.removeExtra(LaunchTargets.EXTRA)
                    },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        launchTarget = intent.getStringExtra(LaunchTargets.EXTRA)
    }
}
