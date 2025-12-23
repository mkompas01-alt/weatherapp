package com.example.weatherdemo.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.weatherdemo.data.db.SavedLocation
import com.example.weatherdemo.data.models.GeocodingResult
import com.example.weatherdemo.data.models.WeatherResponse
import com.example.weatherdemo.data.repository.WeatherRepository
import com.example.weatherdemo.utils.Result
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class WeatherViewModel(private val repository: WeatherRepository, application: Application) : AndroidViewModel(application) {

    val savedLocations: Flow<List<SavedLocation>> = repository.getSavedLocations()

    private val _weatherDataMap = MutableLiveData<Map<Pair<Double, Double>, Result<WeatherResponse>>>()
    val weatherDataMap: LiveData<Map<Pair<Double, Double>, Result<WeatherResponse>>> = _weatherDataMap

    private val _searchResults = MutableLiveData<List<GeocodingResult>>()
    val searchResults: LiveData<List<GeocodingResult>> = _searchResults

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage

    init {
        viewModelScope.launch {
            // If database is empty, add a default location
            if (repository.getSavedLocations().first().isEmpty()) {
                val bratislava = GeocodingResult("Bratislava", 48.15, 17.11, "Slovakia")
                saveLocation(bratislava)
            }
        }
    }

    fun fetchWeatherData(location: SavedLocation) {
        _isLoading.postValue(true)
        viewModelScope.launch {
            val result = repository.getWeatherData(location.latitude, location.longitude)
            val currentMap = _weatherDataMap.value ?: mutableMapOf()
            val newMap = currentMap.toMutableMap()
            newMap[Pair(location.latitude, location.longitude)] = result
            _weatherDataMap.postValue(newMap)
            _isLoading.postValue(false)
        }
    }

    fun searchLocation(name: String) {
        _isLoading.value = true
        viewModelScope.launch {
            when (val result = repository.searchLocation(name)) {
                is Result.Success -> {
                    _searchResults.value = result.data.results ?: emptyList()
                    _errorMessage.value = if (result.data.results.isNullOrEmpty()) "No results found" else ""
                }
                is Result.Error -> {
                    _errorMessage.value = result.exception.message ?: "Search failed"
                }
            }
            _isLoading.value = false
        }
    }

    fun saveLocation(geocodingResult: GeocodingResult) {
        viewModelScope.launch {
            val location = SavedLocation(
                name = geocodingResult.name,
                country = geocodingResult.country,
                latitude = geocodingResult.latitude,
                longitude = geocodingResult.longitude
            )
            repository.saveLocation(location)
        }
    }

    fun deleteLocation(location: SavedLocation) {
        viewModelScope.launch {
            repository.deleteLocation(location)
        }
    }
}