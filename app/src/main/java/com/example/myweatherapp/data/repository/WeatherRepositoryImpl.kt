package com.example.myweatherapp.data.repository

import com.example.myweatherapp.data.local.WeatherDao
import com.example.myweatherapp.data.local.WeatherEntity
import com.example.myweatherapp.domain.repository.WeatherError
import com.example.myweatherapp.domain.repository.WeatherRepository
import com.example.myweatherapp.domain.repository.WeatherResult
import com.example.myweatherapp.network.WeatherApi
import java.io.IOException

class WeatherRepositoryImpl(
    private val api: WeatherApi,
    private val dao: WeatherDao,
    private val apiKey: String
) : WeatherRepository {
    private val TTL_MILLIS = 60 * 1000L
    private var requestCount = 0

    override suspend fun getWeather(cityName: String): WeatherResult {
        val normalizedCityName = cityName.trim().lowercase()
        requestCount++
        if (requestCount % 3 == 0) {
            return WeatherResult.Error(WeatherError.EmulatedError)
        }

        val cachedWeather = dao.getWeather(normalizedCityName)
        val currentTime = System.currentTimeMillis()

        if (cachedWeather != null && (currentTime - cachedWeather.timestamp < TTL_MILLIS)) {
            return WeatherResult.Success(cachedWeather, isFromCache = true)
        }

        return try {
            val response = api.getWeather(normalizedCityName, apiKey)
            val entity = WeatherEntity(
                cityName = normalizedCityName,
                temp = response.main?.temp ?: 0.0,
                humidity = response.main?.humidity ?: 0,
                windSpeed = response.wind?.speed ?: 0.0,
                description = response.weather?.firstOrNull()?.description ?: "",
                icon = response.weather?.firstOrNull()?.icon ?: "",
                timestamp = System.currentTimeMillis()
            )
            dao.insertWeather(entity)
            WeatherResult.Success(entity, isFromCache = false)
        } catch (e: Exception) {
            when (e) {
                is IOException -> WeatherResult.Error(WeatherError.NoInternet)
                is retrofit2.HttpException -> {
                    when (e.code()) {
                        401 -> WeatherResult.Error(WeatherError.Unauthorized)
                        404 -> WeatherResult.Error(WeatherError.CityNotFound)
                        else -> WeatherResult.Error(WeatherError.ServerError(e.code()))
                    }
                }
                else -> WeatherResult.Error(WeatherError.Unknown(e.localizedMessage))
            }
        }
    }
}
