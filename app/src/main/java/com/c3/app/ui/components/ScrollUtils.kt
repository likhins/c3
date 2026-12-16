package com.c3.app.ui.components

import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Velocity

/**
 * Swallows drags that start on this element so the tab pager around it never switches tabs from them.
 * Children that scroll (the typed expression, the answer) still get the drag first.
 */
fun Modifier.blockPagerDrags(): Modifier = this.pointerInput(Unit) {
    detectDragGestures(onDrag = { change, _ -> change.consume() })
}

/**
 * Put this *before* a scrollable (`Modifier.stopScrollChaining().verticalScroll(...)`): when the list reaches its
 * end, the leftover scroll is absorbed instead of being passed on to the tab pager.
 */
fun Modifier.stopScrollChaining(): Modifier = this.nestedScroll(
    object : NestedScrollConnection {
        override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset = available
        override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity = available
    },
)
