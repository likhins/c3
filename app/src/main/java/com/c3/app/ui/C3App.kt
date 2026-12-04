package com.c3.app.ui

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.plus
import androidx.navigation.NavBackStackEntry
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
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
import com.c3.app.ui.components.DotDivider
import com.c3.app.ui.screens.CalendarScreen
import com.c3.app.ui.screens.CalculatorScreen
import com.c3.app.ui.screens.ClockScreen
import com.c3.app.ui.screens.EventSheet
import com.c3.app.ui.theme.C3
import java.time.LocalDate
import java.time.LocalTime

private const val CLOCK_TAB_TIMER = 2

private fun tabIndex(route: String?) = Destination.entries.indexOfFirst { it.route == route }

private fun AnimatedContentTransitionScope<NavBackStackEntry>.forward(): Boolean =
    tabIndex(targetState.destination.route) >= tabIndex(initialState.destination.route)

/** Tabs slide in the direction of travel with a soft fade (premium, but quick). */
private fun AnimatedContentTransitionScope<NavBackStackEntry>.tabEnter(): EnterTransition {
    val dir = if (forward()) AnimatedContentTransitionScope.SlideDirection.Start else AnimatedContentTransitionScope.SlideDirection.End
    return slideIntoContainer(dir, tween(300, easing = FastOutSlowInEasing)) { it / 6 } + fadeIn(tween(240))
}

private fun AnimatedContentTransitionScope<NavBackStackEntry>.tabExit(): ExitTransition {
    val dir = if (forward()) AnimatedContentTransitionScope.SlideDirection.Start else AnimatedContentTransitionScope.SlideDirection.End
    return slideOutOfContainer(dir, tween(300, easing = FastOutSlowInEasing)) { it / 6 } + fadeOut(tween(160))
}

@Composable
fun C3App(launchTarget: String? = null, onLaunchTargetConsumed: () -> Unit = {}) {
    val c = C3.colors
    val nav = rememberNavController()
    // Shared VMs. The app has a single navigation graph, so activity scope has the same lifetime
    // as "scoped to the main graph" and lets the ribbon (outside the NavHost) share them.
    val vm: ScratchpadViewModel = viewModel()
    val calcVm: CalculatorViewModel = viewModel()
    val stopwatchVm: StopwatchViewModel = viewModel()
    val timerVm: TimerViewModel = viewModel()
    val alarmVm: AlarmViewModel = viewModel()
    val clockTabVm: ClockTabViewModel = viewModel()
    val calendarVm: CalendarViewModel = viewModel()

    val state by vm.state.collectAsStateWithLifecycle()
    var showDebug by remember { mutableStateOf(false) }
    var chipMenu by remember { mutableStateOf<ScratchpadChip?>(null) }
    var scheduleDraft by remember { mutableStateOf<EventEntity?>(null) }
    val route = nav.currentBackStackEntryAsState().value?.destination?.route

    val navigateTo: (Destination) -> Unit = { d ->
        nav.navigate(d.route) {
            popUpTo(nav.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }
    val insertChip: (ScratchpadChip) -> Unit = { chip ->
        calcVm.insertChip(chip)
        if (route != Destination.CALC.route) navigateTo(Destination.CALC)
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

    Scaffold(
        containerColor = c.canvas,
        contentWindowInsets = WindowInsets(0),
        topBar = {
            Column(Modifier.statusBarsPadding().padding(horizontal = 16.dp)) {
                C3Header(onLogoLongPress = { showDebug = true })
                ScratchpadRibbon(
                    state = state,
                    onChipClick = insertChip,
                    onChipLongPress = { chipMenu = it },
                    onRibbonLongPress = { showDebug = true },
                )
                Spacer(Modifier.height(12.dp))
                DotDivider()
            }
        },
        bottomBar = { C3BottomBar(current = route, onSelect = navigateTo) },
    ) { inner ->
        NavHost(
            navController = nav,
            startDestination = Destination.CALC.route,
            modifier = Modifier.padding(inner),
            enterTransition = { tabEnter() },
            exitTransition = { tabExit() },
            popEnterTransition = { tabEnter() },
            popExitTransition = { tabExit() },
        ) {
            composable(Destination.CALC.route) {
                CalculatorScreen(calcVm) { value, unit -> vm.addChip("RESULT", value, unit) }
            }
            composable(Destination.CAL.route) {
                CalendarScreen(
                    vm = calendarVm,
                    // Calendar -> Clock: preload the timer with the event's exact duration and open it.
                    onLaunchTimer = { e ->
                        timerVm.prepare(e.durationMinutes * 60_000L)
                        clockTabVm.select(CLOCK_TAB_TIMER)
                        navigateTo(Destination.CLOCK)
                    },
                    // Calendar -> Scratchpad: pin the event's hours.
                    onPinHours = { e ->
                        vm.addChip(CalendarMath.chipLabel(e.title), CalendarMath.hours(e.durationMinutes), ChipUnit.HOURS)
                    },
                )
            }
            composable(Destination.CLOCK.route) {
                ClockScreen(stopwatchVm, timerVm, alarmVm, clockTabVm) { label, values ->
                    vm.addChip(label, values.hours, ChipUnit.HOURS)
                    vm.addChip(label, values.minutes, ChipUnit.MINUTES)
                }
            }
        }
    }

    if (showDebug) DebugSheet(vm, state.chips.size) { showDebug = false }

    chipMenu?.let { chip ->
        val minutes = CalendarMath.blockMinutes(chip.numericValue, chip.unit)
        ChipActionsSheet(
            chip = chip,
            onInsert = { insertChip(chip); chipMenu = null },
            // Calculator -> Calendar: only hour/minute chips can become a block.
            onSchedule = if (minutes != null) ({
                scheduleDraft = EventEntity(
                    title = chip.label.trim().ifBlank { "BLOCK" },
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
