package com.c3.app.calendar

import android.content.Context
import com.c3.app.clock.C3Database
import kotlinx.coroutines.flow.Flow

class EventRepository(context: Context) {
    private val dao = C3Database.get(context.applicationContext).eventDao()

    fun observeDay(isoDate: String): Flow<List<EventEntity>> = dao.observeDay(isoDate)
    fun observeDates(fromIso: String, toIso: String): Flow<List<String>> = dao.observeDates(fromIso, toIso)
    suspend fun save(event: EventEntity) { dao.upsert(event) }
    suspend fun delete(id: Long) { dao.delete(id) }
    suspend fun deleteMany(ids: List<Long>) { dao.deleteMany(ids) }
}
