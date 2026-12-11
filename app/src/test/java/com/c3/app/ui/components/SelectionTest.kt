package com.c3.app.ui.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SelectionTest {
    @Test fun longPressStartsAndTapsToggle() {
        val s = Selection<Long>()
        assertFalse(s.active)
        s.start(1)
        s.start(1) // idempotent
        assertTrue(s.active)
        assertEquals(1, s.count)
        s.toggle(2)
        assertEquals(2, s.count)
        s.toggle(1)
        assertFalse(s.isSelected(1))
        s.toggle(2)
        assertFalse(s.active) // selection ends when the last item is deselected
    }

    @Test fun selectAllAndClear() {
        val s = Selection<Long>()
        s.selectAll(listOf(1, 2, 3))
        assertEquals(3, s.count)
        s.clear()
        assertFalse(s.active)
    }

    @Test fun retainOnlyDropsDeletedKeys() {
        val s = Selection<Long>()
        s.selectAll(listOf(1, 2, 3))
        s.retainOnly(listOf(2, 3, 4))
        assertEquals(listOf(2L, 3L), s.keys.sorted())
    }
}
