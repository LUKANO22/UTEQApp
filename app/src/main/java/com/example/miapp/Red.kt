package com.example.miapp

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import android.widget.Toast
import com.android.volley.AuthFailureError
import com.android.volley.DefaultRetryPolicy
import com.android.volley.NoConnectionError
import com.android.volley.ParseError
import com.android.volley.Request
import com.android.volley.RequestQueue
import com.android.volley.ServerError
import com.android.volley.TimeoutError
import com.android.volley.VolleyError
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/**
 * Todas las consultas a Internet pasan por aquí (Volley).
 * Una sola cola para la app; cada pantalla etiqueta sus peticiones
 * y las cancela al cerrarse.
 */
object Red {
    private var cola: RequestQueue? = null
    private fun queue(c: Context): RequestQueue =
        cola ?: Volley.newRequestQueue(c.applicationContext).also { cola = it }

    /** GET que espera un arreglo JSON. */
    fun get(
        c: Context,
        tag: Any,
        url: String,
        cabeceras: Map<String, String> = emptyMap(),
        ok: (JSONArray) -> Unit,
        fallo: (String) -> Unit
    ) {
        val req = object : StringRequest(Request.Method.GET, url,
            { texto ->
                // El servidor de revistas antepone un BOM (﻿) al JSON
                val limpio = texto.removePrefix("﻿").trim()
                val arr = try {
                    JSONArray(limpio)
                } catch (e: JSONException) {
                    null
                }
                if (arr != null) ok(arr)
                else fallo(if (limpio.isBlank()) "Respuesta vacía" else "Respuesta no válida")
            },
            { error -> fallo(mensaje(error)) }) {
            override fun getHeaders(): MutableMap<String, String> = cabeceras.toMutableMap()
        }
        req.setTag(tag)
        req.setRetryPolicy(DefaultRetryPolicy(12000, 1, 1f))
        queue(c).add(req)
    }

    fun cancelar(c: Context, tag: Any) {
        queue(c).cancelAll(tag)
    }

    private fun mensaje(e: VolleyError): String = when (e) {
        is TimeoutError -> "Tiempo de espera agotado"
        is NoConnectionError -> "Sin conexión a Internet"
        is AuthFailureError -> "Acceso denegado (401/403)"
        is ServerError -> "Error del servidor: ${e.networkResponse?.statusCode ?: 500}"
        is ParseError -> "Respuesta no compatible"
        else -> "No se pudo consultar el servicio"
    }
}

// Supabase (noticias, videos y Revista Mensual) ahora está en SupabaseProvider.kt (SDK oficial).

/** Servicios web de las revistas científicas de la UTEQ. */
object RevistasWs {
    private const val BASE = "https://revistas.uteq.edu.ec/ws/"
    fun journals() = BASE + "journals.php"
    fun issues(journalId: String) = BASE + "issues.php?j_id=" + Uri.encode(journalId)
    fun pubs(issueId: String) = BASE + "pubs.php?i_id=" + Uri.encode(issueId)
}

/** Validación de enlaces de revistas, descarga de PDF y apertura de enlaces externos. */
object Enlaces {
    private const val HOST = "revistas.uteq.edu.ec"

    const val YOUTUBE = "https://www.youtube.com/@UTEQCHANNEL"
    const val TIKTOK = "https://www.tiktok.com/@uteq.ec"
    const val FACEBOOK = "https://www.facebook.com/groups/1359925095143569"

    /** Solo se aceptan URL https del dominio de las revistas. */
    fun seguro(url: String?): Boolean = runCatching {
        val u = Uri.parse(url)
        u.scheme.equals("https", true) && u.host.equals(HOST, true)
    }.getOrDefault(false)

    /** Abre un enlace en su app (YouTube, TikTok…) o en el navegador. */
    fun abrir(c: Context, url: String) {
        if (url.isBlank()) {
            Toast.makeText(c, "Este elemento no tiene enlace", Toast.LENGTH_SHORT).show()
            return
        }
        try {
            c.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (e: Exception) {
            Toast.makeText(c, "No se pudo abrir el enlace", Toast.LENGTH_SHORT).show()
        }
    }

    /** La galerada PDF viene como /article/view/…; para descargar se usa /article/download/… */
    fun descargar(c: Context, vista: String, nombre: String = "articulo") {
        if (!seguro(vista)) {
            Toast.makeText(c, "Enlace PDF no válido", Toast.LENGTH_SHORT).show()
            return
        }
        val url = vista.replace("/article/view/", "/article/download/")
        val archivo = nombre.replace(Regex("[^A-Za-z0-9]+"), "_").trim('_').take(40)
            .ifEmpty { "articulo" } + "_${System.currentTimeMillis()}.pdf"
        try {
            val solicitud = DownloadManager.Request(Uri.parse(url))
                .setTitle("Artículo UTEQ")
                .setDescription(nombre.take(60))
                .setMimeType("application/pdf")
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setDestinationInExternalFilesDir(c, Environment.DIRECTORY_DOWNLOADS, archivo)
            val dm = c.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            dm.enqueue(solicitud)
            Toast.makeText(c, "Descarga iniciada", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(c, "No se pudo descargar", Toast.LENGTH_LONG).show()
        }
    }
}

/** Devuelve el primer campo no vacío entre varias claves posibles. */
fun JSONObject.primero(vararg claves: String): String =
    claves.firstNotNullOfOrNull { k -> optString(k).takeIf { it.isNotBlank() && it != "null" } }?.trim() ?: ""
