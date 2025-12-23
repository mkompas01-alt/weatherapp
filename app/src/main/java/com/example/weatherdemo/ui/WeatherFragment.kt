package com.example.weatherdemo.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.weatherdemo.R
import com.example.weatherdemo.data.db.SavedLocation
import com.example.weatherdemo.data.models.WeatherResponse
import com.example.weatherdemo.databinding.FragmentWeatherBinding
import com.example.weatherdemo.viewmodel.WeatherViewModel
import com.example.weatherdemo.viewmodel.WeatherViewModelFactory

class WeatherFragment : Fragment() {

    private var _binding: FragmentWeatherBinding? = null
    private val binding get() = _binding!!

    private val viewModel: WeatherViewModel by activityViewModels {
        WeatherViewModelFactory(requireActivity().application)
    }

    private lateinit var hourlyAdapter: HourlyForecastAdapter
    private lateinit var dailyAdapter: DailyForecastAdapter

    private var location: SavedLocation? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentWeatherBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        arguments?.let {
            location = SavedLocation(
                id = it.getInt("ID"),
                name = it.getString("NAME") ?: "",
                country = it.getString("COUNTRY") ?: "",
                latitude = it.getDouble("LAT"),
                longitude = it.getDouble("LON")
            )
        }

        initViews()
        setupObservers()

        location?.let { viewModel.fetchWeatherData(it) }
    }

    private fun initViews() {
        hourlyAdapter = HourlyForecastAdapter(::getWeatherIcon)
        binding.rvHourlyForecast.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        binding.rvHourlyForecast.adapter = hourlyAdapter

        dailyAdapter = DailyForecastAdapter(::getWeatherIcon)
        binding.rvDailyForecast.layoutManager = LinearLayoutManager(requireContext())
        binding.rvDailyForecast.adapter = dailyAdapter
    }

    private fun setupObservers() {
        viewModel.weatherDataMap.observe(viewLifecycleOwner) { weatherMap ->
            location?.let { loc ->
                weatherMap[Pair(loc.latitude, loc.longitude)]?.let { result ->
                    when (result) {
                        is com.example.weatherdemo.utils.Result.Success -> updateWeatherUI(result.data)
                        is com.example.weatherdemo.utils.Result.Error -> { /* Handle error */ }
                    }
                }
            }
        }
    }

    private fun updateWeatherUI(weatherResponse: WeatherResponse) {
        binding.tvLocation.text = "${location?.name}, ${location?.country}"
        binding.tvTemperature.text = "${weatherResponse.currentWeather.temperature.toInt()}°c"
        binding.tvCondition.text = getWeatherConditionString(weatherResponse.currentWeather.weatherCode)
        binding.ivWeatherIcon.setImageResource(getWeatherIcon(weatherResponse.currentWeather.weatherCode))
        binding.tvWind.text = "${weatherResponse.currentWeather.windSpeed}km/hr"
        binding.tvHumidity.text = "${weatherResponse.currentWeather.humidity}%"

        weatherResponse.hourly?.toTwelveHours()?.let { hourlyAdapter.updateData(it) }
        weatherResponse.daily?.let { dailyAdapter.updateData(it) }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun getWeatherConditionString(code: Int): String {
        return when (code) {
            0 -> "Clear Sky"
            1, 2, 3 -> "Partly Cloudy"
            45, 48 -> "Fog"
            51, 53, 55 -> "Drizzle"
            61, 63, 65 -> "Rain"
            80, 81, 82 -> "Rain Showers"
            95 -> "Thunderstorm"
            else -> "Unknown"
        }
    }

    fun getWeatherIcon(code: Int): Int {
        return when (code) {
            0 -> R.drawable.ic_sunny
            1, 2, 3 -> R.drawable.ic_cloudy
            45, 48 -> R.drawable.ic_fog
            51, 53, 55, 61, 63, 65, 80, 81, 82 -> R.drawable.ic_cloud_rain
            95 -> R.drawable.ic_thunderstorm
            else -> R.drawable.ic_cloudy
        }
    }

    companion object {
        fun newInstance(location: SavedLocation): WeatherFragment {
            return WeatherFragment().apply {
                arguments = Bundle().apply {
                    putInt("ID", location.id)
                    putString("NAME", location.name)
                    putString("COUNTRY", location.country)
                    putDouble("LAT", location.latitude)
                    putDouble("LON", location.longitude)
                }
            }
        }
    }
}