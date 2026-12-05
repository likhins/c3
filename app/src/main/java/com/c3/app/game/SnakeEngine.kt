package com.c3.app.game

import kotlin.random.Random

data class Point(val x: Int, val y: Int)

enum class Dir(val dx: Int, val dy: Int) {
    UP(0, -1), DOWN(0, 1), LEFT(-1, 0), RIGHT(1, 0);

    fun opposite(): Dir = when (this) {
        UP -> DOWN
        DOWN -> UP
        LEFT -> RIGHT
        RIGHT -> LEFT
    }
}

/** [snake] is head-first. [dir] is the direction of the last step; [pending] is applied on the next one. */
data class SnakeState(
    val cols: Int,
    val rows: Int,
    val snake: List<Point>,
    val dir: Dir,
    val pending: Dir,
    val food: Point,
    val score: Int = 0,
    val alive: Boolean = true,
)

object Snake {
    fun initial(cols: Int, rows: Int, random: Random): SnakeState {
        val cx = cols / 2
        val cy = rows / 2
        val snake = listOf(Point(cx, cy), Point(cx - 1, cy), Point(cx - 2, cy))
        return SnakeState(cols, rows, snake, Dir.RIGHT, Dir.RIGHT, placeFood(cols, rows, snake, random) ?: Point(0, 0))
    }

    /** Ignores turns into the current direction or straight back on itself. */
    fun turn(s: SnakeState, d: Dir): SnakeState =
        if (d == s.dir || d == s.dir.opposite()) s else s.copy(pending = d)

    fun step(s: SnakeState, random: Random): SnakeState {
        if (!s.alive) return s
        val d = s.pending
        val head = s.snake.first()
        // classic Nokia rules: leaving one edge brings the snake back in on the opposite edge
        val next = Point(Math.floorMod(head.x + d.dx, s.cols), Math.floorMod(head.y + d.dy, s.rows))

        val eating = next == s.food
        // when not eating the tail moves away, so the head may legally enter the tail's cell
        val body = if (eating) s.snake else s.snake.dropLast(1)
        if (next in body) return s.copy(alive = false)

        val newSnake = listOf(next) + body
        if (!eating) return s.copy(snake = newSnake, dir = d)

        val food = placeFood(s.cols, s.rows, newSnake, random)
        return s.copy(snake = newSnake, dir = d, food = food ?: next, score = s.score + 1, alive = food != null)
    }

    fun placeFood(cols: Int, rows: Int, snake: List<Point>, random: Random): Point? {
        val taken = snake.toSet()
        val free = ArrayList<Point>()
        for (y in 0 until rows) for (x in 0 until cols) {
            val p = Point(x, y)
            if (p !in taken) free.add(p)
        }
        return if (free.isEmpty()) null else free[random.nextInt(free.size)]
    }

    /** Gets faster with every point, down to a floor. */
    fun tickMillis(score: Int): Long = (170 - score * 4).coerceAtLeast(75).toLong()
}
