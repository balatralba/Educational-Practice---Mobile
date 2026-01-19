package com.example.educationalpracticemobile.data.api

import com.example.educationalpracticemobile.data.dto.GroupDto
import com.example.educationalpracticemobile.data.dto.ScheduleByDateDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

//Получение занятий группы
interface ScheduleApi {
    @GET("api/schedule/group/{groupName}")

    suspend fun getSchedule(
        @Path("groupName") groupName: String,
        @Query("start") start: String,
        @Query("end") end: String
    ): List<ScheduleByDateDto>

    @GET("api/group/all")

    suspend fun getAllGroups(): List<GroupDto>
}