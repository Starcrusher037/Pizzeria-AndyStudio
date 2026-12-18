package com.gourmet.pizzeriaapp.service

import com.gourmet.pizzeriaapp.model.Pedido
import com.gourmet.pizzeriaapp.model.Repartidor

object PedidoService {

    private val repartidoresDisponibles: List<Repartidor> = listOf(
        Repartidor(1, "Carlos Gómez", "(999) 111-2222", "carlos@pizzeria.com", distanciaKm = 3.5),
        Repartidor(2, "Andrea Soto", "(999) 333-4444", "andrea@pizzeria.com", distanciaKm = 1.2),
        Repartidor(3, "Felipe Rivas", "(999) 555-6666", "felipe@pizzeria.com", distanciaKm = 4.8)
    )

    private const val DISTANCIA_UMBRAL_CERCANA = 2.5

    fun obtenerRepartidores(): List<Repartidor> = repartidoresDisponibles

    fun buscarRepartidorPorId(idRepartidor: Int): Repartidor? =
        repartidoresDisponibles.find { it.idRepartidor == idRepartidor }

    fun asignarRepartidor(pedido: Pedido): Repartidor? {
        val repartidor = repartidoresDisponibles.find { it.disponible && it.distanciaKm <= DISTANCIA_UMBRAL_CERCANA }
            ?: repartidoresDisponibles.find { it.disponible }
        return repartidor
    }

    fun asignarRepartidorPorId(idRepartidor: Int?): Repartidor? {
        val elegido = if (idRepartidor != null) {
            repartidoresDisponibles.find { it.idRepartidor == idRepartidor && it.disponible }
        } else {
            repartidoresDisponibles.find { it.disponible && it.distanciaKm <= DISTANCIA_UMBRAL_CERCANA }
                ?: repartidoresDisponibles.find { it.disponible }
        }
        elegido?.asignar()
        return elegido
    }

    fun liberarRepartidor(repartidor: Repartidor?) {
        repartidor?.liberar()
    }

    fun notificarCliente(pedido: Pedido): String {
        return pedido.cliente.email?.let { correoValido ->
            "Notificación enviada a $correoValido: El pedido #${pedido.idPedido} se encuentra en estado '${pedido.estadoPedido}'."
        } ?: "Notificación: El cliente no posee correo electrónico registrado. Se omite el envío digital."
    }
}
