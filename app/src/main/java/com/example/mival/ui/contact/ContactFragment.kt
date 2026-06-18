package com.example.mival.ui.contact

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.mival.R
import com.example.mival.databinding.FragmentContactBinding
import com.google.android.material.snackbar.Snackbar

class ContactFragment : Fragment() {

    private var _binding: FragmentContactBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ContactViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentContactBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupContactForm()
        observeOrganizationInfo()
        observeSendState()
    }

    private fun observeOrganizationInfo() {
        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressContactInfo.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        viewModel.organizationInfo.observe(viewLifecycleOwner) { org ->
            if (org != null && _binding != null) {
                if (org.name.isNotBlank()) {
                    binding.tvContactOrgName.text = org.name
                    binding.tvContactOrgName.visibility = View.VISIBLE
                }
                if (org.email.isNotBlank()) {
                    binding.tvContactEmail.text = org.email
                }
                if (org.phone.isNotBlank()) {
                    binding.tvContactPhone.text = org.phone
                }
                if (org.address.isNotBlank()) {
                    binding.tvContactAddress.text = org.address
                    binding.tvContactAddress.visibility = View.VISIBLE
                }
                if (org.website.isNotBlank()) {
                    binding.tvContactWebsite.text = org.website
                    binding.tvContactWebsite.visibility = View.VISIBLE
                }
            }
        }
    }

    private fun observeSendState() {
        viewModel.isSending.observe(viewLifecycleOwner) { isSending ->
            if (_binding == null) return@observe
            binding.btnSend.isEnabled = !isSending
            binding.btnSend.text = if (isSending)
                getString(R.string.contact_sending)
            else
                getString(R.string.contact_send)
        }

        viewModel.messageSent.observe(viewLifecycleOwner) { sent ->
            if (sent == null || _binding == null) return@observe
            if (sent) {
                Snackbar.make(binding.root, getString(R.string.contact_success), Snackbar.LENGTH_LONG).show()
                binding.etContactName.text?.clear()
                binding.etContactEmail.text?.clear()
                binding.etContactSubject.text?.clear()
                binding.etContactMessage.text?.clear()
            } else {
                Snackbar.make(binding.root, getString(R.string.contact_error), Snackbar.LENGTH_LONG).show()
            }
            viewModel.clearMessageSentFlag()
        }

        viewModel.errorMessage.observe(viewLifecycleOwner) { error ->
            if (!error.isNullOrBlank() && _binding != null) {
                Snackbar.make(binding.root, error, Snackbar.LENGTH_LONG).show()
                viewModel.clearError()
            }
        }
    }

    private fun setupContactForm() {
        binding.btnSend.setOnClickListener {
            val name = binding.etContactName.text.toString().trim()
            val email = binding.etContactEmail.text.toString().trim()
            val subject = binding.etContactSubject.text.toString().trim()
            val message = binding.etContactMessage.text.toString().trim()

            if (name.isBlank() || email.isBlank() || subject.isBlank() || message.isBlank()) {
                Snackbar.make(binding.root, getString(R.string.contact_fill_all_fields), Snackbar.LENGTH_LONG).show()
                return@setOnClickListener
            }

            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                Snackbar.make(binding.root, getString(R.string.contact_invalid_email), Snackbar.LENGTH_LONG).show()
                return@setOnClickListener
            }

            viewModel.sendContactMessage(name, email, subject, message)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
