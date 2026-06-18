package com.example.mival.data.model

import kotlinx.serialization.Serializable

@Serializable
enum class MembershipStatus {
    PENDING,
    ACCEPTED,
    REJECTED
}
