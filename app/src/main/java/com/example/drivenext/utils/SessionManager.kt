package com.example.drivenext.utils

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

class SessionManager(context: Context) {

    private var prefs: SharedPreferences = context.getSharedPreferences("DRIVE_NEXT_APP", Context.MODE_PRIVATE)

    // Константы для хранения ключей
    companion object {
        const val ACCESS_TOKEN = "access_token"  // Токен для доступа
        const val IS_FIRST_LAUNCH = "is_first_launch"  // Флаг для первого запуска
        const val ONBOARDING_COMPLETED = "onboarding_completed"  // Завершение онбординга
        const val USER_NAME = "user_name"  // Имя пользователя
        const val USER_EMAIL = "user_email"  // Email пользователя
        const val USER_JOIN_DATE = "user_join_date"  // Дата регистрации пользователя
        const val USER_GENDER = "user_gender"  // Пол пользователя
        const val USER_GOOGLE_EMAIL = "user_google_email"  // Email пользователя через Google
        const val THEME_MODE = "theme_mode"  // Режим темы (светлая/темная)
        const val NOTIFICATIONS_ENABLED = "notifications_enabled"  // Включены ли уведомления
        const val CAR_CONNECTED = "car_connected"  // Статус подключения автомобиля
    }

    // Сохраняем токен
    fun saveAuthToken(token: String) {
        prefs.edit {
            putString(ACCESS_TOKEN, token)
        }
    }

    // Получаем токен
    fun fetchAuthToken(): String? {
        return prefs.getString(ACCESS_TOKEN, null)
    }

    // Возвращаем токен (если нет — пустую строку)
    fun getToken(): String {
        return prefs.getString(ACCESS_TOKEN, "") ?: ""
    }

    // Проверка первого запуска приложения
    fun isFirstLaunch(): Boolean {
        return prefs.getBoolean(IS_FIRST_LAUNCH, true)
    }

    // Устанавливаем, что приложение уже запускалось
    fun setAppLaunched() {
        prefs.edit {
            putBoolean(IS_FIRST_LAUNCH, false)
        }
    }

    // Логика выхода из приложения
    fun logout() {
        completeLogout()
    }

    // Проверка валидности токена
    fun isTokenValid(): Boolean {
        val token = fetchAuthToken()
        return !token.isNullOrEmpty()
    }

    // Устанавливаем, что онбординг завершен
    fun setOnboardingCompleted(isCompleted: Boolean) {
        prefs.edit {
            putBoolean(ONBOARDING_COMPLETED, isCompleted)
        }
    }

    // Проверяем, завершен ли онбординг
    fun isOnboardingCompleted(): Boolean {
        return prefs.getBoolean(ONBOARDING_COMPLETED, false)
    }

    // Сохраняем данные пользователя (имя и email)
    fun saveUserData(name: String, email: String) {
        prefs.edit {
            putString(USER_NAME, name)
            putString(USER_EMAIL, email)
        }
    }

    // Получаем имя пользователя
    fun getUserName(): String {
        return prefs.getString(USER_NAME, "Юрий Лазарев") ?: "Юрий Лазарев"
    }

    // Получаем email пользователя
    fun getUserEmail(): String {
        return prefs.getString(USER_EMAIL, "lazarev@edu_mtuci.ru") ?: "lazarev@edu_mtuci.ru"
    }

    // Сохраняем настройки темы
    fun saveThemeMode(theme: String) {
        prefs.edit {
            putString(THEME_MODE, theme)
        }
    }

    // Получаем текущий режим темы (светлая или темная)
    fun getThemeMode(): String {
        return prefs.getString(THEME_MODE, "light") ?: "light"
    }

    // Сохраняем статус включения уведомлений
    fun saveNotificationsEnabled(enabled: Boolean) {
        prefs.edit {
            putBoolean(NOTIFICATIONS_ENABLED, enabled)
        }
    }

    // Получаем статус уведомлений
    fun getNotificationsEnabled(): Boolean {
        return prefs.getBoolean(NOTIFICATIONS_ENABLED, true)
    }

    // Сохраняем информацию о подключении автомобиля
    fun saveCarConnected(connected: Boolean) {
        prefs.edit {
            putBoolean(CAR_CONNECTED, connected)
        }
    }

    // Получаем статус подключения автомобиля
    fun isCarConnected(): Boolean {
        return prefs.getBoolean(CAR_CONNECTED, false)
    }

    // Сохраняем полную информацию о пользователе (имя, email, дата присоединения, пол, google email)
    fun saveUserProfileData(name: String, email: String, joinDate: String, gender: String, googleEmail: String? = null) {
        prefs.edit {
            putString(USER_NAME, name)
            putString(USER_EMAIL, email)
            putString(USER_JOIN_DATE, joinDate)
            putString(USER_GENDER, gender)
            putString(USER_GOOGLE_EMAIL, googleEmail ?: "")
        }
    }

    // Получаем дату присоединения пользователя
    fun getUserJoinDate(): String {
        return prefs.getString(USER_JOIN_DATE, "Присоединился в сентябре 2025") ?: "Присоединился в сентябре 2025"
    }

    // Получаем пол пользователя
    fun getUserGender(): String {
        return prefs.getString(USER_GENDER, "Мужской") ?: "Мужской"
    }

    // Получаем Google email пользователя
    fun getUserGoogleEmail(): String {
        return prefs.getString(USER_GOOGLE_EMAIL, "lazarev@gmail.com") ?: "lazarev@gmail.com"
    }

    // Полный выход из системы (удаляем все данные пользователя, но сохраняем настройки)
    fun completeLogout() {
        prefs.edit {
            remove(ACCESS_TOKEN)  // Удаляем токен
            remove(USER_NAME)  // Удаляем имя
            remove(USER_EMAIL)  // Удаляем email
            remove(USER_JOIN_DATE)  // Удаляем дату присоединения
            remove(USER_GENDER)  // Удаляем пол
            remove(USER_GOOGLE_EMAIL)  // Удаляем Google email
        }
    }
}