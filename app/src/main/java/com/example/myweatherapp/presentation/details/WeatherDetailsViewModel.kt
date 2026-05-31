package com.example.myweatherapp.presentation.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myweatherapp.analytics.AnalyticsLogger
import com.example.myweatherapp.data.local.WeatherEntity
import com.example.myweatherapp.domain.usecase.GetCachedWeatherUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.example.myweatherapp.di.SelectedCityHolder

data class WeatherDetailsUiState(
    val weatherData: WeatherEntity? = null,
    val isLoading: Boolean = false,
    val cityName: String = ""
)

@HiltViewModel
class WeatherDetailsViewModel @Inject constructor(
    private val getCachedWeatherUseCase: GetCachedWeatherUseCase,
    private val analyticsLogger: AnalyticsLogger,
    private val selectedCityHolder: SelectedCityHolder
) : ViewModel(){

    private val _uiState = MutableStateFlow(WeatherDetailsUiState())
    val uiState: StateFlow<WeatherDetailsUiState> = _uiState.asStateFlow()

    init {
        val cityName: String? = selectedCityHolder.getCity()
        cityName?.let { city ->
            _uiState.update { it.copy(cityName = city) }
            analyticsLogger.logScreenView("WeatherDetailsScreen", mapOf("city_name" to city))
            loadWeatherDetails(city)
        }
    }

    private fun loadWeatherDetails(cityName: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val weather = getCachedWeatherUseCase(cityName)
            _uiState.update { it.copy(weatherData = weather, isLoading = false) }
        }
    }
}
