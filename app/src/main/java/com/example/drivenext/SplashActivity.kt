package com.example.drivenext

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import android.content.Intent
import android.os.Handler
import android.os.Looper
import com.example.drivenext.ui.MainActivity
import com.example.drivenext.utils.NetworkUtils
import com.example.drivenext.utils.SessionManager

class SplashActivity : AppCompatActivity() {

    companion object {
        const val FORCE_ONBOARDING = true  // Принудительный онбординг для тестирования
    }

    private lateinit var sessionManager: SessionManager  // Менеджер сессий для управления состоянием пользователя

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Применяем сохраненную тему перед установкой контента
        sessionManager = SessionManager(this)
        applyTheme()
        
        setContentView(R.layout.activity_splash)  // Устанавливаем макет для экрана Splash

        // Задержка 2 секунды для отображения Splash экрана, после чего выполняется проверка пользователя
        Handler(Looper.getMainLooper()).postDelayed({
            checkUserAndNavigate()  // Проверка данных пользователя и переход на следующий экран
        }, 2000)
    }

    // Метод для проверки данных пользователя и выбора нужного экрана
    private fun checkUserAndNavigate() {
        // Проверка наличия интернета
        if (!NetworkUtils.isInternetAvailable(this)) {
            showNoInternetScreen("SplashActivity")  // Если интернета нет, показываем экран без интернета
            return
        }

        // Логика для принудительного прохождения онбординга (для тестов)
        if (FORCE_ONBOARDING) {
            println("DEBUG: Force onboarding enabled - showing onboarding screen")
            navigateToOnboarding()  // Переход на экран онбординга
            return
        }

        // Проверка, завершил ли пользователь онбординг
        if (!sessionManager.isOnboardingCompleted()) {
            println("DEBUG: Onboarding not completed - showing onboarding screen")
            navigateToOnboarding()  // Если онбординг не завершен, показываем экран онбординга
            return
        }

        // Проверка, есть ли действительный токен
        if (sessionManager.isTokenValid()) {
            println("DEBUG: Token valid - navigating to Main")
            navigateToMain()  // Если токен действителен, переходим на главный экран
            return
        }

        // Если онбординг завершен, но нет действительного токена, показываем экран приветствия
        println("DEBUG: Onboarding completed but no valid token - navigating to Welcome")
        navigateToWelcome()  // Переход на экран приветствия
    }

    // Переход на экран приветствия
    private fun navigateToWelcome() {
        val intent = Intent(this, WelcomeActivity::class.java)
        startActivity(intent)
        finish()  // Закрываем текущую активность
    }

    // Переход на экран онбординга
    private fun navigateToOnboarding() {
        val intent = Intent(this, OnboardingActivity::class.java)
        startActivity(intent)
        finish()  // Закрываем текущую активность
    }

    // Переход на экран логина
    private fun navigateToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        startActivity(intent)
        finish()  // Закрываем текущую активность
    }

    // Переход на главный экран
    private fun navigateToMain() {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish()  // Закрываем текущую активность
    }

    // Переход на экран с ошибкой "Нет интернета"
    private fun showNoInternetScreen(callingActivity: String) {
        val intent = Intent(this, NoInternetActivity::class.java)
        intent.putExtra("calling_activity", callingActivity)  // Передаем информацию о том, какая активность вызвала ошибку
        startActivity(intent)
        finish()  // Закрываем текущую активность
    }

    // Применение сохраненной темы
    private fun applyTheme() {
        val themeMode = sessionManager.getThemeMode()
        when (themeMode) {
            "dark" -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            "light" -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            else -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        }
    }
}
