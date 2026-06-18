package com.example.mival.data.repository.firebase

import android.util.Log
import com.example.mival.config.SupabaseClient
import com.example.mival.data.model.Event
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.encodeToJsonElement
import kotlinx.serialization.json.jsonObject

object FirebaseEventRepository {

    private val clientOrNull get() = SupabaseClient.clientOrNull
    private val json = Json { encodeDefaults = true }
    private const val TAG = "FirebaseEventRepository"

    suspend fun getAllEvents(): List<Event> {
        val client = clientOrNull ?: return emptyList()
        return try {
            client.from("events").select {
                order("created_at", Order.DESCENDING)
            }.decodeList<Event>()
        } catch (e: Throwable) { 
            Log.e(TAG, "Erreur getAllEvents: ${e.message}")
            emptyList() 
        }
    }

    suspend fun getEventById(id: String): Event? {
        val client = clientOrNull ?: return null
        return try {
            client.from("events").select {
                filter { eq("id", id) }
                limit(1)
            }.decodeList<Event>().firstOrNull()
        } catch (e: Throwable) { 
            Log.e(TAG, "Erreur getEventById: ${e.message}")
            null 
        }
    }

    suspend fun addEvent(event: Event): String? {
        val client = clientOrNull ?: return null
        return try {
            val data = event.toInsertJson()
            val result = client.from("events").insert(data) {
                select()
            }.decodeSingle<Event>()
            result.id
        } catch (e: Throwable) { 
            Log.e(TAG, "Erreur addEvent: ${e.message}")
            null 
        }
    }

    suspend fun updateEvent(id: String, event: Event) {
        val client = clientOrNull ?: return
        try {
            client.from("events").update(event.toInsertJson()) {
                filter { eq("id", id) }
            }
        } catch (e: Throwable) { 
            Log.e(TAG, "Erreur updateEvent: ${e.message}")
        }
    }

    suspend fun deleteEvent(id: String) {
        val client = clientOrNull ?: return
        try {
            client.from("events").delete {
                filter { eq("id", id) }
            }
        } catch (e: Throwable) { 
            Log.e(TAG, "Erreur deleteEvent: ${e.message}")
        }
    }

    private fun Event.toInsertJson(): JsonObject {
        val element = json.encodeToJsonElement(this).jsonObject
        return JsonObject(element.filterKeys { it != "id" })
    }
}
