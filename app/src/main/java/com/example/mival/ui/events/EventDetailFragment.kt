package com.example.mival.ui.events

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import coil.load
import com.example.mival.R
import com.example.mival.data.repository.firebase.FirebaseEventRepository
import com.example.mival.databinding.FragmentEventDetailBinding
import kotlinx.coroutines.launch

class EventDetailFragment : Fragment() {

    private var _binding: FragmentEventDetailBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEventDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val eventId = arguments?.getString("eventId") ?: ""

        lifecycleScope.launch {
            val event = FirebaseEventRepository.getEventById(eventId)

            if (event != null && isAdded) {
                binding.apply {
                    tvDetailTitle.text = event.title
                    tvDetailDate.text = event.date
                    tvDetailLocation.text = event.location
                    tvDetailDescription.text = event.description

                    // Charger la première image si disponible
                    val firstPhoto = event.photoUrls.firstOrNull()
                    if (!firstPhoto.isNullOrBlank()) {
                        detailImage.load(firstPhoto) {
                            crossfade(true)
                            error(R.drawable.ic_event)
                        }
                    }

                    // Afficher les photos supplémentaires si disponibles
                    if (event.photoUrls.size > 1) {
                        tvPhotosLabel.visibility = View.VISIBLE
                        rvPhotos.visibility = View.VISIBLE
                    }

                    btnDetailShare.setOnClickListener {
                        val shareText = "\uD83C\uDF89 ${event.title}\n\n" +
                                "${event.description}\n\n" +
                                "\uD83D\uDCC5 ${event.date}\n" +
                                "\uD83D\uDCCD ${event.location}\n\n" +
                                "— Mival ASBL"
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareText)
                            putExtra(Intent.EXTRA_SUBJECT, event.title)
                        }
                        startActivity(Intent.createChooser(intent, "Partager"))
                    }
                }
            }
        }

        animateEntrance()
    }

    private fun animateEntrance() {
        binding.detailImage.alpha = 0f
        binding.detailImage.animate()
            .alpha(1f)
            .setDuration(500)
            .start()

        val contentViews = listOf(
            binding.tvDetailTitle,
            binding.tvDetailDate,
            binding.tvDetailLocation,
            binding.tvDetailDescription,
            binding.btnDetailShare
        )
        contentViews.forEachIndexed { index, v ->
            v.alpha = 0f
            v.translationY = 30f
            v.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(400)
                .setStartDelay((150 + index * 80).toLong())
                .setInterpolator(DecelerateInterpolator())
                .start()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

