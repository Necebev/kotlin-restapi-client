package com.example.myapplication.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.model.Writer
import com.example.myapplication.data.repository.LibraryRepository
import com.example.myapplication.ui.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class WriterViewModel(private val repository: LibraryRepository) : ViewModel() {

    private val _writersState = MutableStateFlow<UiState<List<Writer>>>(UiState.Loading)
    val writersState: StateFlow<UiState<List<Writer>>> = _writersState

    init {
        loadWriters()
    }

    fun loadWriters() {
        viewModelScope.launch {
            _writersState.value = UiState.Loading
            try {
                val response = repository.getWriters()
                if (response.code == 200) {
                    _writersState.value = UiState.Success(response.items)
                } else {
                    _writersState.value = UiState.Error("Error loading writers: ${response.code}")
                }
            } catch (e: Exception) {
                _writersState.value = UiState.Error(e.message ?: "Unknown error")
            }
        }
    }

    fun deleteWriter(id: String, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                val response = repository.deleteWriter(id)
                if (response.isSuccessful) {
                    loadWriters() // Refresh the list after successful deletion
                } else {
                    onError("Error deleting writer: ${response.code()}")
                }
            } catch (e: Exception) {
                onError(e.message ?: "Unknown error during deletion")
            }
        }
    }

    suspend fun getWriter(id: String): Writer? {
        return try {
            val response = repository.getWriter(id)
            if (response.code == 200) {
                response.items.firstOrNull()
            } else {
                null // Or handle error appropriately
            }
        } catch (e: Exception) {
            null
        }
    }

    fun saveWriter(writer: Writer, isEdit: Boolean, onError: (String) -> Unit, onComplete: () -> Unit) {
        viewModelScope.launch {
            try {
                val response = if (isEdit) {
                    repository.updateWriter(writer.id, writer)
                } else {
                    repository.createWriter(writer)
                }
                if (response.isSuccessful) {
                    onComplete()
                    loadWriters() // Refresh the list after save
                } else {
                    onError("Error saving writer: ${response.code()}")
                }
            } catch (e: Exception) {
                onError(e.message ?: "Unknown error during saving")
            }
        }
    }
}
