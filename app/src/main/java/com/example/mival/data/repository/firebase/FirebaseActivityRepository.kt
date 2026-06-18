package com.example.mival.data.repository.firebase

import android.util.Log
import com.example.mival.config.SupabaseClient
import com.example.mival.data.model.Activity
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.encodeToJsonElement
import kotlinx.serialization.json.jsonObject

/**
 * Repository des activités connecté à Supabase Postgrest.
 * Table "activities"
 */
object FirebaseActivityRepository {

    private val clientOrNull get() = SupabaseClient.clientOrNull
    private val json = Json { encodeDefaults = true }
    private const val TAG = "FirebaseActivityRepo"

    suspend fun getAllActivities(): List<Activity> {
        val client = clientOrNull ?: return emptyList()
        return try {
            client.from("activities").select {
                order("created_at", Order.DESCENDING)
            }.decodeList<Activity>()
        } catch (e: Throwable) {
            Log.e(TAG, "Erreur getAllActivities: ${e.message}")
            emptyList()
        }
    }

    suspend fun getActivityById(id: String): Activity? {
        val client = clientOrNull ?: return null
        return try {
            client.from("activities").select {
                filter { eq("id", id) }
                limit(1)
            }.decodeList<Activity>().firstOrNull()
        } catch (e: Throwable) {
            Log.e(TAG, "Erreur getActivityById: ${e.message}")
            null
        }
    }

    suspend fun addActivity(activity: Activity): String? {
        val client = clientOrNull ?: return null
        return try {
            val data = activity.toInsertJson()
            val result = client.from("activities").insert(data) {
                select()
            }.decodeSingle<Activity>()
            result.id
        } catch (e: Throwable) {
            Log.e(TAG, "Erreur addActivity: ${e.message}")
            null
        }
    }

    suspend fun updateActivity(id: String, activity: Activity) {
        val client = clientOrNull ?: return
        try {
            val data = activity.toInsertJson()
            client.from("activities").update(data) {
                filter { eq("id", id) }
            }
            Log.d(TAG, "Activité mise à jour: $id")
        } catch (e: Throwable) {
            Log.e(TAG, "Erreur updateActivity($id): ${e.message}")
            throw e
        }
    }

    suspend fun deleteActivity(id: String) {
        val client = clientOrNull ?: return
        try {
            client.from("activities").delete {
                filter { eq("id", id) }
            }
            Log.d(TAG, "Activité supprimée: $id")
        } catch (e: Throwable) {
            Log.e(TAG, "Erreur deleteActivity($id): ${e.message}")
            throw e
        }
    }

    private fun Activity.toInsertJson(): JsonObject {
        val element = json.encodeToJsonElement(this).jsonObject
        return JsonObject(element.filterKeys { it != "id" })
    }
}
