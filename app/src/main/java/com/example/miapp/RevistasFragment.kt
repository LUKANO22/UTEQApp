package com.example.miapp

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController

/** Submenú de revistas: Revista Mensual (Supabase) o Revistas Científicas (servicios web). */
class RevistasFragment : Fragment(R.layout.fragment_revistas) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.findViewById<View>(R.id.cardMensual).setOnClickListener {
            findNavController().navigate(R.id.action_revistas_to_mensual)
        }
        view.findViewById<View>(R.id.cardCientificas).setOnClickListener {
            findNavController().navigate(R.id.action_revistas_to_journals)
        }
    }
}
