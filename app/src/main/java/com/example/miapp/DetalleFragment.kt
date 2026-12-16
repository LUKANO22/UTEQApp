package com.example.miapp

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment

/** Detalle de un cliente: recibe sus datos desde ClientesFragment. */
class DetalleFragment : Fragment(R.layout.fragment_detalle) {

    companion object {
        const val NOMBRE = "nombre"
        const val TIPO = "tipo"
        const val CORREO = "correo"
        const val TELEFONO = "telefono"
        const val CIUDAD = "ciudad"
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        fun poner(id: Int, clave: String) {
            view.findViewById<TextView>(id).text = arguments?.getString(clave).orEmpty().ifBlank { "—" }
        }
        poner(R.id.tvDetalleNombre, NOMBRE)
        poner(R.id.tvDetalleTipo, TIPO)
        poner(R.id.tvDetalleCorreo, CORREO)
        poner(R.id.tvDetalleTelefono, TELEFONO)
        poner(R.id.tvDetalleCiudad, CIUDAD)
    }
}
