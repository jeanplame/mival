package com.example.mival.utils

import android.app.ActivityManager
import android.content.Context
import android.content.pm.ApplicationInfo
import android.os.Build
import android.util.Log

/**
 * Diagnostic pour identifier les problèmes de compatibilité et de services Google
 */
object CompatibilityDiagnostic {

    private const val TAG = "CompatibilityDiag"

    data class DiagnosticResult(
        val androidVersion: String,
        val apiLevel: Int,
        val isCredentialManagerSupported: Boolean,
        val isPlayServicesInstalled: Boolean,
        val isPlayServicesUpdated: Boolean,
        val availableMemory: Long,
        val hasNetworkPermission: Boolean,
        val issues: List<String>
    )

    fun runDiagnostics(context: Context): DiagnosticResult {
        val issues = mutableListOf<String>()
        val apiLevel = Build.VERSION.SDK_INT
        val androidVersion = AndroidCompatibilityHelper.getAndroidVersionName()

        Log.d(TAG, "Starting diagnostics on $androidVersion (API $apiLevel)")

        // Vérifier si Google Play Services est installé
        val playServicesInstalled = isPlayServicesInstalled(context)
        if (!playServicesInstalled) {
            issues.add("❌ Google Play Services non installé")
        } else {
            Log.d(TAG, "✓ Google Play Services installé")
        }

        // Vérifier si Play Services est à jour
        val playServicesUpdated = isPlayServicesUpdated(context)
        if (playServicesInstalled && !playServicesUpdated) {
            issues.add("⚠️ Google Play Services peut être obsolète – consultez le Play Store")
        } else if (playServicesInstalled) {
            Log.d(TAG, "✓ Google Play Services semble à jour")
        }

        // Vérifier le support de Credential Manager
        val credentialManagerSupported = AndroidCompatibilityHelper.isCredentialManagerSupported()
        if (!credentialManagerSupported) {
            issues.add("❌ Cette version d'Android (API $apiLevel) ne supporte pas Credential Manager – minimum requis: API 26 (Android 8.0)")
        } else {
            Log.d(TAG, "✓ Credential Manager supporté")
        }

        // Vérifier la mémoire disponible
        val runtime = Runtime.getRuntime()
        val memoryUsed = runtime.totalMemory() - runtime.freeMemory()
        val memoryAvailable = runtime.maxMemory() - memoryUsed
        if (memoryAvailable < 50_000_000) {  // 50MB
            issues.add("⚠️ Mémoire faible (${memoryAvailable / 1_000_000}MB disponible) – cela peut causer des problèmes")
        }
        Log.d(TAG, "Memory: Used=${memoryUsed / 1_000_000}MB, Available=${memoryAvailable / 1_000_000}MB")

        // Vérifier les permissions réseau
        val hasNetworkPerm = hasNetworkPermission(context)
        if (!hasNetworkPerm) {
            issues.add("❌ Permission réseau manquante")
        }

        if (issues.isNotEmpty()) {
            Log.w(TAG, "Issues found: ${issues.size}")
            issues.forEach { Log.w(TAG, it) }
        } else {
            Log.d(TAG, "✓ Aucun problème de compatibilité détecté")
        }

        return DiagnosticResult(
            androidVersion = androidVersion,
            apiLevel = apiLevel,
            isCredentialManagerSupported = credentialManagerSupported,
            isPlayServicesInstalled = playServicesInstalled,
            isPlayServicesUpdated = playServicesUpdated,
            availableMemory = memoryAvailable,
            hasNetworkPermission = hasNetworkPerm,
            issues = issues
        )
    }

    private fun isPlayServicesInstalled(context: Context): Boolean {
        return try {
            context.packageManager.getApplicationInfo("com.google.android.gms", 0)
            true
        } catch (e: Exception) {
            false
        }
    }

    private fun isPlayServicesUpdated(context: Context): Boolean {
        return try {
            val packageInfo = context.packageManager.getPackageInfo("com.google.android.gms", 0)
            val versionCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                packageInfo.longVersionCode
            } else {
                @Suppress("DEPRECATION")
                packageInfo.versionCode.toLong()
            }
            versionCode >= 200000000  // Heuristique simple
        } catch (e: Exception) {
            false
        }
    }

    private fun hasNetworkPermission(context: Context): Boolean {
        return try {
            val packageName = context.packageName
            val permissions = context.packageManager.getPackageInfo(
                packageName,
                android.content.pm.PackageManager.GET_PERMISSIONS
            ).requestedPermissions

            permissions?.any {
                it.contains("INTERNET", ignoreCase = true)
            } ?: false
        } catch (e: Exception) {
            false
        }
    }
}

