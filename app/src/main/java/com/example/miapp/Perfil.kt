package com.example.miapp

import android.content.Context

/**
 * Los 3 perfiles de la app. Cada uno define el nombre que se muestra,
 * su foto, su menú lateral y el texto de bienvenida de Inicio.
 */
enum class Perfil(
    val nombre: String,
    val rol: String,
    val foto: Int,
    val menu: Int,
    val bienvenida: String
) {
    ESTUDIANTE(
        "Diego Lucas", "Estudiante UTEQ", R.drawable.mi_foto, R.menu.drawer_menu,
        "Noticias, revistas y recursos para tu carrera."
    ),
    PROFESOR(
        "Ing. Docente UTEQ", "Profesor / Docente", R.drawable.user, R.menu.drawer_menu_profesor,
        "Revistas científicas, tutorías y novedades."
    ),
    EXTERNO(
        "Visitante", "Visitante externo", R.drawable.user, R.menu.drawer_menu_externo,
        "Conoce la UTEQ: noticias, servicios y más."
    );

    /** Primer nombre para el saludo ("Hola, Diego"). */
    val nombreCorto: String
        get() = if (this == PROFESOR) "Docente" else nombre.substringBefore(' ')
}

/** Recuerda el perfil elegido aunque se cierre la app. */
object Sesion {
    private const val PREFS = "sesion"
    private const val CLAVE = "perfil"

    fun perfil(c: Context): Perfil {
        val guardado = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(CLAVE, null)
        return Perfil.entries.firstOrNull { it.name == guardado } ?: Perfil.EXTERNO
    }

    fun guardar(c: Context, p: Perfil) {
        c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(CLAVE, p.name).apply()
    }
}
