package com.c3.app.calc

import com.c3.app.scratchpad.ChipUnit

object CalcKeys {
    const val PLUS = '+'
    const val MINUS = '\u2212'
    const val MUL = '\u00D7'
    const val DIV = '\u00F7'
    const val POW = '^'
    const val PI = '\u03C0'
    const val E = 'e'
    val OPS = setOf(PLUS, MINUS, MUL, DIV, POW)
    val FUNCTION_KEYS = setOf("sin(", "cos(", "tan(", "asin(", "acos(", "atan(", "ln(", "log(", "\u221A(", "abs(", "exp(")
    const val MAX_LEN = 64
    const val MAX_NUMBER_LEN = 15
}

/**
 * Pure calculator state + key reducer. Keys: "0".."9", ".", "+", "-"(U+2212), "x"(U+00D7), "/"(U+00F7),
 * "^", "%", "!", "()" (smart parenthesis), "(", ")", "BACK", "C", "=", "DEG" (toggle degrees/radians),
 * "SQ" (x squared), "INV" (1/x), "pi", "e", and function keys such as "sin(".
 */
data class CalcState(
    val expression: String = "",
    val mode: TimeUnitMode = TimeUnitMode.NUM,
    val dateMode: Boolean = false,
    val justEvaluated: Boolean = false,
    val degrees: Boolean = true,
) {
    fun result(): ExpressionEvaluator.Result = ExpressionEvaluator.evaluateLenient(expression, degrees)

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
        key == "BACK" -> backspace()
        key == "DEG" -> copy(degrees = !degrees)
        key == "=" -> equals()
        key == "()" -> paren()
        key == "(" -> openParen()
        key == ")" -> closeParen()
        key == "." -> decimal()
        key == "%" -> suffix("%")
        key == "!" -> suffix("!")
        key == "SQ" -> suffix("^2")
        key == "INV" -> suffix("^(${CalcKeys.MINUS}1)")
        key in CalcKeys.FUNCTION_KEYS -> token(key)
        key == CalcKeys.PI.toString() || key == CalcKeys.E.toString() -> token(key)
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

    private fun endsOperand(): Boolean = expression.lastOrNull()?.let {
        it in '0'..'9' || it == ')' || it == '%' || it == '!' || it == CalcKeys.PI || it == CalcKeys.E
    } == true

    private fun currentNumber() = expression.takeLastWhile { it in '0'..'9' || it == '.' }

    private fun afterClose() = expression.lastOrNull().let {
        it == ')' || it == '%' || it == '!' || it == CalcKeys.PI || it == CalcKeys.E
    }

    private fun backspace(): CalcState {
        if (expression.isEmpty()) return this
        // remove a whole function token ("sin(") at once
        val fn = CalcKeys.FUNCTION_KEYS.filter { expression.endsWith(it) }.maxByOrNull { it.length }
        return copy(expression = expression.dropLast(fn?.length ?: 1), justEvaluated = false)
    }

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

    /** Functions and constants: start fresh after a result, otherwise multiply implicitly after an operand. */
    private fun token(tok: String): CalcState {
        if (justEvaluated) return copy(expression = tok, justEvaluated = false)
        if (expression.length + tok.length + 1 > CalcKeys.MAX_LEN) return this
        val prefix = if (endsOperand()) CalcKeys.MUL.toString() else ""
        return copy(expression = expression + prefix + tok)
    }

    /** Postfix pieces (%, !, ^2, ^(-1)) only make sense directly after an operand. */
    private fun suffix(tok: String): CalcState =
        if (endsOperand() && expression.length + tok.length <= CalcKeys.MAX_LEN) {
            copy(expression = expression + tok, justEvaluated = false)
        } else this

    private fun paren(): CalcState {
        if (full()) return this
        val open = expression.count { it == '(' }
        val close = expression.count { it == ')' }
        val token = if (endsOperand() && open > close) ")" else "("
        return copy(expression = expression + token, justEvaluated = false)
    }

    private fun openParen(): CalcState {
        if (justEvaluated) return copy(expression = "(", justEvaluated = false)
        return if (full()) this else copy(expression = "$expression(")
    }

    private fun closeParen(): CalcState {
        val open = expression.count { it == '(' }
        val close = expression.count { it == ')' }
        return if (!full() && endsOperand() && open > close) copy(expression = "$expression)", justEvaluated = false) else this
    }

    private fun operator(op: Char): CalcState {
        val s = if (justEvaluated) copy(justEvaluated = false) else this
        val e = s.expression
        if (e.isEmpty()) return if (op == CalcKeys.MINUS) s.copy(expression = "${CalcKeys.MINUS}") else s
        val last = e.last()
        if (last == '(') return if (op == CalcKeys.MINUS && !s.full()) s.copy(expression = e + op) else s
        if (last in CalcKeys.OPS) {
            // allow a unary minus after x, / or ^, otherwise replace the trailing operator(s)
            if (op == CalcKeys.MINUS && (last == CalcKeys.MUL || last == CalcKeys.DIV || last == CalcKeys.POW)) {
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
