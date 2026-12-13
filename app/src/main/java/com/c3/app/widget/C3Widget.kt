package com.c3.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.view.View
import android.widget.RemoteViews
import com.c3.app.LaunchTargets
import com.c3.app.MainActivity
import com.c3.app.R
import com.c3.app.clock.AlarmTime
import com.c3.app.clock.C3Database
import com.c3.app.clock.ClockFormat
import com.c3.app.ui.theme.LogoMetrics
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
                appWidgetIds.forEach { id ->
                    val minWidthDp = appWidgetManager.getAppWidgetOptions(id)
                        .getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 250)
                    appWidgetManager.updateAppWidget(id, buildViews(app, next, now, minWidthDp))
                }
            } finally {
                pending.finish()
            }
        }
    }

    override fun onAppWidgetOptionsChanged(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int, newOptions: Bundle) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        onUpdate(context, appWidgetManager, intArrayOf(appWidgetId))
    }

    private fun buildViews(ctx: Context, next: NextAlarm?, now: Long, minWidthDp: Int): RemoteViews {
        val v = RemoteViews(ctx.packageName, R.layout.widget_c3)
        val display = FontResolver.display(ctx)
        val body = FontResolver.body(ctx, medium = false)
        val bodyMedium = FontResolver.body(ctx, medium = true)
        val maxPx = ((minWidthDp - 28) * ctx.resources.displayMetrics.density).toInt().coerceAtLeast(60)

        fun text(viewId: Int, text: String, tf: Typeface, sp: Float, color: Int, spacing: Float = 0f, max: Int = Int.MAX_VALUE, tnum: Boolean = false) {
            v.setImageViewBitmap(viewId, WidgetText.render(ctx, text, tf, sp, color, spacing, max, tnum))
            v.setCharSequence(viewId, "setContentDescription", text)
        }

        val time: String
        val detail: String
        if (next != null) {
            time = ClockFormat.clock(next.alarm.hour, next.alarm.minute)
            detail = AlarmTime.daysSummary(next.alarm.daysMask) + " \u00B7 " + WidgetMath.untilText(next.triggerMs - now)
            v.setViewVisibility(R.id.widget_live_dot, View.VISIBLE)
        } else {
            time = "--:--"
            detail = "NO ALARM SET"
            v.setViewVisibility(R.id.widget_live_dot, View.GONE)
        }

        v.setImageViewBitmap(R.id.widget_logo, WidgetText.renderSuperscript(ctx, "c", WHITE, "3", RED, display, 22f, LogoMetrics.SUP_SCALE, LogoMetrics.SUP_RAISE))
        v.setCharSequence(R.id.widget_logo, "setContentDescription", "c3")
        text(R.id.widget_label, "NEXT ALARM", bodyMedium, 10f, MUTED, 0.12f)
        text(R.id.widget_time, time, display, 34f, WHITE, tnum = true)
        text(R.id.widget_detail, detail, body, 11f, MUTED, 0.08f, maxPx)
        text(R.id.widget_btn_calc, "CALC", bodyMedium, 11f, WHITE, 0.1f)
        text(R.id.widget_btn_cal, "CAL", bodyMedium, 11f, WHITE, 0.1f)
        text(R.id.widget_btn_timer, "TIMER", bodyMedium, 11f, WHITE, 0.1f)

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
        private const val WHITE = 0xFFFFFFFF.toInt()
        private const val RED = 0xFFD71921.toInt()
        private const val MUTED = 0xFF8E8E93.toInt()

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
