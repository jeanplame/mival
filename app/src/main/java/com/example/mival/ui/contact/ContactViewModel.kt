package com.example.mival.ui.contact

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mival.config.SupabaseClient
import com.example.mival.data.model.OrganizationInfo
import com.example.mival.data.repository.firebase.FirebaseContactRepository
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.launch

class ContactViewModel : ViewModel() {

    private val _organizationInfo = MutableLiveData<OrganizationInfo?>()
    val organizationInfo: LiveData<OrganizationInfo?> = _organizationInfo

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _isSending = MutableLiveData<Boolean>()
    val isSending: LiveData<Boolean> = _isSending

    private val _messageSent = MutableLiveData<Boolean?>()
    val messageSent: LiveData<Boolean?> = _messageSent

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    companion object {
        private const val TAG = "ContactViewModel"
    }

    init {
        loadOrganizationInfo()
    }

    fun loadOrganizationInfo() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val orgList = SupabaseClient.client
                    .from("organization")
                    .select()
                    .decodeList<OrganizationInfo>()
                _organizationInfo.value = orgList.firstOrNull()
                Log.d(TAG, "Organization info loaded: ${orgList.firstOrNull()?.name}")
            } catch (e: Exception) {
                Log.e(TAG, "Error loading organization info: ${e.message}")
                _errorMessage.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * Envoie un message de contact à Supabase.
     */
    fun sendContactMessage(name: String, email: String, subject: String, message: String) {
        viewModelScope.launch {
            _isSending.value = true
            _errorMessage.value = null
            try {
                val id = FirebaseContactRepository.sendMessage(name, email, subject, message)
                if (id != null) {
                    Log.d(TAG, "Message de contact envoyé avec succès: $id")
                    _messageSent.value = true
                } else {
                    _errorMessage.value = "Erreur lors de l'envoi du message"
                    _messageSent.value = false
                }
            } catch (e: Exception) {
                Log.e(TAG, "Erreur envoi message: ${e.message}")
                _errorMessage.value = e.message ?: "Erreur inconnue"
                _messageSent.value = false
            } finally {
                _isSending.value = false
            }
        }
    }

    fun clearMessageSentFlag() {
        _messageSent.value = null
    }

    fun clearError() {
        _errorMessage.value = null
    }
}
