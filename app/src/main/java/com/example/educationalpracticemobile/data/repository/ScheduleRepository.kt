package com.example.educationalpracticemobile.data.repository

import com.example.educationalpracticemobile.data.api.ScheduleApi
import com.example.educationalpracticemobile.data.dto.GroupDto
import com.example.educationalpracticemobile.data.dto.ScheduleByDateDto

//Репозиторий для данных
class ScheduleRepository(private val api: ScheduleApi) {
    suspend fun loadSchedule(group: String, start: String, end: String): List<ScheduleByDateDto>
    {
        return api.getSchedule(
            groupName = group,
            start = start,
            end = end
        )
    }

    suspend fun loadAllGroups(): List<GroupDto>
    {
        return api.getAllGroups()
    }
}