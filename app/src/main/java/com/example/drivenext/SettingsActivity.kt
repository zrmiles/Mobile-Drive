package com.example.drivenext

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import com.example.drivenext.databinding.ActivitySettingsBinding
import com.example.drivenext.ui.MainActivity
import com.example.drivenext.ui.ProfileActivity
import com.example.drivenext.utils.SessionManager

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding    // Binding для привязки с элементами UI
    private lateinit var sessionManager: SessionManager      // Менеджер сессий для управления данными пользователя

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)  // Инициализация Binding
        setContentView(binding.root)  // Устанавливаем корневой макет

        sessionManager = SessionManager(this)  // Инициализация SessionManager
        setupUserData()  // Настройка данных пользователя
        setupSettings()  // Настройка настроек (тема, уведомления)
        setupClickListeners()  // Настройка обработчиков кликов
        setupBottomNavigation()  // Настройка нижней навигации
        setupBackPressedHandler()  // Обработчик для кнопки "Назад"
    }

    // Заполнение данных пользователя на экране
    private fun setupUserData() {
        binding.userName.text = sessionManager.getUserName()  // Отображаем имя пользователя
        binding.userEmail.text = sessionManager.getUserEmail()  // Отображаем email пользователя
    }

    // Настройка настроек (тема и уведомления)
    private fun setupSettings() {
        // Устанавливаем состояние переключателей в зависимости от данных из SessionManager
        binding.themeSwitch.isChecked = sessionManager.getThemeMode() == "dark"  // Устанавливаем состояние для темы
        binding.notificationsSwitch.isChecked = sessionManager.getNotificationsEnabled()  // Устанавливаем состояние для уведомлений
    }

    // Настройка нижней навигации
    private fun setupBottomNavigation() {
        // Устанавливаем активную вкладку (текущая вкладка — "Настройки")
        updateBottomNavigationColors(false, false, true)

        // Обработчики кликов для нижней навигации
        binding.bottomNavHome.setOnClickListener {
            navigateToMain()  // Переход на главный экран
        }

        binding.bottomNavFavorites.setOnClickListener {
            navigateToFavorites()  // Переход на экран избранного (в разработке)
        }

        binding.bottomNavSettings.setOnClickListener {
            updateBottomNavigationColors(false, false, true)  // Обновление цвета для вкладки "Настройки"
        }
    }

    // Обновление цветов в нижней навигации
    private fun updateBottomNavigationColors(
        homeSelected: Boolean,
        favoritesSelected: Boolean,
        settingsSelected: Boolean
    ) {
        // Обновляем цвет для кнопки "Главная"
        if (homeSelected) {
            binding.bottomNavHomeIcon.setColorFilter(ContextCompat.getColor(this, R.color.bottom_nav_selected))
            binding.bottomNavHomeText.setTextColor(ContextCompat.getColor(this, R.color.bottom_nav_selected))
        } else {
            binding.bottomNavHomeIcon.setColorFilter(ContextCompat.getColor(this, R.color.bottom_nav_unselected))
            binding.bottomNavHomeText.setTextColor(ContextCompat.getColor(this, R.color.bottom_nav_unselected))
        }

        // Обновляем цвет для кнопки "Избранное"
        if (favoritesSelected) {
            binding.bottomNavFavoritesIcon.setColorFilter(ContextCompat.getColor(this, R.color.bottom_nav_selected))
            binding.bottomNavFavoritesText.setTextColor(ContextCompat.getColor(this, R.color.bottom_nav_selected))
        } else {
            binding.bottomNavFavoritesIcon.setColorFilter(ContextCompat.getColor(this, R.color.bottom_nav_unselected))
            binding.bottomNavFavoritesText.setTextColor(ContextCompat.getColor(this, R.color.bottom_nav_unselected))
        }

        // Обновляем цвет для кнопки "Настройки"
        if (settingsSelected) {
            binding.bottomNavSettingsIcon.setColorFilter(ContextCompat.getColor(this, R.color.bottom_nav_selected))
            binding.bottomNavSettingsText.setTextColor(ContextCompat.getColor(this, R.color.bottom_nav_selected))
        } else {
            binding.bottomNavSettingsIcon.setColorFilter(ContextCompat.getColor(this, R.color.bottom_nav_unselected))
            binding.bottomNavSettingsText.setTextColor(ContextCompat.getColor(this, R.color.bottom_nav_unselected))
        }
    }

    // Переход на главный экран
    private fun navigateToMain() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        startActivity(intent)
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)  // Плавный переход
        finish()  // Закрываем текущую активность
    }

    // Заглушка для перехода на экран избранного (в разработке)
    private fun navigateToFavorites() {
        Toast.makeText(this, "Раздел 'Избранное' в разработке", Toast.LENGTH_SHORT).show()
    }

    // Настройка обработчиков кликов по кнопкам и разделам в настройках
    private fun setupClickListeners() {
        // Переход на профиль пользователя
        binding.profileSection.setOnClickListener {
            navigateToProfile()
        }

        // Переход на экран бронирования (в разработке)
        binding.menuBookings.setOnClickListener {
            navigateToBookings()
        }

        // Переход на экран подключения автомобиля (в разработке)
        binding.menuConnectCar.setOnClickListener {
            navigateToConnectCar()
        }

        // Переход на раздел помощи (в разработке)
        binding.menuHelp.setOnClickListener {
            navigateToHelp()
        }

        // Переход на экран приглашений
        binding.menuInvite.setOnClickListener {
            navigateToInvite()
        }

        // Переключатель для изменения темы
        binding.themeSwitch.setOnCheckedChangeListener { _, isChecked ->
            saveThemeSetting(isChecked)
        }

        // Переключатель для включения/выключения уведомлений
        binding.notificationsSwitch.setOnCheckedChangeListener { _, isChecked ->
            saveNotificationSetting(isChecked)
        }
    }

    // Обработчик кнопки "Назад"
    override fun onResume() {
        super.onResume()
        updateBottomNavigationColors(false, false, true)  // Обновляем активную вкладку на "Настройки"
    }

    // Обработчик для нажатия кнопки "Назад" на устройстве
    private fun setupBackPressedHandler() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                navigateToMain()  // Переход на главный экран при нажатии "Назад"
            }
        })
    }

    // Переход на экран профиля
    private fun navigateToProfile() {
        val intent = Intent(this, ProfileActivity::class.java)
        startActivity(intent)
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
    }

    // Заглушка для экрана бронирований (в разработке)
    private fun navigateToBookings() {
        Toast.makeText(this, "Экран бронирований в разработке", Toast.LENGTH_SHORT).show()
    }

    // Заглушка для экрана подключения автомобиля (в разработке)
    private fun navigateToConnectCar() {
        Toast.makeText(this, "Подключение автомобиля в разработке", Toast.LENGTH_SHORT).show()
    }

    // Заглушка для раздела помощи (в разработке)
    private fun navigateToHelp() {
        Toast.makeText(this, "Раздел помощи в разработке", Toast.LENGTH_SHORT).show()
    }

    // Переход на экран приглашений
    private fun navigateToInvite() {
        try {
            val inviteIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, "Присоединяйся к DriveNext! Скачай приложение по ссылке: [ссылка]")
                type = "text/plain"
            }
            startActivity(Intent.createChooser(inviteIntent, "Пригласить друга"))
        } catch (e: Exception) {
            Toast.makeText(this, "Не удалось открыть диалог приглашения", Toast.LENGTH_SHORT).show()
        }
    }

    // Сохранение настроек темы
    private fun saveThemeSetting(isDarkMode: Boolean) {
        val themeMode = if (isDarkMode) "dark" else "light"
        sessionManager.saveThemeMode(themeMode)

        if (isDarkMode) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)  // Устанавливаем темную тему
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)  // Устанавливаем светлую тему
        }

        Toast.makeText(this, "Тема изменена", Toast.LENGTH_SHORT).show()
    }

    // Сохранение настроек уведомлений
    private fun saveNotificationSetting(isEnabled: Boolean) {
        sessionManager.saveNotificationsEnabled(isEnabled)
        val message = if (isEnabled) "Уведомления включены" else "Уведомления выключены"
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
