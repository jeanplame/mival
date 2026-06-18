package com.example.mival.ui.documents

import android.annotation.SuppressLint
import android.app.Dialog
import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.core.net.toUri
import androidx.fragment.app.DialogFragment
import com.example.mival.R
import com.example.mival.databinding.DialogDocumentViewerBinding
import java.net.URLEncoder

/**
 * Dialog plein écran pour visualiser un document (PDF, DOCX, etc.) in-app.
 *
 * Stratégie :
 *  1. PDF hébergé en ligne → Google Docs Viewer (WebView)
 *  2. Image (jpg/png) → chargement direct dans le WebView
 *  3. Autre → tentative directe, fallback sur le navigateur externe
 */
class DocumentViewerDialog : DialogFragment() {

    private var _binding: DialogDocumentViewerBinding? = null
    private val binding get() = _binding!!

    private var documentUrl: String = ""
    private var documentTitle: String = ""
    private var documentType: String = ""

    companion object {
        private const val ARG_URL = "doc_url"
        private const val ARG_TITLE = "doc_title"
        private const val ARG_TYPE = "doc_type"

        fun newInstance(url: String, title: String = "", type: String = ""): DocumentViewerDialog {
            return DocumentViewerDialog().apply {
                arguments = Bundle().apply {
                    putString(ARG_URL, url)
                    putString(ARG_TITLE, title)
                    putString(ARG_TYPE, type)
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, com.google.android.material.R.style.ThemeOverlay_Material3_MaterialAlertDialog_Centered)
        documentUrl = arguments?.getString(ARG_URL) ?: ""
        documentTitle = arguments?.getString(ARG_TITLE) ?: ""
        documentType = arguments?.getString(ARG_TYPE) ?: ""
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        return super.onCreateDialog(savedInstanceState).apply {
            // Dialog plein écran
            window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = DialogDocumentViewerBinding.inflate(inflater, container, false)
        return binding.root
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Titre
        binding.tvDocTitle.text = documentTitle.ifBlank { getString(R.string.documents_title) }

        // Bouton fermer
        binding.btnCloseDoc.setOnClickListener { dismiss() }

        // Bouton ouvrir dans le navigateur externe
        binding.btnOpenExternal.setOnClickListener { openInBrowser() }
        binding.btnDocOpenBrowser.setOnClickListener { openInBrowser() }

        if (documentUrl.isBlank()) {
            showError(getString(R.string.document_no_link))
            return
        }

        // Configurer le WebView
        setupWebView()

        // Charger le document
        loadDocument()
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun setupWebView() {
        binding.webviewDoc.apply {
            settings.javaScriptEnabled = true
            settings.builtInZoomControls = true
            settings.displayZoomControls = false
            settings.loadWithOverviewMode = true
            settings.useWideViewPort = true
            settings.domStorageEnabled = true
            settings.allowContentAccess = true

            webViewClient = object : WebViewClient() {
                override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                    if (_binding != null) {
                        binding.progressDoc.visibility = View.VISIBLE
                        binding.layoutDocError.visibility = View.GONE
                        binding.webviewDoc.visibility = View.VISIBLE
                    }
                }

                override fun onPageFinished(view: WebView?, url: String?) {
                    if (_binding != null) {
                        binding.progressDoc.visibility = View.GONE
                    }
                }

                override fun onReceivedError(
                    view: WebView?, request: WebResourceRequest?, error: WebResourceError?
                ) {
                    // Ne montrer l'erreur que pour la requête principale
                    if (request?.isForMainFrame == true && _binding != null) {
                        binding.progressDoc.visibility = View.GONE
                        showError(getString(R.string.document_viewer_error))
                    }
                }
            }

            webChromeClient = object : WebChromeClient() {
                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                    if (_binding != null && newProgress < 100) {
                        binding.progressDoc.visibility = View.VISIBLE
                    }
                }
            }
        }
    }

    private fun loadDocument() {
        val type = documentType.lowercase()
        val urlLower = documentUrl.lowercase()

        when {
            // Images — charger directement
            type in listOf("jpg", "jpeg", "png", "gif", "webp", "image") ||
            urlLower.endsWith(".jpg") || urlLower.endsWith(".jpeg") ||
            urlLower.endsWith(".png") || urlLower.endsWith(".gif") ||
            urlLower.endsWith(".webp") -> {
                val html = """
                    <html><body style="margin:0;padding:0;background:#000;display:flex;align-items:center;justify-content:center;min-height:100vh;">
                    <img src="$documentUrl" style="max-width:100%;max-height:100vh;object-fit:contain;" />
                    </body></html>
                """.trimIndent()
                binding.webviewDoc.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
            }

            // PDF et documents Office — utiliser Google Docs Viewer
            type in listOf("pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx") ||
            urlLower.endsWith(".pdf") || urlLower.endsWith(".doc") ||
            urlLower.endsWith(".docx") || urlLower.endsWith(".xls") ||
            urlLower.endsWith(".xlsx") || urlLower.endsWith(".ppt") ||
            urlLower.endsWith(".pptx") -> {
                val encodedUrl = URLEncoder.encode(documentUrl, "UTF-8")
                val viewerUrl = "https://docs.google.com/gview?embedded=true&url=$encodedUrl"
                binding.webviewDoc.loadUrl(viewerUrl)
            }

            // Autre — tentative directe dans le WebView
            else -> {
                binding.webviewDoc.loadUrl(documentUrl)
            }
        }
    }

    private fun showError(message: String) {
        if (_binding == null) return
        binding.webviewDoc.visibility = View.GONE
        binding.progressDoc.visibility = View.GONE
        binding.layoutDocError.visibility = View.VISIBLE
        binding.tvDocError.text = message
    }

    private fun openInBrowser() {
        if (documentUrl.isNotBlank()) {
            try {
                startActivity(Intent(Intent.ACTION_VIEW, documentUrl.toUri()))
            } catch (_: Exception) { }
        }
        dismiss()
    }

    override fun onStart() {
        super.onStart()
        // Forcer le dialog en plein écran
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
    }

    override fun onDestroyView() {
        // Nettoyer le WebView pour éviter les fuites mémoire
        binding.webviewDoc.stopLoading()
        binding.webviewDoc.destroy()
        super.onDestroyView()
        _binding = null
    }
}

