package com.example.drivenext

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.drivenext.databinding.ActivityWelcomeBinding

class WelcomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityWelcomeBinding    // Binding для привязки элементов UI

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWelcomeBinding.inflate(layoutInflater)  // Инициализация Binding
        setContentView(binding.root)  // Устанавливаем корневой макет

        setupClickListeners()  // Настройка обработчиков кликов
    }

    // Настройка обработчиков кликов для кнопок "Войти" и "Зарегистрироваться"
    private fun setupClickListeners() {
        // Обработчик клика по кнопке "Войти"
        binding.btnLogin.setOnClickListener {
            navigateToLogin()  // Переход на экран логина
        }

        // Обработчик клика по кнопке "Зарегистрироваться"
        binding.btnRegister.setOnClickListener {
            navigateToRegistration()  // Переход на экран регистрации
        }
    }

    // Метод для перехода на экран логина
    private fun navigateToLogin() {
        val intent = Intent(this, LoginActivity::class.java)  // Создаем интент для перехода на LoginActivity
        startActivity(intent)  // Запускаем активность
    }

    // Метод для перехода на экран регистрации
    private fun navigateToRegistration() {
        val intent = Intent(this, RegisterActivity::class.java)  // Создаем интент для перехода на RegisterActivity
        startActivity(intent)  // Запускаем активность
    }
}
