package com.c3.app.calc

import java.math.BigDecimal
import java.math.MathContext
import kotlin.math.abs

/**
 * Recursive-descent evaluator. No external libraries.
 *
 * Grammar:  expr    = term (('+' | '-') term)*
 *           term    = unary (('x' | '/' | implicit-before-'(') unary)*
 *           unary   = ('-' | '+') unary | postfix
 *           postfix = primary '%'*
 *           primary = number | '(' expr ')'
 *
 * Percent: a postfix '%' divides by 100; "200+10%" means 200 + 10% of 200.
 * Missing closing parentheses at the end of input are auto-closed.
 */
object ExpressionEvaluator {
    sealed interface Result {
        data class Value(val value: Double) : Result
        data class Error(val message: String) : Result
    }

    private const val MINUS = '\u2212'
    private const val MUL = '\u00D7'
    private const val DIV = '\u00F7'
    private const val TRAILING = "+-\u2212\u00D7\u00F7*/("

    private class EvalException(message: String) : Exception(message)

    fun evaluate(input: String): Result {
        if (input.isBlank()) return Result.Error("Empty expression")
        return try {
            val v = Parser(input).parse()
            if (v.isNaN() || v.isInfinite()) Result.Error("Overflow") else Result.Value(v)
        } catch (e: EvalException) {
            Result.Error(e.message ?: "Error")
        }
    }

    /** For live previews: ignores trailing operators / open parentheses ("5+" previews as 5). */
    fun evaluateLenient(input: String): Result =
        evaluate(input.trimEnd { it.isWhitespace() || it in TRAILING })

    private class Parser(private val s: String) {
        private var pos = 0

        private class V(val v: Double, val pct: Boolean)

        fun parse(): Double {
            val r = parseExpr()
            if (peek() != null) throw EvalException("Unexpected '${s[pos]}'")
            return r.v
        }

        private fun peek(): Char? {
            while (pos < s.length && s[pos].isWhitespace()) pos++
            return s.getOrNull(pos)
        }

        private fun parseExpr(): V {
            var left = parseTerm()
            while (true) {
                val op = peek()
                if (op == null || (op != '+' && op != '-' && op != MINUS)) break
                pos++
                val right = parseTerm()
                val rv = if (right.pct && !left.pct) left.v * right.v else right.v
                left = V(if (op == '+') left.v + rv else left.v - rv, false)
            }
            return left
        }

        private fun parseTerm(): V {
            var left = parseUnary()
            while (true) {
                val op = peek() ?: break
                when {
                    op == '*' || op == MUL -> {
                        pos++
                        left = V(left.v * parseUnary().v, false)
                    }
                    op == '/' || op == DIV -> {
                        pos++
                        val r = parseUnary()
                        if (r.v == 0.0) throw EvalException("Divide by zero")
                        left = V(left.v / r.v, false)
                    }
                    op == '(' -> left = V(left.v * parseUnary().v, false) // implicit multiplication
                    else -> break
                }
            }
            return left
        }

        private fun parseUnary(): V {
            return when (peek()) {
                '-', MINUS -> {
                    pos++
                    val v = parseUnary()
                    V(-v.v, v.pct)
                }
                '+' -> {
                    pos++
                    parseUnary()
                }
                else -> parsePostfix()
            }
        }

        private fun parsePostfix(): V {
            var v = parsePrimary()
            while (peek() == '%') {
                pos++
                v = V(v.v / 100.0, true)
            }
            return v
        }

        private fun parsePrimary(): V {
            if (peek() == '(') {
                pos++
                val inner = parseExpr()
                if (peek() == ')') pos++
                else if (peek() != null) throw EvalException("Expected ')'")
                return V(inner.v, false)
            }
            val start = pos
            var dot = false
            while (pos < s.length) {
                val ch = s[pos]
                if (ch in '0'..'9') pos++
                else if (ch == '.' && !dot) { dot = true; pos++ }
                else break
            }
            val text = s.substring(start, pos)
            if (text.none { it in '0'..'9' }) throw EvalException("Expected number")
            return V(text.toDouble(), false)
        }
    }
}

/** Plain-text number for putting back into an expression: up to 10 significant digits, no exponent. */
fun formatExact(v: Double): String {
    if (v == Math.floor(v) && abs(v) < 1e15) return v.toLong().toString()
    return BigDecimal(v).round(MathContext(10)).stripTrailingZeros().toPlainString()
}
