package com.jarabrama.tienda.ui.screens

import java.util.Locale

enum class EstadoLote {
    VENCIDO,
    VIGENTE,
    POR_VENCER,
    STOCK_BAJO,
}

data class LoteInventario(
    val codigo: String,
    val cantidad: Int,
    val fechaVencimiento: String? = null,
    val stockMinimo: Int? = null,
    val estado: EstadoLote,
)

data class ProductoInventario(
    val nombre: String,
    val categoria: String,
    val costo: Int,
    val precio: Int,
    val lotes: List<LoteInventario>,
)

val CategoriasInventario = listOf("Todos", "Lácteos", "Panadería", "Embutidos", "Granos")

val CategoriasProducto = CategoriasInventario.drop(1)

fun Int.asPrecio(): String =
    "$" + String.format(Locale.US, "%,d", this).replace(',', '.')

fun LoteInventario.asDetalle(): String = buildString {
    append("Lote ").append(codigo).append(" · ").append(cantidad).append(" uds")
    fechaVencimiento?.let { append(" · ").append(it) }
    stockMinimo?.let { append(" (mín. ").append(it).append(")") }
}
