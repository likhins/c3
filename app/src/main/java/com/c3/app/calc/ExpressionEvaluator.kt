package com.c3.app.calc

import java.math.BigDecimal
import java.math.MathContext
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.cbrt
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

/**
 * Recursive-descent evaluator. No external libraries.
 *
 * Grammar:  expr    = term (('+' | '-') term)*
 *           term    = unary (('x' | '/' | implicit-before '(' / constant / function) unary)*
 *           unary   = ('-' | '+') unary | power
 *           power   = postfix ('^' unary)?                 (right-associative, binds tighter than unary minus)
 *           postfix = primary ('%' | '!')*
 *           primary = number | pi | e | sqrt-sign postfix | function '(' expr ')' | '(' expr ')'
 *
 * Functions: sin cos tan asin acos atan ln log sqrt cbrt abs exp. Trig uses degrees when [degrees] is true.
 * Percent: "200+10%" means 200 + 10% of 200. Missing closing parentheses at the end are auto-closed.
 */
object ExpressionEvaluator {
    sealed interface Result {
        data class Value(val value: Double) : Result
        data class Error(val message: String) : Result
    }

    private const val MINUS = '\u2212'
    private const val MUL = '\u00D7'
    private const val DIV = '\u00F7'
    private const val PI_CH = '\u03C0'
    private const val ROOT = '\u221A'
    private const val TRAILING = "+-\u2212\u00D7\u00F7*/(^\u221A"
    private val FUNC_SUFFIX = Regex("(asin|acos|atan|sin|cos|tan|ln|log|sqrt|cbrt|abs|exp)\$")
    private val FUNCTIONS = setOf("sin", "cos", "tan", "asin", "acos", "atan", "ln", "log", "sqrt", "cbrt", "abs", "exp")

    private class EvalException(message: String) : Exception(message)

    fun evaluate(input: String, degrees: Boolean = false): Result {
        if (input.isBlank()) return Result.Error("Empty expression")
        return try {
            val v = Parser(input, degrees).parse()
            if (v.isNaN() || v.isInfinite()) Result.Error("Overflow") else Result.Value(v)
        } catch (e: EvalException) {
            Result.Error(e.message ?: "Error")
        }
    }

    /** For live previews: ignores trailing operators, open parentheses and half-typed functions. */
    fun evaluateLenient(input: String, degrees: Boolean = false): Result {
        var s = input.trimEnd { it.isWhitespace() || it in TRAILING }
        while (true) {
            val m = FUNC_SUFFIX.find(s) ?: break
            s = s.substring(0, m.range.first).trimEnd { it.isWhitespace() || it in TRAILING }
        }
        return evaluate(s, degrees)
    }

    private fun isAsciiLetter(c: Char) = c in 'a'..'z' || c in 'A'..'Z'

    private class Parser(private val s: String, private val degrees: Boolean) {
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
                    // implicit multiplication: 2(3), 2pi, 3sin(30), (1)(2)
                    op == '(' || op == PI_CH || op == ROOT || isAsciiLetter(op) ->
                        left = V(left.v * parseUnary().v, false)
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
                else -> parsePower()
            }
        }

        private fun parsePower(): V {
            val base = parsePostfix()
            if (peek() == '^') {
                pos++
                val exponent = parseUnary()
                val r = Math.pow(base.v, exponent.v)
                if (r.isNaN()) throw EvalException("Domain error")
                return V(r, false)
            }
            return base
        }

        private fun parsePostfix(): V {
            var v = parsePrimary()
            while (true) {
                when (peek()) {
                    '%' -> {
                        pos++
                        v = V(v.v / 100.0, true)
                    }
                    '!' -> {
                        pos++
                        v = V(factorial(v.v), false)
                    }
                    else -> break
                }
            }
            return v
        }

        private fun parsePrimary(): V {
            val c = peek()
            if (c == '(') {
                pos++
                val inner = parseExpr()
                closeParen()
                return V(inner.v, false)
            }
            if (c == ROOT) {
                pos++
                val arg = parsePostfix()
                if (arg.v < 0) throw EvalException("Domain error")
                return V(sqrt(arg.v), false)
            }
            if (c == PI_CH) {
                pos++
                return V(Math.PI, false)
            }
            if (c != null && isAsciiLetter(c)) return parseNamed()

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

        private fun closeParen() {
            if (peek() == ')') pos++
            else if (peek() != null) throw EvalException("Expected ')'")
        }

        private fun parseNamed(): V {
            val start = pos
            while (pos < s.length && isAsciiLetter(s[pos])) pos++
            val name = s.substring(start, pos).lowercase()
            if (name == "pi") return V(Math.PI, false)
            if (name == "e") return V(Math.E, false)
            if (name !in FUNCTIONS) throw EvalException("Unknown '$name'")
            if (peek() != '(') throw EvalException("Expected '(' after $name")
            pos++
            val inner = parseExpr()
            closeParen()
            return V(apply(name, inner.v), false)
        }

        private fun rad(x: Double) = if (degrees) Math.toRadians(x) else x
        private fun deg(r: Double) = if (degrees) Math.toDegrees(r) else r
        private fun snap(x: Double) = if (abs(x) < 1e-12) 0.0 else x

        private fun apply(name: String, x: Double): Double = when (name) {
            "sin" -> snap(sin(rad(x)))
            "cos" -> snap(cos(rad(x)))
            "tan" -> {
                if (abs(cos(rad(x))) < 1e-12) throw EvalException("Undefined")
                snap(tan(rad(x)))
            }
            "asin" -> { if (abs(x) > 1) throw EvalException("Domain error"); snap(deg(asin(x))) }
            "acos" -> { if (abs(x) > 1) throw EvalException("Domain error"); snap(deg(acos(x))) }
            "atan" -> snap(deg(atan(x)))
            "ln" -> { if (x <= 0) throw EvalException("Domain error"); ln(x) }
            "log" -> { if (x <= 0) throw EvalException("Domain error"); log10(x) }
            "sqrt" -> { if (x < 0) throw EvalException("Domain error"); sqrt(x) }
            "cbrt" -> cbrt(x)
            "abs" -> abs(x)
            "exp" -> exp(x)
            else -> throw EvalException("Unknown '$name'")
        }

        private fun factorial(x: Double): Double {
            if (x < 0 || abs(x - Math.rint(x)) > 1e-9) throw EvalException("Domain error")
            val n = Math.rint(x).toInt()
            if (n > 170) throw EvalException("Overflow")
            var r = 1.0
            for (i in 2..n) r *= i
            return r
        }
    }
}

/** Plain-text number for putting back into an expression: up to 10 significant digits, no exponent. */
fun formatExact(v: Double): String {
    if (v == Math.floor(v) && abs(v) < 1e15) return v.toLong().toString()
    return BigDecimal(v).round(MathContext(10)).stripTrailingZeros().toPlainString()
}
