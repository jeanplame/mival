package com.example.mival.ui.membership

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.mival.data.model.MemberBenefit
import com.example.mival.data.model.MemberProfile
import com.example.mival.data.model.MembershipAdherenceStatus
import com.example.mival.data.model.MembershipHistory
import com.example.mival.data.model.MembershipRequest
import com.example.mival.data.model.School
import com.example.mival.data.repository.firebase.FirebaseMemberProfileRepository
import com.example.mival.data.repository.firebase.FirebaseMembershipRepository
import com.example.mival.data.repository.firebase.FirebaseSchoolRepository
import com.example.mival.data.repository.firebase.FirebaseStorageRepository
import com.example.mival.data.repository.firebase.FirebaseUserRepository
import com.example.mival.utils.SessionManager
import kotlinx.coroutines.launch

class MembershipViewModel(application: Application) : AndroidViewModel(application) {

    private val _membershipRequest = MutableLiveData<MembershipRequest?>()
    val membershipRequest: LiveData<MembershipRequest?> = _membershipRequest

    private val _memberProfile = MutableLiveData<MemberProfile?>()
    val memberProfile: LiveData<MemberProfile?> = _memberProfile

    private val _membershipHistory = MutableLiveData<List<MembershipHistory>>()
    val membershipHistory: LiveData<List<MembershipHistory>> = _membershipHistory

    private val _memberBenefits = MutableLiveData<List<MemberBenefit>>()
    val memberBenefits: LiveData<List<MemberBenefit>> = _memberBenefits

    private val _userMembershipStatus = MutableLiveData<MembershipAdherenceStatus?>()
    val userMembershipStatus: LiveData<MembershipAdherenceStatus?> = _userMembershipStatus

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage

    private val _requestSubmitted = MutableLiveData<Boolean>()
    val requestSubmitted: LiveData<Boolean> = _requestSubmitted

    private val _isMembershipActive = MutableLiveData<Boolean>()
    val isMembershipActive: LiveData<Boolean> = _isMembershipActive

    // LiveData pour les URLs des fichiers uploadés temporairement
    private val _photoUrl = MutableLiveData<String?>()
    val photoUrl: LiveData<String?> = _photoUrl

    private val _documentUrl = MutableLiveData<String?>()
    val documentUrl: LiveData<String?> = _documentUrl

    private val _schools = MutableLiveData<List<School>>()
    val schools: LiveData<List<School>> = _schools

    fun getMembershipRequestByUserId(userId: String) {
        if (userId.isBlank()) return
        
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val requests = FirebaseMembershipRepository.getAllMemberships()
                val userRequest = requests.firstOrNull { it.userId == userId }
                _membershipRequest.value = userRequest
            } catch (e: Exception) {
                _errorMessage.value = "Erreur: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * Upload une photo vers Supabase Storage
     */
    fun uploadPhoto(userId: String, bytes: ByteArray) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val path = "memberships/photos/photo_$userId.jpg"
                val url = FirebaseStorageRepository.uploadFile(path, bytes)
                if (url != null) {
                    _photoUrl.value = url
                } else {
                    _errorMessage.value = "Échec de l'upload de la photo"
                }
            } catch (e: Exception) {
                _errorMessage.value = "Erreur photo: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * Upload un document vers Supabase Storage
     */
    fun uploadDocument(userId: String, bytes: ByteArray, fileName: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val extension = if (fileName.contains(".")) fileName.substringAfterLast(".") else "pdf"
                val path = "memberships/documents/doc_$userId.$extension"
                val url = FirebaseStorageRepository.uploadFile(path, bytes)
                if (url != null) {
                    _documentUrl.value = url
                } else {
                    _errorMessage.value = "Échec de l'upload du document"
                }
            } catch (e: Exception) {
                _errorMessage.value = "Erreur document: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun submitMembershipRequest(request: MembershipRequest) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                // Vérifier qu'il n'y a pas déjà une demande PENDING
                val existingRequests = FirebaseMembershipRepository.getAllMemberships()
                val pendingRequest = existingRequests.firstOrNull { 
                    it.userId == request.userId && it.status.name == "PENDING"
                }
                
                if (pendingRequest != null) {
                    _errorMessage.value = "Vous avez déjà une demande en attente. Veuillez attendre l'approbation."
                    _isLoading.value = false
                    return@launch
                }
                
                // Inclure les URLs des fichiers si disponibles
                val finalRequest = request.copy(
                    photoUrl = _photoUrl.value ?: request.photoUrl,
                    documentUrl = _documentUrl.value ?: request.documentUrl
                )
                
                val id = FirebaseMembershipRepository.addMembershipRequest(finalRequest)
                if (id != null) {
                    _membershipRequest.value = finalRequest.copy(id = id)
                    
                    // Mettre à jour le membershipStatus du User en PENDING
                    FirebaseUserRepository.updateUserMembershipStatus(
                        request.userId, 
                        MembershipAdherenceStatus.PENDING
                    )
                    
                    // Recharger l'utilisateur pour mettre à jour la session
                    val updatedUser = FirebaseUserRepository.getUserByUidFromServer(request.userId)
                    if (updatedUser != null) {
                        val sessionManager = SessionManager(getApplication<Application>().applicationContext)
                        sessionManager.saveSession(updatedUser)
                    }
                    
                    _requestSubmitted.value = true
                } else {
                    _errorMessage.value = "Erreur lors de l'envoi de la demande"
                }
            } catch (e: Exception) {
                Log.e("MembershipViewModel", "Submit error: ${e.message}", e)
                _errorMessage.value = "Erreur: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * Charge le profil complet d'un membre accepté
     */
    fun loadMemberProfile(userId: String) {
        if (userId.isBlank()) return
        
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val profile = FirebaseMemberProfileRepository.getMemberProfile(userId)
                _memberProfile.value = profile
                
                if (profile != null) {
                    _isMembershipActive.value = profile.membershipStatus == MembershipAdherenceStatus.ACCEPTED
                } else {
                    _errorMessage.value = "Impossible de charger le profil"
                }
            } catch (e: Exception) {
                _errorMessage.value = "Erreur: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * Charge l'historique d'adhésion d'un membre
     */
    fun loadMembershipHistory(userId: String) {
        if (userId.isBlank()) return
        
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val history = FirebaseMemberProfileRepository.getMembershipHistory(userId)
                _membershipHistory.value = history
            } catch (e: Exception) {
                _errorMessage.value = "Erreur: ${e.message}"
                _membershipHistory.value = emptyList()
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * Charge les bénéfices disponibles pour les membres
     */
    fun loadMemberBenefits() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val benefits = FirebaseMemberProfileRepository.getAvailableMemberBenefits()
                _memberBenefits.value = benefits
            } catch (e: Exception) {
                _errorMessage.value = "Erreur: ${e.message}"
                _memberBenefits.value = emptyList()
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * Vérifie si l'adhésion d'un membre est active
     */
    fun checkMembershipStatus(userId: String) {
        if (userId.isBlank()) return
        
        viewModelScope.launch {
            try {
                val isActive = FirebaseMemberProfileRepository.isMembershipActive(userId)
                _isMembershipActive.value = isActive
            } catch (e: Exception) {
                _errorMessage.value = "Erreur: ${e.message}"
                _isMembershipActive.value = false
            }
        }
    }

    /**
     * Charge toutes les écoles/facultés disponibles
     */
    fun loadSchools() {
        viewModelScope.launch {
            try {
                val schoolList = FirebaseSchoolRepository.getAllSchools()
                _schools.value = schoolList
            } catch (e: Exception) {
                Log.e("MembershipViewModel", "Erreur loadSchools: ${e.message}")
                _schools.value = emptyList()
            }
        }
    }
}
