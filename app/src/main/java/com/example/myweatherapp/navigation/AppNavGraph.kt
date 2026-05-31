package com.example.myweatherapp.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.myweatherapp.presentation.WeatherScreen
import com.example.myweatherapp.presentation.details.WeatherDetailsScreen

@Composable
fun AppNavGraph(
    navController: NavHostController
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Weather.route
    ) {
        composable(Screen.Weather.route) {
            WeatherScreen(
                onWeatherClick = {
                    navController.navigate(Screen.WeatherDetails.route)
                }
            )
        }
        composable(Screen.WeatherDetails.route) {
            WeatherDetailsScreen(
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
