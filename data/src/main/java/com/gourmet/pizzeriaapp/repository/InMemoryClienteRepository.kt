package com.gourmet.pizzeriaapp.repository

import com.gourmet.pizzeriaapp.model.Cliente
import com.gourmet.pizzeriaapp.utilidades.GestorRegistro
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Implementacion en memoria de [ClienteRepository] respaldada por [GestorRegistro].
 */
class InMemoryClienteRepository : ClienteRepository {

    private val _clientes = MutableStateFlow(GestorRegistro.obtenerClientes())
    override val clientes: StateFlow<Set<Cliente>> = _clientes.asStateFlow()

    override fun registrarCliente(cliente: Cliente): Boolean {
        val registrado = GestorRegistro.registrarCliente(cliente)
        _clientes.value = GestorRegistro.obtenerClientes()
        return registrado
    }

    override fun obtenerClientes(): Set<Cliente> {
        val actuales = GestorRegistro.obtenerClientes()
        _clientes.value = actuales
        return actuales
    }

    override fun obtenerTotalClientes(): Int = obtenerClientes().size

    override fun obtenerUltimoCliente(): Cliente? = obtenerClientes().lastOrNull()
}
