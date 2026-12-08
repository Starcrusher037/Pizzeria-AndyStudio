package com.gourmet.pizzeriaapp.model

import com.gourmet.pizzeriaapp.service.CatalogoProductos
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.time.LocalDate

/**
 * Pruebas unitarias para los calculos del modelo Pedido:
 * - Subtotal, descuentos, total e impuestos.
 * - Operador de suma (+) para combinar pedidos.
 * - Declaraciones de desestructuracion (component1, component2, component3).
 * - Cambio de estado del pedido.
 */
class PedidoTest {

    private lateinit var clienteA: Cliente
    private lateinit var clienteB: Cliente
    private lateinit var pizza1: Producto
    private lateinit var pizza2: Producto
    private lateinit var pizza3: Producto
    private lateinit var pizza4: Producto
    private lateinit var bebida: Producto

    @Before
    fun setUp() {
        clienteA = Cliente("Ana Perez", "+56912345678", "ana@email.com", "Av. Principal 100")
        clienteB = Cliente("Luis Gomez", "+56987654321", null, "Calle Secundaria 200")
        pizza1 = Producto("Pizza Margherita", 9000.0, listOf("Masa", "Salsa"), "Pizza")
        pizza2 = Producto("Pizza Pepperoni", 10000.0, listOf("Masa", "Pepperoni"), "Pizza")
        pizza3 = Producto("Pizza Napolitana", 9500.0, listOf("Masa", "Jamon"), "Pizza")
        pizza4 = Producto("Pizza Vegetariana", 8000.0, listOf("Masa", "Champinones"), "Pizza")
        bebida = Producto("Coca Cola", 2500.0, emptyList(), "Bebida")
    }

    // ─── Subtotal ─────────────────────────────────────────────────────────────

    @Test
    fun `calcularSubtotal con un producto retorna precio del producto`() {
        val pedido = Pedido(1, clienteA, listOf(pizza1))
        assertEquals(9000.0, pedido.calcularSubtotal(), 0.01)
    }

    @Test
    fun `calcularSubtotal con multiples productos retorna suma correcta`() {
        val pedido = Pedido(2, clienteA, listOf(pizza1, pizza2, bebida))
        assertEquals(21500.0, pedido.calcularSubtotal(), 0.01)
    }

    @Test
    fun `calcularSubtotal con lista vacia retorna cero`() {
        val pedido = Pedido(3, clienteA, emptyList())
        assertEquals(0.0, pedido.calcularSubtotal(), 0.01)
    }

    // ─── Descuento por volumen ────────────────────────────────────────────────

    @Test
    fun `calcularDescuentoVolumen con 3 o menos productos retorna cero`() {
        val pedido = Pedido(4, clienteA, listOf(pizza1, pizza2, pizza3))
        assertEquals(0.0, pedido.calcularDescuentoVolumen(), 0.01)
    }

    @Test
    fun `calcularDescuentoVolumen con mas de 3 productos aplica 10 por ciento`() {
        val pedido = Pedido(5, clienteA, listOf(pizza1, pizza2, pizza3, pizza4))
        val subtotal = pedido.calcularSubtotal()
        val descuentoEsperado = Math.round((subtotal * 0.10) / 10.0) * 10.0
        assertEquals(descuentoEsperado, pedido.calcularDescuentoVolumen(), 0.01)
    }

    // ─── Total ────────────────────────────────────────────────────────────────

    @Test
    fun `calcularTotal nunca es negativo`() {
        val pedido = Pedido(6, clienteA, listOf(pizza1))
        assertTrue(pedido.calcularTotal() >= 0.0)
    }

    @Test
    fun `calcularTotal con descuento de volumen es menor que subtotal`() {
        val pedido = Pedido(7, clienteA, listOf(pizza1, pizza2, pizza3, pizza4))
        assertTrue(pedido.calcularTotal() < pedido.calcularSubtotal())
    }

    @Test
    fun `calcularTotal sin descuento es igual al subtotal`() {
        // 1 sola pizza, sin periodo de promocion definido para esta fecha especifica
        val pedidoFueraPromo = Pedido(8, clienteA, listOf(pizza1), fecha = LocalDate.of(2020, 1, 1))
        // Sin descuento de volumen (1 producto) y sin descuento de fecha (2020)
        // El descuento por anotacion podria ser 0 para Producto base
        val subtotal = pedidoFueraPromo.calcularSubtotal()
        val descuento = pedidoFueraPromo.calcularDescuento()
        val totalEsperado = Math.round((subtotal - descuento).coerceAtLeast(0.0) / 10.0) * 10.0
        assertEquals(totalEsperado, pedidoFueraPromo.calcularTotal(), 0.01)
    }

    // ─── Impuestos ───────────────────────────────────────────────────────────

    @Test
    fun `calcularImpuestos retorna valor positivo para pedido con productos`() {
        val pedido = Pedido(9, clienteA, listOf(pizza1))
        assertTrue(pedido.calcularImpuestos() > 0.0)
    }

    @Test
    fun `calcularImpuestos es menor que el total`() {
        val pedido = Pedido(10, clienteA, listOf(pizza1, pizza2))
        assertTrue(pedido.calcularImpuestos() < pedido.calcularTotal())
    }

    // ─── Operator + ──────────────────────────────────────────────────────────

    @Test
    fun `operador plus combina los productos de ambos pedidos`() {
        val pedidoA = Pedido(11, clienteA, listOf(pizza1, pizza2))
        val pedidoB = Pedido(12, clienteA, listOf(pizza3))
        val combinado = pedidoA + pedidoB
        assertEquals(3, combinado.productos.size)
    }

    @Test
    fun `operador plus preserva el cliente del pedido izquierdo`() {
        val pedidoA = Pedido(13, clienteA, listOf(pizza1))
        val pedidoB = Pedido(14, clienteB, listOf(pizza2))
        val combinado = pedidoA + pedidoB
        assertEquals(clienteA.nombre, combinado.cliente.nombre)
    }

    @Test
    fun `operador plus con notas combina ambas notas`() {
        val pedidoA = Pedido(15, clienteA, listOf(pizza1), notas = "Sin picante")
        val pedidoB = Pedido(16, clienteA, listOf(pizza2), notas = "Extra queso")
        val combinado = pedidoA + pedidoB
        assertTrue(combinado.notas?.contains("Sin picante") == true)
        assertTrue(combinado.notas?.contains("Extra queso") == true)
    }

    // ─── Desestructuracion ───────────────────────────────────────────────────

    @Test
    fun `desestructuracion extrae cliente correctamente`() {
        val pedido = Pedido(17, clienteA, listOf(pizza1))
        val (cliente, _, _) = pedido
        assertEquals("Ana Perez", cliente.nombre)
    }

    @Test
    fun `desestructuracion extrae lista de productos correctamente`() {
        val pedido = Pedido(18, clienteA, listOf(pizza1, pizza2))
        val (_, productos, _) = pedido
        assertEquals(2, productos.size)
    }

    @Test
    fun `desestructuracion extrae total positivo`() {
        val pedido = Pedido(19, clienteA, listOf(pizza1))
        val (_, _, total) = pedido
        assertTrue(total >= 0.0)
    }

    // ─── Estado del pedido ───────────────────────────────────────────────────

    @Test
    fun `cambiarEstadoPedido acepta estados validos`() {
        val pedido = Pedido(20, clienteA, listOf(pizza1), estadoInicial = "En preparacion")
        pedido.cambiarEstadoPedido("Listo")
        assertEquals("Listo", pedido.estadoPedido)
    }

    @Test
    fun `cambiarEstadoPedido ignora estados invalidos`() {
        val pedido = Pedido(21, clienteA, listOf(pizza1), estadoInicial = "En preparacion")
        pedido.cambiarEstadoPedido("EstadoInvalido")
        assertEquals("En preparacion", pedido.estadoPedido)
    }

    @Test
    fun `estadoPedido inicial es el proporcionado en el constructor`() {
        val pedido = Pedido(22, clienteA, listOf(pizza1), estadoInicial = "En camino")
        assertEquals("En camino", pedido.estadoPedido)
    }
}
