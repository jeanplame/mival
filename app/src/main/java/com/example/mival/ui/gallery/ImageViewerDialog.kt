package com.example.mival.ui.gallery

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.fragment.app.DialogFragment
import coil.load
import com.example.mival.R
import com.example.mival.databinding.DialogImageViewerBinding

/**
 * Dialog plein écran pour visualiser une image de la galerie.
 * Utilise Coil pour le chargement et le cache.
 */
class ImageViewerDialog : DialogFragment() {

    private var _binding: DialogImageViewerBinding? = null
    private val binding get() = _binding!!

    private var imageUrl: String = ""
    private var imageTitle: String = ""

    companion object {
        private const val ARG_IMAGE_URL = "image_url"
        private const val ARG_IMAGE_TITLE = "image_title"

        fun newInstance(imageUrl: String, title: String = ""): ImageViewerDialog {
            return ImageViewerDialog().apply {
                arguments = Bundle().apply {
                    putString(ARG_IMAGE_URL, imageUrl)
                    putString(ARG_IMAGE_TITLE, title)
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, android.R.style.Theme_Black_NoTitleBar_Fullscreen)
        imageUrl = arguments?.getString(ARG_IMAGE_URL) ?: ""
        imageTitle = arguments?.getString(ARG_IMAGE_TITLE) ?: ""
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = DialogImageViewerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Afficher le titre si disponible
        if (imageTitle.isNotBlank()) {
            binding.tvImageTitle.text = imageTitle
            binding.tvImageTitle.visibility = View.VISIBLE
        }

        // Charger l'image avec Coil
        if (imageUrl.isNotBlank()) {
            binding.progressImage.visibility = View.VISIBLE
            binding.ivFullscreenImage.load(imageUrl) {
                crossfade(true)
                placeholder(R.drawable.ic_photo_library)
                error(R.drawable.ic_photo_library)
                listener(
                    onSuccess = { _, _ ->
                        binding.progressImage.visibility = View.GONE
                    },
                    onError = { _, _ ->
                        binding.progressImage.visibility = View.GONE
                    }
                )
            }
        } else {
            binding.progressImage.visibility = View.GONE
            binding.ivFullscreenImage.setImageResource(R.drawable.ic_photo_library)
        }

        // Fermer le dialog
        binding.btnCloseImage.setOnClickListener { dismiss() }

        // Clic sur l'image pour fermer aussi
        binding.ivFullscreenImage.setOnClickListener { dismiss() }
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        return super.onCreateDialog(savedInstanceState).apply {
            window?.let { window ->
                WindowCompat.setDecorFitsSystemWindows(window, false)
                WindowInsetsControllerCompat(window, window.decorView).let { controller ->
                    controller.hide(WindowInsetsCompat.Type.systemBars())
                    controller.systemBarsBehavior =
                        WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}



