package com.c3.app.calc

import com.c3.app.scratchpad.ChipUnit
import com.c3.app.scratchpad.ScratchpadChip
import com.c3.app.scratchpad.formatNumber
import java.time.LocalDate
import kotlin.math.abs

/** How the calculator result is interpreted: raw number, decimal hours, or minutes (shown as H:MM). */
enum class TimeUnitMode(val label: String) { NUM("NUM"), HRS("HRS"), MIN("MIN") }

data class ResultDisplay(val primary: String, val secondary: String?)

object TimeMath {
    /** Minutes -> "H:MM" (hours may exceed 24), rounded to the nearest minute. */
    fun formatHoursMinutes(totalMinutes: Double): String {
        if (!totalMinutes.isFinite() || abs(totalMinutes) > 1e12) return formatNumber(totalMinutes)
        val rounded = Math.round(abs(totalMinutes))
        val h = rounded / 60
        val m = rounded % 60
        val sign = if (totalMinutes < 0 && rounded != 0L) "-" else ""
        return "$sign$h:${m.toString().padStart(2, '0')}"
    }

    fun display(value: Double, mode: TimeUnitMode): ResultDisplay = when (mode) {
        TimeUnitMode.NUM -> ResultDisplay(formatNumber(value), null)
        TimeUnitMode.HRS -> ResultDisplay("${formatNumber(value)} hrs", formatHoursMinutes(value * 60.0))
        TimeUnitMode.MIN -> ResultDisplay(formatHoursMinutes(value), "${formatNumber(value / 60.0)} hrs")
    }

    /** Value a ribbon chip contributes to an expression, converted to the active mode's unit. */
    fun chipValueFor(chip: ScratchpadChip, mode: TimeUnitMode): Double = when {
        chip.unit == ChipUnit.MINUTES && mode == TimeUnitMode.HRS -> chip.numericValue / 60.0
        chip.unit == ChipUnit.HOURS && mode == TimeUnitMode.MIN -> chip.numericValue * 60.0
        else -> chip.numericValue
    }

    /** today + N days (N rounded to the nearest whole day); null if outside the supported date range. */
    fun addDays(today: LocalDate, days: Double): LocalDate? =
        try { today.plusDays(Math.round(days)) } catch (e: RuntimeException) { null }
}
