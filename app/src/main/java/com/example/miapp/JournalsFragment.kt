package com.example.miapp

import androidx.core.os.bundleOf
import androidx.navigation.fragment.findNavController

/** Nivel 1: revistas científicas (journals.php). Al tocar una se envía su journal_id. */
class JournalsFragment : ListaFragment(R.layout.fragment_lista) {
    override fun cargar() = pedir(
        RevistasWs.journals(), convertir = { Journal.desde(it) },
        singular = "revista disponible", plural = "revistas disponibles",
        siVacio = "Sin revistas disponibles"
    ) { lista ->
        Adaptador(lista, R.layout.item_journal) { v, j ->
            Tarjetas.journal(v, j) {
                findNavController().navigate(
                    R.id.action_journals_to_issues,
                    bundleOf(
                        IssuesFragment.JOURNAL_ID to it.id,
                        IssuesFragment.NOMBRE to it.nombre,
                        IssuesFragment.SIGLA to it.sigla,
                        IssuesFragment.PORTADA to it.portada
                    )
                )
            }
        }
    }
}
