package com.c3.app.clock

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.c3.app.ui.components.C3PillButton
import com.c3.app.ui.theme.C3
import com.c3.app.ui.theme.C3Theme

/** Full-screen ring UI shown over the lock screen via the notification's full-screen intent. */
class AlarmRingActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setShowWhenLocked(true)
        setTurnScreenOn(true)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        enableEdgeToEdge()

        val id = intent.getLongExtra(AlarmIntents.EXTRA_ID, -1L)
        val label = intent.getStringExtra(AlarmIntents.EXTRA_LABEL).orEmpty()
        val hour = intent.getIntExtra(AlarmIntents.EXTRA_HOUR, 0)
        val minute = intent.getIntExtra(AlarmIntents.EXTRA_MINUTE, 0)

        setContent {
            C3Theme {
                RingScreen(
                    time = ClockFormat.clock(hour, minute),
                    label = label.ifBlank { "ALARM" },
                    onSnooze = { AlarmActions.snooze(this, id); finish() },
                    onDismiss = { AlarmActions.dismiss(this, id); finish() },
                )
            }
        }
    }
}

@Composable
private fun RingScreen(time: String, label: String, onSnooze: () -> Unit, onDismiss: () -> Unit) {
    val c = C3.colors
    Column(
        Modifier.fillMaxSize().background(c.canvas).padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(Modifier.size(12.dp).background(c.accent, CircleShape))
        Spacer(Modifier.height(24.dp))
        Text(time, style = MaterialTheme.typography.displayLarge.copy(fontSize = 72.sp), color = c.text)
        Spacer(Modifier.height(8.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, color = c.muted)
        Spacer(Modifier.height(48.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            C3PillButton("SNOOZE ${AlarmActions.SNOOZE_MINUTES}m", onSnooze, Modifier.weight(1f))
            C3PillButton("DISMISS", onDismiss, Modifier.weight(1f), filled = true)
        }
    }
}
