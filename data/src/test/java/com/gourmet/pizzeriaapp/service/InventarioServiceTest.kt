package com.gourmet.pizzeriaapp.service

import com.gourmet.pizzeriaapp.model.Producto
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

/**
 * Pruebas unitarias para InventarioService:
 * - Verificacion de disponibilidad (stock suficiente / insuficiente).
 * - Descuento de ingredientes al confirmar un pedido.
 * - Reabastecimiento individual y total.
 */
class InventarioServiceTest {

    // Producto auxiliar para las pruebas con ingredientes que siempre existen en el stock inicial
    private val pizzaMargherita = Producto(
        nombre = "Pizza Margherita Test",
        precio = 9000.0,
        ingredientes = listOf("Masa", "Salsa de Tomate", "Queso Mozzarella"),
        categoria = "Pizza"
    )

    private val pizzaPepperoni = Producto(
        nombre = "Pizza Pepperoni Test",
        precio = 10000.0,
        ingredientes = listOf("Masa", "Pepperoni"),
        categoria = "Pizza"
    )

    @Before
    fun setUp() {
        // Garantizar stock suficiente antes de cada prueba
        InventarioService.reabastecerTodo(50)
    }

    // ─── Disponibilidad ──────────────────────────────────────────────────────

    @Test
    fun `verificarDisponibilidad con stock suficiente retorna true`() {
        val disponible = InventarioService.verificarDisponibilidad(listOf(pizzaMargherita))
        assertTrue(disponible)
    }

    @Test
    fun `verificarDisponibilidadDetalle con stock suficiente retorna lista de faltantes vacia`() {
        val (_, faltantes) = InventarioService.verificarDisponibilidadDetalle(listOf(pizzaMargherita))
        assertTrue(faltantes.isEmpty())
    }

    @Test
    fun `verificarDisponibilidad con lista vacia retorna true`() {
        val disponible = InventarioService.verificarDisponibilidad(emptyList())
        assertTrue(disponible)
    }

    @Test
    fun `verificarDisponibilidad con ingrediente sin stock retorna false`() {
        val stockMasa = InventarioService.consultarStock()["Masa"] ?: 0
        val listaExcedente = List(stockMasa + 1) { pizzaMargherita }
        val (disponible, faltantes) = InventarioService.verificarDisponibilidadDetalle(listaExcedente)
        assertFalse(disponible)
        assertTrue(faltantes.isNotEmpty())
    }

    // ─── Descuento de stock ──────────────────────────────────────────────────

    @Test
    fun `descontarIngredientesPedido reduce el stock de los ingredientes`() {
        val stockAntes = InventarioService.consultarStock()["Masa"] ?: 0
        InventarioService.descontarIngredientesPedido(listOf(pizzaMargherita))
        val stockDespues = InventarioService.consultarStock()["Masa"] ?: 0
        assertEquals(stockAntes - 1, stockDespues)
    }

    @Test
    fun `descontarIngredientesPedido con lista vacia no altera el stock`() {
        val stockAntes = InventarioService.consultarStock().toMap()
        InventarioService.descontarIngredientesPedido(emptyList())
        val stockDespues = InventarioService.consultarStock().toMap()
        assertEquals(stockAntes, stockDespues)
    }

    // ─── Reabastecimiento ────────────────────────────────────────────────────

    @Test
    fun `reabastecer incrementa el stock del ingrediente especificado`() {
        val stockAntes = InventarioService.consultarStock()["Masa"] ?: 0
        InventarioService.reabastecer("Masa", 10)
        val stockDespues = InventarioService.consultarStock()["Masa"] ?: 0
        assertEquals(stockAntes + 10, stockDespues)
    }

    @Test
    fun `reabastecerTodo incrementa todos los ingredientes`() {
        val stockAntes = InventarioService.consultarStock().toMap()
        InventarioService.reabastecerTodo(5)
        val stockDespues = InventarioService.consultarStock()
        for ((ingrediente, valorAntes) in stockAntes) {
            val valorDespues = stockDespues[ingrediente] ?: 0
            assertEquals(valorAntes + 5, valorDespues)
        }
    }

    @Test
    fun `consultarStock retorna copia inmutable del inventario`() {
        val stock1 = InventarioService.consultarStock()
        val stock2 = InventarioService.consultarStock()
        assertEquals(stock1, stock2)
        // Verifica que son copias distintas
        assertFalse(stock1 === stock2)
    }
}
