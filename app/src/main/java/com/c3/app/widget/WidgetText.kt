package com.c3.app.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.text.TextPaint
import android.text.TextUtils
import android.util.TypedValue
import kotlin.math.ceil

/**
 * Widgets are drawn by the launcher and cannot load app fonts, so text is rendered here into small
 * bitmaps with the app's own typefaces and shown through ImageViews.
 */
object WidgetText {
    private fun paint(ctx: Context, typeface: Typeface, sizeSp: Float, color: Int) = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        this.typeface = typeface
        textSize = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, sizeSp, ctx.resources.displayMetrics)
        this.color = color
    }

    fun render(
        ctx: Context,
        text: String,
        typeface: Typeface,
        sizeSp: Float,
        color: Int,
        letterSpacingEm: Float = 0f,
        maxWidthPx: Int = Int.MAX_VALUE,
        tabularDigits: Boolean = false,
    ): Bitmap {
        val paint = paint(ctx, typeface, sizeSp, color).apply {
            letterSpacing = letterSpacingEm
            if (tabularDigits) fontFeatureSettings = "tnum"
        }
        val shown = TextUtils.ellipsize(text, paint, maxWidthPx.toFloat(), TextUtils.TruncateAt.END).toString()
        val fm = paint.fontMetrics
        val w = ceil(paint.measureText(shown)).toInt().coerceAtLeast(1)
        val h = ceil(fm.descent - fm.ascent).toInt().coerceAtLeast(1)
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        Canvas(bmp).drawText(shown, 0f, -fm.ascent, paint)
        return bmp
    }

    /** Base text plus a smaller, raised second text on the same baseline: the c³ logo (Geist "c" + superscript "3"). */
    fun renderSuperscript(
        ctx: Context,
        base: String,
        baseColor: Int,
        sup: String,
        supColor: Int,
        typeface: Typeface,
        sizeSp: Float,
        supScale: Float,
        raiseEm: Float,
    ): Bitmap {
        val p1 = paint(ctx, typeface, sizeSp, baseColor)
        val p2 = paint(ctx, typeface, sizeSp * supScale, supColor)
        val w1 = p1.measureText(base)
        val w2 = p2.measureText(sup)
        val fm = p1.fontMetrics
        val baseline = -fm.ascent
        val raise = p1.textSize * raiseEm
        val w = ceil(w1 + w2).toInt().coerceAtLeast(1)
        val h = ceil(fm.descent - fm.ascent).toInt().coerceAtLeast(1)
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.drawText(base, 0f, baseline, p1)
        canvas.drawText(sup, w1, baseline - raise, p2)
        return bmp
    }
}
