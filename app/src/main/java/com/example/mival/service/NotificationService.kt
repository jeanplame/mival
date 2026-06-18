package com.example.mival.service

import android.content.Context
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.mival.data.model.NotificationPayload
import com.example.mival.data.model.UserRole
import com.example.mival.utils.AppNotificationManager
import com.example.mival.utils.SessionManager
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.realtime.PostgresAction
import io.github.jan.supabase.realtime.RealtimeChannel
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.postgresChangeFlow
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive

class NotificationService(private val context: Context) {

    companion object {
        private const val TAG = "NotificationService"
        private const val NOTIFICATIONS_CHANNEL = "notifications_realtime"
    }

    private var subscriptionJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Main + Job())
    private val notificationManager = AppNotificationManager(context)
    private val sessionManager = SessionManager(context)

    fun startListening(supabaseClient: SupabaseClient) {
        if (subscriptionJob?.isActive == true) {
            Log.d(TAG, "🎧 Déjà en écoute...")
            return
        }

        subscriptionJob = scope.launch {
            try {
                val currentUserId = sessionManager.getCurrentUserId()
                Log.d(TAG, "🚀 Initialisation du listener Realtime (User: ${if(currentUserId.isEmpty()) "Guest" else currentUserId})")

                val channel = supabaseClient.channel(NOTIFICATIONS_CHANNEL)

                // Écouter les changements de la table 'notifications'
                channel.postgresChangeFlow<PostgresAction>(schema = "public") {
                    table = "notifications"
                }.onEach { action ->
                    Log.d(TAG, "🔔 Événement reçu: ${action.javaClass.simpleName}")
                    when (action) {
                        is PostgresAction.Insert -> handleNewNotification(action.record)
                        is PostgresAction.Update -> handleNewNotification(action.record)
                        else -> {}
                    }
                }.launchIn(this)

                // Surveiller l'état de la connexion
                channel.status.onEach { status ->
                    Log.d(TAG, "📡 État du canal: $status")
                    if (status == RealtimeChannel.Status.SUBSCRIBED) {
                        Log.i(TAG, "✅ Connecté avec succès aux notifications Supabase")
                    }
                }.launchIn(this)

                channel.subscribe()

            } catch (e: Exception) {
                Log.e(TAG, "🔥 Erreur critique Realtime: ${e.message}", e)
            }
        }
    }

    private fun handleNewNotification(record: JsonObject) {
        try {
            val payload = parseNotificationPayload(record)
            
            val targetUserId = record["user_id"]?.jsonPrimitive?.contentOrNull
            val targetRole = record["target_role"]?.jsonPrimitive?.contentOrNull
            val currentUserId = sessionManager.getCurrentUserId()
            val currentRole = sessionManager.getCurrentRole()
            
            if (targetUserId != null && targetUserId != currentUserId) {
                Log.d(TAG, "Skip: destinée à un autre utilisateur")
                return
            }
            
            if (targetRole != null && targetRole.lowercase() == "admin" && currentRole != UserRole.ADMIN) {
                Log.d(TAG, "Skip: destinée aux admins uniquement")
                return
            }

            Log.i(TAG, "📦 Affichage notification: ${payload.title}")
            displayNotification(payload)
        } catch (e: Exception) {
            Log.e(TAG, "❌ Erreur de traitement: ${e.message}")
        }
    }

    private fun parseNotificationPayload(record: JsonObject): NotificationPayload {
        return NotificationPayload(
            type = record["type"]?.jsonPrimitive?.content ?: "message",
            title = record["title"]?.jsonPrimitive?.content ?: "Notification",
            message = record["message"]?.jsonPrimitive?.content ?: "",
            dataId = record["data_id"]?.jsonPrimitive?.contentOrNull,
            senderId = record["sender_id"]?.jsonPrimitive?.contentOrNull,
            senderName = record["sender_name"]?.jsonPrimitive?.contentOrNull,
            timestamp = record["created_at"]?.jsonPrimitive?.contentOrNull,
            priority = record["priority"]?.jsonPrimitive?.content ?: "normal",
            targetRole = record["target_role"]?.jsonPrimitive?.contentOrNull
        )
    }

    private fun displayNotification(payload: NotificationPayload) {
        val isAdmin = sessionManager.getCurrentRole() == UserRole.ADMIN

        when (payload.type.lowercase()) {
            "message" -> notificationManager.showMessageNotification(
                payload.senderName ?: payload.title, payload.message, payload.senderName
            )
            "activity" -> notificationManager.showActivityNotification(
                payload.title, payload.message, payload.dataId, isAdmin
            )
            "event" -> notificationManager.showEventNotification(
                payload.title, payload.message, payload.dataId, isAdmin
            )
            "announcement" -> notificationManager.showAnnouncementNotification(
                payload.title, payload.message, payload.dataId
            )
            else -> {
                val priority = if (payload.priority == "high") NotificationCompat.PRIORITY_HIGH else NotificationCompat.PRIORITY_DEFAULT
                notificationManager.showCustomNotification(
                    System.currentTimeMillis().toInt(),
                    if (isAdmin) AppNotificationManager.CHANNEL_ADMIN else AppNotificationManager.CHANNEL_USER,
                    payload.title, payload.message, priority
                )
            }
        }
    }

    fun stopListening(supabaseClient: SupabaseClient) {
        subscriptionJob?.cancel()
        Log.d(TAG, "🛑 Listener arrêté")
    }

    fun cleanup() {
        subscriptionJob?.cancel()
        scope.cancel()
    }
}
