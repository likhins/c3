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
        val dm = ctx.resources.displayMetrics
        val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            this.typeface = typeface
            textSize = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, sizeSp, dm)
            this.color = color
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
}
