package com.example.mival.ui.admin

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mival.R
import com.example.mival.data.model.School
import com.example.mival.data.repository.firebase.FirebaseSchoolRepository
import com.example.mival.databinding.FragmentAdminSchoolManagementBinding
import com.example.mival.utils.AdminAccessGuard
import com.example.mival.utils.SessionManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class AdminSchoolManagementFragment : Fragment() {

    private var _binding: FragmentAdminSchoolManagementBinding? = null
    private val binding get() = _binding!!
    private var adapter: SchoolAdapter? = null
    private var allSchools: List<School> = emptyList()
    private var searchQuery: String = ""
    private var searchJob: Job? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdminSchoolManagementBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        if (!AdminAccessGuard.checkAdminAccess(requireContext(), findNavController(), binding.root)) {
            return
        }

        setupRecyclerView()
        setupSearch()
        setupAddButton()
        loadSchools()
    }

    private fun setupRecyclerView() {
        val createdAdapter = SchoolAdapter(
            onEdit = { school -> showSchoolDialog(school) },
            onDelete = { school -> showDeleteConfirmDialog(school) }
        )
        adapter = createdAdapter

        binding.rvSchools.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = createdAdapter
        }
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
                    filterAndDisplaySchools()
                }
            }
        })
    }

    private fun setupAddButton() {
        binding.btnAddSchool.setOnClickListener {
            showSchoolDialog(null)
        }
    }

    private fun showSchoolDialog(school: School?) {
        val isEditing = school != null
        val title = if (isEditing) "Modifier l'école" else "Ajouter une école"

        val nameEditText = EditText(requireContext()).apply {
            hint = "Nom de l'école/faculté"
            setText(school?.name ?: "")
            setPadding(64, 32, 64, 32)
        }

        val descriptionEditText = EditText(requireContext()).apply {
            hint = "Description (optionnel)"
            setText(school?.description ?: "")
            setPadding(64, 32, 64, 32)
        }

        val container = android.widget.LinearLayout(requireContext()).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            addView(nameEditText, android.widget.LinearLayout.LayoutParams(
                android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
                android.widget.LinearLayout.LayoutParams.WRAP_CONTENT
            ))
            addView(descriptionEditText, android.widget.LinearLayout.LayoutParams(
                android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
                android.widget.LinearLayout.LayoutParams.WRAP_CONTENT
            ))
        }

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(title)
            .setView(container)
            .setPositiveButton(if (isEditing) "Modifier" else "Ajouter") { _, _ ->
                val name = nameEditText.text.toString().trim()
                val description = descriptionEditText.text.toString().trim()

                if (name.isBlank()) {
                    Snackbar.make(binding.root, "Le nom est obligatoire", Snackbar.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                if (isEditing && school != null) {
                    updateSchool(school.id, name, description)
                } else {
                    addSchool(name, description)
                }
            }
            .setNegativeButton("Annuler", null)
            .show()
    }

    private fun addSchool(name: String, description: String) {
        val sessionManager = SessionManager(requireContext())
        val admin = sessionManager.getLoggedInUser()

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val school = School(
                    name = name,
                    description = description,
                    createdBy = admin?.displayName ?: "Admin"
                )
                FirebaseSchoolRepository.addSchool(school, admin?.displayName ?: "Admin")
                Snackbar.make(binding.root, "École ajoutée avec succès", Snackbar.LENGTH_SHORT).show()
                loadSchools()
            } catch (e: Exception) {
                Snackbar.make(binding.root, "Erreur: ${e.message}", Snackbar.LENGTH_LONG).show()
            }
        }
    }

    private fun updateSchool(id: String, name: String, description: String) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val success = FirebaseSchoolRepository.updateSchool(id, name, description)
                if (success) {
                    Snackbar.make(binding.root, "École modifiée avec succès", Snackbar.LENGTH_SHORT).show()
                    loadSchools()
                } else {
                    Snackbar.make(binding.root, "Erreur lors de la modification", Snackbar.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Snackbar.make(binding.root, "Erreur: ${e.message}", Snackbar.LENGTH_LONG).show()
            }
        }
    }

    private fun showDeleteConfirmDialog(school: School) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Supprimer l'école")
            .setMessage("Voulez-vous vraiment supprimer définitivement ${school.name} ? Cette action est irréversible.")
            .setPositiveButton("Supprimer") { _, _ -> deleteSchool(school) }
            .setNegativeButton("Annuler", null)
            .show()
    }

    private fun deleteSchool(school: School) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val success = FirebaseSchoolRepository.deleteSchool(school.id)
                if (success) {
                    Snackbar.make(binding.root, "École supprimée avec succès", Snackbar.LENGTH_SHORT).show()
                    loadSchools()
                } else {
                    Snackbar.make(binding.root, "Erreur lors de la suppression", Snackbar.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Snackbar.make(binding.root, "Erreur: ${e.message}", Snackbar.LENGTH_LONG).show()
            }
        }
    }

    private fun filterAndDisplaySchools() {
        val filtered = if (searchQuery.isBlank()) allSchools else {
            val q = searchQuery.lowercase()
            allSchools.filter { it.name.lowercase().contains(q) || it.description.lowercase().contains(q) }
        }
        adapter?.submitList(filtered)
        binding.tvEmpty.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun loadSchools() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                allSchools = FirebaseSchoolRepository.getAllSchools()
                filterAndDisplaySchools()
            } catch (e: Exception) {
                if (isAdded) Snackbar.make(binding.root, "Erreur réseau", Snackbar.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        searchJob?.cancel()
        binding.rvSchools.adapter = null
        adapter = null
        _binding = null
    }
}

