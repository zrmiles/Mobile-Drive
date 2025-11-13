package com.example.drivenext.ui

import android.R
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.drivenext.LoginActivity
import com.example.drivenext.utils.SessionManager
import com.example.drivenext.databinding.ActivityProfileBinding

class ProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfileBinding    // Binding для взаимодействия с элементами UI
    private lateinit var sessionManager: SessionManager      // Менеджер сессий для управления авторизацией

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)  // Инициализируем Binding
        setContentView(binding.root)  // Устанавливаем корневой макет

        sessionManager =
            SessionManager(this)  // Инициализируем SessionManager для работы с сессией пользователя

        setupUserData()  // Настроим отображение данных о пользователе
        setupClickListeners()  // Настроим обработчики кликов
        setupBottomNavigation()  // Настроим нижнюю навигацию
        setupBackPressedHandler()  // Обработчик для кнопки "Назад"
    }

    // Заполнение данных пользователя на экране
    private fun setupUserData() {
        binding.userName.text = sessionManager.getUserName()    // Отображаем имя пользователя
        binding.userEmail.text = sessionManager.getUserEmail()  // Отображаем email
        binding.userJoinDate.text = sessionManager.getUserJoinDate()  // Отображаем дату регистрации
        binding.userGender.text = sessionManager.getUserGender()  // Отображаем пол
        binding.userGoogleEmail.text = sessionManager.getUserGoogleEmail()  // Отображаем email для Google
    }

    // Настройка нижней навигации
    private fun setupBottomNavigation() {
        // Устанавливаем активную вкладку (в данном случае, настройки, так как профиль открыт из настроек)
        updateBottomNavigationColors(false, false, true)

        // Обработчик клика по кнопке "Главная"
        binding.bottomNavHome.setOnClickListener {
            navigateToMain()
        }

        // Обработчик клика по кнопке "Избранное"
        binding.bottomNavFavorites.setOnClickListener {
            navigateToFavorites()  // Пока раздел "Избранное" в разработке
        }

        // Обработчик клика по кнопке "Настройки"
        binding.bottomNavSettings.setOnClickListener {
            finish()  // Закрываем текущую активность
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
        }
    }

    // Обновление цветов в нижней навигации в зависимости от выбранной вкладки
    private fun updateBottomNavigationColors(
        homeSelected: Boolean,
        favoritesSelected: Boolean,
        settingsSelected: Boolean
    ) {
        // Обновляем цвет для кнопки "Главная"
        if (homeSelected) {
            binding.bottomNavHomeIcon.setColorFilter(ContextCompat.getColor(this, com.example.drivenext.R.color.bottom_nav_selected))
            binding.bottomNavHomeText.setTextColor(ContextCompat.getColor(this, com.example.drivenext.R.color.bottom_nav_selected))
        } else {
            binding.bottomNavHomeIcon.setColorFilter(ContextCompat.getColor(this, com.example.drivenext.R.color.bottom_nav_unselected))
            binding.bottomNavHomeText.setTextColor(ContextCompat.getColor(this, com.example.drivenext.R.color.bottom_nav_unselected))
        }

        // Обновляем цвет для кнопки "Избранное"
        if (favoritesSelected) {
            binding.bottomNavFavoritesIcon.setColorFilter(ContextCompat.getColor(this, com.example.drivenext.R.color.bottom_nav_selected))
            binding.bottomNavFavoritesText.setTextColor(ContextCompat.getColor(this, com.example.drivenext.R.color.bottom_nav_selected))
        } else {
            binding.bottomNavFavoritesIcon.setColorFilter(ContextCompat.getColor(this, com.example.drivenext.R.color.bottom_nav_unselected))
            binding.bottomNavFavoritesText.setTextColor(ContextCompat.getColor(this, com.example.drivenext.R.color.bottom_nav_unselected))
        }

        // Обновляем цвет для кнопки "Настройки"
        if (settingsSelected) {
            binding.bottomNavSettingsIcon.setColorFilter(ContextCompat.getColor(this, com.example.drivenext.R.color.bottom_nav_selected))
            binding.bottomNavSettingsText.setTextColor(ContextCompat.getColor(this, com.example.drivenext.R.color.bottom_nav_selected))
        } else {
            binding.bottomNavSettingsIcon.setColorFilter(ContextCompat.getColor(this, com.example.drivenext.R.color.bottom_nav_unselected))
            binding.bottomNavSettingsText.setTextColor(ContextCompat.getColor(this, com.example.drivenext.R.color.bottom_nav_unselected))
        }
    }

    // Переход на главный экран
    private fun navigateToMain() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP  // Очищаем стэк активностей
        startActivity(intent)
        overridePendingTransition(R.anim.fade_in, R.anim.fade_out)  // Анимация при переходе
        finish()  // Закрываем текущую активность
    }

    // Заглушка для перехода в раздел "Избранное" (в разработке)
    private fun navigateToFavorites() {
        Toast.makeText(this, "Раздел 'Избранное' в разработке", Toast.LENGTH_SHORT).show()
    }

    // Переход на экран настроек
    private fun navigateToSettings() {
        finish()  // Закрываем профиль и возвращаемся в настройки
        overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
    }

    // Настройка обработчиков кликов по элементам в профиле
    private fun setupClickListeners() {
        // Обработчик для аватара (смена аватара)
        binding.userAvatar.setOnClickListener {
            showChangeAvatarDialog()  // Показать диалог для смены аватара
        }

        binding.avatarChangeIndicator.setOnClickListener {
            showChangeAvatarDialog()  // Показать диалог для смены аватара
        }

        // Обработчик для смены пароля
        binding.changePasswordSection.setOnClickListener {
            showChangePasswordDialog()  // Показать диалог для смены пароля
        }

        // Обработчик для выхода из профиля
        binding.logoutButton.setOnClickListener {
            performLogout()  // Выполнить выход
        }
    }

    // Обработчик для кнопки "Назад"
    private fun setupBackPressedHandler() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                finish()  // Закрываем текущую активность при нажатии кнопки "Назад"
                overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
            }
        })
    }

    // Заглушка для диалога смены аватара
    private fun showChangeAvatarDialog() {
        Toast.makeText(this, "Функция смены аватара в разработке", Toast.LENGTH_SHORT).show()
    }

    // Заглушка для диалога смены пароля
    private fun showChangePasswordDialog() {
        Toast.makeText(this, "Функция смены пароля в разработке", Toast.LENGTH_SHORT).show()
    }

    // Логика выхода из системы
    private fun performLogout() {
        sessionManager.completeLogout()  // Завершаем сессию и очищаем данные пользователя

        Toast.makeText(this, "Вы вышли из профиля", Toast.LENGTH_SHORT).show()

        // Переход на экран входа
        val intent = Intent(this, LoginActivity::class.java)

        // Очищаем back stack, чтобы пользователь не мог вернуться назад
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK

        startActivity(intent)
        overridePendingTransition(R.anim.fade_in, R.anim.fade_out)  // Плавный переход
        finish()  // Закрываем текущую активность
    }
}