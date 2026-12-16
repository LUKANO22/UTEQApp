package com.example.miapp

/** Noticias UTEQ (Supabase SDK · tabla "noticias"). */
class NoticiasFragment : ListaFragment(R.layout.fragment_noticias) {
    override fun cargar() = pedirSupabase(
        { Repo.noticias() },
        "noticia", "noticias", "No hay noticias por ahora"
    ) { Adaptador(it, R.layout.item_noticia, Tarjetas::noticia) }
}
