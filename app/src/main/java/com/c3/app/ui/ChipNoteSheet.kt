package com.c3.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.c3.app.scratchpad.ChipUnit
import com.c3.app.scratchpad.ScratchpadChip
import com.c3.app.ui.components.AppearAnimated
import com.c3.app.ui.components.C3PillButton
import com.c3.app.ui.components.C3TextField
import com.c3.app.ui.components.SlideText
import com.c3.app.ui.components.c3Card
import com.c3.app.ui.theme.C3

/**
 * A pinned chip viewed as a sticky note / flash card: give it a name, read its exact value, remove it.
 * Pinned things live only on the Scratchpad; they never feed back into the calculator.
 * Closing the sheet keeps a changed name. [onSchedule] is null for chips that are not time-based.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChipNoteSheet(
    chip: ScratchpadChip,
    onRename: (String) -> Unit,
    onSchedule: (() -> Unit)?,
    onRemove: () -> Unit,
    onDismiss: () -> Unit,
) {
    val c = C3.colors
    var name by remember(chip.id) { mutableStateOf(chip.fullTitle()) }
    val changed = name.trim().isNotEmpty() && name.trim() != chip.fullTitle()
    val commit = { if (changed) onRename(name) }
    val kind = when (chip.unit) {
        ChipUnit.NUMBER -> "PINNED RESULT"
        ChipUnit.HOURS, ChipUnit.MINUTES -> "PINNED TIME"
        ChipUnit.DATE_DAYS -> "PINNED DAYS"
    }

    ModalBottomSheet(onDismissRequest = { commit(); onDismiss() }, containerColor = c.card) {
        Column(
            Modifier
                .fillMaxWidth()
                .imePadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(kind, style = MaterialTheme.typography.labelSmall, color = c.muted)
            AppearAnimated {
                Column(
                    Modifier.fillMaxWidth().c3Card().padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    C3TextField(name, { name = it }, "NAME THIS NOTE (e.g. Groceries)")
                    SlideText(chip.exactValue(), MaterialTheme.typography.displayMedium, c.text, Modifier.fillMaxWidth())
                }
            }
            if (onSchedule != null) {
                C3PillButton("SCHEDULE BLOCK", onSchedule, Modifier.fillMaxWidth())
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                C3PillButton("REMOVE", onRemove, Modifier.weight(1f))
                C3PillButton(
                    if (changed) "SAVE NAME" else "DONE",
                    { commit(); onDismiss() },
                    Modifier.weight(1f),
                    filled = true,
                )
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}
