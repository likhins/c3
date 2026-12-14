package com.c3.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Drives the sliding indicator of a tab bar and lets the user drag it: touch the current tab and slide to the
 * tab you want. The indicator follows the finger, the content switches as the indicator crosses each tab,
 * and on release it eases into the nearest tab.
 *
 * [pos] is the indicator position in tab units (0f..count-1), [visualIndex] the tab it is currently over.
 * Apply [modifier] to the bar's container.
 */
class TabSlider(
    val pos: Animatable<Float, AnimationVector1D>,
    val dragging: State<Boolean>,
    val visualIndex: State<Int>,
    val modifier: Modifier,
)

@Composable
fun rememberTabSlider(index: Int, count: Int, vertical: Boolean, onSelect: (Int) -> Unit): TabSlider {
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val pos = remember { Animatable(index.toFloat()) }
    val dragging = remember { mutableStateOf(false) }
    val currentIndex by rememberUpdatedState(index)
    val select by rememberUpdatedState(onSelect)
    val visualIndex = remember { derivedStateOf { pos.value.roundToInt().coerceIn(0, count - 1) } }
    val settle = spring<Float>(dampingRatio = 0.75f, stiffness = Spring.StiffnessMediumLow)

    // taps, page swipes and deep links move the indicator with a spring
    LaunchedEffect(index) {
        if (!dragging.value) pos.animateTo(index.toFloat(), settle)
    }

    val modifier = Modifier.pointerInput(count, vertical) {
        var active = false
        var lastVisual = 0
        val segment = { (if (vertical) size.height else size.width).toFloat() / count }

        fun start(offset: Offset) {
            val along = if (vertical) offset.y else offset.x
            val touched = (along / segment()).toInt().coerceIn(0, count - 1)
            // the slide has to begin on the tab that is currently selected
            active = touched == currentIndex
            if (active) {
                dragging.value = true
                lastVisual = currentIndex
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
        }

        fun move(change: PointerInputChange, amount: Float) {
            if (!active) return
            change.consume()
            val next = (pos.value + amount / segment()).coerceIn(0f, (count - 1).toFloat())
            scope.launch { pos.snapTo(next) }
            val v = next.roundToInt()
            if (v != lastVisual) {
                lastVisual = v
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                select(v)
            }
        }

        fun end() {
            if (!active) return
            active = false
            dragging.value = false
            val target = pos.value.roundToInt().coerceIn(0, count - 1)
            select(target)
            scope.launch { pos.animateTo(target.toFloat(), settle) }
        }

        if (vertical) {
            detectVerticalDragGestures(
                onDragStart = { start(it) },
                onDragEnd = { end() },
                onDragCancel = { end() },
                onVerticalDrag = { change, amount -> move(change, amount) },
            )
        } else {
            detectHorizontalDragGestures(
                onDragStart = { start(it) },
                onDragEnd = { end() },
                onDragCancel = { end() },
                onHorizontalDrag = { change, amount -> move(change, amount) },
            )
        }
    }
    return TabSlider(pos, dragging, visualIndex, modifier)
}
