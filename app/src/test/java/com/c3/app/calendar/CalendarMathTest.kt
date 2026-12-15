package com.c3.app.calendar

import com.c3.app.scratchpad.ChipUnit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

class CalendarMathTest {
    @Test fun grid_mondayStart_december2026() {
        val g = CalendarMath.monthGrid(YearMonth.of(2026, 12)) // Dec 1 2026 is a Tuesday
        assertEquals(35, g.size)
        assertNull(g[0])
        assertEquals(LocalDate.of(2026, 12, 1), g[1])
        assertEquals(LocalDate.of(2026, 12, 31), g[31])
        assertNull(g[32])
    }

    @Test fun grid_sundayStart() {
        val g = CalendarMath.monthGrid(YearMonth.of(2026, 12), DayOfWeek.SUNDAY)
        assertNull(g[1])
        assertEquals(LocalDate.of(2026, 12, 1), g[2])
    }

    @Test fun grid_febStartingOnSunday_needsFiveRows() {
        val g = CalendarMath.monthGrid(YearMonth.of(2026, 2)) // Feb 1 2026 is a Sunday
        assertEquals(35, g.size)
        assertEquals(LocalDate.of(2026, 2, 1), g[6])
    }

    @Test fun grid_perfectFourWeeks() {
        val g = CalendarMath.monthGrid(YearMonth.of(2027, 2)) // Feb 1 2027 is a Monday
        assertEquals(28, g.size)
        assertEquals(LocalDate.of(2027, 2, 1), g[0])
    }

    @Test fun timeFormatting() {
        assertEquals("09:00", CalendarMath.clockText(540))
        assertEquals("01:00", CalendarMath.clockText(1500))
        assertEquals("09:00\u201310:30", CalendarMath.timeRange(540, 90))
        assertEquals("23:00\u201301:00", CalendarMath.timeRange(1380, 120))
    }

    @Test fun rates() {
        assertEquals(50.0, CalendarMath.parseRate("50")!!, 1e-9)
        assertEquals(120.5, CalendarMath.parseRate("\u20B9120.5")!!, 1e-9)
        assertNull(CalendarMath.parseRate("design"))
        assertEquals("50/h = 75", CalendarMath.describeRate(90, "50"))
        assertEquals("DESIGN", CalendarMath.describeRate(60, "design"))
        assertNull(CalendarMath.describeRate(60, "  "))
    }

    @Test fun hoursAndBlocks() {
        assertEquals(1.5, CalendarMath.hours(90), 1e-9)
        assertEquals(210, CalendarMath.blockMinutes(3.5, ChipUnit.HOURS))
        assertEquals(45, CalendarMath.blockMinutes(45.0, ChipUnit.MINUTES))
        assertEquals(1440, CalendarMath.blockMinutes(75.0, ChipUnit.HOURS))
        assertEquals(5, CalendarMath.blockMinutes(0.01, ChipUnit.HOURS))
        assertNull(CalendarMath.blockMinutes(2.0, ChipUnit.NUMBER))
        assertNull(CalendarMath.blockMinutes(7.0, ChipUnit.DATE_DAYS))
    }

    @Test fun durationText() {
        assertEquals("1 h", CalendarMath.durationText(60))
        assertEquals("10 min", CalendarMath.durationText(10))
        assertEquals("1 h 30 min", CalendarMath.durationText(90))
    }

    @Test fun chipLabels() {
        assertEquals("DESIGN REV", CalendarMath.chipLabel("  design review call "))
        assertEquals("BLOCK", CalendarMath.chipLabel("   "))
    }
}
