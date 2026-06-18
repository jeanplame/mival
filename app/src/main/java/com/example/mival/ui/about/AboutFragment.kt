package com.example.mival.ui.about

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.mival.data.repository.firebase.FirebaseOrganizationRepository
import com.example.mival.databinding.FragmentAboutBinding
import kotlinx.coroutines.launch

class AboutFragment : Fragment() {

    private var _binding: FragmentAboutBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAboutBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        loadOrganizationInfo()
    }

    private fun loadOrganizationInfo() {
        lifecycleScope.launch {
            try {
                val info = FirebaseOrganizationRepository.getOrganizationInfo()
                if (isAdded && _binding != null) {
                    // Mettre à jour les champs uniquement si les données ne sont pas vides
                    if (info.mission.isNotBlank()) {
                        binding.tvMission.text = info.mission
                    }
                    if (info.vision.isNotBlank()) {
                        binding.tvVision.text = info.vision
                    }
                    if (info.objectives.isNotBlank()) {
                        binding.tvObjectives.text = info.objectives
                    }
                    if (info.address.isNotBlank()) {
                        binding.tvAddress.text = info.address
                    }
                    if (info.email.isNotBlank()) {
                        binding.tvEmail.text = info.email
                    }
                    if (info.phone.isNotBlank()) {
                        binding.tvPhone.text = info.phone
                    }
                }
            } catch (e: Exception) {
                Log.e("AboutFragment", "Erreur chargement info: ${e.message}")
                // En cas d'erreur, on garde le texte statique du layout
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

