package com.c3.app.clock

sealed interface TimerState {
    data object Idle : TimerState
    data class Running(val endElapsed: Long, val totalMs: Long) : TimerState
    data class Paused(val remainingMs: Long, val totalMs: Long) : TimerState
    data class Finished(val totalMs: Long) : TimerState
}

object TimerLogic {
    fun remaining(s: TimerState, now: Long): Long = when (s) {
        is TimerState.Running -> (s.endElapsed - now).coerceAtLeast(0L)
        is TimerState.Paused -> s.remainingMs
        is TimerState.Finished -> 0L
        TimerState.Idle -> 0L
    }

    fun totalMs(s: TimerState, setMs: Long): Long = when (s) {
        is TimerState.Running -> s.totalMs
        is TimerState.Paused -> s.totalMs
        is TimerState.Finished -> s.totalMs
        TimerState.Idle -> setMs
    }

    fun elapsed(s: TimerState, now: Long): Long = when (s) {
        is TimerState.Running -> s.totalMs - remaining(s, now)
        is TimerState.Paused -> s.totalMs - s.remainingMs
        is TimerState.Finished -> s.totalMs
        TimerState.Idle -> 0L
    }

    /** Ring fill: full when idle, shrinking to empty at finish. */
    fun progress(s: TimerState, now: Long): Float = when (s) {
        TimerState.Idle -> 1f
        is TimerState.Finished -> 0f
        is TimerState.Running -> if (s.totalMs > 0) remaining(s, now).toFloat() / s.totalMs else 0f
        is TimerState.Paused -> if (s.totalMs > 0) s.remainingMs.toFloat() / s.totalMs else 0f
    }
}
