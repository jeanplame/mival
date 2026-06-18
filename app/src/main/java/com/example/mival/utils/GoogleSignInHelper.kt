package com.example.mival.utils

import android.content.Context
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetCredentialResponse
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException

/**
 * Helper unifié pour l'authentification Google via Credential Manager.
 * Cette version unique fonctionne sur tous les appareils (API 23+) et remplace les versions flavor-specific.
 */
object GoogleSignInHelper {

    private const val TAG = "GoogleSignInHelper"

    // 🔑 IMPORTANT : Ce Client ID doit être de type "Web Application" dans la console Google Cloud
    const val GOOGLE_WEB_CLIENT_ID = "730318398565-lq9th54usroq44qs9j7imm0go0phscr7.apps.googleusercontent.com"

    sealed class GoogleSignInResult {
        data class Success(val idToken: String, val displayName: String?, val email: String?) : GoogleSignInResult()
        data class Error(val message: String) : GoogleSignInResult()
        object Cancelled : GoogleSignInResult()
    }

    fun isConfigured(): Boolean {
        return GOOGLE_WEB_CLIENT_ID.isNotBlank() && GOOGLE_WEB_CLIENT_ID.contains(".apps.googleusercontent.com")
    }

    suspend fun signIn(context: Context): GoogleSignInResult {
        if (!isConfigured()) {
            return GoogleSignInResult.Error("Google Web Client ID non configuré.")
        }

        return try {
            val credentialManager = try {
                CredentialManager.create(context)
            } catch (e: Exception) {
                Log.e(TAG, "Impossible de créer CredentialManager: ${e.message}", e)
                return GoogleSignInResult.Error("Votre téléphone ne supporte pas la connexion Google (Services Google Play manquants ou obsolètes).")
            }

            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(GOOGLE_WEB_CLIENT_ID)
                .setAutoSelectEnabled(false)
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val result = credentialManager.getCredential(
                request = request,
                context = context
            )

            handleSignInResult(result)
        } catch (e: androidx.credentials.exceptions.GetCredentialCancellationException) {
            GoogleSignInResult.Cancelled
        } catch (e: androidx.credentials.exceptions.NoCredentialException) {
            GoogleSignInResult.Error("Aucun compte Google trouvé. Veuillez en ajouter un dans les paramètres.")
        } catch (e: Exception) {
            Log.e(TAG, "Erreur Google Sign-In: ${e.message}", e)
            val errorMessage = when {
                e.cause?.javaClass?.simpleName?.contains("GmsCore", ignoreCase = true) == true ->
                    "Les Services Google Play doivent être mis à jour. Veuillez vérifier le Play Store."
                e.message?.contains("Play Services", ignoreCase = true) == true ->
                    "Les Services Google Play doivent être mis à jour."
                e.message?.contains("UnsupportedOperation", ignoreCase = true) == true ->
                    "Cette opération n'est pas supportée sur votre téléphone."
                e is LinkageError || e is NoClassDefFoundError ->
                    "Erreur de chargement des services Google. Veuillez redémarrer votre téléphone."
                else -> e.localizedMessage ?: "Erreur de connexion inconnue"
            }
            GoogleSignInResult.Error(errorMessage)
        }
    }

    private fun handleSignInResult(result: GetCredentialResponse): GoogleSignInResult {
        val credential = result.credential
        if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
            return try {
                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                GoogleSignInResult.Success(
                    idToken = googleIdTokenCredential.idToken,
                    displayName = googleIdTokenCredential.displayName,
                    email = googleIdTokenCredential.id
                )
            } catch (e: GoogleIdTokenParsingException) {
                Log.e(TAG, "Erreur de parsing du token Google: ${e.message}", e)
                GoogleSignInResult.Error("Erreur de parsing du token Google")
            }
        }
        return GoogleSignInResult.Error("Type d'authentification non supporté")
    }

    suspend fun signOut(context: Context) {
        try {
            val credentialManager = try {
                CredentialManager.create(context)
            } catch (e: Exception) {
                Log.w(TAG, "Impossible de créer CredentialManager pour signOut: ${e.message}")
                null
            }
            credentialManager?.clearCredentialState(ClearCredentialStateRequest())
        } catch (e: Exception) {
            Log.w(TAG, "Erreur lors du signOut: ${e.message}")
        }
    }
}
