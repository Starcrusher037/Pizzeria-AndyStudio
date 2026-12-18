package com.gourmet.pizzeriaapp.repository

import com.gourmet.pizzeriaapp.model.ActividadSistema
import com.gourmet.pizzeriaapp.model.EstadoActividad
import com.gourmet.pizzeriaapp.model.TipoActividad
import kotlinx.coroutines.flow.StateFlow

/**
 * Contrato para el registro y seguimiento de actividades e interacciones del sistema.
 */
interface ActividadRepository {
    val actividades: StateFlow<List<ActividadSistema>>

    fun registrarActividad(
        tipo: TipoActividad,
        titulo: String,
        descripcion: String,
        entidadTipo: String = "Sistema",
        entidadId: String = "-",
        usuarioResponsable: String = "Sistema",
        estado: EstadoActividad = EstadoActividad.REGISTRADA
    ): ActividadSistema

    fun actualizarActividad(
        idActividad: Int,
        nuevoTitulo: String,
        nuevaDescripcion: String,
        nuevoEstado: EstadoActividad
    ): Boolean

    fun eliminarActividad(idActividad: Int): Boolean

    fun obtenerPorEntidad(entidadTipo: String, entidadId: String): List<ActividadSistema>
}
