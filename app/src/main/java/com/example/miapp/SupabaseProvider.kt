package com.example.miapp

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import org.json.JSONArray

/**
 * Cliente de Supabase (SDK oficial supabase-kt) — proyecto Supabase propio.
 * Tablas: noticias, videos_youtube y revistas (Revista Mensual).
 *
 * Las revistas científicas NO usan Supabase: siguen con Volley (Red.kt / RevistasWs).
 */
object SupabaseProvider {
    private const val URL = "https://kqwjjbullbcgmojoavdd.supabase.co"
    private const val KEY = "sb_publishable_c9fiGXRqcQO1JRb4BAn3xQ_pTyf2rOY"

    val client by lazy {
        createSupabaseClient(supabaseUrl = URL, supabaseKey = KEY) {
            install(Postgrest)
        }
    }
}

/**
 * Consultas a Supabase. Cada una devuelve la lista ya convertida a los modelos
 * de Modelos.kt (Noticia, VideoYt, Revista), así las tarjetas y el diseño no cambian.
 */
object Repo {

    suspend fun noticias(): List<Noticia> =
        SupabaseProvider.client.from("noticias").select {
            order("fecha_publicacion", Order.DESCENDING)
            limit(50)
        }.data.lista { Noticia.desde(it) }

    suspend fun videos(): List<VideoYt> =
        SupabaseProvider.client.from("videos_youtube").select {
            order("id", Order.DESCENDING)
            limit(50)
        }.data.lista { VideoYt.desde(it) }

    suspend fun revistas(): List<Revista> =
        SupabaseProvider.client.from("revistas").select {
            order("id", Order.DESCENDING)
            limit(50)
        }.data.lista { Revista.desde(it) }

    /** Convierte el JSON que devuelve Supabase en una lista de modelos. */
    private fun <T> String.lista(convertir: (org.json.JSONObject) -> T): List<T> {
        val arr = JSONArray(trim().ifEmpty { "[]" })
        return (0 until arr.length()).mapNotNull { arr.optJSONObject(it)?.let(convertir) }
    }
}
