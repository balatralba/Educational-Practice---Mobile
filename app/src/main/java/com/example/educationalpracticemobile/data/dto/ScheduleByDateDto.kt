package com.example.educationalpracticemobile.data.dto

//Информация о дате и времени занятий
data class ScheduleByDateDto(
    val lessonDate: String,
    val weekday: String,
    val lessons: List<LessonDto>
)
