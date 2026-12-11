package com.c3.app.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.c3.app.ui.theme.C3

/**
 * Multi-select state: long-press starts it, taps toggle, and it ends when nothing is selected.
 * Used for calendar events, alarms and calculator history.
 */
@Stable
class Selection<K> {
    private val items = mutableStateListOf<K>()

    val keys: List<K> get() = items
    val count: Int get() = items.size
    val active: Boolean get() = items.isNotEmpty()

    fun isSelected(key: K): Boolean = key in items
    fun toggle(key: K) { if (!items.remove(key)) items.add(key) }
    fun start(key: K) { if (key !in items) items.add(key) }
    fun selectAll(all: Collection<K>) { items.clear(); items.addAll(all) }
    fun clear() { items.clear() }

    /** Drops selected keys that no longer exist (e.g. after a delete). */
    fun retainOnly(valid: Collection<K>) {
        val keep = valid.toSet()
        items.retainAll(keep)
    }
}

@Composable
fun <K> rememberSelection(): Selection<K> = remember { Selection() }

/** Card with an animated selection outline and a tiny press-in when selected. */
@Composable
fun Modifier.selectableCard(selected: Boolean): Modifier {
    val c = C3.colors
    val border by animateColorAsState(if (selected) c.text else c.border, tween(180), label = "cardBorder")
    val scale by animateFloatAsState(
        targetValue = if (selected) 0.98f else 1f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMedium),
        label = "cardScale",
    )
    val shape = RoundedCornerShape(20.dp)
    return this
        .graphicsLayer { scaleX = scale; scaleY = scale }
        .clip(shape)
        .background(c.card, shape)
        .border(if (selected) 2.dp else 1.dp, border, shape)
}

@Composable
fun SelectionDot(selected: Boolean) {
    val c = C3.colors
    val fill by animateColorAsState(if (selected) c.text else Color.Transparent, tween(160), label = "dotFill")
    val line by animateColorAsState(if (selected) c.text else c.muted, tween(160), label = "dotLine")
    val check by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium),
        label = "dotCheck",
    )
    Box(
        Modifier.size(24.dp).clip(CircleShape).background(fill, CircleShape).border(1.5.dp, line, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            Icons.Filled.Check,
            contentDescription = null,
            tint = c.canvas,
            modifier = Modifier.size(14.dp).graphicsLayer { scaleX = check; scaleY = check; alpha = check },
        )
    }
}

/** The check circle that slides in at the start of a row while selecting. Use inside a Row. */
@Composable
fun SelectionLeading(selecting: Boolean, selected: Boolean) {
    AnimatedVisibility(
        visible = selecting,
        enter = fadeIn(tween(160)) + expandHorizontally(tween(220)),
        exit = fadeOut(tween(120)) + shrinkHorizontally(tween(200)),
    ) {
        Row {
            SelectionDot(selected)
            Spacer(Modifier.width(10.dp))
        }
    }
}

/** Replaces a list's header while items are selected: count, select all, delete, cancel. */
@Composable
fun SelectionBar(
    count: Int,
    total: Int,
    onSelectAll: () -> Unit,
    onDelete: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = C3.colors
    Row(
        modifier.fillMaxWidth().c3Card().padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CancelButton(onCancel)
            AnimatedContent(
                targetState = count,
                transitionSpec = {
                    if (targetState > initialState) {
                        (slideInVertically { it } + fadeIn()) togetherWith (slideOutVertically { -it } + fadeOut())
                    } else {
                        (slideInVertically { -it } + fadeIn()) togetherWith (slideOutVertically { it } + fadeOut())
                    }
                },
                label = "selectedCount",
            ) { n ->
                Text("$n SELECTED", style = MaterialTheme.typography.labelLarge, color = c.text)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            if (count < total) C3PillButton("ALL", onSelectAll)
            C3PillButton("DELETE", onDelete, filled = true)
        }
    }
}

@Composable
private fun CancelButton(onClick: () -> Unit) {
    val c = C3.colors
    val haptic = LocalHapticFeedback.current
    val source = remember { MutableInteractionSource() }
    Box(
        Modifier
            .size(36.dp)
            .pressScale(source)
            .clip(CircleShape)
            .border(1.dp, c.border, CircleShape)
            .clickable(interactionSource = source, indication = null) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            },
        contentAlignment = Alignment.Center,
    ) {
        Icon(Icons.Filled.Close, contentDescription = "Cancel selection", tint = c.text, modifier = Modifier.size(18.dp))
    }
}
