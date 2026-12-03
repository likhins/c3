package com.c3.app.clock

import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId

/** Day bitmask: bit 0 = Monday ... bit 6 = Sunday. 0 = one-time alarm. */
object AlarmTime {
    const val ALL_DAYS = 127
    private val NAMES = listOf("MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN")

    /** Next firing time strictly after [now]. */
    fun nextTrigger(now: LocalDateTime, hour: Int, minute: Int, daysMask: Int): LocalDateTime {
        for (offset in 0..7) {
            val date = now.toLocalDate().plusDays(offset.toLong())
            val candidate = date.atTime(hour, minute)
            val dayOk = daysMask == 0 || (daysMask and (1 shl (date.dayOfWeek.value - 1))) != 0
            if (candidate.isAfter(now) && dayOk) return candidate
        }
        return now.toLocalDate().plusDays(1).atTime(hour, minute)
    }

    fun nextTriggerMillis(nowMs: Long, hour: Int, minute: Int, daysMask: Int, zone: ZoneId = ZoneId.systemDefault()): Long {
        val now = LocalDateTime.ofInstant(Instant.ofEpochMilli(nowMs), zone)
        return nextTrigger(now, hour, minute, daysMask).atZone(zone).toInstant().toEpochMilli()
    }

    fun daysSummary(mask: Int): String = when (mask) {
        0 -> "ONCE"
        ALL_DAYS -> "DAILY"
        31 -> "WEEKDAYS"
        96 -> "WEEKENDS"
        else -> NAMES.filterIndexed { i, _ -> (mask and (1 shl i)) != 0 }.joinToString(" ")
    }
}
