package com.example.myapplication.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.model.Category
import com.example.myapplication.data.repository.LibraryRepository
import com.example.myapplication.ui.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class CategoryViewModel(private val repository: LibraryRepository) : ViewModel() {

    private val _categoriesState = MutableStateFlow<UiState<List<Category>>>(UiState.Loading)
    val categoriesState: StateFlow<UiState<List<Category>>> = _categoriesState

    fun loadCategories() {
        viewModelScope.launch {
            _categoriesState.value = UiState.Loading
            try {
                val response = repository.getCategories()
                _categoriesState.value = UiState.Success(response.items)
            } catch (e: Exception) {
                _categoriesState.value = UiState.Error("Refresh failed: ${e.message}")
            }
        }
    }

    fun deleteCategory(id: String, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                val response = repository.deleteCategory(id)
                if (response.isSuccessful) {
                    loadCategories()
                } else {
                    onError("Delete failed: ${response.code()}. Note: You cannot delete a category that still has books.")
                }
            } catch (e: Exception) {
                onError("Network error: ${e.message}")
            }
        }
    }

    suspend fun getCategory(id: String) = repository.getCategory(id).items.firstOrNull()

    fun saveCategory(category: Category, isEdit: Boolean, onError: (String) -> Unit, onComplete: () -> Unit) {
        viewModelScope.launch {
            try {
                val response = if (isEdit) repository.updateCategory(category.id, category) else repository.createCategory(category)
                if (response.isSuccessful) {
                    onComplete()
                    loadCategories()
                } else {
                    onError("Save failed: ${response.code()}")
                }
            } catch (e: Exception) {
                onError("Error: ${e.message}")
            }
        }
    }
}
