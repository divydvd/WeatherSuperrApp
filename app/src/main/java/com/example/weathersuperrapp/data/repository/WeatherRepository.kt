package com.example.weathersuperrapp.data.repository

import com.example.weathersuperrapp.data.model.WeatherResponse
import com.example.weathersuperrapp.data.remote.WeatherApiService
import javax.inject.Inject

class WeatherRepository @Inject constructor(
    private val apiService: WeatherApiService
) {
    suspend fun getWeather(city: String, apiKey: String): WeatherResponse {
        return apiService.getCurrentWeather(city, apiKey)
    }
}
