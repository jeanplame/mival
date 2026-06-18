package com.example.mival.ui.gallery

import android.app.Dialog
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.fragment.app.DialogFragment
import com.example.mival.databinding.DialogVideoViewerBinding

/**
 * Dialog plein écran pour lire une vidéo.
 * Utilise le VideoView Android natif.
 */
class VideoViewerDialog : DialogFragment() {

    private var _binding: DialogVideoViewerBinding? = null
    private val binding get() = _binding!!

    private var videoUrl: String = ""
    private var videoTitle: String = ""

    companion object {
        private const val ARG_VIDEO_URL = "video_url"
        private const val ARG_VIDEO_TITLE = "video_title"

        fun newInstance(videoUrl: String, title: String = ""): VideoViewerDialog {
            return VideoViewerDialog().apply {
                arguments = Bundle().apply {
                    putString(ARG_VIDEO_URL, videoUrl)
                    putString(ARG_VIDEO_TITLE, title)
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, android.R.style.Theme_Black_NoTitleBar_Fullscreen)
        videoUrl = arguments?.getString(ARG_VIDEO_URL) ?: ""
        videoTitle = arguments?.getString(ARG_VIDEO_TITLE) ?: ""
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = DialogVideoViewerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Afficher le titre si disponible
        if (videoTitle.isNotBlank()) {
            binding.tvVideoTitle.text = videoTitle
            binding.tvVideoTitle.visibility = View.VISIBLE
        }

        // Charger la vidéo
        if (videoUrl.isNotBlank()) {
            binding.progressVideo.visibility = View.VISIBLE
            try {
                binding.videoView.setVideoURI(Uri.parse(videoUrl))
                binding.videoView.setOnPreparedListener { mp ->
                    binding.progressVideo.visibility = View.GONE
                    mp.isLooping = false
                    mp.start()
                }
                binding.videoView.setOnErrorListener { _, _, _ ->
                    binding.progressVideo.visibility = View.GONE
                    false
                }
                binding.videoView.setOnCompletionListener {
                    // La vidéo est terminée, on peut relancer ou fermer
                }
            } catch (e: Exception) {
                binding.progressVideo.visibility = View.GONE
            }
        } else {
            binding.progressVideo.visibility = View.GONE
        }

        // Fermer le dialog
        binding.btnCloseVideo.setOnClickListener {
            stopVideo()
            dismiss()
        }
    }

    private fun stopVideo() {
        try {
            if (binding.videoView.isPlaying) {
                binding.videoView.stopPlayback()
            }
        } catch (_: Exception) { }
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

    override fun onPause() {
        super.onPause()
        stopVideo()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}



