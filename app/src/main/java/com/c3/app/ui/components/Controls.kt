package com.c3.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.c3.app.ui.theme.C3
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Capsule segmented switcher; the selected segment is filled with a red active dot. */
@Composable
fun C3Segmented(options: List<String>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    val c = C3.colors
    val haptic = LocalHapticFeedback.current
    Row(modifier.clip(CircleShape).border(1.dp, c.border, CircleShape)) {
        options.forEachIndexed { i, label ->
            val sel = i == selected
            Row(
                Modifier
                    .weight(1f)
                    .clip(CircleShape)
                    .background(if (sel) c.text else Color.Transparent, CircleShape)
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelect(i)
                    }
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (sel) {
                    Box(Modifier.size(6.dp).background(c.accent, CircleShape))
                    Spacer(Modifier.width(6.dp))
                }
                Text(label, style = MaterialTheme.typography.labelMedium, color = if (sel) c.canvas else c.muted)
            }
        }
    }
}

/** Pill toggle; the knob turns Signal Red when on. */
@Composable
fun C3Switch(checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    val c = C3.colors
    val haptic = LocalHapticFeedback.current
    Box(
        Modifier
            .size(width = 52.dp, height = 30.dp)
            .clip(CircleShape)
            .border(1.dp, if (checked) c.accent else c.border, CircleShape)
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onCheckedChange(!checked)
            }
            .padding(3.dp),
    ) {
        Box(
            Modifier
                .align(if (checked) Alignment.CenterEnd else Alignment.CenterStart)
                .size(22.dp)
                .background(if (checked) c.accent else c.muted, CircleShape),
        )
    }
}

/** Circular progress ring with a centred readout. The arc is Signal Red while [active]. */
@Composable
fun RingReadout(progress: Float, active: Boolean, primary: String, secondary: String?, modifier: Modifier = Modifier) {
    val c = C3.colors
    val track = c.border
    val arc = if (active) c.accent else c.muted
    Box(modifier.aspectRatio(1f), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize().padding(8.dp)) {
            val stroke = 8.dp.toPx()
            val inset = stroke / 2f
            val arcSize = Size(size.width - stroke, size.height - stroke)
            drawArc(track, -90f, 360f, false, Offset(inset, inset), arcSize, style = Stroke(stroke, cap = StrokeCap.Round))
            val sweep = 360f * progress.coerceIn(0f, 1f)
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

/** Round icon button that fires once on press and repeats while held. */
@Composable
fun RepeatIconButton(icon: ImageVector, description: String, onStep: () -> Unit) {
    val c = C3.colors
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val step by rememberUpdatedState(onStep)
    Box(
        Modifier
            .size(44.dp)
            .clip(CircleShape)
            .border(1.dp, c.border, CircleShape)
            .pointerInput(Unit) {
                detectTapGestures(onPress = {
                    step()
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    val job = scope.launch {
                        delay(400)
                        while (true) {
                            step()
                            delay(90)
                        }
                    }
                    tryAwaitRelease()
                    job.cancel()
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
