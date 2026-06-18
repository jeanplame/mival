package com.example.mival

import android.app.Application
import android.os.Build
import android.util.Log
import androidx.appcompat.app.AppCompatDelegate
import com.example.mival.utils.AppNotificationManager

class MivalApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        Log.d("MivalApp", "Application version: ${Build.VERSION.SDK_INT}, Target: ${Build.VERSION_CODES.TIRAMISU}")

        // Appliquer le thème sombre sauvegardé dans les préférences
        val prefs = getSharedPreferences("mival_settings", 0)
        val isDark = prefs.getBoolean("dark_theme", false)
        AppCompatDelegate.setDefaultNightMode(
            if (isDark) AppCompatDelegate.MODE_NIGHT_YES
            else AppCompatDelegate.MODE_NIGHT_NO
        )

        // Initialiser les canaux de notifications
        val notificationManager = AppNotificationManager(this)
        notificationManager.createNotificationChannels()
        Log.d("MivalApp", "Notification channels created")

        // Capture uncaught exceptions to log them
        val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            Log.e("MivalCrash", "=== UNCAUGHT EXCEPTION ===")
            Log.e("MivalCrash", "Thread: ${thread.name}")
            Log.e("MivalCrash", "API Level: ${Build.VERSION.SDK_INT}")
            Log.e("MivalCrash", "Exception: ${throwable.message}", throwable)

            // Print full cause chain
            var cause = throwable.cause
            var depth = 1
            while (cause != null) {
                Log.e("MivalCrash", "Cause $depth (${cause.javaClass.simpleName}): ${cause.message}", cause)
                cause = cause.cause
                depth++
            }

            // Vérifier les problèmes classiques de compatibilité
            if (throwable is ClassNotFoundException || throwable is NoClassDefFoundError) {
                Log.e("MivalCrash", "⚠️ ERREUR DE COMPATIBILITÉ DÉTECTÉE: Classe manquante ou non disponible sur cette version Android")
            }
            if (throwable is LinkageError) {
                Log.e("MivalCrash", "⚠️ ERREUR DE LIAISON: Problème de chargement de bibliothèque – vérifiez que Google Play Services est à jour")
            }

            // Forward to default handler
            defaultHandler?.uncaughtException(thread, throwable)
        }

        Log.d("MivalApp", "Application created successfully")
    }
}
