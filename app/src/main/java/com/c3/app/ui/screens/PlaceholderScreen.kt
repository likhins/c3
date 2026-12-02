package com.c3.app.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.c3.app.ui.components.DotDivider
import com.c3.app.ui.components.c3Card
import com.c3.app.ui.theme.C3

@Composable
fun PlaceholderScreen(title: String, phase: String, hint: String) {
    val c = C3.colors
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text(title, style = MaterialTheme.typography.headlineMedium, color = c.text)
        Spacer(Modifier.height(12.dp))
        DotDivider()
        Spacer(Modifier.height(16.dp))
        Column(Modifier.fillMaxWidth().c3Card().padding(20.dp)) {
            Text("0", style = MaterialTheme.typography.displayLarge, color = c.text)
            Spacer(Modifier.height(8.dp))
            Text(phase, style = MaterialTheme.typography.labelSmall, color = c.muted)
            Spacer(Modifier.height(4.dp))
            Text(hint, style = MaterialTheme.typography.bodyMedium, color = c.muted)
        }
    }
}
