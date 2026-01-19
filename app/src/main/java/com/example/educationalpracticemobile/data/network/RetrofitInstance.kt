package com.example.educationalpracticemobile.data.network

import com.example.educationalpracticemobile.data.api.ScheduleApi
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

//Клиент для приложения
object RetrofitInstance {
    private val retrofit = Retrofit.Builder()
        .baseUrl("http://10.0.2.2:5286/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val api: ScheduleApi = retrofit.create(ScheduleApi::class.java)
}