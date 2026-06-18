package com.example.mival.data.repository.firebase

import android.util.Log
import com.example.mival.config.SupabaseClient
import com.example.mival.data.model.School
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

object FirebaseSchoolRepository {

    private val clientOrNull get() = SupabaseClient.clientOrNull
    private const val TAG = "FirebaseSchoolRepository"

    suspend fun getAllSchools(): List<School> {
        val client = clientOrNull ?: return emptyList()
        return try {
            client.from("schools").select {
                order("name", Order.ASCENDING)
            }.decodeList<School>()
        } catch (e: Throwable) {
            Log.e(TAG, "Erreur getAllSchools: ${e.message}")
            emptyList()
        }
    }

    suspend fun getSchoolById(id: String): School? {
        val client = clientOrNull ?: return null
        return try {
            client.from("schools").select {
                filter { eq("id", id) }
                limit(1)
            }.decodeList<School>().firstOrNull()
        } catch (e: Throwable) {
            Log.e(TAG, "Erreur getSchoolById: ${e.message}")
            null
        }
    }

    suspend fun addSchool(school: School, createdBy: String): String? {
        val client = clientOrNull ?: return null
        return try {
            val data = buildJsonObject {
                put("name", school.name)
                put("description", school.description)
                put("created_by", createdBy)
                put("created_at", System.currentTimeMillis())
                put("updated_at", System.currentTimeMillis())
            }
            val result = client.from("schools").insert(data) {
                select()
            }.decodeSingle<School>()
            result.id
        } catch (e: Throwable) {
            Log.e(TAG, "Erreur addSchool: ${e.message}")
            null
        }
    }

    suspend fun updateSchool(id: String, name: String, description: String): Boolean {
        val client = clientOrNull ?: return false
        return try {
            val data = buildJsonObject {
                put("name", name)
                put("description", description)
                put("updated_at", System.currentTimeMillis())
            }
            client.from("schools").update(data) {
                filter { eq("id", id) }
            }
            true
        } catch (e: Throwable) {
            Log.e(TAG, "Erreur updateSchool: ${e.message}")
            false
        }
    }

    suspend fun deleteSchool(id: String): Boolean {
        val client = clientOrNull ?: return false
        return try {
            client.from("schools").delete {
                filter { eq("id", id) }
            }
            true
        } catch (e: Throwable) {
            Log.e(TAG, "Erreur deleteSchool: ${e.message}")
            false
        }
    }
}

