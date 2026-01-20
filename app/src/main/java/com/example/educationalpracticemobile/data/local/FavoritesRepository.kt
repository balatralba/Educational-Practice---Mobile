package com.example.educationalpracticemobile.data.local

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "favorites_prefs")

class FavoritesRepository(context: Context) {
    private val dataStore = context.dataStore
    private val favoritesKey = stringSetPreferencesKey("favorite_groups")

    // Получить список избранных групп
    val favorites: Flow<Set<String>> = dataStore.data
        .map { preferences ->
            preferences[favoritesKey] ?: emptySet()
        }

    // Добавить группу в избранное
    suspend fun addFavorite(group: String) {
        dataStore.edit { preferences ->
            val currentFavorites = preferences[favoritesKey] ?: emptySet()
            preferences[favoritesKey] = currentFavorites + group
        }
    }

    // Удалить группу из избранного
    suspend fun removeFavorite(group: String) {
        dataStore.edit { preferences ->
            val currentFavorites = preferences[favoritesKey] ?: emptySet()
            preferences[favoritesKey] = currentFavorites - group
        }
    }

    // Проверить, является ли группа избранной
    suspend fun isFavorite(group: String): Boolean {
        val currentFavorites = dataStore.data.map { it[favoritesKey] ?: emptySet() }
        return group in currentFavorites.first()
    }

    // Получить список избранных
    suspend fun getFavoritesList(): Set<String> {
        return dataStore.data.map { it[favoritesKey] ?: emptySet() }.first()
    }
}