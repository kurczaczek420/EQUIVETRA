package pl.equivetra.app.feature.horses

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import pl.equivetra.app.core.di.AppContainer

class HorseViewModelFactory(private val container: AppContainer) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(HorseViewModel::class.java))
        return HorseViewModel(
            container.getHorseProfiles,
            container.createHorseProfile,
            container.deleteHorseProfile,
            container.updateHorseProfile
        ) as T
    }
}
