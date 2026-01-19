package com.example.educationalpracticemobile.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "favorites")

class FavoritesDataStore(private val context: Context) {
    private val favoritesKey = stringSetPreferencesKey("favorite_groups")

    suspend fun addFavorite(groupName: String) {
        context.dataStore.edit { preferences ->
            val currentFavorites = preferences[favoritesKey] ?: emptySet()
            preferences[favoritesKey] = currentFavorites + groupName
        }
    }

    suspend fun removeFavorite(groupName: String) {
        context.dataStore.edit { preferences ->
            val currentFavorites = preferences[favoritesKey] ?: emptySet()
            preferences[favoritesKey] = currentFavorites - groupName
        }
    }

    fun getFavorites(): Flow<Set<String>> {
        return context.dataStore.data.map { preferences ->
            preferences[favoritesKey] ?: emptySet()
        }
    }

    suspend fun clearFavorites() {
        context.dataStore.edit { preferences ->
            preferences.remove(favoritesKey)
        }
    }
}