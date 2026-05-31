package com.example.myweatherapp.domain.usecase

import com.example.myweatherapp.data.local.WeatherEntity
import com.example.myweatherapp.domain.repository.WeatherRepository
import javax.inject.Inject

class GetCachedWeatherUseCase @Inject constructor(
    private val repository: WeatherRepository
) {
    suspend operator fun invoke(cityName: String): WeatherEntity? {
        return repository.getCachedWeather(cityName)
    }
}
