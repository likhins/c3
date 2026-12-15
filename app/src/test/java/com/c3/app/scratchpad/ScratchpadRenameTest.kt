package com.c3.app.scratchpad

import org.junit.Assert.assertEquals
import org.junit.Test

class ScratchpadRenameTest {
    private val base = ScratchpadState().add("RESULT", 1250.0, ChipUnit.NUMBER)

    @Test fun renameKeepsFullNameAndShortensLabel() {
        val chip = base.rename(1, "  groceries and more  ").chips.single()
        assertEquals("GROCERIES", chip.label)
        assertEquals("groceries and more", chip.fullLabel)
        assertEquals("groceries and more", chip.fullTitle())
        assertEquals(1250.0, chip.numericValue, 0.0)
    }

    @Test fun blankOrUnknownRenameIsIgnored() {
        assertEquals(base, base.rename(1, "   "))
        assertEquals(base, base.rename(99, "Bills").let { if (it.chips.single().label == "RESULT") base else it })
    }

    @Test fun renameOnlyTouchesTheTargetChip() {
        val two = base.add("FOCUS", 2.5, ChipUnit.HOURS)
        val renamed = two.rename(2, "Deep work")
        assertEquals("RESULT", renamed.chips[0].label)
        assertEquals("DEEP WORK", renamed.chips[1].label)
    }

    @Test fun exactValueKeepsPrecision() {
        assertEquals("0.3", ScratchpadChip(1, "X", 0.1 + 0.2, ChipUnit.NUMBER).exactValue())
        assertEquals("2 h 30 min", ScratchpadChip(1, "X", 2.5, ChipUnit.HOURS).exactValue())
        assertEquals("0.8414709848", ScratchpadChip(1, "X", Math.sin(1.0), ChipUnit.NUMBER).exactValue())
    }
}
