package com.example.mival.utils

import android.os.Build

/**
 * Helper pour vérifier la compatibilité avec les versions d'Android
 */
object AndroidCompatibilityHelper {

    // Version minimale requise pour Credential Manager
    const val MIN_API_FOR_CREDENTIALS = Build.VERSION_CODES.O  // Android 8.0, API 26

    fun isCredentialManagerSupported(): Boolean {
        return Build.VERSION.SDK_INT >= MIN_API_FOR_CREDENTIALS
    }

    fun getAndroidVersionName(): String {
        return when (Build.VERSION.SDK_INT) {
            Build.VERSION_CODES.N -> "Android 7.0 (API 24)"
            Build.VERSION_CODES.N_MR1 -> "Android 7.1 (API 25)"
            Build.VERSION_CODES.O -> "Android 8.0 (API 26)"
            Build.VERSION_CODES.O_MR1 -> "Android 8.1 (API 27)"
            Build.VERSION_CODES.P -> "Android 9.0 (API 28)"
            Build.VERSION_CODES.Q -> "Android 10 (API 29)"
            Build.VERSION_CODES.R -> "Android 11 (API 30)"
            Build.VERSION_CODES.S -> "Android 12 (API 31)"
            Build.VERSION_CODES.S_V2 -> "Android 12L (API 32)"
            Build.VERSION_CODES.TIRAMISU -> "Android 13 (API 33)"
            Build.VERSION_CODES.UPSIDE_DOWN_CAKE -> "Android 14 (API 34)"
            else -> "Android ${Build.VERSION.SDK_INT}"
        }
    }
}

