package com.c3.app.calendar

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

/** [date] is ISO yyyy-MM-dd; [startMinutes] is minutes after midnight. */
@Entity(tableName = "events")
data class EventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val date: String,
    val startMinutes: Int,
    val durationMinutes: Int,
    val hourlyRateOrTag: String = "",
)

@Dao
interface EventDao {
    @Query("SELECT * FROM events WHERE date = :date ORDER BY startMinutes")
    fun observeDay(date: String): Flow<List<EventEntity>>

    @Query("SELECT DISTINCT date FROM events WHERE date >= :fromDate AND date <= :toDate")
    fun observeDates(fromDate: String, toDate: String): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(event: EventEntity): Long

    @Query("DELETE FROM events WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("DELETE FROM events WHERE id IN (:ids)")
    suspend fun deleteMany(ids: List<Long>)
}

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `events` (" +
                "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`title` TEXT NOT NULL, " +
                "`date` TEXT NOT NULL, " +
                "`startMinutes` INTEGER NOT NULL, " +
                "`durationMinutes` INTEGER NOT NULL, " +
                "`hourlyRateOrTag` TEXT NOT NULL)",
        )
    }
}
