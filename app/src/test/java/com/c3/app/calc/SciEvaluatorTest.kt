package com.c3.app.calc

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SciEvaluatorTest {
    private val MINUS = '\u2212'
    private val PI = '\u03C0'
    private val ROOT = '\u221A'

    private fun v(s: String, deg: Boolean = true): Double =
        (ExpressionEvaluator.evaluate(s, deg) as ExpressionEvaluator.Result.Value).value

    private fun err(s: String, deg: Boolean = true) = ExpressionEvaluator.evaluate(s, deg) is ExpressionEvaluator.Result.Error

    @Test fun trigDegrees() {
        assertEquals(0.5, v("sin(30)"), 1e-9)
        assertEquals(0.5, v("cos(60)"), 1e-9)
        assertEquals(1.0, v("tan(45)"), 1e-9)
        assertEquals(1.0, v("sin(90)"), 1e-9)
        assertEquals(0.0, v("cos(90)"), 1e-12)
    }

    @Test fun trigRadians() {
        assertEquals(0.0, v("sin(0)", false), 1e-12)
        assertEquals(-1.0, v("cos($PI)", false), 1e-9)
    }

    @Test fun inverseTrigInDegrees() {
        assertEquals(30.0, v("asin(0.5)"), 1e-9)
        assertEquals(60.0, v("acos(0.5)"), 1e-9)
        assertEquals(45.0, v("atan(1)"), 1e-9)
    }

    @Test fun logsRootsAndExp() {
        assertEquals(1.0, v("ln(e)"), 1e-9)
        assertEquals(3.0, v("log(1000)"), 1e-9)
        assertEquals(4.0, v("sqrt(16)"), 1e-9)
        assertEquals(3.0, v("$ROOT(9)"), 1e-9)
        assertEquals(5.0, v("abs(${MINUS}5)"), 1e-9)
        assertEquals(1.0, v("exp(0)"), 1e-9)
    }

    @Test fun powers() {
        assertEquals(1024.0, v("2^10"), 1e-9)
        assertEquals(512.0, v("2^3^2"), 1e-9)
        assertEquals(-4.0, v("-2^2"), 1e-9)
        assertEquals(0.5, v("2^-1"), 1e-9)
        assertEquals(0.125, v("2^(${MINUS}3)"), 1e-9)
    }

    @Test fun factorials() {
        assertEquals(120.0, v("5!"), 1e-9)
        assertEquals(1.0, v("0!"), 1e-9)
        assertEquals(8.0, v("3!+2"), 1e-9)
        assertTrue(err("3.5!"))
        assertTrue(err("(${MINUS}1)!"))
        assertTrue(err("171!"))
    }

    @Test fun constantsAndImplicitMultiplication() {
        assertEquals(Math.PI * 2, v("2$PI"), 1e-9)
        assertEquals(Math.E, v("e^1"), 1e-9)
        assertEquals(1.0, v("2sin(30)"), 1e-9)
        assertEquals(0.25, v("sin(30)cos(60)"), 1e-9)
        assertEquals(0.5, v("sin(30"), 1e-9)
    }

    @Test fun domainErrors() {
        assertTrue(err("ln(0)"))
        assertTrue(err("sqrt(-1)"))
        assertTrue(err("tan(90)"))
        assertTrue(err("asin(2)"))
        assertTrue(err("foo(1)"))
    }

    @Test fun lenientPreviewsWhileTyping() {
        fun lenient(s: String) = (ExpressionEvaluator.evaluateLenient(s, true) as ExpressionEvaluator.Result.Value).value
        assertEquals(2.0, lenient("2\u00D7sin("), 1e-9)
        assertEquals(5.0, lenient("5+sin"), 1e-9)
        assertEquals(5.0, lenient("5+ln("), 1e-9)
        assertEquals(5.0, lenient("5^"), 1e-9)
        assertEquals(2.0, lenient("2e".dropLast(1)), 1e-9)
    }
}
