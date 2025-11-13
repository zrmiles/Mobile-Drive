package com.example.drivenext

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.drivenext.databinding.ActivityRegisterStep2Binding
import com.example.drivenext.utils.NetworkUtils
import com.example.drivenext.utils.SessionManager
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class RegisterStep2Activity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterStep2Binding    // Binding для привязки элементов интерфейса
    private lateinit var sessionManager: SessionManager          // Менеджер сессий для работы с данными пользователя
    private val calendar = Calendar.getInstance()                // Календарь для выбора даты

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterStep2Binding.inflate(layoutInflater)  // Инициализация Binding
        setContentView(binding.root)  // Устанавливаем корневой макет

        println("DEBUG: RegisterStep2Activity started")

        sessionManager = SessionManager(this)  // Инициализация SessionManager
        setupViews()  // Настройка всех элементов UI
        setupTextWatchers()  // Настройка наблюдателей для полей ввода
        validateForm()  // Начальная проверка формы
    }

    // Настройка кнопок и обработчиков действий
    private fun setupViews() {
        // Обработчик кнопки "Назад"
        binding.backButton.setOnClickListener {
            onBackPressed()
        }

        // Обработчик кнопки "Далее"
        binding.nextButton.setOnClickListener {
            println("DEBUG: Next button clicked in step 2")
            proceedToStep3()  // Переход к следующему шагу регистрации
        }

        // Обработчик кнопки выбора даты
        binding.calendarButton.setOnClickListener {
            showDatePicker()  // Открываем календарь для выбора даты
        }

        // Обработчик клика по полю даты
        binding.birthDateEditText.setOnClickListener {
            showDatePicker()  // Открываем календарь при клике на поле
        }
    }

    // Открытие диалога для выбора даты
    private fun showDatePicker() {
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePickerDialog = DatePickerDialog(
            this,
            { _, selectedYear, selectedMonth, selectedDay ->
                calendar.set(selectedYear, selectedMonth, selectedDay)
                val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) // Форматируем выбранную дату
                val formattedDate = dateFormat.format(calendar.time)
                binding.birthDateEditText.setText(formattedDate)  // Устанавливаем выбранную дату в поле
                validateForm()  // После выбора даты проверяем форму
            },
            year, month, day
        )

        datePickerDialog.datePicker.maxDate = System.currentTimeMillis()  // Ограничиваем выбор только прошлыми датами
        datePickerDialog.show()  // Показываем диалог
    }

    // Настройка наблюдателей для полей ввода (после изменения текста выполняем проверку формы)
    private fun setupTextWatchers() {
        val textWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                validateForm()  // Каждый раз после изменения текста проверяем форму
            }
        }

        // Подключаем наблюдатель ко всем полям ввода
        binding.lastNameEditText.addTextChangedListener(textWatcher)
        binding.firstNameEditText.addTextChangedListener(textWatcher)
        binding.birthDateEditText.addTextChangedListener(textWatcher)

        binding.genderRadioGroup.setOnCheckedChangeListener { _, _ ->
            validateForm()  // Проверка формы при изменении выбора пола
        }
    }

    // Проверка формы, чтобы кнопка "Далее" была активна только если все поля заполнены
    private fun validateForm() {
        val lastName = binding.lastNameEditText.text.toString().trim()
        val firstName = binding.firstNameEditText.text.toString().trim()
        val birthDate = binding.birthDateEditText.text.toString().trim()
        val isGenderSelected = binding.genderRadioGroup.checkedRadioButtonId != -1  // Проверка, выбран ли пол

        // Проверка каждого поля
        val isLastNameValid = lastName.isNotEmpty()
        val isFirstNameValid = firstName.isNotEmpty()
        val isBirthDateValid = birthDate.isNotEmpty()

        // Форма валидна, если все поля заполнены и пол выбран
        val isFormValid = isLastNameValid && isFirstNameValid && isBirthDateValid && isGenderSelected

        println("DEBUG: Step2 validation - LastName: $isLastNameValid, FirstName: $isFirstNameValid, BirthDate: $isBirthDateValid, Gender: $isGenderSelected -> FormValid: $isFormValid")

        binding.nextButton.isEnabled = isFormValid  // Активируем кнопку, если форма валидна

        // Визуальная обратная связь: меняем цвет кнопки "Далее"
        if (isFormValid) {
            binding.nextButton.setBackgroundColor(ContextCompat.getColor(this, R.color.purple_700))
        } else {
            binding.nextButton.setBackgroundColor(ContextCompat.getColor(this, R.color.gray_700))
        }
    }

    // Переход к следующему шагу (шаг 3)
    private fun proceedToStep3() {
        println("DEBUG: proceedToStep3() called")

        // Проверка наличия интернет-соединения
        if (!NetworkUtils.isInternetAvailable(this)) {
            println("DEBUG: No internet connection")
            showNoInternetScreen("RegisterStep2Activity")  // Если интернета нет, показываем экран с ошибкой
            return
        }

        val lastName = binding.lastNameEditText.text.toString().trim()
        val firstName = binding.firstNameEditText.text.toString().trim()
        val middleName = binding.middleNameEditText.text.toString().trim()
        val birthDate = binding.birthDateEditText.text.toString().trim()
        val gender = when (binding.genderRadioGroup.checkedRadioButtonId) {
            R.id.maleRadioButton -> "Мужской"
            R.id.femaleRadioButton -> "Женский"
            else -> ""
        }

        // Проверка наличия обязательных данных
        if (lastName.isEmpty() || firstName.isEmpty() || birthDate.isEmpty() || gender.isEmpty()) {
            return
        }

        println("DEBUG: All validations passed, saving data and navigating to step 3")

        // Сохраняем данные второго шага
        saveStep2Data(lastName, firstName, middleName, birthDate, gender)

        // Переходим к шагу 3
        navigateToStep3()
    }

    // Сохранение данных второго шага регистрации
    private fun saveStep2Data(lastName: String, firstName: String, middleName: String, birthDate: String, gender: String) {
        println("DEBUG: Saving step 2 data")
        val prefs = getSharedPreferences("RegistrationTemp", MODE_PRIVATE)
        prefs.edit().apply {
            putString("last_name", lastName)
            putString("first_name", firstName)
            putString("middle_name", middleName)
            putString("birth_date", birthDate)
            putString("gender", gender)
            apply()
        }
        println("DEBUG: Step 2 data saved to SharedPreferences")
    }

    // Переход на экран шага 3 регистрации
    private fun navigateToStep3() {
        println("DEBUG: Starting RegisterStep3Activity")
        try {
            val intent = Intent(this, RegisterStep3Activity::class.java)
            startActivity(intent)
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)  // Анимация перехода
            println("DEBUG: Successfully started RegisterStep3Activity")
        } catch (e: Exception) {
            println("ERROR: Failed to start RegisterStep3Activity: ${e.message}")
            e.printStackTrace()
        }
    }

    // Переход на экран с ошибкой "Нет интернета"
    private fun showNoInternetScreen(callingActivity: String) {
        val intent = Intent(this, NoInternetActivity::class.java)
        intent.putExtra("calling_activity", callingActivity)  // Передаем информацию о том, какая активность вызвала ошибку
        startActivity(intent)
        finish()  // Закрываем текущую активность
    }
}
