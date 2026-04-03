package com.example.myweatherapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.createSavedStateHandle
import androidx.room.Room
import com.example.myweatherapp.data.local.WeatherDatabase
import com.example.myweatherapp.data.repository.WeatherRepositoryImpl
import com.example.myweatherapp.network.WeatherApi
import com.example.myweatherapp.presentation.WeatherScreen
import com.example.myweatherapp.presentation.WeatherViewModel
import com.example.myweatherapp.ui.theme.MyWeatherAppTheme
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = Room.databaseBuilder(
            applicationContext,
            WeatherDatabase::class.java, "weather-db"
        ).build()

        val json = Json { 
            ignoreUnknownKeys = true 
            isLenient = true
            encodeDefaults = true
        }
        
        val retrofit = Retrofit.Builder()
            .baseUrl(WeatherApi.BASE_URL)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
        val api = retrofit.create(WeatherApi::class.java)

        // Используем реализацию репозитория
        val repository = WeatherRepositoryImpl(api, db.weatherDao(), "639ae6b778028d5f162faa28ea171c5c")

        setContent {
            MyWeatherAppTheme {
                val viewModel: WeatherViewModel = viewModel(
                    factory = object : ViewModelProvider.Factory {
                        @Suppress("UNCHECKED_CAST")
                        override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
                            val savedStateHandle = extras.createSavedStateHandle()
                            return WeatherViewModel(repository, savedStateHandle) as T
                        }
                    }
                )
                WeatherScreen(viewModel = viewModel)
            }
        }
    }
}
