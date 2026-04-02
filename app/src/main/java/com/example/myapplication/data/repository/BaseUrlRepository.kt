package com.example.myapplication.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class BaseUrlRepository(private val context: Context) {

    companion object {
        private val BASE_URL_KEY = stringPreferencesKey("base_url")
        // Defaulting to 192.168.43.1:8000 for mobile hotspot development
        private const val DEFAULT_BASE_URL = "http://192.168.43.1:8000/"
    }

    val baseUrl: Flow<String> = context.dataStore.data
        .map { preferences ->
            preferences[BASE_URL_KEY] ?: DEFAULT_BASE_URL
        }

    suspend fun updateBaseUrl(newUrl: String) {
        context.dataStore.edit { preferences ->
            preferences[BASE_URL_KEY] = if (newUrl.endsWith("/")) newUrl else "$newUrl/"
        }
    }
}
