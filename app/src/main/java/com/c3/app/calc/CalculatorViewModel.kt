package com.c3.app.calc

import androidx.lifecycle.ViewModel
import com.c3.app.scratchpad.ScratchpadChip
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class CalculatorViewModel : ViewModel() {
    private val _state = MutableStateFlow(CalcState())
    val state: StateFlow<CalcState> = _state.asStateFlow()

    fun press(key: String) = _state.update { it.press(key) }
    fun setMode(mode: TimeUnitMode) = _state.update { it.copy(mode = mode) }
    fun toggleDate() = _state.update { it.copy(dateMode = !it.dateMode) }

    /** Ribbon chip tapped: insert its value, converted to the active unit mode. */
    fun insertChip(chip: ScratchpadChip) =
        _state.update { it.insertValue(TimeMath.chipValueFor(chip, it.mode)) }
}
