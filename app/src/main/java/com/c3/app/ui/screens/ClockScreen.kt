package com.c3.app.ui.screens

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.SystemClock
import android.provider.Settings
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import com.c3.app.ui.components.SelectionBadge
import com.c3.app.ui.components.SelectionBar
import com.c3.app.ui.components.SelectionLeading
import com.c3.app.ui.components.rememberSelection
import com.c3.app.ui.components.selectableCard
import kotlinx.coroutines.launch
import android.content.res.Configuration
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.platform.LocalConfiguration
import com.c3.app.ui.components.RepeatIconButton
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material3.Icon
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.util.lerp
import com.c3.app.clock.LapRank
import com.c3.app.clock.LapRanking
import com.c3.app.clock.StopwatchState
import com.c3.app.ui.components.stopScrollChaining
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import com.c3.app.ui.components.AppearAnimated
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.c3.app.clock.AlarmEntity
import com.c3.app.clock.AlarmTime
import com.c3.app.clock.AlarmViewModel
import com.c3.app.clock.ClockFormat
import com.c3.app.clock.ClockTabViewModel
import com.c3.app.clock.StopwatchViewModel
import com.c3.app.clock.TimerLogic
import com.c3.app.clock.TimerState
import com.c3.app.clock.TimerViewModel
import com.c3.app.ui.components.C3PillButton
import com.c3.app.ui.components.C3Segmented
import com.c3.app.ui.components.C3Switch
import com.c3.app.ui.components.DotDivider
import com.c3.app.ui.components.RingReadout
import com.c3.app.ui.components.StepperColumn
import com.c3.app.ui.components.c3Card
import com.c3.app.ui.rememberNotificationPermissionRequest
import com.c3.app.ui.theme.C3
import kotlinx.coroutines.delay

/** Ticking monotonic clock for live readouts; only runs while [active]. */
@Composable
private fun rememberElapsedNow(active: Boolean, intervalMs: Long): State<Long> {
    val now = remember { mutableLongStateOf(SystemClock.elapsedRealtime()) }
    LaunchedEffect(active) {
        now.longValue = SystemClock.elapsedRealtime()
        while (active) {
            delay(intervalMs)
            now.longValue = SystemClock.elapsedRealtime()
        }
    }
    return now
}

@Composable
fun ClockScreen(
    stopwatchVm: StopwatchViewModel,
    timerVm: TimerViewModel,
    alarmVm: AlarmViewModel,
    tabVm: ClockTabViewModel,
    onSendToRibbon: (String, ClockFormat.RibbonValues) -> Unit,
) {
    val tab by tabVm.tab.collectAsStateWithLifecycle()
    val landscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val tabs = listOf("ALARM", "STOPWATCH", "TIMER")

    if (landscape) {
        // One shared switcher for all three tabs (same width, same sliding pill), with the content below it.
        // Stopwatch / timer: dial on the left half, controls on the right half. Alarms scroll as before.
        Column(
            Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            C3Segmented(tabs, tab, { tabVm.select(it) }, Modifier.widthIn(max = 480.dp).fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            Box(Modifier.weight(1f).fillMaxWidth()) {
                when (tab) {
                    0 -> Column(Modifier.fillMaxSize().stopScrollChaining().verticalScroll(rememberScrollState())) { AlarmPane(alarmVm) }
                    1 -> StopwatchLandscape(stopwatchVm, onSendToRibbon)
                    else -> TimerLandscape(timerVm, onSendToRibbon)
                }
            }
        }
    } else {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
            C3Segmented(tabs, tab, { tabVm.select(it) }, Modifier.fillMaxWidth())
            Spacer(Modifier.height(20.dp))
            when (tab) {
                0 -> AlarmPane(alarmVm)
                1 -> StopwatchPane(stopwatchVm, onSendToRibbon)
                else -> TimerPane(timerVm, onSendToRibbon)
            }
        }
    }
}

@Composable
private fun LapRow(number: Int, split: Long, total: Long, rank: LapRank) {
    val c = C3.colors
    val timeColor by animateColorAsState(
        targetValue = when (rank) {
            LapRank.FASTEST -> c.positive
            LapRank.SLOWEST -> c.accent
            LapRank.NORMAL -> c.text
        },
        animationSpec = tween(300),
        label = "lapColor",
    )
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text("LAP %02d".format(number), style = MaterialTheme.typography.labelMedium, color = c.muted)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(ClockFormat.stopwatch(split), style = MaterialTheme.typography.labelLarge, color = timeColor)
            LapArrow(rank, timeColor)
        }
        Text(ClockFormat.stopwatch(total), style = MaterialTheme.typography.labelMedium, color = c.muted)
    }
}

/**
 * A short one-shot cue next to a lap time: an arrow that travels up (fastest) or down (slowest) and is gone the
 * moment the motion ends. It plays when a lap earns the rank; the slot is always reserved so rows never shift.
 */
@Composable
private fun LapArrow(rank: LapRank, color: Color) {
    val progress = remember { Animatable(0f) }
    val fade = remember { Animatable(1f) }
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(rank) {
        if (rank == LapRank.NORMAL) {
            visible = false
            return@LaunchedEffect
        }
        visible = true
        fade.snapTo(1f)
        progress.snapTo(0f)
        progress.animateTo(1f, tween(700, easing = FastOutSlowInEasing))
        fade.animateTo(0f, tween(90))
        visible = false
    }
    Box(Modifier.size(22.dp), contentAlignment = Alignment.Center) {
        if (visible) {
            val up = rank == LapRank.FASTEST
            Icon(
                if (up) Icons.Filled.ArrowUpward else Icons.Filled.ArrowDownward,
                contentDescription = if (up) "Fastest lap" else "Slowest lap",
                tint = color,
                modifier = Modifier.size(16.dp).graphicsLayer {
                    val t = progress.value
                    val start = if (up) 8.dp.toPx() else -8.dp.toPx()
                    val end = if (up) -4.dp.toPx() else 4.dp.toPx()
                    translationY = lerp(start, end, t)
                    alpha = (t * 6f).coerceIn(0f, 1f) * fade.value
                },
            )
        }
    }
}

/** All laps, newest first, with the fastest in green and the slowest in red. Place inside a Column. */
@Composable
private fun LapList(sw: StopwatchState) {
    val splits = sw.splits()
    val ranks = LapRanking.rank(splits)
    sw.laps.indices.reversed().forEach { i ->
        key(i) { AppearAnimated { LapRow(i + 1, splits[i], sw.laps[i], ranks[i]) } }
    }
}

/** The stopwatch time, as large as the width allows (centiseconds set smaller), with a live status line. */
@Composable
private fun StopwatchReadout(elapsed: Long, running: Boolean, modifier: Modifier = Modifier) {
    val c = C3.colors
    val text = ClockFormat.stopwatch(elapsed)
    val dot = text.lastIndexOf('.')
    val main = text.substring(0, dot)
    val cs = text.substring(dot)
    val status = if (running) "RUNNING" else if (elapsed > 0) "PAUSED" else "READY"
    val dotColor by animateColorAsState(if (running) c.accent else c.muted, tween(250), label = "statusDot")
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        BoxWithConstraints(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            // width budget in "em": digits ~0.66, punctuation ~0.34; the centiseconds are set at 55% size
            val mainEm = main.count { it.isDigit() } * 0.66f + main.count { !it.isDigit() } * 0.34f
            val csEm = 0.55f * (0.34f + 2 * 0.66f)
            val size = (maxWidth.value * 0.96f / (mainEm + csEm)).coerceIn(30f, 110f)
            Text(
                buildAnnotatedString {
                    append(main)
                    withStyle(SpanStyle(fontSize = (size * 0.55f).sp)) { append(cs) }
                },
                style = MaterialTheme.typography.displayLarge.copy(fontSize = size.sp),
                color = c.text,
                maxLines = 1,
                softWrap = false,
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.size(8.dp).background(dotColor, CircleShape))
            Text(status, style = MaterialTheme.typography.labelSmall, color = c.muted)
        }
    }
}

// ---------------------------------------------------------------- Landscape: Stopwatch

/**
 * Dial on the left half. On the right half START / RESET sit centred until the stopwatch starts; then they glide
 * to the top to make room for the laps underneath.
 */
@Composable
private fun StopwatchLandscape(vm: StopwatchViewModel, onSend: (String, ClockFormat.RibbonValues) -> Unit) {
    val sw by vm.state.collectAsStateWithLifecycle()
    val now by rememberElapsedNow(sw.isRunning, 30L)
    val elapsed = sw.elapsed(now)
    val started = sw.isRunning || elapsed > 0
    val bias by animateFloatAsState(
        targetValue = if (started) -1f else 0f,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessLow),
        label = "stopwatchControls",
    )
    // critically damped (ratio 1): a bouncy spring would dip below 0dp and padding() throws on negatives
    val lapsTop by animateDpAsState(
        targetValue = if (started) 100.dp else 0.dp,
        animationSpec = spring(dampingRatio = 1f, stiffness = Spring.StiffnessLow),
        label = "stopwatchLaps",
    )

    Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
            StopwatchReadout(elapsed, sw.isRunning, Modifier.fillMaxWidth())
        }
        Box(Modifier.weight(1f).fillMaxHeight()) {
            Column(
                Modifier.align(BiasAlignment(0f, bias)).fillMaxWidth().padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (sw.isRunning) C3PillButton("LAP", vm::lap, Modifier.weight(1f))
                    else C3PillButton("RESET", vm::reset, Modifier.weight(1f))
                    C3PillButton(if (sw.isRunning) "PAUSE" else "START", vm::toggle, Modifier.weight(1f), filled = true)
                }
                AnimatedVisibility(visible = elapsed > 0) {
                    C3PillButton("SEND TO RIBBON", { onSend("STOPWATCH", ClockFormat.ribbonValues(elapsed)) }, Modifier.fillMaxWidth())
                }
            }
            Column(Modifier.fillMaxSize().padding(top = lapsTop.coerceAtLeast(0.dp))) {
                AnimatedVisibility(
                    visible = sw.laps.isNotEmpty(),
                    enter = fadeIn(tween(240)) + slideInVertically(tween(320)) { it / 6 },
                    exit = fadeOut(tween(160)),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    Column(Modifier.fillMaxSize().stopScrollChaining().verticalScroll(rememberScrollState())) {
                        LapList(sw)
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------- Landscape: Timer

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TimerLandscape(vm: TimerViewModel, onSend: (String, ClockFormat.RibbonValues) -> Unit) {
    val engine by vm.engineState.collectAsStateWithLifecycle()
    val setMs by vm.setMs.collectAsStateWithLifecycle()
    val state = engine
    val running = state is TimerState.Running
    val now by rememberElapsedNow(running, 100L)
    val requestNotifications = rememberNotificationPermissionRequest()

    val idle = state === TimerState.Idle
    val remaining = if (idle) setMs else TimerLogic.remaining(state, now)
    val label = when (state) {
        TimerState.Idle -> "SET"
        is TimerState.Running -> "RUNNING"
        is TimerState.Paused -> "PAUSED"
        is TimerState.Finished -> "DONE"
    }

    Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        BoxWithConstraints(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
            val side = minOf(maxWidth, maxHeight) - 8.dp
            RingReadout(
                progress = TimerLogic.progress(state, now),
                active = running,
                primary = ClockFormat.timer(remaining),
                secondary = label,
                modifier = Modifier.size(side),
                animateProgress = true,
            )
        }
        Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
            AnimatedContent(
                targetState = idle,
                transitionSpec = {
                    (fadeIn(tween(240, delayMillis = 90)) + slideInVertically(tween(320)) { it / 6 }) togetherWith
                        (fadeOut(tween(140)) + slideOutVertically(tween(260)) { -it / 6 })
                },
                label = "timerControls",
            ) { isIdle ->
                if (isIdle) {
                    // before starting: presets, minute / second steppers and START
                    Column(
                        Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            PRESETS.forEach { (text, ms) ->
                                C3PillButton(text, { vm.setPreset(ms) }, Modifier.weight(1f), filled = setMs == ms)
                            }
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            CompactStepper("MIN", (setMs / 60_000L).toString().padStart(2, '0'), { vm.nudge(60_000L) }, { vm.nudge(-60_000L) })
                            CompactStepper("SEC", ((setMs / 1000L) % 60L).toString().padStart(2, '0'), { vm.nudge(1_000L) }, { vm.nudge(-1_000L) })
                        }
                        C3PillButton("START", { requestNotifications(); vm.start() }, Modifier.fillMaxWidth(), filled = true)
                    }
                } else {
                    // once it runs: the remaining buttons sit centred on this half
                    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            C3PillButton("RESET", vm::reset, Modifier.weight(1f))
                            when (state) {
                                is TimerState.Running -> C3PillButton("PAUSE", vm::pause, Modifier.weight(1f), filled = true)
                                is TimerState.Paused -> C3PillButton("RESUME", vm::resume, Modifier.weight(1f), filled = true)
                                else -> Unit
                            }
                        }
                        AnimatedVisibility(visible = state is TimerState.Paused || state is TimerState.Finished) {
                            val elapsed = TimerLogic.elapsed(state, now)
                            C3PillButton("SEND TO RIBBON", { onSend("TIMER", ClockFormat.ribbonValues(elapsed)) }, Modifier.fillMaxWidth())
                        }
                    }
                }
            }
        }
    }
}

/** Horizontal stepper (− value +) that fits the short landscape height. */
@Composable
private fun CompactStepper(label: String, value: String, onUp: () -> Unit, onDown: () -> Unit) {
    val c = C3.colors
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        RepeatIconButton(Icons.Filled.KeyboardArrowDown, "Decrease $label", onDown)
        Column(Modifier.widthIn(min = 56.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = c.muted)
            Text(value, style = MaterialTheme.typography.headlineMedium, color = c.text)
        }
        RepeatIconButton(Icons.Filled.KeyboardArrowUp, "Increase $label", onUp)
    }
}

// ---------------------------------------------------------------- Stopwatch

@Composable
private fun StopwatchPane(vm: StopwatchViewModel, onSend: (String, ClockFormat.RibbonValues) -> Unit) {
    val sw by vm.state.collectAsStateWithLifecycle()
    val now by rememberElapsedNow(sw.isRunning, 30L)
    val elapsed = sw.elapsed(now)

    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.height(24.dp))
        StopwatchReadout(elapsed, sw.isRunning, Modifier.fillMaxWidth())
        Spacer(Modifier.height(32.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            if (sw.isRunning) C3PillButton("LAP", vm::lap, Modifier.weight(1f))
            else C3PillButton("RESET", vm::reset, Modifier.weight(1f))
            C3PillButton(if (sw.isRunning) "PAUSE" else "START", vm::toggle, Modifier.weight(1f), filled = true)
        }
        if (elapsed > 0) {
            Spacer(Modifier.height(12.dp))
            C3PillButton("SEND TO RIBBON", { onSend("STOPWATCH", ClockFormat.ribbonValues(elapsed)) }, Modifier.fillMaxWidth())
        }
        if (sw.laps.isNotEmpty()) {
            Spacer(Modifier.height(16.dp))
            DotDivider()
            Spacer(Modifier.height(8.dp))
            LapList(sw)
        }
    }
}

// ---------------------------------------------------------------- Timer

private val PRESETS = listOf("5m" to 5 * 60_000L, "15m" to 15 * 60_000L, "25m" to 25 * 60_000L, "45m" to 45 * 60_000L, "1h" to 60 * 60_000L)

@Composable
private fun TimerPane(vm: TimerViewModel, onSend: (String, ClockFormat.RibbonValues) -> Unit) {
    val engine by vm.engineState.collectAsStateWithLifecycle()
    val setMs by vm.setMs.collectAsStateWithLifecycle()
    val state = engine
    val running = state is TimerState.Running
    val now by rememberElapsedNow(running, 100L)
    val requestNotifications = rememberNotificationPermissionRequest()

    val idle = state === TimerState.Idle
    val remaining = if (idle) setMs else TimerLogic.remaining(state, now)
    val label = when (state) {
        TimerState.Idle -> "SET"
        is TimerState.Running -> "RUNNING"
        is TimerState.Paused -> "PAUSED"
        is TimerState.Finished -> "DONE"
    }

    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        RingReadout(
            progress = TimerLogic.progress(state, now),
            active = running,
            animateProgress = true,
            primary = ClockFormat.timer(remaining),
            secondary = label,
            modifier = Modifier.widthIn(max = 260.dp).fillMaxWidth(),
        )
        Spacer(Modifier.height(20.dp))

        if (idle) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                PRESETS.forEach { (text, ms) ->
                    C3PillButton(text, { vm.setPreset(ms) }, Modifier.weight(1f), filled = setMs == ms)
                }
            }
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(32.dp)) {
                StepperColumn("MIN", (setMs / 60_000L).toString().padStart(2, '0'), { vm.nudge(60_000L) }, { vm.nudge(-60_000L) })
                StepperColumn("SEC", ((setMs / 1000L) % 60L).toString().padStart(2, '0'), { vm.nudge(1_000L) }, { vm.nudge(-1_000L) })
            }
            Spacer(Modifier.height(20.dp))
            C3PillButton("START", { requestNotifications(); vm.start() }, Modifier.fillMaxWidth(), filled = true)
        } else {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                C3PillButton("RESET", vm::reset, Modifier.weight(1f))
                when (state) {
                    is TimerState.Running -> C3PillButton("PAUSE", vm::pause, Modifier.weight(1f), filled = true)
                    is TimerState.Paused -> C3PillButton("RESUME", vm::resume, Modifier.weight(1f), filled = true)
                    else -> Unit
                }
            }
            if (state is TimerState.Paused || state is TimerState.Finished) {
                Spacer(Modifier.height(12.dp))
                val elapsed = TimerLogic.elapsed(state, now)
                C3PillButton("SEND TO RIBBON", { onSend("TIMER", ClockFormat.ribbonValues(elapsed)) }, Modifier.fillMaxWidth())
            }
        }
    }
}

// ---------------------------------------------------------------- Alarm

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AlarmPane(vm: AlarmViewModel) {
    val c = C3.colors
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val alarms by vm.alarms.collectAsStateWithLifecycle()
    var sheet by remember { mutableStateOf<AlarmEntity?>(null) }
    var exactOk by remember { mutableStateOf(vm.canScheduleExact()) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { exactOk = vm.canScheduleExact() }
    val requestNotifications = rememberNotificationPermissionRequest()
    val selection = rememberSelection<Long>()
    var deleting by remember { mutableStateOf(setOf<Long>()) }

    LaunchedEffect(alarms) {
        selection.retainOnly(alarms.map { it.id })
        deleting = deleting.filter { id -> alarms.any { it.id == id } }.toSet()
    }
    BackHandler(enabled = selection.active) { selection.clear() }

    /** Plays the exit animation, then deletes (and un-schedules) the alarms. */
    fun deleteAlarms(ids: List<Long>) {
        if (ids.isEmpty()) return
        deleting = deleting + ids
        selection.clear()
        scope.launch {
            delay(340)
            vm.deleteMany(ids)
        }
    }

    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (!exactOk) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .c3Card()
                    .clickable {
                        if (Build.VERSION.SDK_INT >= 31) {
                            context.startActivity(
                                Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:${context.packageName}")),
                            )
                        }
                    }
                    .padding(16.dp),
            ) {
                Text("EXACT ALARMS OFF", style = MaterialTheme.typography.labelMedium, color = c.text)
                Text(
                    "Tap to allow exact alarms, otherwise they may fire a few minutes late.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.muted,
                )
            }
        }

        AnimatedContent(
            targetState = selection.active,
            transitionSpec = {
                fadeIn(tween(220, delayMillis = 60)) togetherWith fadeOut(tween(140)) using
                    SizeTransform(clip = false) { _, _ -> tween(240, easing = FastOutSlowInEasing) }
            },
            label = "alarmHeader",
        ) { selecting ->
            if (selecting) {
                SelectionBar(
                    count = selection.count,
                    total = alarms.size,
                    onSelectAll = { selection.selectAll(alarms.map { it.id }) },
                    onDelete = { deleteAlarms(selection.keys.toList()) },
                    onCancel = { selection.clear() },
                )
            } else {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("ALARMS", style = MaterialTheme.typography.labelSmall, color = c.muted)
                    C3PillButton("+ NEW", { requestNotifications(); sheet = AlarmEntity(hour = 7, minute = 0) })
                }
            }
        }

        if (alarms.isEmpty()) {
            Box(Modifier.fillMaxWidth().c3Card().padding(24.dp), contentAlignment = Alignment.Center) {
                Text("NO ALARMS · TAP + NEW", style = MaterialTheme.typography.labelMedium, color = c.muted)
            }
        } else {
            alarms.forEachIndexed { index, alarm ->
                key(alarm.id) {
                    AppearAnimated(index, visible = alarm.id !in deleting) {
                        val selected = selection.isSelected(alarm.id)
                        val source = remember { MutableInteractionSource() }
                        Box(Modifier.fillMaxWidth()) {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .selectableCard(selected)
                                .combinedClickable(
                                    interactionSource = source,
                                    indication = null,
                                    onClick = { if (selection.active) selection.toggle(alarm.id) else sheet = alarm },
                                    onLongClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        selection.start(alarm.id)
                                    },
                                )
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    ClockFormat.clock(alarm.hour, alarm.minute),
                                    style = MaterialTheme.typography.displayMedium,
                                    color = if (alarm.enabled) c.text else c.muted,
                                )
                                Text(AlarmTime.daysSummary(alarm.daysMask), style = MaterialTheme.typography.labelSmall, color = c.muted)
                            }
                            // fades out in place while the check badge fades in over the same spot
                            AnimatedVisibility(
                                visible = !selection.active,
                                enter = fadeIn(tween(220)),
                                exit = fadeOut(tween(160)),
                            ) {
                                C3Switch(alarm.enabled) { vm.setEnabled(alarm, it) }
                            }
                        }
                        SelectionBadge(selection.active, selected, Modifier.align(Alignment.CenterEnd).padding(end = 16.dp))
                        }
                    }
                }
            }
        }
    }

    sheet?.let { current ->
        AlarmSheet(
            initial = current,
            onSave = { vm.save(it); sheet = null },
            onDelete = if (current.id != 0L) ({ deleteAlarms(listOf(current.id)); sheet = null }) else null,
            onDismiss = { sheet = null },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
private fun AlarmSheet(initial: AlarmEntity, onSave: (AlarmEntity) -> Unit, onDelete: (() -> Unit)?, onDismiss: () -> Unit) {
    val c = C3.colors
    var hour by remember(initial) { mutableStateOf(initial.hour) }
    var minute by remember(initial) { mutableStateOf(initial.minute) }
    var mask by remember(initial) { mutableStateOf(initial.daysMask) }
    val dayLabels = listOf("M", "T", "W", "T", "F", "S", "S")

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = c.card) {
        Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 20.dp, vertical = 8.dp)) {
            Text(if (initial.id == 0L) "NEW ALARM" else "EDIT ALARM", style = MaterialTheme.typography.headlineSmall, color = c.text)
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                StepperColumn("HR", "%02d".format(hour), { hour = (hour + 1) % 24 }, { hour = (hour + 23) % 24 })
                Text(":", style = MaterialTheme.typography.displayMedium, color = c.muted, modifier = Modifier.padding(horizontal = 16.dp))
                StepperColumn("MIN", "%02d".format(minute), { minute = (minute + 1) % 60 }, { minute = (minute + 59) % 60 })
            }
            Spacer(Modifier.height(16.dp))
            DotDivider()
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                dayLabels.forEachIndexed { i, d ->
                    val on = (mask and (1 shl i)) != 0
                    Box(
                        Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(if (on) c.text else c.card, CircleShape)
                            .border(1.dp, if (on) c.text else c.border, CircleShape)
                            .clickable { mask = mask xor (1 shl i) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(d, style = MaterialTheme.typography.labelMedium, color = if (on) c.canvas else c.muted)
                    }
                }
            }
            Text(
                AlarmTime.daysSummary(mask),
                style = MaterialTheme.typography.labelSmall,
                color = c.muted,
                modifier = Modifier.padding(top = 8.dp),
            )
            Spacer(Modifier.height(20.dp))
            Row(Modifier.fillMaxWidth().padding(bottom = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (onDelete != null) C3PillButton("DELETE", onDelete, Modifier.weight(1f))
                C3PillButton(
                    "SAVE",
                    { onSave(initial.copy(hour = hour, minute = minute, daysMask = mask, enabled = true)) },
                    Modifier.weight(1f),
                    filled = true,
                )
            }
        }
    }
}
