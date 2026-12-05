package com.c3.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.math.min

/** Soft fade ("shadow") on the left/right edge, sized in px and read at draw time so it can follow scroll state. */
fun Modifier.fadingEdges(startPx: () -> Float, endPx: () -> Float): Modifier = this
    .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
    .drawWithContent {
        drawContent()
        val s = startPx()
        val e = endPx()
        if (s > 0f) {
            drawRect(
                brush = Brush.horizontalGradient(0f to Color.Transparent, 1f to Color.Black, startX = 0f, endX = s),
                blendMode = BlendMode.DstIn,
            )
        }
        if (e > 0f) {
            drawRect(
                brush = Brush.horizontalGradient(0f to Color.Black, 1f to Color.Transparent, startX = size.width - e, endX = size.width),
                blendMode = BlendMode.DstIn,
            )
        }
    }

/**
 * Single-line text that never truncates: if it is wider than its slot it can be dragged sideways, with fading
 * edges, and glides to the end and back once to hint that it slides.
 */
@Composable
fun SlideText(text: String, style: TextStyle, color: Color, modifier: Modifier = Modifier) {
    val scroll = rememberScrollState()
    val fade = with(LocalDensity.current) { 28.dp.toPx() }
    LaunchedEffect(text, scroll.maxValue) {
        if (scroll.maxValue > 0) {
            val duration = (scroll.maxValue * 6).coerceIn(700, 3000)
            delay(800)
            scroll.animateScrollTo(scroll.maxValue, tween(duration, easing = FastOutSlowInEasing))
            delay(600)
            scroll.animateScrollTo(0, tween(duration, easing = FastOutSlowInEasing))
        }
    }
    Text(
        text,
        style = style,
        color = color,
        maxLines = 1,
        softWrap = false,
        modifier = modifier
            .fadingEdges(
                { min(scroll.value.toFloat(), fade) },
                { min((scroll.maxValue - scroll.value).toFloat(), fade) },
            )
            .horizontalScroll(scroll),
    )
}
