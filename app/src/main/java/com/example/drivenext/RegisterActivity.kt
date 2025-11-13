package com.example.drivenext

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.drivenext.databinding.ActivityRegisterBinding
import com.example.drivenext.utils.NetworkUtils
import com.example.drivenext.utils.SessionManager
import java.util.regex.Pattern

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private lateinit var sessionManager: SessionManager

    // Регулярное выражение для валидации email
    private val EMAIL_PATTERN = Pattern.compile(
        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)

        // Инициализация интерфейса и установление обработчиков событий
        initializeUI()
    }

    // Функция для настройки кнопок и других элементов интерфейса
    private fun initializeUI() {
        // Обработчик кнопки "Назад"
        binding.backButton.setOnClickListener {
            onBackPressed()  // Возвращаемся к предыдущему экрану
        }

        // Обработчик кнопки "Далее" для регистрации
        binding.nextButton.setOnClickListener {
            handleRegistration()  // Начинаем процесс регистрации
        }

        // Устанавливаем текстовые слушатели для отслеживания изменений в полях ввода
        addTextWatchers()
    }

    // Устанавливаем слушателей для ввода в поля
    private fun addTextWatchers() {
        val textWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                validateForm()  // Проверяем форму при каждом изменении текста
            }
        }

        // Добавляем текстовые слушатели для полей ввода
        binding.emailEditText.addTextChangedListener(textWatcher)
        binding.passwordEditText.addTextChangedListener(textWatcher)
        binding.confirmPasswordEditText.addTextChangedListener(textWatcher)

        // Устанавливаем слушатель для флажка согласия с условиями
        binding.termsCheckbox.setOnCheckedChangeListener { _, _ ->
            validateForm()  // Проверяем форму, когда флажок изменяет своё состояние
        }
    }

    // Функция для проверки корректности введённых данных
    private fun validateForm() {
        val email = binding.emailEditText.text.toString().trim()
        val password = binding.passwordEditText.text.toString().trim()
        val confirmPassword = binding.confirmPasswordEditText.text.toString().trim()
        val isTermsAccepted = binding.termsCheckbox.isChecked

        val isEmailValid = validateEmail(email)
        val isPasswordValid = password.length >= 6
        val isConfirmPasswordValid = password == confirmPassword && confirmPassword.isNotEmpty()

        // Проверяем, является ли вся форма действительной
        val isFormValid = isEmailValid && isPasswordValid && isConfirmPasswordValid && isTermsAccepted

        // Включаем/выключаем кнопку "Далее" в зависимости от валидации формы
        binding.nextButton.isEnabled = isFormValid

        // Меняем цвет кнопки в зависимости от состояния формы
        val buttonColor = if (isFormValid) R.color.purple_700 else R.color.gray_700
        binding.nextButton.setBackgroundColor(ContextCompat.getColor(this, buttonColor))
    }

    // Обработчик регистрации
    private fun handleRegistration() {
        val email = binding.emailEditText.text.toString().trim()
        val password = binding.passwordEditText.text.toString().trim()
        val confirmPassword = binding.confirmPasswordEditText.text.toString().trim()
        val isTermsAccepted = binding.termsCheckbox.isChecked

        // Проверка наличия интернета
        if (!NetworkUtils.isInternetAvailable(this)) {
            navigateToNoInternetScreen("RegisterActivity")
            return
        }

        // Валидация данных
        if (!validateEmail(email)) {
            showToast("Введите корректный адрес электронной почты.")
            return
        }

        if (password.length < 6) {
            showToast("Пароль должен содержать минимум 6 символов.")
            return
        }

        if (password != confirmPassword) {
            showToast("Пароли не совпадают.")
            return
        }

        if (!isTermsAccepted) {
            showToast("Необходимо согласиться с условиями обслуживания.")
            return
        }

        // Сохранение данных на шаге 1
        saveStep1Data(email, password)

        // Переход ко второму шагу регистрации
        proceedToStep2()
    }

    // Валидация email адреса
    private fun validateEmail(email: String): Boolean {
        return email.isNotEmpty() && EMAIL_PATTERN.matcher(email).matches()
    }

    // Сохранение данных о пользователе на первом шаге регистрации
    private fun saveStep1Data(email: String, password: String) {
        val prefs = getSharedPreferences("RegistrationTemp", MODE_PRIVATE)
        prefs.edit().apply {
            putString("email", email)
            putString("password", password)
            apply()
        }
    }

    // Переход ко второму шагу регистрации
    private fun proceedToStep2() {
        try {
            val intent = Intent(this, RegisterStep2Activity::class.java)
            startActivity(intent)
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        } catch (e: Exception) {
            e.printStackTrace()  // Логируем ошибку, если переход не удался
        }
    }

    // Показать экран без интернета
    private fun navigateToNoInternetScreen(callingActivity: String) {
        val intent = Intent(this, NoInternetActivity::class.java)
        intent.putExtra("calling_activity", callingActivity)
        startActivity(intent)
        finish()
    }

    // Вспомогательная функция для отображения сообщений с помощью Toast
    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }
}
