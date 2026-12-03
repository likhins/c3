package com.c3.app.clock

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

object AlarmActions {
    const val SNOOZE_MINUTES = 10

    fun snooze(ctx: Context, id: Long) {
        val app = ctx.applicationContext
        NotificationHelper.cancelAlarm(app, id)
        AlarmScheduler(app).scheduleSnooze(id, System.currentTimeMillis() + SNOOZE_MINUTES * 60_000L)
    }

    fun dismiss(ctx: Context, id: Long) {
        NotificationHelper.cancelAlarm(ctx.applicationContext, id)
    }
}

/** Fires when an alarm (or its snooze) goes off. */
class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getLongExtra(AlarmIntents.EXTRA_ID, -1L)
        if (id < 0) return
        val snooze = intent.getBooleanExtra(AlarmIntents.EXTRA_SNOOZE, false)
        val app = context.applicationContext
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repo = AlarmRepository(app)
                val alarm = repo.get(id)
                if (alarm != null) {
                    NotificationHelper.postAlarm(app, alarm.id, alarm.label, alarm.hour, alarm.minute)
                    if (!snooze) repo.afterFire(alarm)
                }
            } finally {
                pending.finish()
            }
        }
    }
}

class AlarmActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getLongExtra(AlarmIntents.EXTRA_ID, -1L)
        if (id < 0) return
        when (intent.action) {
            AlarmIntents.ACTION_SNOOZE -> AlarmActions.snooze(context, id)
            AlarmIntents.ACTION_DISMISS -> AlarmActions.dismiss(context, id)
        }
    }
}

/** Re-arms alarms after reboot or app update (AlarmManager forgets them). */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED && intent.action != Intent.ACTION_MY_PACKAGE_REPLACED) return
        val app = context.applicationContext
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                AlarmRepository(app).rescheduleAll()
            } finally {
                pending.finish()
            }
        }
    }
}
