package com.c3.app.clock

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StopwatchStateTest {
    @Test fun runsAndPauses() {
        val s = StopwatchState().start(1_000)
        assertTrue(s.isRunning)
        assertEquals(500L, s.elapsed(1_500))
        val p = s.pause(2_000)
        assertFalse(p.isRunning)
        assertEquals(1_000L, p.elapsed(9_999))
        assertEquals(1_300L, p.start(5_000).elapsed(5_300))
    }

    @Test fun lapsAndSplits() {
        val s = StopwatchState().start(0).lap(1_000).lap(3_500)
        assertEquals(listOf(1_000L, 3_500L), s.laps)
        assertEquals(listOf(1_000L, 2_500L), s.splits())
    }

    @Test fun lapIgnoredWhenPausedAndResetClears() {
        val paused = StopwatchState().start(0).pause(500)
        assertEquals(emptyList<Long>(), paused.lap(900).laps)
        assertEquals(StopwatchState(), paused.reset())
    }

    @Test fun startWhileRunningIsNoOp() {
        val s = StopwatchState().start(100)
        assertEquals(s, s.start(999))
    }
}
