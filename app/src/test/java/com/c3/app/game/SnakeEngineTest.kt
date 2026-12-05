package com.c3.app.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class SnakeEngineTest {
    private val rnd = Random(1)

    private fun state(
        snake: List<Point>,
        dir: Dir = Dir.RIGHT,
        pending: Dir = dir,
        food: Point = Point(0, 0),
    ) = SnakeState(cols = 10, rows = 10, snake = snake, dir = dir, pending = pending, food = food)

    @Test fun initialState() {
        val s = Snake.initial(12, 16, rnd)
        assertEquals(3, s.snake.size)
        assertEquals(Dir.RIGHT, s.dir)
        assertFalse(s.food in s.snake)
        assertTrue(s.alive)
    }

    @Test fun movesOneCell() {
        val s = Snake.step(state(listOf(Point(5, 5), Point(4, 5), Point(3, 5))), rnd)
        assertEquals(listOf(Point(6, 5), Point(5, 5), Point(4, 5)), s.snake)
    }

    @Test fun eatingGrowsAndScores() {
        val s = Snake.step(state(listOf(Point(4, 5), Point(3, 5), Point(2, 5)), food = Point(5, 5)), rnd)
        assertEquals(4, s.snake.size)
        assertEquals(1, s.score)
        assertFalse(s.food in s.snake)
        assertTrue(s.alive)
    }

    @Test fun wrapsAroundEveryEdge() {
        val right = Snake.step(state(listOf(Point(9, 5), Point(8, 5), Point(7, 5))), rnd)
        assertTrue(right.alive)
        assertEquals(Point(0, 5), right.snake.first())

        val left = Snake.step(
            state(listOf(Point(0, 5), Point(1, 5), Point(2, 5)), dir = Dir.LEFT), rnd,
        )
        assertTrue(left.alive)
        assertEquals(Point(9, 5), left.snake.first())

        val up = Snake.step(state(listOf(Point(5, 0), Point(5, 1), Point(5, 2)), dir = Dir.UP), rnd)
        assertTrue(up.alive)
        assertEquals(Point(5, 9), up.snake.first())

        val down = Snake.step(state(listOf(Point(5, 9), Point(5, 8), Point(5, 7)), dir = Dir.DOWN), rnd)
        assertTrue(down.alive)
        assertEquals(Point(5, 0), down.snake.first())
    }

    @Test fun eatingAcrossTheEdgeWorks() {
        val s = Snake.step(
            state(listOf(Point(9, 5), Point(8, 5), Point(7, 5)), food = Point(0, 5)), rnd,
        )
        assertEquals(4, s.snake.size)
        assertEquals(1, s.score)
    }

    @Test fun selfCollisionKills() {
        val s = state(
            listOf(Point(5, 5), Point(5, 6), Point(4, 6), Point(4, 5), Point(4, 4)),
            dir = Dir.UP, pending = Dir.LEFT,
        )
        assertFalse(Snake.step(s, rnd).alive)
    }

    @Test fun enteringTheMovingTailCellIsAllowed() {
        val s = state(listOf(Point(5, 5), Point(6, 5), Point(6, 4), Point(5, 4)), dir = Dir.UP, pending = Dir.UP)
        val next = Snake.step(s, rnd)
        assertTrue(next.alive)
        assertEquals(Point(5, 4), next.snake.first())
    }

    @Test fun reversingIsIgnoredAndTurningWorks() {
        val s = state(listOf(Point(5, 5), Point(4, 5), Point(3, 5)))
        assertEquals(Dir.RIGHT, Snake.turn(s, Dir.LEFT).pending)
        val up = Snake.step(Snake.turn(s, Dir.UP), rnd)
        assertEquals(Point(5, 4), up.snake.first())
    }

    @Test fun deadSnakeStaysPut() {
        val dead = state(listOf(Point(5, 5), Point(4, 5), Point(3, 5))).copy(alive = false)
        assertEquals(dead, Snake.step(dead, rnd))
    }

    @Test fun speedUpsWithScoreAndHasFloor() {
        assertTrue(Snake.tickMillis(10) < Snake.tickMillis(0))
        assertEquals(75L, Snake.tickMillis(500))
    }

    @Test fun foodNeverLandsOnSnake() {
        val snake = listOf(Point(1, 1), Point(1, 2), Point(1, 3))
        repeat(200) { assertFalse(Snake.placeFood(5, 5, snake, Random(it))!! in snake) }
    }
}
