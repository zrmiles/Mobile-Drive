package com.example.drivenext.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.core.content.ContextCompat
import com.example.drivenext.R
import com.example.drivenext.SearchResultsActivity
import com.example.drivenext.SettingsActivity
import com.example.drivenext.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var searchView: SearchView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupFragment()
        setupSearchView()
        setupBottomNavigation()
    }

    private fun setupFragment() {
        // Добавляем CarListFragment, если его еще нет
        if (supportFragmentManager.findFragmentById(R.id.fragmentContainer) == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, CarListFragment())
                .commit()
        }
    }

    private fun setupSearchView() {
        searchView = binding.searchView

        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                performSearch(query ?: "")
                searchView.isIconified = true
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                return false
            }
        })
    }

    private fun performSearch(query: String) {
        if (query.isBlank()) return
        val intent = Intent(this, SearchResultsActivity::class.java)
        intent.putExtra("search_query", query)
        startActivity(intent)
    }

    private fun setupBottomNavigation() {
        binding.bottomNavHome.setOnClickListener {
            updateBottomNavigationColors(true, false, false)
        }

        binding.bottomNavFavorites.setOnClickListener {
            Toast.makeText(this, "Раздел 'Избранное' в разработке", Toast.LENGTH_SHORT).show()
            updateBottomNavigationColors(false, true, false)
        }

        binding.bottomNavSettings.setOnClickListener {
            val intent = Intent(this, SettingsActivity::class.java)
            startActivity(intent)
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            updateBottomNavigationColors(false, false, true)
        }

        updateBottomNavigationColors(true, false, false)
    }

    private fun updateBottomNavigationColors(homeSelected: Boolean, favoritesSelected: Boolean, settingsSelected: Boolean) {
        if (homeSelected) {
            binding.bottomNavHomeIcon.setColorFilter(ContextCompat.getColor(this, R.color.bottom_nav_selected))
            binding.bottomNavHomeText.setTextColor(ContextCompat.getColor(this, R.color.bottom_nav_selected))
        } else {
            binding.bottomNavHomeIcon.setColorFilter(ContextCompat.getColor(this, R.color.bottom_nav_unselected))
            binding.bottomNavHomeText.setTextColor(ContextCompat.getColor(this, R.color.bottom_nav_unselected))
        }

        if (favoritesSelected) {
            binding.bottomNavFavoritesIcon.setColorFilter(ContextCompat.getColor(this, R.color.bottom_nav_selected))
            binding.bottomNavFavoritesText.setTextColor(ContextCompat.getColor(this, R.color.bottom_nav_selected))
        } else {
            binding.bottomNavFavoritesIcon.setColorFilter(ContextCompat.getColor(this, R.color.bottom_nav_unselected))
            binding.bottomNavFavoritesText.setTextColor(ContextCompat.getColor(this, R.color.bottom_nav_unselected))
        }

        if (settingsSelected) {
            binding.bottomNavSettingsIcon.setColorFilter(ContextCompat.getColor(this, R.color.bottom_nav_selected))
            binding.bottomNavSettingsText.setTextColor(ContextCompat.getColor(this, R.color.bottom_nav_selected))
        } else {
            binding.bottomNavSettingsIcon.setColorFilter(ContextCompat.getColor(this, R.color.bottom_nav_unselected))
            binding.bottomNavSettingsText.setTextColor(ContextCompat.getColor(this, R.color.bottom_nav_unselected))
        }
    }

}
