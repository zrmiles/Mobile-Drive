package com.example.drivenext

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import com.example.drivenext.model.OnboardingItem
import com.example.drivenext.utils.SessionManager
import com.tbuonomo.viewpagerdotsindicator.DotsIndicator

class OnboardingActivity : AppCompatActivity() {

    private lateinit var sessionManager: SessionManager    // Менеджер сессий для хранения состояния
    private lateinit var viewPager: ViewPager2            // Компонент для отображения страниц онбординга
    private lateinit var skipButton: TextView             // Кнопка для пропуска онбординга
    private lateinit var nextButton: Button               // Кнопка для перехода к следующему экрану
    private lateinit var indicator: DotsIndicator         // Индикатор точек для отображения текущей страницы

    // Список элементов онбординга
    private val onboardingItems = listOf(
        OnboardingItem(
            "Аренда автомобилей",
            "Открой для себя удобный и доступный способ передвижения",
            R.drawable.onboarding_1  // Изображение для первого экрана
        ),
        OnboardingItem(
            "Безопасно и удобно",
            "Арендуй автомобиль и наслаждайся его удобством",
            R.drawable.onboarding_2  // Изображение для второго экрана
        ),
        OnboardingItem(
            "Лучшие предложения",
            "Выбирай понравившееся среди сотен доступных автомобилей",
            R.drawable.onboarding_3  // Изображение для третьего экрана
        )
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_onboarding)  // Устанавливаем макет

        sessionManager = SessionManager(this)  // Инициализируем SessionManager
        initViews()  // Настройка элементов UI
        setupViewPager()  // Настройка ViewPager для переключения страниц
        updateUI()  // Обновляем UI в зависимости от текущей страницы
    }

    // Инициализация всех элементов UI
    private fun initViews() {
        viewPager = findViewById(R.id.viewPager)        // Получаем ViewPager
        skipButton = findViewById(R.id.skipButton)      // Получаем кнопку "Пропустить"
        nextButton = findViewById(R.id.nextButton)      // Получаем кнопку "Далее"
        indicator = findViewById(R.id.indicator)        // Получаем индикатор точек

        // Обработчик для кнопки "Пропустить"
        skipButton.setOnClickListener {
            completeOnboarding()  // Завершаем онбординг
        }

        // Обработчик для кнопки "Далее"
        nextButton.setOnClickListener {
            // Если мы не на последней странице, переходим к следующей
            if (viewPager.currentItem < onboardingItems.size - 1) {
                viewPager.currentItem = viewPager.currentItem + 1
            } else {
                // Если мы на последней странице, завершаем онбординг
                completeOnboarding()
            }
        }
    }

    // Настройка ViewPager для переключения страниц
    private fun setupViewPager() {
        val adapter = OnboardingAdapter(onboardingItems)  // Создаем адаптер для данных онбординга
        viewPager.adapter = adapter  // Устанавливаем адаптер

        // Подключаем индикатор точек к ViewPager
        indicator.attachTo(viewPager)

        // Обработчик изменения страницы в ViewPager
        viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                updateUI()  // Обновляем UI в зависимости от выбранной страницы
            }
        })
    }

    // Обновляем UI в зависимости от текущей страницы
    private fun updateUI() {
        // Проверяем, если мы на последней странице онбординга
        when (viewPager.currentItem) {
            onboardingItems.size - 1 -> {
                nextButton.text = "Поехали"  // На последней странице меняем текст кнопки на "Поехали"
                skipButton.visibility = TextView.GONE  // Прячем кнопку "Пропустить" на последней странице
            }
            else -> {
                nextButton.text = "Далее"  // На остальных страницах текст кнопки "Далее"
                skipButton.visibility = TextView.VISIBLE  // Показываем кнопку "Пропустить"
            }
        }
    }

    // Завершаем онбординг, сохраняем состояние и переходим на следующий экран
    private fun completeOnboarding() {
        println("DEBUG: Starting completeOnboarding")
        sessionManager.setOnboardingCompleted(true)  // Помечаем онбординг как завершенный
        println("DEBUG: Onboarding completed flag set to: ${sessionManager.isOnboardingCompleted()}")

        // Переход на экран приветствия
        val intent = Intent(this, WelcomeActivity::class.java)
        println("DEBUG: Starting WelcomeActivity")
        startActivity(intent)

        println("DEBUG: Finishing OnboardingActivity")
        finish()  // Закрываем активность онбординга
    }
}
