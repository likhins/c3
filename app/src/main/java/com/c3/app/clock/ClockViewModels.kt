package com.c3.app.clock

import android.app.Application
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class StopwatchViewModel : ViewModel() {
    private val _state = MutableStateFlow(StopwatchState())
    val state: StateFlow<StopwatchState> = _state.asStateFlow()

    private fun now() = SystemClock.elapsedRealtime()

    fun toggle() = _state.update { if (it.isRunning) it.pause(now()) else it.start(now()) }
    fun lap() = _state.update { it.lap(now()) }
    fun reset() = _state.update { it.reset() }
}

class TimerViewModel(private val app: Application) : AndroidViewModel(app) {
    val engineState: StateFlow<TimerState> = TimerEngine.state

    private val _setMs = MutableStateFlow(5 * 60_000L)
    val setMs: StateFlow<Long> = _setMs.asStateFlow()

    fun setPreset(ms: Long) { _setMs.value = ms }
    fun nudge(deltaMs: Long) = _setMs.update { (it + deltaMs).coerceIn(1_000L, 99 * 3_600_000L) }

    fun start() = TimerEngine.start(app, _setMs.value)
    fun pause() = TimerEngine.pause(app)
    fun resume() = TimerEngine.resume(app)
    fun reset() = TimerEngine.reset(app)

    /** Preload a countdown (e.g. from a calendar event). Cancels any running, paused or finished timer first. */
    fun prepare(ms: Long) {
        if (TimerEngine.state.value !== TimerState.Idle) TimerEngine.reset(app)
        _setMs.value = ms.coerceIn(1_000L, 99 * 3_600_000L)
    }
}

class AlarmViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = AlarmRepository(app)
    private val scheduler = AlarmScheduler(app)

    val alarms: StateFlow<List<AlarmEntity>> =
        repo.alarms.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun save(alarm: AlarmEntity) { viewModelScope.launch { repo.save(alarm) } }
    fun setEnabled(alarm: AlarmEntity, enabled: Boolean) { viewModelScope.launch { repo.setEnabled(alarm, enabled) } }
    fun delete(id: Long) { viewModelScope.launch { repo.delete(id) } }
    fun deleteMany(ids: List<Long>) { viewModelScope.launch { repo.deleteMany(ids) } }
    fun canScheduleExact(): Boolean = scheduler.canScheduleExact()
}

/** Which Clock sub-tab is showing (0 = Alarm, 1 = Stopwatch, 2 = Timer). Lets other tabs deep-link. */
class ClockTabViewModel : ViewModel() {
    private val _tab = MutableStateFlow(0)
    val tab: StateFlow<Int> = _tab.asStateFlow()
    fun select(index: Int) { _tab.value = index }
}
