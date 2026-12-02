package com.c3.app.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.c3.app.ui.theme.C3

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun C3Header(onLogoLongPress: () -> Unit, modifier: Modifier = Modifier) {
    val c = C3.colors
    Row(
        modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            "c³",
            style = MaterialTheme.typography.displayMedium,
            color = c.text,
            modifier = Modifier.combinedClickable(onClick = {}, onLongClick = onLogoLongPress),
        )
        Text("SMART TIME-BLOCK MATH", style = MaterialTheme.typography.labelSmall, color = c.muted)
    }
}
