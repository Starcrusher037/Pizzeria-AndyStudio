package com.gourmet.pizzeriaapp.uimodule.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gourmet.pizzeriaapp.model.Cliente
import com.gourmet.pizzeriaapp.model.EstadoActividad
import com.gourmet.pizzeriaapp.model.TipoActividad
import com.gourmet.pizzeriaapp.repository.ActividadRepository
import com.gourmet.pizzeriaapp.repository.ClienteRepository
import com.gourmet.pizzeriaapp.repository.RepositoryProvider
import com.gourmet.pizzeriaapp.util.ValidadorEntrada
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

enum class OrdenCliente(val etiqueta: String) {
    RECIENTES("Más recientes"),
    NOMBRE_ASC("Nombre A-Z"),
    NOMBRE_DESC("Nombre Z-A")
}

/**
 * ViewModel dedicado a la gestion integral (CRUD, busqueda y ordenamiento) de clientes.
 */
class ClientesViewModel(
    private val clienteRepository: ClienteRepository,
    private val actividadRepository: ActividadRepository,
    coroutineScope: CoroutineScope? = null
) : ViewModel() {

    constructor() : this(
        clienteRepository = RepositoryProvider.clienteRepository,
        actividadRepository = RepositoryProvider.actividadRepository
    )

    private val scope: CoroutineScope = coroutineScope ?: viewModelScope

    private val _busqueda = MutableStateFlow("")
    val busqueda: StateFlow<String> = _busqueda.asStateFlow()

    private val _orden = MutableStateFlow(OrdenCliente.RECIENTES)
    val orden: StateFlow<OrdenCliente> = _orden.asStateFlow()

    val clientesFiltrados: StateFlow<List<Cliente>> = combine(
        clienteRepository.clientes,
        _busqueda,
        _orden
    ) { clientesSet, query, ordenSeleccionado ->
        val lista = clientesSet.toList().filter { cliente ->
            query.isBlank() ||
                cliente.nombre.contains(query, ignoreCase = true) ||
                cliente.direccion.contains(query, ignoreCase = true) ||
                (cliente.telefono?.contains(query, ignoreCase = true) == true) ||
                (cliente.email?.contains(query, ignoreCase = true) == true) ||
                cliente.preferenciasCompra.contains(query, ignoreCase = true)
        }
        when (ordenSeleccionado) {
            OrdenCliente.RECIENTES -> lista.reversed()
            OrdenCliente.NOMBRE_ASC -> lista.sortedBy { it.nombre.lowercase() }
            OrdenCliente.NOMBRE_DESC -> lista.sortedByDescending { it.nombre.lowercase() }
        }
    }.stateIn(
        scope = scope,
        started = SharingStarted.Eagerly,
        initialValue = clienteRepository.obtenerClientes().toList()
    )

    var mensajeEstado by mutableStateOf<String?>(null)
    var esErrorMensaje by mutableStateOf(false)

    fun actualizarBusqueda(query: String) {
        _busqueda.value = query
    }

    fun seleccionarOrden(nuevoOrden: OrdenCliente) {
        _orden.value = nuevoOrden
    }

    fun limpiarMensaje() {
        mensajeEstado = null
        esErrorMensaje = false
    }

    fun registrarCliente(
        nombre: String,
        direccion: String,
        telefono: String?,
        email: String?,
        preferenciasCompra: String
    ): Boolean {
        val vNom = ValidadorEntrada.validarNombre(nombre)
        val vDir = ValidadorEntrada.validarDireccion(direccion)
        val vTel = ValidadorEntrada.validarTelefono(telefono)
        val vMail = ValidadorEntrada.validarEmail(email)

        val error = vNom.exceptionOrNull()?.message
            ?: vDir.exceptionOrNull()?.message
            ?: vTel.exceptionOrNull()?.message
            ?: vMail.exceptionOrNull()?.message

        if (error != null) {
            mensajeEstado = error
            esErrorMensaje = true
            return false
        }

        val nuevo = Cliente(
            nombre = vNom.getOrThrow(),
            telefono = vTel.getOrNull(),
            email = vMail.getOrNull(),
            direccion = vDir.getOrThrow(),
            preferenciasCompra = preferenciasCompra.trim()
        )
        val agregado = clienteRepository.registrarCliente(nuevo)
        return if (agregado) {
            actividadRepository.registrarActividad(
                tipo = TipoActividad.CLIENTE,
                titulo = "Cliente registrado",
                descripcion = "Se agregó a ${nuevo.nombre} (${nuevo.direccion}).",
                entidadTipo = "Cliente",
                entidadId = nuevo.nombre,
                usuarioResponsable = "Personal Autorizado",
                estado = EstadoActividad.COMPLETADA
            )
            mensajeEstado = "Cliente '${nuevo.nombre}' registrado con éxito."
            esErrorMensaje = false
            true
        } else {
            mensajeEstado = "El cliente '${nuevo.nombre}' ya estaba registrado con ese correo."
            esErrorMensaje = true
            false
        }
    }

    fun actualizarCliente(
        original: Cliente,
        nombre: String,
        direccion: String,
        telefono: String?,
        email: String?,
        preferenciasCompra: String
    ): Boolean {
        val vNom = ValidadorEntrada.validarNombre(nombre)
        val vDir = ValidadorEntrada.validarDireccion(direccion)
        val vTel = ValidadorEntrada.validarTelefono(telefono)
        val vMail = ValidadorEntrada.validarEmail(email)

        val error = vNom.exceptionOrNull()?.message
            ?: vDir.exceptionOrNull()?.message
            ?: vTel.exceptionOrNull()?.message
            ?: vMail.exceptionOrNull()?.message

        if (error != null) {
            mensajeEstado = error
            esErrorMensaje = true
            return false
        }

        val actualizado = Cliente(
            nombre = vNom.getOrThrow(),
            telefono = vTel.getOrNull(),
            email = vMail.getOrNull(),
            direccion = vDir.getOrThrow(),
            preferenciasCompra = preferenciasCompra.trim()
        )
        val ok = clienteRepository.actualizarCliente(original, actualizado)
        return if (ok) {
            actividadRepository.registrarActividad(
                tipo = TipoActividad.CLIENTE,
                titulo = "Cliente actualizado",
                descripcion = "Se actualizaron los datos de ${actualizado.nombre}.",
                entidadTipo = "Cliente",
                entidadId = actualizado.nombre,
                usuarioResponsable = "Personal Autorizado",
                estado = EstadoActividad.COMPLETADA
            )
            mensajeEstado = "Datos de '${actualizado.nombre}' actualizados."
            esErrorMensaje = false
            true
        } else {
            mensajeEstado = "No se pudo actualizar: ya existe otro cliente con ese nombre y correo."
            esErrorMensaje = true
            false
        }
    }

    fun eliminarCliente(cliente: Cliente): Boolean {
        val ok = clienteRepository.eliminarCliente(cliente)
        if (ok) {
            actividadRepository.registrarActividad(
                tipo = TipoActividad.CLIENTE,
                titulo = "Cliente eliminado",
                descripcion = "Se eliminó el registro de ${cliente.nombre}.",
                entidadTipo = "Cliente",
                entidadId = cliente.nombre,
                usuarioResponsable = "Personal Autorizado",
                estado = EstadoActividad.COMPLETADA
            )
            mensajeEstado = "Cliente '${cliente.nombre}' eliminado."
            esErrorMensaje = false
        } else {
            mensajeEstado = "No se encontró el cliente a eliminar."
            esErrorMensaje = true
        }
        return ok
    }
}
