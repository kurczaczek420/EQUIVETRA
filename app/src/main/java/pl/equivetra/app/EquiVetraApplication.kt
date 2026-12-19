package pl.equivetra.app

import android.app.Application
import pl.equivetra.app.core.di.AppContainer

class EquiVetraApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
