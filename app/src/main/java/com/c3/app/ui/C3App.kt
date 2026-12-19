package com.c3.app.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.c3.app.LaunchTargets
import com.c3.app.calc.CalculatorViewModel
import com.c3.app.calendar.CalendarMath
import com.c3.app.calendar.CalendarViewModel
import com.c3.app.calendar.EventEntity
import com.c3.app.clock.AlarmViewModel
import com.c3.app.clock.ClockTabViewModel
import com.c3.app.clock.StopwatchViewModel
import com.c3.app.clock.TimerViewModel
import com.c3.app.scratchpad.ChipUnit
import com.c3.app.scratchpad.ScratchpadChip
import com.c3.app.scratchpad.ScratchpadRibbon
import com.c3.app.scratchpad.ScratchpadViewModel
import com.c3.app.ui.components.C3BottomBar
import com.c3.app.ui.components.C3Header
import com.c3.app.ui.components.C3Logo
import com.c3.app.ui.components.C3NavRail
import com.c3.app.ui.components.DotDivider
import com.c3.app.ui.screens.CalculatorScreen
import com.c3.app.ui.screens.CalendarScreen
import com.c3.app.ui.screens.ClockScreen
import com.c3.app.ui.screens.EventSheet
import com.c3.app.ui.screens.SnakeScreen
import com.c3.app.ui.theme.C3
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import kotlin.math.abs
import kotlin.math.absoluteValue

private const val CLOCK_TAB_TIMER = 2
private const val TAB_COUNT = 3

/** How far (as a fraction of the height) the content travels during a side-rail tab switch. */
private const val RAIL_TRAVEL = 0.28f

/** Page 0 of the looping pager sits at a multiple of 3, so page % 3 is the tab (Calc, Cal, Clock). */
private const val START_PAGE = (Int.MAX_VALUE / 2 / TAB_COUNT) * TAB_COUNT

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Composable
fun C3App(launchTarget: String? = null, onLaunchTargetConsumed: () -> Unit = {}) {
    val c = C3.colors
    // Shared VMs. The app has a single screen stack, so activity scope lets the ribbon (outside the
    // pager) share them with every tab.
    val vm: ScratchpadViewModel = viewModel()
    val calcVm: CalculatorViewModel = viewModel()
    val stopwatchVm: StopwatchViewModel = viewModel()
    val timerVm: TimerViewModel = viewModel()
    val alarmVm: AlarmViewModel = viewModel()
    val clockTabVm: ClockTabViewModel = viewModel()
    val calendarVm: CalendarViewModel = viewModel()

    val state by vm.state.collectAsStateWithLifecycle()
    var chipMenu by remember { mutableStateOf<ScratchpadChip?>(null) }
    var scheduleDraft by remember { mutableStateOf<EventEntity?>(null) }
    var showSnake by rememberSaveable { mutableStateOf(false) }
    var sciLock by rememberSaveable { mutableStateOf(false) }
    val landscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val activity = LocalContext.current.findActivity()
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current

    // Swipe sideways between Calc -> Cal -> Clock and around again, in both directions.
    val pagerState = rememberPagerState(initialPage = START_PAGE) { Int.MAX_VALUE }
    val route = Destination.entries[Math.floorMod(pagerState.currentPage, TAB_COUNT)].route

    val navigateTo: (Destination) -> Unit = { d ->
        scope.launch {
            val current = Math.floorMod(pagerState.currentPage, TAB_COUNT)
            val diff = Math.floorMod(d.ordinal - current, TAB_COUNT)
            if (diff != 0) pagerState.animateScrollToPage(pagerState.currentPage + if (diff == 1) 1 else -1)
        }
    }
    // Tabs picked on the side rail (landscape) switch with a vertical slide: the content eases out and away,
    // the pager jumps to the new tab, and the new content eases in from the other side.
    val railSlide = remember { Animatable(0f) }
    var railJob by remember { mutableStateOf<Job?>(null) }
    val navigateFromRail: (Destination) -> Unit = { d ->
        val current = Math.floorMod(pagerState.currentPage, TAB_COUNT)
        val diff = Math.floorMod(d.ordinal - current, TAB_COUNT)
        if (diff != 0) {
            railJob?.cancel()
            // down the rail = content slides up; up the rail = content slides down
            val dir = if (d.ordinal > current) 1f else -1f
            railJob = scope.launch {
                railSlide.animateTo(-dir * RAIL_TRAVEL, tween(170, easing = FastOutSlowInEasing))
                pagerState.scrollToPage(pagerState.currentPage + if (diff == 1) 1 else -1)
                railSlide.snapTo(dir * RAIL_TRAVEL)
                railSlide.animateTo(0f, tween(260, easing = FastOutSlowInEasing))
            }
        }
    }
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }.drop(1).collect {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    // STD / SCI switch: in portrait it locks the screen to landscape (scientific keypad);
    // in landscape it rotates back to portrait and then hands rotation back to the sensor.
    val toggleOrientation: () -> Unit = {
        if (landscape) {
            sciLock = false
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            scope.launch {
                delay(900)
                activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            }
        } else {
            sciLock = true
        }
    }
    LaunchedEffect(sciLock) {
        if (sciLock) activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
    }
    // The landscape lock belongs to the calculator: leaving it releases rotation.
    LaunchedEffect(route) {
        if (sciLock && route != Destination.CALC.route) {
            sciLock = false
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    // Widget quick-launch buttons deep-link here.
    LaunchedEffect(launchTarget) {
        when (launchTarget) {
            LaunchTargets.CALC -> navigateTo(Destination.CALC)
            LaunchTargets.CAL -> navigateTo(Destination.CAL)
            LaunchTargets.TIMER -> { clockTabVm.select(CLOCK_TAB_TIMER); navigateTo(Destination.CLOCK) }
            LaunchTargets.ALARM -> { clockTabVm.select(0); navigateTo(Destination.CLOCK) }
            else -> return@LaunchedEffect
        }
        onLaunchTargetConsumed()
    }

    Box(Modifier.fillMaxSize().background(c.canvas)) {
        Row(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)),
        ) {
            if (landscape) C3NavRail(current = route, onSelect = navigateFromRail)
            Scaffold(
                modifier = Modifier.weight(1f),
                containerColor = c.canvas,
                contentWindowInsets = WindowInsets(0),
                topBar = {
                    if (landscape) {
                        Row(
                            Modifier.statusBarsPadding().padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            C3Logo(onLongPress = { showSnake = true }, fontSizeSp = 28)
                            ScratchpadRibbon(
                                state = state,
                                onChipClick = { chipMenu = it },
                                onChipLongPress = { chipMenu = it },
                                modifier = Modifier.weight(1f),
                                compact = true,
                            )
                        }
                    } else {
                        Column(Modifier.statusBarsPadding().padding(horizontal = 16.dp)) {
                            C3Header(onLogoLongPress = { showSnake = true })
                            ScratchpadRibbon(
                                state = state,
                                onChipClick = { chipMenu = it },
                                onChipLongPress = { chipMenu = it },
                            )
                            Spacer(Modifier.height(12.dp))
                            DotDivider()
                        }
                    }
                },
                bottomBar = { if (!landscape) C3BottomBar(current = route, onSelect = navigateTo) },
            ) { inner ->
                val pageContent: @Composable (Int) -> Unit = { page ->
                    // pages fade and shrink slightly as they slide away (read at layer time: no recomposition per frame)
                    Box(
                        Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                val away = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction)
                                    .absoluteValue.coerceIn(0f, 1f)
                                alpha = 1f - 0.35f * away
                                val s = 1f - 0.04f * away
                                scaleX = s
                                scaleY = s
                            },
                    ) {
                        when (Math.floorMod(page, TAB_COUNT)) {
                            0 -> CalculatorScreen(
                                vm = calcVm,
                                onPin = { value -> vm.addChip("RESULT", value, ChipUnit.NUMBER) },
                                onToggleOrientation = toggleOrientation,
                            )
                            1 -> CalendarScreen(
                                vm = calendarVm,
                                // Calendar -> Clock: preload the timer with the event's exact duration and open it.
                                onLaunchTimer = { e ->
                                    timerVm.prepare(e.durationMinutes * 60_000L)
                                    clockTabVm.select(CLOCK_TAB_TIMER)
                                    navigateTo(Destination.CLOCK)
                                },
                                // Calendar -> Scratchpad: pin the event's hours (short label on the chip, full title kept,
                                // and a link back to the event so deleting it unpins the chip).
                                onPinHours = { e ->
                                    vm.addChip(
                                        CalendarMath.chipLabel(e.title),
                                        CalendarMath.hours(e.durationMinutes),
                                        ChipUnit.HOURS,
                                        fullLabel = e.title,
                                        sourceId = "event:${e.id}",
                                    )
                                },
                                onEventsDeleted = { ids -> vm.removeChipsBySource(ids.map { "event:$it" }) },
                            )
                            else -> ClockScreen(stopwatchVm, timerVm, alarmVm, clockTabVm) { label, values ->
                                vm.addChip(label, values.hours, ChipUnit.HOURS)
                            }
                        }
                    }
                }
                val pagerModifier = Modifier
                    .padding(inner)
                    .then(if (landscape) Modifier.navigationBarsPadding() else Modifier)
                // Swipe sideways between tabs in portrait and landscape. (The side rail uses the vertical slide above.)
                HorizontalPager(
                    state = pagerState,
                    modifier = pagerModifier.graphicsLayer {
                        translationY = railSlide.value * size.height
                        alpha = 1f - (abs(railSlide.value) / RAIL_TRAVEL).coerceIn(0f, 1f)
                    },
                    beyondViewportPageCount = 1,
                ) { pageContent(it) }
            }
        }

        // Easter egg: long-press the c³ logo.
        AnimatedVisibility(
            visible = showSnake,
            enter = fadeIn(tween(250)) + scaleIn(tween(250), initialScale = 0.92f),
            exit = fadeOut(tween(200)) + scaleOut(tween(200), targetScale = 0.96f),
        ) {
            SnakeScreen(onExit = { showSnake = false })
        }
    }

    chipMenu?.let { chip ->
        val minutes = CalendarMath.blockMinutes(chip.numericValue, chip.unit)
        ChipNoteSheet(
            chip = chip,
            onRename = { vm.renameChip(chip.id, it) },
            // Chip -> Calendar: only hour/minute chips can become a block.
            onSchedule = if (minutes != null) ({
                scheduleDraft = EventEntity(
                    title = chip.fullTitle().trim().ifBlank { "BLOCK" },
                    date = calendarVm.selectedDate.value.toString(),
                    startMinutes = ((LocalTime.now().hour + 1) % 24) * 60,
                    durationMinutes = minutes,
                )
                chipMenu = null
            }) else null,
            onRemove = { vm.removeChip(chip.id); chipMenu = null },
            onDismiss = { chipMenu = null },
        )
    }

    scheduleDraft?.let { draft ->
        EventSheet(
            initial = draft,
            heading = "SCHEDULE BLOCK",
            onSave = {
                calendarVm.save(it)
                calendarVm.select(LocalDate.parse(it.date))
                scheduleDraft = null
                navigateTo(Destination.CAL)
            },
            onDelete = null,
            onDismiss = { scheduleDraft = null },
        )
    }
}
