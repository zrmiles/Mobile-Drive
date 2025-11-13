package com.example.drivenext

import android.app.DatePickerDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.text.Editable
import android.text.TextWatcher
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.drivenext.databinding.ActivityRegisterStep3Binding
import com.example.drivenext.utils.NetworkUtils
import com.example.drivenext.utils.SessionManager
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class RegisterStep3Activity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterStep3Binding    // Binding для взаимодействия с элементами интерфейса
    private lateinit var sessionManager: SessionManager          // Менеджер сессий для управления данными пользователя
    private val calendar = Calendar.getInstance()                // Календарь для выбора даты

    private var isLicensePhotoUploaded = false                   // Флаг, указывающий, загружено ли фото водительского удостоверения
    private var isPassportPhotoUploaded = false                  // Флаг, указывающий, загружено ли фото паспорта
    private var currentPhotoUri: Uri? = null                     // URI текущей фотографии
    private var currentPhotoType: PhotoType = PhotoType.LICENSE  // Тип текущей фотографии (водительское удостоверение или паспорт)

    enum class PhotoType { LICENSE, PASSPORT }

    // Лаунчер для выбора изображения из галереи
    private val galleryLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            result.data?.data?.let { uri ->
                handleImageSelection(uri)  // Обрабатываем выбранное изображение
            } ?: run {
                Toast.makeText(this, "Не удалось выбрать изображение", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Лаунчер для камеры
    private val cameraLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            currentPhotoUri?.let { uri ->
                handleImageSelection(uri)  // Обрабатываем фото с камеры
            } ?: run {
                // Если URI не сохранен, пробуем получить данные из Intent
                result.data?.extras?.get("data")?.let {
                    // Создаем временный файл из полученного фото (thumbnail)
                    handleImageSelection(createTempFileFromBitmap(it as android.graphics.Bitmap))
                } ?: run {
                    Toast.makeText(this, "Фото не было сохранено", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // Лаунчер для разрешения на использование камеры
    private val cameraPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            openCamera()  // Если разрешение предоставлено, открываем камеру
        } else {
            Toast.makeText(this, "Разрешение на камеру отклонено", Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterStep3Binding.inflate(layoutInflater)  // Инициализация Binding
        setContentView(binding.root)  // Устанавливаем корневой макет

        sessionManager = SessionManager(this)  // Инициализация SessionManager
        setupViews()  // Настройка всех кнопок и обработчиков событий
        setupTextWatchers()  // Настройка наблюдателей для полей ввода
        validateForm()  // Начальная проверка формы
    }

    // Настройка всех кнопок и обработчиков
    private fun setupViews() {
        binding.backButton.setOnClickListener {
            onBackPressed()  // Обработчик для кнопки "Назад"
        }

        binding.nextButton.setOnClickListener {
            performFinalRegistration()  // Обработчик для кнопки "Далее"
        }

        binding.issueDateEditText.setOnClickListener {
            showDatePicker()  // Открытие календаря для выбора даты
        }

        // Обработчики для загрузки фотографий (водительского удостоверения и паспорта)
        binding.uploadLicenseText.setOnClickListener {
            currentPhotoType = PhotoType.LICENSE
            showImageSourceDialog()  // Открытие диалога для выбора источника фото
        }

        binding.uploadPassportText.setOnClickListener {
            currentPhotoType = PhotoType.PASSPORT
            showImageSourceDialog()  // Открытие диалога для выбора источника фото
        }
    }

    // Показ диалога для выбора источника изображения (камера или галерея)
    private fun showImageSourceDialog() {
        val options = arrayOf("Сделать фото", "Выбрать из галереи", "Отмена")

        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Выберите источник фото")
            .setItems(options) { dialog, which ->
                when (which) {
                    0 -> checkCameraPermission()  // Проверка разрешений для камеры
                    1 -> openGallery()  // Открытие галереи
                    2 -> dialog.dismiss()  // Отмена
                }
            }
            .show()
    }

    // Проверка разрешений для камеры
    private fun checkCameraPermission() {
        when {
            ContextCompat.checkSelfPermission(
                this,
                android.Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED -> {
                openCamera()  // Если разрешение на камеру уже предоставлено, открываем камеру
            }
            else -> {
                cameraPermissionLauncher.launch(android.Manifest.permission.CAMERA)  // Запрос разрешения на камеру
            }
        }
    }

    // Открытие камеры для съемки фото
    private fun openCamera() {
        try {
            val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)  // Интент для захвата фото с камеры

            // Создание временного файла для хранения фото
            val photoFile = createImageFile()
            val photoUri = FileProvider.getUriForFile(
                this,
                "${packageName}.fileprovider",
                photoFile
            )

            // Сохранение URI для дальнейшего использования
            currentPhotoUri = photoUri

            // Устанавливаем URI как параметр EXTRA_OUTPUT для сохранения фото
            intent.putExtra(MediaStore.EXTRA_OUTPUT, photoUri)
            intent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION)

            // Проверяем, есть ли приложения для обработки этого интента
            val cameraApps = packageManager.queryIntentActivities(intent, PackageManager.MATCH_DEFAULT_ONLY)
            if (cameraApps.isNotEmpty()) {
                cameraLauncher.launch(intent)  // Запускаем камеру
            } else {
                // Если нет приложений с EXTRA_OUTPUT, пробуем без него
                val simpleIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
                val simpleCameraApps = packageManager.queryIntentActivities(simpleIntent, PackageManager.MATCH_DEFAULT_ONLY)
                if (simpleCameraApps.isNotEmpty()) {
                    currentPhotoUri = null  // Сбрасываем URI, будем использовать thumbnail
                    cameraLauncher.launch(simpleIntent)
                } else {
                    Toast.makeText(this, "Камера не доступна. Используйте галерею.", Toast.LENGTH_LONG).show()
                    openGallery()  // Если камера недоступна, открываем галерею
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Ошибка при открытии камеры", Toast.LENGTH_LONG).show()
            openGallery()  // При ошибке открываем галерею
        }
    }

    // Открытие галереи для выбора изображения
    private fun openGallery() {
        try {
            val intent = Intent(Intent.ACTION_GET_CONTENT)  // Интент для получения контента из галереи
            intent.type = "image/*"
            intent.addCategory(Intent.CATEGORY_OPENABLE)

            galleryLauncher.launch(intent)  // Запускаем галерею
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Ошибка при открытии галереи", Toast.LENGTH_SHORT).show()
        }
    }

    // Создание временного файла для хранения изображения
    private fun createImageFile(): File {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val storageDir = getExternalFilesDir(null)
        return File.createTempFile(
            "JPEG_${timeStamp}_",
            ".jpg",
            storageDir
        )
    }

    // Создание временного файла из Bitmap (если фото было получено как thumbnail)
    private fun createTempFileFromBitmap(bitmap: android.graphics.Bitmap): Uri {
        val file = createImageFile()
        val outputStream = java.io.FileOutputStream(file)
        bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 90, outputStream)
        outputStream.close()
        return FileProvider.getUriForFile(
            this,
            "${packageName}.fileprovider",
            file
        )
    }

    // Обработка выбранного изображения (для лицензии или паспорта)
    private fun handleImageSelection(uri: Uri) {
        when (currentPhotoType) {
            PhotoType.LICENSE -> {
                isLicensePhotoUploaded = true
                binding.uploadLicenseText.text = "Фото загружено ✓"
                binding.uploadLicenseText.isEnabled = false
                binding.uploadLicenseText.setTextColor(ContextCompat.getColor(this, android.R.color.darker_gray))
                Toast.makeText(this, "Фото водительского удостоверения загружено", Toast.LENGTH_SHORT).show()
            }
            PhotoType.PASSPORT -> {
                isPassportPhotoUploaded = true
                binding.uploadPassportText.text = "Фото загружено ✓"
                binding.uploadPassportText.isEnabled = false
                binding.uploadPassportText.setTextColor(ContextCompat.getColor(this, android.R.color.darker_gray))
                Toast.makeText(this, "Фото паспорта загружено", Toast.LENGTH_SHORT).show()
            }
        }
        validateForm()  // Проверяем форму после загрузки фото
    }

    // Показ диалога для выбора даты
    private fun showDatePicker() {
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePickerDialog = DatePickerDialog(
            this,
            { _, selectedYear, selectedMonth, selectedDay ->
                calendar.set(selectedYear, selectedMonth, selectedDay)
                val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                val formattedDate = dateFormat.format(calendar.time)
                binding.issueDateEditText.setText(formattedDate)
                validateForm()  // После выбора даты проверяем форму
            },
            year, month, day
        )

        datePickerDialog.datePicker.maxDate = System.currentTimeMillis()  // Ограничиваем выбор только прошлыми датами
        datePickerDialog.show()  // Показываем диалог
    }

    // Настройка наблюдателей для полей ввода
    private fun setupTextWatchers() {
        val textWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                validateForm()  // Проверка формы при изменении текста
            }
        }

        binding.driverLicenseEditText.addTextChangedListener(textWatcher)
        binding.issueDateEditText.addTextChangedListener(textWatcher)
    }

    // Проверка формы на заполненность
    private fun validateForm() {
        val driverLicense = binding.driverLicenseEditText.text.toString().trim()
        val issueDate = binding.issueDateEditText.text.toString().trim()

        val isDriverLicenseValid = driverLicense.isNotEmpty() && driverLicense.length == 10
        val isIssueDateValid = issueDate.isNotEmpty() && isValidDate(issueDate)

        val isFormValid = isDriverLicenseValid && isIssueDateValid && isLicensePhotoUploaded && isPassportPhotoUploaded

        binding.nextButton.isEnabled = isFormValid

        // Меняем фон кнопки в зависимости от валидности формы
        if (isFormValid) {
            binding.nextButton.setBackgroundColor(ContextCompat.getColor(this, R.color.purple_700))
        } else {
            binding.nextButton.setBackgroundColor(ContextCompat.getColor(this, R.color.gray_700))
        }
    }

    // Проверка корректности даты
    private fun isValidDate(dateStr: String): Boolean {
        return try {
            val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            sdf.isLenient = false
            val date = sdf.parse(dateStr)
            date != null && date <= Date()  // Проверяем, что дата не в будущем
        } catch (e: Exception) {
            false
        }
    }

    // Выполнение финальной регистрации
    private fun performFinalRegistration() {
        if (!NetworkUtils.isInternetAvailable(this)) {
            showNoInternetScreen("RegisterStep3Activity")
            return
        }

        val driverLicense = binding.driverLicenseEditText.text.toString().trim()
        val issueDate = binding.issueDateEditText.text.toString().trim()

        if (driverLicense.isEmpty() || issueDate.isEmpty()) {
            Toast.makeText(this, "Пожалуйста, заполните все обязательные поля.", Toast.LENGTH_SHORT).show()
            return
        }

        if (driverLicense.length != 10) {
            Toast.makeText(this, "Номер водительского удостоверения должен содержать 10 символов.", Toast.LENGTH_SHORT).show()
            return
        }

        if (!isValidDate(issueDate)) {
            Toast.makeText(this, "Введите корректную дату выдачи.", Toast.LENGTH_SHORT).show()
            return
        }

        if (!isLicensePhotoUploaded || !isPassportPhotoUploaded) {
            Toast.makeText(this, "Пожалуйста, загрузите все необходимые фото.", Toast.LENGTH_SHORT).show()
            return
        }

        saveStep3Data(driverLicense, issueDate)  // Сохраняем данные третьего шага
        completeRegistration()  // Завершаем регистрацию
    }

    // Сохранение данных третьего шага
    private fun saveStep3Data(driverLicense: String, issueDate: String) {
        val prefs = getSharedPreferences("RegistrationTemp", MODE_PRIVATE)
        prefs.edit().apply {
            putString("driver_license", driverLicense)
            putString("license_issue_date", issueDate)
            apply()
        }
    }

    // Завершение регистрации и переход на экран успеха
    private fun completeRegistration() {
        val fakeToken = "complete_registration_token_${System.currentTimeMillis()}"
        sessionManager.saveAuthToken(fakeToken)

        val prefs = getSharedPreferences("RegistrationTemp", MODE_PRIVATE)
        prefs.edit().putBoolean("registration_complete", true).apply()

        navigateToSuccessScreen()  // Переход на экран успеха
    }

    // Переход на экран успешной регистрации
    private fun navigateToSuccessScreen() {
        try {
            val intent = Intent(this, RegistrationSuccessActivity::class.java)
            startActivity(intent)
            finish()  // Закрываем текущую активность
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // Переход на экран с ошибкой "Нет интернета"
    private fun showNoInternetScreen(callingActivity: String) {
        val intent = Intent(this, NoInternetActivity::class.java)
        intent.putExtra("calling_activity", callingActivity)
        startActivity(intent)
        finish()
    }
}
