package com.c3.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.c3.app.ui.theme.C3

/** Elevated module card: hairline border, 20dp corners, no shadow. */
@Composable
fun Modifier.c3Card(): Modifier {
    val c = C3.colors
    val shape = RoundedCornerShape(20.dp)
    return this.clip(shape).background(c.card, shape).border(1.dp, c.border, shape)
}

/** Springy "squish" while pressed: the tactile feel used on keys, pills and bars (no ripple). */
@Composable
fun Modifier.pressScale(source: MutableInteractionSource, pressedScale: Float = 0.94f): Modifier {
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium),
        label = "pressScale",
    )
    return this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Fades and slides content up the first time it appears; [index] staggers a list. Set [visible] to false to
 * play the exit (slide left, fade, collapse) before the item is actually removed.
 */
@Composable
fun AppearAnimated(index: Int = 0, modifier: Modifier = Modifier, visible: Boolean = true, content: @Composable () -> Unit) {
    val state = remember { MutableTransitionState(false).apply { targetState = true } }
    LaunchedEffect(visible) { state.targetState = visible }
    val delay = index.coerceAtMost(8) * 40
    AnimatedVisibility(
        visibleState = state,
        modifier = modifier,
        enter = fadeIn(tween(240, delayMillis = delay)) +
            slideInVertically(tween(320, delayMillis = delay, easing = FastOutSlowInEasing)) { it / 8 },
        exit = fadeOut(tween(260, easing = FastOutSlowInEasing)) +
            shrinkVertically(tween(320, easing = FastOutSlowInEasing)) +
            slideOutHorizontally(tween(320, easing = FastOutSlowInEasing)) { -it / 4 },
    ) {
        content()
    }
}

/** Dotted horizontal divider (dash path effect + round caps = dot-matrix look). */
@Composable
fun DotDivider(modifier: Modifier = Modifier, color: Color = C3.colors.border) {
    Canvas(modifier.fillMaxWidth().height(2.dp)) {
        val y = size.height / 2f
        drawLine(
            color = color,
            start = Offset(0f, y),
            end = Offset(size.width, y),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(0.1f, 6.dp.toPx())),
        )
    }
}

/** Capsule outline button with haptic tick and press squish. Filled when [filled]. */
@Composable
fun C3PillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    filled: Boolean = false,
    enabled: Boolean = true,
) {
    val c = C3.colors
    val haptic = LocalHapticFeedback.current
    val source = remember { MutableInteractionSource() }
    val pillAlpha by animateFloatAsState(if (enabled) 1f else 0.3f, tween(280), label = "pillAlpha")
    Box(
        modifier
            .graphicsLayer { alpha = pillAlpha }
            .pressScale(source)
            .clip(CircleShape)
            .background(if (filled) c.text else c.card, CircleShape)
            .border(1.dp, if (filled) c.text else c.border, CircleShape)
            .clickable(interactionSource = source, indication = null, enabled = enabled) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = MaterialTheme.typography.labelLarge, color = if (filled) c.canvas else c.text)
    }
}
