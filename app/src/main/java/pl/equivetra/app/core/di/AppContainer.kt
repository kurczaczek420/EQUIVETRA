package pl.equivetra.app.core.di
import android.content.Context
import pl.equivetra.app.data.local.*
import pl.equivetra.app.data.repository.*
import pl.equivetra.app.domain.repository.*
import pl.equivetra.app.domain.usecase.CreateHorseProfile
import pl.equivetra.app.domain.usecase.DeleteHorseProfile
import pl.equivetra.app.domain.usecase.GetHorseProfiles
import pl.equivetra.app.domain.usecase.UpdateHorseProfile
class AppContainer(private val context: Context) {
 private val database: EquiVetraDatabase = DatabaseProvider.get(context)
 val horseRepository: HorseRepository = RoomHorseRepository(database.horseDao())
 val riderRepository: RiderRepository = RoomRiderRepository(database.riderDao())
 val trainingRepository: TrainingRepository = RoomTrainingRepository(database.trainingSessionDao())
 val activityEntryRepository: ActivityEntryRepository = RoomActivityEntryRepository(database.activityEntryDao())
 val careRecordRepository: CareRecordRepository = RoomCareRecordRepository(database.careRecordDao())
 val researchSourceRepository: ResearchSourceRepository = RoomResearchSourceRepository(database.researchSourceDao())
 val createHorseProfile = CreateHorseProfile(horseRepository)
 val getHorseProfiles = GetHorseProfiles(horseRepository)
 val deleteHorseProfile = DeleteHorseProfile(horseRepository)
 val updateHorseProfile = UpdateHorseProfile(horseRepository)
 suspend fun migrateLegacyHorseProfiles() { LegacyHorseMigration.run(context,database) }
 suspend fun migrateLegacyActivityEntries() { LegacyActivityMigration.run(context,database) }
 suspend fun migrateLegacyRiderProfile() { LegacyRiderMigration.run(context,database) }
}
