package pl.equivetra.app.feature.rider

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import pl.equivetra.app.core.di.AppContainer

class RiderViewModelFactory(private val container: AppContainer) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(RiderViewModel::class.java))
        return RiderViewModel(container.riderRepository) as T
    }
}
