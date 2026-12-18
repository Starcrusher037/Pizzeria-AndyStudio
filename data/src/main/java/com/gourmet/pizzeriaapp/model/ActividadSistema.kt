package com.gourmet.pizzeriaapp.model

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * Categorias de eventos y actividades registradas en el sistema.
 */
enum class TipoActividad(val etiqueta: String) {
    PEDIDO("Pedido"),
    CLIENTE("Cliente"),
    ENTREGA("Entrega"),
    AUTENTICACION("Autenticacion"),
    NOTIFICACION("Notificacion"),
    INTERACCION("Interaccion")
}

/**
 * Estados de seguimiento de una actividad o evento.
 */
enum class EstadoActividad(val etiqueta: String) {
    REGISTRADA("Registrada"),
    EN_SEGUIMIENTO("En seguimiento"),
    COMPLETADA("Completada")
}

/**
 * Registro auditable de una actividad, evento o interaccion asociada a una entidad del sistema.
 */
data class ActividadSistema(
    val idActividad: Int,
    val tipo: TipoActividad,
    val titulo: String,
    val descripcion: String,
    val entidadTipo: String,
    val entidadId: String,
    val usuarioResponsable: String,
    val fechaHora: String = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")),
    val estado: EstadoActividad = EstadoActividad.REGISTRADA
)
