package com.c3.app.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.ui.graphics.lerp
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

/**
 * Card for selectable lists. Selecting changes colour only, never size: the outline eases to Signal Red and the fill
 * takes a faint red tint, so nothing shrinks or shifts while you pick items.
 */
@Composable
fun Modifier.selectableCard(selected: Boolean): Modifier {
    val c = C3.colors
    val ease = FastOutSlowInEasing
    val border by animateColorAsState(if (selected) c.accent else c.border, tween(320, easing = ease), label = "cardBorder")
    val fill by animateColorAsState(
        if (selected) lerp(c.card, c.accent, 0.10f) else c.card,
        tween(320, easing = ease),
        label = "cardFill",
    )
    val width by animateDpAsState(if (selected) 2.dp else 1.dp, tween(320, easing = ease), label = "cardBorderWidth")
    val shape = RoundedCornerShape(20.dp)
    return this
        .clip(shape)
        .background(fill, shape)
        .border(width, border, shape)
}

@Composable
fun SelectionDot(selected: Boolean) {
    val c = C3.colors
    val fill by animateColorAsState(if (selected) c.text else Color.Transparent, tween(200), label = "dotFill")
    val line by animateColorAsState(if (selected) c.text else c.muted, tween(200), label = "dotLine")
    val check by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow),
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

/**
 * The check circle for cards: it fades and scales in over a corner of the card without moving anything else,
 * so the row's layout never jumps while selecting. Place it inside a Box that holds the card.
 */
@Composable
fun SelectionBadge(selecting: Boolean, selected: Boolean, modifier: Modifier = Modifier) {
    AnimatedVisibility(
        visible = selecting,
        modifier = modifier,
        enter = fadeIn(tween(220)) + scaleIn(tween(260, easing = FastOutSlowInEasing), initialScale = 0.6f),
        exit = fadeOut(tween(160)) + scaleOut(tween(200, easing = FastOutSlowInEasing), targetScale = 0.6f),
    ) {
        SelectionDot(selected)
    }
}

/** A check circle that eases in at the start of a row (used by the history list). Use inside a Row. */
@Composable
fun SelectionLeading(selecting: Boolean, selected: Boolean) {
    AnimatedVisibility(
        visible = selecting,
        enter = fadeIn(tween(220)) + expandHorizontally(tween(260, easing = FastOutSlowInEasing)),
        exit = fadeOut(tween(160)) + shrinkHorizontally(tween(240, easing = FastOutSlowInEasing)),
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
        modifier.fillMaxWidth().heightIn(min = 56.dp).c3Card().padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CancelButton(onCancel)
            AnimatedContent(
                targetState = count,
                transitionSpec = {
                    val up = targetState > initialState
                    (slideInVertically(tween(220, easing = FastOutSlowInEasing)) { if (up) it / 2 else -it / 2 } + fadeIn(tween(200))) togetherWith
                        (slideOutVertically(tween(180, easing = FastOutSlowInEasing)) { if (up) -it / 2 else it / 2 } + fadeOut(tween(120))) using
                        SizeTransform(clip = false) { _, _ -> tween(200) }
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
