package com.c3.app.calendar

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

@OptIn(ExperimentalCoroutinesApi::class)
class CalendarViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = EventRepository(app)

    private val _selected = MutableStateFlow(LocalDate.now())
    val selectedDate: StateFlow<LocalDate> = _selected.asStateFlow()

    private val _month = MutableStateFlow(YearMonth.now())
    val visibleMonth: StateFlow<YearMonth> = _month.asStateFlow()

    val dayEvents: StateFlow<List<EventEntity>> = _selected
        .flatMapLatest { repo.observeDay(it.toString()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** ISO dates in the visible month that have at least one event. */
    val eventDates: StateFlow<Set<String>> = _month
        .flatMapLatest { m -> repo.observeDates(m.atDay(1).toString(), m.atEndOfMonth().toString()) }
        .map { it.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    fun select(date: LocalDate) {
        _selected.value = date
        _month.value = YearMonth.from(date)
    }

    fun goToday() = select(LocalDate.now())
    fun prevMonth() = _month.update { it.minusMonths(1) }
    fun nextMonth() = _month.update { it.plusMonths(1) }

    fun save(event: EventEntity) { viewModelScope.launch { repo.save(event) } }
    fun delete(id: Long) { viewModelScope.launch { repo.delete(id) } }
    fun deleteMany(ids: List<Long>) { viewModelScope.launch { repo.deleteMany(ids) } }
}
