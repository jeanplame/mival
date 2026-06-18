package com.example.mival.ui.common

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import coil.load
import com.example.mival.databinding.FragmentDocumentViewerBinding

/**
 * Fragment universel pour visualiser des images ou des PDFs à l'intérieur de l'application.
 */
class DocumentViewerFragment : Fragment() {

    private var _binding: FragmentDocumentViewerBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDocumentViewerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val url = arguments?.getString("url") ?: return
        val isPdf = url.lowercase().endsWith(".pdf") || url.contains(".pdf?")

        binding.btnCloseViewer.setOnClickListener {
            findNavController().navigateUp()
        }

        if (isPdf) {
            setupPdfViewer(url)
        } else {
            setupImageViewer(url)
        }
    }

    private fun setupImageViewer(url: String) {
        binding.ivImageViewer.visibility = View.VISIBLE
        binding.wvPdfViewer.visibility = View.GONE
        
        binding.ivImageViewer.load(url) {
            listener(
                onSuccess = { _, _ -> binding.progressViewer.visibility = View.GONE },
                onError = { _, _ -> binding.progressViewer.visibility = View.GONE }
            )
        }
    }

    private fun setupPdfViewer(url: String) {
        binding.wvPdfViewer.visibility = View.VISIBLE
        binding.ivImageViewer.visibility = View.GONE

        binding.wvPdfViewer.settings.apply {
            javaScriptEnabled = true
            allowFileAccess = true
            loadWithOverviewMode = true
            useWideViewPort = true
            builtInZoomControls = true
            displayZoomControls = false
        }

        binding.wvPdfViewer.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                binding.progressViewer.visibility = View.GONE
            }
        }

        // Utiliser Google Docs Viewer pour afficher le PDF dans la WebView
        val googleDocsUrl = "https://docs.google.com/gview?embedded=true&url=$url"
        binding.wvPdfViewer.loadUrl(googleDocsUrl)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
