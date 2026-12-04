package com.c3.app.calc

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.c3.app.scratchpad.ScratchpadChip
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Calculator state survives process death via [SavedStateHandle]. */
class CalculatorViewModel(private val handle: SavedStateHandle) : ViewModel() {
    private val _state = MutableStateFlow(
        CalcState(
            expression = handle.get<String>(KEY_EXPR).orEmpty(),
            mode = handle.get<String>(KEY_MODE)?.let { runCatching { TimeUnitMode.valueOf(it) }.getOrNull() } ?: TimeUnitMode.NUM,
            dateMode = handle.get<Boolean>(KEY_DATE) ?: false,
        ),
    )
    val state: StateFlow<CalcState> = _state.asStateFlow()

    private fun change(f: (CalcState) -> CalcState) {
        val next = f(_state.value)
        _state.value = next
        handle[KEY_EXPR] = next.expression
        handle[KEY_MODE] = next.mode.name
        handle[KEY_DATE] = next.dateMode
    }

    fun press(key: String) = change { it.press(key) }
    fun setMode(mode: TimeUnitMode) = change { it.copy(mode = mode) }
    fun toggleDate() = change { it.copy(dateMode = !it.dateMode) }

    /** Ribbon chip tapped: insert its value, converted to the active unit mode. */
    fun insertChip(chip: ScratchpadChip) = change { it.insertValue(TimeMath.chipValueFor(chip, it.mode)) }

    private companion object {
        const val KEY_EXPR = "calc_expr"
        const val KEY_MODE = "calc_mode"
        const val KEY_DATE = "calc_date"
    }
}
