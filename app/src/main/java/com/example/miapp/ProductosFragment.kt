package com.example.miapp

/**
 * Productos / servicios (en el perfil Visitante: "Servicios y productos").
 * Datos de ejemplo: reemplázalos por los reales.
 */
class ProductosFragment : ListaFragment(R.layout.fragment_productos) {

    private val productos = (1..6).map { Producto("Producto $it", "Descripción del producto $it") }

    override fun cargar() {
        rv.adapter = Adaptador(productos, R.layout.item_simple) { v, p ->
            Tarjetas.simple(v, R.drawable.ic_inventory, p.nombre, p.detalle, false, null)
        }
        estado("${productos.size} registros · ${getString(R.string.datos_ejemplo)}")
    }
}
