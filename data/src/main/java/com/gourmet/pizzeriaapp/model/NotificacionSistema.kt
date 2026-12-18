package com.gourmet.pizzeriaapp.model

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * Tipos de alertas automaticas emitidas por el sistema.
 */
enum class TipoNotificacion(val etiqueta: String) {
    ESTADO_PEDIDO("Estado de Pedido"),
    PROXIMO_ENTREGA("Proximo a Entregar"),
    PROMOCION("Promocion Especial"),
    SISTEMA("Alerta de Sistema")
}

/**
 * Notificacion interna y de seguimiento para clientes y personal autorizado.
 */
data class NotificacionSistema(
    val idNotificacion: Int,
    val titulo: String,
    val mensaje: String,
    val tipo: TipoNotificacion,
    val fechaHora: String = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM HH:mm")),
    val leida: Boolean = false,
    val pedidoId: Int? = null,
    val destinatarioEmail: String? = null
)
