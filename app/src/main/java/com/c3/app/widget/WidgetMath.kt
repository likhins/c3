package com.c3.app.widget

import com.c3.app.clock.AlarmEntity
import com.c3.app.clock.AlarmTime
import java.time.ZoneId

data class NextAlarm(val alarm: AlarmEntity, val triggerMs: Long)

object WidgetMath {
    /** Earliest upcoming trigger among enabled alarms. */
    fun nextAlarm(alarms: List<AlarmEntity>, nowMs: Long, zone: ZoneId = ZoneId.systemDefault()): NextAlarm? =
        alarms.filter { it.enabled }
            .map { NextAlarm(it, AlarmTime.nextTriggerMillis(nowMs, it.hour, it.minute, it.daysMask, zone)) }
            .minByOrNull { it.triggerMs }

    /** "IN 12M", "IN 5H 12M", "IN 1D 2H". Rounds up to the next whole minute. */
    fun untilText(deltaMs: Long): String {
        if (deltaMs <= 0) return "NOW"
        val minutes = (deltaMs + 59_999L) / 60_000L
        val days = minutes / 1440
        val hours = (minutes % 1440) / 60
        val mins = minutes % 60
        return when {
            days > 0 -> "IN ${days}D ${hours}H"
            hours > 0 -> "IN ${hours}H ${mins}M"
            else -> "IN ${mins}M"
        }
    }
}
