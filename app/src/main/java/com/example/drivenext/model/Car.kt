package com.example.drivenext.model

// Модель данных для автомобиля
data class Car(
    val id: String,
    val model: String,
    val brand: String,
    val price: Int,
    val transmission: String,
    val fuelType: String,
    val imageResID: Int
)