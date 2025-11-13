package com.example.drivenext.repository

import com.example.drivenext.R
import com.example.drivenext.model.Car
import kotlinx.coroutines.delay  // Используем для имитации задержки (например, для сетевых запросов)

// Класс, который представляет результат операции (успех или ошибка,закрыт)
sealed class Result<out T> {

    // Результат успешного выполнения операции с данными типа T
    data class Success<out T>(val data: T) : Result<T>()

    // Результат ошибки, содержащий исключение
    data class Error(val exception: Exception) : Result<Nothing>()
}

// Репозиторий для работы с данными автомобилей,аси-соп
class CarRepository {

    // Метод для поиска автомобилей по запросу
    suspend fun searchCars(query: String): Result<List<Car>> {
        return try {
            delay(1000) // Имитация задержки (например, сетевой запрос)

            // Пример данных для автомобилей
            val testCars = listOf(
                Car(
                    "1",
                    "S 450d",
                    "Mercedes-Benz",
                    27900,
                    "А/Т",
                    "Бензин",
                    R.drawable.mercedes_s500
                ),
                Car(
                    "2",
                    "E 220d",
                    "Mercedes-Benz",
                    25900,
                    "А/Т",
                    "Бензин",
                    R.drawable.mercedes_s500
                ),
                Car("3", "Model S", "Tesla", 21900, "А/Т", "Электро", R.drawable.mercedes_s500),
                Car(
                    "4",
                    "GLS 450d",
                    "Mercedes-Benz",
                    31900,
                    "А/Т",
                    "Бензин",
                    R.drawable.mercedes_s500
                ),
                Car("5", "520d", "BMW", 26900, "А/Т", "Бензин", R.drawable.mercedes_s500)
            )

            // Фильтрация машин по запросу пользователя
            val filteredCars = testCars.filter { car ->
                // Фильтруем по марке или модели, не привязываясь к конкретным ключевым словам
                car.model.contains(query, ignoreCase = true) || car.brand.contains(query, ignoreCase = true)
            }

            // Возвращаем успешный результат с отфильтрованными автомобилями
            Result.Success(filteredCars)
        } catch (e: Exception) {
            // В случае ошибки возвращаем результат ошибки
            Result.Error(e)
        }
    }

    // Метод для получения всех автомобилей (например, с сервера или из базы данных,сопррограмм)
    suspend fun getCars(): Result<List<Car>> {
        return try {
            delay(2000) // Имитация задержки (например, загрузка данных с сервера)

            // Пример списка автомобилей
            val cars = listOf(
                Car(
                    "1",
                    "S 450d",
                    "Mercedes-Benz",
                    27900,
                    "А/Т",
                    "Бензин",
                    R.drawable.mercedes_s500
                ),
                Car(
                    "2",
                    "E 220d",
                    "Mercedes-Benz",
                    25900,
                    "А/Т",
                    "Бензин",
                    R.drawable.mercedes_s500
                ),
                Car("3", "Model S", "Tesla", 21900, "А/Т", "Электро", R.drawable.mercedes_s500),
                Car(
                    "4",
                    "GLS 450d",
                    "Mercedes-Benz",
                    31900,
                    "А/Т",
                    "Бензин",
                    R.drawable.mercedes_s500
                ),
                Car(
                    "5",
                    "520d",
                    "BMW",
                    26900,
                    "А/Т",
                    "Бензин",
                    R.drawable.mercedes_s500
                )  // Пример новой машины
            )

            // Возвращаем успешный результат с полным списком автомобилей
            Result.Success(cars)
        } catch (e: Exception) {
            // В случае ошибки возвращаем результат ошибки
            Result.Error(e)
        }
    }
}
