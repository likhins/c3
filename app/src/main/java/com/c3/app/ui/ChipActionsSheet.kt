package com.c3.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.c3.app.scratchpad.ScratchpadChip
import com.c3.app.ui.components.C3PillButton
import com.c3.app.ui.components.DotDivider
import com.c3.app.ui.theme.C3

/** Long-press menu for a ribbon chip. [onSchedule] is null for chips that are not time-based. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChipActionsSheet(
    chip: ScratchpadChip,
    onInsert: () -> Unit,
    onSchedule: (() -> Unit)?,
    onRemove: () -> Unit,
    onDismiss: () -> Unit,
) {
    val c = C3.colors
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = c.card) {
        Column(
            Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("${chip.label} \u00B7 ${chip.displayValue()}", style = MaterialTheme.typography.headlineSmall, color = c.text)
            DotDivider()
            C3PillButton("INSERT INTO CALC", onInsert, Modifier.fillMaxWidth())
            if (onSchedule != null) {
                C3PillButton("SCHEDULE BLOCK", onSchedule, Modifier.fillMaxWidth(), filled = true)
            }
            C3PillButton("REMOVE", onRemove, Modifier.fillMaxWidth())
            androidx.compose.foundation.layout.Spacer(Modifier.padding(bottom = 8.dp))
        }
    }
}
