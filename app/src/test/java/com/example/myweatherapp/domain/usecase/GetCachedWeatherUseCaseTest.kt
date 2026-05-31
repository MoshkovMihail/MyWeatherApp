package com.example.myweatherapp.domain.usecase

import com.example.myweatherapp.data.local.WeatherEntity
import com.example.myweatherapp.domain.repository.WeatherRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class GetCachedWeatherUseCaseTest {

    private val repository: WeatherRepository = mockk()
    private val getCachedWeatherUseCase = GetCachedWeatherUseCase(repository)

    @Test
    fun `invoke should return cached weather from repository`() = runBlocking {
        val cityName = "Berlin"
        val weatherEntity = WeatherEntity(
            cityName = "Berlin",
            temp = 15.0,
            humidity = 60,
            windSpeed = 3.0,
            description = "Sunny",
            icon = "01d",
            timestamp = System.currentTimeMillis()
        )
        
        coEvery { repository.getCachedWeather(cityName) } returns weatherEntity

        val result = getCachedWeatherUseCase(cityName)

        assertEquals(weatherEntity, result)
    }
}
