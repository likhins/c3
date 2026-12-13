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

    /** Two colours on one baseline, e.g. the white "c" and red "\u00B3" of the logo. */
    fun renderTwoTone(
        ctx: Context,
        first: String,
        firstColor: Int,
        second: String,
        secondColor: Int,
        typeface: Typeface,
        sizeSp: Float,
    ): Bitmap {
        val p1 = paint(ctx, typeface, sizeSp, firstColor)
        val p2 = paint(ctx, typeface, sizeSp, secondColor)
        val w1 = p1.measureText(first)
        val w2 = p2.measureText(second)
        val fm = p1.fontMetrics
        val w = ceil(w1 + w2).toInt().coerceAtLeast(1)
        val h = ceil(fm.descent - fm.ascent).toInt().coerceAtLeast(1)
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.drawText(first, 0f, -fm.ascent, p1)
        canvas.drawText(second, w1, -fm.ascent, p2)
        return bmp
    }
}
