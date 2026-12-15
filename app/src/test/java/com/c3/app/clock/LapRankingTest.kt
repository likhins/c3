package com.c3.app.clock

import org.junit.Assert.assertEquals
import org.junit.Test

class LapRankingTest {
    @Test fun needsTwoLapsToRank() {
        assertEquals(emptyList<LapRank>(), LapRanking.rank(emptyList()))
        assertEquals(listOf(LapRank.NORMAL), LapRanking.rank(listOf(1000)))
    }

    @Test fun twoLapsAreFastestAndSlowest() {
        assertEquals(listOf(LapRank.FASTEST, LapRank.SLOWEST), LapRanking.rank(listOf(1000, 2000)))
    }

    @Test fun middleLapsStayNormal() {
        assertEquals(
            listOf(LapRank.SLOWEST, LapRank.FASTEST, LapRank.NORMAL),
            LapRanking.rank(listOf(3000, 1000, 2000)),
        )
    }

    @Test fun identicalLapsAreNotRanked() {
        assertEquals(listOf(LapRank.NORMAL, LapRank.NORMAL), LapRanking.rank(listOf(1500, 1500)))
    }
}
