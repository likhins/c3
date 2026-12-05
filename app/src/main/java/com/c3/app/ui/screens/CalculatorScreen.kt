package com.c3.app.ui.screens

import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.c3.app.calc.CalcKeys
import com.c3.app.calc.CalcState
import com.c3.app.calc.CalculatorViewModel
import com.c3.app.calc.CharTracker
import com.c3.app.calc.ExpressionEvaluator
import com.c3.app.calc.HistoryItem
import com.c3.app.calc.TimeMath
import com.c3.app.calc.TimeUnitMode
import com.c3.app.scratchpad.ChipUnit
import com.c3.app.ui.components.AppearAnimated
import com.c3.app.ui.components.C3PillButton
import com.c3.app.ui.components.C3Segmented
import com.c3.app.ui.components.DotDivider
import com.c3.app.ui.components.c3Card
import com.c3.app.ui.components.fadingEdges
import com.c3.app.ui.components.pressScale
import com.c3.app.ui.theme.C3
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val DATE_FMT: DateTimeFormatter = DateTimeFormatter.ofPattern("EEE, d MMM yyyy")

@Composable
fun CalculatorScreen(vm: CalculatorViewModel, onPin: (Double, ChipUnit) -> Unit, onToggleOrientation: () -> Unit) {
    val state by vm.state.collectAsStateWithLifecycle()
    val history by vm.history.collectAsStateWithLifecycle()
    val result = remember(state.expression, state.degrees) { state.result() }
    val pin = remember(state) { state.pinnable() }
    val landscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    var showHistory by rememberSaveable { mutableStateOf(false) }
    BackHandler(enabled = showHistory) { showHistory = false }

    // History lives to the left: opening pans the view left-to-right, closing pans it back (horizontal, not vertical).
    AnimatedContent(
        targetState = showHistory,
        modifier = Modifier.fillMaxSize(),
        transitionSpec = {
            val spec = tween<IntOffset>(320, easing = FastOutSlowInEasing)
            if (targetState) {
                (slideInHorizontally(spec) { -it } + fadeIn(tween(220))) togetherWith
                    (slideOutHorizontally(spec) { it } + fadeOut(tween(160)))
            } else {
                (slideInHorizontally(spec) { it } + fadeIn(tween(220))) togetherWith
                    (slideOutHorizontally(spec) { -it } + fadeOut(tween(160)))
            }
        },
        label = "calcHistory",
    ) { inHistory ->
        when {
            inHistory -> HistoryPanel(
                items = history,
                onClose = { showHistory = false },
                onClear = vm::clearHistory,
                onPick = { vm.useHistory(it); showHistory = false },
            )
            landscape -> LandscapeBody(state, result, pin, vm, onPin, { showHistory = true }, onToggleOrientation)
            else -> PortraitBody(state, result, pin, vm, onPin, { showHistory = true }, onToggleOrientation)
        }
    }
}

// ------------------------------------------------------------------ layouts

@Composable
private fun PortraitBody(
    state: CalcState,
    result: ExpressionEvaluator.Result,
    pin: Pair<Double, ChipUnit>?,
    vm: CalculatorViewModel,
    onPin: (Double, ChipUnit) -> Unit,
    onHistory: () -> Unit,
    onToggleOrientation: () -> Unit,
) {
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp)) {
        DisplayCard(state, result, landscape = false, onHistory, onToggleOrientation)
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            ModeSwitch(state, vm, Modifier.weight(1f))
            TogglePill("DAYS", state.dateMode, vm::toggleDate)
            C3PillButton("PIN", onClick = { pin?.let { onPin(it.first, it.second) } }, filled = pin != null)
        }
        Spacer(Modifier.height(12.dp))
        KeyGrid(STANDARD_ROWS, vm::press, Modifier.weight(1f).fillMaxWidth())
    }
}

/** Landscape = scientific mode: [display + controls] | [scientific keys] | [standard keys]. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LandscapeBody(
    state: CalcState,
    result: ExpressionEvaluator.Result,
    pin: Pair<Double, ChipUnit>?,
    vm: CalculatorViewModel,
    onPin: (Double, ChipUnit) -> Unit,
    onHistory: () -> Unit,
    onToggleOrientation: () -> Unit,
) {
    Row(
        Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            DisplayCard(state, result, landscape = true, onHistory, onToggleOrientation, Modifier.weight(1f))
            FlowRow(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ModeSwitch(state, vm, Modifier.width(150.dp))
                TogglePill("DAYS", state.dateMode, vm::toggleDate)
                C3PillButton("PIN", onClick = { pin?.let { onPin(it.first, it.second) } }, filled = pin != null)
            }
        }
        KeyGrid(sciRows(state.degrees), vm::press, Modifier.weight(1.25f).fillMaxHeight())
        KeyGrid(STANDARD_ROWS, vm::press, Modifier.weight(1f).fillMaxHeight())
    }
}

@Composable
private fun ModeSwitch(state: CalcState, vm: CalculatorViewModel, modifier: Modifier) {
    C3Segmented(
        TimeUnitMode.entries.map { it.label },
        state.mode.ordinal,
        { vm.setMode(TimeUnitMode.entries[it]) },
        modifier,
    )
}

// ------------------------------------------------------------------ display

@Composable
private fun DisplayCard(
    state: CalcState,
    result: ExpressionEvaluator.Result,
    landscape: Boolean,
    onHistory: () -> Unit,
    onToggleOrientation: () -> Unit,
    modifier: Modifier = Modifier,
) {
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
    } * (if (landscape) 0.8f else 1f)
    val size by animateFloatAsState(targetSize, tween(160), label = "readoutSize")

    Box(modifier.fillMaxWidth().c3Card().heightIn(min = if (landscape) 110.dp else 190.dp)) {
        Row(
            Modifier.align(Alignment.TopStart).fillMaxWidth().padding(10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SmallIconButton(Icons.Outlined.History, "History", onHistory)
            MiniPill(if (landscape) "PORTRAIT" else "SCI", onToggleOrientation)
        }
        Column(
            Modifier.align(Alignment.BottomEnd).fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 52.dp, bottom = 14.dp),
            horizontalAlignment = Alignment.End,
        ) {
            AnimatedExpression(state.expression)
            Spacer(Modifier.height(4.dp))
            // The result glides in with a left-slide as it changes.
            AnimatedContent(
                targetState = primary,
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.CenterEnd,
                transitionSpec = {
                    (slideInHorizontally(tween<IntOffset>(200, easing = FastOutSlowInEasing)) { it / 3 } + fadeIn(tween(160))) togetherWith
                        (slideOutHorizontally(tween<IntOffset>(160, easing = FastOutSlowInEasing)) { -it / 3 } + fadeOut(tween(120)))
                },
                label = "result",
            ) { text ->
                Text(
                    text,
                    style = MaterialTheme.typography.displayLarge.copy(fontSize = size.sp),
                    color = c.text,
                    textAlign = TextAlign.End,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(secondary ?: " ", style = MaterialTheme.typography.labelMedium, color = c.muted)
            if (dateLine != null) {
                Text(dateLine, style = MaterialTheme.typography.labelMedium, color = c.text)
            }
        }
    }
}

/**
 * The typed expression. Every character has a stable identity: a new character glides in from the right while
 * the existing ones slide left to make room (right-anchored, like the One UI calculator).
 */
@Composable
private fun AnimatedExpression(expression: String, modifier: Modifier = Modifier) {
    val c = C3.colors
    val tracker = remember { CharTracker(expression) }
    val chars = remember(expression) { tracker.diff(expression) }
    val targetSize = when {
        expression.length <= 12 -> 30f
        expression.length <= 20 -> 24f
        else -> 20f
    }
    val fontSize by animateFloatAsState(targetSize, tween(180), label = "exprSize")
    val listState = rememberLazyListState()
    LaunchedEffect(expression) { listState.animateScrollToItem(0) }
    val minHeight = with(LocalDensity.current) { (30f * 1.45f).sp.toDp() }
    val fade = with(LocalDensity.current) { 28.dp.toPx() }

    LazyRow(
        state = listState,
        reverseLayout = true,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = minHeight)
            .fadingEdges(
                { if (listState.canScrollForward) fade else 0f },
                { if (listState.canScrollBackward) fade else 0f },
            ),
    ) {
        items(chars.asReversed(), key = { it.id }) { item ->
            AnimatedChar(
                ch = item.ch,
                animate = item.id >= tracker.baseId,
                fontSize = fontSize,
                color = c.text,
                modifier = Modifier.animateItem(),
            )
        }
    }
}

@Composable
private fun AnimatedChar(ch: Char, animate: Boolean, fontSize: Float, color: Color, modifier: Modifier = Modifier) {
    val progress = remember { Animatable(if (animate) 0f else 1f) }
    LaunchedEffect(Unit) {
        if (animate) progress.animateTo(1f, spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMedium))
    }
    Text(
        ch.toString(),
        style = MaterialTheme.typography.headlineSmall.copy(fontSize = fontSize.sp),
        color = color,
        maxLines = 1,
        softWrap = false,
        modifier = modifier.graphicsLayer {
            alpha = progress.value.coerceIn(0f, 1f)
            translationX = (1f - progress.value) * size.width * 1.4f
        },
    )
}

// ------------------------------------------------------------------ history

@Composable
private fun HistoryPanel(items: List<HistoryItem>, onClose: () -> Unit, onClear: () -> Unit, onPick: (HistoryItem) -> Unit) {
    val c = C3.colors
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                SmallIconButton(Icons.AutoMirrored.Filled.ArrowBack, "Back to calculator", onClose)
                Text("HISTORY", style = MaterialTheme.typography.headlineSmall, color = c.text)
            }
            if (items.isNotEmpty()) MiniPill("CLEAR", onClear)
        }
        Spacer(Modifier.height(12.dp))
        DotDivider()
        Spacer(Modifier.height(12.dp))
        if (items.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("NO HISTORY YET", style = MaterialTheme.typography.labelMedium, color = c.muted)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                itemsIndexed(items, key = { _, it -> it.time.toString() + it.expression }) { index, item ->
                    AppearAnimated(index) { HistoryRow(item) { onPick(item) } }
                }
            }
        }
    }
}

@Composable
private fun HistoryRow(item: HistoryItem, onClick: () -> Unit) {
    val c = C3.colors
    val haptic = LocalHapticFeedback.current
    val source = remember { MutableInteractionSource() }
    Column(
        Modifier
            .fillMaxWidth()
            .pressScale(source, 0.97f)
            .c3Card()
            .clickable(interactionSource = source, indication = null) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .padding(14.dp),
        horizontalAlignment = Alignment.End,
    ) {
        Text(
            item.expression,
            style = MaterialTheme.typography.labelLarge,
            color = c.muted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.End,
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            "= " + item.result,
            style = MaterialTheme.typography.headlineSmall,
            color = c.text,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.End,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

// ------------------------------------------------------------------ small controls

@Composable
private fun SmallIconButton(icon: ImageVector, description: String, onClick: () -> Unit) {
    val c = C3.colors
    val haptic = LocalHapticFeedback.current
    val source = remember { MutableInteractionSource() }
    Box(
        Modifier
            .size(36.dp)
            .pressScale(source)
            .clip(CircleShape)
            .border(1.dp, c.border, CircleShape)
            .clickable(interactionSource = source, indication = null) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            },
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = description, tint = c.text, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun MiniPill(text: String, onClick: () -> Unit) {
    val c = C3.colors
    val haptic = LocalHapticFeedback.current
    val source = remember { MutableInteractionSource() }
    Box(
        Modifier
            .pressScale(source)
            .clip(CircleShape)
            .border(1.dp, c.border, CircleShape)
            .clickable(interactionSource = source, indication = null) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = MaterialTheme.typography.labelSmall, color = c.text)
    }
}

@Composable
private fun TogglePill(label: String, active: Boolean, onClick: () -> Unit) {
    val c = C3.colors
    val haptic = LocalHapticFeedback.current
    val source = remember { MutableInteractionSource() }
    Row(
        Modifier
            .pressScale(source)
            .clip(CircleShape)
            .border(1.dp, if (active) c.text else c.border, CircleShape)
            .clickable(interactionSource = source, indication = null) {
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

// ------------------------------------------------------------------ keypads

private enum class KeyStyle { DIGIT, OP, FN, EQUALS, SCI }
private data class KeyDef(val label: String, val key: String, val style: KeyStyle)

private val DIV_S = CalcKeys.DIV.toString()
private val MUL_S = CalcKeys.MUL.toString()
private val MINUS_S = CalcKeys.MINUS.toString()
private val PLUS_S = CalcKeys.PLUS.toString()
private val PI_S = CalcKeys.PI.toString()

private val STANDARD_ROWS = listOf(
    listOf(KeyDef("C", "C", KeyStyle.FN), KeyDef("( )", "()", KeyStyle.OP), KeyDef("%", "%", KeyStyle.OP), KeyDef(DIV_S, DIV_S, KeyStyle.OP)),
    listOf(KeyDef("7", "7", KeyStyle.DIGIT), KeyDef("8", "8", KeyStyle.DIGIT), KeyDef("9", "9", KeyStyle.DIGIT), KeyDef(MUL_S, MUL_S, KeyStyle.OP)),
    listOf(KeyDef("4", "4", KeyStyle.DIGIT), KeyDef("5", "5", KeyStyle.DIGIT), KeyDef("6", "6", KeyStyle.DIGIT), KeyDef(MINUS_S, MINUS_S, KeyStyle.OP)),
    listOf(KeyDef("1", "1", KeyStyle.DIGIT), KeyDef("2", "2", KeyStyle.DIGIT), KeyDef("3", "3", KeyStyle.DIGIT), KeyDef(PLUS_S, PLUS_S, KeyStyle.OP)),
    listOf(KeyDef("", "BACK", KeyStyle.FN), KeyDef("0", "0", KeyStyle.DIGIT), KeyDef(".", ".", KeyStyle.DIGIT), KeyDef("=", "=", KeyStyle.EQUALS)),
)

private fun sciRows(degrees: Boolean): List<List<KeyDef>> = listOf(
    listOf(KeyDef(if (degrees) "DEG" else "RAD", "DEG", KeyStyle.FN), KeyDef("sin", "sin(", KeyStyle.SCI), KeyDef("cos", "cos(", KeyStyle.SCI), KeyDef("tan", "tan(", KeyStyle.SCI), KeyDef("x^y", "^", KeyStyle.SCI)),
    listOf(KeyDef("x!", "!", KeyStyle.SCI), KeyDef("asin", "asin(", KeyStyle.SCI), KeyDef("acos", "acos(", KeyStyle.SCI), KeyDef("atan", "atan(", KeyStyle.SCI), KeyDef("\u221A", "\u221A(", KeyStyle.SCI)),
    listOf(KeyDef(PI_S, PI_S, KeyStyle.SCI), KeyDef("e", "e", KeyStyle.SCI), KeyDef("ln", "ln(", KeyStyle.SCI), KeyDef("log", "log(", KeyStyle.SCI), KeyDef("x\u00B2", "SQ", KeyStyle.SCI)),
    listOf(KeyDef("1/x", "INV", KeyStyle.SCI), KeyDef("|x|", "abs(", KeyStyle.SCI), KeyDef("e^x", "exp(", KeyStyle.SCI), KeyDef("(", "(", KeyStyle.SCI), KeyDef(")", ")", KeyStyle.SCI)),
)

@Composable
private fun KeyGrid(rows: List<List<KeyDef>>, onKey: (String) -> Unit, modifier: Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        rows.forEach { row ->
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
        KeyStyle.OP, KeyStyle.SCI -> { bg = c.canvas; fg = c.text; line = c.border }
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
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = if (k.style == KeyStyle.SCI) 15.sp else 22.sp,
                    fontFeatureSettings = "tnum",
                ),
                color = fg,
            )
        }
    }
}
