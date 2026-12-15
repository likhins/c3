package com.c3.app.scratchpad

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ScratchpadStateTest {
    @Test fun addAssignsIncreasingIds() {
        val s = ScratchpadState().add("A", 1.0, ChipUnit.NUMBER).add("B", 2.0, ChipUnit.HOURS)
        assertEquals(listOf(1L, 2L), s.chips.map { it.id })
        assertEquals(3L, s.nextId)
    }

    @Test fun removeByIdKeepsOthers() {
        val s = ScratchpadState().add("A", 1.0, ChipUnit.NUMBER).add("B", 2.0, ChipUnit.HOURS).remove(1L)
        assertEquals(listOf("B"), s.chips.map { it.label })
    }

    @Test fun removeLastAndClear() {
        val s = ScratchpadState().add("A", 1.0, ChipUnit.NUMBER).add("B", 2.0, ChipUnit.HOURS)
        assertEquals(listOf("A"), s.removeLast().chips.map { it.label })
        assertTrue(s.clear().chips.isEmpty())
    }

    @Test fun idsNeverReusedAfterClear() {
        val s = ScratchpadState().add("A", 1.0, ChipUnit.NUMBER).clear().add("B", 1.0, ChipUnit.NUMBER)
        assertEquals(2L, s.chips.single().id)
    }

    @Test fun displayValueFormatting() {
        assertEquals("2 h 30 min", ScratchpadChip(1, "x", 2.5, ChipUnit.HOURS).displayValue())
        assertEquals("45 min", ScratchpadChip(1, "x", 45.0, ChipUnit.MINUTES).displayValue())
        assertEquals("50", ScratchpadChip(1, "x", 50.0, ChipUnit.NUMBER).displayValue())
        assertEquals("7 d", ScratchpadChip(1, "x", 7.0, ChipUnit.DATE_DAYS).displayValue())
        assertEquals("20 min", ScratchpadChip(1, "x", 1.0 / 3.0, ChipUnit.HOURS).displayValue())
    }
}
