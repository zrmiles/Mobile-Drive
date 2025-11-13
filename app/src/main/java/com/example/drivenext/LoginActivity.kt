package com.example.drivenext

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.drivenext.databinding.ActivityLoginBinding
import com.example.drivenext.ui.MainActivity
import com.example.drivenext.utils.SessionManager
import java.util.regex.Pattern

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding // Binding для взаимодействия с элементами UI
    private lateinit var sessionManager: SessionManager // Менеджер сессий для сохранения токенов

    // Шаблон для валидации электронной почты с использованием регулярных выражений
    private val EMAIL_PATTERN = Pattern.compile(
        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$"
    )

    // Список зарегистрированных пользователей (для имитации)
    private val registeredUsers = mapOf(
        "user@example.com" to "password123",  // Пример пользователя
        "test@example.com" to "123456",       // Другой пример пользователя
        "admin@example.com" to "admin123"     // Администратор
    )

    // Метод для инициализации активности
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)  // Инициализация биндинга
        setContentView(binding.root)  // Устанавливаем корневой макет

        sessionManager = SessionManager(this) // Инициализация SessionManager
        setupViews()  // Настроим взаимодействие с элементами UI
        setupTextWatchers()  // Настроим наблюдатели для полей ввода
    }

    // Метод для настройки всех кнопок и обработчиков кликов
    private fun setupViews() {
        binding.loginButton.isEnabled = false  // Кнопка входа отключена по умолчанию

        // Обработчик клика по кнопке "Войти"
        binding.loginButton.setOnClickListener {
            performLoginWithValidation()  // Выполнить авторизацию с валидацией
        }

        // Обработчик клика по кнопке для входа через Google
        binding.googleLoginButton.setOnClickListener {
            performGoogleLogin()  // Выполнить авторизацию через Google
        }

        // Обработчик клика по кнопке "Регистрация"
        binding.registerButton.setOnClickListener {
            navigateToRegistration()  // Перейти к экрану регистрации
        }

        // Обработчик клика по кнопке "Забыли пароль?"
        binding.forgotPasswordText.setOnClickListener {
            showForgotPassword()  // Отобразить сообщение о восстановлении пароля
        }
    }

    // Настройка наблюдателей за текстом в полях ввода
    private fun setupTextWatchers() {
        // Создаем наблюдателя для изменения текста
        val textWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                validateForm()  // Проверка формы после изменения текста
            }
        }

        // Подключаем наблюдателя к полям ввода email и пароля
        binding.emailEditText.addTextChangedListener(textWatcher)
        binding.passwordEditText.addTextChangedListener(textWatcher)
    }

    // Метод для валидации формы (кнопка "Войти" будет активна только если оба поля заполнены)
    private fun validateForm() {
        val email = binding.emailEditText.text.toString().trim()
        val password = binding.passwordEditText.text.toString().trim()

        // Включаем кнопку только если оба поля не пустые
        val isFormValid = email.isNotEmpty() && password.isNotEmpty()
        binding.loginButton.isEnabled = isFormValid
    }

    // Метод для авторизации с валидацией полей
    private fun performLoginWithValidation() {
        val email = binding.emailEditText.text.toString().trim()
        val password = binding.passwordEditText.text.toString().trim()

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show()
            return
        }

        // Проверка валидности email с использованием регулярного выражения
        if (!isValidEmail(email)) {
            Toast.makeText(this, "Введите корректный адрес электронной почты", Toast.LENGTH_SHORT).show()
            return
        }

        // Проверка минимальной длины пароля
        if (password.length < 6) {
            Toast.makeText(this, "Пароль должен содержать минимум 6 символов", Toast.LENGTH_LONG).show()
            return
        }

        performLogin(email, password)  // Выполняем логин с переданными email и паролем
    }

    // Метод для проверки валидности email с помощью регулярного выражения
    private fun isValidEmail(email: String): Boolean {
        return EMAIL_PATTERN.matcher(email).matches()
    }

    // Логика выполнения авторизации
    private fun performLogin(email: String, password: String) {
        when {
            !registeredUsers.containsKey(email) -> {
                Toast.makeText(this, "Почта не найдена. Проверьте email или зарегистрируйтесь", Toast.LENGTH_LONG).show()
            }
            registeredUsers[email] != password -> {
                Toast.makeText(this, "Неверный пароль. Попробуйте еще раз", Toast.LENGTH_LONG).show()
            }
            else -> {
                // Сохранение токена в сессии и переход на главный экран
                sessionManager.saveAuthToken("user_token_${System.currentTimeMillis()}")
                navigateToMain()  // Переход на главный экран
            }
        }
    }

    // Логика для входа через Google (имитация)
    private fun performGoogleLogin() {
        sessionManager.saveAuthToken("google_token_${System.currentTimeMillis()}")
        navigateToMain()  // Переход на главный экран
    }

    // Функция для восстановления пароля (в разработке)
    private fun showForgotPassword() {
        Toast.makeText(this, "Функция восстановления пароля в разработке", Toast.LENGTH_SHORT).show()
    }

    // Переход на экран регистрации
    private fun navigateToRegistration() {
        val intent = Intent(this, RegisterActivity::class.java)
        startActivity(intent)
    }

    // Переход на главный экран
    private fun navigateToMain() {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish()  // Закрытие текущей активности
    }
}
