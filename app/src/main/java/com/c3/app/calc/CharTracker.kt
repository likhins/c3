package com.c3.app.calc

class CharItem(val id: Long, val ch: Char)

/**
 * Gives every character of the calculator expression a stable identity so the display can animate
 * typed characters in and slide the others along. Characters kept from the old text keep their ids;
 * everything after the first difference is new.
 */
class CharTracker(initial: String) {
    private var nextId = 0L
    private var items: List<CharItem> = initial.map { CharItem(nextId++, it) }

    /** Ids below this existed before any editing happened (no entrance animation). */
    val baseId: Long = nextId

    fun diff(text: String): List<CharItem> {
        var p = 0
        while (p < items.size && p < text.length && items[p].ch == text[p]) p++
        items = items.take(p) + text.substring(p).map { CharItem(nextId++, it) }
        return items
    }
}
