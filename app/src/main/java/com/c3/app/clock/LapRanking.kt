package com.c3.app.clock

enum class LapRank { NORMAL, FASTEST, SLOWEST }

object LapRanking {
    /**
     * Ranks lap durations: the quickest is FASTEST, the longest SLOWEST, the rest NORMAL.
     * Nothing is ranked with fewer than two laps or when every lap is the same.
     */
    fun rank(splits: List<Long>): List<LapRank> {
        if (splits.size < 2) return splits.map { LapRank.NORMAL }
        val min = splits.min()
        val max = splits.max()
        if (min == max) return splits.map { LapRank.NORMAL }
        return splits.map {
            when (it) {
                min -> LapRank.FASTEST
                max -> LapRank.SLOWEST
                else -> LapRank.NORMAL
            }
        }
    }
}
