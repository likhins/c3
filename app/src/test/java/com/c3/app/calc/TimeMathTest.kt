package com.c3.app.calc

import com.c3.app.scratchpad.ChipUnit
import com.c3.app.scratchpad.ScratchpadChip
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class TimeMathTest {
    @Test fun hoursMinutesFormatting() {
        assertEquals("0:00", TimeMath.formatHoursMinutes(0.0))
        assertEquals("0:05", TimeMath.formatHoursMinutes(5.0))
        assertEquals("1:30", TimeMath.formatHoursMinutes(90.0))
        assertEquals("1:00", TimeMath.formatHoursMinutes(59.6))
        assertEquals("25:00", TimeMath.formatHoursMinutes(1500.0))
        assertEquals("-0:30", TimeMath.formatHoursMinutes(-30.0))
    }

    @Test fun displayModes() {
        assertEquals(ResultDisplay("3", null), TimeMath.display(3.0, TimeUnitMode.NUM))
        assertEquals(ResultDisplay("2.5 hrs", "2:30"), TimeMath.display(2.5, TimeUnitMode.HRS))
        assertEquals(ResultDisplay("2:30", "2.5 hrs"), TimeMath.display(150.0, TimeUnitMode.MIN))
        assertEquals(ResultDisplay("0.25 hrs", "0:15"), TimeMath.display(0.25, TimeUnitMode.HRS))
    }

    @Test fun chipConversion() {
        val min = ScratchpadChip(1, "x", 90.0, ChipUnit.MINUTES)
        val hrs = ScratchpadChip(2, "y", 2.0, ChipUnit.HOURS)
        val num = ScratchpadChip(3, "z", 50.0, ChipUnit.NUMBER)
        assertEquals(1.5, TimeMath.chipValueFor(min, TimeUnitMode.HRS), 1e-9)
        assertEquals(90.0, TimeMath.chipValueFor(min, TimeUnitMode.MIN), 1e-9)
        assertEquals(120.0, TimeMath.chipValueFor(hrs, TimeUnitMode.MIN), 1e-9)
        assertEquals(2.0, TimeMath.chipValueFor(hrs, TimeUnitMode.HRS), 1e-9)
        assertEquals(50.0, TimeMath.chipValueFor(num, TimeUnitMode.MIN), 1e-9)
    }

    @Test fun dateOffsets() {
        val d = LocalDate.of(2026, 12, 2)
        assertEquals(LocalDate.of(2026, 12, 9), TimeMath.addDays(d, 7.0))
        assertEquals(LocalDate.of(2026, 12, 4), TimeMath.addDays(d, 1.6))
        assertEquals(LocalDate.of(2026, 12, 1), TimeMath.addDays(d, -1.0))
        assertNull(TimeMath.addDays(d, 1e18))
    }
}
