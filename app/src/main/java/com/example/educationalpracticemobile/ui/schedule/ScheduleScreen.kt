package com.example.educationalpracticemobile.ui.schedule

import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.educationalpracticemobile.data.dto.ScheduleByDateDto
import com.example.educationalpracticemobile.data.network.RetrofitInstance
import com.example.educationalpracticemobile.utils.getWeekDateRange
import com.example.educationalpracticemobile.data.repository.ScheduleRepository

//Функция отображения расписания
@Composable
fun ScheduleScreen() {

    var schedule by remember {
        mutableStateOf<List<ScheduleByDateDto>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        val (start, end) = getWeekDateRange()
        try {
            val repository = ScheduleRepository(RetrofitInstance.api)
            schedule = repository.loadSchedule("ИС-12", getWeekDateRange().first, getWeekDateRange().second)
        } catch (e: Exception) {
            error = e.message
        } finally {
            loading = false
        }
    }

    when {
        loading -> CircularProgressIndicator()
        error != null -> Text("Ошибка: $error")
        else -> ScheduleList(schedule)
    }
}