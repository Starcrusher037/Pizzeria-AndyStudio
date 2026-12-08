package com.gourmet.pizzeriaapp.repository

import com.gourmet.pizzeriaapp.model.Producto
import kotlinx.coroutines.flow.StateFlow

/**
 * Contrato de consulta y actualizacion de stock de ingredientes.
 */
interface InventarioRepository {
    val stock: StateFlow<Map<String, Int>>
    fun consultarStock(): Map<String, Int>
    fun verificarDisponibilidad(productos: List<Producto>): Pair<Boolean, List<String>>
    fun descontarIngredientes(productos: List<Producto>)
    fun reabastecerIngrediente(ingrediente: String, cantidad: Int = 10)
    fun reabastecerTodo(cantidadPorIngrediente: Int = 15)
}
