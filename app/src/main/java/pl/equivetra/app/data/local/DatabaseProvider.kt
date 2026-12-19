package pl.equivetra.app.data.local

import android.content.Context
import androidx.room.Room

/** Creates an empty local database. No pre-population callback is configured. */
object DatabaseProvider {
    @Volatile
    private var instance: EquiVetraDatabase? = null

    fun get(context: Context): EquiVetraDatabase =
        instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                EquiVetraDatabase::class.java,
                "equivetra.db"
            ).build().also { instance = it }
        }
}
