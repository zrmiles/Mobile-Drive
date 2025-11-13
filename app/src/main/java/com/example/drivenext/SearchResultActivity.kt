package com.example.drivenext

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.drivenext.ViewModel.CarViewModel
import com.example.drivenext.adapter.CarAdapter
import com.example.drivenext.databinding.ActivitySearchResultsBinding
import com.example.drivenext.model.Car
import kotlinx.coroutines.launch

class SearchResultsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySearchResultsBinding   // Binding для привязки с элементами UI
    private lateinit var carAdapter: CarAdapter                  // Адаптер для отображения списка автомобилей
    private val carViewModel: CarViewModel by viewModels()        // ViewModel для работы с данными

    private var currentQuery: String = ""  // Текущий поисковый запрос

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySearchResultsBinding.inflate(layoutInflater)  // Инициализация Binding
        setContentView(binding.root)  // Устанавливаем корневой макет

        // Получаем поисковый запрос из Intent
        currentQuery = intent.getStringExtra("search_query") ?: ""

        setupViews()  // Настройка всех элементов интерфейса
        observeViewModel()  // Наблюдение за изменениями ViewModel
        loadSearchResults(currentQuery)  // Загружаем результаты поиска по запросу
    }

    // Настройка всех элементов UI (кнопки, RecyclerView и т.д.)
    private fun setupViews() {
        // Устанавливаем текст с поисковым запросом
        binding.searchQueryText.text = "По запросу: \"$currentQuery\""

        // Настройка адаптера для списка автомобилей
        carAdapter = CarAdapter(
            onBookClick = { car ->
                Toast.makeText(this, "Бронирование: ${car.brand} ${car.model}", Toast.LENGTH_SHORT)
                    .show()
            },
            onDetailsClick = { car ->
                Toast.makeText(this, "Детали: ${car.brand} ${car.model}", Toast.LENGTH_SHORT).show()
            }
        )

        // Настроим RecyclerView для отображения списка автомобилей
        binding.carsRecyclerView.apply {
            adapter = carAdapter
            layoutManager = LinearLayoutManager(this@SearchResultsActivity)
        }

        // Настройка поиска (SearchView)
        binding.searchView.setQuery(currentQuery, false)
        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String): Boolean {
                currentQuery = query  // Обновляем текущий поисковый запрос
                binding.searchQueryText.text = "По запросу: \"$currentQuery\""
                loadSearchResults(query)  // Загружаем результаты поиска
                return true
            }

            override fun onQueryTextChange(newText: String): Boolean {
                return false  // Не требуется обработка изменений текста
            }
        })

        // Кнопка повтора поиска (если произошла ошибка)
        binding.errorLayout.root.findViewById<Button>(R.id.retryButton).setOnClickListener {
            loadSearchResults(currentQuery)  // Повторный поиск с текущим запросом
        }

        // Кнопка изменения запроса (если результатов нет)
        binding.emptyResultsLayout.findViewById<Button>(R.id.retrySearchButton).setOnClickListener {
            binding.searchView.isIconified = false  // Разворачиваем поле поиска
        }
    }

    // Наблюдение за изменениями ViewModel
    private fun observeViewModel() {
        carViewModel.isLoading.observe(this) { isLoading ->
            if (isLoading) {
                showLoading()
            } else {
                hideLoading()
            }
        }

        carViewModel.error.observe(this) { error ->
            if (error != null) {
                showError(error)
            }
        }

        carViewModel.cars.observe(this) { cars ->
            displaySearchResults(cars)
        }
    }

    // Метод для загрузки результатов поиска
    private fun loadSearchResults(query: String) {
        lifecycleScope.launch {
            try {
                carViewModel.searchCars(query)  // Используем ViewModel для поиска
            } catch (e: Exception) {
                showError("Ошибка поиска: ${e.message}")
            }
        }
    }

    // Метод для скрытия загрузки
    private fun hideLoading() {
        binding.loadingLayout.root.visibility = View.GONE
    }

    // Метод для отображения результатов поиска
    private fun displaySearchResults(cars: List<Car>) {
        if (cars.isEmpty()) {
            showEmptyResults()  // Если результаты пусты, показываем экран с сообщением о пустых результатах
        } else {
            showCars(cars)  // Если есть результаты, отображаем список автомобилей
        }
        binding.resultsCountText.text = "Найдено: ${cars.size} автомобилей"  // Отображаем количество найденных автомобилей
    }

    // Метод для показа экрана загрузки
    private fun showLoading() {
        binding.loadingLayout.root.visibility = View.VISIBLE
        binding.carsRecyclerView.visibility = View.GONE
        binding.errorLayout.root.visibility = View.GONE
        binding.emptyResultsLayout.visibility = View.GONE
    }

    // Метод для отображения списка автомобилей
    private fun showCars(cars: List<Car>) {
        binding.loadingLayout.root.visibility = View.GONE
        binding.carsRecyclerView.visibility = View.VISIBLE
        binding.errorLayout.root.visibility = View.GONE
        binding.emptyResultsLayout.visibility = View.GONE
        carAdapter.submitList(cars)  // Передаем список автомобилей в адаптер
    }

    // Метод для отображения ошибки
    private fun showError(message: String) {
        binding.loadingLayout.root.visibility = View.GONE
        binding.carsRecyclerView.visibility = View.GONE
        binding.errorLayout.root.visibility = View.VISIBLE
        binding.emptyResultsLayout.visibility = View.GONE

        binding.errorLayout.root.findViewById<TextView>(R.id.errorText).text = message  // Отображаем сообщение об ошибке
    }

    // Метод для отображения сообщения о пустых результатах
    private fun showEmptyResults() {
        binding.loadingLayout.root.visibility = View.GONE
        binding.carsRecyclerView.visibility = View.GONE
        binding.errorLayout.root.visibility = View.GONE
        binding.emptyResultsLayout.visibility = View.VISIBLE  // Показываем экран с пустыми результатами
    }
}
