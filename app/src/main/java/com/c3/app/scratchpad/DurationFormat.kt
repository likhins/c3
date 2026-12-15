package com.c3.app.scratchpad

/** Durations as people say them: "1 h 30 min", "10 min", "45 s". */
object DurationFormat {
    fun secondsFromHours(hours: Double): Long = Math.round(hours * 3600.0)
    fun secondsFromMinutes(minutes: Double): Long = Math.round(minutes * 60.0)

    /** Hours and minutes, rounded to the nearest minute; seconds only for anything under a minute. */
    fun compact(totalSeconds: Long): String {
        val s = totalSeconds.coerceAtLeast(0L)
        if (s == 0L) return "0 min"
        if (s < 60L) return "$s s"
        val minutes = (s + 30L) / 60L
        val h = minutes / 60L
        val m = minutes % 60L
        return buildList {
            if (h > 0) add("$h h")
            if (m > 0) add("$m min")
        }.joinToString(" ")
    }

    /** Like [compact] but keeps the seconds when there are any ("1 h 2 min 5 s"). */
    fun exact(totalSeconds: Long): String {
        val s = totalSeconds.coerceAtLeast(0L)
        val h = s / 3600L
        val m = (s % 3600L) / 60L
        val sec = s % 60L
        val parts = buildList {
            if (h > 0) add("$h h")
            if (m > 0) add("$m min")
            if (sec > 0) add("$sec s")
        }
        return if (parts.isEmpty()) "0 min" else parts.joinToString(" ")
    }
}
