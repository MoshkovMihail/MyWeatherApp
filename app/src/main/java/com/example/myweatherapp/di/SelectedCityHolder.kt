package com.example.myweatherapp.di

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SelectedCityHolder @Inject constructor() {
    private var selectedCityName: String? = null

    fun setCity(cityName: String) {
        selectedCityName = cityName
    }

    fun getCity(): String? = selectedCityName
}