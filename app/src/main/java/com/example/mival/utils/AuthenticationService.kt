package com.example.mival.utils

import android.content.Context
import android.util.Log
import com.example.mival.config.SupabaseClient
import com.example.mival.data.model.AuditAction
import com.example.mival.data.model.User
import com.example.mival.data.model.UserRole
import com.example.mival.data.repository.firebase.FirebaseAuditLogRepository
import com.example.mival.data.repository.firebase.FirebaseUserRepository
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.IDToken
import io.github.jan.supabase.auth.providers.builtin.Email

class AuthenticationService(private val context: Context) {
    private val sessionManager = SessionManager(context)
    
    private val supabaseAuth get() = try {
        SupabaseClient.clientOrNull?.auth
    } catch (e: Throwable) {
        null
    }

    suspend fun login(email: String, password: String): AuthResult {
        if (sessionManager.isAccountLocked()) {
            val remaining = sessionManager.getRemainingLockoutSeconds()
            return AuthResult.Locked("Compte bloqué. Réessayez dans \${remaining}s")
        }

        val auth = supabaseAuth ?: return AuthResult.Error("Service indisponible sur cet appareil")

        return try {
            auth.signInWith(Email) {
                this.email = email
                this.password = password
            }
            
            handleSupabaseSession(email)
        } catch (e: Throwable) {
            sessionManager.recordFailedAttempt()
            AuthResult.Error("Identifiants incorrects")
        }
    }

    suspend fun loginWithGoogle(idToken: String): AuthResult {
        val auth = supabaseAuth ?: return AuthResult.Error("Service Google indisponible")
        return try {
            auth.signInWith(IDToken) {
                this.idToken = idToken
            }
            
            handleSupabaseSession()
        } catch (e: Throwable) {
            Log.e(TAG, "Erreur loginWithGoogle: \${e.message}")
            AuthResult.Error("Échec de l'authentification Google")
        }
    }

    private suspend fun handleSupabaseSession(fallbackEmail: String? = null): AuthResult {
        val auth = supabaseAuth ?: return AuthResult.Error("Session perdue")
        val supabaseUser = auth.currentUserOrNull()
            ?: return AuthResult.Error("Erreur de session Supabase")

        var user = FirebaseUserRepository.getUserByUidFromServer(supabaseUser.id)
        if (user == null) {
            val email = supabaseUser.email ?: fallbackEmail ?: ""
            val metadataName = supabaseUser.userMetadata?.get("full_name")?.toString()
            val displayName = metadataName ?: email.substringBefore("@")
            
            val newUser = User(
                id = supabaseUser.id,
                email = email,
                displayName = displayName,
                role = UserRole.MEMBER
            )
            user = FirebaseUserRepository.createUserIfNotExists(supabaseUser.id, newUser)
        }
        
        sessionManager.saveSession(user)
        SessionRefreshWorker.startPeriodicRefresh(context)
        
        FirebaseAuditLogRepository.logAction(
            userId = user.id,
            userName = user.displayName,
            action = AuditAction.LOGIN,
            details = "Connexion réussie"
        )
        return AuthResult.Success(user)
    }

    suspend fun logout() {
        sessionManager.logout()
        SessionRefreshWorker.stopPeriodicRefresh(context)
    }

    fun isLoggedIn(): Boolean = sessionManager.isLoggedIn()
    fun getCurrentUser(): User? = sessionManager.getLoggedInUser()
    fun isSessionExpired(): Boolean = sessionManager.isSessionExpired()

    sealed class AuthResult {
        data class Success(val user: User) : AuthResult()
        data class Error(val message: String) : AuthResult()
        data class Locked(val message: String) : AuthResult()
    }

    companion object {
        private const val TAG = "AuthService"
    }
}
