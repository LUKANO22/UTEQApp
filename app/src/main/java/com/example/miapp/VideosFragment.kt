package com.example.miapp

/** Resúmenes semanales en YouTube (Supabase SDK · tabla "videos_youtube"). */
class VideosFragment : ListaFragment(R.layout.fragment_videos) {
    override fun cargar() = pedirSupabase(
        { Repo.videos() },
        "video", "videos", "No hay videos por ahora"
    ) { Adaptador(it, R.layout.item_video, Tarjetas::video) }
}
