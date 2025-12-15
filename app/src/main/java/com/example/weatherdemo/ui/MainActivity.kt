package com.example.weatherdemo.ui

import android.content.Context
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.activity.viewModels
import androidx.lifecycle.Observer
import com.example.weatherdemo.data.api.RetrofitInstance
import com.example.weatherdemo.data.models.WeatherResponse
import com.example.weatherdemo.data.repository.WeatherRepository
import com.example.weatherdemo.databinding.ActivityMainBinding
import com.example.weatherdemo.viewmodel.WeatherViewModel
import com.example.weatherdemo.viewmodel.WeatherViewModelFactory

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val viewModel: WeatherViewModel by viewModels {
        WeatherViewModelFactory(WeatherRepository(RetrofitInstance.apiService))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initViews()
        setupObservers()

        // Fetch weather for the hardcoded location (Bratislava)
        viewModel.fetchWeatherData("Bratislava")
    }

    private fun initViews() {
        // Disable search as we are using a hardcoded location for now
        binding.btnSearch.isEnabled = false
        binding.tilSearch.isEnabled = false
    }

    private fun setupObservers() {
        viewModel.weatherData.observe(this, Observer { weatherData ->
            weatherData?.let {
                updateWeatherUI(it)
            }
        })

        viewModel.isLoading.observe(this, Observer { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            if(isLoading) {
                binding.weatherContentGroup.visibility = View.GONE
                binding.tvError.visibility = View.GONE
            }
        })

        viewModel.errorMessage.observe(this, Observer { errorMessage ->
            if (errorMessage.isNotEmpty()) {
                binding.tvError.text = errorMessage
                binding.tvError.visibility = View.VISIBLE
                binding.weatherContentGroup.visibility = View.GONE
                Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show()
            } else {
                binding.tvError.visibility = View.GONE
            }
        })
    }

    private fun updateWeatherUI(weatherResponse: WeatherResponse) {
        binding.weatherContentGroup.visibility = View.VISIBLE

        // Update UI with data from Open-Meteo
        binding.tvLocation.text = "Bratislava" // Location is hardcoded in repository
        binding.tvTemperature.text = "${weatherResponse.currentWeather.temperature}°C"
        binding.tvCondition.text = getWeatherCondition(weatherResponse.currentWeather.weatherCode)
        binding.tvWind.text = "${weatherResponse.currentWeather.windSpeed} km/h"
    }

    /**
     * Converts WMO weather code to a readable string with an icon (simplified).
     */
    private fun getWeatherCondition(code: Int): String {
        return when (code) {
            0 -> "☀️ Clear sky"
            1, 2, 3 -> "☁️ Mainly clear, partly cloudy, and overcast"
            45, 48 -> "🌫️ Fog and depositing rime fog"
            51, 53, 55 -> "🌧️ Drizzle: Light, moderate, and dense intensity"
            61, 63, 65 -> "🌧️ Rain: Slight, moderate and heavy intensity"
            80, 81, 82 -> "🌧️ Rain showers: Slight, moderate, and violent"
            95 -> "⛈️ Thunderstorm: Slight or moderate"
            else -> "❓ Unknown"
        }
    }

    private fun hideKeyboard() {
        val view = this.currentFocus
        view?.let {
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.hideSoftInputFromWindow(it.windowToken, 0)
        }
    }
}