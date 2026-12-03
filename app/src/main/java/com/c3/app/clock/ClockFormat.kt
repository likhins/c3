package com.c3.app.clock

import java.util.Locale

object ClockFormat {
    /** Stopwatch: "MM:SS.cc", or "H:MM:SS.cc" from one hour up. */
    fun stopwatch(ms: Long): String {
        val t = ms.coerceAtLeast(0L)
        val cs = (t / 10) % 100
        val s = (t / 1000) % 60
        val m = (t / 60_000) % 60
        val h = t / 3_600_000
        return if (h > 0) "%d:%02d:%02d.%02d".format(Locale.ROOT, h, m, s, cs)
        else "%02d:%02d.%02d".format(Locale.ROOT, m, s, cs)
    }

    /** Countdown: rounds UP to the next whole second so 00:00 only shows at zero. */
    fun timer(ms: Long): String {
        val total = (ms.coerceAtLeast(0L) + 999) / 1000
        val s = total % 60
        val m = (total / 60) % 60
        val h = total / 3600
        return if (h > 0) "%d:%02d:%02d".format(Locale.ROOT, h, m, s)
        else "%02d:%02d".format(Locale.ROOT, m, s)
    }

    fun clock(hour: Int, minute: Int): String = "%02d:%02d".format(Locale.ROOT, hour, minute)

    data class RibbonValues(val hours: Double, val minutes: Double)

    fun ribbonValues(ms: Long): RibbonValues = RibbonValues(ms / 3_600_000.0, ms / 60_000.0)
}
