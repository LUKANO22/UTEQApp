package com.example.miapp

/** Revista Mensual UTEQ (Supabase SDK · tabla "revistas"). */
class RevistaMensualFragment : ListaFragment(R.layout.fragment_lista) {
    override fun cargar() = pedirSupabase(
        { Repo.revistas() },
        "edición", "ediciones", "No hay ediciones publicadas"
    ) { Adaptador(it, R.layout.item_revista, Tarjetas::revista) }
}
