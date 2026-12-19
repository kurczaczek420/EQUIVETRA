package pl.equivetra.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import pl.equivetra.app.data.local.entity.TrainingSessionEntity

@Dao
interface TrainingSessionDao {
    @Query("SELECT * FROM training_sessions WHERE horseId = :horseId ORDER BY occurredAtEpochMillis DESC")
    suspend fun getForHorse(horseId: String): List<TrainingSessionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: TrainingSessionEntity)

    @Query("DELETE FROM training_sessions WHERE id = :id")
    suspend fun deleteById(id: String)
}
