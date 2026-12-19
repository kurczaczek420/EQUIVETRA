package pl.equivetra.app.feature.care
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import pl.equivetra.app.core.di.AppContainer
class CareViewModelFactory(private val container: AppContainer) : ViewModelProvider.Factory {
 @Suppress("UNCHECKED_CAST")
 override fun <T : ViewModel> create(modelClass: Class<T>): T {
  if (modelClass.isAssignableFrom(CareViewModel::class.java)) return CareViewModel(container.careRecordRepository) as T
  throw IllegalArgumentException("Unknown ViewModel class")
 }
}