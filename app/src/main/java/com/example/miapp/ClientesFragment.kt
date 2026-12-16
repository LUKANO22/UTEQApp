package com.example.miapp

import androidx.core.os.bundleOf
import androidx.navigation.fragment.findNavController

/**
 * Clientes (en el perfil Profesor aparece como "Estudiantes / Tutorías").
 * Toca una fila para ver el detalle.
 * Datos de ejemplo: reemplázalos por los de tu base de datos.
 */
class ClientesFragment : ListaFragment(R.layout.fragment_clientes) {

    private val clientes = (1..5).map {
        Cliente(
            nombre = "Cliente $it",
            tipo = if (it % 2 == 0) "Empresa" else "Persona natural",
            correo = "cliente$it@ejemplo.com",
            telefono = "09${it}000000$it",
            ciudad = "Quevedo"
        )
    }

    override fun cargar() {
        rv.adapter = Adaptador(clientes, R.layout.item_simple) { v, c ->
            Tarjetas.simple(v, R.drawable.ic_person, c.nombre, "${c.tipo} · ${c.ciudad}", true) {
                findNavController().navigate(
                    R.id.action_clientes_to_detalle,
                    bundleOf(
                        DetalleFragment.NOMBRE to c.nombre,
                        DetalleFragment.TIPO to c.tipo,
                        DetalleFragment.CORREO to c.correo,
                        DetalleFragment.TELEFONO to c.telefono,
                        DetalleFragment.CIUDAD to c.ciudad
                    )
                )
            }
        }
        estado("${clientes.size} registros · ${getString(R.string.datos_ejemplo)}")
    }
}
