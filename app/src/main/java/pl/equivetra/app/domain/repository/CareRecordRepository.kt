package pl.equivetra.app.domain.repository
import pl.equivetra.app.domain.model.CareRecord
interface CareRecordRepository {
 suspend fun getForHorse(horseId: String): List<CareRecord>
 suspend fun save(record: CareRecord)
 suspend fun delete(id: String)
}