package com.c3.app.scratchpad

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Single shared Scratchpad owner. Chips are restored from Room on start and saved on every change. */
class ScratchpadViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = ScratchpadRepository(app)
    private val _state = MutableStateFlow(ScratchpadState())
    val state: StateFlow<ScratchpadState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val saved = try { repo.load() } catch (e: Exception) { ScratchpadState() }
            _state.update { cur ->
                if (cur.chips.isEmpty()) saved.copy(nextId = maxOf(saved.nextId, cur.nextId)) else cur
            }
            // Start persisting only after the restore, so an empty initial state never wipes saved chips.
            _state.collect { repo.save(it) }
        }
    }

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
