package com.example.drivenext.utils

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build

// Утилита для проверки наличия интернет-соединения
object NetworkUtils {

    // Функция для проверки доступности интернета
    fun isInternetAvailable(context: Context): Boolean {
        // Получаем сервис ConnectivityManager для работы с сетью
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

        // Проверка для версии Android M (API 23) и выше
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            // Получаем активную сеть
            val network = connectivityManager.activeNetwork ?: return false
            // Получаем способности сети (например, Wi-Fi, мобильный интернет и т.д.)
            val networkCapabilities = connectivityManager.getNetworkCapabilities(network) ?: return false

            // Проверяем, поддерживает ли сеть Wi-Fi, мобильный интернет или Ethernet
            networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                    networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
                    networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
        } else {
            // Для старых версий Android используем deprecated метод
            @Suppress("DEPRECATION")
            val networkInfo = connectivityManager.activeNetworkInfo
            @Suppress("DEPRECATION")
            networkInfo != null && networkInfo.isConnected  // Проверяем, подключена ли сеть
        }
    }
}