package pl.equivetra.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import pl.equivetra.app.data.local.dao.CareRecordDao
import pl.equivetra.app.data.local.dao.ActivityEntryDao
import pl.equivetra.app.data.local.dao.HorseDao
import pl.equivetra.app.data.local.dao.RiderDao
import pl.equivetra.app.data.local.dao.TrainingSessionDao
import pl.equivetra.app.data.local.dao.ResearchSourceDao
import pl.equivetra.app.data.local.dao.KnowledgeSourceDao
import pl.equivetra.app.data.local.dao.KnowledgeRuleDao
import pl.equivetra.app.data.local.entity.CareRecordEntity
import pl.equivetra.app.data.local.entity.ActivityEntryEntity
import pl.equivetra.app.data.local.entity.HorseEntity
import pl.equivetra.app.data.local.entity.RiderEntity
import pl.equivetra.app.data.local.entity.TrainingSessionEntity
import pl.equivetra.app.data.local.entity.ResearchSourceEntity
import pl.equivetra.app.data.local.entity.KnowledgeSourceEntity
import pl.equivetra.app.data.local.entity.KnowledgeRuleEntity
import pl.equivetra.app.data.local.entity.ArenaLayoutEntity
import pl.equivetra.app.data.local.dao.ArenaLayoutDao

@Database(
    entities = [HorseEntity::class, RiderEntity::class, TrainingSessionEntity::class, ActivityEntryEntity::class, CareRecordEntity::class, ResearchSourceEntity::class, KnowledgeSourceEntity::class, KnowledgeRuleEntity::class, ArenaLayoutEntity::class],
    version = 6,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class EquiVetraDatabase : RoomDatabase() {
    abstract fun horseDao(): HorseDao
    abstract fun riderDao(): RiderDao
    abstract fun trainingSessionDao(): TrainingSessionDao
    abstract fun activityEntryDao(): ActivityEntryDao
    abstract fun careRecordDao(): CareRecordDao
    abstract fun researchSourceDao(): ResearchSourceDao
    abstract fun knowledgeSourceDao(): KnowledgeSourceDao
    abstract fun knowledgeRuleDao(): KnowledgeRuleDao
    abstract fun arenaLayoutDao(): ArenaLayoutDao
}
