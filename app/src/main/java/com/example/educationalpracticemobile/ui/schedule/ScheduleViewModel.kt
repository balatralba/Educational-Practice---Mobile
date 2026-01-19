package com.example.educationalpracticemobile.ui.schedule

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.educationalpracticemobile.data.dto.GroupDto
import com.example.educationalpracticemobile.data.dto.ScheduleByDateDto
import com.example.educationalpracticemobile.data.local.FavoritesDataStore
import com.example.educationalpracticemobile.data.repository.ScheduleRepository
import com.example.educationalpracticemobile.utils.getWeekDateRange
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ScheduleUiState(
    val schedule: List<ScheduleByDateDto> = emptyList(),
    val allGroups: List<GroupDto> = emptyList(),
    val filteredGroups: List<GroupDto> = emptyList(),
    val selectedGroup: String = "",
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val favorites: Set<String> = emptySet(),
    val showFavoritesScreen: Boolean = false
)

class ScheduleViewModel(
    private val repository: ScheduleRepository,
    private val favoritesDataStore: FavoritesDataStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(ScheduleUiState())
    val uiState: StateFlow<ScheduleUiState> = _uiState.asStateFlow()

    init {
        loadAllGroups()
        loadFavorites()
    }

    fun loadSchedule(groupName: String) {
        if (groupName.isEmpty()) return

        _uiState.update { it.copy(isLoading = true, error = null) }

        viewModelScope.launch {
            try {
                val (start, end) = getWeekDateRange()
                val schedule = repository.loadSchedule(groupName, start, end)
                _uiState.update {
                    it.copy(
                        schedule = schedule,
                        selectedGroup = groupName,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        error = "Ошибка загрузки: ${e.message}",
                        isLoading = false
                    )
                }
            }
        }
    }

    private fun loadAllGroups() {
        _uiState.update { it.copy(isLoading = true) }

        viewModelScope.launch {
            try {
                val groups = repository.loadAllGroups()
                _uiState.update {
                    it.copy(
                        allGroups = groups,
                        filteredGroups = groups,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        error = "Ошибка загрузки групп: ${e.message}",
                        isLoading = false
                    )
                }
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { state ->
            val filtered = if (query.isBlank()) {
                state.allGroups
            } else {
                state.allGroups.filter { group ->
                    group.name.contains(query, ignoreCase = true) ||
                            group.specialty.contains(query, ignoreCase = true)
                }
            }
            state.copy(
                searchQuery = query,
                filteredGroups = filtered
            )
        }
    }

    fun selectGroup(groupName: String) {
        _uiState.update { it.copy(selectedGroup = groupName) }
        loadSchedule(groupName)
    }

    suspend fun toggleFavorite(groupName: String) {
        if (_uiState.value.favorites.contains(groupName)) {
            favoritesDataStore.removeFavorite(groupName)
        } else {
            favoritesDataStore.addFavorite(groupName)
        }
        loadFavorites()
    }

    private fun loadFavorites() {
        viewModelScope.launch {
            favoritesDataStore.getFavorites().collect { favorites ->
                _uiState.update { it.copy(favorites = favorites) }
            }
        }
    }

    fun showFavoritesScreen() {
        _uiState.update { it.copy(showFavoritesScreen = true) }
    }

    fun hideFavoritesScreen() {
        _uiState.update { it.copy(showFavoritesScreen = false) }
    }
}