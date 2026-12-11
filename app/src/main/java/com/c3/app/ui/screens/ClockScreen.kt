package com.c3.app.ui.screens

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.SystemClock
import android.provider.Settings
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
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
import com.c3.app.ui.components.SelectionBar
import com.c3.app.ui.components.SelectionLeading
import com.c3.app.ui.components.rememberSelection
import com.c3.app.ui.components.selectableCard
import kotlinx.coroutines.launch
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
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        C3Segmented(listOf("ALARM", "STOPWATCH", "TIMER"), tab, { tabVm.select(it) }, Modifier.fillMaxWidth())
        Spacer(Modifier.height(20.dp))
        when (tab) {
            0 -> AlarmPane(alarmVm)
            1 -> StopwatchPane(stopwatchVm, onSendToRibbon)
            else -> TimerPane(timerVm, onSendToRibbon)
        }
    }
}

// ---------------------------------------------------------------- Stopwatch

@Composable
private fun StopwatchPane(vm: StopwatchViewModel, onSend: (String, ClockFormat.RibbonValues) -> Unit) {
    val c = C3.colors
    val sw by vm.state.collectAsStateWithLifecycle()
    val now by rememberElapsedNow(sw.isRunning, 30L)
    val elapsed = sw.elapsed(now)

    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        RingReadout(
            progress = (elapsed % 60_000L) / 60_000f,
            active = sw.isRunning,
            primary = ClockFormat.stopwatch(elapsed),
            secondary = if (sw.isRunning) "RUNNING" else if (elapsed > 0) "PAUSED" else "READY",
            modifier = Modifier.widthIn(max = 260.dp).fillMaxWidth(),
        )
        Spacer(Modifier.height(20.dp))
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
            val splits = sw.splits()
            sw.laps.indices.reversed().forEach { i ->
                Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("LAP %02d".format(i + 1), style = MaterialTheme.typography.labelMedium, color = c.muted)
                    Text(ClockFormat.stopwatch(splits[i]), style = MaterialTheme.typography.labelLarge, color = c.text)
                    Text(ClockFormat.stopwatch(sw.laps[i]), style = MaterialTheme.typography.labelMedium, color = c.muted)
                }
            }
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
            transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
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
                            SelectionLeading(selection.active, selected)
                            Column(Modifier.weight(1f)) {
                                Text(
                                    ClockFormat.clock(alarm.hour, alarm.minute),
                                    style = MaterialTheme.typography.displayMedium,
                                    color = if (alarm.enabled) c.text else c.muted,
                                )
                                Text(AlarmTime.daysSummary(alarm.daysMask), style = MaterialTheme.typography.labelSmall, color = c.muted)
                            }
                            AnimatedVisibility(visible = !selection.active) {
                                C3Switch(alarm.enabled) { vm.setEnabled(alarm, it) }
                            }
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
