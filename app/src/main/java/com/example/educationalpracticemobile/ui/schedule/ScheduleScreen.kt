package com.example.educationalpracticemobile.ui.schedule

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.educationalpracticemobile.data.dto.ScheduleByDateDto
import com.example.educationalpracticemobile.data.repository.ScheduleRepository
import com.example.educationalpracticemobile.data.dto.GroupDto
import com.example.educationalpracticemobile.data.network.RetrofitInstance
import com.example.educationalpracticemobile.utils.getWeekDateRange
import com.example.educationalpracticemobile.data.local.FavoritesDataStore
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleScreen(
    favoritesDataStore: FavoritesDataStore,
    modifier: Modifier = Modifier
) {
    var schedule by remember { mutableStateOf<List<ScheduleByDateDto>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var groups by remember { mutableStateOf<List<GroupDto>>(emptyList()) }
    var selectedGroup by remember { mutableStateOf("") }
    var searchText by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }
    var isFavorite by remember { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()

    // Отслеживаем изменение избранного статуса
    LaunchedEffect(selectedGroup) {
        if (selectedGroup.isNotEmpty()) {
            isFavorite = favoritesDataStore.isFavorite(selectedGroup)
        }
    }

    // Функция для загрузки расписания
    fun loadScheduleForGroup(groupName: String) {
        if (groupName.isEmpty()) return

        loading = true
        error = null
        coroutineScope.launch {
            try {
                val repository = ScheduleRepository(RetrofitInstance.api)
                val (start, end) = getWeekDateRange()
                schedule = repository.loadSchedule(groupName, start, end)
                selectedGroup = groupName
                // Проверяем статус избранного
                isFavorite = favoritesDataStore.isFavorite(groupName)
            } catch (e: Exception) {
                error = "Ошибка загрузки: ${e.message}"
                schedule = emptyList()
            } finally {
                loading = false
            }
        }
    }

    // Загружаем список групп при первом запуске
    LaunchedEffect(Unit) {
        try {
            val repository = ScheduleRepository(RetrofitInstance.api)
            groups = repository.loadAllGroups()

            if (groups.isNotEmpty()) {
                selectedGroup = groups[0].name
                loadScheduleForGroup(selectedGroup)
            }
        } catch (e: Exception) {
            error = "Ошибка загрузки групп: ${e.message}"
        }
    }

    // Фильтруем группы по поисковому запросу
    val filteredGroups = if (searchText.isBlank()) {
        groups
    } else {
        groups.filter { group ->
            group.name.contains(searchText, ignoreCase = true)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Поле выбора группы с кнопкой избранного
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded },
                modifier = Modifier.weight(1f)
            ) {
                OutlinedTextField(
                    value = selectedGroup,
                    onValueChange = {
                        selectedGroup = it
                        searchText = it
                    },
                    label = { Text("Выберите группу") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                    },
                    colors = ExposedDropdownMenuDefaults.textFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                    readOnly = true
                )

                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    if (filteredGroups.isEmpty()) {
                        DropdownMenuItem(
                            text = { Text("Группы не найдены") },
                            onClick = {}
                        )
                    } else {
                        filteredGroups.forEach { group ->
                            DropdownMenuItem(
                                text = { Text(group.name) },
                                onClick = {
                                    selectedGroup = group.name
                                    searchText = ""
                                    expanded = false
                                    loadScheduleForGroup(group.name)
                                }
                            )
                        }
                    }
                }
            }

            // Кнопка избранного
            if (selectedGroup.isNotEmpty()) {
                IconButton(
                    onClick = {
                        coroutineScope.launch {
                            if (isFavorite) {
                                favoritesDataStore.removeFavoriteGroup(selectedGroup)
                            } else {
                                favoritesDataStore.addFavoriteGroup(selectedGroup)
                            }
                            isFavorite = !isFavorite
                        }
                    }
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = if (isFavorite) "Удалить из избранного" else "Добавить в избранное",
                        tint = if (isFavorite) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Отображение расписания или состояния загрузки
        when {
            loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            error != null -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("Ошибка", style = MaterialTheme.typography.titleMedium)
                        Text(error!!, style = MaterialTheme.typography.bodyMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = { loadScheduleForGroup(selectedGroup) }
                        ) {
                            Text("Повторить")
                        }
                    }
                }
            }
            schedule.isEmpty() && !loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Расписание не найдено", style = MaterialTheme.typography.bodyLarge)
                }
            }
            else -> {
                ScheduleList(schedule)
            }
        }
    }
}