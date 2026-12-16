package com.example.miapp

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment

/** Redes sociales de la UTEQ: TikTok, YouTube y Facebook. */
class TikTokFragment : Fragment(R.layout.fragment_tiktok) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.findViewById<View>(R.id.cardTiktok).setOnClickListener { Enlaces.abrir(requireContext(), Enlaces.TIKTOK) }
        view.findViewById<View>(R.id.cardYoutube).setOnClickListener { Enlaces.abrir(requireContext(), Enlaces.YOUTUBE) }
        view.findViewById<View>(R.id.cardFacebook).setOnClickListener { Enlaces.abrir(requireContext(), Enlaces.FACEBOOK) }
    }
}
