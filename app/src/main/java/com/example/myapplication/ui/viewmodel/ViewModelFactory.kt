package com.example.myapplication.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.myapplication.data.repository.BaseUrlRepository
import com.example.myapplication.data.repository.LibraryRepository

class ViewModelFactory(
    private val libraryRepository: LibraryRepository,
    private val baseUrlRepository: BaseUrlRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(CategoryViewModel::class.java) -> CategoryViewModel(libraryRepository) as T
            modelClass.isAssignableFrom(PublisherViewModel::class.java) -> PublisherViewModel(libraryRepository) as T
            modelClass.isAssignableFrom(WriterViewModel::class.java) -> WriterViewModel(libraryRepository) as T
            modelClass.isAssignableFrom(BookViewModel::class.java) -> BookViewModel(libraryRepository) as T
            modelClass.isAssignableFrom(SettingsViewModel::class.java) -> SettingsViewModel(baseUrlRepository) as T
            else -> throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
