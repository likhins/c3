package com.c3.app.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

data class C3Colors(
    val canvas: Color,
    val card: Color,
    val border: Color,
    val text: Color,
    val muted: Color,
    val accent: Color,
    val isDark: Boolean,
    /** Green for "good / fastest" (readable on both themes). */
    val positive: Color = Color(0xFF34D07A),
)

val SignalRed = Color(0xFFD71921)
val MutedGrey = Color(0xFF8E8E93)
val MutedGreyLight = Color(0xFF636366) // AA contrast on #FFFFFF / #F4F4F4

val DarkC3 = C3Colors(
    canvas = Color(0xFF000000), card = Color(0xFF111111), border = Color(0xFF2A2A2A),
    text = Color(0xFFFFFFFF), muted = MutedGrey, accent = SignalRed, isDark = true,
)
val LightC3 = C3Colors(
    canvas = Color(0xFFF4F4F4), card = Color(0xFFFFFFFF), border = Color(0xFFDCDCDC),
    text = Color(0xFF000000), muted = MutedGreyLight, accent = SignalRed, isDark = false,
    positive = Color(0xFF1E9E57),
)

val LocalC3 = staticCompositionLocalOf { DarkC3 }

object C3 {
    val colors: C3Colors @Composable get() = LocalC3.current
}
