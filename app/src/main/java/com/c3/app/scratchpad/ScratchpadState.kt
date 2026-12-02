package com.c3.app.scratchpad

import java.util.Locale
import kotlin.math.abs

enum class ChipUnit(val symbol: String) {
    HOURS("h"), MINUTES("min"), NUMBER(""), DATE_DAYS("d")
}

data class ScratchpadChip(
    val id: Long,
    val label: String,
    val numericValue: Double,
    val unit: ChipUnit,
) {
    fun displayValue(): String {
        val n = formatNumber(numericValue)
        return if (unit.symbol.isEmpty()) n else "$n ${unit.symbol}"
    }
}

/** Integers print bare; everything else gets up to 2 decimals with trailing zeros trimmed. */
fun formatNumber(v: Double): String {
    if (v == Math.floor(v) && abs(v) < 1e15) return v.toLong().toString()
    return String.format(Locale.ROOT, "%.2f", v).trimEnd('0').trimEnd('.')
}

/** Immutable, pure state so it is trivially unit-testable. */
data class ScratchpadState(
    val chips: List<ScratchpadChip> = emptyList(),
    val nextId: Long = 1L,
) {
    fun add(label: String, value: Double, unit: ChipUnit): ScratchpadState =
        copy(chips = chips + ScratchpadChip(nextId, label, value, unit), nextId = nextId + 1)

    fun remove(id: Long): ScratchpadState = copy(chips = chips.filterNot { it.id == id })

    fun removeLast(): ScratchpadState = copy(chips = chips.dropLast(1))

    fun clear(): ScratchpadState = copy(chips = emptyList())
}
