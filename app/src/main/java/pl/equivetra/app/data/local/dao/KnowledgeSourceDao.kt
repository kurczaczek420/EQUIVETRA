package pl.equivetra.app.data.local.dao
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import pl.equivetra.app.data.local.entity.KnowledgeSourceEntity
@Dao interface KnowledgeSourceDao {
 @Query("SELECT * FROM knowledge_sources ORDER BY authorityTier, title") fun observeAll(): Flow<List<KnowledgeSourceEntity>>
 @Query("SELECT * FROM knowledge_sources WHERE id IN (:ids)") suspend fun getByIds(ids: List<String>): List<KnowledgeSourceEntity>
 @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun upsert(source: KnowledgeSourceEntity)
 @Query("DELETE FROM knowledge_sources WHERE id = :id") suspend fun deleteById(id: String)
}
