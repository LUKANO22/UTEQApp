package com.example.miapp

import android.os.Bundle
import android.view.View
import androidx.core.os.bundleOf
import androidx.navigation.fragment.findNavController

/** Nivel 2: ediciones de una revista (issues.php?j_id=). Recibe journal_id y envía issue_id. */
class IssuesFragment : ListaFragment(R.layout.fragment_lista) {

    companion object {
        const val JOURNAL_ID = "journal_id"
        const val NOMBRE = "nombre"
        const val SIGLA = "sigla"
        const val PORTADA = "portada"
    }

    private val journalId get() = arguments?.getString(JOURNAL_ID).orEmpty()
    private val nombre get() = arguments?.getString(NOMBRE) ?: "Revista"

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val sigla = arguments?.getString(SIGLA).orEmpty()
        cabecera(
            arguments?.getString(PORTADA).orEmpty(), nombre,
            (if (sigla.isNotBlank()) "${sigla.uppercase()} · " else "") + "EDICIONES PUBLICADAS"
        )
    }

    override fun cargar() {
        if (journalId.isBlank()) {
            mensaje("No se recibió la revista")
            return
        }
        pedir(
            RevistasWs.issues(journalId), convertir = { Numero.desde(it) },
            singular = "edición encontrada", plural = "ediciones encontradas",
            siVacio = "No hay ediciones publicadas"
        ) { lista ->
            Adaptador(lista, R.layout.item_numero) { v, n ->
                Tarjetas.numero(v, n) {
                    findNavController().navigate(
                        R.id.action_issues_to_pubs,
                        bundleOf(
                            PubsFragment.ISSUE_ID to it.id,
                            PubsFragment.NOMBRE to nombre,
                            PubsFragment.EDICION to it.titulo,
                            PubsFragment.PORTADA to it.portada
                        )
                    )
                }
            }
        }
    }
}
