package com.example.mival.ui.settings

import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment
import com.example.mival.R
import com.example.mival.databinding.FragmentSettingsBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    private lateinit var prefs: SharedPreferences

    companion object {
        private const val PREFS_NAME = "mival_settings"
        private const val KEY_DARK_THEME = "dark_theme"
        private const val KEY_NOTIFICATIONS = "notifications_enabled"
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        prefs = requireContext().getSharedPreferences(PREFS_NAME, 0)

        setupSwitches()
        setupClickListeners()
        setupVersionInfo()
    }

    private fun setupSwitches() {
        // Thème sombre
        val isDark = prefs.getBoolean(KEY_DARK_THEME, false)
        binding.swDarkTheme.isChecked = isDark
        binding.swDarkTheme.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean(KEY_DARK_THEME, isChecked).apply()
            AppCompatDelegate.setDefaultNightMode(
                if (isChecked) AppCompatDelegate.MODE_NIGHT_YES
                else AppCompatDelegate.MODE_NIGHT_NO
            )
        }

        // Notifications
        val notifEnabled = prefs.getBoolean(KEY_NOTIFICATIONS, true)
        binding.swNotifications.isChecked = notifEnabled
        binding.swNotifications.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean(KEY_NOTIFICATIONS, isChecked).apply()
            Snackbar.make(
                binding.root,
                if (isChecked) getString(R.string.settings_notifications_enabled)
                else getString(R.string.settings_notifications_disabled),
                Snackbar.LENGTH_SHORT
            ).show()
        }
    }

    private fun setupClickListeners() {
        binding.cardPrivacyPolicy.setOnClickListener {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle(getString(R.string.settings_privacy_policy))
                .setMessage(
                    "MIVUKARDS ALUMNI respecte votre vie privée.\n\n" +
                    "• Vos données personnelles sont stockées de manière sécurisée.\n" +
                    "• Aucune donnée n'est partagée avec des tiers sans votre consentement.\n" +
                    "• Vous pouvez demander la suppression de vos données à tout moment.\n\n" +
                    "Pour toute question, contactez-nous à : contact@mivukards-alumni.org"
                )
                .setPositiveButton(getString(R.string.confirm)) { d, _ -> d.dismiss() }
                .show()
        }

        binding.cardTerms.setOnClickListener {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle(getString(R.string.settings_terms))
                .setMessage(
                    "En utilisant l'application MIVUKARDS ALUMNI, vous acceptez les conditions suivantes :\n\n" +
                    "• L'application est destinée aux membres et sympathisants de l'association.\n" +
                    "• Le contenu publié doit respecter les valeurs de l'association.\n" +
                    "• L'administration se réserve le droit de modérer les comptes.\n" +
                    "• Les données collectées sont utilisées exclusivement pour le fonctionnement de l'association."
                )
                .setPositiveButton(getString(R.string.confirm)) { d, _ -> d.dismiss() }
                .show()
        }

        binding.cardAbout.setOnClickListener {
            val version = getAppVersion()
            MaterialAlertDialogBuilder(requireContext())
                .setTitle(getString(R.string.settings_about))
                .setMessage(getString(R.string.settings_about_dialog_message, version))
                .setPositiveButton(getString(R.string.confirm)) { d, _ -> d.dismiss() }
                .show()
        }
    }

    private fun setupVersionInfo() {
        binding.tvVersion.text = getString(R.string.settings_version, getAppVersion())
    }

    private fun getAppVersion(): String {
        return try {
            val pInfo = requireContext().packageManager.getPackageInfo(requireContext().packageName, 0)
            pInfo.versionName ?: "1.0"
        } catch (_: Exception) {
            "1.0"
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}