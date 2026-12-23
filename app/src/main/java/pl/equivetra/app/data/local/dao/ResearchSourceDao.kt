package pl.equivetra.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import pl.equivetra.app.data.local.entity.ResearchSourceEntity

@Dao
interface ResearchSourceDao {
    @Query("SELECT * FROM research_sources ORDER BY createdAtEpochMillis DESC")
    suspend fun getAll(): List<ResearchSourceEntity>
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(source: ResearchSourceEntity)
    @Query("DELETE FROM research_sources WHERE id = :id")
    suspend fun deleteById(id: String)
}
