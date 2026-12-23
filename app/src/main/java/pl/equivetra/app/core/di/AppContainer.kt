package pl.equivetra.app.core.di

import android.content.Context
import android.net.Uri
import pl.equivetra.app.data.local.LocalBackupExporter
import pl.equivetra.app.data.local.LocalBackupImporter
import pl.equivetra.app.data.local.DatabaseProvider
import pl.equivetra.app.data.local.EquiVetraDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import pl.equivetra.app.data.local.LegacyHorseMigration
import pl.equivetra.app.data.local.LegacyActivityMigration
import pl.equivetra.app.data.local.LegacyRiderMigration
import pl.equivetra.app.data.repository.RoomCareRecordRepository
import pl.equivetra.app.data.repository.RoomActivityEntryRepository
import pl.equivetra.app.data.repository.RoomHorseRepository
import pl.equivetra.app.data.repository.RoomRiderRepository
import pl.equivetra.app.data.repository.RoomTrainingRepository
import pl.equivetra.app.data.repository.ResearchSourceRepository
import pl.equivetra.app.data.repository.KnowledgeRepository
import pl.equivetra.app.data.repository.ArenaLayoutRepository
import pl.equivetra.app.domain.repository.CareRecordRepository
import pl.equivetra.app.domain.repository.ActivityEntryRepository
import pl.equivetra.app.domain.repository.HorseRepository
import pl.equivetra.app.domain.repository.RiderRepository
import pl.equivetra.app.domain.repository.TrainingRepository
import pl.equivetra.app.domain.usecase.CreateHorseProfile
import pl.equivetra.app.domain.usecase.DeleteHorseProfile
import pl.equivetra.app.domain.usecase.GetHorseProfiles
import pl.equivetra.app.domain.usecase.UpdateHorseProfile

/** Lightweight manual dependency injection; can be replaced without changing domain contracts. */
class AppContainer(private val context: Context) {
    private val database: EquiVetraDatabase = DatabaseProvider.get(context)

    val horseRepository: HorseRepository = RoomHorseRepository(database.horseDao())
    val riderRepository: RiderRepository = RoomRiderRepository(database.riderDao())
    val trainingRepository: TrainingRepository = RoomTrainingRepository(database.trainingSessionDao())
    val activityEntryRepository: ActivityEntryRepository = RoomActivityEntryRepository(database.activityEntryDao())
    val careRecordRepository: CareRecordRepository = RoomCareRecordRepository(database.careRecordDao())
    val researchSourceRepository = ResearchSourceRepository(database.researchSourceDao())
    val knowledgeRepository = KnowledgeRepository(database.knowledgeSourceDao(), database.knowledgeRuleDao())
    val arenaLayoutRepository = ArenaLayoutRepository(database.arenaLayoutDao())

    val createHorseProfile = CreateHorseProfile(horseRepository)
    val getHorseProfiles = GetHorseProfiles(horseRepository)
    val deleteHorseProfile = DeleteHorseProfile(horseRepository)
    val updateHorseProfile = UpdateHorseProfile(horseRepository)

    suspend fun exportLocalBackup(destination: Uri) { LocalBackupExporter(database, context.contentResolver).export(destination) }

    suspend fun restoreLocalBackup(source: Uri): Int = LocalBackupImporter(database, context.contentResolver).restore(source)

    suspend fun migrateLegacyHorseProfiles() { LegacyHorseMigration.run(context, database) }
    suspend fun migrateLegacyActivityEntries() { LegacyActivityMigration.run(context, database) }
    suspend fun migrateLegacyRiderProfile() { LegacyRiderMigration.run(context, database) }
}
