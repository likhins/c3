package com.c3.app.ui

import androidx.compose.animation.core.tween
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
import com.c3.app.calc.CalculatorViewModel
import com.c3.app.clock.AlarmViewModel
import com.c3.app.clock.StopwatchViewModel
import com.c3.app.clock.TimerViewModel
import com.c3.app.scratchpad.ChipUnit
import com.c3.app.scratchpad.ScratchpadRibbon
import com.c3.app.scratchpad.ScratchpadViewModel
import com.c3.app.ui.components.C3BottomBar
import com.c3.app.ui.components.C3Header
import com.c3.app.ui.components.DotDivider
import com.c3.app.ui.screens.CalculatorScreen
import com.c3.app.ui.screens.ClockScreen
import com.c3.app.ui.screens.PlaceholderScreen
import com.c3.app.ui.theme.C3

@Composable
fun C3App() {
    val c = C3.colors
    val nav = rememberNavController()
    // Shared VMs. The app has a single navigation graph, so activity scope has the same lifetime
    // as "scoped to the main graph" and lets the ribbon (outside the NavHost) share them.
    val vm: ScratchpadViewModel = viewModel()
    val calcVm: CalculatorViewModel = viewModel()
    val stopwatchVm: StopwatchViewModel = viewModel()
    val timerVm: TimerViewModel = viewModel()
    val alarmVm: AlarmViewModel = viewModel()
    val state by vm.state.collectAsStateWithLifecycle()
    var showDebug by remember { mutableStateOf(false) }
    val route = nav.currentBackStackEntryAsState().value?.destination?.route

    val navigateTo: (Destination) -> Unit = { d ->
        nav.navigate(d.route) {
            popUpTo(nav.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        containerColor = c.canvas,
        contentWindowInsets = WindowInsets(0),
        topBar = {
            Column(Modifier.statusBarsPadding().padding(horizontal = 16.dp)) {
                C3Header(onLogoLongPress = { showDebug = true })
                ScratchpadRibbon(
                    state = state,
                    onChipClick = { chip ->
                        calcVm.insertChip(chip)
                        if (route != Destination.CALC.route) navigateTo(Destination.CALC)
                    },
                    onChipLongPress = vm::removeChip,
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
            enterTransition = { fadeIn(tween(150)) },
            exitTransition = { fadeOut(tween(100)) },
            popEnterTransition = { fadeIn(tween(150)) },
            popExitTransition = { fadeOut(tween(100)) },
        ) {
            composable(Destination.CALC.route) {
                CalculatorScreen(calcVm) { value, unit -> vm.addChip("RESULT", value, unit) }
            }
            composable(Destination.CAL.route) {
                PlaceholderScreen("CAL", "PHASE 4", "Monthly grid and time-blocked agenda land here.")
            }
            composable(Destination.CLOCK.route) {
                ClockScreen(stopwatchVm, timerVm, alarmVm) { label, values ->
                    vm.addChip(label, values.hours, ChipUnit.HOURS)
                    vm.addChip(label, values.minutes, ChipUnit.MINUTES)
                }
            }
        }
    }

    if (showDebug) DebugSheet(vm, state.chips.size) { showDebug = false }
}
