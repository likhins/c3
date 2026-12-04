package com.c3.app.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.interaction.MutableInteractionSource
import com.c3.app.ui.components.C3Segmented
import com.c3.app.ui.components.pressScale
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.c3.app.calc.CalcKeys
import com.c3.app.calc.CalcState
import com.c3.app.calc.CalculatorViewModel
import com.c3.app.calc.ExpressionEvaluator
import com.c3.app.calc.TimeMath
import com.c3.app.calc.TimeUnitMode
import com.c3.app.scratchpad.ChipUnit
import com.c3.app.ui.components.C3PillButton
import com.c3.app.ui.components.c3Card
import com.c3.app.ui.theme.C3
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val DATE_FMT: DateTimeFormatter = DateTimeFormatter.ofPattern("EEE, d MMM yyyy")

@Composable
fun CalculatorScreen(vm: CalculatorViewModel, onPin: (Double, ChipUnit) -> Unit) {
    val state by vm.state.collectAsStateWithLifecycle()
    val result = remember(state.expression) { state.result() }
    val pin = remember(state) { state.pinnable() }

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp)) {
        DisplayCard(state, result)
        Spacer(Modifier.height(12.dp))
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            C3Segmented(
                TimeUnitMode.entries.map { it.label },
                state.mode.ordinal,
                { vm.setMode(TimeUnitMode.entries[it]) },
                Modifier.weight(1f),
            )
            TogglePill("DAYS", state.dateMode, vm::toggleDate)
            C3PillButton("PIN", onClick = { pin?.let { onPin(it.first, it.second) } }, filled = pin != null)
        }
        Spacer(Modifier.height(12.dp))
        Keypad(Modifier.weight(1f).fillMaxWidth(), vm::press)
    }
}

@Composable
private fun DisplayCard(state: CalcState, result: ExpressionEvaluator.Result) {
    val c = C3.colors
    val value = result as? ExpressionEvaluator.Result.Value
    val display = value?.let { TimeMath.display(it.value, state.mode) }
    val primary = display?.primary ?: if (state.expression.isEmpty()) "0" else "—"
    val secondary = when {
        display != null -> display.secondary
        result is ExpressionEvaluator.Result.Error && state.expression.isNotEmpty() -> result.message
        else -> null
    }
    val dateLine = if (state.dateMode && value != null) {
        TimeMath.addDays(LocalDate.now(), value.value)?.let { "+${Math.round(value.value)} d → ${it.format(DATE_FMT)}" }
    } else null
    val targetSize = when {
        primary.length <= 8 -> 48f
        primary.length <= 11 -> 40f
        primary.length <= 14 -> 32f
        else -> 24f
    }
    val size by animateFloatAsState(targetSize, tween(160), label = "readoutSize")

    Column(
        Modifier.fillMaxWidth().c3Card().heightIn(min = 156.dp).padding(16.dp),
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.Bottom,
    ) {
        Text(
            state.expression.ifEmpty { " " },
            style = MaterialTheme.typography.headlineSmall,
            color = c.muted,
            textAlign = TextAlign.End,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(8.dp))
        Text(
            primary,
            style = MaterialTheme.typography.displayLarge.copy(fontSize = size.sp),
            color = c.text,
            textAlign = TextAlign.End,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(4.dp))
        Text(secondary ?: " ", style = MaterialTheme.typography.labelMedium, color = c.muted)
        if (dateLine != null) {
            Text(dateLine, style = MaterialTheme.typography.labelMedium, color = c.text)
        }
    }
}

@Composable
private fun ModeToggle(mode: TimeUnitMode, onSelect: (TimeUnitMode) -> Unit, modifier: Modifier = Modifier) {
    val c = C3.colors
    val haptic = LocalHapticFeedback.current
    Row(modifier.clip(CircleShape).border(1.dp, c.border, CircleShape)) {
        TimeUnitMode.entries.forEach { m ->
            val selected = m == mode
            Row(
                Modifier
                    .weight(1f)
                    .clip(CircleShape)
                    .background(if (selected) c.text else Color.Transparent, CircleShape)
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelect(m)
                    }
                    .padding(vertical = 10.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (selected) {
                    Box(Modifier.size(6.dp).background(c.accent, CircleShape))
                    Spacer(Modifier.width(6.dp))
                }
                Text(m.label, style = MaterialTheme.typography.labelMedium, color = if (selected) c.canvas else c.muted)
            }
        }
    }
}

@Composable
private fun TogglePill(label: String, active: Boolean, onClick: () -> Unit) {
    val c = C3.colors
    val haptic = LocalHapticFeedback.current
    Row(
        Modifier
            .clip(CircleShape)
            .border(1.dp, if (active) c.text else c.border, CircleShape)
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (active) {
            Box(Modifier.size(6.dp).background(c.accent, CircleShape))
            Spacer(Modifier.width(6.dp))
        }
        Text(label, style = MaterialTheme.typography.labelMedium, color = if (active) c.text else c.muted)
    }
}

private enum class KeyStyle { DIGIT, OP, FN, EQUALS }
private data class KeyDef(val label: String, val key: String, val style: KeyStyle)

private val DIV_S = CalcKeys.DIV.toString()
private val MUL_S = CalcKeys.MUL.toString()
private val MINUS_S = CalcKeys.MINUS.toString()
private val PLUS_S = CalcKeys.PLUS.toString()

private val KEY_ROWS = listOf(
    listOf(KeyDef("C", "C", KeyStyle.FN), KeyDef("( )", "()", KeyStyle.OP), KeyDef("%", "%", KeyStyle.OP), KeyDef(DIV_S, DIV_S, KeyStyle.OP)),
    listOf(KeyDef("7", "7", KeyStyle.DIGIT), KeyDef("8", "8", KeyStyle.DIGIT), KeyDef("9", "9", KeyStyle.DIGIT), KeyDef(MUL_S, MUL_S, KeyStyle.OP)),
    listOf(KeyDef("4", "4", KeyStyle.DIGIT), KeyDef("5", "5", KeyStyle.DIGIT), KeyDef("6", "6", KeyStyle.DIGIT), KeyDef(MINUS_S, MINUS_S, KeyStyle.OP)),
    listOf(KeyDef("1", "1", KeyStyle.DIGIT), KeyDef("2", "2", KeyStyle.DIGIT), KeyDef("3", "3", KeyStyle.DIGIT), KeyDef(PLUS_S, PLUS_S, KeyStyle.OP)),
    listOf(KeyDef("", "BACK", KeyStyle.FN), KeyDef("0", "0", KeyStyle.DIGIT), KeyDef(".", ".", KeyStyle.DIGIT), KeyDef("=", "=", KeyStyle.EQUALS)),
)

@Composable
private fun Keypad(modifier: Modifier, onKey: (String) -> Unit) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        KEY_ROWS.forEach { row ->
            Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { k -> KeyButton(k, onKey) }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun RowScope.KeyButton(k: KeyDef, onKey: (String) -> Unit) {
    val c = C3.colors
    val haptic = LocalHapticFeedback.current
    val bg: Color
    val fg: Color
    val line: Color
    when (k.style) {
        KeyStyle.DIGIT -> { bg = c.card; fg = c.text; line = c.border }
        KeyStyle.OP -> { bg = c.canvas; fg = c.text; line = c.border }
        KeyStyle.FN -> { bg = c.canvas; fg = c.muted; line = c.border }
        KeyStyle.EQUALS -> { bg = c.accent; fg = Color.White; line = c.accent }
    }
    val onLong: (() -> Unit)? = if (k.key == "BACK") {
        {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onKey("C")
        }
    } else null

    val source = remember { MutableInteractionSource() }
    Box(
        Modifier
            .weight(1f)
            .fillMaxHeight()
            .pressScale(source)
            .clip(CircleShape)
            .background(bg, CircleShape)
            .border(1.dp, line, CircleShape)
            .combinedClickable(
                interactionSource = source,
                indication = null,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onKey(k.key)
                },
                onLongClick = onLong,
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (k.key == "BACK") {
            Icon(Icons.AutoMirrored.Outlined.Backspace, contentDescription = "Backspace", tint = fg, modifier = Modifier.size(22.dp))
        } else {
            Text(
                k.label,
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 22.sp, fontFeatureSettings = "tnum"),
                color = fg,
            )
        }
    }
}
