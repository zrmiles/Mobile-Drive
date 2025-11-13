package com.example.drivenext.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.drivenext.databinding.ItemCarBinding
import com.example.drivenext.model.Car

// Адаптер для отображения списка автомобилей с использованием ViewBinding и DiffUtil
class CarAdapter(
    private val onBookClick: (Car) -> Unit = {},        // Обработчик для кнопки бронирования
    private val onDetailsClick: (Car) -> Unit = {}      // Обработчик для кнопки с деталями
) : ListAdapter<Car, CarAdapter.CarViewHolder>(CarDiffCallback()) {

    // Создание нового ViewHolder для каждого элемента списка
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CarViewHolder {
        val binding = ItemCarBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return CarViewHolder(binding)
    }

    // Привязка данных для элемента списка (автомобиля)
    override fun onBindViewHolder(holder: CarViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    // Внутренний класс ViewHolder для каждого элемента списка с использованием ViewBinding
    inner class CarViewHolder(
        private val binding: ItemCarBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        // Метод для привязки данных автомобиля к UI элементам
        fun bind(car: Car) {
            // Устанавливаем данные автомобиля в соответствующие элементы через ViewBinding
            binding.modelText.text = car.model
            binding.brandText.text = car.brand
            binding.priceText.text = "${car.price}₽ в сутки"
            binding.transmissionText.text = car.transmission
            binding.fuelText.text = car.fuelType
            binding.carImage.setImageResource(car.imageResID)

            // Устанавливаем обработчики для кнопок
            binding.bookButton.setOnClickListener {
                onBookClick(car)
            }

            binding.detailsButton.setOnClickListener {
                onDetailsClick(car)
            }
        }
    }

    // Callback для DiffUtil для эффективного обновления списка
    class CarDiffCallback : DiffUtil.ItemCallback<Car>() {
        override fun areItemsTheSame(oldItem: Car, newItem: Car): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Car, newItem: Car): Boolean {
            return oldItem == newItem
        }
    }
}