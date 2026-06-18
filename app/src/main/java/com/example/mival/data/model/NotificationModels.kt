package com.example.mival.data.model

import kotlinx.serialization.Serializable

@Serializable
data class NotificationPayload(
    val type: String, // "message", "event", "activity", "announcement"
    val title: String,
    val message: String,
    val dataId: String? = null, // ID de l'événement/activité/etc
    val senderId: String? = null,
    val senderName: String? = null,
    val timestamp: String? = null,
    val priority: String? = "normal", // "high", "normal", "low"
    val targetRole: String? = null // "admin", "user", "all"
)

@Serializable
data class NotificationData(
    val id: String,
    val userId: String,
    val title: String,
    val message: String,
    val type: String, // "message", "event", "activity", "announcement"
    val dataId: String? = null,
    val isRead: Boolean = false,
    val createdAt: String,
    val senderId: String? = null,
    val senderName: String? = null
)

