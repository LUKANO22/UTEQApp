package com.example.miapp

import android.os.Bundle
import android.view.View
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController

/** Visor de la galerada HTML de un artículo (solo navega dentro del dominio de las revistas). */
class HtmlFragment : Fragment(R.layout.fragment_html) {

    companion object {
        const val URL = "url"
    }

    private var web: WebView? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val url = arguments?.getString(URL).orEmpty()
        if (!Enlaces.seguro(url)) {
            findNavController().navigateUp()
            return
        }
        web = view.findViewById<WebView>(R.id.web).apply {
            settings.javaScriptEnabled = false
            settings.allowFileAccess = false
            settings.allowContentAccess = false
            webViewClient = object : WebViewClient() {
                // true = bloquear: no se sigue hacia URL ajenas al dominio permitido
                override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest) =
                    !Enlaces.seguro(request.url.toString())
            }
            loadUrl(url)
        }
    }

    override fun onDestroyView() {
        web?.apply {
            stopLoading()
            destroy()
        }
        web = null
        super.onDestroyView()
    }
}
