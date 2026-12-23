package pl.equivetra.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import pl.equivetra.app.data.local.entity.ArenaLayoutEntity

@Dao
interface ArenaLayoutDao {
    @Query("SELECT * FROM arena_layouts ORDER BY updatedAtEpochMillis DESC, name COLLATE NOCASE ASC")
    suspend fun getAll(): List<ArenaLayoutEntity>

    @Query("SELECT * FROM arena_layouts WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): ArenaLayoutEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(layout: ArenaLayoutEntity)

    @Query("DELETE FROM arena_layouts WHERE id = :id")
    suspend fun deleteById(id: String)
}
