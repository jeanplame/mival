package com.example.mival.data.repository.firebase

import android.util.Log
import com.example.mival.config.SupabaseClient
import com.example.mival.data.model.ContactMessage
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/**
 * Repository pour les messages de contact — Supabase Postgrest.
 * Table "contact_messages"
 */
object FirebaseContactRepository {

    private val clientOrNull get() = SupabaseClient.clientOrNull
    private const val TAG = "FirebaseContactRepo"

    /**
     * Envoie un message de contact et le persiste dans Supabase.
     * @return l'ID du message créé, ou null en cas d'erreur.
     */
    suspend fun sendMessage(name: String, email: String, subject: String, message: String): String? {
        val client = clientOrNull ?: return null
        return try {
            val data = buildJsonObject {
                put("name", name)
                put("email", email)
                put("subject", subject)
                put("message", message)
                put("is_read", false)
                put("created_at", System.currentTimeMillis())
            }
            val result = client.from("contact_messages").insert(data) {
                select()
            }.decodeSingle<ContactMessage>()
            Log.d(TAG, "Message de contact envoyé: ${result.id}")
            result.id
        } catch (e: Throwable) {
            Log.e(TAG, "Erreur sendMessage: ${e.message}")
            null
        }
    }

    /**
     * Récupère tous les messages de contact (pour l'admin).
     */
    suspend fun getAllMessages(): List<ContactMessage> {
        val client = clientOrNull ?: return emptyList()
        return try {
            client.from("contact_messages").select {
                order("created_at", Order.DESCENDING)
            }.decodeList<ContactMessage>()
        } catch (e: Throwable) {
            Log.e(TAG, "Erreur getAllMessages: ${e.message}")
            emptyList()
        }
    }

    /**
     * Récupère les messages non lus.
     */
    suspend fun getUnreadMessages(): List<ContactMessage> {
        val client = clientOrNull ?: return emptyList()
        return try {
            client.from("contact_messages").select {
                filter { eq("is_read", false) }
                order("created_at", Order.DESCENDING)
            }.decodeList<ContactMessage>()
        } catch (e: Throwable) {
            Log.e(TAG, "Erreur getUnreadMessages: ${e.message}")
            emptyList()
        }
    }

    /**
     * Marque un message comme lu.
     */
    suspend fun markAsRead(messageId: String) {
        val client = clientOrNull ?: return
        try {
            client.from("contact_messages").update(buildJsonObject {
                put("is_read", true)
            }) {
                filter { eq("id", messageId) }
            }
            Log.d(TAG, "Message marqué comme lu: $messageId")
        } catch (e: Throwable) {
            Log.e(TAG, "Erreur markAsRead($messageId): ${e.message}")
        }
    }

    /**
     * Supprime un message de contact.
     */
    suspend fun deleteMessage(messageId: String) {
        val client = clientOrNull ?: return
        try {
            client.from("contact_messages").delete {
                filter { eq("id", messageId) }
            }
            Log.d(TAG, "Message supprimé: $messageId")
        } catch (e: Throwable) {
            Log.e(TAG, "Erreur deleteMessage($messageId): ${e.message}")
            throw e
        }
    }
}
