package com.c3.app.ui.screens

import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.c3.app.calendar.CalendarMath
import com.c3.app.calendar.CalendarViewModel
import com.c3.app.calendar.EventEntity
import com.c3.app.scratchpad.formatNumber
import com.c3.app.ui.components.AppearAnimated
import com.c3.app.ui.components.C3PillButton
import com.c3.app.ui.components.C3TextField
import com.c3.app.ui.components.DotDivider
import com.c3.app.ui.components.RepeatIconButton
import com.c3.app.ui.components.SelectionBadge
import com.c3.app.ui.components.SelectionBar
import com.c3.app.ui.components.SelectionLeading
import com.c3.app.ui.components.StepperColumn
import com.c3.app.ui.components.c3Card
import com.c3.app.ui.components.pressScale
import com.c3.app.ui.components.rememberSelection
import com.c3.app.ui.components.selectableCard
import com.c3.app.ui.theme.C3
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle as JTextStyle
import java.util.Locale

private val DATE_FMT: DateTimeFormatter = DateTimeFormatter.ofPattern("EEE, d MMM yyyy")
private val WEEKDAYS = listOf("M", "T", "W", "T", "F", "S", "S")

@Composable
fun CalendarScreen(
    vm: CalendarViewModel,
    onLaunchTimer: (EventEntity) -> Unit,
    onPinHours: (EventEntity) -> Unit,
    /** Called with the ids of events that were deleted, so anything pinned from them can be unpinned. */
    onEventsDeleted: (List<Long>) -> Unit,
) {
    val c = C3.colors
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val month by vm.visibleMonth.collectAsStateWithLifecycle()
    val selected by vm.selectedDate.collectAsStateWithLifecycle()
    val events by vm.dayEvents.collectAsStateWithLifecycle()
    val eventDates by vm.eventDates.collectAsStateWithLifecycle()
    var editing by remember { mutableStateOf<EventEntity?>(null) }
    val selection = rememberSelection<Long>()
    var deleting by remember { mutableStateOf(setOf<Long>()) }

    val today = LocalDate.now()
    val nowMinutes = LocalTime.now().let { it.hour * 60 + it.minute }
    val title = month.month.getDisplayName(JTextStyle.FULL, Locale.getDefault()).uppercase() + " " + month.year

    LaunchedEffect(selected) { selection.clear() }
    LaunchedEffect(events) {
        selection.retainOnly(events.map { it.id })
        // an id leaves "deleting" only once the database really dropped it (no flicker back in)
        deleting = deleting.filter { id -> events.any { it.id == id } }.toSet()
    }
    BackHandler(enabled = selection.active) { selection.clear() }

    /** Plays the exit animation, then deletes the events and unpins anything pinned from them. */
    fun deleteEvents(ids: List<Long>) {
        if (ids.isEmpty()) return
        deleting = deleting + ids
        selection.clear()
        scope.launch {
            delay(340)
            vm.deleteMany(ids)
            onEventsDeleted(ids)
        }
    }

    val landscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    val monthHeader: @Composable () -> Unit = {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(title, style = MaterialTheme.typography.headlineSmall, color = c.text)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RepeatIconButton(Icons.Filled.KeyboardArrowLeft, "Previous month") { vm.prevMonth() }
                RepeatIconButton(Icons.Filled.KeyboardArrowRight, "Next month") { vm.nextMonth() }
            }
        }
    }

    val weekdayRow: @Composable () -> Unit = {
        Row(Modifier.fillMaxWidth()) {
            WEEKDAYS.forEach {
                Text(it, Modifier.weight(1f), style = MaterialTheme.typography.labelSmall, color = c.muted, textAlign = TextAlign.Center)
            }
        }
    }

    // compact = landscape: rows share the available height instead of being square
    val monthGrid: @Composable (Modifier, Boolean) -> Unit = { gridModifier, compact ->
        AnimatedContent(
            targetState = month,
            modifier = gridModifier,
            transitionSpec = {
                val fwd = targetState > initialState
                (slideInHorizontally(tween(280, easing = FastOutSlowInEasing)) { if (fwd) it / 4 else -it / 4 } + fadeIn(tween(220))) togetherWith
                    (slideOutHorizontally(tween(220, easing = FastOutSlowInEasing)) { if (fwd) -it / 4 else it / 4 } + fadeOut(tween(140)))
            },
            label = "monthGrid",
        ) { m ->
            Column(if (compact) Modifier.fillMaxSize() else Modifier) {
                CalendarMath.monthGrid(m).chunked(7).forEach { week ->
                    Row(if (compact) Modifier.fillMaxWidth().weight(1f) else Modifier.fillMaxWidth()) {
                        week.forEach { date ->
                            DayCell(
                                date = date,
                                selected = date == selected,
                                isToday = date == today,
                                hasEvents = date != null && date.toString() in eventDates,
                                compact = compact,
                                onClick = { date?.let(vm::select) },
                            )
                        }
                    }
                }
            }
        }
    }

    // agenda header swaps for the selection bar while selecting
    val agendaHeader: @Composable () -> Unit = {
        AnimatedContent(
            targetState = selection.active,
            transitionSpec = {
                fadeIn(tween(220, delayMillis = 60)) togetherWith fadeOut(tween(140)) using
                    SizeTransform(clip = false) { _, _ -> tween(240, easing = FastOutSlowInEasing) }
            },
            label = "agendaHeader",
        ) { selecting ->
            if (selecting) {
                SelectionBar(
                    count = selection.count,
                    total = events.size,
                    onSelectAll = { selection.selectAll(events.map { it.id }) },
                    onDelete = { deleteEvents(selection.keys.toList()) },
                    onCancel = { selection.clear() },
                )
            } else {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(selected.format(DATE_FMT).uppercase(), style = MaterialTheme.typography.labelLarge, color = c.text)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        C3PillButton("TODAY", vm::goToday)
                        C3PillButton(
                            "+ EVENT",
                            { editing = EventEntity(title = "", date = selected.toString(), startMinutes = 9 * 60, durationMinutes = 60) },
                            filled = true,
                        )
                    }
                }
            }
        }
    }

    val agendaList: @Composable () -> Unit = {
        if (events.isEmpty()) {
            Box(Modifier.fillMaxWidth().c3Card().padding(24.dp), contentAlignment = Alignment.Center) {
                Text("NO EVENTS · TAP + EVENT", style = MaterialTheme.typography.labelMedium, color = c.muted)
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                events.forEachIndexed { index, e ->
                    val live = selected == today && nowMinutes >= e.startMinutes && nowMinutes < e.startMinutes + e.durationMinutes
                    key(e.id) {
                        AppearAnimated(index, visible = e.id !in deleting) {
                            EventRow(
                                e = e,
                                live = live,
                                selecting = selection.active,
                                selected = selection.isSelected(e.id),
                                onClick = { if (selection.active) selection.toggle(e.id) else editing = e },
                                onLongClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    selection.start(e.id)
                                },
                                onPin = { onPinHours(e) },
                                onLaunch = { onLaunchTimer(e) },
                            )
                        }
                    }
                }
            }
        }
    }

    if (landscape) {
        // Landscape: the month on the left half, the day's events on the right half (each scrolls on its own).
        Row(
            Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(Modifier.weight(1f).fillMaxHeight()) {
                monthHeader()
                Spacer(Modifier.height(8.dp))
                weekdayRow()
                Spacer(Modifier.height(4.dp))
                monthGrid(Modifier.weight(1f).fillMaxWidth(), true)
            }
            Box(Modifier.fillMaxHeight().width(1.dp).background(c.border))
            Column(Modifier.weight(1f).fillMaxHeight()) {
                agendaHeader()
                Spacer(Modifier.height(8.dp))
                Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())) {
                    agendaList()
                    Spacer(Modifier.height(12.dp))
                }
            }
        }
    } else {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
            monthHeader()
            Spacer(Modifier.height(12.dp))
            weekdayRow()
            Spacer(Modifier.height(4.dp))
            monthGrid(Modifier, false)
            Spacer(Modifier.height(12.dp))
            DotDivider()
            Spacer(Modifier.height(12.dp))
            agendaHeader()
            Spacer(Modifier.height(12.dp))
            agendaList()
            Spacer(Modifier.height(24.dp))
        }
    }

    editing?.let { draft ->
        EventSheet(
            initial = draft,
            heading = if (draft.id == 0L) "NEW EVENT" else "EDIT EVENT",
            onSave = { vm.save(it); vm.select(LocalDate.parse(it.date)); editing = null },
            onDelete = if (draft.id != 0L) ({ deleteEvents(listOf(draft.id)); editing = null }) else null,
            onDismiss = { editing = null },
        )
    }
}

@Composable
private fun RowScope.DayCell(
    date: LocalDate?,
    selected: Boolean,
    isToday: Boolean,
    hasEvents: Boolean,
    compact: Boolean,
    onClick: () -> Unit,
) {
    val c = C3.colors
    if (date == null) {
        if (compact) Spacer(Modifier.weight(1f).fillMaxHeight()) else Spacer(Modifier.weight(1f).aspectRatio(1f))
        return
    }
    val fill by animateColorAsState(if (selected) c.text else Color.Transparent, tween(200), label = "dayFill")
    val numberColor by animateColorAsState(if (selected) c.canvas else c.text, tween(200), label = "dayNumber")
    val dot by animateColorAsState(
        when {
            selected -> c.accent
            hasEvents -> c.muted
            else -> Color.Transparent
        },
        tween(200),
        label = "dayDot",
    )
    val source = remember { MutableInteractionSource() }
    val look = Modifier
        .pressScale(source, 0.88f)
        .clip(CircleShape)
        .background(fill, CircleShape)
        .then(if (isToday && !selected) Modifier.border(1.dp, c.muted, CircleShape) else Modifier)
        .clickable(interactionSource = source, indication = null, onClick = onClick)
    val content: @Composable ColumnScope.() -> Unit = {
        Text(date.dayOfMonth.toString(), style = MaterialTheme.typography.labelLarge, color = numberColor)
        Box(Modifier.padding(top = 2.dp).size(4.dp).background(dot, CircleShape))
    }
    if (compact) {
        Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
            Column(
                Modifier.fillMaxHeight(0.92f).aspectRatio(1f, matchHeightConstraintsFirst = true).then(look),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                content = content,
            )
        }
    } else {
        Column(
            Modifier.weight(1f).aspectRatio(1f).padding(2.dp).then(look),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            content = content,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
private fun EventRow(
    e: EventEntity,
    live: Boolean,
    selecting: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onPin: () -> Unit,
    onLaunch: () -> Unit,
) {
    val c = C3.colors
    val rate = CalendarMath.describeRate(e.durationMinutes, e.hourlyRateOrTag)
    val source = remember { MutableInteractionSource() }
    // keep the title clear of the check badge, easing the gap in and out
    val titleEnd by animateDpAsState(if (selecting) 32.dp else 0.dp, tween(240, easing = FastOutSlowInEasing), label = "titleGap")
    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Column(Modifier.width(48.dp)) {
            Text(CalendarMath.clockText(e.startMinutes), style = MaterialTheme.typography.labelLarge, color = c.text)
            Text(CalendarMath.clockText(e.startMinutes + e.durationMinutes), style = MaterialTheme.typography.labelMedium, color = c.muted)
        }
        Column(Modifier.fillMaxHeight().width(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(8.dp).background(if (live) c.accent else c.muted, CircleShape))
            Box(Modifier.weight(1f).width(1.dp).background(c.border))
        }
        Box(Modifier.weight(1f)) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .selectableCard(selected)
                    .combinedClickable(interactionSource = source, indication = null, onClick = onClick, onLongClick = onLongClick)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(e.title, style = MaterialTheme.typography.titleMedium, color = c.text, modifier = Modifier.padding(end = titleEnd))
                if (rate != null) Text(rate, style = MaterialTheme.typography.labelMedium, color = c.muted)
                AnimatedVisibility(
                    visible = !selecting,
                    enter = fadeIn(tween(220, delayMillis = 80)) + expandVertically(tween(280, easing = FastOutSlowInEasing)),
                    exit = fadeOut(tween(140)) + shrinkVertically(tween(260, easing = FastOutSlowInEasing)),
                ) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        C3PillButton("PIN ${formatNumber(CalendarMath.hours(e.durationMinutes))} h", onPin)
                        C3PillButton("LAUNCH TIMER", onLaunch)
                    }
                }
            }
            SelectionBadge(selecting, selected, Modifier.align(Alignment.TopEnd).padding(12.dp))
        }
    }
}

/** Create / edit sheet. Also used for "Schedule Block" from a Scratchpad chip. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventSheet(
    initial: EventEntity,
    heading: String,
    onSave: (EventEntity) -> Unit,
    onDelete: (() -> Unit)?,
    onDismiss: () -> Unit,
) {
    val c = C3.colors
    var title by remember(initial) { mutableStateOf(initial.title) }
    var tag by remember(initial) { mutableStateOf(initial.hourlyRateOrTag) }
    var date by remember(initial) { mutableStateOf(LocalDate.parse(initial.date)) }
    var start by remember(initial) { mutableStateOf(initial.startMinutes) }
    var dur by remember(initial) { mutableStateOf(initial.durationMinutes) }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = c.card) {
        Column(
            Modifier
                .fillMaxWidth()
                .imePadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(heading, style = MaterialTheme.typography.headlineSmall, color = c.text)
            C3TextField(title, { title = it }, "TITLE")
            C3TextField(tag, { tag = it }, "RATE OR TAG (e.g. 50 or CLIENT-A)")

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                RepeatIconButton(Icons.Filled.KeyboardArrowLeft, "Previous day") { date = date.minusDays(1) }
                Text(date.format(DATE_FMT).uppercase(), style = MaterialTheme.typography.labelLarge, color = c.text)
                RepeatIconButton(Icons.Filled.KeyboardArrowRight, "Next day") { date = date.plusDays(1) }
            }

            DotDivider()

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                StepperColumn(
                    "START HR", "%02d".format(Locale.ROOT, start / 60),
                    { start = (start + 60) % 1440 }, { start = (start + 1380) % 1440 },
                )
                Spacer(Modifier.width(12.dp))
                StepperColumn(
                    "MIN", "%02d".format(Locale.ROOT, start % 60),
                    { start = (start / 60) * 60 + (start % 60 + 1) % 60 },
                    { start = (start / 60) * 60 + (start % 60 + 59) % 60 },
                )
                Spacer(Modifier.width(24.dp))
                StepperColumn(
                    "DUR H", "%02d".format(Locale.ROOT, dur / 60),
                    { dur = (dur + 60).coerceAtMost(CalendarMath.MAX_BLOCK_MINUTES) },
                    { dur = (dur - 60).coerceAtLeast(CalendarMath.MIN_BLOCK_MINUTES) },
                )
                Spacer(Modifier.width(12.dp))
                // one minute per tap (hold to repeat)
                StepperColumn(
                    "DUR M", "%02d".format(Locale.ROOT, dur % 60),
                    { dur = (dur + 1).coerceAtMost(CalendarMath.MAX_BLOCK_MINUTES) },
                    { dur = (dur - 1).coerceAtLeast(CalendarMath.MIN_BLOCK_MINUTES) },
                )
            }
            Text(
                CalendarMath.timeRange(start, dur) + "  \u00B7  " + formatNumber(CalendarMath.hours(dur)) + " h",
                style = MaterialTheme.typography.labelMedium,
                color = c.muted,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
            )

            Row(Modifier.fillMaxWidth().padding(bottom = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (onDelete != null) C3PillButton("DELETE", onDelete, Modifier.weight(1f))
                C3PillButton(
                    "SAVE",
                    {
                        onSave(
                            initial.copy(
                                title = title.trim().ifBlank { "BLOCK" },
                                hourlyRateOrTag = tag.trim(),
                                date = date.toString(),
                                startMinutes = start,
                                durationMinutes = dur,
                            ),
                        )
                    },
                    Modifier.weight(1f),
                    filled = true,
                )
            }
        }
    }
}
