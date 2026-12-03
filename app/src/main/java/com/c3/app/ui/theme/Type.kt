package com.c3.app.ui.theme

import android.content.Context
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

class C3Fonts(val display: FontFamily, val body: FontFamily)

/**
 * Fonts are looked up by resource NAME at runtime, so the build never fails when files are absent.
 * Put them in app/src/main/res/font/ (lowercase, underscores). The first display name found wins:
 *   geist_serif.ttf | geist_serif_regular.ttf | geist_mono.ttf | geist.ttf | ntype82.ttf
 *   space_grotesk_regular.ttf, space_grotesk_medium.ttf, space_grotesk_bold.ttf
 * Fallbacks: Monospace (display) and SansSerif (body).
 */
private val DISPLAY_FONT_NAMES = listOf("geist_serif", "geist_serif_regular", "geist_mono", "geist", "ntype82")

@Suppress("DiscouragedApi")
private fun Context.fontRes(name: String): Int = resources.getIdentifier(name, "font", packageName)

private fun buildFonts(ctx: Context): C3Fonts {
    val displayRes = DISPLAY_FONT_NAMES.map { ctx.fontRes(it) }.firstOrNull { it != 0 } ?: 0
    val display = if (displayRes != 0) FontFamily(Font(displayRes, FontWeight.Normal)) else FontFamily.Monospace

    val reg = ctx.fontRes("space_grotesk_regular")
    val med = ctx.fontRes("space_grotesk_medium")
    val bold = ctx.fontRes("space_grotesk_bold")
    val faces = buildList {
        if (reg != 0) add(Font(reg, FontWeight.Normal))
        if (med != 0) add(Font(med, FontWeight.Medium))
        if (bold != 0) add(Font(bold, FontWeight.Bold))
    }
    val body = if (faces.isNotEmpty()) FontFamily(faces) else FontFamily.SansSerif
    return C3Fonts(display, body)
}

@Composable
fun rememberC3Fonts(): C3Fonts {
    val ctx = LocalContext.current
    return remember(ctx) { buildFonts(ctx) }
}

private const val TNUM = "tnum"

fun c3Typography(f: C3Fonts) = Typography(
    displayLarge = TextStyle(fontFamily = f.display, fontSize = 48.sp, letterSpacing = (-0.5).sp, fontFeatureSettings = TNUM),
    displayMedium = TextStyle(fontFamily = f.display, fontSize = 36.sp, letterSpacing = (-0.5).sp, fontFeatureSettings = TNUM),
    headlineMedium = TextStyle(fontFamily = f.display, fontSize = 24.sp, letterSpacing = 0.sp),
    headlineSmall = TextStyle(fontFamily = f.display, fontSize = 20.sp, letterSpacing = 0.sp),
    titleMedium = TextStyle(fontFamily = f.body, fontWeight = FontWeight.Medium, fontSize = 16.sp),
    bodyLarge = TextStyle(fontFamily = f.body, fontSize = 16.sp),
    bodyMedium = TextStyle(fontFamily = f.body, fontSize = 14.sp),
    labelLarge = TextStyle(fontFamily = f.body, fontWeight = FontWeight.Medium, fontSize = 14.sp, fontFeatureSettings = TNUM),
    labelMedium = TextStyle(fontFamily = f.body, fontWeight = FontWeight.Medium, fontSize = 12.sp, letterSpacing = 0.8.sp, fontFeatureSettings = TNUM),
    labelSmall = TextStyle(fontFamily = f.body, fontWeight = FontWeight.Medium, fontSize = 11.sp, letterSpacing = 1.sp),
)
