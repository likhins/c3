package com.c3.app.ui.screens

import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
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
import com.c3.app.ui.components.blockPagerDrags
import com.c3.app.ui.components.stopScrollChaining
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import com.c3.app.calc.formatExact
import com.c3.app.calc.HistoryItem
import com.c3.app.ui.components.AppearAnimated
import com.c3.app.ui.components.C3PillButton
import com.c3.app.ui.components.C3Segmented
import com.c3.app.ui.components.DotDivider
import com.c3.app.ui.components.MorphText
import com.c3.app.ui.components.c3Card
import com.c3.app.ui.components.fadingEdges
import com.c3.app.ui.components.SelectionBar
import com.c3.app.ui.components.SelectionLeading
import com.c3.app.ui.components.pressScale
import com.c3.app.ui.components.rememberSelection
import com.c3.app.ui.components.selectableCard
import com.c3.app.ui.theme.C3

@Composable
fun CalculatorScreen(vm: CalculatorViewModel, onPin: (Double) -> Unit, onToggleOrientation: () -> Unit) {
    val state by vm.state.collectAsStateWithLifecycle()
    val history by vm.history.collectAsStateWithLifecycle()
    val result = remember(state.expression, state.degrees) { state.result() }
    val pin = remember(state) { state.pinnable() }
    val landscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val showHistory by vm.historyOpen.collectAsStateWithLifecycle()
    BackHandler(enabled = showHistory) { vm.setHistoryOpen(false) }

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
                onClose = { vm.setHistoryOpen(false) },
                onClear = vm::clearHistory,
                onDelete = vm::deleteHistory,
                onPick = { vm.useHistory(it); vm.setHistoryOpen(false) },
            )
            landscape -> LandscapeBody(state, result, pin, vm, onPin, { vm.setHistoryOpen(true) }, onToggleOrientation)
            else -> PortraitBody(state, result, pin, vm, onPin, { vm.setHistoryOpen(true) }, onToggleOrientation)
        }
    }
}

// ------------------------------------------------------------------ layouts

@Composable
private fun PortraitBody(
    state: CalcState,
    result: ExpressionEvaluator.Result,
    pin: Double?,
    vm: CalculatorViewModel,
    onPin: (Double) -> Unit,
    onHistory: () -> Unit,
    onToggleOrientation: () -> Unit,
) {
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp)) {
        DisplayCard(state, result, landscape = false, onHistory)
        Spacer(Modifier.height(12.dp))
        ControlsRow(landscape = false, pin, onPin, onToggleOrientation)
        Spacer(Modifier.height(12.dp))
        KeyGrid(STANDARD_ROWS, vm::press, Modifier.weight(1f).fillMaxWidth())
    }
}

/** Landscape = scientific mode: [display + controls] | [scientific keys] | [standard keys]. */
@Composable
private fun LandscapeBody(
    state: CalcState,
    result: ExpressionEvaluator.Result,
    pin: Double?,
    vm: CalculatorViewModel,
    onPin: (Double) -> Unit,
    onHistory: () -> Unit,
    onToggleOrientation: () -> Unit,
) {
    Row(
        Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            DisplayCard(state, result, landscape = true, onHistory, Modifier.weight(1f))
            ControlsRow(landscape = true, pin, onPin, onToggleOrientation)
        }
        KeyGrid(sciRows(state.degrees), vm::press, Modifier.weight(1.25f).fillMaxHeight())
        KeyGrid(STANDARD_ROWS, vm::press, Modifier.weight(1f).fillMaxHeight())
    }
}

/** STD | SCI takes the place of the old NUM | HRS | MIN tab; SCI rotates to landscape, STD back to portrait. */
@Composable
private fun ControlsRow(landscape: Boolean, pin: Double?, onPin: (Double) -> Unit, onToggleOrientation: () -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        C3Segmented(
            options = listOf("STD", "SCI"),
            selected = if (landscape) 1 else 0,
            onSelect = { i -> if ((i == 1) != landscape) onToggleOrientation() },
            modifier = Modifier.weight(1f),
        )
        C3PillButton("PIN", onClick = { pin?.let(onPin) }, filled = pin != null)
    }
}

// ------------------------------------------------------------------ display

@Composable
private fun DisplayCard(
    state: CalcState,
    result: ExpressionEvaluator.Result,
    landscape: Boolean,
    onHistory: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = C3.colors
    val value = (result as? ExpressionEvaluator.Result.Value)?.value
    val primary = value?.let { formatExact(it).replace('-', CalcKeys.MINUS) }
        ?: if (state.expression.isEmpty()) "0" else "\u2014"
    val secondary = if (value == null && result is ExpressionEvaluator.Result.Error && state.expression.isNotEmpty()) result.message else null
    val targetSize = when {
        primary.length <= 8 -> 48f
        primary.length <= 11 -> 40f
        primary.length <= 14 -> 34f
        else -> 30f
    } * (if (landscape) 0.8f else 1f)

    // swipes that start on the display scroll it (or do nothing) instead of switching tabs
    Box(modifier.fillMaxWidth().c3Card().blockPagerDrags().heightIn(min = if (landscape) 110.dp else 176.dp)) {
        Row(
            Modifier.align(Alignment.TopStart).fillMaxWidth().padding(10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SmallIconButton(Icons.Outlined.History, "History", onHistory)
        }
        Column(
            Modifier.align(Alignment.BottomEnd).fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 52.dp, bottom = 14.dp),
            horizontalAlignment = Alignment.End,
        ) {
            AnimatedExpression(state.expression)
            Spacer(Modifier.height(4.dp))
            // The result morphs from the old value to the new one (Manim-style glyph transform).
            MorphText(
                text = primary,
                sizeSp = targetSize,
                maxSizeSp = if (landscape) 38.4f else 48f,
                style = MaterialTheme.typography.displayLarge,
                color = c.text,
            )
            Spacer(Modifier.height(4.dp))
            Text(secondary ?: " ", style = MaterialTheme.typography.labelMedium, color = c.muted)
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

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HistoryPanel(
    items: List<HistoryItem>,
    onClose: () -> Unit,
    onClear: () -> Unit,
    onDelete: (Set<String>) -> Unit,
    onPick: (HistoryItem) -> Unit,
) {
    val c = C3.colors
    val haptic = LocalHapticFeedback.current
    val selection = rememberSelection<String>()
    LaunchedEffect(items) { selection.retainOnly(items.map { it.key }) }
    BackHandler(enabled = selection.active) { selection.clear() }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        AnimatedContent(
            targetState = selection.active,
            transitionSpec = {
                fadeIn(tween(220, delayMillis = 60)) togetherWith fadeOut(tween(140)) using
                    SizeTransform(clip = false) { _, _ -> tween(240, easing = FastOutSlowInEasing) }
            },
            label = "historyHeader",
        ) { selecting ->
            if (selecting) {
                SelectionBar(
                    count = selection.count,
                    total = items.size,
                    onSelectAll = { selection.selectAll(items.map { it.key }) },
                    onDelete = { onDelete(selection.keys.toSet()); selection.clear() },
                    onCancel = { selection.clear() },
                )
            } else {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        SmallIconButton(Icons.AutoMirrored.Filled.ArrowBack, "Back to calculator", onClose)
                        Text("HISTORY", style = MaterialTheme.typography.headlineSmall, color = c.text)
                    }
                    if (items.isNotEmpty()) MiniPill("CLEAR", onClear)
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        DotDivider()
        Spacer(Modifier.height(12.dp))
        if (items.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("NO HISTORY YET", style = MaterialTheme.typography.labelMedium, color = c.muted)
            }
        } else {
            LazyColumn(modifier = Modifier.stopScrollChaining(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                itemsIndexed(items, key = { _, item -> item.key }) { index, item ->
                    AppearAnimated(index, modifier = Modifier.animateItem()) {
                        HistoryRow(
                            item = item,
                            selecting = selection.active,
                            selected = selection.isSelected(item.key),
                            onClick = { if (selection.active) selection.toggle(item.key) else onPick(item) },
                            onLongClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                selection.start(item.key)
                            },
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HistoryRow(item: HistoryItem, selecting: Boolean, selected: Boolean, onClick: () -> Unit, onLongClick: () -> Unit) {
    val c = C3.colors
    val haptic = LocalHapticFeedback.current
    val source = remember { MutableInteractionSource() }
    Row(
        Modifier
            .fillMaxWidth()
            .pressScale(source, 0.97f)
            .selectableCard(selected)
            .combinedClickable(
                interactionSource = source,
                indication = null,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                },
                onLongClick = onLongClick,
            )
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SelectionLeading(selecting, selected)
        Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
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
