package com.c3.app.clock

import android.content.Context
import com.c3.app.widget.C3Widget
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
        C3Widget.requestUpdate(app)
    }

    suspend fun setEnabled(alarm: AlarmEntity, enabled: Boolean) {
        dao.setEnabled(alarm.id, enabled)
        if (enabled) scheduler.schedule(alarm.copy(enabled = true)) else scheduler.cancel(alarm.id)
        C3Widget.requestUpdate(app)
    }

    suspend fun delete(id: Long) {
        scheduler.cancel(id)
        dao.delete(id)
        C3Widget.requestUpdate(app)
    }

    suspend fun deleteMany(ids: List<Long>) {
        ids.forEach { scheduler.cancel(it) }
        dao.deleteMany(ids)
        C3Widget.requestUpdate(app)
    }

    /** After an alarm rings: one-time alarms switch off, repeating ones schedule the next day. */
    suspend fun afterFire(alarm: AlarmEntity) {
        if (alarm.daysMask == 0) dao.setEnabled(alarm.id, false) else scheduler.schedule(alarm)
        C3Widget.requestUpdate(app)
    }

    suspend fun rescheduleAll() {
        dao.getEnabled().forEach { scheduler.schedule(it) }
        C3Widget.requestUpdate(app)
    }
}
