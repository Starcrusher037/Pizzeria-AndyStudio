package com.gourmet.pizzeriaapp.repository

import com.gourmet.pizzeriaapp.model.ActividadSistema
import com.gourmet.pizzeriaapp.model.EstadoActividad
import com.gourmet.pizzeriaapp.model.TipoActividad
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Implementacion en memoria de [ActividadRepository] para auditar y gestionar
 * eventos e interacciones del sistema.
 */
class InMemoryActividadRepository : ActividadRepository {

    private var siguienteId = 3
    private val _actividades = MutableStateFlow(
        listOf(
            ActividadSistema(
                idActividad = 2,
                tipo = TipoActividad.PEDIDO,
                titulo = "Pedido #100 entregado",
                descripcion = "Entrega completada por Andrea Soto dentro del tiempo estimado.",
                entidadTipo = "Pedido",
                entidadId = "100",
                usuarioResponsable = "Andrea Soto",
                estado = EstadoActividad.COMPLETADA
            ),
            ActividadSistema(
                idActividad = 1,
                tipo = TipoActividad.CLIENTE,
                titulo = "Registro de cliente frecuente",
                descripcion = "Cliente Valentina Carrasco registrada con preferencia de masa delgada.",
                entidadTipo = "Cliente",
                entidadId = "Valentina Carrasco",
                usuarioResponsable = "Administrador Pizzería",
                estado = EstadoActividad.COMPLETADA
            )
        )
    )
    override val actividades: StateFlow<List<ActividadSistema>> = _actividades.asStateFlow()

    override fun registrarActividad(
        tipo: TipoActividad,
        titulo: String,
        descripcion: String,
        entidadTipo: String,
        entidadId: String,
        usuarioResponsable: String,
        estado: EstadoActividad
    ): ActividadSistema {
        val nueva = ActividadSistema(
            idActividad = siguienteId++,
            tipo = tipo,
            titulo = titulo.trim(),
            descripcion = descripcion.trim(),
            entidadTipo = entidadTipo,
            entidadId = entidadId,
            usuarioResponsable = usuarioResponsable,
            estado = estado
        )
        _actividades.update { actual -> listOf(nueva) + actual }
        return nueva
    }

    override fun actualizarActividad(
        idActividad: Int,
        nuevoTitulo: String,
        nuevaDescripcion: String,
        nuevoEstado: EstadoActividad
    ): Boolean {
        var encontrada = false
        _actividades.update { lista ->
            lista.map { item ->
                if (item.idActividad == idActividad) {
                    encontrada = true
                    item.copy(
                        titulo = nuevoTitulo.trim(),
                        descripcion = nuevaDescripcion.trim(),
                        estado = nuevoEstado
                    )
                } else {
                    item
                }
            }
        }
        return encontrada
    }

    override fun eliminarActividad(idActividad: Int): Boolean {
        val antes = _actividades.value.size
        _actividades.update { lista -> lista.filterNot { it.idActividad == idActividad } }
        return _actividades.value.size < antes
    }

    override fun obtenerPorEntidad(entidadTipo: String, entidadId: String): List<ActividadSistema> {
        return _actividades.value.filter {
            it.entidadTipo.equals(entidadTipo, ignoreCase = true) &&
                it.entidadId.equals(entidadId, ignoreCase = true)
        }
    }
}
