package com.example.mival.data.repository.firebase

import android.util.Log
import com.example.mival.config.SupabaseClient
import com.example.mival.data.model.MembershipAdherenceStatus
import com.example.mival.data.model.MembershipRequest
import com.example.mival.data.model.MembershipStatus
import com.example.mival.data.model.UserRole
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

object FirebaseMembershipRepository {

    private val clientOrNull get() = SupabaseClient.clientOrNull
    private const val TAG = "FirebaseMembershipRepo"

    suspend fun getAllMemberships(): List<MembershipRequest> {
        val client = clientOrNull ?: return emptyList()
        return try {
            client.from("membership_requests").select {
                order("created_at", Order.DESCENDING)
            }.decodeList<MembershipRequest>()
        } catch (e: Throwable) {
            Log.e(TAG, "Erreur getAllMemberships: ${e.message}")
            emptyList()
        }
    }

    suspend fun getPendingMemberships(): List<MembershipRequest> {
        val client = clientOrNull ?: return emptyList()
        return try {
            client.from("membership_requests").select {
                filter { eq("status", MembershipStatus.PENDING.name) }
                order("created_at", Order.DESCENDING)
            }.decodeList<MembershipRequest>()
        } catch (e: Throwable) {
            Log.e(TAG, "Erreur getPendingMemberships: ${e.message}")
            emptyList()
        }
    }

    suspend fun getApprovedMemberships(): List<MembershipRequest> {
        val client = clientOrNull ?: return emptyList()
        return try {
            client.from("membership_requests").select {
                filter { eq("status", MembershipStatus.ACCEPTED.name) }
                order("created_at", Order.DESCENDING)
            }.decodeList<MembershipRequest>()
        } catch (e: Throwable) {
            Log.e(TAG, "Erreur getApprovedMemberships: ${e.message}")
            emptyList()
        }
    }

    suspend fun getMembershipById(id: String): MembershipRequest? {
        val client = clientOrNull ?: return null
        return try {
            client.from("membership_requests").select {
                filter { eq("id", id) }
                limit(1)
            }.decodeList<MembershipRequest>().firstOrNull()
        } catch (e: Throwable) {
            Log.e(TAG, "Erreur getMembershipById($id): ${e.message}")
            null
        }
    }

    suspend fun addMembershipRequest(request: MembershipRequest): String? {
        val client = clientOrNull ?: return null
        return try {
            val data = buildJsonObject {
                put("user_id", request.userId)
                put("lastname", request.lastname)
                put("postname", request.postname)
                put("firstname", request.firstname)
                put("gender", request.gender)
                put("department", request.department)
                put("edition", request.edition)
                put("address", request.address)
                put("phone", request.phone)
                put("email", request.email)
                put("photo_url", request.photoUrl)
                put("document_url", request.documentUrl)
                put("accepted_statutes", request.acceptedStatutes)
                put("accepted_roi", request.acceptedROI)
                put("accepted_values", request.acceptedValues)
                put("status", MembershipStatus.PENDING.name)
                put("created_at", System.currentTimeMillis())
            }
            val result = client.from("membership_requests").insert(data) {
                select()
            }.decodeSingle<MembershipRequest>()
            Log.d(TAG, "Demande d'adhésion créée: ${result.id}")
            result.id
        } catch (e: Throwable) {
            Log.e(TAG, "Erreur addMembershipRequest: ${e.message}")
            null
        }
    }

    suspend fun approveMembership(request: MembershipRequest, comment: String = "", reviewerName: String = "") {
        val client = clientOrNull ?: return
        try {
            client.from("membership_requests").update(buildJsonObject {
                put("status", MembershipStatus.ACCEPTED.name)
                put("admin_comment", comment)
                put("reviewed_at", System.currentTimeMillis())
                put("reviewed_by", reviewerName)
            }) {
                filter { eq("id", request.id) }
            }

            if (request.userId.isNotBlank()) {
                FirebaseUserRepository.updateUserRole(request.userId, UserRole.MEMBER)
                FirebaseUserRepository.updateUserMembershipStatus(
                    request.userId,
                    MembershipAdherenceStatus.ACCEPTED
                )
            }
            Log.d(TAG, "Adhésion approuvée: ${request.id}")
        } catch (e: Throwable) {
            Log.e(TAG, "Erreur approveMembership(${request.id}): ${e.message}")
            throw e
        }
    }

    suspend fun rejectMembership(id: String, userId: String = "", comment: String = "", reviewerName: String = "") {
        val client = clientOrNull ?: return
        try {
            client.from("membership_requests").update(buildJsonObject {
                put("status", MembershipStatus.REJECTED.name)
                put("admin_comment", comment)
                put("reviewed_at", System.currentTimeMillis())
                put("reviewed_by", reviewerName)
            }) {
                filter { eq("id", id) }
            }

            if (userId.isNotBlank()) {
                FirebaseUserRepository.updateUserMembershipStatus(
                    userId,
                    MembershipAdherenceStatus.REJECTED
                )
            }
            Log.d(TAG, "Adhésion rejetée: $id")
        } catch (e: Throwable) {
            Log.e(TAG, "Erreur rejectMembership($id): ${e.message}")
            throw e
        }
    }

    suspend fun deleteMembership(id: String, userId: String = "") {
        val client = clientOrNull ?: return
        try {
            client.from("membership_requests").delete {
                filter { eq("id", id) }
            }

            if (userId.isNotBlank()) {
                FirebaseUserRepository.updateUserRole(userId, UserRole.VISITOR)
                FirebaseUserRepository.updateUserMembershipStatus(
                    userId,
                    MembershipAdherenceStatus.NOT_SUBMITTED
                )
            }
            Log.d(TAG, "Adhésion supprimée: $id")
        } catch (e: Throwable) {
            Log.e(TAG, "Erreur deleteMembership($id): ${e.message}")
            throw e
        }
    }
}
