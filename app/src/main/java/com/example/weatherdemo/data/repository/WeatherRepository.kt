package com.example.weatherdemo.data.repository

import com.example.weatherdemo.data.api.WeatherApiService
import com.example.weatherdemo.data.db.SavedLocation
import com.example.weatherdemo.data.db.SavedLocationDao
import com.example.weatherdemo.data.models.GeocodingResponse
import com.example.weatherdemo.data.models.WeatherResponse
import com.example.weatherdemo.utils.Result
import kotlinx.coroutines.flow.Flow
import retrofit2.Response

class WeatherRepository(
    private val apiService: WeatherApiService,
    private val locationDao: SavedLocationDao
) {

    fun getSavedLocations(): Flow<List<SavedLocation>> = locationDao.getAllLocations()

    suspend fun saveLocation(location: SavedLocation) {
        locationDao.insertLocation(location)
    }

    suspend fun deleteLocation(location: SavedLocation) {
        locationDao.deleteLocation(location)
    }

    suspend fun getWeatherData(latitude: Double, longitude: Double): Result<WeatherResponse> {
        return try {
            val response: Response<WeatherResponse> = apiService.getCurrentWeather(
                latitude = latitude,
                longitude = longitude
            )

            if (response.isSuccessful) {
                val weatherResponse = response.body()
                if (weatherResponse != null) {
                    Result.Success(weatherResponse)
                } else {
                    Result.Error(Exception("Empty response body"))
                }
            } else {
                Result.Error(Exception("API call failed: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    suspend fun searchLocation(name: String): Result<GeocodingResponse> {
        return try {
            val response = apiService.searchLocation(name)
            if (response.isSuccessful) {
                response.body()?.let {
                    Result.Success(it)
                } ?: Result.Error(Exception("Empty geocoding response"))
            } else {
                Result.Error(Exception("Geocoding API call failed: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
}