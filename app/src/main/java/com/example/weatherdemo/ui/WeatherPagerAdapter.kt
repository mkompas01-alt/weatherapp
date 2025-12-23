package com.example.weatherdemo.ui

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.weatherdemo.data.db.SavedLocation

class WeatherPagerAdapter(fa: FragmentActivity) : FragmentStateAdapter(fa) {

    private val locations = mutableListOf<SavedLocation>()

    override fun getItemCount(): Int = locations.size

    override fun createFragment(position: Int): Fragment {
        return WeatherFragment.newInstance(locations[position])
    }

    fun submitList(newLocations: List<SavedLocation>) {
        locations.clear()
        locations.addAll(newLocations)
        notifyDataSetChanged()
    }
}