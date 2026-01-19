package com.example.educationalpracticemobile.data.dto

import com.google.gson.annotations.SerializedName

//Информация о группе
data class GroupDto(
    @SerializedName("name")
    val name: String,

    @SerializedName("cours")
    val cours: Int,

    @SerializedName("specialty")
    val specialty: String
)