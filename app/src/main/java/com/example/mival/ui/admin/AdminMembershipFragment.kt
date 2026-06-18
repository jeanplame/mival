package com.example.mival.ui.admin

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import coil.load
import coil.transform.CircleCropTransformation
import com.example.mival.R
import com.example.mival.data.model.AuditAction
import com.example.mival.data.model.MembershipRequest
import com.example.mival.data.model.MembershipStatus
import com.example.mival.data.repository.firebase.FirebaseAuditLogRepository
import com.example.mival.data.repository.firebase.FirebaseMembershipRepository
import com.example.mival.databinding.FragmentAdminMembershipBinding
import com.example.mival.utils.AdminAccessGuard
import com.example.mival.utils.SessionManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.tabs.TabLayout
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AdminMembershipFragment : Fragment() {

    private var _binding: FragmentAdminMembershipBinding? = null
    private val binding get() = _binding!!
    private var adapter: MembershipAdapter? = null
    private var currentFilter = MembershipStatus.PENDING
    private var allMemberships: List<MembershipRequest> = emptyList()
    private var searchQuery: String = ""
    private var searchJob: Job? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdminMembershipBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        if (!AdminAccessGuard.checkAdminAccess(requireContext(), findNavController(), binding.root)) {
            return
        }

        setupTabs()
        setupRecyclerView()
        setupSearch()
        loadMemberships()
    }

    private fun setupTabs() {
        binding.tabLayout.removeAllTabs()
        binding.tabLayout.addTab(binding.tabLayout.newTab().setText(R.string.admin_tab_pending))
        binding.tabLayout.addTab(binding.tabLayout.newTab().setText(R.string.admin_tab_approved))
        binding.tabLayout.addTab(binding.tabLayout.newTab().setText(R.string.admin_tab_rejected))

        binding.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                currentFilter = when (tab?.position) {
                    0 -> MembershipStatus.PENDING
                    1 -> MembershipStatus.ACCEPTED
                    2 -> MembershipStatus.REJECTED
                    else -> MembershipStatus.PENDING
                }
                loadMemberships()
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
    }

    private fun setupRecyclerView() {
        val createdAdapter = MembershipAdapter(
            currentFilter = currentFilter,
            onApprove = { membershipId -> showCommentDialog(membershipId, isApproval = true) },
            onReject = { membershipId -> showCommentDialog(membershipId, isApproval = false) },
            onDelete = { request -> showDeleteConfirmDialog(request) },
            onViewDocument = { url -> openViewer(url) },
            onItemClick = { request -> showMembershipDetailDialog(request) }
        )
        adapter = createdAdapter

        binding.rvMembershipRequests.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = createdAdapter
        }
    }

    private fun openViewer(url: String?) {
        val safeUrl = url ?: ""
        if (safeUrl.isNotBlank()) {
            try {
                findNavController().navigate(
                    R.id.action_admin_membership_to_viewer,
                    bundleOf("url" to safeUrl)
                )
            } catch (e: Exception) {
                Snackbar.make(binding.root, "Erreur lors de l'ouverture du document", Snackbar.LENGTH_SHORT).show()
            }
        } else {
            Snackbar.make(binding.root, "Aucun document disponible", Snackbar.LENGTH_SHORT).show()
        }
    }

    private fun showCommentDialog(membershipId: String, isApproval: Boolean) {
        val editText = EditText(requireContext()).apply {
            hint = if (isApproval) "Félicitations ou instructions..." else "Raison du refus (obligatoire)..."
            setPadding(64, 32, 64, 32)
        }

        val title = if (isApproval) R.string.admin_confirm_approve else R.string.admin_confirm_reject

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(title)
            .setView(editText)
            .setPositiveButton(R.string.confirm) { _, _ ->
                val comment = editText.text.toString().trim()
                if (!isApproval && comment.isBlank()) {
                    Snackbar.make(binding.root, "Le motif du refus est obligatoire", Snackbar.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                if (isApproval) approveMembership(membershipId, comment) else rejectMembership(membershipId, comment)
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun showDeleteConfirmDialog(request: MembershipRequest) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Supprimer le membre")
            .setMessage("Voulez-vous vraiment supprimer définitivement ${request.firstname} ${request.lastname} ? Cette action est irréversible.")
            .setPositiveButton("Supprimer") { _, _ -> deleteMembership(request) }
            .setNegativeButton("Annuler", null)
            .show()
    }

    private fun deleteMembership(request: MembershipRequest) {
        val sessionManager = SessionManager(requireContext())
        val admin = sessionManager.getLoggedInUser()

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                FirebaseMembershipRepository.deleteMembership(request.id, request.userId)
                
                FirebaseAuditLogRepository.logAction(
                    userId = admin?.id ?: "",
                    userName = admin?.displayName ?: "Admin",
                    action = AuditAction.MEMBERSHIP_REJECTED, // Utilisation d'une action existante ou en créer une nouvelle
                    details = "Adhésion supprimée: ${request.firstname} ${request.lastname}"
                )
                
                if (isAdded) {
                    Snackbar.make(binding.root, "Membre supprimé avec succès", Snackbar.LENGTH_SHORT).show()
                    loadMemberships()
                }
            } catch (e: Exception) {
                if (isAdded) Snackbar.make(binding.root, "Erreur: ${e.message}", Snackbar.LENGTH_LONG).show()
            }
        }
    }

    private fun approveMembership(membershipId: String, comment: String) {
        val sessionManager = SessionManager(requireContext())
        val admin = sessionManager.getLoggedInUser()

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val membership = FirebaseMembershipRepository.getMembershipById(membershipId)
                if (membership != null) {
                    FirebaseMembershipRepository.approveMembership(
                        request = membership,
                        comment = comment,
                        reviewerName = admin?.displayName ?: "Admin"
                    )
                    
                    FirebaseAuditLogRepository.logAction(
                        userId = admin?.id ?: "",
                        userName = admin?.displayName ?: "Admin",
                        action = AuditAction.MEMBERSHIP_APPROVED,
                        details = "Adhésion approuvée: ${membership.firstname} ${membership.lastname}"
                    )
                    if (isAdded) {
                        Snackbar.make(binding.root, R.string.admin_membership_approved, Snackbar.LENGTH_SHORT).show()
                        loadMemberships()
                    }
                }
            } catch (e: Exception) {
                if (isAdded) Snackbar.make(binding.root, "Erreur: ${e.message}", Snackbar.LENGTH_LONG).show()
            }
        }
    }

    private fun rejectMembership(membershipId: String, comment: String) {
        val sessionManager = SessionManager(requireContext())
        val admin = sessionManager.getLoggedInUser()

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val membership = FirebaseMembershipRepository.getMembershipById(membershipId)
                FirebaseMembershipRepository.rejectMembership(
                    id = membershipId,
                    userId = membership?.userId ?: "",
                    comment = comment,
                    reviewerName = admin?.displayName ?: "Admin"
                )
                
                FirebaseAuditLogRepository.logAction(
                    userId = admin?.id ?: "",
                    userName = admin?.displayName ?: "Admin",
                    action = AuditAction.MEMBERSHIP_REJECTED,
                    details = "Adhésion refusée: ${membership?.firstname} ${membership?.lastname}"
                )
                if (isAdded) {
                    Snackbar.make(binding.root, R.string.admin_membership_rejected, Snackbar.LENGTH_SHORT).show()
                    loadMemberships()
                }
            } catch (e: Exception) {
                if (isAdded) Snackbar.make(binding.root, "Erreur: ${e.message}", Snackbar.LENGTH_LONG).show()
            }
        }
    }

    private fun showMembershipDetailDialog(request: MembershipRequest) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_membership_detail, null)
        val dateFormat = SimpleDateFormat("dd/MM/yyyy 'à' HH:mm", Locale.FRANCE)

        // On pré-crée le dialogue pour pouvoir le fermer dans les click listeners
        val builder = MaterialAlertDialogBuilder(requireContext(), R.style.ThemeOverlay_Mival_Dialog_Centered)
            .setView(dialogView)
            .setNegativeButton("Fermer", null)

        if (request.status == MembershipStatus.PENDING) {
            builder.setPositiveButton("Approuver") { _, _ -> showCommentDialog(request.id, true) }
            builder.setNeutralButton("Refuser") { _, _ -> showCommentDialog(request.id, false) }
        }

        val dialog = builder.create()

        // Binding des données
        dialogView.findViewById<android.widget.TextView>(R.id.tv_detail_fullname)?.text = 
            "${request.lastname} ${request.postname} ${request.firstname}".trim()
        
        val photoView = dialogView.findViewById<com.google.android.material.imageview.ShapeableImageView>(R.id.iv_detail_photo)
        photoView?.load(request.photoUrl) {
            crossfade(true)
            placeholder(R.drawable.ic_person)
            transformations(CircleCropTransformation())
        }
        
        // IMPORTANT : Fermer le dialogue avant d'ouvrir le visualiseur
        photoView?.setOnClickListener { 
            dialog.dismiss()
            openViewer(request.photoUrl) 
        }

        val chipStatus = dialogView.findViewById<com.google.android.material.chip.Chip>(R.id.chip_detail_status)
        chipStatus?.text = when(request.status) {
            MembershipStatus.PENDING -> "⏳ EN ATTENTE"
            MembershipStatus.ACCEPTED -> "✅ APPROUVÉ"
            MembershipStatus.REJECTED -> "❌ REFUSÉ"
        }

        // Info cards
        dialogView.findViewById<android.widget.TextView>(R.id.tv_detail_gender)?.text = "Sexe : ${request.gender}"
        dialogView.findViewById<android.widget.TextView>(R.id.tv_detail_birthdate)?.text = "Département : ${request.department}"
        dialogView.findViewById<android.widget.TextView>(R.id.tv_detail_profession)?.text = "Promotion : ${request.edition}"
        
        dialogView.findViewById<android.widget.TextView>(R.id.tv_detail_email)?.text = request.email
        dialogView.findViewById<android.widget.TextView>(R.id.tv_detail_phone)?.text = request.phone
        dialogView.findViewById<android.widget.TextView>(R.id.tv_detail_address)?.text = request.address

        // Boutons de documents : Fermer le dialogue avant d'ouvrir le visualiseur
        dialogView.findViewById<View>(R.id.btn_detail_view_photo)?.setOnClickListener { 
            dialog.dismiss()
            openViewer(request.photoUrl) 
        }
        dialogView.findViewById<View>(R.id.btn_detail_view_doc)?.setOnClickListener { 
            dialog.dismiss()
            openViewer(request.documentUrl) 
        }

        // Engagements
        dialogView.findViewById<android.widget.TextView>(R.id.tv_detail_statutes)?.text = if (request.acceptedStatutes) "✓ Statuts acceptés" else "✗ Statuts refusés"
        dialogView.findViewById<android.widget.TextView>(R.id.tv_detail_roi)?.text = if (request.acceptedROI) "✓ ROI accepté" else "✗ ROI refusé"
        dialogView.findViewById<android.widget.TextView>(R.id.tv_detail_values)?.text = if (request.acceptedValues) "✓ Valeurs acceptées" else "✗ Valeurs refusées"

        dialogView.findViewById<android.widget.TextView>(R.id.tv_detail_submitted_at)?.text = 
            "Soumise le : ${dateFormat.format(Date(request.createdAt))}"

        // Status spécifique
        if (request.status == MembershipStatus.REJECTED) {
            dialogView.findViewById<View>(R.id.card_admin_comment)?.visibility = View.VISIBLE
            dialogView.findViewById<android.widget.TextView>(R.id.tv_detail_admin_comment)?.text = request.adminComment
        }

        dialog.show()
    }

    private fun setupSearch() {
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                        searchJob?.cancel()
                                searchJob = viewLifecycleOwner.lifecycleScope.launch {
                    delay(300)
                    searchQuery = s?.toString()?.trim() ?: ""
                    filterAndDisplayMemberships()
                }
            }
        })
    }

    private fun filterAndDisplayMemberships() {
        val filtered = if (searchQuery.isBlank()) allMemberships else {
            val q = searchQuery.lowercase()
            allMemberships.filter { it.firstname.lowercase().contains(q) || it.lastname.lowercase().contains(q) || it.email.lowercase().contains(q) }
        }
        adapter?.submitList(filtered)
        binding.tvEmpty.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun loadMemberships() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val memberships = when (currentFilter) {
                    MembershipStatus.PENDING -> FirebaseMembershipRepository.getPendingMemberships()
                    else -> FirebaseMembershipRepository.getAllMemberships().filter { it.status == currentFilter }
                }
                allMemberships = memberships
                filterAndDisplayMemberships()
            } catch (e: Exception) {
                if (isAdded) Snackbar.make(binding.root, "Erreur réseau", Snackbar.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        searchJob?.cancel()
        // Detach adapter to avoid leaks / NPEs from async callbacks
        binding.rvMembershipRequests.adapter = null
        adapter = null
        _binding = null
    }
}
