package com.c3.app.calc

/**
 * Decides which glyphs of the old result survive into the new one, like Manim's TransformMatchingShapes:
 * identical glyphs travel to their new positions, the rest fade out / fade in.
 */
object MorphMatcher {
    /** For each index of [new]: the index in [old] it morphs from, or -1 when it is a brand-new glyph. */
    fun match(old: String, new: String): IntArray {
        val n = old.length
        val m = new.length
        val result = IntArray(m) { -1 }
        val used = BooleanArray(n)

        // Pass 1: longest common subsequence keeps glyphs in order ("12" -> "123" keeps 1 and 2 in place).
        val dp = Array(n + 1) { IntArray(m + 1) }
        for (i in n - 1 downTo 0) for (j in m - 1 downTo 0) {
            dp[i][j] = if (old[i] == new[j]) dp[i + 1][j + 1] + 1 else maxOf(dp[i + 1][j], dp[i][j + 1])
        }
        var i = 0
        var j = 0
        while (i < n && j < m) {
            when {
                old[i] == new[j] -> { result[j] = i; used[i] = true; i++; j++ }
                dp[i + 1][j] >= dp[i][j + 1] -> i++
                else -> j++
            }
        }

        // Pass 2: leftover identical glyphs may move across the formula ("2+3" -> "3+2").
        for (jj in 0 until m) {
            if (result[jj] >= 0) continue
            val k = (0 until n).firstOrNull { !used[it] && old[it] == new[jj] }
            if (k != null) { result[jj] = k; used[k] = true }
        }
        return result
    }
}
