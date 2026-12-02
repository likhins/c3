package com.c3.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.c3.app.ui.theme.C3

/** Elevated module card: hairline border, 20dp corners, no shadow. */
@Composable
fun Modifier.c3Card(): Modifier {
    val c = C3.colors
    val shape = RoundedCornerShape(20.dp)
    return this.clip(shape).background(c.card, shape).border(1.dp, c.border, shape)
}

/** Dotted horizontal divider (dash path effect + round caps = dot-matrix look). */
@Composable
fun DotDivider(modifier: Modifier = Modifier, color: Color = C3.colors.border) {
    Canvas(modifier.fillMaxWidth().height(2.dp)) {
        val y = size.height / 2f
        drawLine(
            color = color,
            start = Offset(0f, y),
            end = Offset(size.width, y),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(0.1f, 6.dp.toPx())),
        )
    }
}

/** Capsule outline button with haptic tick. Filled when [filled]. */
@Composable
fun C3PillButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, filled: Boolean = false) {
    val c = C3.colors
    val haptic = LocalHapticFeedback.current
    Box(
        modifier
            .clip(CircleShape)
            .background(if (filled) c.text else c.card, CircleShape)
            .border(1.dp, if (filled) c.text else c.border, CircleShape)
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = MaterialTheme.typography.labelLarge, color = if (filled) c.canvas else c.text)
    }
}
