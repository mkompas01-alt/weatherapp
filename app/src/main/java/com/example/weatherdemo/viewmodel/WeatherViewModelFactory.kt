package com.example.weatherdemo.viewmodel

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.weatherdemo.data.api.RetrofitInstance
import com.example.weatherdemo.data.db.AppDatabase
import com.example.weatherdemo.data.repository.WeatherRepository

class WeatherViewModelFactory(private val application: Application) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(WeatherViewModel::class.java)) {
            val repository = WeatherRepository(
                RetrofitInstance.apiService,
                AppDatabase.getDatabase(application).savedLocationDao()
            )
            return WeatherViewModel(repository, application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}