package com.example.myweatherapp.presentation

import androidx.compose.runtime.Immutable
import androidx.lifecycle.*
import com.example.myweatherapp.R
import com.example.myweatherapp.analytics.AnalyticsLogger
import com.example.myweatherapp.data.local.WeatherEntity
import com.example.myweatherapp.domain.repository.WeatherError
import com.example.myweatherapp.domain.usecase.GetWeatherUseCase
import com.example.myweatherapp.domain.repository.WeatherResult
import com.example.myweatherapp.push.NotificationHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.example.myweatherapp.di.SelectedCityHolder

@Immutable
data class WeatherUiState(
    val cityName: String = "",
    val weatherData: WeatherEntity? = null,
    val isLoading: Boolean = false,
    val errorResId: Int? = null,
    val messageResId: Int? = null
)

@HiltViewModel
class WeatherViewModel @Inject constructor(
    private val getWeatherUseCase: GetWeatherUseCase,
    private val savedStateHandle: SavedStateHandle,
    val analyticsLogger: AnalyticsLogger,
    private val notificationHelper: NotificationHelper,
    private val selectedCityHolder: SelectedCityHolder
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        WeatherUiState(
            cityName = savedStateHandle["cityName"] ?: "",
            weatherData = savedStateHandle["weatherData"]
        )
    )
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    fun logScreenOpened() {
        analyticsLogger.logScreenView("WeatherScreen")
    }

    fun onCityNameChange(newName: String) {
        _uiState.update { it.copy(cityName = newName) }
        savedStateHandle["cityName"] = newName
    }

    fun showEmptyCityError() {
        _uiState.update { it.copy(errorResId = R.string.error_empty_city) }
    }

    fun getWeather() {
        val city = _uiState.value.cityName.trim()
        if (city.isEmpty()) {
            showEmptyCityError()
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorResId = null, messageResId = null) }
            
            when (val result = getWeatherUseCase(city)) {
                is WeatherResult.Success -> {
                    _uiState.update { 
                        it.copy(
                            weatherData = result.data, 
                            isLoading = false,
                            messageResId = if (result.isFromCache) R.string.message_from_cache else R.string.message_from_server
                        ) 
                    }
                    savedStateHandle["weatherData"] = result.data
                    analyticsLogger.logEvent("get_weather_success", mapOf("city" to city))
                }
                is WeatherResult.Error -> {
                    val errorId = when (result.type) {
                        is WeatherError.NoInternet -> R.string.error_no_internet
                        is WeatherError.CityNotFound -> R.string.error_city_not_found
                        is WeatherError.Unauthorized -> R.string.error_unauthorized
                        else -> R.string.error_generic
                    }
                    _uiState.update { it.copy(errorResId = errorId, isLoading = false) }
                    analyticsLogger.logEvent("get_weather_error", mapOf("city" to city, "error" to result.type.toString()))
                }
            }
        }
    }
    fun onWeatherCardClick(cityName: String) {
        selectedCityHolder.setCity(cityName)
        analyticsLogger.logEvent("weather_card_clicked", mapOf("city" to cityName))
    }

    fun clearMessage() {
        _uiState.update { it.copy(messageResId = null) }
    }

    // Debug only simulation
    fun simulatePush(kind: String, title: String, message: String) {
        notificationHelper.showNotification(kind, title, message)
        analyticsLogger.logEvent("debug_push_simulated", mapOf("kind" to kind))
    }

    fun testCrash() {
        analyticsLogger.logEvent("test_crash_clicked")
        throw RuntimeException("Test Crash from MyWeatherApp")
    }
}
