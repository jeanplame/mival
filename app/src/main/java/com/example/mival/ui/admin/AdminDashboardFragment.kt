package com.example.mival.ui.admin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.mival.MainActivity
import com.example.mival.R
import com.example.mival.data.model.AuditAction
import com.example.mival.data.model.UserRole
import com.example.mival.data.repository.firebase.FirebaseAuditLogRepository
import com.example.mival.data.repository.firebase.FirebaseContactRepository
import com.example.mival.data.repository.firebase.FirebaseDocumentRepository
import com.example.mival.data.repository.firebase.FirebaseGalleryRepository
import com.example.mival.data.repository.firebase.FirebaseMembershipRepository
import com.example.mival.data.repository.firebase.FirebaseActivityRepository
import com.example.mival.data.repository.firebase.FirebaseEventRepository
import com.example.mival.data.repository.firebase.FirebaseStructureRepository
import com.example.mival.data.repository.firebase.FirebaseUserRepository
import com.example.mival.databinding.FragmentAdminDashboardBinding
import com.example.mival.utils.SessionManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class AdminDashboardFragment : Fragment() {

    private var _binding: FragmentAdminDashboardBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdminDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val sessionManager = SessionManager(requireContext())
        val user = sessionManager.getLoggedInUser()

        // Vérifier la session
        if (!sessionManager.isLoggedIn() || sessionManager.isSessionExpired() || user == null) {
            try { findNavController().navigate(R.id.nav_login) } catch (_: Exception) {}
            return
        }

        // Vérifier que c'est un admin
        if (user.role != UserRole.ADMIN) {
            Snackbar.make(binding.root, "Accès non autorisé", Snackbar.LENGTH_SHORT).show()
            try { findNavController().navigate(R.id.nav_home) } catch (_: Exception) {}
            return
        }

        // Afficher le message de bienvenue
        binding.tvWelcome.text = getString(R.string.admin_dashboard_welcome, user.displayName)

        // Charger les stats depuis Firebase (asynchrone)
        updateStats()

        // Configurer tous les clics
        setupCardClickListeners()
        setupLogout(sessionManager)
    }

    override fun onResume() {
        super.onResume()
        // Rafraîchir les stats à chaque retour au dashboard
        if (_binding != null && isAdded) {
            updateStats()
        }
    }

    private fun updateStats() {
        lifecycleScope.launch {
            try {
                // Adhésions en attente (depuis membership_requests)
                val pending = FirebaseMembershipRepository.getPendingMemberships().size

                // Vrais membres : utilisateurs avec rôle MEMBER dans la table users
                val members = FirebaseUserRepository.getUsersByRole(UserRole.MEMBER).size

                // Total de tous les utilisateurs enregistrés
                val allUsers = FirebaseUserRepository.getAllUsers()
                val totalUsers = allUsers.size

                val activities = FirebaseActivityRepository.getAllActivities().size
                val events = FirebaseEventRepository.getAllEvents().size
                val documents = FirebaseDocumentRepository.getAllDocuments().size
                val gallery = FirebaseGalleryRepository.getAllGalleryItems().size
                val team = FirebaseStructureRepository.getAllTeamMembers().size
                val unreadMessages = FirebaseContactRepository.getUnreadMessages().size

                if (isAdded && _binding != null) {
                    binding.tvStatPending.text = pending.toString()
                    binding.tvStatMembers.text = members.toString()
                    binding.tvStatActivities.text = activities.toString()
                    binding.tvStatEvents.text = events.toString()
                    binding.tvStatDocuments.text = documents.toString()
                    binding.tvStatGallery.text = gallery.toString()
                    binding.tvStatTeam.text = team.toString()
                    binding.tvStatTotalUsers.text = totalUsers.toString()

                    // Mettre à jour le compteur de messages de contact
                    if (unreadMessages > 0) {
                        binding.tvContactMessagesCount.text =
                            getString(R.string.admin_contact_messages_count, unreadMessages)
                    }
                }
            } catch (_: Exception) {}
        }
    }

    private fun setupCardClickListeners() {
        binding.cardManageMemberships.setOnClickListener { navigateSafe(R.id.action_dashboard_to_membership) }
        binding.cardManagePublications.setOnClickListener { navigateSafe(R.id.action_dashboard_to_manage_publications) }
        binding.cardPublishContent.setOnClickListener { navigateSafe(R.id.action_dashboard_to_publish) }
        binding.cardManageDocs.setOnClickListener { navigateSafe(R.id.action_dashboard_to_documents) }
        binding.cardViewLogs.setOnClickListener { navigateSafe(R.id.action_dashboard_to_logs) }
        binding.cardManageInfo.setOnClickListener { navigateSafe(R.id.action_dashboard_to_info) }
        binding.cardManageStructure.setOnClickListener { navigateSafe(R.id.action_dashboard_to_structure) }
        binding.cardManageGallery.setOnClickListener { navigateSafe(R.id.action_dashboard_to_gallery) }
        binding.cardSchools.setOnClickListener { navigateSafe(R.id.action_dashboard_to_schools) }

        // Messages de contact — ouvrir un dialog avec les messages
        binding.cardContactMessages.setOnClickListener {
            showContactMessagesDialog()
        }
    }

    private fun setupLogout(sessionManager: SessionManager) {
        binding.btnLogout.setOnClickListener {
            // Confirmation avant déconnexion
            MaterialAlertDialogBuilder(requireContext())
                .setTitle("Déconnexion")
                .setMessage("Êtes-vous sûr de vouloir vous déconnecter du tableau de bord administrateur ?")
                .setNegativeButton("Annuler", null)
                .setPositiveButton("Déconnecter") { _, _ ->
                    performLogout(sessionManager)
                }
                .show()
        }
    }

    private fun performLogout(sessionManager: SessionManager) {
        lifecycleScope.launch {
            FirebaseAuditLogRepository.logAction(
                userId = sessionManager.getLoggedInUser()?.id ?: "",
                userName = sessionManager.getLoggedInUser()?.displayName ?: "",
                action = AuditAction.LOGOUT,
                details = "Déconnexion depuis le tableau de bord"
            )
        }
        sessionManager.logout()

        // Mettre à jour la navigation dans MainActivity
        (activity as? MainActivity)?.updateNavigationForRole()
        activity?.invalidateOptionsMenu()

        Snackbar.make(binding.root, "Déconnexion réussie", Snackbar.LENGTH_SHORT).show()
        try {
            findNavController().navigate(R.id.nav_home, null,
                androidx.navigation.NavOptions.Builder()
                    .setPopUpTo(R.id.mobile_navigation, true)
                    .build()
            )
        } catch (_: Exception) {}
    }

    private fun navigateSafe(destinationId: Int) {
        try { findNavController().navigate(destinationId) }
        catch (e: Exception) { Snackbar.make(binding.root, "Navigation impossible", Snackbar.LENGTH_SHORT).show() }
    }

    private fun showContactMessagesDialog() {
        lifecycleScope.launch {
            try {
                val messages = FirebaseContactRepository.getAllMessages()
                if (!isAdded || _binding == null) return@launch

                if (messages.isEmpty()) {
                    Snackbar.make(binding.root, "Aucun message de contact", Snackbar.LENGTH_SHORT).show()
                    return@launch
                }

                val messageTexts = messages.map { msg ->
                    val readStatus = if (msg.isRead) "✓" else "●"
                    val date = java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", java.util.Locale.FRANCE)
                        .format(java.util.Date(msg.createdAt))
                    "$readStatus ${msg.name} — ${msg.subject}\n   ${msg.email} • $date"
                }.toTypedArray()

                MaterialAlertDialogBuilder(requireContext())
                    .setTitle("Messages de contact (${messages.size})")
                    .setItems(messageTexts) { _, which ->
                        val selected = messages[which]
                        // Marquer comme lu
                        lifecycleScope.launch {
                            FirebaseContactRepository.markAsRead(selected.id)
                        }
                        // Afficher le détail
                        MaterialAlertDialogBuilder(requireContext())
                            .setTitle(selected.subject)
                            .setMessage("De : ${selected.name}\nEmail : ${selected.email}\n\n${selected.message}")
                            .setPositiveButton("OK", null)
                            .show()
                    }
                    .setPositiveButton("Fermer", null)
                    .show()
            } catch (e: Exception) {
                if (isAdded && _binding != null) {
                    Snackbar.make(binding.root, "Erreur de chargement des messages", Snackbar.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}