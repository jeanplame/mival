package com.example.mival.data.repository.firebase

import android.util.Log
import com.example.mival.config.SupabaseClient
import com.example.mival.data.model.TeamMember
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.encodeToJsonElement
import kotlinx.serialization.json.jsonObject

object FirebaseStructureRepository {

    private val clientOrNull get() = SupabaseClient.clientOrNull
    private val json = Json { encodeDefaults = true }
    private const val TAG = "FirebaseStructureRepo"

    suspend fun getAllTeamMembers(): List<TeamMember> {
        val client = clientOrNull ?: return emptyList()
        return try {
            client.from("team_members").select {
                order("created_at", Order.DESCENDING)
            }.decodeList<TeamMember>()
        } catch (e: Throwable) {
            Log.e(TAG, "Erreur getAllTeamMembers: ${e.message}")
            emptyList()
        }
    }

    suspend fun addTeamMember(member: TeamMember): String? {
        val client = clientOrNull ?: return null
        return try {
            val data = member.toInsertJson()
            val result = client.from("team_members").insert(data) {
                select()
            }.decodeSingle<TeamMember>()
            result.id
        } catch (e: Throwable) {
            Log.e(TAG, "Erreur addTeamMember: ${e.message}")
            null
        }
    }

    suspend fun updateTeamMember(id: String, member: TeamMember) {
        val client = clientOrNull ?: return
        try {
            client.from("team_members").update(member.toInsertJson()) {
                filter { eq("id", id) }
            }
            Log.d(TAG, "Membre mis à jour: $id")
        } catch (e: Throwable) {
            Log.e(TAG, "Erreur updateTeamMember($id): ${e.message}")
            throw e
        }
    }

    suspend fun deleteTeamMember(id: String) {
        val client = clientOrNull ?: return
        try {
            client.from("team_members").delete {
                filter { eq("id", id) }
            }
            Log.d(TAG, "Membre supprimé: $id")
        } catch (e: Throwable) {
            Log.e(TAG, "Erreur deleteTeamMember($id): ${e.message}")
            throw e
        }
    }

    private fun TeamMember.toInsertJson(): JsonObject {
        val element = json.encodeToJsonElement(this).jsonObject
        return JsonObject(element.filterKeys { it != "id" })
    }
}
