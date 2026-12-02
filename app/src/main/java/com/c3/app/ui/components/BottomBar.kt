package com.c3.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.c3.app.ui.Destination
import com.c3.app.ui.theme.C3

@Composable
fun C3BottomBar(current: String?, onSelect: (Destination) -> Unit) {
    val c = C3.colors
    Row(
        Modifier
            .fillMaxWidth()
            .background(c.canvas)
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Destination.entries.forEach { d ->
            BarItem(d, selected = current == d.route, onClick = { onSelect(d) })
        }
    }
}

@Composable
private fun RowScope.BarItem(d: Destination, selected: Boolean, onClick: () -> Unit) {
    val c = C3.colors
    val haptic = LocalHapticFeedback.current
    val fg = if (selected) c.canvas else c.muted
    Row(
        Modifier
            .weight(1f)
            .clip(CircleShape)
            .background(if (selected) c.text else c.canvas, CircleShape)
            .border(1.dp, if (selected) c.text else c.border, CircleShape)
            .clickable {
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
