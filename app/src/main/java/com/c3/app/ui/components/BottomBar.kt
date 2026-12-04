package com.c3.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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

/** One capsule with a white indicator that glides between the three tabs. */
@Composable
fun C3BottomBar(current: String?, onSelect: (Destination) -> Unit) {
    val c = C3.colors
    val items = Destination.entries
    val index = items.indexOfFirst { it.route == current }.coerceAtLeast(0)
    val pos by animateFloatAsState(
        targetValue = index.toFloat(),
        animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMediumLow),
        label = "bottomBarIndicator",
    )
    val indicator = c.text
    Box(
        Modifier
            .fillMaxWidth()
            .background(c.canvas)
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .clip(CircleShape)
                .border(1.dp, c.border, CircleShape)
                .drawBehind {
                    val w = size.width / items.size
                    drawRoundRect(indicator, Offset(pos * w, 0f), Size(w, size.height), CornerRadius(size.height / 2f))
                },
            horizontalArrangement = Arrangement.spacedBy(0.dp),
        ) {
            items.forEachIndexed { i, d ->
                BarItem(d, selected = i == index, onClick = { onSelect(d) })
            }
        }
    }
}

@Composable
private fun RowScope.BarItem(d: Destination, selected: Boolean, onClick: () -> Unit) {
    val c = C3.colors
    val haptic = LocalHapticFeedback.current
    val source = remember { MutableInteractionSource() }
    val fg by animateColorAsState(if (selected) c.canvas else c.muted, tween(200), label = "barItemColor")
    Row(
        Modifier
            .weight(1f)
            .pressScale(source, 0.92f)
            .clip(CircleShape)
            .clickable(interactionSource = source, indication = null) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(d.icon, contentDescription = d.label, tint = fg, modifier = Modifier.size(18.dp))
        Text("  " + d.label, style = MaterialTheme.typography.labelMedium, color = fg)
    }
}
