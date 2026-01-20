package com.example.educationalpracticemobile.ui

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class SharedViewModel : ViewModel() {
    private val _selectedGroup = MutableStateFlow<String?>(null)
    val selectedGroup = _selectedGroup.asStateFlow()

    fun setSelectedGroup(groupName: String?) {
        _selectedGroup.update { groupName }
    }

    fun clearSelectedGroup() {
        _selectedGroup.update { null }
    }
}