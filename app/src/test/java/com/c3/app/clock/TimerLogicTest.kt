package com.c3.app.clock

import org.junit.Assert.assertEquals
import org.junit.Test

class TimerLogicTest {
    private val running = TimerState.Running(endElapsed = 10_000, totalMs = 5_000)

    @Test fun runningRemainingAndElapsed() {
        assertEquals(3_000L, TimerLogic.remaining(running, 7_000))
        assertEquals(0L, TimerLogic.remaining(running, 12_000))
        assertEquals(2_000L, TimerLogic.elapsed(running, 7_000))
        assertEquals(0.6f, TimerLogic.progress(running, 7_000), 1e-4f)
    }

    @Test fun pausedAndFinished() {
        val paused = TimerState.Paused(remainingMs = 2_000, totalMs = 5_000)
        assertEquals(2_000L, TimerLogic.remaining(paused, 99))
        assertEquals(3_000L, TimerLogic.elapsed(paused, 99))
        val done = TimerState.Finished(5_000)
        assertEquals(0L, TimerLogic.remaining(done, 0))
        assertEquals(5_000L, TimerLogic.elapsed(done, 0))
        assertEquals(0f, TimerLogic.progress(done, 0), 0f)
    }

    @Test fun idle() {
        assertEquals(0L, TimerLogic.remaining(TimerState.Idle, 0))
        assertEquals(0L, TimerLogic.elapsed(TimerState.Idle, 0))
        assertEquals(1f, TimerLogic.progress(TimerState.Idle, 0), 0f)
        assertEquals(300_000L, TimerLogic.totalMs(TimerState.Idle, 300_000))
    }
}
