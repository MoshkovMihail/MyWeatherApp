package com.example.myweatherapp.network

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class WeatherResponse(
    @SerialName("main") val main: MainDto? = null,
    @SerialName("weather") val weather: List<WeatherDescriptionDto>? = emptyList(),
    @SerialName("wind") val wind: WindDto? = null,
    @SerialName("name") val name: String? = ""
)

@Serializable
data class MainDto(
    @SerialName("temp") val temp: Double? = 0.0,
    @SerialName("humidity") val humidity: Int? = 0
)

@Serializable
data class WeatherDescriptionDto(
    @SerialName("description") val description: String? = "",
    @SerialName("icon") val icon: String? = ""
)

@Serializable
data class WindDto(
    @SerialName("speed") val speed: Double? = 0.0
)
