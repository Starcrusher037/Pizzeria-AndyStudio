package com.gourmet.pizzeriaapp.repository

import com.gourmet.pizzeriaapp.model.NotificacionSistema
import com.gourmet.pizzeriaapp.model.TipoNotificacion
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Implementacion en memoria de [NotificacionRepository] para alertas automaticas
 * de pedidos y promociones especiales.
 */
class InMemoryNotificacionRepository : NotificacionRepository {

    private var siguienteId = 3
    private val _notificaciones = MutableStateFlow(
        listOf(
            NotificacionSistema(
                idNotificacion = 2,
                titulo = "¡Promo 2x1 en Pizzas Clásicas!",
                mensaje = "Aprovecha hoy dos pizzas Margarita o Pepperoni al precio de una.",
                tipo = TipoNotificacion.PROMOCION,
                leida = false
            ),
            NotificacionSistema(
                idNotificacion = 1,
                titulo = "Pedido #100 Entregado",
                mensaje = "Tu pedido anterior fue entregado con éxito. ¡Gracias por preferirnos!",
                tipo = TipoNotificacion.ESTADO_PEDIDO,
                leida = true,
                pedidoId = 100
            )
        )
    )
    override val notificaciones: StateFlow<List<NotificacionSistema>> = _notificaciones.asStateFlow()

    override fun emitirNotificacion(
        titulo: String,
        mensaje: String,
        tipo: TipoNotificacion,
        pedidoId: Int?,
        destinatarioEmail: String?
    ): NotificacionSistema {
        val nueva = NotificacionSistema(
            idNotificacion = siguienteId++,
            titulo = titulo,
            mensaje = mensaje,
            tipo = tipo,
            leida = false,
            pedidoId = pedidoId,
            destinatarioEmail = destinatarioEmail
        )
        _notificaciones.update { actual -> listOf(nueva) + actual }
        return nueva
    }

    override fun marcarComoLeida(idNotificacion: Int) {
        _notificaciones.update { lista ->
            lista.map { if (it.idNotificacion == idNotificacion) it.copy(leida = true) else it }
        }
    }

    override fun marcarTodasComoLeidas() {
        _notificaciones.update { lista ->
            lista.map { it.copy(leida = true) }
        }
    }

    override fun eliminarNotificacion(idNotificacion: Int) {
        _notificaciones.update { lista ->
            lista.filterNot { it.idNotificacion == idNotificacion }
        }
    }
}
