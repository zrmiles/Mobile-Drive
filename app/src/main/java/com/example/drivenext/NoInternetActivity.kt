package com.example.drivenext

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.example.drivenext.ui.MainActivity
import com.example.drivenext.utils.NetworkUtils

// Активность, которая отображается, если нет интернета
class NoInternetActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_no_internet)  // Устанавливаем макет для экрана отсутствия интернета

        val retryButton = findViewById<Button>(R.id.retry_button)  // Находим кнопку "Повторить попытку"

        // Устанавливаем обработчик клика на кнопку
        retryButton.setOnClickListener {
            checkInternetAndProceed()  // При клике выполняем проверку интернета
        }

        // Проверка интернета при запуске активности
        checkInternetAndProceed()
    }

    // Функция для проверки интернета и перехода на следующий экран
    private fun checkInternetAndProceed() {
        if (isInternetAvailable()) {
            proceedToNextScreen()  // Если интернет доступен, переходим на следующий экран
        }
    }

    // Проверка доступности интернета через NetworkUtils
    private fun isInternetAvailable(): Boolean {
        return NetworkUtils.isInternetAvailable(this)  // Используем утилиту NetworkUtils для проверки
    }

    // Переход на следующий экран в зависимости от того, откуда был вызван экран
    private fun proceedToNextScreen() {
        // Получаем информацию о том, какая активность вызвала экран отсутствия интернета
        val callingActivity = intent.getStringExtra("calling_activity")

        // В зависимости от того, откуда пришли, выполняем переход
        when (callingActivity) {
            "SplashActivity" -> {
                // Если экран был вызван из SplashActivity, возвращаемся на него для повторной проверки токена
                val intent = Intent(this, SplashActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP  // Очищаем предыдущие активности
                startActivity(intent)
            }
            "LoginActivity" -> {
                // Если экран был вызван из LoginActivity, возвращаемся на него
                val intent = Intent(this, LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                startActivity(intent)
            }
            else -> {
                // В других случаях, например, если вызов был с главного экрана, переходим на главный экран
                val intent = Intent(this, MainActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK  // Очищаем стек и создаем новый
                startActivity(intent)
            }
        }

        finish()  // Закрываем текущую активность
    }
}
