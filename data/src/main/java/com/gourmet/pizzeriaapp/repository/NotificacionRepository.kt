package com.gourmet.pizzeriaapp.repository

import com.gourmet.pizzeriaapp.model.NotificacionSistema
import com.gourmet.pizzeriaapp.model.TipoNotificacion
import kotlinx.coroutines.flow.StateFlow

/**
 * Contrato para el envio y consulta de notificaciones automaticas y promocionales.
 */
interface NotificacionRepository {
    val notificaciones: StateFlow<List<NotificacionSistema>>

    fun emitirNotificacion(
        titulo: String,
        mensaje: String,
        tipo: TipoNotificacion,
        pedidoId: Int? = null,
        destinatarioEmail: String? = null
    ): NotificacionSistema

    fun marcarComoLeida(idNotificacion: Int)
    fun marcarTodasComoLeidas()
    fun eliminarNotificacion(idNotificacion: Int)
}
