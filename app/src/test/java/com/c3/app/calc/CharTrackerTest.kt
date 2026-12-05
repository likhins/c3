package com.c3.app.calc

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class CharTrackerTest {
    @Test fun appendKeepsExistingIds() {
        val t = CharTracker("12")
        val a = t.diff("12").map { it.id }
        val b = t.diff("123")
        assertEquals(a, b.take(2).map { it.id })
        assertEquals('3', b.last().ch)
        assertNotEquals(a.last(), b.last().id)
    }

    @Test fun backspaceDropsTail() {
        val t = CharTracker("")
        val full = t.diff("123")
        val short = t.diff("12")
        assertEquals(full.take(2).map { it.id }, short.map { it.id })
    }

    @Test fun replacementGivesNewIds() {
        val t = CharTracker("")
        val before = t.diff("2+3").map { it.id }.toSet()
        val after = t.diff("5").map { it.id }
        assertEquals(emptySet<Long>(), before.intersect(after.toSet()))
    }

    @Test fun initialTextIsBelowBaseId() {
        val t = CharTracker("42")
        assertEquals(true, t.diff("42").all { it.id < t.baseId })
        assertEquals(true, t.diff("420").last().id >= t.baseId)
    }
}
