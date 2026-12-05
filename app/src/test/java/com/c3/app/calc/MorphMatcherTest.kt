package com.c3.app.calc

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MorphMatcherTest {
    @Test fun appendKeepsOldGlyphsInPlace() {
        assertArrayEquals(intArrayOf(0, 1, -1), MorphMatcher.match("12", "123"))
    }

    @Test fun removalDropsTail() {
        assertArrayEquals(intArrayOf(0, 1), MorphMatcher.match("123", "12"))
    }

    @Test fun commonSubsequenceSurvives() {
        assertArrayEquals(intArrayOf(0, 2), MorphMatcher.match("1.5", "15"))
        assertArrayEquals(intArrayOf(-1, 0), MorphMatcher.match("0", "30"))
    }

    @Test fun emptyCases() {
        assertArrayEquals(intArrayOf(-1), MorphMatcher.match("", "5"))
        assertArrayEquals(intArrayOf(), MorphMatcher.match("5", ""))
    }

    @Test fun swappedGlyphsStillTravel() {
        val m = MorphMatcher.match("2+3", "3+2")
        assertTrue(m.all { it >= 0 })
        assertEquals(3, m.toSet().size)
        val old = "2+3"
        val new = "3+2"
        m.forEachIndexed { i, o -> assertEquals(new[i], old[o]) }
    }

    @Test fun unrelatedTextMatchesNothing() {
        assertArrayEquals(intArrayOf(-1, -1), MorphMatcher.match("ab", "xy"))
    }
}
