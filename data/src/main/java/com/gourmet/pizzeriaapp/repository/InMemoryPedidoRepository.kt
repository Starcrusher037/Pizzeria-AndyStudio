package com.gourmet.pizzeriaapp.repository

import com.gourmet.pizzeriaapp.model.Pedido
import com.gourmet.pizzeriaapp.model.Repartidor
import com.gourmet.pizzeriaapp.service.PedidoService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Implementacion en memoria de [PedidoRepository].
 */
class InMemoryPedidoRepository : PedidoRepository {

    private var siguienteId = 101
    private val _pedidos = MutableStateFlow<List<Pedido>>(emptyList())
    override val pedidos: StateFlow<List<Pedido>> = _pedidos.asStateFlow()

    override fun obtenerPedidos(): List<Pedido> = _pedidos.value

    override fun generarSiguienteId(): Int = siguienteId++

    override fun guardarPedido(pedido: Pedido) {
        _pedidos.update { actual -> listOf(pedido) + actual }
    }

    override fun actualizarEstadoPedido(idPedido: Int, nuevoEstado: String) {
        _pedidos.update { lista ->
            lista.map { pedido ->
                if (pedido.idPedido == idPedido) {
                    pedido.cambiarEstadoPedido(nuevoEstado)
                    Pedido(
                        idPedido = pedido.idPedido,
                        cliente = pedido.cliente,
                        productos = pedido.productos,
                        estadoInicial = nuevoEstado,
                        notas = pedido.notas,
                        fecha = pedido.fecha
                    )
                } else {
                    pedido
                }
            }
        }
    }

    override fun obtenerRepartidores(): List<Repartidor> = PedidoService.obtenerRepartidores()

    override fun asignarRepartidor(pedido: Pedido): Repartidor? = PedidoService.asignarRepartidor(pedido)

    override fun notificarCliente(pedido: Pedido): String = PedidoService.notificarCliente(pedido)
}
