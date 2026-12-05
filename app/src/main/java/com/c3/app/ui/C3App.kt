package com.c3.app.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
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
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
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
import com.c3.app.ui.components.C3Logo
import com.c3.app.ui.components.C3NavRail
import com.c3.app.ui.components.DotDivider
import com.c3.app.ui.screens.CalculatorScreen
import com.c3.app.ui.screens.CalendarScreen
import com.c3.app.ui.screens.ClockScreen
import com.c3.app.ui.screens.EventSheet
import com.c3.app.ui.screens.SnakeScreen
import com.c3.app.ui.theme.C3
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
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

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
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
    var chipMenu by remember { mutableStateOf<ScratchpadChip?>(null) }
    var scheduleDraft by remember { mutableStateOf<EventEntity?>(null) }
    var showSnake by rememberSaveable { mutableStateOf(false) }
    var sciLock by rememberSaveable { mutableStateOf(false) }
    val route = nav.currentBackStackEntryAsState().value?.destination?.route
    val landscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val activity = LocalContext.current.findActivity()
    val scope = rememberCoroutineScope()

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

    // SCI / PORTRAIT button: in portrait it locks the screen to landscape (scientific keypad);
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
        if (sciLock && route != null && route != Destination.CALC.route) {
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
            if (landscape) C3NavRail(current = route, onSelect = navigateTo)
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
                                onChipClick = insertChip,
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
                                onChipClick = insertChip,
                                onChipLongPress = { chipMenu = it },
                            )
                            Spacer(Modifier.height(12.dp))
                            DotDivider()
                        }
                    }
                },
                bottomBar = { if (!landscape) C3BottomBar(current = route, onSelect = navigateTo) },
            ) { inner ->
                NavHost(
                    navController = nav,
                    startDestination = Destination.CALC.route,
                    modifier = Modifier
                        .padding(inner)
                        .then(if (landscape) Modifier.navigationBarsPadding() else Modifier),
                    enterTransition = { tabEnter() },
                    exitTransition = { tabExit() },
                    popEnterTransition = { tabEnter() },
                    popExitTransition = { tabExit() },
                ) {
                    composable(Destination.CALC.route) {
                        CalculatorScreen(
                            vm = calcVm,
                            onPin = { value, unit -> vm.addChip("RESULT", value, unit) },
                            onToggleOrientation = toggleOrientation,
                        )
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
                            // Calendar -> Scratchpad: pin the event's hours (short label on the chip, full title kept).
                            onPinHours = { e ->
                                vm.addChip(
                                    CalendarMath.chipLabel(e.title),
                                    CalendarMath.hours(e.durationMinutes),
                                    ChipUnit.HOURS,
                                    fullLabel = e.title,
                                )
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
        ChipActionsSheet(
            chip = chip,
            onInsert = { insertChip(chip); chipMenu = null },
            // Calculator -> Calendar: only hour/minute chips can become a block.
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
