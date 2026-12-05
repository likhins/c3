package com.c3.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.c3.app.ui.Destination
import com.c3.app.ui.theme.C3

/** Landscape navigation: a vertical capsule on the left with a sliding indicator. */
@Composable
fun C3NavRail(current: String?, onSelect: (Destination) -> Unit) {
    val c = C3.colors
    val items = Destination.entries
    val index = items.indexOfFirst { it.route == current }.coerceAtLeast(0)
    val pos by animateFloatAsState(
        targetValue = index.toFloat(),
        animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMediumLow),
        label = "railIndicator",
    )
    val indicator = c.text
    Box(
        Modifier
            .fillMaxHeight()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            Modifier
                .clip(CircleShape)
                .border(1.dp, c.border, CircleShape)
                .drawBehind {
                    val h = size.height / items.size
                    drawRoundRect(indicator, Offset(0f, pos * h), Size(size.width, h), CornerRadius(size.width / 2f))
                },
        ) {
            items.forEachIndexed { i, d -> RailItem(d, selected = i == index) { onSelect(d) } }
        }
    }
}

@Composable
private fun RailItem(d: Destination, selected: Boolean, onClick: () -> Unit) {
    val c = C3.colors
    val haptic = LocalHapticFeedback.current
    val source = remember { MutableInteractionSource() }
    val tint by animateColorAsState(if (selected) c.canvas else c.muted, tween(200), label = "railTint")
    Box(
        Modifier
            .size(52.dp)
            .pressScale(source, 0.9f)
            .clip(CircleShape)
            .clickable(interactionSource = source, indication = null) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            },
        contentAlignment = Alignment.Center,
    ) {
        Icon(d.icon, contentDescription = d.label, tint = tint, modifier = Modifier.size(22.dp))
    }
}
