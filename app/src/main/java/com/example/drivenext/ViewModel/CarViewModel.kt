package com.example.drivenext.ViewModel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.drivenext.model.Car
import com.example.drivenext.repository.CarRepository
import com.example.drivenext.repository.Result
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class CarViewModel : ViewModel() {

    private val carRepository = CarRepository()

    private val _cars = MutableLiveData<List<Car>>()
    val cars: LiveData<List<Car>> get() = _cars

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> get() = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> get() = _error

    // Загружаем все автомобили
    suspend fun loadCars() {
        _isLoading.value = true
        _error.value = null // Очищаем предыдущие ошибки
        try {
            val result = withContext(Dispatchers.IO) {
                carRepository.getCars()
            }

            if (result is Result.Success) {
                _cars.value = result.data // Присваиваем только данные
                _error.value = null // Очищаем ошибки при успехе
            } else if (result is Result.Error) {
                _error.value = result.exception.message ?: "Ошибка загрузки данных"
            }
        } catch (e: Exception) {
            _error.value = "Ошибка: ${e.message ?: "Неизвестная ошибка"}"
        } finally {
            _isLoading.value = false
        }
    }

    // Выполнение поиска автомобилей
    suspend fun searchCars(query: String) {
        _isLoading.value = true
        _error.value = null // Очищаем предыдущие ошибки
        try {
            val result = withContext(Dispatchers.IO) {
                carRepository.searchCars(query)
            }

            if (result is Result.Success) {
                _cars.value = result.data // Присваиваем только данные
                _error.value = null // Очищаем ошибки при успехе
            } else if (result is Result.Error) {
                _error.value = result.exception.message ?: "Ошибка поиска"
            }
        } catch (e: Exception) {
            _error.value = "Ошибка: ${e.message ?: "Неизвестная ошибка"}"
        } finally {
            _isLoading.value = false
        }
    }
}
