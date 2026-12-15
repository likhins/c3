package com.c3.app.scratchpad

import org.junit.Assert.assertEquals
import org.junit.Test

class DurationFormatTest {
    @Test fun compactReadsAsHoursAndMinutes() {
        assertEquals("0 min", DurationFormat.compact(0))
        assertEquals("45 s", DurationFormat.compact(45))
        assertEquals("1 min", DurationFormat.compact(60))
        assertEquals("10 min", DurationFormat.compact(600))
        assertEquals("1 h", DurationFormat.compact(3600))
        assertEquals("1 h 30 min", DurationFormat.compact(5400))
        assertEquals("1 h 1 min", DurationFormat.compact(3660))
    }

    @Test fun compactRoundsToTheNearestMinute() {
        assertEquals("1 h", DurationFormat.compact(3629))
        assertEquals("2 h", DurationFormat.compact(7199))
        assertEquals("1 h 1 min", DurationFormat.compact(3631))
    }

    @Test fun exactKeepsSeconds() {
        assertEquals("1 h 2 min 5 s", DurationFormat.exact(3725))
        assertEquals("10 min", DurationFormat.exact(600))
        assertEquals("0 min", DurationFormat.exact(0))
    }

    @Test fun decimalHoursNoLongerLeak() {
        // 0.1666666667 h (the "0.17 h" from the screenshot) is simply 10 minutes
        assertEquals("10 min", DurationFormat.compact(DurationFormat.secondsFromHours(1.0 / 6.0)))
        assertEquals("10 min", ScratchpadChip(1, "X", 1.0 / 6.0, ChipUnit.HOURS).exactValue())
        assertEquals("45 min", ScratchpadChip(1, "X", 45.0, ChipUnit.MINUTES).displayValue())
    }
}
