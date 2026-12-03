package com.c3.app.clock

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.SystemClock
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.c3.app.MainActivity
import com.c3.app.R

@SuppressLint("MissingPermission") // POST_NOTIFICATIONS is requested in the UI; notify() no-ops if denied.
object NotificationHelper {
    const val CH_TIMER_RUNNING = "timer_running"
    const val CH_TIMER_DONE = "timer_done"
    const val CH_ALARM = "alarm"

    const val ID_TIMER_RUNNING = 1001
    const val ID_TIMER_DONE = 1002
    private const val ID_ALARM_BASE = 2000

    private const val FLAGS = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE

    fun createChannels(ctx: Context) {
        val nm = ctx.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel(CH_TIMER_RUNNING, "Timer (running)", NotificationManager.IMPORTANCE_LOW).apply {
                description = "Shows the active countdown"
                setShowBadge(false)
            },
        )
        nm.createNotificationChannel(
            NotificationChannel(CH_TIMER_DONE, "Timer finished", NotificationManager.IMPORTANCE_HIGH).apply {
                enableVibration(true)
            },
        )
        val audio = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        nm.createNotificationChannel(
            NotificationChannel(CH_ALARM, "Alarms", NotificationManager.IMPORTANCE_HIGH).apply {
                setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM), audio)
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 600, 400, 600)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            },
        )
    }

    private fun openApp(ctx: Context): PendingIntent {
        val i = Intent(ctx, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        return PendingIntent.getActivity(ctx, 0, i, FLAGS)
    }

    fun timerRunning(ctx: Context, endElapsed: Long, totalMs: Long): Notification {
        val remaining = (endElapsed - SystemClock.elapsedRealtime()).coerceAtLeast(0L)
        val cancel = PendingIntent.getBroadcast(ctx, 11, Intent(ctx, TimerCancelReceiver::class.java), FLAGS)
        return NotificationCompat.Builder(ctx, CH_TIMER_RUNNING)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("TIMER")
            .setContentText(ClockFormat.timer(totalMs) + " countdown")
            .setUsesChronometer(true)
            .setChronometerCountDown(true)
            .setWhen(System.currentTimeMillis() + remaining)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setCategory(NotificationCompat.CATEGORY_STOPWATCH)
            .setContentIntent(openApp(ctx))
            .addAction(0, "CANCEL", cancel)
            .build()
    }

    fun postTimerDone(ctx: Context, totalMs: Long) {
        val n = NotificationCompat.Builder(ctx, CH_TIMER_DONE)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("TIMER DONE")
            .setContentText(ClockFormat.timer(totalMs) + " elapsed")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .setContentIntent(openApp(ctx))
            .build()
        NotificationManagerCompat.from(ctx).notify(ID_TIMER_DONE, n)
    }

    fun cancelTimerDone(ctx: Context) = NotificationManagerCompat.from(ctx).cancel(ID_TIMER_DONE)

    fun postAlarm(ctx: Context, id: Long, label: String, hour: Int, minute: Int) {
        val ring = Intent(ctx, AlarmRingActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_USER_ACTION)
            .putExtra(AlarmIntents.EXTRA_ID, id)
            .putExtra(AlarmIntents.EXTRA_LABEL, label)
            .putExtra(AlarmIntents.EXTRA_HOUR, hour)
            .putExtra(AlarmIntents.EXTRA_MINUTE, minute)
        val fullScreen = PendingIntent.getActivity(ctx, id.toInt(), ring, FLAGS)
        val snooze = PendingIntent.getBroadcast(
            ctx, (id * 10 + 1).toInt(),
            Intent(ctx, AlarmActionReceiver::class.java).setAction(AlarmIntents.ACTION_SNOOZE).putExtra(AlarmIntents.EXTRA_ID, id),
            FLAGS,
        )
        val dismiss = PendingIntent.getBroadcast(
            ctx, (id * 10 + 2).toInt(),
            Intent(ctx, AlarmActionReceiver::class.java).setAction(AlarmIntents.ACTION_DISMISS).putExtra(AlarmIntents.EXTRA_ID, id),
            FLAGS,
        )
        val n = NotificationCompat.Builder(ctx, CH_ALARM)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(label.ifBlank { "ALARM" })
            .setContentText(ClockFormat.clock(hour, minute))
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setAutoCancel(false)
            .setFullScreenIntent(fullScreen, true)
            .setContentIntent(fullScreen)
            .addAction(0, "SNOOZE", snooze)
            .addAction(0, "DISMISS", dismiss)
            .build()
        n.flags = n.flags or Notification.FLAG_INSISTENT // keep sounding until dismissed
        NotificationManagerCompat.from(ctx).notify(ID_ALARM_BASE + id.toInt(), n)
    }

    fun cancelAlarm(ctx: Context, id: Long) = NotificationManagerCompat.from(ctx).cancel(ID_ALARM_BASE + id.toInt())
}
