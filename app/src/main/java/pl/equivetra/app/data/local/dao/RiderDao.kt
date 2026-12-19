package pl.equivetra.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import pl.equivetra.app.data.local.entity.RiderEntity

@Dao
interface RiderDao {
    @Query("SELECT * FROM rider_profiles ORDER BY updatedAtEpochMillis DESC LIMIT 1")
    suspend fun getCurrent(): RiderEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: RiderEntity)

    @Query("DELETE FROM rider_profiles")
    suspend fun deleteAll()
}
