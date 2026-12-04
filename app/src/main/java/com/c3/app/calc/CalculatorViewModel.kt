package com.c3.app.calc

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import com.c3.app.scratchpad.ScratchpadChip
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Calculator state is written to SharedPreferences on every change. (SavedStateHandle is not enough:
 * swiping the app away from Recents is a user-initiated close and discards saved instance state.)
 */
class CalculatorViewModel(app: Application) : AndroidViewModel(app) {
    private val prefs = app.getSharedPreferences("c3_calculator", Context.MODE_PRIVATE)

    private val _state = MutableStateFlow(
        CalcState(
            expression = prefs.getString(KEY_EXPR, "").orEmpty(),
            mode = prefs.getString(KEY_MODE, null)
                ?.let { runCatching { TimeUnitMode.valueOf(it) }.getOrNull() } ?: TimeUnitMode.NUM,
            dateMode = prefs.getBoolean(KEY_DATE, false),
        ),
    )
    val state: StateFlow<CalcState> = _state.asStateFlow()

    private fun change(f: (CalcState) -> CalcState) {
        val next = f(_state.value)
        _state.value = next
        prefs.edit()
            .putString(KEY_EXPR, next.expression)
            .putString(KEY_MODE, next.mode.name)
            .putBoolean(KEY_DATE, next.dateMode)
            .apply()
    }

    fun press(key: String) = change { it.press(key) }
    fun setMode(mode: TimeUnitMode) = change { it.copy(mode = mode) }
    fun toggleDate() = change { it.copy(dateMode = !it.dateMode) }

    /** Ribbon chip tapped: insert its value, converted to the active unit mode. */
    fun insertChip(chip: ScratchpadChip) = change { it.insertValue(TimeMath.chipValueFor(chip, it.mode)) }

    private companion object {
        const val KEY_EXPR = "expr"
        const val KEY_MODE = "mode"
        const val KEY_DATE = "date"
    }
}
