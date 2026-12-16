package com.example.miapp

import org.json.JSONObject

/** Noticia (tabla "noticias" de Supabase). */
data class Noticia(
    val categoria: String,
    val titulo: String,
    val imagenUrl: String,
    val fecha: String,
    val enlace: String
) {
    companion object {
        // Acepta los nombres de columna de tu Supabase (fecha_publicacion, imagen, url)
        fun desde(o: JSONObject) = Noticia(
            categoria = o.primero("categoria"),
            titulo = o.primero("titulo"),
            imagenUrl = o.primero("imagen", "imagen_url"),
            fecha = o.primero("fecha_publicacion", "fecha"),
            enlace = o.primero("url", "enlace")
        )
    }
}

/** Resumen semanal en YouTube (tabla "videos_youtube"). */
data class VideoYt(
    val titulo: String,
    val imagenUrl: String,
    val fecha: String,
    val enlace: String
) {
    companion object {
        fun desde(o: JSONObject) = VideoYt(
            titulo = o.primero("titulo", "title"),
            imagenUrl = o.primero("imagen", "imagen_url", "miniatura", "thumbnail"),
            fecha = o.primero("fecha_publicacion", "fecha"),
            enlace = o.primero("url", "enlace", "link")
        )
    }
}

/** Edición de la Revista Mensual (tabla "revistas"). */
data class Revista(
    val titulo: String,
    val anio: Int,
    val mes: Int,
    val imagenUrl: String,
    val enlace: String
) {
    companion object {
        fun desde(o: JSONObject) = Revista(
            titulo = o.primero("titulo", "title"),
            anio = o.optInt("anio"),
            mes = o.optInt("mes"),
            imagenUrl = o.primero("imagen", "imagen_url", "portada"),
            enlace = o.primero("url", "enlace", "link", "pdf")
        )
    }
}

/** Cliente (datos de ejemplo). */
data class Cliente(
    val nombre: String,
    val tipo: String,
    val correo: String,
    val telefono: String,
    val ciudad: String
)

/** Producto o servicio (datos de ejemplo). */
data class Producto(val nombre: String, val detalle: String)

/** Una revista científica (journals.php). */
data class Journal(
    val id: String,
    val nombre: String,
    val sigla: String,
    val portada: String,
    val descripcion: String
) {
    companion object {
        fun desde(o: JSONObject) = Journal(
            id = o.primero("journal_id"),
            nombre = o.primero("name"),
            sigla = o.primero("abbreviation"),
            portada = o.primero("portada"),
            descripcion = o.optString("description")
        )
    }
}

/** Un número (issue) de una revista científica (issues.php). */
data class Numero(
    val id: String,
    val titulo: String,
    val subtitulo: String,
    val fecha: String,
    val doi: String,
    val portada: String
) {
    companion object {
        fun desde(o: JSONObject): Numero {
            val id = o.primero("issue_id", "id")
            val vol = o.primero("volume", "volumen")
            val num = o.primero("number", "numero")
            val anio = o.primero("year", "anio")
            val titulo = o.primero("title", "name")
            val principal = if (vol.isNotEmpty()) {
                "Vol. $vol" + (if (num.isNotEmpty()) " · Núm. $num" else "") +
                        (if (anio.isNotEmpty()) " ($anio)" else "")
            } else titulo.ifEmpty { "Número $id" }
            return Numero(
                id = id,
                titulo = principal,
                subtitulo = if (vol.isNotEmpty() && titulo != principal) titulo else "",
                fecha = o.primero("date_published", "fecha"),
                doi = limpiarDoi(o.primero("doi")),
                portada = o.primero("cover", "portada", "coverImage", "cover_url")
            )
        }
    }
}

/** Un artículo publicado en un número (pubs.php). */
data class Articulo(
    val seccion: String,
    val titulo: String,
    val fecha: String,
    val autores: String,
    val doi: String,
    val resumen: String,
    val pdf: String?,
    val html: String?
) {
    companion object {
        fun desde(o: JSONObject): Articulo {
            // authors: arreglo de objetos {nombres, filiacion, email} -> "A, B, C"
            val autores = o.optJSONArray("authors")?.let { a ->
                (0 until a.length()).mapNotNull { a.optJSONObject(it)?.optString("nombres")?.trim() }
                    .filter { it.isNotEmpty() }.joinToString(", ")
            } ?: ""
            return Articulo(
                seccion = o.optString("section").trim(),
                titulo = o.optString("title").trim(),
                fecha = o.optString("date_published"),
                autores = autores,
                doi = limpiarDoi(o.optString("doi")),
                resumen = o.optString("abstract"),
                pdf = galerada(o, "PDF"),
                html = galerada(o, "HTML")
            )
        }

        /** Busca en galeys el formato por su label ("PDF" o "HTML"), no por posición. */
        private fun galerada(o: org.json.JSONObject, tipo: String): String? {
            val g = o.optJSONArray("galeys") ?: return null
            for (i in 0 until g.length()) {
                val item = g.optJSONObject(i) ?: continue
                val url = item.optString("UrlViewGalley")
                if (item.optString("label").equals(tipo, true) && Enlaces.seguro(url)) return url
            }
            return null
        }
    }
}

/** Algunos artículos traen "http://doi.org/" sin identificador: se tratan como sin DOI. */
fun limpiarDoi(doi: String): String {
    val d = doi.trim()
    return if (d.isEmpty() || d == "null" || d.trimEnd('/').endsWith("doi.org")) "" else d
}
