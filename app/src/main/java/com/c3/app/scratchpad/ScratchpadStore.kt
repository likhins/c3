package com.c3.app.scratchpad

import android.content.Context
import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.migration.Migration
import androidx.room.withTransaction
import androidx.sqlite.db.SupportSQLiteDatabase
import com.c3.app.clock.C3Database

@Entity(tableName = "scratchpad_chips")
data class ScratchpadChipEntity(
    @PrimaryKey val id: Long,
    val label: String,
    val numericValue: Double,
    val unit: String,
    @ColumnInfo(defaultValue = "") val fullLabel: String = "",
    @ColumnInfo(defaultValue = "") val sourceId: String = "",
)

@Dao
interface ScratchpadDao {
    @Query("SELECT * FROM scratchpad_chips ORDER BY id")
    suspend fun getAll(): List<ScratchpadChipEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(chips: List<ScratchpadChipEntity>)

    @Query("DELETE FROM scratchpad_chips")
    suspend fun clear()
}

val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `scratchpad_chips` (" +
                "`id` INTEGER NOT NULL, " +
                "`label` TEXT NOT NULL, " +
                "`numericValue` REAL NOT NULL, " +
                "`unit` TEXT NOT NULL, " +
                "PRIMARY KEY(`id`))",
        )
    }
}

val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE `scratchpad_chips` ADD COLUMN `fullLabel` TEXT NOT NULL DEFAULT ''")
    }
}

val MIGRATION_4_5 = object : Migration(4, 5) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE `scratchpad_chips` ADD COLUMN `sourceId` TEXT NOT NULL DEFAULT ''")
    }
}

fun ScratchpadChip.toEntity() = ScratchpadChipEntity(id, label, numericValue, unit.name, fullLabel, sourceId)

fun ScratchpadChipEntity.toChip() = ScratchpadChip(
    id = id,
    label = label,
    numericValue = numericValue,
    unit = runCatching { ChipUnit.valueOf(unit) }.getOrDefault(ChipUnit.NUMBER),
    fullLabel = fullLabel,
    sourceId = sourceId,
)

fun List<ScratchpadChipEntity>.toState(): ScratchpadState {
    val chips = map { it.toChip() }
    return ScratchpadState(chips = chips, nextId = (chips.maxOfOrNull { it.id } ?: 0L) + 1L)
}

class ScratchpadRepository(context: Context) {
    private val db = C3Database.get(context.applicationContext)
    private val dao = db.scratchpadDao()

    suspend fun load(): ScratchpadState = dao.getAll().toState()

    suspend fun save(state: ScratchpadState) {
        db.withTransaction {
            dao.clear()
            dao.insertAll(state.chips.map { it.toEntity() })
        }
    }
}
