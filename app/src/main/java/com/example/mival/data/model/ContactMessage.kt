package com.example.mival.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ContactMessage(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val subject: String = "",
    val message: String = "",
    @SerialName("is_read")
    val isRead: Boolean = false,
    @SerialName("created_at")
    val createdAt: Long = System.currentTimeMillis()
)

