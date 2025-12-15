package com.example.weatherdemo.data.api

import com.example.weatherdemo.data.models.WeatherResponse
import retrofit2.http.GET
import retrofit2.http.Query

import retrofit2.Response

/**
 * Retrofit service interface for Weather API
 * Defines the API endpoints and request methods
 */
interface WeatherApiService {

    /**
     * Fetches current weather data for a specific location from Open-Meteo
     * @param latitude The latitude of the location
     * @param longitude The longitude of the location
     * @param currentWeather Whether to include current weather data (true)
     */
    @GET("forecast")
    suspend fun getCurrentWeather(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current_weather") currentWeather: Boolean = true
    ): Response<WeatherResponse>
}