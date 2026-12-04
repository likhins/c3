package com.c3.app.scratchpad

import org.junit.Assert.assertEquals
import org.junit.Test

class ScratchpadStoreTest {
    @Test fun roundTrip() {
        val chip = ScratchpadChip(7, "FOCUS", 2.5, ChipUnit.HOURS)
        assertEquals(chip, chip.toEntity().toChip())
    }

    @Test fun unknownUnitFallsBackToNumber() {
        val e = ScratchpadChipEntity(1, "X", 3.0, "SOMETHING_NEW")
        assertEquals(ChipUnit.NUMBER, e.toChip().unit)
    }

    @Test fun restoredStateContinuesIds() {
        val state = listOf(
            ScratchpadChipEntity(2, "A", 1.0, "NUMBER"),
            ScratchpadChipEntity(5, "B", 90.0, "MINUTES"),
        ).toState()
        assertEquals(listOf(2L, 5L), state.chips.map { it.id })
        assertEquals(6L, state.nextId)
        assertEquals(7L, state.add("C", 1.0, ChipUnit.NUMBER).nextId)
    }

    @Test fun emptyStoreGivesFreshState() {
        assertEquals(ScratchpadState(), emptyList<ScratchpadChipEntity>().toState())
    }
}
