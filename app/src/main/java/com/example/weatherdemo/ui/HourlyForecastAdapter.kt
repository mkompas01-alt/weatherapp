package com.example.weatherdemo.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.weatherdemo.data.models.Hourly
import com.example.weatherdemo.databinding.ItemHourlyForecastBinding
import java.text.SimpleDateFormat
import java.util.Locale

class HourlyForecastAdapter(private val getWeatherIcon: (Int) -> Int) : RecyclerView.Adapter<HourlyForecastAdapter.ViewHolder>() {

    private var hourlyData: Hourly? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemHourlyForecastBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        hourlyData?.let { holder.bind(it, position) }
    }

    override fun getItemCount(): Int = hourlyData?.time?.size ?: 0

    fun updateData(newHourlyData: Hourly) {
        this.hourlyData = newHourlyData
        notifyDataSetChanged()
    }

    inner class ViewHolder(private val binding: ItemHourlyForecastBinding) : RecyclerView.ViewHolder(binding.root) {
        private val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm", Locale.getDefault())
        private val outputFormat = SimpleDateFormat("h a", Locale.getDefault())

        fun bind(hourly: Hourly, position: Int) {
            val time = inputFormat.parse(hourly.time[position])
            binding.tvTime.text = outputFormat.format(time!!).lowercase()
            binding.tvTemperature.text = "${hourly.temperature[position].toInt()}°"
            binding.ivWeatherIcon.setImageResource(getWeatherIcon(hourly.weatherCode[position]))
        }
    }
}