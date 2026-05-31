package com.example.myweatherapp.domain.usecase

import com.example.myweatherapp.domain.repository.WeatherRepository
import com.example.myweatherapp.domain.repository.WeatherResult
import javax.inject.Inject

class GetWeatherUseCase @Inject constructor(
    private val repository: WeatherRepository
) {
    suspend operator fun invoke(cityName: String): WeatherResult {
        return repository.getWeather(cityName)
    }
}
