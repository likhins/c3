package com.c3.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.RemoteViews
import com.c3.app.LaunchTargets
import com.c3.app.MainActivity
import com.c3.app.R
import com.c3.app.clock.AlarmTime
import com.c3.app.clock.C3Database
import com.c3.app.clock.ClockFormat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/** Home-screen widget: next alarm + quick-launch pills for Calc, Cal and Timer. */
class C3Widget : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val app = context.applicationContext
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val now = System.currentTimeMillis()
                val next = try {
                    WidgetMath.nextAlarm(C3Database.get(app).alarmDao().getEnabled(), now)
                } catch (e: Exception) {
                    null
                }
                val views = buildViews(app, next, now)
                appWidgetIds.forEach { appWidgetManager.updateAppWidget(it, views) }
            } finally {
                pending.finish()
            }
        }
    }

    private fun buildViews(ctx: Context, next: NextAlarm?, now: Long): RemoteViews {
        val v = RemoteViews(ctx.packageName, R.layout.widget_c3)
        if (next != null) {
            v.setTextViewText(R.id.widget_time, ClockFormat.clock(next.alarm.hour, next.alarm.minute))
            v.setTextViewText(
                R.id.widget_detail,
                AlarmTime.daysSummary(next.alarm.daysMask) + " \u00B7 " + WidgetMath.untilText(next.triggerMs - now),
            )
            v.setViewVisibility(R.id.widget_live_dot, View.VISIBLE)
        } else {
            v.setTextViewText(R.id.widget_time, "--:--")
            v.setTextViewText(R.id.widget_detail, "NO ALARM SET")
            v.setViewVisibility(R.id.widget_live_dot, View.GONE)
        }
        v.setOnClickPendingIntent(R.id.widget_time, launch(ctx, LaunchTargets.ALARM, 1))
        v.setOnClickPendingIntent(R.id.widget_detail, launch(ctx, LaunchTargets.ALARM, 1))
        v.setOnClickPendingIntent(R.id.widget_btn_calc, launch(ctx, LaunchTargets.CALC, 2))
        v.setOnClickPendingIntent(R.id.widget_btn_cal, launch(ctx, LaunchTargets.CAL, 3))
        v.setOnClickPendingIntent(R.id.widget_btn_timer, launch(ctx, LaunchTargets.TIMER, 4))
        return v
    }

    private fun launch(ctx: Context, target: String, requestCode: Int): PendingIntent {
        val i = Intent(ctx, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            .putExtra(LaunchTargets.EXTRA, target)
        return PendingIntent.getActivity(ctx, requestCode, i, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    }

    companion object {
        /** Ask every placed widget to refresh (call after alarms change). No-op if none are placed. */
        fun requestUpdate(ctx: Context) {
            val app = ctx.applicationContext
            val mgr = AppWidgetManager.getInstance(app)
            val ids = mgr.getAppWidgetIds(ComponentName(app, C3Widget::class.java))
            if (ids.isEmpty()) return
            app.sendBroadcast(
                Intent(app, C3Widget::class.java)
                    .setAction(AppWidgetManager.ACTION_APPWIDGET_UPDATE)
                    .putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids),
            )
        }
    }
}
