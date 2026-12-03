package com.c3.app.clock

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDateTime

class AlarmTimeTest {
    private val wed = LocalDateTime.of(2026, 12, 2, 10, 0) // a Wednesday

    @Test fun laterToday() =
        assertEquals(LocalDateTime.of(2026, 12, 2, 11, 0), AlarmTime.nextTrigger(wed, 11, 0, 0))

    @Test fun earlierTimeRollsToTomorrow() =
        assertEquals(LocalDateTime.of(2026, 12, 3, 9, 0), AlarmTime.nextTrigger(wed, 9, 0, 0))

    @Test fun exactlyNowRollsToTomorrow() =
        assertEquals(LocalDateTime.of(2026, 12, 3, 10, 0), AlarmTime.nextTrigger(wed, 10, 0, 0))

    @Test fun mondayOnly() =
        assertEquals(LocalDateTime.of(2026, 12, 7, 11, 0), AlarmTime.nextTrigger(wed, 11, 0, 1))

    @Test fun weekdaysFromFridayEvening() {
        val fri = LocalDateTime.of(2026, 12, 4, 18, 0)
        assertEquals(LocalDateTime.of(2026, 12, 7, 9, 0), AlarmTime.nextTrigger(fri, 9, 0, 31))
    }

    @Test fun todayCountsWhenDayMatches() =
        assertEquals(LocalDateTime.of(2026, 12, 2, 11, 0), AlarmTime.nextTrigger(wed, 11, 0, 4))

    @Test fun sameWeekdayNextWeek() =
        assertEquals(LocalDateTime.of(2026, 12, 9, 9, 0), AlarmTime.nextTrigger(wed, 9, 0, 4))

    @Test fun summaries() {
        assertEquals("ONCE", AlarmTime.daysSummary(0))
        assertEquals("DAILY", AlarmTime.daysSummary(127))
        assertEquals("WEEKDAYS", AlarmTime.daysSummary(31))
        assertEquals("WEEKENDS", AlarmTime.daysSummary(96))
        assertEquals("MON WED", AlarmTime.daysSummary(5))
    }
}
