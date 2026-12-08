package com.gourmet.pizzeriaapp.uimodule.viewmodel

import com.gourmet.pizzeriaapp.model.Cliente
import com.gourmet.pizzeriaapp.model.Pedido
import com.gourmet.pizzeriaapp.model.Producto
import com.gourmet.pizzeriaapp.model.Repartidor
import com.gourmet.pizzeriaapp.repository.ClienteRepository
import com.gourmet.pizzeriaapp.repository.PedidoRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class MainViewModelTest {

    private class FakeClienteRepository(initial: Set<Cliente> = emptySet()) : ClienteRepository {
        private val _clientes = MutableStateFlow(initial)
        override val clientes: StateFlow<Set<Cliente>> = _clientes.asStateFlow()
        override fun registrarCliente(cliente: Cliente): Boolean {
            val nuevo = _clientes.value + cliente
            val agregado = nuevo.size > _clientes.value.size
            _clientes.value = nuevo
            return agregado
        }
        override fun obtenerClientes(): Set<Cliente> = _clientes.value
        override fun obtenerTotalClientes(): Int = _clientes.value.size
        override fun obtenerUltimoCliente(): Cliente? = _clientes.value.lastOrNull()
    }

    private class FakePedidoRepository : PedidoRepository {
        private val _pedidos = MutableStateFlow<List<Pedido>>(emptyList())
        override val pedidos: StateFlow<List<Pedido>> = _pedidos.asStateFlow()
        override fun obtenerPedidos(): List<Pedido> = _pedidos.value
        override fun generarSiguienteId(): Int = _pedidos.value.size + 1
        override fun guardarPedido(pedido: Pedido) {
            _pedidos.value = listOf(pedido) + _pedidos.value
        }
        override fun actualizarEstadoPedido(idPedido: Int, nuevoEstado: String) {}
        override fun obtenerRepartidores(): List<Repartidor> = emptyList()
        override fun asignarRepartidor(pedido: Pedido): Repartidor? = null
        override fun notificarCliente(pedido: Pedido): String = ""
    }

    @Test
    fun `actualizarResumen actualiza totales y ultimo cliente desde repositorios`() {
        val cliente = Cliente("Ana Perez", "912345678", "ana@test.com", "Av. Central 100")
        val clienteRepo = FakeClienteRepository(setOf(cliente))
        val pedidoRepo = FakePedidoRepository()
        pedidoRepo.guardarPedido(Pedido(1, cliente, listOf(Producto("Pizza", 9000.0))))

        val viewModel = MainViewModel(
            clienteRepository = clienteRepo,
            pedidoRepository = pedidoRepo,
            dispatcher = Dispatchers.Unconfined,
            cargarAlIniciar = false
        )

        viewModel.actualizarResumen(conSimulacionCarga = false)

        val estado = viewModel.resumen.value
        assertFalse(estado.cargando)
        assertEquals(1, estado.totalClientes)
        assertEquals(1, estado.totalPedidos)
        assertEquals("Ana Perez", estado.ultimoCliente)
    }
}
