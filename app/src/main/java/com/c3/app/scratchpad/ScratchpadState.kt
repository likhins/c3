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
    /** Untruncated name (e.g. the calendar event title); [label] is the short ribbon text. */
    val fullLabel: String = "",
    /** Where the chip came from (e.g. "event:12"), so deleting the source can unpin it. */
    val sourceId: String = "",
) {
    fun fullTitle(): String = fullLabel.ifBlank { label }

    /** Full-precision value for the note view (the ribbon chip rounds to 2 decimals). */
    fun exactValue(): String = when (unit) {
        ChipUnit.HOURS -> DurationFormat.exact(DurationFormat.secondsFromHours(numericValue))
        ChipUnit.MINUTES -> DurationFormat.exact(DurationFormat.secondsFromMinutes(numericValue))
        else -> {
            val n = com.c3.app.calc.formatExact(numericValue)
            if (unit.symbol.isEmpty()) n else "$n ${unit.symbol}"
        }
    }

    fun displayValue(): String = when (unit) {
        // time chips read as hours and minutes, never as decimal hours
        ChipUnit.HOURS -> DurationFormat.compact(DurationFormat.secondsFromHours(numericValue))
        ChipUnit.MINUTES -> DurationFormat.compact(DurationFormat.secondsFromMinutes(numericValue))
        else -> {
            val n = formatNumber(numericValue)
            if (unit.symbol.isEmpty()) n else "$n ${unit.symbol}"
        }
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
    fun add(label: String, value: Double, unit: ChipUnit, fullLabel: String = "", sourceId: String = ""): ScratchpadState =
        copy(chips = chips + ScratchpadChip(nextId, label, value, unit, fullLabel, sourceId), nextId = nextId + 1)

    fun remove(id: Long): ScratchpadState = copy(chips = chips.filterNot { it.id == id })

    /** Unpins every chip that was pinned from one of [sourceIds] (chips without a source are never touched). */
    fun removeBySource(sourceIds: Collection<String>): ScratchpadState {
        val ids = sourceIds.filter { it.isNotEmpty() }.toSet()
        return if (ids.isEmpty()) this else copy(chips = chips.filterNot { it.sourceId in ids })
    }

    fun removeLast(): ScratchpadState = copy(chips = chips.dropLast(1))

    fun clear(): ScratchpadState = copy(chips = emptyList())

    /** Renames a chip: short upper-case ribbon label (10 chars) plus the full name for the note view. Blank names are ignored. */
    fun rename(id: Long, name: String): ScratchpadState {
        val clean = name.trim()
        if (clean.isEmpty()) return this
        val short = clean.uppercase().take(10).trim()
        return copy(chips = chips.map { if (it.id == id) it.copy(label = short, fullLabel = clean) else it })
    }
}
