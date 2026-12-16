package com.example.miapp

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLException

/**
 * Base de todas las pantallas con lista (layout/view_lista.xml):
 * carga, estado "N elementos · Tocar para actualizar", lista vacía y errores.
 * Tocar el estado o el mensaje de error vuelve a llamar a [cargar].
 */
abstract class ListaFragment(layout: Int) : Fragment(layout) {

    protected lateinit var rv: RecyclerView
    private lateinit var progress: View
    private lateinit var lblVacio: TextView
    private lateinit var lblEstado: TextView

    /** Carga (o recarga) los datos de la pantalla. */
    protected abstract fun cargar()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        rv = view.findViewById(R.id.rv)
        rv.layoutManager = LinearLayoutManager(requireContext())
        progress = view.findViewById(R.id.progress)
        lblVacio = view.findViewById(R.id.tvVacio)
        lblEstado = view.findViewById(R.id.tvEstado)
        val tocar = View.OnClickListener { cargar() }
        lblVacio.setOnClickListener(tocar)
        lblEstado.setOnClickListener(tocar)
        cargar()
    }

    /**
     * Pide un arreglo JSON (Volley · servicios web de revistas), convierte cada
     * elemento con [convertir] y lo muestra con el adaptador que devuelve [adaptador].
     */
    protected fun <T> pedir(
        url: String,
        cabeceras: Map<String, String> = emptyMap(),
        convertir: (JSONObject) -> T,
        singular: String,
        plural: String,
        siVacio: String,
        adaptador: (List<T>) -> RecyclerView.Adapter<*>
    ) {
        cargando(true)
        mensaje(null)
        Red.get(requireContext(), this, url, cabeceras, { arr ->
            if (view == null) return@get
            val datos = (0 until arr.length()).mapNotNull { arr.optJSONObject(it)?.let(convertir) }
            mostrar(datos, singular, plural, siVacio, adaptador)
        }, { msg ->
            if (view == null) return@get
            fallo(msg)
        })
    }

    private var tarea: Job? = null

    /**
     * Consulta a Supabase con el SDK (igual que UTEQ News): ejecuta [consulta]
     * en segundo plano y muestra el resultado con el mismo diseño de la lista.
     */
    protected fun <T> pedirSupabase(
        consulta: suspend () -> List<T>,
        singular: String,
        plural: String,
        siVacio: String,
        adaptador: (List<T>) -> RecyclerView.Adapter<*>
    ) {
        cargando(true)
        mensaje(null)
        tarea?.cancel()
        tarea = viewLifecycleOwner.lifecycleScope.launch {
            try {
                val datos = consulta()
                mostrar(datos, singular, plural, siVacio, adaptador)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                fallo(explicar(e))
            }
        }
    }

    private fun <T> mostrar(
        datos: List<T>,
        singular: String,
        plural: String,
        siVacio: String,
        adaptador: (List<T>) -> RecyclerView.Adapter<*>
    ) {
        cargando(false)
        rv.adapter = adaptador(datos)
        if (datos.isEmpty()) {
            estado("")
            mensaje("$siVacio\nToca para reintentar")
        } else {
            estado(contar(datos.size, singular, plural))
        }
    }

    private fun fallo(msg: String) {
        cargando(false)
        rv.adapter = null
        estado("")
        mensaje("$msg\nToca para reintentar")
    }

    /** Mensaje entendible + el detalle real del error (sirve para saber qué falla). */
    private fun explicar(e: Throwable): String {
        val causas = generateSequence(e) { it.cause }.toList()
        val base = when {
            causas.any { it is UnknownHostException || it is ConnectException } -> "Sin conexión a Internet"
            causas.any { it is SocketTimeoutException } -> "Tiempo de espera agotado"
            causas.any { it is SSLException } -> "Error de seguridad (SSL). Revisa la fecha y hora del dispositivo"
            else -> "No se pudo consultar Supabase"
        }
        // Error completo en Logcat (filtro: UTEQ)
        android.util.Log.e("UTEQ", "Fallo al consultar", e)
        // Se muestra la causa real (la última de la cadena), sin la URL larga
        val raiz = causas.last()
        val detalle = (raiz.message ?: raiz.javaClass.simpleName)
            .substringAfter("failed with message:").trim().take(200)
        return "$base\n(${raiz.javaClass.simpleName}: $detalle)"
    }

    /** Tarjeta superior con portada, nombre y subtítulo (revista o edición actual). */
    protected fun cabecera(portada: String, titulo: String, subtitulo: String) {
        val v = requireView()
        v.findViewById<View>(R.id.cardCabecera).visibility = View.VISIBLE
        v.findViewById<TextView>(R.id.tvCabeceraTitulo).text = titulo
        v.findViewById<TextView>(R.id.tvCabeceraSub).text = subtitulo
        val img = v.findViewById<ImageView>(R.id.imgCabecera)
        if (portada.isBlank()) img.visibility = View.GONE
        else Glide.with(this).load(portada).into(img)
    }

    protected fun cargando(on: Boolean) {
        progress.visibility = if (on) View.VISIBLE else View.GONE
        if (on) {
            lblVacio.visibility = View.GONE
            lblEstado.text = "Cargando…"
        }
    }

    protected fun estado(texto: String) {
        lblEstado.text = texto
    }

    protected fun mensaje(texto: String?) {
        lblVacio.text = texto
        lblVacio.visibility = if (texto == null) View.GONE else View.VISIBLE
    }

    private fun contar(n: Int, singular: String, plural: String) =
        if (n == 1) "1 $singular · Tocar para actualizar" else "$n $plural · Tocar para actualizar"

    override fun onDestroyView() {
        Red.cancelar(requireContext(), this)
        super.onDestroyView()
    }
}
