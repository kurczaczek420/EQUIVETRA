package pl.equivetra.app.data.local.dao
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import pl.equivetra.app.data.local.entity.KnowledgeRuleEntity
@Dao interface KnowledgeRuleDao {
 @Query("SELECT * FROM knowledge_rules WHERE reviewState = 'VERIFIED' ORDER BY confidenceScore DESC") fun observeVerified(): Flow<List<KnowledgeRuleEntity>>
 @Query("SELECT * FROM knowledge_rules WHERE reviewState = 'VERIFIED'") suspend fun getVerified(): List<KnowledgeRuleEntity>
 @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun upsert(rule: KnowledgeRuleEntity)
 @Query("DELETE FROM knowledge_rules WHERE id = :id") suspend fun deleteById(id: String)
}
