package com.example.mival.data.repository.firebase

import android.util.Log
import com.example.mival.config.SupabaseClient
import com.example.mival.data.model.OrganizationInfo
import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.encodeToJsonElement
import kotlinx.serialization.json.jsonObject

object FirebaseOrganizationRepository {

    private val clientOrNull get() = SupabaseClient.clientOrNull
    private val json = Json { encodeDefaults = true; ignoreUnknownKeys = true }
    private const val TAG = "FirebaseOrgRepository"

    /**
     * Récupère les informations de l'organisation depuis Supabase.
     * Retourne l'objet OrganizationInfo avec l'ID réel de la base de données.
     */
    suspend fun getOrganizationInfo(): OrganizationInfo {
        val client = clientOrNull ?: return OrganizationInfo()
        return try {
            val results = client.from("organization").select {
                limit(1)
            }.decodeList<OrganizationInfo>()
            results.firstOrNull() ?: OrganizationInfo()
        } catch (e: Throwable) {
            Log.e(TAG, "Erreur chargement info organisation: ${e.message}")
            OrganizationInfo()
        }
    }

    /**
     * Met à jour les informations de l'organisation.
     * Utilise l'ID existant pour la mise à jour, ou crée un nouvel enregistrement.
     * PROPAGE les exceptions pour que l'UI puisse afficher les erreurs.
     */
    suspend fun updateOrganizationInfo(info: OrganizationInfo) {
        val client = clientOrNull ?: return
        val infoWithTimestamp = info.copy(lastModified = System.currentTimeMillis())

        val allFields = json.encodeToJsonElement(infoWithTimestamp).jsonObject
        val dataWithoutId = JsonObject(allFields.filterKeys { it != "id" })

        val existing = getOrganizationInfo()
        if (existing.name.isNotBlank() || existing.id != "1") {
            Log.d(TAG, "Mise à jour organisation existante (id=${existing.id})")
            client.from("organization").update(dataWithoutId) {
                filter { eq("id", existing.id) }
            }
        } else {
            Log.d(TAG, "Insertion nouvelle organisation")
            client.from("organization").insert(allFields)
        }
        Log.d(TAG, "Informations organisation sauvegardées avec succès")
    }
}
