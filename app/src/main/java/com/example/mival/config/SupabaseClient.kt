package com.example.mival.config

import android.os.Build
import android.util.Log
import io.github.jan.supabase.SupabaseClient as SupabaseClientInstance
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.realtime.Realtime
import io.github.jan.supabase.storage.Storage
import io.ktor.client.engine.okhttp.OkHttp

/**
 * Client Supabase singleton pour toute l'application MIVAL/UNILI-RDC.
 */
object SupabaseClient {

    private const val TAG = "SupabaseClient"

    const val SUPABASE_URL = "https://obkefuupgsdjxsvkypms.supabase.co"
    const val SUPABASE_ANON_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6Im9ia2VmdXVwZ3Nkanhzdmt5cG1zIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NzYwODkwNDIsImV4cCI6MjA5MTY2NTA0Mn0.gFr90j0WuGJ8vZRl7dqvOJI8rpNuqkdZ26oCrsdwK-w"

    val isConfigured: Boolean
        get() = SUPABASE_ANON_KEY.length > 50 && SUPABASE_URL.contains("supabase.co")

    val clientOrNull: SupabaseClientInstance? by lazy {
        if (!isConfigured) {
            Log.e(TAG, "⚠️ Supabase NON configuré !")
            null
        } else {
            try {
                createSupabaseClient(
                    supabaseUrl = SUPABASE_URL,
                    supabaseKey = SUPABASE_ANON_KEY
                ) {
                    httpEngine = OkHttp.create()

                    install(Auth) {
                        scheme = "mival"
                        host = "login"
                    }
                    install(Postgrest)
                    install(Storage)
                    install(Realtime) // ✅ CRUCIAL pour les notifications push/temps réel
                }
            } catch (e: Throwable) {
                Log.e(TAG, "❌ Erreur création client Supabase: ${e.message}")
                null
            }
        }
    }

    val client: SupabaseClientInstance
        get() = clientOrNull ?: throw IllegalStateException("Supabase non disponible")
}
