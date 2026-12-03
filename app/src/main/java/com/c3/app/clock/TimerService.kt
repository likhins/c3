package com.c3.app.clock

import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.SystemClock
import androidx.core.app.ServiceCompat
import androidx.core.app.ServiceInfoCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** Foreground service that keeps the countdown alive while the app is backgrounded or the screen is off. */
class TimerService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var job: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val running = TimerEngine.state.value as? TimerState.Running
        val notification = NotificationHelper.timerRunning(
            this,
            running?.endElapsed ?: SystemClock.elapsedRealtime(),
            running?.totalMs ?: 0L,
        )
        // Must always call startForeground after startForegroundService(), even if we stop right away.
        val type = if (Build.VERSION.SDK_INT >= 34) ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
        else ServiceInfoCompat.FOREGROUND_SERVICE_TYPE_MANIFEST
        ServiceCompat.startForeground(this, NotificationHelper.ID_TIMER_RUNNING, notification, type)

        if (running == null) {
            stopSelf()
            return START_NOT_STICKY
        }
        job?.cancel()
        job = scope.launch {
            launch {
                val wait = running.endElapsed - SystemClock.elapsedRealtime()
                if (wait > 0) delay(wait)
                TimerEngine.onFinished(applicationContext)
            }
            // Stop once the timer is no longer running (finished, paused or reset).
            TimerEngine.state.first { it !is TimerState.Running }
            stopSelf()
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }
}
