package com.example.myweatherapp.domain.repository

import com.example.myweatherapp.data.local.WeatherEntity

sealed class WeatherError {
    object NoInternet : WeatherError()
    object CityNotFound : WeatherError()
    object Unauthorized : WeatherError()
    data class ServerError(val code: Int) : WeatherError()
    data class Unknown(val message: String?) : WeatherError()
}

sealed class WeatherResult {
    data class Success(val data: WeatherEntity, val isFromCache: Boolean) : WeatherResult()
    data class Error(val type: WeatherError) : WeatherResult()
}

interface WeatherRepository {
    suspend fun getWeather(cityName: String): WeatherResult
    suspend fun getCachedWeather(cityName: String): WeatherEntity?
}
