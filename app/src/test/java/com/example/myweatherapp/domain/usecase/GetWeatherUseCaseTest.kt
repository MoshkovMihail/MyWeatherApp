package com.example.myweatherapp.domain.usecase

import com.example.myweatherapp.data.local.WeatherEntity
import com.example.myweatherapp.domain.repository.WeatherRepository
import com.example.myweatherapp.domain.repository.WeatherResult
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class GetWeatherUseCaseTest {

    private val repository: WeatherRepository = mockk()
    private val getWeatherUseCase = GetWeatherUseCase(repository)

    @Test
    fun `invoke should return success from repository`() = runBlocking {
        val cityName = "London"
        val weatherEntity = WeatherEntity(
            cityName = "London",
            temp = 20.0,
            humidity = 50,
            windSpeed = 5.0,
            description = "Cloudy",
            icon = "01d",
            timestamp = System.currentTimeMillis()
        )
        val expectedResult = WeatherResult.Success(weatherEntity, isFromCache = false)
        
        coEvery { repository.getWeather(cityName) } returns expectedResult

        val result = getWeatherUseCase(cityName)

        assertEquals(expectedResult, result)
    }
}
