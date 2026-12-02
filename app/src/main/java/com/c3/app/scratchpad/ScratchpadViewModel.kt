package com.c3.app.scratchpad

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Single shared Scratchpad owner. Persistence (Room / SavedState) lands in Phase 5. */
class ScratchpadViewModel : ViewModel() {
    private val _state = MutableStateFlow(ScratchpadState())
    val state: StateFlow<ScratchpadState> = _state.asStateFlow()

    fun addChip(label: String, value: Double, unit: ChipUnit) =
        _state.update { it.add(label, value, unit) }

    fun removeChip(id: Long) = _state.update { it.remove(id) }
    fun removeLast() = _state.update { it.removeLast() }
    fun clear() = _state.update { it.clear() }

    /** Debug seeding. */
    fun addSeed(unit: ChipUnit) = _state.update { s ->
        val (label, value) = when (unit) {
            ChipUnit.HOURS -> "FOCUS" to 2.5
            ChipUnit.MINUTES -> "BREAK" to 45.0
            ChipUnit.NUMBER -> "RATE" to 50.0
            ChipUnit.DATE_DAYS -> "DUE" to 7.0
        }
        s.add(label, value, unit)
    }
}
