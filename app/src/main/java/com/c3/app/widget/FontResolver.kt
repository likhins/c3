package com.c3.app.widget

import android.content.Context
import android.graphics.Typeface
import androidx.core.content.res.ResourcesCompat

/** Finds the same fonts the app uses (by resource name) as Typefaces, for drawing widget text. */
object FontResolver {
    private val DISPLAY = listOf("geist_serif", "geist_serif_regular", "geist_mono", "geist", "ntype82")

    @Suppress("DiscouragedApi")
    private fun load(ctx: Context, name: String): Typeface? {
        val id = ctx.resources.getIdentifier(name, "font", ctx.packageName)
        if (id == 0) return null
        return runCatching { ResourcesCompat.getFont(ctx, id) }.getOrNull()
    }

    fun display(ctx: Context): Typeface {
        for (n in DISPLAY) load(ctx, n)?.let { return it }
        return Typeface.MONOSPACE
    }

    fun body(ctx: Context, medium: Boolean): Typeface {
        val names = if (medium) listOf("space_grotesk_medium", "space_grotesk_regular") else listOf("space_grotesk_regular")
        for (n in names) load(ctx, n)?.let { return it }
        return Typeface.SANS_SERIF
    }
}
