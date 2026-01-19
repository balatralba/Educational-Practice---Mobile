package com.example.educationalpracticemobile.data.dto

//Информация о предмете
data class LessonPartDto(
    val subject: String,
    val teacher: String,
    val teacherPosition: String,
    val classroom: String,
    val building: String,
    val address: String
)
