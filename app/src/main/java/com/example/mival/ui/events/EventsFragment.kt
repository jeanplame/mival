package com.example.mival.ui.events

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mival.R
import com.example.mival.databinding.FragmentEventsBinding
import com.example.mival.ui.adapter.EventAdapter

class EventsFragment : Fragment() {

    private var _binding: FragmentEventsBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: EventsViewModel
    private lateinit var adapter: EventAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEventsBinding.inflate(inflater, container, false)
        viewModel = ViewModelProvider(this)[EventsViewModel::class.java]

        setupRecyclerView()
        observeData()

        return binding.root
    }

    private fun setupRecyclerView() {
        adapter = EventAdapter { event ->
            try {
                findNavController().navigate(
                    R.id.nav_event_detail,
                    bundleOf("eventId" to event.id)
                )
            } catch (_: Exception) { }
        }
        binding.rvEvents.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@EventsFragment.adapter
        }
    }

    private fun observeData() {
        viewModel.allEvents.observe(viewLifecycleOwner) { events ->
            adapter.submitList(events)
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            // Optionnel: progressBar
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}