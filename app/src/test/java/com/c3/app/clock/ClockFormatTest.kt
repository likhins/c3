package com.c3.app.clock

import org.junit.Assert.assertEquals
import org.junit.Test

class ClockFormatTest {
    @Test fun stopwatch() {
        assertEquals("00:00.00", ClockFormat.stopwatch(0))
        assertEquals("01:05.43", ClockFormat.stopwatch(65_430))
        assertEquals("1:01:01.23", ClockFormat.stopwatch(3_661_230))
        assertEquals("00:00.00", ClockFormat.stopwatch(-5))
    }

    @Test fun timerRoundsUp() {
        assertEquals("00:00", ClockFormat.timer(0))
        assertEquals("00:01", ClockFormat.timer(1))
        assertEquals("05:00", ClockFormat.timer(300_000))
        assertEquals("01:00", ClockFormat.timer(59_001))
        assertEquals("1:00:00", ClockFormat.timer(3_600_000))
    }

    @Test fun clockAndRibbonValues() {
        assertEquals("07:05", ClockFormat.clock(7, 5))
        val v = ClockFormat.ribbonValues(5_400_000)
        assertEquals(1.5, v.hours, 1e-9)
        assertEquals(90.0, v.minutes, 1e-9)
    }
}
