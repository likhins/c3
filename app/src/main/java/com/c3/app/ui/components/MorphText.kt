package com.c3.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.c3.app.calc.MorphMatcher

private const val BASE_SP = 48f

private class GlyphState(
    val ch: Char,
    var fromX: Float, var toX: Float,
    var fromA: Float, var toA: Float,
    var fromS: Float, var toS: Float,
)

private class MorphHolder {
    var initialized = false
    var text = ""
    var current: List<GlyphState> = emptyList()
    val ghosts = ArrayList<GlyphState>()
    val layouts = HashMap<Char, TextLayoutResult>()
    var layoutStyle: TextStyle? = null
}

/**
 * Right-aligned text whose glyphs morph from the old value to the new one, Manim-style: glyphs that exist in
 * both strings glide (and scale) to their new places while the others fade out or in.
 */
@Composable
fun MorphText(
    text: String,
    sizeSp: Float,
    maxSizeSp: Float,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
) {
    val measurer: TextMeasurer = rememberTextMeasurer()
    val holder = remember { MorphHolder() }
    val progress = remember { Animatable(1f) }
    var widthPx by remember { mutableIntStateOf(0) }
    var version by remember { mutableIntStateOf(0) }
    val baseStyle = remember(style) { style.copy(fontSize = BASE_SP.sp) }
    val height = with(LocalDensity.current) { (maxSizeSp * 1.35f).sp.toDp() }

    LaunchedEffect(text, sizeSp, widthPx, baseStyle) {
        if (widthPx <= 0) return@LaunchedEffect

        if (holder.layoutStyle != baseStyle) {
            holder.layouts.clear()
            holder.layoutStyle = baseStyle
        }
        for (ch in text) {
            if (ch !in holder.layouts) holder.layouts[ch] = measurer.measure(ch.toString(), baseStyle)
        }
        val scale = sizeSp / BASE_SP
        val widths = FloatArray(text.length) { holder.layouts.getValue(text[it]).size.width * scale }
        var x = widthPx - widths.sum()
        val xs = FloatArray(text.length) { i -> val cur = x; x += widths[i]; cur }

        if (!holder.initialized) {
            holder.initialized = true
            holder.text = text
            holder.current = text.mapIndexed { i, ch -> GlyphState(ch, xs[i], xs[i], 1f, 1f, scale, scale) }
            progress.snapTo(1f)
            version++
            return@LaunchedEffect
        }

        // Freeze whatever is on screen right now, so an interrupted morph continues smoothly.
        val t = progress.value
        fun freeze(g: GlyphState) {
            g.fromX = lerp(g.fromX, g.toX, t)
            g.fromA = lerp(g.fromA, g.toA, t)
            g.fromS = lerp(g.fromS, g.toS, t)
        }
        holder.current.forEach(::freeze)
        holder.ghosts.forEach(::freeze)
        holder.ghosts.removeAll { it.fromA <= 0.02f }

        val match = MorphMatcher.match(holder.text, text)
        val used = BooleanArray(holder.current.size)
        val next = text.mapIndexed { i, ch ->
            val oi = match[i]
            if (oi >= 0) {
                used[oi] = true
                holder.current[oi].also { g -> g.toX = xs[i]; g.toA = 1f; g.toS = scale }
            } else {
                GlyphState(ch, xs[i], xs[i], 0f, 1f, scale * 0.6f, scale)
            }
        }
        holder.current.forEachIndexed { i, g ->
            if (!used[i]) {
                g.toX = g.fromX
                g.toA = 0f
                g.toS = g.fromS * 0.6f
                holder.ghosts.add(g)
            }
        }
        holder.current = next
        holder.text = text

        progress.snapTo(0f)
        version++
        progress.animateTo(1f, tween(380, easing = FastOutSlowInEasing))
        holder.ghosts.clear()
        holder.current.forEach { g -> g.fromX = g.toX; g.fromA = g.toA; g.fromS = g.toS }
    }

    Canvas(
        modifier
            .fillMaxWidth()
            .height(height)
            .onSizeChanged { widthPx = it.width }
            .semantics { contentDescription = text },
    ) {
        @Suppress("UNUSED_VARIABLE") val redrawOnChange = version
        val t = progress.value

        fun drawGlyph(g: GlyphState) {
            val layout = holder.layouts[g.ch] ?: return
            val a = lerp(g.fromA, g.toA, t)
            if (a <= 0.01f) return
            val s = lerp(g.fromS, g.toS, t)
            val gx = lerp(g.fromX, g.toX, t)
            val gy = (size.height - layout.size.height * s) / 2f
            withTransform({
                translate(gx, gy)
                scale(s, s, Offset.Zero)
            }) {
                drawText(layout, color = color, alpha = a)
            }
        }
        holder.ghosts.forEach(::drawGlyph)
        holder.current.forEach(::drawGlyph)
    }
}
