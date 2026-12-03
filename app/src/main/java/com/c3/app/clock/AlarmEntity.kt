package com.c3.app.clock

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import com.c3.app.calendar.EventDao
import com.c3.app.calendar.EventEntity
import com.c3.app.calendar.MIGRATION_1_2
import android.content.Context
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "alarms")
data class AlarmEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val hour: Int,
    val minute: Int,
    val label: String = "",
    val enabled: Boolean = true,
    val daysMask: Int = 0,
)

@Dao
interface AlarmDao {
    @Query("SELECT * FROM alarms ORDER BY hour, minute")
    fun observeAll(): Flow<List<AlarmEntity>>

    @Query("SELECT * FROM alarms WHERE id = :id")
    suspend fun get(id: Long): AlarmEntity?

    @Query("SELECT * FROM alarms WHERE enabled = 1")
    suspend fun getEnabled(): List<AlarmEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(alarm: AlarmEntity): Long

    @Query("DELETE FROM alarms WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("UPDATE alarms SET enabled = :enabled WHERE id = :id")
    suspend fun setEnabled(id: Long, enabled: Boolean)
}

@Database(entities = [AlarmEntity::class, EventEntity::class], version = 2, exportSchema = false)
abstract class C3Database : RoomDatabase() {
    abstract fun alarmDao(): AlarmDao
    abstract fun eventDao(): EventDao

    companion object {
        @Volatile private var instance: C3Database? = null

        fun get(context: Context): C3Database = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, C3Database::class.java, "c3.db")
                .addMigrations(MIGRATION_1_2).build().also { instance = it }
        }
    }
}
