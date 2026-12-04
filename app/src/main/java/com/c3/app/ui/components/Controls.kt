package com.c3.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.c3.app.ui.theme.C3
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Capsule segmented switcher with a sliding indicator and a red active dot on the selected segment. */
@Composable
fun C3Segmented(options: List<String>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    val c = C3.colors
    val haptic = LocalHapticFeedback.current
    val pos by animateFloatAsState(
        targetValue = selected.toFloat(),
        animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow),
        label = "segmentedIndicator",
    )
    val indicator = c.text
    Row(
        modifier
            .clip(CircleShape)
            .border(1.dp, c.border, CircleShape)
            .drawBehind {
                val w = size.width / options.size
                drawRoundRect(indicator, Offset(pos * w, 0f), Size(w, size.height), CornerRadius(size.height / 2f))
            },
    ) {
        options.forEachIndexed { i, label ->
            val sel = i == selected
            val textColor by animateColorAsState(if (sel) c.canvas else c.muted, tween(180), label = "segmentedText")
            Row(
                Modifier
                    .weight(1f)
                    .clip(CircleShape)
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelect(i)
                    }
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AnimatedVisibility(visible = sel) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(6.dp).background(c.accent, CircleShape))
                        Spacer(Modifier.width(6.dp))
                    }
                }
                Text(label, style = MaterialTheme.typography.labelMedium, color = textColor)
            }
        }
    }
}

/** Pill toggle; the knob glides across and turns Signal Red when on. */
@Composable
fun C3Switch(checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    val c = C3.colors
    val haptic = LocalHapticFeedback.current
    val bias by animateFloatAsState(
        targetValue = if (checked) 1f else -1f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMedium),
        label = "switchKnob",
    )
    val borderColor by animateColorAsState(if (checked) c.accent else c.border, tween(180), label = "switchBorder")
    val knobColor by animateColorAsState(if (checked) c.accent else c.muted, tween(180), label = "switchKnobColor")
    Box(
        Modifier
            .size(width = 52.dp, height = 30.dp)
            .clip(CircleShape)
            .border(1.dp, borderColor, CircleShape)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onCheckedChange(!checked)
            }
            .padding(3.dp),
    ) {
        Box(
            Modifier
                .align(BiasAlignment(bias, 0f))
                .size(22.dp)
                .background(knobColor, CircleShape),
        )
    }
}

/**
 * Circular progress ring with a centred readout. The arc is Signal Red while [active].
 * [animateProgress] smooths the sweep (timer); leave false for the stopwatch, whose ring wraps each minute.
 */
@Composable
fun RingReadout(
    progress: Float,
    active: Boolean,
    primary: String,
    secondary: String?,
    modifier: Modifier = Modifier,
    animateProgress: Boolean = false,
) {
    val c = C3.colors
    val animated by animateFloatAsState(progress, tween(180, easing = LinearEasing), label = "ringProgress")
    val shown = if (animateProgress) animated else progress
    val track = c.border
    val arc by animateColorAsState(if (active) c.accent else c.muted, tween(250), label = "ringColor")
    Box(modifier.aspectRatio(1f), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize().padding(8.dp)) {
            val stroke = 8.dp.toPx()
            val inset = stroke / 2f
            val arcSize = Size(size.width - stroke, size.height - stroke)
            drawArc(track, -90f, 360f, false, Offset(inset, inset), arcSize, style = Stroke(stroke, cap = StrokeCap.Round))
            val sweep = 360f * shown.coerceIn(0f, 1f)
            if (sweep > 0f) {
                drawArc(arc, -90f, sweep, false, Offset(inset, inset), arcSize, style = Stroke(stroke, cap = StrokeCap.Round))
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                primary,
                style = MaterialTheme.typography.displayMedium.copy(fontSize = if (primary.length > 8) 34.sp else 44.sp),
                color = c.text,
                maxLines = 1,
                softWrap = false,
            )
            if (secondary != null) {
                Text(secondary, style = MaterialTheme.typography.labelSmall, color = c.muted)
            }
        }
    }
}

/**
 * Round icon button. A tap steps exactly once (on release); only a deliberate hold (>= 500 ms)
 * auto-repeats. Stepping on release avoids the double-step a slow frame used to cause.
 */
@Composable
fun RepeatIconButton(icon: ImageVector, description: String, onStep: () -> Unit) {
    val c = C3.colors
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val step by rememberUpdatedState(onStep)
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.9f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium),
        label = "repeatScale",
    )
    Box(
        Modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .size(44.dp)
            .clip(CircleShape)
            .border(1.dp, c.border, CircleShape)
            .pointerInput(Unit) {
                detectTapGestures(onPress = {
                    pressed = true
                    var repeating = false
                    val job = scope.launch {
                        delay(500)
                        repeating = true
                        while (true) {
                            step()
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            delay(90)
                        }
                    }
                    val released = tryAwaitRelease()
                    job.cancel()
                    pressed = false
                    if (released && !repeating) {
                        step()
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                })
            },
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = description, tint = c.text, modifier = Modifier.size(22.dp))
    }
}

@Composable
fun StepperColumn(label: String, value: String, onUp: () -> Unit, onDown: () -> Unit) {
    val c = C3.colors
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = c.muted)
        RepeatIconButton(Icons.Filled.KeyboardArrowUp, "Increase $label", onUp)
        Text(value, style = MaterialTheme.typography.displayMedium, color = c.text)
        RepeatIconButton(Icons.Filled.KeyboardArrowDown, "Decrease $label", onDown)
    }
}
