package com.example.myapplication.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.repository.BaseUrlRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(private val repository: BaseUrlRepository) : ViewModel() {

    val baseUrl: StateFlow<String> = repository.baseUrl.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ""
    )

    fun updateBaseUrl(newUrl: String) {
        viewModelScope.launch {
            repository.updateBaseUrl(newUrl)
        }
    }
}
