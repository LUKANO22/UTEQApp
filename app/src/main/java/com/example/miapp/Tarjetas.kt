package com.example.miapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.text.HtmlCompat
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.text.SimpleDateFormat
import java.util.Locale

/** Adaptador genérico: un layout de fila + una función que la llena. */
class Adaptador<T>(
    private val items: List<T>,
    private val layout: Int,
    private val llenar: (View, T) -> Unit
) : RecyclerView.Adapter<Adaptador.VH>() {

    class VH(v: View) : RecyclerView.ViewHolder(v)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(LayoutInflater.from(parent.context).inflate(layout, parent, false))

    override fun getItemCount() = items.size

    override fun onBindViewHolder(h: VH, position: Int) = llenar(h.itemView, items[position])
}

/** Funciones que llenan cada tipo de tarjeta. */
object Tarjetas {

    private val MESES = listOf(
        "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio", "Julio",
        "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"
    )

    /** "2026-12-16" -> "16 dic 2026" */
    fun fecha(iso: String): String = try {
        val entrada = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(iso.take(10))
        SimpleDateFormat("dd MMM yyyy", Locale("es", "EC")).format(entrada!!)
    } catch (e: Exception) {
        iso
    }

    private fun texto(html: String) =
        HtmlCompat.fromHtml(html, HtmlCompat.FROM_HTML_MODE_LEGACY).toString().trim()

    private fun imagen(img: ImageView, url: String) {
        Glide.with(img).load(url.ifBlank { null })
            .placeholder(R.color.placeholder).error(R.color.placeholder).into(img)
    }

    fun noticia(v: View, n: Noticia) {
        v.findViewById<TextView>(R.id.tvCategoria).apply {
            text = n.categoria
            visibility = if (n.categoria.isBlank()) View.GONE else View.VISIBLE
        }
        v.findViewById<TextView>(R.id.tvTitular).text = n.titulo
        v.findViewById<TextView>(R.id.tvFechaNoticia).text = fecha(n.fecha)
        imagen(v.findViewById(R.id.imgNoticia), n.imagenUrl)
        val abrir = View.OnClickListener { Enlaces.abrir(v.context, n.enlace) }
        v.setOnClickListener(abrir)
        v.findViewById<View>(R.id.tvLeer).setOnClickListener(abrir)
    }

    fun video(v: View, vd: VideoYt) {
        v.findViewById<TextView>(R.id.tvTituloVideo).text = vd.titulo
        v.findViewById<TextView>(R.id.tvFechaVideo).text = fecha(vd.fecha)
        imagen(v.findViewById(R.id.imgVideo), vd.imagenUrl)
        val abrir = View.OnClickListener { Enlaces.abrir(v.context, vd.enlace) }
        v.setOnClickListener(abrir)
        v.findViewById<View>(R.id.tvVer).setOnClickListener(abrir)
    }

    fun revista(v: View, r: Revista) {
        v.findViewById<TextView>(R.id.tvTitulo).text = r.titulo
        v.findViewById<TextView>(R.id.tvFecha).text =
            if (r.anio == 0) "" else "${MESES.getOrElse(r.mes - 1) { "" }} ${r.anio}".trim()
        imagen(v.findViewById(R.id.imgPortada), r.imagenUrl)
        val abrir = View.OnClickListener { Enlaces.abrir(v.context, r.enlace) }
        v.setOnClickListener(abrir)
        v.findViewById<View>(R.id.tvEnlace).setOnClickListener(abrir)
    }

    fun journal(v: View, j: Journal, alTocar: (Journal) -> Unit) {
        v.findViewById<TextView>(R.id.tvJournalNombre).text = j.nombre
        v.findViewById<TextView>(R.id.tvJournalSigla).text = "REVISTA UTEQ · ${j.sigla.uppercase()}"
        v.findViewById<TextView>(R.id.tvJournalDescripcion).text = texto(j.descripcion)
        imagen(v.findViewById(R.id.imgJournal), j.portada)
        v.setOnClickListener { alTocar(j) }
    }

    fun numero(v: View, n: Numero, alTocar: (Numero) -> Unit) {
        v.findViewById<TextView>(R.id.tvNumeroTitulo).text = n.titulo
        mostrar(v.findViewById(R.id.tvNumeroSub), n.subtitulo)
        mostrar(v.findViewById(R.id.tvNumeroFecha), n.fecha.takeIf { it.isNotBlank() }?.let { "Publicado el: ${fecha(it)}" })
        mostrar(v.findViewById(R.id.tvNumeroDoi), n.doi.takeIf { it.isNotBlank() }?.let { "DOI: $it" })
        imagen(v.findViewById(R.id.imgPortadaNumero), n.portada)
        v.setOnClickListener { alTocar(n) }
    }

    fun articulo(v: View, a: Articulo, verHtml: (String) -> Unit) {
        val ctx = v.context
        mostrar(v.findViewById(R.id.tvPubSeccion), a.seccion)
        v.findViewById<TextView>(R.id.tvPubTitulo).text = a.titulo
        mostrar(v.findViewById(R.id.tvPubAutores), a.autores.takeIf { it.isNotBlank() }?.let { "Autores: $it" })
        mostrar(v.findViewById(R.id.tvPubFecha), a.fecha.takeIf { it.isNotBlank() }?.let { "Publicado el: ${fecha(it)}" })
        val doi = v.findViewById<TextView>(R.id.tvPubDoi)
        mostrar(doi, a.doi)
        doi.setOnClickListener { Enlaces.abrir(ctx, a.doi) }

        // Los botones solo se activan si existe esa galerada
        val btnPdf = v.findViewById<MaterialButton>(R.id.btnPdf)
        val btnHtml = v.findViewById<MaterialButton>(R.id.btnHtml)
        btnPdf.isEnabled = a.pdf != null
        btnHtml.isEnabled = a.html != null
        btnPdf.setOnClickListener { a.pdf?.let { Enlaces.descargar(ctx, it, a.titulo) } }
        btnHtml.setOnClickListener { a.html?.let(verHtml) }

        v.setOnClickListener {
            MaterialAlertDialogBuilder(ctx)
                .setTitle(a.titulo)
                .setMessage(texto(a.resumen).ifBlank { "Este artículo no tiene resumen." })
                .setPositiveButton("Cerrar", null)
                .show()
        }
    }

    fun simple(v: View, icono: Int, titulo: String, sub: String, flecha: Boolean, alTocar: (() -> Unit)?) {
        v.findViewById<ImageView>(R.id.imgSimple).setImageResource(icono)
        v.findViewById<TextView>(R.id.tvSimpleTitulo).text = titulo
        v.findViewById<TextView>(R.id.tvSimpleSub).text = sub
        v.findViewById<View>(R.id.imgSimpleFlecha).visibility = if (flecha) View.VISIBLE else View.GONE
        if (alTocar != null) v.setOnClickListener { alTocar() } else v.setOnClickListener(null)
    }

    /** Muestra el texto o esconde la vista si viene vacío. */
    private fun mostrar(tv: TextView, valor: String?) {
        tv.text = valor
        tv.visibility = if (valor.isNullOrBlank()) View.GONE else View.VISIBLE
    }
}
