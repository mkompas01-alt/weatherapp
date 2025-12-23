package com.example.weatherdemo.data.api

import com.example.weatherdemo.data.models.GeocodingResponse
import com.example.weatherdemo.data.models.WeatherResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherApiService {

    @GET("forecast")
    suspend fun getCurrentWeather(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current_weather") currentWeather: Boolean = true,
        @Query("hourly") hourly: String = "temperature_2m,weathercode,relativehumidity_2m",
        @Query("daily") daily: String = "weathercode,temperature_2m_max,temperature_2m_min"
    ): Response<WeatherResponse>

    @GET("https://geocoding-api.open-meteo.com/v1/search")
    suspend fun searchLocation(
        @Query("name") name: String,
        @Query("count") count: Int = 5
    ): Response<GeocodingResponse>
}