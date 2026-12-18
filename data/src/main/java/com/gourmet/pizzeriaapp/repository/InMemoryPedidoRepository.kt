package com.gourmet.pizzeriaapp.repository

import com.gourmet.pizzeriaapp.model.Cliente
import com.gourmet.pizzeriaapp.model.Pedido
import com.gourmet.pizzeriaapp.model.Pizza
import com.gourmet.pizzeriaapp.model.Producto
import com.gourmet.pizzeriaapp.model.Repartidor
import com.gourmet.pizzeriaapp.service.PedidoService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.time.LocalDate

/**
 * Implementacion en memoria de [PedidoRepository].
 */
class InMemoryPedidoRepository : PedidoRepository {

    private var siguienteId = 103
    private val _pedidos = MutableStateFlow(crearPedidosIniciales())
    override val pedidos: StateFlow<List<Pedido>> = _pedidos.asStateFlow()

    private fun crearPedidosIniciales(): List<Pedido> {
        val cliente1 = Cliente(
            nombre = "Valentina Carrasco",
            telefono = "+56 (987) 654-3210",
            email = "cliente@pizzeria.com",
            direccion = "Av. Las Heras 1234, Providencia",
            preferenciasCompra = "Masa delgada, sin aceitunas"
        )
        val cliente2 = Cliente(
            nombre = "Matías Valenzuela",
            telefono = "+56 (912) 345-6789",
            email = "matias.v@correo.cl",
            direccion = "Av. Apoquindo 4200, Las Condes",
            preferenciasCompra = "Extra queso mozzarella"
        )
        val repartidorDemo = PedidoService.obtenerRepartidores().getOrNull(1)

        val pedidoActivo = Pedido(
            idPedido = 102,
            cliente = cliente1,
            productos = listOf(
                Pizza("Margherita Artesanal (Mediana)", 9990.0, listOf("Salsa San Marzano", "Mozzarella fior di latte", "Albahaca fresca")),
                Producto("Limonada Italiana", 2800.0, emptyList(), "Bebidas")
            ),
            estadoInicial = "En preparacion",
            notas = "Masa bien dorada",
            fecha = LocalDate.now(),
            tipoEntrega = "Domicilio",
            preferenciasEntrega = "Timbre 4B, entrega sin contacto"
        )

        val pedidoEntregado = Pedido(
            idPedido = 101,
            cliente = cliente2,
            productos = listOf(
                Pizza("Pepperoni Diavola (Grande)", 12990.0, listOf("Pepperoni artesanal", "Mozzarella fundida", "Chile quebrado"))
            ),
            estadoInicial = "Entregado",
            notas = "Llamar al llegar",
            fecha = LocalDate.now().minusDays(2),
            tipoEntrega = "Domicilio",
            preferenciasEntrega = "Conserjería edificio",
            repartidorAsignado = repartidorDemo
        )

        return listOf(pedidoActivo, pedidoEntregado)
    }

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
                    if (nuevoEstado.equals("Entregado", ignoreCase = true) ||
                        nuevoEstado.equals("Listo", ignoreCase = true) ||
                        nuevoEstado.equals("Cancelado", ignoreCase = true)
                    ) {
                        PedidoService.liberarRepartidor(pedido.repartidorAsignado)
                    }
                    Pedido(
                        idPedido = pedido.idPedido,
                        cliente = pedido.cliente,
                        productos = pedido.productos,
                        estadoInicial = pedido.estadoPedido,
                        notas = pedido.notas,
                        fecha = pedido.fecha,
                        tipoEntrega = pedido.tipoEntrega,
                        preferenciasEntrega = pedido.preferenciasEntrega,
                        repartidorAsignado = pedido.repartidorAsignado
                    )
                } else {
                    pedido
                }
            }
        }
    }

    override fun actualizarPedido(
        idPedido: Int,
        notas: String?,
        tipoEntrega: String,
        preferenciasEntrega: String?
    ): Boolean {
        var encontrado = false
        _pedidos.update { lista ->
            lista.map { pedido ->
                if (pedido.idPedido == idPedido) {
                    encontrado = true
                    Pedido(
                        idPedido = pedido.idPedido,
                        cliente = pedido.cliente,
                        productos = pedido.productos,
                        estadoInicial = pedido.estadoPedido,
                        notas = notas?.ifBlank { null },
                        fecha = pedido.fecha,
                        tipoEntrega = tipoEntrega,
                        preferenciasEntrega = preferenciasEntrega?.ifBlank { null },
                        repartidorAsignado = pedido.repartidorAsignado
                    )
                } else {
                    pedido
                }
            }
        }
        return encontrado
    }

    override fun eliminarPedido(idPedido: Int): Boolean {
        val pedidoEliminado = _pedidos.value.find { it.idPedido == idPedido } ?: return false
        PedidoService.liberarRepartidor(pedidoEliminado.repartidorAsignado)
        _pedidos.update { lista -> lista.filterNot { it.idPedido == idPedido } }
        return true
    }

    override fun asignarRepartidorAPedido(idPedido: Int, idRepartidor: Int?): Repartidor? {
        val pedidoExistente = _pedidos.value.find { it.idPedido == idPedido } ?: return null
        PedidoService.liberarRepartidor(pedidoExistente.repartidorAsignado)
        val repartidor = PedidoService.asignarRepartidorPorId(idRepartidor) ?: return null
        _pedidos.update { lista ->
            lista.map { pedido ->
                if (pedido.idPedido == idPedido) {
                    val nuevoEstado = if (pedido.estadoPedido == "En preparacion" || pedido.estadoPedido == "En el horno" || pedido.estadoPedido == "Listo") {
                        "En camino"
                    } else {
                        pedido.estadoPedido
                    }
                    Pedido(
                        idPedido = pedido.idPedido,
                        cliente = pedido.cliente,
                        productos = pedido.productos,
                        estadoInicial = nuevoEstado,
                        notas = pedido.notas,
                        fecha = pedido.fecha,
                        tipoEntrega = pedido.tipoEntrega,
                        preferenciasEntrega = pedido.preferenciasEntrega,
                        repartidorAsignado = repartidor
                    )
                } else {
                    pedido
                }
            }
        }
        return repartidor
    }

    override fun obtenerRepartidores(): List<Repartidor> = PedidoService.obtenerRepartidores()

    override fun asignarRepartidor(pedido: Pedido): Repartidor? = PedidoService.asignarRepartidor(pedido)

    override fun notificarCliente(pedido: Pedido): String = PedidoService.notificarCliente(pedido)
}
