package com.example.miapp

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.PopupMenu
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.navigation.NavController
import androidx.navigation.NavOptions
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.NavigationUI
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.navigation.NavigationView
import de.hdodenhof.circleimageview.CircleImageView

/**
 * Actividad única: barra superior, menú lateral y navegación entre fragments.
 * El menú lateral cambia según el perfil (Estudiante, Profesor o Visitante).
 */
class MainActivity : AppCompatActivity() {

    private lateinit var drawer: DrawerLayout
    private lateinit var navView: NavigationView
    private lateinit var navController: NavController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        drawer = findViewById(R.id.drawer_layout)
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        navView = findViewById(R.id.nav_view)
        val content = findViewById<View>(R.id.main_content)

        // Pantalla de borde a borde: se deja espacio para las barras del sistema
        ViewCompat.setOnApplyWindowInsetsListener(content) { v, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
        // Íconos claros en la barra de estado (fondo verde)
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = false

        val host = supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = host.navController

        // Pantallas principales: muestran ☰ en lugar de ←
        val config = AppBarConfiguration(
            setOf(
                R.id.homeFragment,
                R.id.clientesFragment,
                R.id.productosFragment,
                R.id.noticiasFragment,
                R.id.revistasFragment,
                R.id.videosFragment,
                R.id.tiktokFragment
            ),
            drawer
        )
        NavigationUI.setupWithNavController(toolbar, navController, config)
        NavigationUI.setupWithNavController(navView, navController)

        // Opciones del menú lateral. No se usa el "guardar/restaurar historial" automático
        // de Navigation: así "Inicio" siempre abre Inicio (antes podía reabrir Clientes).
        navView.setNavigationItemSelectedListener { item ->
            navController.navigate(item.itemId, null, opcionesMenu(item.itemId))
            drawer.closeDrawer(GravityCompat.START)
            true
        }

        // Tocar el nombre o la flecha de la cabecera despliega los perfiles
        val header = navView.getHeaderView(0)
        val ivFlecha = header.findViewById<ImageView>(R.id.iv_flecha_perfil)
        header.findViewById<LinearLayout>(R.id.layout_selector_perfil).setOnClickListener { anchor ->
            ivFlecha.animate().rotation(180f).setDuration(150).start()
            val popup = PopupMenu(this, anchor)
            Perfil.entries.forEachIndexed { i, p -> popup.menu.add(0, i, i, p.rol) }
            popup.setOnMenuItemClickListener { item ->
                drawer.closeDrawer(GravityCompat.START)
                aplicarPerfil(Perfil.entries[item.itemId])
                true
            }
            popup.setOnDismissListener { ivFlecha.animate().rotation(0f).setDuration(150).start() }
            popup.show()
        }

        toolbar.inflateMenu(R.menu.toolbar_menu)
        toolbar.setOnMenuItemClickListener { item ->
            if (item.itemId == R.id.action_info) {
                Toast.makeText(this, "UTEQ App · ${Sesion.perfil(this).rol}", Toast.LENGTH_SHORT).show()
                true
            } else {
                false
            }
        }

        // Atrás: cierra primero el menú lateral si está abierto
        val cerrarMenu = object : OnBackPressedCallback(false) {
            override fun handleOnBackPressed() {
                drawer.closeDrawer(GravityCompat.START)
            }
        }
        onBackPressedDispatcher.addCallback(this, cerrarMenu)
        drawer.addDrawerListener(object : DrawerLayout.SimpleDrawerListener() {
            override fun onDrawerSlide(view: View, offset: Float) {
                cerrarMenu.isEnabled = offset > 0f
            }

            override fun onDrawerClosed(view: View) {
                cerrarMenu.isEnabled = false
            }
        })

        // Se abre con el último perfil usado (la primera vez: Visitante)
        aplicarPerfil(Sesion.perfil(this), volverAInicio = false)
    }

    /**
     * Cómo se abre una sección principal: Inicio queda siempre debajo,
     * y al tocar Inicio se vuelve a él limpiando lo que hubiera encima.
     */
    fun opcionesMenu(destino: Int): NavOptions =
        NavOptions.Builder()
            .setLaunchSingleTop(true)
            .setPopUpTo(R.id.homeFragment, destino == R.id.homeFragment)
            .build()

    /**
     * Cambia de perfil: menú lateral, foto, nombre y rol de la cabecera.
     * Por defecto vuelve a Inicio y limpia el historial de pantallas.
     */
    fun aplicarPerfil(perfil: Perfil, volverAInicio: Boolean = true) {
        Sesion.guardar(this, perfil)

        val header = navView.getHeaderView(0)
        header.findViewById<TextView>(R.id.tv_nombre_usuario).text = perfil.nombre
        header.findViewById<TextView>(R.id.tv_rol_usuario).text = perfil.rol
        header.findViewById<CircleImageView>(R.id.profile_image).setImageResource(perfil.foto)

        navView.menu.clear()
        navView.inflateMenu(perfil.menu)

        if (volverAInicio) {
            val limpiar = NavOptions.Builder().setPopUpTo(R.id.nav_graph, true).build()
            navController.navigate(R.id.homeFragment, null, limpiar)
        }
        val actual = navController.currentDestination?.id
        if (actual != null && navView.menu.findItem(actual) != null) navView.setCheckedItem(actual)
    }
}
