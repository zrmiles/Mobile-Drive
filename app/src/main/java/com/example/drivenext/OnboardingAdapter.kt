package com.example.drivenext

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.example.drivenext.model.OnboardingItem

// Адаптер для отображения элементов онбординга в RecyclerView
class OnboardingAdapter(private val items: List<OnboardingItem>) :
    RecyclerView.Adapter<OnboardingAdapter.ViewHolder>() {

    // ViewHolder для каждого элемента онбординга
    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        // Ссылаемся на элементы интерфейса, которые будем заполнять
        private val titleText: TextView = itemView.findViewById(R.id.titleText)          // Заголовок
        private val descriptionText: TextView = itemView.findViewById(R.id.descriptionText) // Описание
        private val onboardingImage: ImageView = itemView.findViewById(R.id.onboardingImage) // Изображение

        // Метод для привязки данных элемента к UI
        fun bind(item: OnboardingItem) {
            titleText.text = item.title          // Устанавливаем заголовок
            descriptionText.text = item.description // Устанавливаем описание
            onboardingImage.setImageResource(item.imageRes) // Устанавливаем изображение
        }
    }

    // Метод для создания нового ViewHolder
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        // Инфляция макета элемента списка (каждого экрана онбординга)
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_onboarding, parent, false)
        return ViewHolder(view)  // Возвращаем новый ViewHolder
    }

    // Привязка данных к ViewHolder
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])  // Заполняем ViewHolder данными элемента по позиции
    }

    // Метод для получения количества элементов в списке
    override fun getItemCount(): Int = items.size  // Возвращаем количество элементов в списке
}
