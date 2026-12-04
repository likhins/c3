package com.c3.app.widget

import com.c3.app.clock.AlarmEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDateTime
import java.time.ZoneId

class WidgetMathTest {
    private val utc = ZoneId.of("UTC")
    private fun ms(y: Int, mo: Int, d: Int, h: Int, mi: Int) =
        LocalDateTime.of(y, mo, d, h, mi).atZone(utc).toInstant().toEpochMilli()

    @Test fun picksEarliestEnabled() {
        val now = ms(2026, 12, 2, 6, 0)
        val alarms = listOf(
            AlarmEntity(id = 1, hour = 9, minute = 0),
            AlarmEntity(id = 2, hour = 7, minute = 0),
            AlarmEntity(id = 3, hour = 6, minute = 30, enabled = false),
        )
        val next = WidgetMath.nextAlarm(alarms, now, utc)!!
        assertEquals(2L, next.alarm.id)
        assertEquals(ms(2026, 12, 2, 7, 0), next.triggerMs)
    }

    @Test fun passedTimeRollsToTomorrow() {
        val now = ms(2026, 12, 2, 10, 0)
        val next = WidgetMath.nextAlarm(listOf(AlarmEntity(id = 1, hour = 9, minute = 0)), now, utc)!!
        assertEquals(ms(2026, 12, 3, 9, 0), next.triggerMs)
    }

    @Test fun noneWhenAllDisabledOrEmpty() {
        assertNull(WidgetMath.nextAlarm(emptyList(), 0L, utc))
        assertNull(WidgetMath.nextAlarm(listOf(AlarmEntity(id = 1, hour = 7, minute = 0, enabled = false)), 0L, utc))
    }

    @Test fun untilText() {
        assertEquals("NOW", WidgetMath.untilText(0))
        assertEquals("IN 1M", WidgetMath.untilText(30_000))
        assertEquals("IN 12M", WidgetMath.untilText(12 * 60_000L))
        assertEquals("IN 1H 0M", WidgetMath.untilText(3_600_000L))
        assertEquals("IN 5H 12M", WidgetMath.untilText((5 * 60 + 12) * 60_000L))
        assertEquals("IN 1D 2H", WidgetMath.untilText(26 * 3_600_000L))
        assertEquals("IN 1D 0H", WidgetMath.untilText(24 * 3_600_000L))
    }
}
