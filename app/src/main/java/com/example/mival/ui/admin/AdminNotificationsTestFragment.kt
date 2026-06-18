package com.example.mival.ui.admin

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.mival.R
import com.example.mival.databinding.FragmentAdminNotificationsTestBinding
import com.example.mival.utils.AppNotificationManager

/**
 * Fragment de test pour les notifications (Admin)
 * Permet de déclencher manuellement les notifications
 */
class AdminNotificationsTestFragment : Fragment() {

    private var _binding: FragmentAdminNotificationsTestBinding? = null
    private val binding get() = _binding!!
    private lateinit var notificationManager: AppNotificationManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdminNotificationsTestBinding.inflate(inflater, container, false)
        notificationManager = AppNotificationManager(requireContext())

        setupClickListeners()
        return binding.root
    }

    private fun setupClickListeners() {
        // Test message notification (WhatsApp style)
        binding.btnTestMessage.setOnClickListener {
            notificationManager.showMessageNotification(
                title = "Jean Njenge",
                message = "Salut ! Comment ça va ? 👋",
                sender = "Jean Njenge"
            )
            Toast.makeText(requireContext(), "Notification de message envoyée", Toast.LENGTH_SHORT).show()
        }

        // Test activity notification
        binding.btnTestActivity.setOnClickListener {
            notificationManager.showActivityNotification(
                title = "Nouvelle activité publiée",
                message = "📢 Conférence: Introduction à Supabase\nLe 20 mars à 18h00",
                isAdmin = true
            )
            Toast.makeText(requireContext(), "Notification d'activité envoyée", Toast.LENGTH_SHORT).show()
        }

        // Test event notification
        binding.btnTestEvent.setOnClickListener {
            notificationManager.showEventNotification(
                title = "Événement à venir",
                message = "🎉 Assemblée Générale MIVUKARDS\n25 Mars 2026 - 18h00",
                isAdmin = false
            )
            Toast.makeText(requireContext(), "Notification d'événement envoyée", Toast.LENGTH_SHORT).show()
        }

        // Test announcement (high priority)
        binding.btnTestAnnouncement.setOnClickListener {
            notificationManager.showAnnouncementNotification(
                title = "📋 Nouvelle demande d'adhésion",
                message = "Marie Pamba a soumis sa demande d'adhésion\nVous êtes administrateur, veuillez vérifier"
            )
            Toast.makeText(requireContext(), "Notification d'annonce envoyée", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

