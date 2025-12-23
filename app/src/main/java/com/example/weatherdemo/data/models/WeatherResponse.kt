package com.example.weatherdemo.data.models

import com.google.gson.annotations.SerializedName

data class WeatherResponse(
    @SerializedName("current_weather")
    val currentWeather: CurrentWeather,
    val hourly: Hourly?,
    val daily: Daily?
)

data class CurrentWeather(
    val temperature: Double,
    @SerializedName("windspeed")
    val windSpeed: Double,
    @SerializedName("weathercode")
    val weatherCode: Int,
    val humidity: Int? 
)

data class Hourly(
    val time: List<String>,
    @SerializedName("temperature_2m")
    val temperature: List<Double>,
    @SerializedName("weathercode")
    val weatherCode: List<Int>,
    @SerializedName("relativehumidity_2m")
    val humidity: List<Int>?
) {
    fun toTwelveHours(): Hourly {
        val sublistSize = 12.coerceAtMost(time.size)
        return Hourly(
            time = time.subList(0, sublistSize),
            temperature = temperature.subList(0, sublistSize),
            weatherCode = weatherCode.subList(0, sublistSize),
            humidity = humidity?.subList(0, sublistSize)
        )
    }
}

data class Daily(
    val time: List<String>,
    @SerializedName("weathercode")
    val weatherCode: List<Int>,
    @SerializedName("temperature_2m_max")
    val temperatureMax: List<Double>,
    @SerializedName("temperature_2m_min")
    val temperatureMin: List<Double>
)
