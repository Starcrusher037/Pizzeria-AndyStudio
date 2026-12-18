package com.gourmet.pizzeriaapp.uimodule.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gourmet.pizzeriaapp.model.ActividadSistema
import com.gourmet.pizzeriaapp.model.EstadoActividad
import com.gourmet.pizzeriaapp.model.TipoActividad
import com.gourmet.pizzeriaapp.repository.ActividadRepository
import com.gourmet.pizzeriaapp.repository.RepositoryProvider
import com.gourmet.pizzeriaapp.util.ValidadorEntrada
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/**
 * ViewModel para consultar, filtrar, registrar, actualizar y eliminar
 * registros de actividades e interacciones del sistema.
 */
class ActividadesViewModel(
    private val actividadRepository: ActividadRepository,
    coroutineScope: CoroutineScope? = null
) : ViewModel() {

    constructor() : this(RepositoryProvider.actividadRepository)

    private val scope: CoroutineScope = coroutineScope ?: viewModelScope

    private val _busqueda = MutableStateFlow("")
    val busqueda: StateFlow<String> = _busqueda.asStateFlow()

    private val _tipoFiltro = MutableStateFlow<TipoActividad?>(null)
    val tipoFiltro: StateFlow<TipoActividad?> = _tipoFiltro.asStateFlow()

    val actividadesFiltradas: StateFlow<List<ActividadSistema>> = combine(
        actividadRepository.actividades,
        _busqueda,
        _tipoFiltro
    ) { lista, query, tipo ->
        lista.filter { act ->
            val coincideTipo = tipo == null || act.tipo == tipo
            val coincideTexto = query.isBlank() ||
                act.titulo.contains(query, ignoreCase = true) ||
                act.descripcion.contains(query, ignoreCase = true) ||
                act.entidadId.contains(query, ignoreCase = true) ||
                act.usuarioResponsable.contains(query, ignoreCase = true)
            coincideTipo && coincideTexto
        }
    }.stateIn(
        scope = scope,
        started = SharingStarted.Eagerly,
        initialValue = actividadRepository.actividades.value
    )

    var mensajeEstado by mutableStateOf<String?>(null)

    fun actualizarBusqueda(query: String) {
        _busqueda.value = query
    }

    fun seleccionarTipoFiltro(tipo: TipoActividad?) {
        _tipoFiltro.value = tipo
    }

    fun registrarActividad(
        tipo: TipoActividad,
        titulo: String,
        descripcion: String,
        entidadTipo: String,
        entidadId: String,
        usuarioResponsable: String,
        estado: EstadoActividad
    ): Boolean {
        val vTitulo = ValidadorEntrada.validarTextoNoVacio(titulo, "Título")
        if (vTitulo.isFailure) {
            mensajeEstado = vTitulo.exceptionOrNull()?.message
            return false
        }
        val vDesc = ValidadorEntrada.validarTextoNoVacio(descripcion, "Descripción")
        if (vDesc.isFailure) {
            mensajeEstado = vDesc.exceptionOrNull()?.message
            return false
        }

        actividadRepository.registrarActividad(
            tipo = tipo,
            titulo = vTitulo.getOrThrow(),
            descripcion = vDesc.getOrThrow(),
            entidadTipo = entidadTipo.ifBlank { "General" },
            entidadId = entidadId.ifBlank { "-" },
            usuarioResponsable = usuarioResponsable.ifBlank { "Personal Autorizado" },
            estado = estado
        )
        mensajeEstado = "Actividad registrada en la bitácora."
        return true
    }

    fun actualizarActividad(
        idActividad: Int,
        nuevoTitulo: String,
        nuevaDescripcion: String,
        nuevoEstado: EstadoActividad
    ): Boolean {
        val vTitulo = ValidadorEntrada.validarTextoNoVacio(nuevoTitulo, "Título")
        if (vTitulo.isFailure) {
            mensajeEstado = vTitulo.exceptionOrNull()?.message
            return false
        }
        val vDesc = ValidadorEntrada.validarTextoNoVacio(nuevaDescripcion, "Descripción")
        if (vDesc.isFailure) {
            mensajeEstado = vDesc.exceptionOrNull()?.message
            return false
        }
        val ok = actividadRepository.actualizarActividad(
            idActividad = idActividad,
            nuevoTitulo = vTitulo.getOrThrow(),
            nuevaDescripcion = vDesc.getOrThrow(),
            nuevoEstado = nuevoEstado
        )
        mensajeEstado = if (ok) "Actividad #$idActividad actualizada." else "No se encontró la actividad."
        return ok
    }

    fun eliminarActividad(idActividad: Int): Boolean {
        val ok = actividadRepository.eliminarActividad(idActividad)
        mensajeEstado = if (ok) "Registro de actividad eliminado." else "No se pudo eliminar el registro."
        return ok
    }

    fun consumirMensaje() {
        mensajeEstado = null
    }
}
