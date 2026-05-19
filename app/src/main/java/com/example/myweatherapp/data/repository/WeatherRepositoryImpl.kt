package com.example.myweatherapp.data.repository

import com.example.myweatherapp.data.local.WeatherDao
import com.example.myweatherapp.data.local.WeatherEntity
import com.example.myweatherapp.domain.repository.WeatherError
import com.example.myweatherapp.domain.repository.WeatherRepository
import com.example.myweatherapp.domain.repository.WeatherResult
import com.example.myweatherapp.network.WeatherApi
import java.io.IOException
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

@Singleton
class WeatherRepositoryImpl @Inject constructor(
    private val api: WeatherApi,
    private val dao: WeatherDao,
    @Named("api_key") private val apiKey: String
) : WeatherRepository {
    
    companion object {
        private const val TTL_MILLIS = 60 * 1000L
    }

    override suspend fun getWeather(cityName: String): WeatherResult {
        val normalizedCityName = cityName.trim().lowercase()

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

    override suspend fun getCachedWeather(cityName: String): WeatherEntity? {
        return dao.getWeather(cityName.trim().lowercase())
    }
}
