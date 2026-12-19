package pl.equivetra.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import pl.equivetra.app.data.local.entity.HorseEntity

@Dao
interface HorseDao {
    @Query("SELECT * FROM horses ORDER BY name COLLATE NOCASE ASC")
    suspend fun getAll(): List<HorseEntity>

    @Query("SELECT * FROM horses WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): HorseEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: HorseEntity)

    @Query("DELETE FROM horses WHERE id = :id")
    suspend fun deleteById(id: String)
}
