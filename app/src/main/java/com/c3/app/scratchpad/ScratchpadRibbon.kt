package com.c3.app.scratchpad

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.c3.app.ui.components.c3Card
import com.c3.app.ui.theme.C3

/**
 * Persistent top ribbon. Tap a chip to insert its value into the calculator; long-press a chip
 * for actions (insert / schedule block / remove); long-press the ribbon background to open the debug drawer.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ScratchpadRibbon(
    state: ScratchpadState,
    onChipClick: (ScratchpadChip) -> Unit,
    onChipLongPress: (ScratchpadChip) -> Unit,
    onRibbonLongPress: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = C3.colors
    val haptic = LocalHapticFeedback.current
    Column(
        modifier
            .fillMaxWidth()
            .c3Card()
            .combinedClickable(onClick = {}, onLongClick = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onRibbonLongPress()
            })
            .padding(vertical = 10.dp),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("SCRATCHPAD", style = MaterialTheme.typography.labelSmall, color = c.muted)
            Text("%02d".format(state.chips.size), style = MaterialTheme.typography.labelSmall, color = c.muted)
        }
        Spacer(Modifier.height(8.dp))
        if (state.chips.isEmpty()) {
            Text(
                "EMPTY · PIN A RESULT OR LONG-PRESS TO SEED",
                style = MaterialTheme.typography.labelMedium,
                color = c.muted,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
            )
        } else {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(state.chips, key = { it.id }) { chip ->
                    RibbonChip(
                        chip,
                        onClick = { onChipClick(chip) },
                        onLongPress = { onChipLongPress(chip) },
                        modifier = Modifier.animateItem(),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun RibbonChip(chip: ScratchpadChip, onClick: () -> Unit, onLongPress: () -> Unit, modifier: Modifier = Modifier) {
    val c = C3.colors
    val haptic = LocalHapticFeedback.current
    Row(
        modifier
            .clip(CircleShape)
            .background(c.canvas, CircleShape)
            .border(1.dp, c.border, CircleShape)
            .combinedClickable(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                },
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onLongPress()
                },
            )
            .padding(horizontal = 14.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(chip.label, style = MaterialTheme.typography.labelSmall, color = c.muted)
        Text(chip.displayValue(), style = MaterialTheme.typography.labelLarge, color = c.text)
    }
}
