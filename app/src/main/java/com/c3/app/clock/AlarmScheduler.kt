package com.c3.app.clock

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build

object AlarmIntents {
    const val ACTION_FIRE = "com.c3.app.ALARM_FIRE"
    const val ACTION_SNOOZE = "com.c3.app.ALARM_SNOOZE"
    const val ACTION_DISMISS = "com.c3.app.ALARM_DISMISS"
    const val EXTRA_ID = "alarm_id"
    const val EXTRA_SNOOZE = "alarm_snooze"
    const val EXTRA_LABEL = "alarm_label"
    const val EXTRA_HOUR = "alarm_hour"
    const val EXTRA_MINUTE = "alarm_minute"
}

/**
 * Exact alarms: Android 9-11 schedule directly; Android 12+ requires canScheduleExactAlarms()
 * (SCHEDULE_EXACT_ALARM on 12/12L, USE_EXACT_ALARM auto-granted on 13+). Without it we fall back to
 * an inexact (but Doze-friendly) alarm and the UI asks the user to grant the permission.
 */
class AlarmScheduler(context: Context) {
    private val app = context.applicationContext
    private val am = app.getSystemService(AlarmManager::class.java)

    fun canScheduleExact(): Boolean = if (Build.VERSION.SDK_INT >= 31) am.canScheduleExactAlarms() else true

    /** Schedules the next occurrence of [alarm]; returns the trigger time in epoch millis. */
    fun schedule(alarm: AlarmEntity): Long {
        val trigger = AlarmTime.nextTriggerMillis(System.currentTimeMillis(), alarm.hour, alarm.minute, alarm.daysMask)
        setWall(trigger, pending(alarm.id.toInt(), alarm.id, snooze = false))
        return trigger
    }

    fun scheduleSnooze(alarmId: Long, triggerAtMillis: Long) {
        setWall(triggerAtMillis, pending(snoozeCode(alarmId), alarmId, snooze = true))
    }

    fun cancel(alarmId: Long) {
        am.cancel(pending(alarmId.toInt(), alarmId, snooze = false))
        am.cancel(pending(snoozeCode(alarmId), alarmId, snooze = true))
    }

    /** Used by the timer's backup end-of-countdown alarm. */
    fun scheduleElapsed(triggerElapsed: Long, pi: PendingIntent) {
        try {
            if (canScheduleExact()) am.setExactAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP, triggerElapsed, pi)
            else am.setAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP, triggerElapsed, pi)
        } catch (e: SecurityException) {
            am.setAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP, triggerElapsed, pi)
        }
    }

    fun cancelPending(pi: PendingIntent) = am.cancel(pi)

    private fun setWall(triggerAtMillis: Long, pi: PendingIntent) {
        try {
            if (canScheduleExact()) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
            else am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
        } catch (e: SecurityException) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
        }
    }

    private fun snoozeCode(id: Long) = (id + 1_000_000L).toInt()

    private fun pending(requestCode: Int, alarmId: Long, snooze: Boolean): PendingIntent {
        val intent = Intent(app, AlarmReceiver::class.java)
            .setAction(AlarmIntents.ACTION_FIRE)
            .putExtra(AlarmIntents.EXTRA_ID, alarmId)
            .putExtra(AlarmIntents.EXTRA_SNOOZE, snooze)
        return PendingIntent.getBroadcast(app, requestCode, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    }
}
