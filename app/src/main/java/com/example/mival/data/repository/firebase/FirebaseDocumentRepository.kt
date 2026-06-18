package com.example.mival.data.repository.firebase

import android.util.Log
import com.example.mival.config.SupabaseClient
import com.example.mival.data.model.Document
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.encodeToJsonElement
import kotlinx.serialization.json.jsonObject

object FirebaseDocumentRepository {

    private val clientOrNull get() = SupabaseClient.clientOrNull
    private val json = Json { encodeDefaults = true }
    private const val TAG = "FirebaseDocumentRepo"

    suspend fun getAllDocuments(): List<Document> {
        val client = clientOrNull ?: return emptyList()
        return try {
            client.from("documents").select {
                order("created_at", Order.DESCENDING)
            }.decodeList<Document>()
        } catch (e: Throwable) { 
            Log.e(TAG, "Erreur getAllDocuments: ${e.message}")
            emptyList() 
        }
    }

    suspend fun getDocumentById(id: String): Document? {
        val client = clientOrNull ?: return null
        return try {
            client.from("documents").select {
                filter { eq("id", id) }
                limit(1)
            }.decodeList<Document>().firstOrNull()
        } catch (e: Throwable) { 
            Log.e(TAG, "Erreur getDocumentById: ${e.message}")
            null 
        }
    }

    suspend fun addDocument(document: Document): String? {
        val client = clientOrNull ?: return null
        return try {
            val data = document.toInsertJson()
            val result = client.from("documents").insert(data) {
                select()
            }.decodeSingle<Document>()
            result.id
        } catch (e: Throwable) { 
            Log.e(TAG, "Erreur addDocument: ${e.message}")
            null 
        }
    }

    suspend fun updateDocument(id: String, document: Document) {
        val client = clientOrNull ?: return
        try {
            client.from("documents").update(document.toInsertJson()) {
                filter { eq("id", id) }
            }
            Log.d(TAG, "Document mis à jour: $id")
        } catch (e: Throwable) {
            Log.e(TAG, "Erreur updateDocument($id): ${e.message}")
            throw e
        }
    }

    suspend fun deleteDocument(id: String) {
        val client = clientOrNull ?: return
        try {
            client.from("documents").delete {
                filter { eq("id", id) }
            }
            Log.d(TAG, "Document supprimé: $id")
        } catch (e: Throwable) {
            Log.e(TAG, "Erreur deleteDocument($id): ${e.message}")
            throw e
        }
    }

    private fun Document.toInsertJson(): JsonObject {
        val element = json.encodeToJsonElement(this).jsonObject
        return JsonObject(element.filterKeys { it != "id" })
    }
}
