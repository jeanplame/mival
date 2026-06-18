package com.example.mival.ui.membership

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import coil.load
import coil.transform.CircleCropTransformation
import com.example.mival.R
import com.example.mival.data.model.MembershipAdherenceStatus
import com.example.mival.data.model.MembershipRequest
import com.example.mival.data.model.MembershipStatus
import com.example.mival.data.model.UserRole
import com.example.mival.databinding.FragmentMembershipBinding
import com.example.mival.utils.SessionManager
import com.google.android.material.snackbar.Snackbar

class MembershipFragment : Fragment() {

    private var _binding: FragmentMembershipBinding? = null
    private val binding get() = _binding!!
    private lateinit var sessionManager: SessionManager
    private val viewModel: MembershipViewModel by viewModels()
    
    private var hasNavigatedToMemberSpace = false

    // Launchers pour les fichiers
    private val photoPicker = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let { handlePhotoSelection(it) }
    }

    private val documentPicker = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let { handleDocumentSelection(it) }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMembershipBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sessionManager = SessionManager(requireContext())
        val role = sessionManager.getCurrentRole()
        val currentUser = sessionManager.getLoggedInUser()

        if (role == UserRole.ADMIN) {
            navigateToAdmin()
            return
        }

        if (!sessionManager.isLoggedIn()) {
            setupVisitorMode()
            return
        }

        if (currentUser != null) {
            handleMembershipStatus(currentUser.membershipStatus, currentUser.id)
        }
    }

    private fun handleMembershipStatus(status: MembershipAdherenceStatus, userId: String) {
        when (status) {
            MembershipAdherenceStatus.NOT_SUBMITTED -> {
                setupFormSubmission()
                observeViewModel()
                viewModel.getMembershipRequestByUserId(userId)
            }
            MembershipAdherenceStatus.PENDING -> {
                setupStatusDisplay("⏳ Demande en attente", 
                    "Votre demande est en cours d'évaluation. Vous recevrez une notification après validation.")
                observeViewModel()
                viewModel.getMembershipRequestByUserId(userId)
            }
            MembershipAdherenceStatus.ACCEPTED -> setupMemberSpace()
            MembershipAdherenceStatus.REJECTED -> {
                setupFormSubmission() // Autoriser à soumettre à nouveau
                observeViewModel()
                viewModel.getMembershipRequestByUserId(userId)
            }
        }
    }

    private fun observeViewModel() {
        viewModel.membershipRequest.observe(viewLifecycleOwner) { request ->
            if (request != null && request.status != MembershipStatus.REJECTED) {
                setupStatusDisplay(request)
            }
        }

        viewModel.photoUrl.observe(viewLifecycleOwner) { url ->
            if (url != null) {
                binding.ivPhotoPreview.load(url) {
                    crossfade(true)
                    transformations(CircleCropTransformation())
                }
                binding.tvPhotoStatus.text = "✅ Photo prête"
                binding.tvPhotoStatus.setTextColor(requireContext().getColor(android.R.color.holo_green_dark))
            }
        }

        viewModel.documentUrl.observe(viewLifecycleOwner) { url ->
            if (url != null) {
                binding.tvDocumentStatus.text = "✅ Document prêt"
                binding.tvDocumentStatus.setTextColor(requireContext().getColor(android.R.color.holo_green_dark))
                binding.ivDocIcon.setImageResource(R.drawable.ic_document)
            }
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            binding.btnSubmit.isEnabled = !loading
            binding.btnUploadPhoto.isEnabled = !loading
            binding.btnUploadDocument.isEnabled = !loading
        }

        viewModel.requestSubmitted.observe(viewLifecycleOwner) { submitted ->
            if (submitted) {
                Snackbar.make(binding.root, "Demande envoyée avec succès !", Snackbar.LENGTH_LONG).show()
                val user = sessionManager.getLoggedInUser()
                if (user != null) handleMembershipStatus(MembershipAdherenceStatus.PENDING, user.id)
            }
        }

        viewModel.errorMessage.observe(viewLifecycleOwner) { error ->
            if (error != null) Snackbar.make(binding.root, error, Snackbar.LENGTH_LONG).show()
        }
    }

    private fun setupFormSubmission() {
        binding.formFields.visibility = View.VISIBLE
        binding.btnSubmit.visibility = View.VISIBLE
        binding.tvMembershipStatus.visibility = View.GONE
        binding.tvStatusMessage.visibility = View.GONE

        val user = sessionManager.getLoggedInUser()
        binding.etEmail.setText(user?.email)
        binding.etLastname.setText(user?.displayName)

        // Charger les écoles
        viewModel.loadSchools()
        viewModel.schools.observe(viewLifecycleOwner) { schools ->
            val schoolNames = schools.map { it.name }
            val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, schoolNames)
            binding.etSchool.setAdapter(adapter)
        }

        binding.btnUploadPhoto.setOnClickListener {
            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }

        binding.btnUploadDocument.setOnClickListener {
            documentPicker.launch("*/*") // Accepter PDF et Images
        }

        binding.btnSubmit.setOnClickListener {
            validateAndSubmit()
        }
    }

    private fun handlePhotoSelection(uri: Uri) {
        val user = sessionManager.getLoggedInUser() ?: return
        try {
            val bytes = requireContext().contentResolver.openInputStream(uri)?.readBytes()
            if (bytes != null) {
                binding.tvPhotoStatus.text = "Chargement photo..."
                viewModel.uploadPhoto(user.id, bytes)
            }
        } catch (e: Exception) {
            Snackbar.make(binding.root, "Erreur lecture photo", Snackbar.LENGTH_SHORT).show()
        }
    }

    private fun handleDocumentSelection(uri: Uri) {
        val user = sessionManager.getLoggedInUser() ?: return
        try {
            val bytes = requireContext().contentResolver.openInputStream(uri)?.readBytes()
            if (bytes != null) {
                binding.tvDocumentStatus.text = "Chargement document..."
                viewModel.uploadDocument(user.id, bytes, uri.lastPathSegment ?: "document.pdf")
            }
        } catch (e: Exception) {
            Snackbar.make(binding.root, "Erreur lecture document", Snackbar.LENGTH_SHORT).show()
        }
    }

    private fun validateAndSubmit() {
        val lastname = binding.etLastname.text.toString().trim()
        val firstname = binding.etFirstname.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val userId = sessionManager.getLoggedInUser()?.id ?: ""

        if (lastname.isBlank() || firstname.isBlank() || email.isBlank()) {
            Snackbar.make(binding.root, "Veuillez remplir les champs obligatoires", Snackbar.LENGTH_SHORT).show()
            return
        }

        if (viewModel.photoUrl.value == null) {
            Snackbar.make(binding.root, "La photo d'identité est obligatoire", Snackbar.LENGTH_SHORT).show()
            return
        }

        if (viewModel.documentUrl.value == null) {
            Snackbar.make(binding.root, "Le relevé de côtes est obligatoire", Snackbar.LENGTH_SHORT).show()
            return
        }

        val gender = if (binding.rbMale.isChecked) "Masculin" else if (binding.rbFemale.isChecked) "Féminin" else ""
        if (gender.isEmpty()) {
            Snackbar.make(binding.root, "Veuillez sélectionner votre sexe", Snackbar.LENGTH_SHORT).show()
            return
        }

        val school = binding.etSchool.text.toString().trim()
        if (school.isEmpty()) {
            Snackbar.make(binding.root, "Veuillez sélectionner une faculté ou école", Snackbar.LENGTH_SHORT).show()
            return
        }

        if (!binding.cbStatutes.isChecked || !binding.cbRoi.isChecked) {
            Snackbar.make(binding.root, "Veuillez accepter les conditions", Snackbar.LENGTH_SHORT).show()
            return
        }

        val request = MembershipRequest(
            userId = userId,
            lastname = lastname,
            postname = binding.etPostname.text.toString().trim(),
            firstname = firstname,
            gender = gender,
            department = binding.etSchool.text.toString().trim(),
            edition = binding.etEdition.text.toString().trim(),
            address = binding.etAddress.text.toString().trim(),
            phone = binding.etPhone.text.toString().trim(),
            email = email,
            photoUrl = viewModel.photoUrl.value ?: "",
            documentUrl = viewModel.documentUrl.value ?: "",
            acceptedStatutes = true,
            acceptedROI = true,
            acceptedValues = true
        )

        viewModel.submitMembershipRequest(request)
    }

    private fun setupStatusDisplay(title: String, message: String) {
        binding.formFields.visibility = View.GONE
        binding.btnSubmit.visibility = View.GONE
        binding.tvMembershipStatus.visibility = View.VISIBLE
        binding.tvStatusMessage.visibility = View.VISIBLE
        binding.tvMembershipStatus.text = title
        binding.tvStatusMessage.text = message
    }

    private fun setupStatusDisplay(request: MembershipRequest) {
        val title = when(request.status) {
            MembershipStatus.PENDING -> "⏳ Demande en attente"
            MembershipStatus.ACCEPTED -> "✅ Demande approuvée"
            MembershipStatus.REJECTED -> "❌ Demande rejetée"
        }
        val message = if (request.status == MembershipStatus.REJECTED) {
            "Commentaire admin : ${request.adminComment}"
        } else {
            "Votre dossier est complet et en cours d'étude."
        }
        setupStatusDisplay(title, message)
    }

    private fun setupMemberSpace() {
        if (hasNavigatedToMemberSpace) return
        findNavController().navigate(R.id.action_membership_to_member_dashboard, null, 
            NavOptions.Builder().setPopUpTo(R.id.nav_membership, true).build())
        hasNavigatedToMemberSpace = true
    }

    private fun navigateToAdmin() {
        findNavController().navigate(R.id.nav_admin_membership, null, 
            NavOptions.Builder().setPopUpTo(R.id.nav_membership, true).build())
    }

    private fun setupVisitorMode() {
        binding.btnSubmit.isEnabled = false
        binding.btnSubmit.text = "Connectez-vous pour adhérer"
        binding.btnSubmit.setOnClickListener {
            findNavController().navigate(R.id.nav_login)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
