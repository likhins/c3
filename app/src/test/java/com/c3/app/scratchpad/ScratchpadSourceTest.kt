package com.c3.app.scratchpad

import org.junit.Assert.assertEquals
import org.junit.Test

class ScratchpadSourceTest {
    private val s = ScratchpadState()
        .add("MEETING", 1.5, ChipUnit.HOURS, "Meeting", "event:7")
        .add("MEETING", 1.5, ChipUnit.HOURS, "Meeting", "event:7")
        .add("PLAN", 2.0, ChipUnit.HOURS, "Plan", "event:8")
        .add("BILLS", 4250.0, ChipUnit.NUMBER)

    @Test fun deletingAnEventUnpinsEveryChipFromIt() {
        val r = s.removeBySource(listOf("event:7"))
        assertEquals(listOf("PLAN", "BILLS"), r.chips.map { it.label })
    }

    @Test fun severalSourcesAtOnce() {
        val r = s.removeBySource(listOf("event:7", "event:8"))
        assertEquals(listOf("BILLS"), r.chips.map { it.label })
    }

    @Test fun chipsWithoutASourceAreNeverTouched() {
        assertEquals(s, s.removeBySource(listOf("", "event:99")))
    }

    @Test fun sourceSurvivesStorageRoundTrip() {
        val chip = s.chips.first()
        assertEquals("event:7", chip.toEntity().toChip().sourceId)
    }
}
