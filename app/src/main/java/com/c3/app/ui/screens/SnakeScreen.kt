package com.c3.app.ui.screens

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PointMode
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.c3.app.game.Dir
import com.c3.app.game.Point
import com.c3.app.game.Snake
import com.c3.app.ui.components.C3PillButton
import com.c3.app.ui.theme.C3
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.abs
import kotlin.random.Random

private enum class Phase { READY, RUNNING, PAUSED, OVER }

/**
 * Easter egg (long-press the c³ logo): a minimalist dot-matrix Snake with classic wrap-around edges.
 * Swipe to steer, tap to start/pause. The header shows the start hint first and the best score once playing.
 */
@Composable
fun SnakeScreen(onExit: () -> Unit) {
    val c = C3.colors
    val ctx = LocalContext.current
    val prefs = remember { ctx.getSharedPreferences("c3_snake", Context.MODE_PRIVATE) }
    var best by remember { mutableIntStateOf(prefs.getInt("best", 0)) }
    var score by remember { mutableIntStateOf(0) }
    var phase by remember { mutableStateOf(Phase.READY) }
    BackHandler(onBack = onExit)

    Column(
        Modifier
            .fillMaxSize()
            .background(c.canvas)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {} // swallow touches
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp),
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("SNAKE", style = MaterialTheme.typography.labelSmall, color = c.muted)
                Text("%03d".format(Locale.ROOT, score), style = MaterialTheme.typography.displayMedium, color = c.text)
            }
            AnimatedContent(
                targetState = phase == Phase.READY,
                transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(160)) },
                label = "hintOrBest",
            ) { ready ->
                Column(horizontalAlignment = Alignment.End) {
                    if (ready) {
                        Text("TAP TO START", style = MaterialTheme.typography.labelLarge, color = c.text)
                        Text("SWIPE TO STEER", style = MaterialTheme.typography.labelSmall, color = c.muted)
                    } else {
                        Text("BEST", style = MaterialTheme.typography.labelSmall, color = c.muted)
                        Text("%03d".format(Locale.ROOT, best), style = MaterialTheme.typography.headlineSmall, color = c.muted)
                    }
                }
            }
            C3PillButton("EXIT", onExit)
        }
        Spacer(Modifier.height(12.dp))
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
            val cols = (maxWidth / 22.dp).toInt().coerceIn(8, 40)
            val rows = (maxHeight / 22.dp).toInt().coerceIn(8, 60)
            SnakeField(
                cols = cols,
                rows = rows,
                onScore = { score = it },
                onPhase = { phase = it },
                onGameOver = { s ->
                    if (s > best) {
                        best = s
                        prefs.edit().putInt("best", s).apply()
                    }
                },
            )
        }
    }
}

@Composable
private fun SnakeField(cols: Int, rows: Int, onScore: (Int) -> Unit, onPhase: (Phase) -> Unit, onGameOver: (Int) -> Unit) {
    val c = C3.colors
    val haptic = LocalHapticFeedback.current
    val random = remember { Random(System.nanoTime()) }
    var state by remember(cols, rows) { mutableStateOf(Snake.initial(cols, rows, random)) }
    var phase by remember(cols, rows) { mutableStateOf(Phase.READY) }
    LaunchedEffect(cols, rows) { onScore(0) }
    LaunchedEffect(phase) { onPhase(phase) }

    val pulse by rememberInfiniteTransition(label = "food").animateFloat(
        initialValue = 0.75f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(650), RepeatMode.Reverse),
        label = "foodPulse",
    )

    LaunchedEffect(phase, cols, rows) {
        while (phase == Phase.RUNNING) {
            delay(Snake.tickMillis(state.score))
            val prev = state
            val next = Snake.step(prev, random)
            state = next
            if (next.score != prev.score) {
                onScore(next.score)
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
            if (!next.alive) {
                phase = Phase.OVER
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onGameOver(next.score)
            }
        }
    }

    val grid = c.border
    val snakeColor = c.text
    val food = c.accent

    Box(
        Modifier
            .fillMaxSize()
            .border(1.dp, c.border, RoundedCornerShape(16.dp))
            .pointerInput(cols, rows) {
                detectTapGestures(onTap = {
                    when (phase) {
                        Phase.READY, Phase.PAUSED -> phase = Phase.RUNNING
                        Phase.RUNNING -> phase = Phase.PAUSED
                        Phase.OVER -> {
                            state = Snake.initial(cols, rows, random)
                            onScore(0)
                            phase = Phase.RUNNING
                        }
                    }
                })
            }
            .pointerInput(cols, rows) {
                var acc = Offset.Zero
                detectDragGestures(
                    onDragStart = { acc = Offset.Zero },
                    onDrag = { change, amount ->
                        change.consume()
                        acc += amount
                        if (abs(acc.x) > 28f || abs(acc.y) > 28f) {
                            val d = if (abs(acc.x) > abs(acc.y)) {
                                if (acc.x > 0) Dir.RIGHT else Dir.LEFT
                            } else {
                                if (acc.y > 0) Dir.DOWN else Dir.UP
                            }
                            state = Snake.turn(state, d)
                            if (phase == Phase.READY) phase = Phase.RUNNING
                            acc = Offset.Zero
                        }
                    },
                )
            },
    ) {
        // static dot-matrix grid, cached
        Box(
            Modifier.fillMaxSize().drawWithCache {
                val cell = minOf(size.width / cols, size.height / rows)
                val ox = (size.width - cell * cols) / 2f
                val oy = (size.height - cell * rows) / 2f
                val pts = ArrayList<Offset>(cols * rows)
                for (y in 0 until rows) for (x in 0 until cols) {
                    pts.add(Offset(ox + (x + 0.5f) * cell, oy + (y + 0.5f) * cell))
                }
                onDrawBehind {
                    drawPoints(pts, PointMode.Points, grid, strokeWidth = cell * 0.14f, cap = StrokeCap.Round)
                }
            },
        )
        Canvas(Modifier.fillMaxSize()) {
            val cell = minOf(size.width / cols, size.height / rows)
            val ox = (size.width - cell * cols) / 2f
            val oy = (size.height - cell * rows) / 2f
            fun center(p: Point) = Offset(ox + (p.x + 0.5f) * cell, oy + (p.y + 0.5f) * cell)
            val snake = state.snake
            snake.forEachIndexed { i, p ->
                val t = 1f - i.toFloat() / snake.size
                drawCircle(snakeColor, radius = cell * (0.26f + 0.16f * t), center = center(p))
            }
            drawCircle(food, radius = cell * 0.36f * pulse, center = center(state.food))
        }
        AnimatedVisibility(
            visible = phase == Phase.PAUSED || phase == Phase.OVER,
            enter = fadeIn(tween(200)),
            exit = fadeOut(tween(150)),
            modifier = Modifier.align(Alignment.Center),
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (phase == Phase.OVER) {
                    Text("GAME OVER", style = MaterialTheme.typography.headlineMedium, color = c.text)
                    Text("SCORE ${state.score}", style = MaterialTheme.typography.labelLarge, color = c.accent)
                    Text("TAP TO RETRY", style = MaterialTheme.typography.labelSmall, color = c.muted)
                } else {
                    Text("PAUSED", style = MaterialTheme.typography.headlineMedium, color = c.text)
                    Text("TAP TO RESUME", style = MaterialTheme.typography.labelSmall, color = c.muted)
                }
            }
        }
    }
}
