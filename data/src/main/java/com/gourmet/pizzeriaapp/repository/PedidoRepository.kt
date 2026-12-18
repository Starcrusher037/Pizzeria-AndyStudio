package com.gourmet.pizzeriaapp.repository

import com.gourmet.pizzeriaapp.model.Pedido
import com.gourmet.pizzeriaapp.model.Repartidor
import kotlinx.coroutines.flow.StateFlow

/**
 * Contrato de gestion de pedidos y repartidores.
 */
interface PedidoRepository {
    val pedidos: StateFlow<List<Pedido>>
    fun obtenerPedidos(): List<Pedido>
    fun generarSiguienteId(): Int
    fun guardarPedido(pedido: Pedido)
    fun actualizarEstadoPedido(idPedido: Int, nuevoEstado: String)
    fun actualizarPedido(
        idPedido: Int,
        notas: String?,
        tipoEntrega: String,
        preferenciasEntrega: String?
    ): Boolean = false
    fun eliminarPedido(idPedido: Int): Boolean = false
    fun asignarRepartidorAPedido(idPedido: Int, idRepartidor: Int? = null): Repartidor? = null
    fun obtenerRepartidores(): List<Repartidor>
    fun asignarRepartidor(pedido: Pedido): Repartidor?
    fun notificarCliente(pedido: Pedido): String
}
