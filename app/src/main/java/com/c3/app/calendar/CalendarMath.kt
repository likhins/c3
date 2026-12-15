package com.c3.app.calendar

import com.c3.app.scratchpad.ChipUnit
import com.c3.app.scratchpad.formatNumber
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.util.Locale

object CalendarMath {
    const val MIN_BLOCK_MINUTES = 5
    const val MAX_BLOCK_MINUTES = 24 * 60

    /** Month laid out as full weeks; days outside the month are null. */
    fun monthGrid(month: YearMonth, weekStart: DayOfWeek = DayOfWeek.MONDAY): List<LocalDate?> {
        val lead = (month.atDay(1).dayOfWeek.value - weekStart.value + 7) % 7
        val days = month.lengthOfMonth()
        val total = ((lead + days + 6) / 7) * 7
        return List(total) { i ->
            val d = i - lead + 1
            if (d in 1..days) month.atDay(d) else null
        }
    }

    fun hours(durationMinutes: Int): Double = durationMinutes / 60.0

    /** "1 h 30 min" style text for a duration in minutes. */
    fun durationText(minutes: Int): String = com.c3.app.scratchpad.DurationFormat.compact(minutes * 60L)

    fun clockText(minutes: Int): String {
        val m = ((minutes % 1440) + 1440) % 1440
        return "%02d:%02d".format(Locale.ROOT, m / 60, m % 60)
    }

    fun timeRange(startMinutes: Int, durationMinutes: Int): String =
        clockText(startMinutes) + "\u2013" + clockText(startMinutes + durationMinutes)

    /** Accepts "50", "50.5", "$50", "\u20B950". Anything else is treated as a plain tag. */
    fun parseRate(raw: String): Double? =
        raw.trim().trimStart('$', '\u20B9', '\u20AC', '\u00A3').trim().toDoubleOrNull()

    fun earnings(durationMinutes: Int, rate: Double): Double = durationMinutes / 60.0 * rate

    /** "50/h = 75" for numeric rates, the upper-cased tag otherwise, null when blank. */
    fun describeRate(durationMinutes: Int, raw: String): String? {
        if (raw.isBlank()) return null
        val rate = parseRate(raw) ?: return raw.trim().uppercase()
        return "${formatNumber(rate)}/h = ${formatNumber(earnings(durationMinutes, rate))}"
    }

    /** Scratchpad chip -> block length in minutes, or null if the chip is not time-based. */
    fun blockMinutes(value: Double, unit: ChipUnit): Int? {
        val minutes = when (unit) {
            ChipUnit.HOURS -> value * 60.0
            ChipUnit.MINUTES -> value
            else -> return null
        }
        if (!minutes.isFinite()) return null
        return Math.round(minutes).coerceIn(MIN_BLOCK_MINUTES.toLong(), MAX_BLOCK_MINUTES.toLong()).toInt()
    }

    fun chipLabel(title: String): String = title.trim().uppercase().take(10).ifBlank { "BLOCK" }
}
