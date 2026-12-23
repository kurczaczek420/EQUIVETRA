package pl.equivetra.app.data.repository
import kotlinx.coroutines.flow.Flow
import pl.equivetra.app.data.local.dao.KnowledgeRuleDao
import pl.equivetra.app.data.local.dao.KnowledgeSourceDao
import pl.equivetra.app.data.local.entity.KnowledgeRuleEntity
import pl.equivetra.app.data.local.entity.KnowledgeSourceEntity
class KnowledgeRepository(private val sourceDao: KnowledgeSourceDao, private val ruleDao: KnowledgeRuleDao) {
 fun observeSources(): Flow<List<KnowledgeSourceEntity>> = sourceDao.observeAll()
 fun observeVerifiedRules(): Flow<List<KnowledgeRuleEntity>> = ruleDao.observeVerified()
 suspend fun getVerifiedRules(): List<KnowledgeRuleEntity> = ruleDao.getVerified()
 suspend fun saveSource(source: KnowledgeSourceEntity) = sourceDao.upsert(source)
 suspend fun saveRule(rule: KnowledgeRuleEntity) = ruleDao.upsert(rule)
 suspend fun deleteSource(id: String) = sourceDao.deleteById(id)
 suspend fun deleteRule(id: String) = ruleDao.deleteById(id)
}
