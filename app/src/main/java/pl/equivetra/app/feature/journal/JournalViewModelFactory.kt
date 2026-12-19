package pl.equivetra.app.feature.journal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import pl.equivetra.app.core.di.AppContainer

class JournalViewModelFactory(private val container: AppContainer) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(JournalViewModel::class.java))
        return JournalViewModel(container.activityEntryRepository) as T
    }
}
