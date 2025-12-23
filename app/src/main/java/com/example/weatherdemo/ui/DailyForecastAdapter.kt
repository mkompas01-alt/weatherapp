package com.example.weatherdemo.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.weatherdemo.data.models.Daily
import com.example.weatherdemo.databinding.ItemDailyForecastBinding
import java.text.SimpleDateFormat
import java.util.Locale

class DailyForecastAdapter(private val getWeatherIcon: (Int) -> Int) : RecyclerView.Adapter<DailyForecastAdapter.ViewHolder>() {

    private var dailyData: Daily? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemDailyForecastBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        dailyData?.let { holder.bind(it, position) }
    }

    override fun getItemCount(): Int = dailyData?.time?.size ?: 0

    fun updateData(newDailyData: Daily) {
        this.dailyData = newDailyData
        notifyDataSetChanged()
    }

    inner class ViewHolder(private val binding: ItemDailyForecastBinding) : RecyclerView.ViewHolder(binding.root) {
        private val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        private val outputFormat = SimpleDateFormat("EEEE", Locale.getDefault())

        fun bind(daily: Daily, position: Int) {
            val date = inputFormat.parse(daily.time[position])
            binding.tvDay.text = if(position == 0) "Today" else outputFormat.format(date!!)
            binding.tvMaxTemp.text = "${daily.temperatureMax[position].toInt()}°"
            binding.tvMinTemp.text = "${daily.temperatureMin[position].toInt()}°"
            binding.ivWeatherIcon.setImageResource(getWeatherIcon(daily.weatherCode[position]))
        }
    }
}