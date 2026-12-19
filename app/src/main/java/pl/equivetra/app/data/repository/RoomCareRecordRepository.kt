package pl.equivetra.app.data.repository
import pl.equivetra.app.data.local.dao.CareRecordDao
import pl.equivetra.app.data.local.entity.CareRecordEntity
import pl.equivetra.app.domain.model.CareRecord
import pl.equivetra.app.domain.repository.CareRecordRepository
class RoomCareRecordRepository(private val dao: CareRecordDao) : CareRecordRepository {
 override suspend fun getForHorse(horseId: String): List<CareRecord> = dao.getForHorse(horseId).map { it.toDomain() }
 override suspend fun save(record: CareRecord) { dao.upsert(record.toEntity()) }
 override suspend fun delete(id: String) { dao.deleteById(id) }
}
private fun CareRecordEntity.toDomain() = CareRecord(id, horseId, recordType, title, occurredAtEpochMillis, provider, nextDueAtEpochMillis, notes)
private fun CareRecord.toEntity() = CareRecordEntity(id, horseId, recordType, title, occurredAtEpochMillis, provider, nextDueAtEpochMillis, notes)