package com.example.miapp

import android.os.Bundle
import android.view.LayoutInflater
import android.view.MenuInflater
import android.view.View
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.PopupMenu
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController

/**
 * Inicio: saludo según el perfil, cuadrícula de secciones (sale del menú
 * del perfil) y redes sociales. El perfil se cambia desde el menú lateral.
 */
class HomeFragment : Fragment(R.layout.fragment_home) {

    /** Subtítulo de cada sección en la cuadrícula. */
    private val subtitulos = mapOf(
        R.id.noticiasFragment to "Lo último de la UTEQ",
        R.id.videosFragment to "Videos de YouTube",
        R.id.revistasFragment to "Mensual y científicas",
        R.id.clientesFragment to "Lista y detalle",
        R.id.productosFragment to "Catálogo",
        R.id.tiktokFragment to "TikTok, YouTube, Facebook"
    )

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val perfil = Sesion.perfil(requireContext())

        // Cabecera
        view.findViewById<TextView>(R.id.tvSaludo).text = "Hola, ${perfil.nombreCorto}"
        view.findViewById<TextView>(R.id.tvRol).text = perfil.rol
        view.findViewById<TextView>(R.id.tvSaludoSub).text = perfil.bienvenida

        val densidad = resources.displayMetrics.density

        // Secciones del perfil activo (mismas opciones que su menú lateral)
        val grid = view.findViewById<GridLayout>(R.id.gridSecciones)
        grid.removeAllViews()
        val menu = PopupMenu(requireContext(), grid).menu
        MenuInflater(requireContext()).inflate(perfil.menu, menu)
        val margen = (8 * densidad).toInt()
        for (i in 0 until menu.size()) {
            val item = menu.getItem(i)
            if (item.itemId == R.id.homeFragment) continue
            val tile = LayoutInflater.from(requireContext()).inflate(R.layout.item_seccion, grid, false)
            tile.findViewById<ImageView>(R.id.imgSeccion).setImageDrawable(item.icon)
            tile.findViewById<TextView>(R.id.tvSeccion).text = item.title
            tile.findViewById<TextView>(R.id.tvSeccionSub).text = subtitulos[item.itemId].orEmpty()
            tile.setOnClickListener {
                val opciones = (requireActivity() as MainActivity).opcionesMenu(item.itemId)
                findNavController().navigate(item.itemId, null, opciones)
            }
            tile.layoutParams = GridLayout.LayoutParams(
                GridLayout.spec(GridLayout.UNDEFINED),
                GridLayout.spec(GridLayout.UNDEFINED, 1f)
            ).apply {
                width = 0
                setMargins(margen, margen, margen, margen)
                setGravity(android.view.Gravity.FILL)
            }
            grid.addView(tile)
        }

        // Redes sociales
        view.findViewById<View>(R.id.btnYoutube).setOnClickListener { Enlaces.abrir(requireContext(), Enlaces.YOUTUBE) }
        view.findViewById<View>(R.id.btnFacebook).setOnClickListener { Enlaces.abrir(requireContext(), Enlaces.FACEBOOK) }
        view.findViewById<View>(R.id.btnTiktok).setOnClickListener { Enlaces.abrir(requireContext(), Enlaces.TIKTOK) }
    }
}
