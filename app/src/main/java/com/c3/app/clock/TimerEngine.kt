package com.c3.app.clock

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.SystemClock
import androidx.core.content.ContextCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.getAndUpdate

/**
 * Process-wide timer state. The foreground service keeps the process alive and shows the countdown
 * notification; an exact-alarm backup fires [TimerEndReceiver] if the CPU was asleep at the deadline.
 */
object TimerEngine {
    private val _state = MutableStateFlow<TimerState>(TimerState.Idle)
    val state: StateFlow<TimerState> = _state.asStateFlow()

    fun start(ctx: Context, totalMs: Long) {
        val app = ctx.applicationContext
        val end = SystemClock.elapsedRealtime() + totalMs
        NotificationHelper.cancelTimerDone(app)
        _state.value = TimerState.Running(end, totalMs)
        begin(app, end, totalMs)
    }

    fun pause(ctx: Context) {
        val s = _state.value as? TimerState.Running ?: return
        _state.value = TimerState.Paused(TimerLogic.remaining(s, SystemClock.elapsedRealtime()), s.totalMs)
        halt(ctx.applicationContext)
    }

    fun resume(ctx: Context) {
        val s = _state.value as? TimerState.Paused ?: return
        val app = ctx.applicationContext
        val end = SystemClock.elapsedRealtime() + s.remainingMs
        _state.value = TimerState.Running(end, s.totalMs)
        begin(app, end, s.totalMs)
    }

    fun reset(ctx: Context) {
        val app = ctx.applicationContext
        _state.value = TimerState.Idle
        halt(app)
        NotificationHelper.cancelTimerDone(app)
    }

    /**
     * Idempotent. [fallbackTotalMs] lets the backup alarm still notify if the process was killed
     * (engine state back to Idle) while the countdown was running.
     */
    fun onFinished(ctx: Context, fallbackTotalMs: Long? = null) {
        val app = ctx.applicationContext
        val prev = _state.getAndUpdate { s ->
            when {
                s is TimerState.Running -> TimerState.Finished(s.totalMs)
                s === TimerState.Idle && fallbackTotalMs != null -> TimerState.Finished(fallbackTotalMs)
                else -> s
            }
        }
        val total = when {
            prev is TimerState.Running -> prev.totalMs
            prev === TimerState.Idle && fallbackTotalMs != null -> fallbackTotalMs
            else -> return
        }
        NotificationHelper.postTimerDone(app, total)
    }

    private fun begin(app: Context, endElapsed: Long, totalMs: Long) {
        TimerAlarm.schedule(app, endElapsed, totalMs)
        ContextCompat.startForegroundService(app, Intent(app, TimerService::class.java))
    }

    private fun halt(app: Context) {
        TimerAlarm.cancel(app)
        app.stopService(Intent(app, TimerService::class.java))
    }
}

internal object TimerAlarm {
    private const val REQUEST = 7001
    private const val EXTRA_TOTAL = "timer_total"
    private const val FLAGS = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE

    private fun pending(ctx: Context, totalMs: Long): PendingIntent {
        val i = Intent(ctx, TimerEndReceiver::class.java).putExtra(EXTRA_TOTAL, totalMs)
        return PendingIntent.getBroadcast(ctx, REQUEST, i, FLAGS)
    }

    fun schedule(ctx: Context, endElapsed: Long, totalMs: Long) =
        AlarmScheduler(ctx).scheduleElapsed(endElapsed, pending(ctx, totalMs))

    fun cancel(ctx: Context) = AlarmScheduler(ctx).cancelPending(pending(ctx, 0L))

    fun totalFrom(intent: Intent): Long? = intent.getLongExtra(EXTRA_TOTAL, 0L).takeIf { it > 0 }
}

class TimerEndReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        TimerEngine.onFinished(context, TimerAlarm.totalFrom(intent))
    }
}

class TimerCancelReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        TimerEngine.reset(context)
    }
}
