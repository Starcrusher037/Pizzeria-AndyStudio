package com.gourmet.pizzeriaapp.repository

import com.gourmet.pizzeriaapp.model.Producto
import com.gourmet.pizzeriaapp.service.InventarioService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Implementacion en memoria de [InventarioRepository] respaldada por [InventarioService].
 */
class InMemoryInventarioRepository : InventarioRepository {

    private val _stock = MutableStateFlow(InventarioService.consultarStock())
    override val stock: StateFlow<Map<String, Int>> = _stock.asStateFlow()

    override fun consultarStock(): Map<String, Int> {
        val actual = InventarioService.consultarStock()
        _stock.value = actual
        return actual
    }

    override fun verificarDisponibilidad(productos: List<Producto>): Pair<Boolean, List<String>> {
        return InventarioService.verificarDisponibilidadDetalle(productos)
    }

    override fun descontarIngredientes(productos: List<Producto>) {
        InventarioService.descontarIngredientesPedido(productos)
        _stock.value = InventarioService.consultarStock()
    }

    override fun reabastecerIngrediente(ingrediente: String, cantidad: Int) {
        InventarioService.reabastecer(ingrediente, cantidad)
        _stock.value = InventarioService.consultarStock()
    }

    override fun reabastecerTodo(cantidadPorIngrediente: Int) {
        InventarioService.reabastecerTodo(cantidadPorIngrediente)
        _stock.value = InventarioService.consultarStock()
    }
}
