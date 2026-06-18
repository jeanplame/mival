package com.example.mival.data.repository.firebase

import android.util.Log
import com.example.mival.config.SupabaseClient
import com.example.mival.data.model.MembershipAdherenceStatus
import com.example.mival.data.model.User
import com.example.mival.data.model.UserRole
import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/**
 * Repository utilisateur connecté à Supabase Postgrest.
 */
object FirebaseUserRepository {

    private val clientOrNull get() = SupabaseClient.clientOrNull
    private const val TAG = "FirebaseUserRepository"

    suspend fun getUserByUid(uid: String): User? {
        val client = clientOrNull ?: return null
        return try {
            client.from("users").select {
                filter { eq("id", uid) }
                limit(1)
            }.decodeList<User>().firstOrNull()
        } catch (e: Throwable) {
            Log.e(TAG, "Erreur getUserByUid: ${e.message}")
            null
        }
    }

    /**
     * Récupère tous les utilisateurs enregistrés
     */
    suspend fun getAllUsers(): List<User> {
        val client = clientOrNull ?: return emptyList()
        return try {
            client.from("users").select().decodeList<User>()
        } catch (e: Throwable) {
            Log.e(TAG, "Erreur getAllUsers: ${e.message}")
            emptyList()
        }
    }

    /**
     * Récupère les utilisateurs par rôle (MEMBER, ADMIN, VISITOR)
     */
    suspend fun getUsersByRole(role: UserRole): List<User> {
        val client = clientOrNull ?: return emptyList()
        return try {
            client.from("users").select {
                filter { eq("role", role.name) }
            }.decodeList<User>()
        } catch (e: Throwable) {
            Log.e(TAG, "Erreur getUsersByRole($role): ${e.message}")
            emptyList()
        }
    }

    suspend fun getUserByEmail(email: String): User? {
        val client = clientOrNull ?: return null
        return try {
            client.from("users").select {
                filter { eq("email", email.lowercase()) }
                limit(1)
            }.decodeList<User>().firstOrNull()
        } catch (e: Throwable) {
            null
        }
    }

    suspend fun saveUser(uid: String, user: User) {
        val client = clientOrNull ?: return
        try {
            val json = buildUserJson(uid, user)
            Log.d(TAG, "Saving user: $json")
            client.from("users").upsert(json)
        } catch (e: Throwable) {
            Log.e(TAG, "Erreur saveUser: ${e.message}")
        }
    }

    suspend fun createUserIfNotExists(uid: String, user: User): User {
        val client = clientOrNull ?: return user
        return try {
            val existing = getUserByUid(uid)
            if (existing != null) {
                Log.d(TAG, "User exists, returning existing profile (Role: ${existing.role})")
                existing
            } else {
                val roleToSave = if (user.email.lowercase() == "admin@mival.com") UserRole.ADMIN else user.role
                val finalUser = user.copy(id = uid, role = roleToSave)
                val json = buildUserJson(uid, finalUser)
                
                Log.d(TAG, "Creating new user profile: $json")
                client.from("users").insert(json)
                finalUser
            }
        } catch (e: Throwable) {
            Log.e(TAG, "Erreur createUserIfNotExists: ${e.message}")
            user
        }
    }

    suspend fun updateUserRole(uid: String, role: UserRole) {
        val client = clientOrNull ?: return
        try {
            Log.d(TAG, "Updating user $uid to role $role")
            client.from("users").update(buildJsonObject {
                put("role", role.name)
            }) {
                filter { eq("id", uid) }
            }
        } catch (e: Throwable) {
            Log.e(TAG, "Erreur updateUserRole: ${e.message}")
        }
    }

    suspend fun updateUserMembershipStatus(uid: String, status: MembershipAdherenceStatus) {
        val client = clientOrNull ?: return
        try {
            Log.d(TAG, "Updating user $uid membership_status to $status")
            client.from("users").update(buildJsonObject {
                put("membership_status", status.name)
            }) {
                filter { eq("id", uid) }
            }
        } catch (e: Throwable) {
            Log.e(TAG, "Erreur updateUserMembershipStatus: ${e.message}")
        }
    }

    suspend fun getUserByUidFromServer(uid: String): User? {
        return getUserByUid(uid)
    }

    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    suspend fun updateUserField(uid: String, fieldName: String, value: Any?) {
        val client = clientOrNull ?: return
        try {
            Log.d(TAG, "Updating user $uid field $fieldName to $value")
            client.from("users").update(buildJsonObject {
                when (value) {
                    is String -> put(fieldName, value)
                    is Int -> put(fieldName, value)
                    is Long -> put(fieldName, value)
                    is Boolean -> put(fieldName, value)
                    is Double -> put(fieldName, value)
                    null -> put(fieldName, null)
                    else -> put(fieldName, value.toString())
                }
            }) {
                filter { eq("id", uid) }
            }
        } catch (e: Throwable) {
            Log.e(TAG, "Erreur updateUserField: ${e.message}")
        }
    }

    private fun buildUserJson(uid: String, user: User): JsonObject {
        return buildJsonObject {
            put("id", uid)
            put("email", user.email.lowercase())
            put("display_name", user.displayName)
            put("photo_url", user.photoUrl)
            put("role", user.role.name)
            put("membership_status", user.membershipStatus.name)
            put("created_at", user.createdAt)
        }
    }
}
