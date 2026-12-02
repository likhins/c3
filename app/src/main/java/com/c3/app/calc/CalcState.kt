package com.c3.app.calc

import com.c3.app.scratchpad.ChipUnit

object CalcKeys {
    const val PLUS = '+'
    const val MINUS = '\u2212'
    const val MUL = '\u00D7'
    const val DIV = '\u00F7'
    val OPS = setOf(PLUS, MINUS, MUL, DIV)
    const val MAX_LEN = 64
    const val MAX_NUMBER_LEN = 15
}

/**
 * Pure calculator state + key reducer. Keys: "0".."9", ".", "+", "-"(U+2212), "x"(U+00D7),
 * "/"(U+00F7), "%", "()" (smart parenthesis), "BACK", "C", "=".
 */
data class CalcState(
    val expression: String = "",
    val mode: TimeUnitMode = TimeUnitMode.NUM,
    val dateMode: Boolean = false,
    val justEvaluated: Boolean = false,
) {
    fun result(): ExpressionEvaluator.Result = ExpressionEvaluator.evaluateLenient(expression)

    fun pinUnit(): ChipUnit = when {
        dateMode -> ChipUnit.DATE_DAYS
        mode == TimeUnitMode.HRS -> ChipUnit.HOURS
        mode == TimeUnitMode.MIN -> ChipUnit.MINUTES
        else -> ChipUnit.NUMBER
    }

    /** Value + unit to push to the Scratchpad, or null when there is no valid result. */
    fun pinnable(): Pair<Double, ChipUnit>? =
        (result() as? ExpressionEvaluator.Result.Value)?.let { it.value to pinUnit() }

    fun press(key: String): CalcState = when {
        key == "C" -> copy(expression = "", justEvaluated = false)
        key == "BACK" -> if (expression.isEmpty()) this else copy(expression = expression.dropLast(1), justEvaluated = false)
        key == "=" -> equals()
        key == "()" -> paren()
        key == "." -> decimal()
        key == "%" -> percent()
        key.length == 1 && key[0] in '0'..'9' -> digit(key[0])
        key.length == 1 && key[0] in CalcKeys.OPS -> operator(key[0])
        else -> this
    }

    fun insertValue(value: Double): CalcState {
        val base = if (justEvaluated) copy(expression = "", justEvaluated = false) else this
        val raw = formatExact(value).replace('-', CalcKeys.MINUS)
        val text = if (value < 0) "($raw)" else raw
        val prefix = if (base.endsOperand() || base.expression.lastOrNull() == '.') CalcKeys.MUL.toString() else ""
        if (base.expression.length + prefix.length + text.length > CalcKeys.MAX_LEN) return base
        return base.copy(expression = base.expression + prefix + text)
    }

    // ---- internals ----
    private fun full() = expression.length >= CalcKeys.MAX_LEN
    private fun endsOperand(): Boolean = expression.lastOrNull()?.let { it in '0'..'9' || it == ')' || it == '%' } == true
    private fun currentNumber() = expression.takeLastWhile { it in '0'..'9' || it == '.' }
    private fun afterClose() = expression.lastOrNull().let { it == ')' || it == '%' }

    private fun digit(d: Char): CalcState {
        if (justEvaluated) return copy(expression = d.toString(), justEvaluated = false)
        if (full() || currentNumber().length >= CalcKeys.MAX_NUMBER_LEN) return this
        val prefix = if (afterClose()) CalcKeys.MUL.toString() else ""
        return copy(expression = expression + prefix + d)
    }

    private fun decimal(): CalcState {
        if (justEvaluated) return copy(expression = "0.", justEvaluated = false)
        if (full()) return this
        val cur = currentNumber()
        return when {
            '.' in cur -> this
            cur.isNotEmpty() -> copy(expression = "$expression.")
            else -> copy(expression = expression + (if (afterClose()) CalcKeys.MUL.toString() else "") + "0.")
        }
    }

    private fun percent(): CalcState =
        if (!full() && endsOperand()) copy(expression = "$expression%", justEvaluated = false) else this

    private fun paren(): CalcState {
        if (full()) return this
        val open = expression.count { it == '(' }
        val close = expression.count { it == ')' }
        val token = if (endsOperand() && open > close) ")" else "("
        return copy(expression = expression + token, justEvaluated = false)
    }

    private fun operator(op: Char): CalcState {
        val s = if (justEvaluated) copy(justEvaluated = false) else this
        val e = s.expression
        if (e.isEmpty()) return if (op == CalcKeys.MINUS) s.copy(expression = "${CalcKeys.MINUS}") else s
        val last = e.last()
        if (last == '(') return if (op == CalcKeys.MINUS && !s.full()) s.copy(expression = e + op) else s
        if (last in CalcKeys.OPS) {
            // allow a unary minus after x or /, otherwise replace the trailing operator(s)
            if (op == CalcKeys.MINUS && (last == CalcKeys.MUL || last == CalcKeys.DIV)) {
                return if (s.full()) s else s.copy(expression = e + op)
            }
            val base = e.trimEnd { it in CalcKeys.OPS }
            return if (base.isEmpty()) {
                if (op == CalcKeys.MINUS) s.copy(expression = "${CalcKeys.MINUS}") else s
            } else s.copy(expression = base + op)
        }
        return if (s.full()) s else s.copy(expression = e + op)
    }

    private fun equals(): CalcState {
        if (expression.isEmpty() || justEvaluated) return this
        return when (val r = result()) {
            is ExpressionEvaluator.Result.Value ->
                copy(expression = formatExact(r.value).replace('-', CalcKeys.MINUS), justEvaluated = true)
            is ExpressionEvaluator.Result.Error -> this
        }
    }
}
