package com.example.educationalpracticemobile.data.repository

import com.example.educationalpracticemobile.data.api.ScheduleApi
import com.example.educationalpracticemobile.data.dto.ScheduleByDateDto

//Репозиторий для данных
class ScheduleRepository(private val api: ScheduleApi) {
    suspend fun loadSchedule(group: String): List<ScheduleByDateDto>
    {
        return api.getSchedule(
            groupName = group,
            start = "2026-01-12",
            end = "2026-01-15"
        )
    }
}