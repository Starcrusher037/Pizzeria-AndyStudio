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

    init {
        if (GestorRegistro.obtenerClientes().isEmpty()) {
            GestorRegistro.registrarCliente(
                Cliente(
                    nombre = "Valentina Carrasco",
                    telefono = "+56 (987) 654-3210",
                    email = "cliente@pizzeria.com",
                    direccion = "Av. Las Heras 1234, Providencia",
                    preferenciasCompra = "Masa delgada, sin aceitunas, entrega sin contacto"
                )
            )
            GestorRegistro.registrarCliente(
                Cliente(
                    nombre = "Matías Valenzuela",
                    telefono = "+56 (912) 345-6789",
                    email = "matias.v@correo.cl",
                    direccion = "Av. Apoquindo 4200, Las Condes",
                    preferenciasCompra = "Extra queso mozzarella, llamar al llegar"
                )
            )
        }
    }

    private val _clientes = MutableStateFlow(GestorRegistro.obtenerClientes())
    override val clientes: StateFlow<Set<Cliente>> = _clientes.asStateFlow()

    override fun registrarCliente(cliente: Cliente): Boolean {
        val registrado = GestorRegistro.registrarCliente(cliente)
        _clientes.value = GestorRegistro.obtenerClientes()
        return registrado
    }

    override fun actualizarCliente(original: Cliente, actualizado: Cliente): Boolean {
        val actualizadoOk = GestorRegistro.actualizarCliente(original, actualizado)
        _clientes.value = GestorRegistro.obtenerClientes()
        return actualizadoOk
    }

    override fun eliminarCliente(cliente: Cliente): Boolean {
        val eliminado = GestorRegistro.eliminarCliente(cliente)
        _clientes.value = GestorRegistro.obtenerClientes()
        return eliminado
    }

    override fun obtenerClientes(): Set<Cliente> {
        val actuales = GestorRegistro.obtenerClientes()
        _clientes.value = actuales
        return actuales
    }

    override fun obtenerTotalClientes(): Int = obtenerClientes().size

    override fun obtenerUltimoCliente(): Cliente? = obtenerClientes().lastOrNull()
}
