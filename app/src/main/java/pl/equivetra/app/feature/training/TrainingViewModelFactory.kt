package pl.equivetra.app.feature.training

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import pl.equivetra.app.core.di.AppContainer

class TrainingViewModelFactory(private val container: AppContainer) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TrainingViewModel::class.java)) {
            return TrainingViewModel(container.trainingRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
