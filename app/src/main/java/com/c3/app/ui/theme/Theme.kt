package com.c3.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember

@Composable
fun C3Theme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val c = if (dark) DarkC3 else LightC3
    val fonts = rememberC3Fonts()
    val scheme = if (dark) {
        darkColorScheme(
            background = c.canvas, surface = c.card, onBackground = c.text, onSurface = c.text,
            primary = c.text, onPrimary = c.canvas, outline = c.border, surfaceVariant = c.card,
            onSurfaceVariant = c.muted,
        )
    } else {
        lightColorScheme(
            background = c.canvas, surface = c.card, onBackground = c.text, onSurface = c.text,
            primary = c.text, onPrimary = c.canvas, outline = c.border, surfaceVariant = c.card,
            onSurfaceVariant = c.muted,
        )
    }
    CompositionLocalProvider(LocalC3 provides c) {
        MaterialTheme(colorScheme = scheme, typography = remember(fonts) { c3Typography(fonts) }, content = content)
    }
}
