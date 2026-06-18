package com.example.mival.data.repository.firebase

import android.util.Log
import com.example.mival.config.SupabaseClient
import com.example.mival.data.model.GalleryItem
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.encodeToJsonElement
import kotlinx.serialization.json.jsonObject

object FirebaseGalleryRepository {

    private val clientOrNull get() = SupabaseClient.clientOrNull
    private val json = Json { encodeDefaults = true }
    private const val TAG = "FirebaseGalleryRepo"

    suspend fun getAllGalleryItems(): List<GalleryItem> {
        val client = clientOrNull ?: return emptyList()
        return try {
            client.from("gallery").select {
                order("created_at", Order.DESCENDING)
            }.decodeList<GalleryItem>()
        } catch (e: Throwable) {
            Log.e(TAG, "Erreur getAllGalleryItems: ${e.message}")
            emptyList()
        }
    }

    suspend fun getItemsByType(type: String): List<GalleryItem> {
        val client = clientOrNull ?: return emptyList()
        return try {
            client.from("gallery").select {
                filter { eq("type", type) }
                order("created_at", Order.DESCENDING)
            }.decodeList<GalleryItem>()
        } catch (e: Throwable) {
            Log.e(TAG, "Erreur getItemsByType: ${e.message}")
            emptyList()
        }
    }

    suspend fun addGalleryItem(item: GalleryItem): String? {
        val client = clientOrNull ?: return null
        return try {
            val data = item.toInsertJson()
            val result = client.from("gallery").insert(data) {
                select()
            }.decodeSingle<GalleryItem>()
            result.id
        } catch (e: Throwable) {
            Log.e(TAG, "Erreur addGalleryItem: ${e.message}")
            null
        }
    }

    suspend fun updateGalleryItem(id: String, item: GalleryItem) {
        val client = clientOrNull ?: return
        try {
            client.from("gallery").update(item.toInsertJson()) {
                filter { eq("id", id) }
            }
            Log.d(TAG, "Galerie mise à jour: $id")
        } catch (e: Throwable) {
            Log.e(TAG, "Erreur updateGalleryItem($id): ${e.message}")
            throw e
        }
    }

    suspend fun deleteGalleryItem(id: String) {
        val client = clientOrNull ?: return
        try {
            client.from("gallery").delete {
                filter { eq("id", id) }
            }
            Log.d(TAG, "Galerie supprimée: $id")
        } catch (e: Throwable) {
            Log.e(TAG, "Erreur deleteGalleryItem($id): ${e.message}")
            throw e
        }
    }

    private fun GalleryItem.toInsertJson(): JsonObject {
        val element = json.encodeToJsonElement(this).jsonObject
        return JsonObject(element.filterKeys { it != "id" })
    }
}
