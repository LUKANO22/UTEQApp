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
import androidx.core.view.WindowInsetsCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.NavigationUI
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.navigation.NavigationView
import de.hdodenhof.circleimageview.CircleImageView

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

        ViewCompat.setOnApplyWindowInsetsListener(content) { v, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        val host = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = host.navController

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

        // Configurar clic en el nombre / flechita de la cabecera para desplegar perfiles
        val headerView = navView.getHeaderView(0)
        val layoutSelector = headerView.findViewById<LinearLayout>(R.id.layout_selector_perfil)
        val ivFlecha = headerView.findViewById<ImageView>(R.id.iv_flecha_perfil)

        layoutSelector.setOnClickListener { anchor ->
            ivFlecha.animate().rotation(180f).setDuration(150).start()

            val popup = PopupMenu(this, anchor)
            popup.menu.add(0, 1, 0, "Externo (Visitante)")
            popup.menu.add(0, 2, 1, "Estudiante UTEQ")
            popup.menu.add(0, 3, 2, "Profesor / Docente")

            popup.setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    1 -> aplicarPerfil("EXTERNO")
                    2 -> aplicarPerfil("ESTUDIANTE")
                    3 -> aplicarPerfil("PROFESOR")
                }
                true
            }

            popup.setOnDismissListener {
                ivFlecha.animate().rotation(0f).setDuration(150).start()
            }

            popup.show()
        }

        toolbar.inflateMenu(R.menu.toolbar_menu)
        toolbar.setOnMenuItemClickListener { item ->
            if (item.itemId == R.id.action_info) {
                Toast.makeText(this, "Mi App UTEQ", Toast.LENGTH_SHORT).show()
                true
            } else {
                false
            }
        }

        val closeDrawer = object : OnBackPressedCallback(false) {
            override fun handleOnBackPressed() {
                drawer.closeDrawer(GravityCompat.START)
            }
        }
        onBackPressedDispatcher.addCallback(this, closeDrawer)

        drawer.addDrawerListener(object : DrawerLayout.SimpleDrawerListener() {
            override fun onDrawerSlide(view: View, offset: Float) {
                closeDrawer.isEnabled = offset > 0f
            }

            override fun onDrawerClosed(view: View) {
                closeDrawer.isEnabled = false
            }
        })
        closeDrawer.isEnabled = drawer.isDrawerVisible(GravityCompat.START)

        // Iniciar automáticamente en el perfil Externo sin mostrar diálogos
        aplicarPerfil("EXTERNO")
    }

    private fun aplicarPerfil(perfil: String) {
        val headerView = navView.getHeaderView(0)
        val tvNombre = headerView.findViewById<TextView>(R.id.tv_nombre_usuario)
        val tvRol = headerView.findViewById<TextView>(R.id.tv_rol_usuario)
        val imgPerfil = headerView.findViewById<CircleImageView>(R.id.profile_image)

        navView.menu.clear()

        when (perfil) {
            "EXTERNO" -> {
                navView.inflateMenu(R.menu.drawer_menu_externo)
                tvNombre.text = "Visitante"
                tvRol.text = "Perfil: Externo"
                imgPerfil.setImageResource(R.drawable.user)
            }
            "ESTUDIANTE" -> {
                navView.inflateMenu(R.menu.drawer_menu)
                tvNombre.text = "Diego Lucas"
                tvRol.text = "Perfil: Estudiante UTEQ"
                imgPerfil.setImageResource(R.drawable.mi_foto)
            }
            "PROFESOR" -> {
                navView.inflateMenu(R.menu.drawer_menu_profesor)
                tvNombre.text = "Ing. Docente UTEQ"
                tvRol.text = "Perfil: Profesor"
                imgPerfil.setImageResource(R.drawable.user)
            }
        }

        navController.navigate(R.id.homeFragment)
        navView.setCheckedItem(R.id.homeFragment)
    }
}