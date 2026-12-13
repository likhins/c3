package com.c3.app.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.c3.app.ui.theme.C3
import com.c3.app.ui.theme.LogoMetrics

/**
 * The c³ mark: white Geist Serif "c" with a Signal Red Geist Serif "3" set as a raised superscript
 * (same geometry as the app icon). Long-press is the easter-egg trigger.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun C3Logo(onLongPress: () -> Unit, modifier: Modifier = Modifier, fontSizeSp: Int = 36) {
    val c = C3.colors
    val haptic = LocalHapticFeedback.current
    val raise = with(LocalDensity.current) { (fontSizeSp * LogoMetrics.SUP_RAISE).sp.toDp() }
    val base = MaterialTheme.typography.displayMedium.copy(fontSize = fontSizeSp.sp)
    Row(
        modifier.combinedClickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = {},
            onLongClick = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onLongPress()
            },
        ),
    ) {
        Text("c", style = base, color = c.text, modifier = Modifier.alignByBaseline())
        Text(
            "3",
            style = base.copy(fontSize = (fontSizeSp * LogoMetrics.SUP_SCALE).sp),
            color = c.accent,
            modifier = Modifier.alignByBaseline().offset(y = -raise),
        )
    }
}

@Composable
fun C3Header(onLogoLongPress: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        C3Logo(onLongPress = onLogoLongPress)
    }
}
