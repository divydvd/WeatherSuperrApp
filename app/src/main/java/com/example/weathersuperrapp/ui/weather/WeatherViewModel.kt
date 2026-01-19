package com.example.weathersuperrapp.ui.weather

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weathersuperrapp.data.model.WeatherResponse
import com.example.weathersuperrapp.data.repository.WeatherRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class WeatherUiState {
    object Loading : WeatherUiState()
    data class Success(val weather: WeatherResponse, val lastUpdated: Long) : WeatherUiState()
    data class Error(val message: String) : WeatherUiState()
}

@HiltViewModel
class WeatherViewModel @Inject constructor(
    private val repository: WeatherRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<WeatherUiState>(WeatherUiState.Loading)
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    private val _cities = listOf("London", "New York", "Tokyo")
    val cities: List<String> = _cities

    private val _selectedCity = MutableStateFlow(_cities.first())
    val selectedCity: StateFlow<String> = _selectedCity

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private var autoRefreshJob: Job? = null
    
    private val apiKey = "4a28eaba46a61c883a6977f9f9db9e48"

    init {
        startAutoRefresh()
    }

    fun selectCity(city: String) {
        if (_selectedCity.value != city) {
            _selectedCity.value = city
            startAutoRefresh()
        }
    }

    fun manualRefresh() {
        startAutoRefresh()
    }

    private fun startAutoRefresh() {
        autoRefreshJob?.cancel()
        autoRefreshJob = viewModelScope.launch {
            while (isActive) {
                fetchWeather()
                delay(30000) // 30 seconds
            }
        }
    }

    private suspend fun fetchWeather() {
        _isRefreshing.value = true
        try {
            if (apiKey.isEmpty()) {
                _uiState.value = WeatherUiState.Error("API Key is missing")
                return
            }
            val response = repository.getWeather(_selectedCity.value, apiKey)
            _uiState.value = WeatherUiState.Success(response, System.currentTimeMillis())
        } catch (e: Exception) {
            _uiState.value = WeatherUiState.Error("Failed to fetch weather: ${e.message}")
        } finally {
            _isRefreshing.value = false
        }
    }
}
