package com.example.mival.data.repository.firebase

import android.util.Log
import com.example.mival.config.SupabaseClient
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Repository pour la gestion des fichiers sur Supabase Storage.
 */
object FirebaseStorageRepository {

    private val clientOrNull get() = SupabaseClient.clientOrNull
    private const val TAG = "FirebaseStorageRepo"
    private const val BUCKET_NAME = "media"

    /**
     * Upload un fichier vers le bucket spécifié.
     * @param path Chemin de destination (ex: "memberships/photo_user123.jpg")
     * @param bytes Données du fichier
     */
    suspend fun uploadFile(path: String, bytes: ByteArray): String? {
        val client = clientOrNull ?: return null
        return withContext(Dispatchers.IO) {
            try {
                val bucket = client.storage.from(BUCKET_NAME)
                bucket.upload(path, bytes) {
                    upsert = true
                }
                // Retourner l'URL publique
                val url = bucket.publicUrl(path)
                Log.d(TAG, "File uploaded successfully: $url")
                url
            } catch (e: Throwable) {
                Log.e(TAG, "Error uploading file: ${e.message}", e)
                null
            }
        }
    }
}
