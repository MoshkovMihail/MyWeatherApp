package com.example.myweatherapp.presentation

import androidx.lifecycle.*
import com.example.myweatherapp.R
import com.example.myweatherapp.data.local.WeatherEntity
import com.example.myweatherapp.domain.repository.WeatherError
import com.example.myweatherapp.domain.repository.WeatherRepository
import com.example.myweatherapp.domain.repository.WeatherResult
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class WeatherUiState(
    val cityName: String = "",
    val weatherData: WeatherEntity? = null,
    val isLoading: Boolean = false,
    val errorResId: Int? = null,
    val messageResId: Int? = null
)

class WeatherViewModel(
    private val repository: WeatherRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        WeatherUiState(
            cityName = savedStateHandle["cityName"] ?: "",
            weatherData = savedStateHandle["weatherData"]
        )
    )
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    fun onCityNameChange(newName: String) {
        _uiState.update { it.copy(cityName = newName) }
        savedStateHandle["cityName"] = newName
    }

    fun getWeather() {
        val city = _uiState.value.cityName.trim()
        if (city.isEmpty()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorResId = null, messageResId = null) }
            
            when (val result = repository.getWeather(city)) {
                is WeatherResult.Success -> {
                    _uiState.update { 
                        it.copy(
                            weatherData = result.data, 
                            isLoading = false,
                            messageResId = if (result.isFromCache) R.string.message_from_cache else R.string.message_from_server
                        ) 
                    }
                    savedStateHandle["weatherData"] = result.data
                }
                is WeatherResult.Error -> {
                    val errorId = when (result.type) {
                        is WeatherError.NoInternet -> R.string.error_no_internet
                        is WeatherError.CityNotFound -> R.string.error_city_not_found
                        is WeatherError.Unauthorized -> R.string.error_unauthorized
                        is WeatherError.EmulatedError -> R.string.error_emulated
                        else -> R.string.error_generic
                    }
                    _uiState.update { it.copy(errorResId = errorId, isLoading = false) }
                }
            }
        }
    }

    fun clearMessage() {
        _uiState.update { it.copy(messageResId = null) }
    }
}
