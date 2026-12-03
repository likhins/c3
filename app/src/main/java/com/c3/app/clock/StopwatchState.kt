package com.c3.app.clock

/** Pure stopwatch model driven by a monotonic clock value (SystemClock.elapsedRealtime()). */
data class StopwatchState(
    val accumulatedMs: Long = 0L,
    val runningSince: Long? = null,
    /** Cumulative elapsed time at each lap press. */
    val laps: List<Long> = emptyList(),
) {
    val isRunning: Boolean get() = runningSince != null

    fun elapsed(now: Long): Long = accumulatedMs + (runningSince?.let { (now - it).coerceAtLeast(0L) } ?: 0L)

    fun start(now: Long): StopwatchState = if (isRunning) this else copy(runningSince = now)

    fun pause(now: Long): StopwatchState =
        if (!isRunning) this else copy(accumulatedMs = elapsed(now), runningSince = null)

    fun reset(): StopwatchState = StopwatchState()

    fun lap(now: Long): StopwatchState = if (!isRunning) this else copy(laps = laps + elapsed(now))

    /** Per-lap durations (difference between consecutive cumulative lap times). */
    fun splits(): List<Long> = laps.mapIndexed { i, t -> t - (laps.getOrNull(i - 1) ?: 0L) }
}
