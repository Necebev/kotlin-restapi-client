package com.example.myapplication.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.model.Publisher
import com.example.myapplication.data.repository.LibraryRepository
import com.example.myapplication.ui.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class PublisherViewModel(private val repository: LibraryRepository) : ViewModel() {

    private val _publishersState = MutableStateFlow<UiState<List<Publisher>>>(UiState.Loading)
    val publishersState: StateFlow<UiState<List<Publisher>>> = _publishersState

    init {
        loadPublishers()
    }

    fun loadPublishers() {
        viewModelScope.launch {
            _publishersState.value = UiState.Loading
            try {
                val response = repository.getPublishers()
                if (response.code == 200) {
                    _publishersState.value = UiState.Success(response.items)
                } else {
                    _publishersState.value = UiState.Error("Error loading publishers: ${response.code}")
                }
            } catch (e: Exception) {
                _publishersState.value = UiState.Error(e.message ?: "Unknown error")
            }
        }
    }

    fun deletePublisher(id: String, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                val response = repository.deletePublisher(id)
                if (response.isSuccessful) {
                    loadPublishers() // Refresh the list after successful deletion
                } else {
                    onError("Error deleting publisher: ${response.code()}")
                }
            } catch (e: Exception) {
                onError(e.message ?: "Unknown error during deletion")
            }
        }
    }

    suspend fun getPublisher(id: String): Publisher? {
        return try {
            val response = repository.getPublisher(id)
            if (response.code == 200) {
                response.items.firstOrNull()
            } else {
                null // Or handle error appropriately
            }
        } catch (e: Exception) {
            null
        }
    }

    fun savePublisher(publisher: Publisher, isEdit: Boolean, onError: (String) -> Unit, onComplete: () -> Unit) {
        viewModelScope.launch {
            try {
                val response = if (isEdit) {
                    repository.updatePublisher(publisher.id, publisher)
                } else {
                    repository.createPublisher(publisher)
                }
                if (response.isSuccessful) {
                    onComplete()
                    loadPublishers() // Refresh the list after save
                } else {
                    onError("Error saving publisher: ${response.code()}")
                }
            } catch (e: Exception) {
                onError(e.message ?: "Unknown error during saving")
            }
        }
    }
}
