package com.example.drivenext

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.drivenext.databinding.ActivityRegistrationSuccessBinding
import com.example.drivenext.ui.MainActivity
import com.example.drivenext.utils.SessionManager

class RegistrationSuccessActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegistrationSuccessBinding    // Binding для взаимодействия с элементами UI
    private lateinit var sessionManager: SessionManager                  // Менеджер сессий для работы с состоянием пользователя

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegistrationSuccessBinding.inflate(layoutInflater)  // Инициализация Binding
        setContentView(binding.root)  // Устанавливаем корневой макет

        println("DEBUG: RegistrationSuccessActivity started")

        sessionManager = SessionManager(this)  // Инициализация SessionManager
        setupViews()  // Настройка кнопок и их обработчиков
    }

    // Настройка кнопок и их обработчиков
    private fun setupViews() {
        // Обработчик клика по кнопке "Далее"
        binding.nextButton.setOnClickListener {
            println("DEBUG: Next button clicked in success screen")
            navigateToMain()  // Переход на главный экран
        }
    }

    // Переход на главный экран после успешной регистрации
    private fun navigateToMain() {
        println("DEBUG: Starting MainActivity from success screen")
        try {
            val intent = Intent(this, MainActivity::class.java)

            // Очищаем стек активностей, чтобы пользователь не мог вернуться назад на экран успешной регистрации
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()  // Закрываем текущую активность

            println("DEBUG: Successfully started MainActivity")
        } catch (e: Exception) {
            println("ERROR: Failed to start MainActivity: ${e.message}")
            e.printStackTrace()  // Логируем ошибку, если переход на главный экран не удался
        }
    }
}
