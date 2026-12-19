package pl.equivetra.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import pl.equivetra.app.data.local.entity.ActivityEntryEntity

@Dao
interface ActivityEntryDao {
    @Query("SELECT * FROM activity_entries ORDER BY occurredAtText DESC, id DESC")
    suspend fun getAll(): List<ActivityEntryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: ActivityEntryEntity)

    @Query("DELETE FROM activity_entries WHERE id = :id")
    suspend fun deleteById(id: String)
}
