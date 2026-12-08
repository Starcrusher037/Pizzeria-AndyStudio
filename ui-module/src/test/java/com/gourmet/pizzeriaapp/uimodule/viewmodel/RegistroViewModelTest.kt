package com.gourmet.pizzeriaapp.uimodule.viewmodel

import com.gourmet.pizzeriaapp.model.Cliente
import com.gourmet.pizzeriaapp.model.Pedido
import com.gourmet.pizzeriaapp.model.Producto
import com.gourmet.pizzeriaapp.model.Repartidor
import com.gourmet.pizzeriaapp.repository.ClienteRepository
import com.gourmet.pizzeriaapp.repository.InventarioRepository
import com.gourmet.pizzeriaapp.repository.PedidoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RegistroViewModelTest {

    private fun crearViewModel(): Tuple3 {
        val clientesSet = linkedSetOf<Cliente>()
        val clienteRepo = object : ClienteRepository {
            private val _clientes = MutableStateFlow<Set<Cliente>>(emptySet())
            override val clientes: StateFlow<Set<Cliente>> = _clientes.asStateFlow()
            override fun registrarCliente(cliente: Cliente): Boolean {
                val added = clientesSet.add(cliente)
                _clientes.value = clientesSet.toSet()
                return added
            }
            override fun obtenerClientes(): Set<Cliente> = _clientes.value
            override fun obtenerTotalClientes(): Int = _clientes.value.size
            override fun obtenerUltimoCliente(): Cliente? = _clientes.value.lastOrNull()
        }

        val pedidoRepo = object : PedidoRepository {
            private var seq = 1
            private val _pedidos = MutableStateFlow<List<Pedido>>(emptyList())
            override val pedidos: StateFlow<List<Pedido>> = _pedidos.asStateFlow()
            override fun obtenerPedidos(): List<Pedido> = _pedidos.value
            override fun generarSiguienteId(): Int = seq++
            override fun guardarPedido(pedido: Pedido) {
                _pedidos.value = listOf(pedido) + _pedidos.value
            }
            override fun actualizarEstadoPedido(idPedido: Int, nuevoEstado: String) {
                _pedidos.value = _pedidos.value.map {
                    if (it.idPedido == idPedido) Pedido(it.idPedido, it.cliente, it.productos, nuevoEstado, it.notas, it.fecha) else it
                }
            }
            override fun obtenerRepartidores(): List<Repartidor> = listOf(
                Repartidor(1, "Carlos", "999111222", "carlos@test.com", distanciaKm = 1.0)
            )
            override fun asignarRepartidor(pedido: Pedido): Repartidor? = obtenerRepartidores().firstOrNull()
            override fun notificarCliente(pedido: Pedido): String = "Notificado"
        }

        val inventarioRepo = object : InventarioRepository {
            private val _stock = MutableStateFlow(mapOf("Masa" to 10))
            override val stock: StateFlow<Map<String, Int>> = _stock.asStateFlow()
            override fun consultarStock(): Map<String, Int> = _stock.value
            override fun verificarDisponibilidad(productos: List<Producto>): Pair<Boolean, List<String>> = true to emptyList()
            override fun descontarIngredientes(productos: List<Producto>) {}
            override fun reabastecerIngrediente(ingrediente: String, cantidad: Int) {}
            override fun reabastecerTodo(cantidadPorIngrediente: Int) {}
        }

        val vm = RegistroViewModel(clienteRepo, pedidoRepo, inventarioRepo)
        return Tuple3(vm, clienteRepo, pedidoRepo)
    }

    private data class Tuple3(
        val vm: RegistroViewModel,
        val clienteRepo: ClienteRepository,
        val pedidoRepo: PedidoRepository
    )

    @Test
    fun `confirmarPedido con datos validos registra cliente, guarda pedido y limpia formulario`() {
        val (vm, clienteRepo, pedidoRepo) = crearViewModel()
        vm.nombreCliente = "Lucia Gomez"
        vm.direccionCliente = "Av. Providencia 123"
        vm.telefonoCliente = "+56 9 1234 5678"
        vm.emailCliente = "lucia@test.com"
        vm.agregarProductoAlCarrito(Producto("Pizza Margherita", 9990.0))

        val resultado = vm.confirmarPedido()

        assertTrue(resultado)
        assertEquals(1, clienteRepo.obtenerTotalClientes())
        assertEquals(1, pedidoRepo.obtenerPedidos().size)
        assertTrue(vm.productosEnCarrito.isEmpty())
        assertEquals("", vm.nombreCliente)
    }

    @Test
    fun `confirmarPedido con carrito vacio retorna false`() {
        val (vm, _, pedidoRepo) = crearViewModel()
        vm.nombreCliente = "Lucia Gomez"
        vm.direccionCliente = "Av. Providencia 123"
        vm.telefonoCliente = "+56 9 1234 5678"
        vm.emailCliente = "lucia@test.com"

        val resultado = vm.confirmarPedido()

        assertFalse(resultado)
        assertEquals(0, pedidoRepo.obtenerPedidos().size)
    }
}
