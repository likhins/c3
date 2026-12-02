package com.c3.app.calc

import com.c3.app.scratchpad.ChipUnit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CalcStateTest {
    private val MUL = CalcKeys.MUL.toString()
    private val DIV = CalcKeys.DIV.toString()
    private val MINUS = CalcKeys.MINUS.toString()

    private fun keys(vararg k: String, start: CalcState = CalcState()): CalcState =
        k.fold(start) { s, key -> s.press(key) }

    @Test fun buildsAndEvaluates() {
        val s = keys("1", "2", "+", "3")
        assertEquals("12+3", s.expression)
        val e = s.press("=")
        assertEquals("15", e.expression)
        assertTrue(e.justEvaluated)
    }

    @Test fun digitAfterEqualsStartsNew_operatorContinues() {
        val e = keys("1", "2", "+", "3", "=")
        assertEquals("4", e.press("4").expression)
        assertEquals("16", e.press("+").press("1").press("=").expression)
    }

    @Test fun operatorRules() {
        assertEquals("5$MUL", keys("5", "+", MUL).expression)
        assertEquals("", keys(MUL).expression)
        assertEquals(MINUS, keys(MINUS).expression)
        assertEquals("5$MUL$MINUS", keys("5", MUL, MINUS).expression)
        assertEquals("5+", keys("5", MUL, MINUS, "+").expression)
    }

    @Test fun decimalRules() {
        assertEquals("1.5", keys("1", ".", ".", "5").expression)
        assertEquals("0.", keys(".").expression)
        assertEquals("2+0.", keys("2", "+", ".").expression)
    }

    @Test fun smartParenthesis() {
        assertEquals("(", keys("()").expression)
        assertEquals("(2)", keys("()", "2", "()").expression)
        assertEquals("(2)${MUL}3", keys("()", "2", "()", "3").expression)
    }

    @Test fun backspaceAndClear() {
        assertEquals("1", keys("1", "2", "BACK").expression)
        val s = CalcState(mode = TimeUnitMode.HRS).press("5").press("C")
        assertEquals("", s.expression)
        assertEquals(TimeUnitMode.HRS, s.mode)
    }

    @Test fun percentKey() {
        assertEquals("5%", keys("5", "%").expression)
        assertEquals("", keys("%").expression)
    }

    @Test fun divideByZeroKeepsExpression() {
        val s = keys("1", DIV, "0", "=")
        assertEquals("1${DIV}0", s.expression)
        assertFalse(s.justEvaluated)
    }

    @Test fun insertChipValues() {
        assertEquals("2.5", CalcState().insertValue(2.5).expression)
        assertEquals("5${MUL}2.5", keys("5").insertValue(2.5).expression)
        assertEquals("5+2.5", keys("5", "+").insertValue(2.5).expression)
        assertEquals("5+($MINUS" + "3)", keys("5", "+").insertValue(-3.0).expression)
        assertEquals("7", keys("1", "+", "2", "=").insertValue(7.0).expression)
    }

    @Test fun pinnable() {
        val hrs = CalcState(expression = "2${MUL}1.5", mode = TimeUnitMode.HRS).pinnable()
        assertEquals(3.0, hrs!!.first, 1e-9)
        assertEquals(ChipUnit.HOURS, hrs.second)
        assertEquals(ChipUnit.MINUTES, CalcState(expression = "90", mode = TimeUnitMode.MIN).pinnable()!!.second)
        assertEquals(ChipUnit.NUMBER, CalcState(expression = "90").pinnable()!!.second)
        assertEquals(ChipUnit.DATE_DAYS, CalcState(expression = "7", dateMode = true).pinnable()!!.second)
        assertNull(CalcState().pinnable())
    }

    @Test fun chipTimesRateWorkflow() {
        // 2.5 h chip x 50 = 125
        val s = CalcState(mode = TimeUnitMode.HRS).insertValue(2.5).press(MUL).press("5").press("0").press("=")
        assertEquals("125", s.expression)
    }
}
