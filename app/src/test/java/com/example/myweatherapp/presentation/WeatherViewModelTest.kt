package com.example.myweatherapp.presentation

import androidx.lifecycle.SavedStateHandle
import com.example.myweatherapp.analytics.AnalyticsLogger
import com.example.myweatherapp.data.local.WeatherEntity
import com.example.myweatherapp.di.SelectedCityHolder
import com.example.myweatherapp.domain.repository.WeatherResult
import com.example.myweatherapp.domain.usecase.GetWeatherUseCase
import com.example.myweatherapp.push.NotificationHelper
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class WeatherViewModelTest {

    private val getWeatherUseCase: GetWeatherUseCase = mockk()
    private val analyticsLogger: AnalyticsLogger = mockk(relaxed = true)
    private val notificationHelper: NotificationHelper = mockk(relaxed = true)
    private val selectedCityHolder: SelectedCityHolder = mockk(relaxed = true)
    
    private lateinit var savedStateHandle: SavedStateHandle
    private lateinit var viewModel: WeatherViewModel

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        savedStateHandle = SavedStateHandle()
        viewModel = WeatherViewModel(
            getWeatherUseCase,
            savedStateHandle,
            analyticsLogger,
            notificationHelper,
            selectedCityHolder
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `getWeather should update isLoading and weatherData on success`() = runTest {
        val cityName = "Paris"
        viewModel.onCityNameChange(cityName)
        
        val weatherEntity = WeatherEntity(
            cityName = cityName,
            temp = 25.0,
            humidity = 40,
            windSpeed = 4.0,
            description = "Clear",
            icon = "01d",
            timestamp = System.currentTimeMillis()
        )
        coEvery { getWeatherUseCase(cityName) } returns WeatherResult.Success(weatherEntity, false)

        viewModel.getWeather()

        assertTrue(viewModel.uiState.value.isLoading)
        
        testScheduler.runCurrent()
        
        assertFalse(viewModel.uiState.value.isLoading)
        assertEquals(weatherEntity, viewModel.uiState.value.weatherData)
        assertEquals(null, viewModel.uiState.value.errorResId)
    }

    @Test
    fun `onCityNameChange should update uiState and SavedStateHandle`() {
        val newCityName = "Madrid"

        viewModel.onCityNameChange(newCityName)

        assertEquals(newCityName, viewModel.uiState.value.cityName)
        assertEquals(newCityName, savedStateHandle.get<String>("cityName"))
    }
}
