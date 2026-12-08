package com.gourmet.pizzeriaapp.repository

import com.gourmet.pizzeriaapp.model.Cliente
import kotlinx.coroutines.flow.StateFlow

/**
 * Contrato de acceso y registro de clientes.
 */
interface ClienteRepository {
    val clientes: StateFlow<Set<Cliente>>
    fun registrarCliente(cliente: Cliente): Boolean
    fun obtenerClientes(): Set<Cliente>
    fun obtenerTotalClientes(): Int
    fun obtenerUltimoCliente(): Cliente?
}
