package com.example.mival.utils

import android.content.Context
import android.util.Log
import com.example.mival.config.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.storage.storage
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/**
 * Initialise les données de démonstration dans Supabase pour MIVAL/UNILI-RDC.
 */
object SupabaseSeeder {

    private const val TAG = "SupabaseSeeder"

    suspend fun seedIfNeeded(context: Context) {
        val client = SupabaseClient.clientOrNull ?: return
        ensureStorageBucket()

        // Vérifier si déjà seeded
        val alreadySeeded = try {
            val result = client.from("activities").select(columns = Columns.list("id")) {
                limit(1)
            }.decodeList<Map<String, String>>()
            result.isNotEmpty()
        } catch (e: Throwable) { false }

        if (alreadySeeded) {
            ensureAdminRoles()
            return
        }

        Log.d(TAG, "Tables vides → Insertion des données de test MIVAL/UNILI-RDC...")
        val now = System.currentTimeMillis()

        // 1. COMPTE ADMIN
        val email = "admin@mival.com"
        val password = "admin123"
        
        try {
            try { client.auth.signUpWith(Email) { this.email = email; this.password = password } } catch (_: Throwable) {}
            
            val currentUser = client.auth.currentUserOrNull()
            val uid = currentUser?.id ?: "admin_001"
            
            client.from("users").upsert(buildJsonObject {
                put("id", uid)
                put("email", email.lowercase())
                put("display_name", "Administrateur MIVAL")
                put("role", "ADMIN")
                put("membership_status", "NOT_SUBMITTED")
                put("created_at", now)
            })
        } catch (e: Throwable) {
            Log.e(TAG, "Erreur admin seeder: ${e.message}")
        }

        // 2. DONNÉES COMPLÈTES
        seedOrganization(now)
        seedTeamMembers(now)
        seedActivities(now)
        seedEvents(now)
        seedDocuments(now)
        seedGallery(now)
    }

    private suspend fun seedOrganization(now: Long) {
        val client = SupabaseClient.clientOrNull ?: return
        try {
            client.from("organization").upsert(buildJsonObject {
                put("id", "1")
                put("name", "MIVAL/UNILI-RDC — MIVUKARDS ALUMNI de l'Université de Likasi")
                put("mission", "Promouvoir la solidarité, l'entraide et le développement professionnel entre les diplômés de l'Université de Likasi.")
                put("vision", "Devenir le réseau de référence des alumni de l'Université de Likasi en RDC et dans la diaspora.")
                put("objectives", "Renforcer les liens fraternels; Soutenir les initiatives éducatives; Promouvoir l'excellence académique; Contribuer au développement communautaire.")
                put("address", "Avenue Kikontwe, Commune de Likasi, Haut-Katanga, RDC")
                put("phone", "+243 81 234 5678")
                put("email", "contact@mival-unili.org")
                put("website", "https://mival-unili.org")
                put("history", "MIVAL/UNILI-RDC est l'association des MIVUKARDS ALUMNI de l'Université de Likasi, créée pour maintenir et renforcer les liens entre les diplômés de l'Université de Likasi.")
                put("founded_date", "2020-06-15")
                put("last_modified", now)
            })
            Log.d(TAG, "✓ Organisation insérée")
        } catch (e: Throwable) {
            Log.e(TAG, "Erreur seed organization: ${e.message}")
        }
    }

    private suspend fun seedTeamMembers(now: Long) {
        val client = SupabaseClient.clientOrNull ?: return
        try {
            val members = listOf(
                buildJsonObject {
                    put("firstname", "Jean"); put("lastname", "Kabongo Muteba")
                    put("position", "Président"); put("email", "jean.kabongo@gmail.com")
                    put("phone", "+243 97 123 4567"); put("department", "Direction")
                    put("bio", "Ancien étudiant de la Faculté de Droit de l'UNILI, promotion 2010. Avocat au Barreau de Lubumbashi et membre fondateur de MIVAL.")
                    put("created_at", now - 86_400_000 * 30)
                },
                buildJsonObject {
                    put("firstname", "Marie"); put("lastname", "Ngoy Kalala")
                    put("position", "Vice-Présidente"); put("email", "marie.ngoy@gmail.com")
                    put("phone", "+243 81 456 7890"); put("department", "Direction")
                    put("bio", "Diplômée en Sciences Économiques de l'UNILI, promotion 2012. Experte en microfinance et inclusion financière.")
                    put("created_at", now - 86_400_000 * 29)
                }
            )
            client.from("team_members").insert(members)
        } catch (e: Throwable) {
            Log.e(TAG, "Erreur seed team_members: ${e.message}")
        }
    }

    private suspend fun seedActivities(now: Long) {
        val client = SupabaseClient.clientOrNull ?: return
        val oneDay = 86_400_000L
        try {
            val activities = listOf(
                buildJsonObject {
                    put("title", "Don de fournitures scolaires à l'Orphelinat Tumaini")
                    put("description", "Plus de 200 kits scolaires distribués aux enfants de l'Orphelinat Tumaini de Likasi.")
                    put("date", "15 Mar 2026"); put("location", "Orphelinat Tumaini, Likasi")
                    put("category", "Social"); put("created_at", now)
                }
            )
            client.from("activities").insert(activities)
        } catch (e: Throwable) {
            Log.e(TAG, "Erreur seed activities: ${e.message}")
        }
    }

    private suspend fun seedEvents(now: Long) {
        val client = SupabaseClient.clientOrNull ?: return
        val oneDay = 86_400_000L
        try {
            val events = listOf(
                buildJsonObject {
                    put("title", "Assemblée Générale Annuelle 2026")
                    put("description", "Bilan des activités, rapport financier, élection du nouveau bureau et planification stratégique 2026-2027.")
                    put("date", "25 Avr 2026"); put("location", "Grand Amphithéâtre UNILI, Likasi")
                    put("created_at", now + oneDay * 10)
                }
            )
            client.from("events").insert(events)
        } catch (e: Throwable) {
            Log.e(TAG, "Erreur seed events: ${e.message}")
        }
    }

    private suspend fun seedDocuments(now: Long) {
        val client = SupabaseClient.clientOrNull ?: return
        val oneDay = 86_400_000L
        try {
            val documents = listOf(
                buildJsonObject {
                    put("title", "Statuts de MIVAL/UNILI-RDC"); put("type", "PDF"); put("category", "STATUTES")
                    put("description", "Document officiel des statuts de l'association."); put("file_size", "2.4 MB")
                    put("created_at", now - oneDay * 365)
                }
            )
            client.from("documents").insert(documents)
        } catch (e: Throwable) {
            Log.e(TAG, "Erreur seed documents: ${e.message}")
        }
    }

    private suspend fun seedGallery(now: Long) {
        val client = SupabaseClient.clientOrNull ?: return
        val oneDay = 86_400_000L
        try {
            val galleryItems = listOf(
                buildJsonObject {
                    put("title", "Distribution de kits scolaires")
                    put("description", "Les enfants de l'Orphelinat Tumaini recevant leurs kits scolaires.")
                    put("type", "image"); put("category", "Social"); put("album_id", "album_social")
                    put("created_at", now)
                }
            )
            client.from("gallery").insert(galleryItems)
        } catch (e: Throwable) {
            Log.e(TAG, "Erreur seed gallery: ${e.message}")
        }
    }

    private suspend fun ensureAdminRoles() {
        val client = SupabaseClient.clientOrNull ?: return
        try {
            val adminUsers = client.from("users").select {
                filter { eq("email", "admin@mival.com") }
                limit(1)
            }.decodeList<com.example.mival.data.model.User>()

            if (adminUsers.isNotEmpty()) {
                val adminUser = adminUsers.first()
                if (adminUser.role != com.example.mival.data.model.UserRole.ADMIN) {
                    client.from("users").update(buildJsonObject { put("role", "ADMIN") }) {
                        filter { eq("id", adminUser.id) }
                    }
                }
            }
        } catch (e: Throwable) {
            Log.e(TAG, "Erreur ensureAdminRoles: ${e.message}")
        }
    }

    private suspend fun ensureStorageBucket() {
        val client = SupabaseClient.clientOrNull ?: return
        try {
            val buckets = client.storage.retrieveBuckets()
            if (buckets.none { it.id == "media" }) {
                client.storage.createBucket("media") { public = true }
            }
        } catch (e: Throwable) {
            Log.e(TAG, "Erreur ensureStorageBucket: ${e.message}")
        }
    }
}
