package com.example.mival.data.repository.firebase

import android.util.Log
import com.example.mival.config.SupabaseClient
import com.example.mival.data.model.AuditAction
import com.example.mival.data.model.AuditLog
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

object FirebaseAuditLogRepository {

    private val clientOrNull get() = SupabaseClient.clientOrNull
    private const val TAG = "FirebaseAuditLogRepository"

    suspend fun logAction(userId: String, userName: String, action: AuditAction, details: String) {
        val client = clientOrNull ?: return
        try {
            client.from("audit_logs").insert(buildJsonObject {
                put("user_id", userId)
                put("user_name", userName)
                put("action", action.name)
                put("details", details)
                put("timestamp", System.currentTimeMillis())
            })
        } catch (e: Throwable) {
            Log.e(TAG, "Erreur logAction: ${e.message}")
        }
    }

    suspend fun getRecentLogs(count: Int = 50): List<AuditLog> {
        val client = clientOrNull ?: return emptyList()
        return try {
            client.from("audit_logs").select {
                order("timestamp", Order.DESCENDING)
                limit(count.toLong())
            }.decodeList<AuditLog>()
        } catch (e: Throwable) { 
            Log.e(TAG, "Erreur getRecentLogs: ${e.message}")
            emptyList() 
        }
    }

    suspend fun getLogsByAction(action: AuditAction): List<AuditLog> {
        val client = clientOrNull ?: return emptyList()
        return try {
            client.from("audit_logs").select {
                filter { eq("action", action.name) }
                order("timestamp", Order.DESCENDING)
            }.decodeList<AuditLog>()
        } catch (e: Throwable) { 
            Log.e(TAG, "Erreur getLogsByAction: ${e.message}")
            emptyList() 
        }
    }
}
