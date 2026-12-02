package com.c3.app.calc

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExpressionEvaluatorTest {
    private val MUL = '\u00D7'
    private val DIV = '\u00F7'
    private val MINUS = '\u2212'

    private fun v(s: String): Double =
        (ExpressionEvaluator.evaluate(s) as ExpressionEvaluator.Result.Value).value

    private fun lenient(s: String): Double =
        (ExpressionEvaluator.evaluateLenient(s) as ExpressionEvaluator.Result.Value).value

    private fun isError(s: String) = ExpressionEvaluator.evaluate(s) is ExpressionEvaluator.Result.Error

    @Test fun precedence() {
        assertEquals(14.0, v("2+3${MUL}4"), 1e-9)
        assertEquals(20.0, v("(2+3)${MUL}4"), 1e-9)
        assertEquals(5.0, v("10-2-3"), 1e-9)
        assertEquals(2.5, v("10${DIV}4"), 1e-9)
    }

    @Test fun unaryMinus() {
        assertEquals(-6.0, v("2${MUL}-3"), 1e-9)
        assertEquals(-5.0, v("-(2+3)"), 1e-9)
        assertEquals(2.0, v("${MINUS}3+5"), 1e-9)
    }

    @Test fun percent() {
        assertEquals(0.5, v("50%"), 1e-9)
        assertEquals(220.0, v("200+10%"), 1e-9)
        assertEquals(180.0, v("200-10%"), 1e-9)
        assertEquals(20.0, v("200${MUL}10%"), 1e-9)
        assertEquals(0.0005, v("5%%"), 1e-12)
    }

    @Test fun decimalsAndWhitespace() {
        assertEquals(0.3, v("0.1+0.2"), 1e-9)
        assertEquals(5.0, v("2 + 3"), 1e-9)
        assertEquals(0.5, v(".5"), 1e-9)
    }

    @Test fun implicitMultiplicationAndAutoClose() {
        assertEquals(6.0, v("2(3)"), 1e-9)
        assertEquals(21.0, v("(1+2)(3+4)"), 1e-9)
        assertEquals(5.0, v("(2+3"), 1e-9)
    }

    @Test fun errors() {
        assertTrue(isError(""))
        assertTrue(isError("1${DIV}0"))
        assertTrue(isError("5${MUL}"))
        assertTrue(isError("1.2.3"))
        assertTrue(isError("abc"))
    }

    @Test fun lenientIgnoresTrailingOperators() {
        assertEquals(5.0, lenient("5+"), 1e-9)
        assertEquals(5.0, lenient("5${MUL}("), 1e-9)
        assertEquals(8.0, lenient("5+3${MUL}("), 1e-9)
        assertTrue(ExpressionEvaluator.evaluateLenient("(") is ExpressionEvaluator.Result.Error)
    }

    @Test fun formatExact() {
        assertEquals("2.5", formatExact(2.5))
        assertEquals("0.3", formatExact(0.1 + 0.2))
        assertEquals("0.3333333333", formatExact(1.0 / 3.0))
        assertEquals("100", formatExact(100.0))
        assertEquals("-4", formatExact(-4.0))
    }
}
