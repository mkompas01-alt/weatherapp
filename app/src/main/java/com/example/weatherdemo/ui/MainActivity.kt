package com.example.weatherdemo.ui

import android.os.Bundle
import android.widget.EditText
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.weatherdemo.data.db.SavedLocation
import com.example.weatherdemo.data.models.GeocodingResult
import com.example.weatherdemo.databinding.ActivityMainBinding
import com.example.weatherdemo.viewmodel.WeatherViewModel
import com.example.weatherdemo.viewmodel.WeatherViewModelFactory
import com.google.android.material.tabs.TabLayoutMediator
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var pagerAdapter: WeatherPagerAdapter

    private val viewModel: WeatherViewModel by viewModels {
        WeatherViewModelFactory(application)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initViews()
        setupObservers()
    }

    private fun initViews() {
        pagerAdapter = WeatherPagerAdapter(this)
        binding.viewPager.adapter = pagerAdapter

        TabLayoutMediator(binding.tabLayout, binding.viewPager) { _, _ -> }.attach()

        binding.ivSearch.setOnClickListener {
            showSearchDialog()
        }

        binding.ivDelete.setOnClickListener {
            showDeleteConfirmationDialog()
        }
    }

    private fun setupObservers() {
        lifecycleScope.launch {
            viewModel.savedLocations.collect { locations ->
                pagerAdapter.submitList(locations)
                if (locations.size > pagerAdapter.itemCount) {
                    binding.viewPager.setCurrentItem(locations.size - 1, true)
                }
            }
        }

        viewModel.searchResults.observe(this) { results ->
            if (results.isNotEmpty()) {
                showLocationSelectionDialog(results)
            }
        }

        viewModel.errorMessage.observe(this) { errorMessage ->
            if (!errorMessage.isNullOrEmpty() && errorMessage == "No results found") {
                Toast.makeText(this, "No locations found. Try a different query.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showSearchDialog() {
        val editText = EditText(this).apply { hint = "Enter city name" }
        AlertDialog.Builder(this)
            .setTitle("Add Location")
            .setView(editText)
            .setPositiveButton("Add") { _, _ ->
                val query = editText.text.toString().trim()
                if (query.isNotEmpty()) {
                    viewModel.searchLocation(query)
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showLocationSelectionDialog(locations: List<GeocodingResult>) {
        val locationNames = locations.map { "${it.name}, ${it.country}" }.toTypedArray()
        AlertDialog.Builder(this)
            .setTitle("Select a Location to Add")
            .setItems(locationNames) { _, which ->
                viewModel.saveLocation(locations[which])
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showDeleteConfirmationDialog() {
        lifecycleScope.launch {
            val locations = viewModel.savedLocations.first()
            if (locations.isEmpty()) return@launch

            val currentPosition = binding.viewPager.currentItem
            val locationToDelete = locations[currentPosition]

            AlertDialog.Builder(this@MainActivity)
                .setTitle("Delete Location")
                .setMessage("Are you sure you want to delete ${locationToDelete.name}?")
                .setPositiveButton("Delete") { _, _ ->
                    viewModel.deleteLocation(locationToDelete)
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }
}