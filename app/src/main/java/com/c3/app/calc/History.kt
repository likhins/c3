package com.c3.app.calc

data class HistoryItem(val expression: String, val result: String, val time: Long) {
    /** Stable identity for lists and multi-select. */
    val key: String get() = "$time\t$expression"
}

/** Tab-separated lines: "time \t result \t expression" (expression last; it never contains tabs). */
object HistoryCodec {
    const val MAX_ITEMS = 60

    fun encode(items: List<HistoryItem>): String =
        items.joinToString("\n") { "${it.time}\t${it.result}\t${it.expression}" }

    fun decode(raw: String): List<HistoryItem> =
        raw.lineSequence().mapNotNull { line ->
            val p = line.split('\t', limit = 3)
            if (p.size < 3) null else p[0].toLongOrNull()?.let { HistoryItem(expression = p[2], result = p[1], time = it) }
        }.toList()
}
