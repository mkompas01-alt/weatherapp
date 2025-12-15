package com.example.weatherdemo.data.models

import com.google.gson.annotations.SerializedName

/**
 * Main data class for Open-Meteo API response
 */
data class WeatherResponse(
    @SerializedName("current_weather")
    val currentWeather: CurrentWeather
)

/**
 * Current weather data from Open-Meteo
 */
data class CurrentWeather(
    val temperature: Double,
    @SerializedName("windspeed")
    val windSpeed: Double,
    @SerializedName("weathercode")
    val weatherCode: Int
)
