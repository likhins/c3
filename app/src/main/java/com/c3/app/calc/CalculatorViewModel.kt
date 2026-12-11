package com.c3.app.calc

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Calculator state and history are written to SharedPreferences on every change, so they survive
 * the app being swiped away from Recents.
 */
class CalculatorViewModel(app: Application) : AndroidViewModel(app) {
    private val prefs = app.getSharedPreferences("c3_calculator", Context.MODE_PRIVATE)

    private val _state = MutableStateFlow(
        CalcState(
            expression = prefs.getString(KEY_EXPR, "").orEmpty(),
            degrees = prefs.getBoolean(KEY_DEG, true),
        ),
    )
    val state: StateFlow<CalcState> = _state.asStateFlow()

    private val _history = MutableStateFlow(HistoryCodec.decode(prefs.getString(KEY_HISTORY, "").orEmpty()))
    val history: StateFlow<List<HistoryItem>> = _history.asStateFlow()

    private fun change(f: (CalcState) -> CalcState) {
        val next = f(_state.value)
        _state.value = next
        prefs.edit()
            .putString(KEY_EXPR, next.expression)
            .putBoolean(KEY_DEG, next.degrees)
            .apply()
    }

    fun press(key: String) {
        val before = _state.value
        change { it.press(key) }
        val after = _state.value
        if (key == "=" && after.justEvaluated && !before.justEvaluated) addHistory(before.expression, after.expression)
    }

    /** History row tapped: drop its result into the calculator. */
    fun useHistory(item: HistoryItem) = change { s ->
        val v = item.result.replace(CalcKeys.MINUS, '-').toDoubleOrNull()
        if (v == null) s else s.insertValue(v)
    }

    private val _historyOpen = MutableStateFlow(false)
    val historyOpen: StateFlow<Boolean> = _historyOpen.asStateFlow()
    fun setHistoryOpen(open: Boolean) { _historyOpen.value = open }

    fun deleteHistory(keys: Set<String>) {
        val next = _history.value.filterNot { it.key in keys }
        _history.value = next
        prefs.edit().putString(KEY_HISTORY, HistoryCodec.encode(next)).apply()
    }

    fun clearHistory() {
        _history.value = emptyList()
        prefs.edit().remove(KEY_HISTORY).apply()
    }

    private fun addHistory(expression: String, result: String) {
        val current = _history.value
        if (current.firstOrNull()?.let { it.expression == expression && it.result == result } == true) return
        val next = (listOf(HistoryItem(expression, result, System.currentTimeMillis())) + current).take(HistoryCodec.MAX_ITEMS)
        _history.value = next
        prefs.edit().putString(KEY_HISTORY, HistoryCodec.encode(next)).apply()
    }

    private companion object {
        const val KEY_EXPR = "expr"
        const val KEY_DEG = "deg"
        const val KEY_HISTORY = "history"
    }
}
