package pl.equivetra.app.data.local.dao
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import pl.equivetra.app.data.local.entity.CareRecordEntity
@Dao interface CareRecordDao {
 @Query("SELECT * FROM care_records WHERE horseId = :horseId ORDER BY occurredAtEpochMillis DESC")
 suspend fun getForHorse(horseId: String): List<CareRecordEntity>
 @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun upsert(entity: CareRecordEntity)
 @Query("DELETE FROM care_records WHERE id = :id") suspend fun deleteById(id: String)
}