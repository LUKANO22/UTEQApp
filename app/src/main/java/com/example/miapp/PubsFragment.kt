package com.example.miapp

import android.os.Bundle
import android.view.View
import androidx.core.os.bundleOf
import androidx.navigation.fragment.findNavController

/** Nivel 3: artículos de una edición (pubs.php?i_id=). PDF se descarga, HTML se abre en la app. */
class PubsFragment : ListaFragment(R.layout.fragment_lista) {

    companion object {
        const val ISSUE_ID = "issue_id"
        const val NOMBRE = "nombre"
        const val EDICION = "edicion"
        const val PORTADA = "portada"
    }

    private val issueId get() = arguments?.getString(ISSUE_ID).orEmpty()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        cabecera(
            arguments?.getString(PORTADA).orEmpty(),
            arguments?.getString(NOMBRE) ?: "Revista",
            arguments?.getString(EDICION).orEmpty()
        )
    }

    override fun cargar() {
        if (issueId.isBlank()) {
            mensaje("No se recibió la edición")
            return
        }
        pedir(
            RevistasWs.pubs(issueId), convertir = { Articulo.desde(it) },
            singular = "artículo científico", plural = "artículos científicos",
            siVacio = "Este número no tiene artículos"
        ) { lista ->
            Adaptador(lista, R.layout.item_pub) { v, a ->
                Tarjetas.articulo(v, a) { url ->
                    findNavController().navigate(R.id.action_pubs_to_html, bundleOf(HtmlFragment.URL to url))
                }
            }
        }
    }
}
