package com.c3.app.calc

import org.junit.Assert.assertEquals
import org.junit.Test

class HistoryCodecTest {
    @Test fun roundTrip() {
        val items = listOf(HistoryItem("2+2", "4", 200L), HistoryItem("sin(30)", "0.5", 100L))
        assertEquals(items, HistoryCodec.decode(HistoryCodec.encode(items)))
    }

    @Test fun malformedLinesAreSkipped() {
        val raw = "oops\n123\tx\nnot-a-number\t4\t1+3\n5\t4\t1+3"
        assertEquals(listOf(HistoryItem("1+3", "4", 5L)), HistoryCodec.decode(raw))
    }

    @Test fun emptyInput() {
        assertEquals(emptyList<HistoryItem>(), HistoryCodec.decode(""))
        assertEquals("", HistoryCodec.encode(emptyList()))
    }
}
