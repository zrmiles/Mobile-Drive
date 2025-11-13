package com.example.drivenext.ui

import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.drivenext.R
import com.example.drivenext.adapter.CarAdapter
import com.example.drivenext.databinding.FragmentCarListBinding
import com.example.drivenext.model.Car
import com.example.drivenext.ViewModel.CarViewModel
import kotlinx.coroutines.launch

class CarListFragment : Fragment(R.layout.fragment_car_list) {

    private var _binding: FragmentCarListBinding? = null
    private val binding get() = _binding!!
    
    private val carViewModel: CarViewModel by viewModels()
    private lateinit var carAdapter: CarAdapter

    override fun onViewCreated(view: android.view.View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        _binding = FragmentCarListBinding.bind(view)

        setupRecyclerView()
        observeViewModel()
        loadCars()
    }

    private fun setupRecyclerView() {
        carAdapter = CarAdapter(
            onBookClick = { car -> navigateToBooking(car) },
            onDetailsClick = { car -> navigateToDetails(car) }
        )

        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = carAdapter
        }
    }

    private fun observeViewModel() {
        carViewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            if (isLoading) {
                showLoading()
            } else {
                hideLoading()
            }
        }

        carViewModel.error.observe(viewLifecycleOwner) { error ->
            error?.let {
                showError(it)
            }
        }

        carViewModel.cars.observe(viewLifecycleOwner) { cars ->
            if (cars != null && cars.isNotEmpty()) {
                showCars(cars)
            } else {
                showEmptyState()
            }
        }
    }

    private fun loadCars() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                carViewModel.loadCars()
            } catch (e: Exception) {
                showError("Ошибка загрузки данных: ${e.message}")
            }
        }
    }

    private fun showLoading() {
        binding.recyclerView.visibility = View.GONE
        binding.loadingLayout.root.visibility = View.VISIBLE
        binding.errorLayout.root.visibility = View.GONE
    }

    private fun hideLoading() {
        binding.loadingLayout.root.visibility = View.GONE
    }

    private fun showCars(cars: List<Car>) {
        binding.recyclerView.visibility = View.VISIBLE
        binding.loadingLayout.root.visibility = View.GONE
        binding.errorLayout.root.visibility = View.GONE
        carAdapter.submitList(cars)
    }

    private fun showError(message: String) {
        binding.recyclerView.visibility = View.GONE
        binding.loadingLayout.root.visibility = View.GONE
        binding.errorLayout.root.visibility = View.VISIBLE
        binding.errorLayout.root.findViewById<TextView>(R.id.errorText)?.text = message
        
        // Кнопка повтора
        binding.errorLayout.root.findViewById<View>(R.id.retryButton)?.setOnClickListener {
            loadCars()
        }
    }

    private fun showEmptyState() {
        binding.recyclerView.visibility = View.GONE
        binding.loadingLayout.root.visibility = View.GONE
        binding.errorLayout.root.visibility = View.GONE
    }

    private fun navigateToBooking(car: Car) {
        Toast.makeText(requireContext(), "Бронирование: ${car.brand} ${car.model}", Toast.LENGTH_SHORT).show()
    }

    private fun navigateToDetails(car: Car) {
        Toast.makeText(requireContext(), "Детали: ${car.brand} ${car.model}", Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
