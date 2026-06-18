package com.example.mival.utils

import android.content.Context
import android.util.Log
import com.example.mival.config.SupabaseClient
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/**
 * Helper pour envoyer les notifications
 * À utiliser quand une activité est publiée, une adhésion est approuvée, etc.
 */
object NotificationSender {

    private const val TAG = "NotificationSender"

    /**
     * Envoyer une notification de nouvelle activité à tous les utilisateurs
     */
    fun sendActivityNotification(
        context: Context,
        activityTitle: String,
        activityDescription: String,
        activityId: String
    ) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val supabase = SupabaseClient.clientOrNull ?: return@launch

                supabase.from("notifications").insert(
                    buildJsonObject {
                        put("type", "activity")
                        put("title", "📢 Nouvelle activité publiée")
                        put("message", activityDescription)
                        put("data_id", activityId)
                        put("priority", "normal")
                        put("target_role", "all")
                    }
                )
                Log.d(TAG, "Activity notification sent: $activityTitle")
            } catch (e: Exception) {
                Log.e(TAG, "Error sending activity notification", e)
            }
        }
    }

    /**
     * Envoyer une notification de nouvel événement
     */
    fun sendEventNotification(
        context: Context,
        eventTitle: String,
        eventDescription: String,
        eventId: String,
        eventDate: String? = null
    ) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val supabase = SupabaseClient.clientOrNull ?: return@launch

                val message = if (eventDate != null) {
                    "$eventDescription\n📅 $eventDate"
                } else {
                    eventDescription
                }

                supabase.from("notifications").insert(
                    buildJsonObject {
                        put("type", "event")
                        put("title", "📅 Nouvel événement")
                        put("message", message)
                        put("data_id", eventId)
                        put("priority", "normal")
                        put("target_role", "all")
                    }
                )
                Log.d(TAG, "Event notification sent: $eventTitle")
            } catch (e: Exception) {
                Log.e(TAG, "Error sending event notification", e)
            }
        }
    }

    /**
     * Notifier les administrateurs d'une nouvelle demande d'adhésion
     */
    fun notifyAdminNewMembership(
        context: Context,
        userName: String,
        userEmail: String,
        membershipId: String
    ) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val supabase = SupabaseClient.clientOrNull ?: return@launch

                supabase.from("notifications").insert(
                    buildJsonObject {
                        put("type", "announcement")
                        put("title", "📋 Nouvelle demande d'adhésion")
                        put("message", "De $userName ($userEmail)")
                        put("data_id", membershipId)
                        put("priority", "high")
                        put("target_role", "admin")
                    }
                )
                Log.d(TAG, "Membership notification sent to admins")
            } catch (e: Exception) {
                Log.e(TAG, "Error notifying admins", e)
            }
        }
    }

    /**
     * Notifier un utilisateur de la décision sur son adhésion
     */
    fun notifyMembershipDecision(
        context: Context,
        userId: String,
        decision: String,
        comment: String? = null
    ) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val supabase = SupabaseClient.clientOrNull ?: return@launch

                val (title, message, priority) = when (decision.lowercase()) {
                    "accepted" -> Triple(
                        "✅ Adhésion approuvée",
                        "Félicitations ! Votre demande d'adhésion a été approuvée.",
                        "high"
                    )
                    "rejected" -> Triple(
                        "❌ Adhésion refusée",
                        "Votre demande d'adhésion a été refusée." + (if (comment != null) " Raison: $comment" else ""),
                        "normal"
                    )
                    else -> return@launch
                }

                supabase.from("notifications").insert(
                    buildJsonObject {
                        put("type", "announcement")
                        put("title", title)
                        put("message", message)
                        put("priority", priority)
                        put("target_role", "user")
                        put("user_id", userId)
                    }
                )
            } catch (e: Exception) {
                Log.e(TAG, "Error sending decision notification", e)
            }
        }
    }

    /**
     * Envoyer une annonce importante à tous les utilisateurs
     */
    fun sendAnnouncement(
        context: Context,
        title: String,
        message: String,
        priority: String = "normal"
    ) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val supabase = SupabaseClient.clientOrNull ?: return@launch

                supabase.from("notifications").insert(
                    buildJsonObject {
                        put("type", "announcement")
                        put("title", title)
                        put("message", message)
                        put("priority", priority)
                        put("target_role", "all")
                    }
                )
            } catch (e: Exception) {
                Log.e(TAG, "Error sending announcement", e)
            }
        }
    }

    /**
     * Envoyer une notification personnalisée à un utilisateur spécifique
     */
    fun sendPersonalNotification(
        context: Context,
        userId: String,
        type: String,
        title: String,
        message: String,
        priority: String = "normal"
    ) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val supabase = SupabaseClient.clientOrNull ?: return@launch

                supabase.from("notifications").insert(
                    buildJsonObject {
                        put("type", type)
                        put("title", title)
                        put("message", message)
                        put("priority", priority)
                        put("user_id", userId)
                    }
                )
            } catch (e: Exception) {
                Log.e(TAG, "Error sending personal notification", e)
            }
        }
    }
}
