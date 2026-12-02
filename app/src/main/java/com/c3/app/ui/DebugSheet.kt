package com.c3.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import com.c3.app.scratchpad.ChipUnit
import com.c3.app.scratchpad.ScratchpadViewModel
import com.c3.app.ui.components.C3PillButton
import com.c3.app.ui.components.DotDivider
import com.c3.app.ui.theme.C3

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DebugSheet(vm: ScratchpadViewModel, count: Int, onDismiss: () -> Unit) {
    val c = C3.colors
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = c.card) {
        Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 20.dp, vertical = 8.dp)) {
            Text("DEBUG · SCRATCHPAD", style = MaterialTheme.typography.headlineSmall, color = c.text)
            Text("Chips: $count", style = MaterialTheme.typography.bodyMedium, color = c.muted, modifier = Modifier.padding(top = 4.dp))
            DotDivider(Modifier.padding(vertical = 12.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                C3PillButton("+ 2.5 h", { vm.addSeed(ChipUnit.HOURS) })
                C3PillButton("+ 45 min", { vm.addSeed(ChipUnit.MINUTES) })
                C3PillButton("+ 50", { vm.addSeed(ChipUnit.NUMBER) })
                C3PillButton("+ 7 d", { vm.addSeed(ChipUnit.DATE_DAYS) })
            }
            FlowRow(
                Modifier.padding(top = 8.dp, bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                C3PillButton("Remove last", { vm.removeLast() })
                C3PillButton("Clear all", { vm.clear() }, filled = true)
            }
        }
    }
}
