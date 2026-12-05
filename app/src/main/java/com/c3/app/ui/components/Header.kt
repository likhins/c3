package com.c3.app.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.c3.app.ui.theme.C3

/** The c³ mark: white "c", Signal Red "³". Long-press is the easter-egg trigger. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun C3Logo(onLongPress: () -> Unit, modifier: Modifier = Modifier, fontSizeSp: Int = 36) {
    val c = C3.colors
    val haptic = LocalHapticFeedback.current
    val logo = buildAnnotatedString {
        append("c")
        withStyle(SpanStyle(color = c.accent)) { append("\u00B3") }
    }
    Text(
        logo,
        style = MaterialTheme.typography.displayMedium.copy(fontSize = fontSizeSp.sp),
        color = c.text,
        modifier = modifier.combinedClickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = {},
            onLongClick = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onLongPress()
            },
        ),
    )
}

@Composable
fun C3Header(onLogoLongPress: () -> Unit, modifier: Modifier = Modifier) {
    val c = C3.colors
    Row(
        modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        C3Logo(onLongPress = onLogoLongPress)
        Text("SMART TIME-BLOCK MATH", style = MaterialTheme.typography.labelSmall, color = c.muted)
    }
}
