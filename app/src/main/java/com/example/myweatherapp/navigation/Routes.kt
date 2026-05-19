package com.example.myweatherapp.navigation

sealed class Screen(val route: String) {
    object Weather : Screen("weather")
    object WeatherDetails : Screen("weather_details")
}