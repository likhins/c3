package com.c3.app.clock

import android.content.Context
import kotlinx.coroutines.flow.Flow

class AlarmRepository(context: Context) {
    private val app = context.applicationContext
    private val dao = C3Database.get(app).alarmDao()
    private val scheduler = AlarmScheduler(app)

    val alarms: Flow<List<AlarmEntity>> = dao.observeAll()

    suspend fun get(id: Long): AlarmEntity? = dao.get(id)

    suspend fun save(alarm: AlarmEntity) {
        val id = dao.upsert(alarm)
        val saved = alarm.copy(id = id)
        if (saved.enabled) scheduler.schedule(saved) else scheduler.cancel(saved.id)
    }

    suspend fun setEnabled(alarm: AlarmEntity, enabled: Boolean) {
        dao.setEnabled(alarm.id, enabled)
        if (enabled) scheduler.schedule(alarm.copy(enabled = true)) else scheduler.cancel(alarm.id)
    }

    suspend fun delete(id: Long) {
        scheduler.cancel(id)
        dao.delete(id)
    }

    /** After an alarm rings: one-time alarms switch off, repeating ones schedule the next day. */
    suspend fun afterFire(alarm: AlarmEntity) {
        if (alarm.daysMask == 0) dao.setEnabled(alarm.id, false) else scheduler.schedule(alarm)
    }

    suspend fun rescheduleAll() {
        dao.getEnabled().forEach { scheduler.schedule(it) }
    }
}
