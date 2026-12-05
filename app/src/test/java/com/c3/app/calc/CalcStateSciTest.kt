package com.c3.app.calc

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class CalcStateSciTest {
    private val MUL = CalcKeys.MUL.toString()
    private val MINUS = CalcKeys.MINUS.toString()
    private val PI = CalcKeys.PI.toString()

    private fun keys(vararg k: String): CalcState = k.fold(CalcState()) { s, key -> s.press(key) }

    @Test fun functionAfterOperandMultiplies() {
        assertEquals("2${MUL}sin(", keys("2", "sin(").expression)
        assertEquals("sin(", keys("sin(").expression)
    }

    @Test fun constants() {
        assertEquals(PI, keys(PI).expression)
        assertEquals("2$MUL$PI", keys("2", PI).expression)
        assertEquals("$PI${MUL}3", keys(PI, "3").expression)
        assertEquals("e", keys("e").expression)
    }

    @Test fun suffixKeysNeedAnOperand() {
        assertEquals("5!", keys("5", "!").expression)
        assertEquals("", keys("!").expression)
        assertEquals("5^2", keys("5", "SQ").expression)
        assertEquals("5^(${MINUS}1)", keys("5", "INV").expression)
    }

    @Test fun degreesToggle() {
        assertFalse(CalcState().press("DEG").degrees)
        assertEquals(true, CalcState().press("DEG").press("DEG").degrees)
    }

    @Test fun evaluatesFunctions() {
        assertEquals("0.5", keys("sin(", "3", "0", ")", "=").expression)
        assertEquals("125", keys("5", "^", "3", "=").expression)
    }

    @Test fun unaryMinusAfterPower() {
        assertEquals("2^${MINUS}3", keys("2", "^", MINUS, "3").expression)
    }

    @Test fun backspaceRemovesWholeFunctionToken() {
        assertEquals("2$MUL", keys("2", "sin(", "BACK").expression)
        assertEquals("", keys("asin(", "BACK").expression)
        assertEquals("1", keys("1", "2", "BACK").expression)
    }

    @Test fun separateParentheses() {
        assertEquals("(2)", keys("(", "2", ")").expression)
        assertEquals("(2", keys("(", "2", ")", ")").expression.dropLast(1))
    }
}
