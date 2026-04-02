package com.example.myapplication.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.model.*
import com.example.myapplication.data.repository.LibraryRepository
import com.example.myapplication.ui.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class BookViewModel(private val repository: LibraryRepository) : ViewModel() {

    private val _booksState = MutableStateFlow<UiState<List<Book>>>(UiState.Loading)
    val booksState: StateFlow<UiState<List<Book>>> = _booksState

    fun loadBooks() {
        viewModelScope.launch {
            _booksState.value = UiState.Loading
            try {
                val response = repository.getBooks()
                if (response.code == 200) {
                    _booksState.value = UiState.Success(response.items)
                } else {
                    _booksState.value = UiState.Error("Error loading books: ${response.code}")
                }
            } catch (e: Exception) {
                _booksState.value = UiState.Error(e.message ?: "Unknown error")
            }
        }
    }

    fun loadBooksByCategory(categoryId: String) {
        viewModelScope.launch {
            _booksState.value = UiState.Loading
            try {
                val response = repository.getBooksByCategory(categoryId)
                if (response.code == 200) {
                    _booksState.value = UiState.Success(response.items)
                } else {
                    _booksState.value = UiState.Error("Error loading books by category: ${response.code}")
                }
            } catch (e: Exception) {
                _booksState.value = UiState.Error(e.message ?: "Unknown error")
            }
        }
    }

    fun loadBooksByPublisher(publisherId: String) {
        viewModelScope.launch {
            _booksState.value = UiState.Loading
            try {
                val response = repository.getBooksByPublisher(publisherId)
                if (response.code == 200) {
                    _booksState.value = UiState.Success(response.items)
                } else {
                    _booksState.value = UiState.Error("Error loading books by publisher: ${response.code}")
                }
            } catch (e: Exception) {
                _booksState.value = UiState.Error(e.message ?: "Unknown error")
            }
        }
    }

    fun loadBooksByWriter(writerId: String) {
        viewModelScope.launch {
            _booksState.value = UiState.Loading
            try {
                val response = repository.getBooksByWriter(writerId)
                if (response.code == 200) {
                    _booksState.value = UiState.Success(response.items)
                } else {
                    _booksState.value = UiState.Error("Error loading books by writer: ${response.code}")
                }
            } catch (e: Exception) {
                _booksState.value = UiState.Error(e.message ?: "Unknown error")
            }
        }
    }

    fun deleteBook(id: String, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                val response = repository.deleteBook(id)
                if (response.isSuccessful) {
                    loadBooks() // Refresh the list after successful deletion
                } else {
                    onError("Delete failed: ${response.code()}")
                }
            } catch (e: Exception) {
                onError("Network error during deletion: ${e.message}")
            }
        }
    }

    suspend fun getBook(id: String): Book? {
        return try {
            val response = repository.getBook(id)
            if (response.code == 200) {
                response.items.firstOrNull()
            } else {
                null // Or handle error appropriately
            }
        } catch (e: Exception) {
            null
        }
    }

    fun saveBook(book: Book, isEdit: Boolean, onError: (String) -> Unit, onComplete: () -> Unit) {
        book.content = book.coverImage?.length.toString()
        viewModelScope.launch {
            try {
                val response = if (isEdit) {
                    repository.updateBook(book.id, book)

                } else {
                    repository.createBook(book)
                }
                if (response.isSuccessful) {
                    onComplete()
                    loadBooks() // Refresh the list after save
                } else {
                    onError("Save failed: ${response.code()} ${response.message()}")
                }
            } catch (e: Exception) {
                onError("Network error: ${e.message}")
            }
        }
    }

    // Helpers for form
    suspend fun getCategories(): List<Category> {
        return try {
            val response = repository.getCategories()
            if (response.code == 200) response.items else emptyList()
        } catch (e: Exception) { emptyList() }
    }
    suspend fun getPublishers(): List<Publisher> {
        return try {
            val response = repository.getPublishers()
            if (response.code == 200) response.items else emptyList()
        } catch (e: Exception) { emptyList() }
    }
    suspend fun getWriters(): List<Writer> {
        return try {
            val response = repository.getWriters()
            if (response.code == 200) response.items else emptyList()
        } catch (e: Exception) { emptyList() }
    }
}
