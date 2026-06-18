package com.example.mival.ui.membership

import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import coil.load
import coil.transform.CircleCropTransformation
import com.example.mival.R
import com.example.mival.config.SupabaseClient
import com.example.mival.data.repository.firebase.FirebaseUserRepository
import com.example.mival.databinding.FragmentMemberProfileEditBinding
import com.example.mival.utils.SessionManager
import com.google.android.material.snackbar.Snackbar
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.launch
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/**
 * Fragment pour éditer le profil du membre
 * Permet de modifier:
 * - Nom, Prénom, Postnom
 * - Adresse, Téléphone
 * - Département, Édition
 * - Photo de profil (upload vers Supabase Storage)
 */
class MemberProfileEditFragment : Fragment() {

    private var _binding: FragmentMemberProfileEditBinding? = null
    private val binding get() = _binding!!
    private lateinit var sessionManager: SessionManager
    private val viewModel: MembershipViewModel by viewModels()
    private var currentMembershipRequestId: String? = null
    private var currentPhotoUrl: String? = null

    // Image picker launcher
    private val imagePickerLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { uploadProfilePhoto(it) }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMemberProfileEditBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sessionManager = SessionManager(requireContext())
        val currentUser = sessionManager.getLoggedInUser()

        setupUI()
        setupListeners()
        observeProfile()

        if (currentUser != null) {
            viewModel.loadMemberProfile(currentUser.id)
            viewModel.getMembershipRequestByUserId(currentUser.id)

            // Load existing photo from user data
            if (currentUser.photoUrl.isNotBlank()) {
                loadProfilePhoto(currentUser.photoUrl)
            }
        }
    }

    private fun setupUI() {
        binding.toolbarEditProfile.setNavigationOnClickListener {
            findNavController().popBackStack()
        }
    }

    private fun observeProfile() {
        viewModel.memberProfile.observe(viewLifecycleOwner) { profile ->
            if (profile != null && _binding != null) {
                binding.etFirstname.setText(profile.firstname)
                binding.etLastname.setText(profile.lastname)
                binding.etPostname.setText(profile.postname)
                binding.etEmail.setText(profile.email)
                binding.etEmail.isEnabled = false
                binding.etPhone.setText(profile.phone)
                binding.etAddress.setText(profile.address)
                binding.etDepartment.setText(profile.department)
                binding.etEdition.setText(profile.edition)

                // Load profile photo
                if (profile.photoUrl.isNotBlank()) {
                    currentPhotoUrl = profile.photoUrl
                    loadProfilePhoto(profile.photoUrl)
                }
            }
        }

        viewModel.membershipRequest.observe(viewLifecycleOwner) { request ->
            if (request != null) {
                currentMembershipRequestId = request.id
            }
        }
    }

    private fun loadProfilePhoto(url: String) {
        if (_binding == null) return
        binding.ivProfilePhoto.load(url) {
            crossfade(true)
            placeholder(R.drawable.ic_person)
            error(R.drawable.ic_person)
            transformations(CircleCropTransformation())
        }
    }

    private fun setupListeners() {
        binding.btnSaveProfile.setOnClickListener {
            saveProfile()
        }

        binding.btnCancelEdit.setOnClickListener {
            findNavController().popBackStack()
        }

        binding.btnUploadPhoto.setOnClickListener {
            imagePickerLauncher.launch("image/*")
        }
    }

    private fun uploadProfilePhoto(uri: Uri) {
        val currentUser = sessionManager.getLoggedInUser() ?: return
        val client = SupabaseClient.clientOrNull ?: run {
            Snackbar.make(binding.root, "Service indisponible sur cet appareil", Snackbar.LENGTH_LONG).show()
            return
        }
        
        binding.btnUploadPhoto.isEnabled = false
        binding.btnUploadPhoto.text = "Upload en cours..."

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                // Read image bytes from URI
                val bytes = requireContext().contentResolver.openInputStream(uri)?.use { 
                    it.readBytes() 
                } ?: throw Exception("Impossible de lire l'image")

                // Generate unique path
                val timestamp = System.currentTimeMillis()
                val path = "profile_photos/${currentUser.id}_$timestamp.jpg"

                // Upload to Supabase Storage
                val bucket = client.storage.from("media")
                bucket.upload(path, bytes) {
                    upsert = true
                }

                // Get the public URL
                val publicUrl = bucket.publicUrl(path)

                // Update users table
                FirebaseUserRepository.updateUserField(currentUser.id, "photo_url", publicUrl)

                // Update membership_requests table if exists
                val requestId = currentMembershipRequestId
                if (!requestId.isNullOrBlank()) {
                    client.from("membership_requests")
                        .update(buildJsonObject {
                            put("photo_url", publicUrl)
                        }) {
                            filter { eq("id", requestId) }
                        }
                }

                // Update local session
                val updatedUser = currentUser.copy(photoUrl = publicUrl)
                sessionManager.saveSession(updatedUser)
                currentPhotoUrl = publicUrl

                // Update UI
                if (isAdded && _binding != null) {
                    loadProfilePhoto(publicUrl)
                    Snackbar.make(binding.root, "Photo de profil mise à jour !", Snackbar.LENGTH_SHORT).show()
                }
            } catch (e: Throwable) {
                Log.e("MemberProfileEdit", "Error uploading photo: ${e.message}", e)
                if (isAdded && _binding != null) {
                    Snackbar.make(binding.root, "Erreur upload: ${e.localizedMessage}", Snackbar.LENGTH_LONG).show()
                }
            } finally {
                if (_binding != null) {
                    binding.btnUploadPhoto.isEnabled = true
                    binding.btnUploadPhoto.text = "Changer la photo"
                }
            }
        }
    }

    private fun saveProfile() {
        val firstname = binding.etFirstname.text.toString().trim()
        val lastname = binding.etLastname.text.toString().trim()
        val postname = binding.etPostname.text.toString().trim()
        val phone = binding.etPhone.text.toString().trim()
        val address = binding.etAddress.text.toString().trim()
        val department = binding.etDepartment.text.toString().trim()
        val edition = binding.etEdition.text.toString().trim()

        if (firstname.isBlank() || lastname.isBlank()) {
            Snackbar.make(binding.root, "Veuillez remplir tous les champs obligatoires", Snackbar.LENGTH_LONG).show()
            return
        }

        val currentUser = sessionManager.getLoggedInUser() ?: return
        val client = SupabaseClient.clientOrNull ?: run {
            Snackbar.make(binding.root, "Service indisponible", Snackbar.LENGTH_LONG).show()
            return
        }

        binding.btnSaveProfile.isEnabled = false
        binding.btnSaveProfile.text = "Sauvegarde..."

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val newDisplayName = "$firstname $lastname"
                FirebaseUserRepository.updateUserField(currentUser.id, "display_name", newDisplayName)

                val requestId = currentMembershipRequestId
                if (!requestId.isNullOrBlank()) {
                    client.from("membership_requests")
                        .update(buildJsonObject {
                            put("firstname", firstname)
                            put("lastname", lastname)
                            put("postname", postname)
                            put("phone", phone)
                            put("address", address)
                            put("department", department)
                            put("edition", edition)
                        }) {
                            filter { eq("id", requestId) }
                        }
                }

                val updatedUser = currentUser.copy(displayName = newDisplayName)
                sessionManager.saveSession(updatedUser)

                if (isAdded && _binding != null) {
                    Snackbar.make(binding.root, "Profil mis à jour avec succès", Snackbar.LENGTH_SHORT).show()
                    findNavController().popBackStack()
                }
            } catch (e: Throwable) {
                Log.e("MemberProfileEdit", "Error saving profile: ${e.message}", e)
                if (isAdded && _binding != null) {
                    Snackbar.make(binding.root, "Erreur: ${e.localizedMessage}", Snackbar.LENGTH_LONG).show()
                }
            } finally {
                if (_binding != null) {
                    binding.btnSaveProfile.isEnabled = true
                    binding.btnSaveProfile.text = "Enregistrer les modifications"
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
