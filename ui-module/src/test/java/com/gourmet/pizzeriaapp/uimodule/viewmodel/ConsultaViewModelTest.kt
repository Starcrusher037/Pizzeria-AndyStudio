package com.gourmet.pizzeriaapp.uimodule.viewmodel

import com.gourmet.pizzeriaapp.model.ItemMenuCatalogo
import com.gourmet.pizzeriaapp.model.PizzaCatalogo
import com.gourmet.pizzeriaapp.model.Producto
import com.gourmet.pizzeriaapp.model.PromocionCatalogo
import com.gourmet.pizzeriaapp.repository.InventarioRepository
import com.gourmet.pizzeriaapp.repository.ProductoRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ConsultaViewModelTest {

    private val pizzas = listOf(
        PizzaCatalogo(
            id = "margarita",
            nombre = "Margherita Artesanal",
            subtitulo = "Clasica",
            etiqueta = "Vegetariana",
            esVegetariana = true,
            descripcion = "Mozzarella y albahaca",
            precioChica = 7990.0,
            precioMediana = 9990.0,
            precioGrande = 12490.0,
            imageUrl = "",
            ingredientes = listOf("Mozzarella")
        ),
        PizzaCatalogo(
            id = "pepperoni",
            nombre = "Pepperoni Diavola",
            subtitulo = "Especial",
            etiqueta = "Favorita",
            esVegetariana = false,
            descripcion = "Pepperoni crujiente",
            precioChica = 8490.0,
            precioMediana = 10490.0,
            precioGrande = 12990.0,
            imageUrl = "",
            ingredientes = listOf("Pepperoni")
        )
    )

    private val itemsSimples = listOf(
        ItemMenuCatalogo("Limonada", "Bebidas", "Limon natural", 2500.0, "")
    )

    private val promos = listOf(
        PromocionCatalogo("p1", "Combos", "Combo 1", "Desc", "Hoy", "2x1", null, "Info", "", 10000.0)
    )

    private val fakeProductoRepo = object : ProductoRepository {
        override fun obtenerCatalogoBase(): List<Producto> = listOf(Producto("Pizza Base", 8000.0))
        override fun obtenerPizzasMenu(): List<PizzaCatalogo> = pizzas
        override fun obtenerItemsMenuSimple(): List<ItemMenuCatalogo> = itemsSimples
        override fun obtenerPromociones(): List<PromocionCatalogo> = promos
    }

    private val fakeInventarioRepo = object : InventarioRepository {
        private val _stock = MutableStateFlow(mapOf("Harina" to 10))
        override val stock: StateFlow<Map<String, Int>> = _stock.asStateFlow()
        override fun consultarStock(): Map<String, Int> = _stock.value
        override fun verificarDisponibilidad(productos: List<Producto>): Pair<Boolean, List<String>> = true to emptyList()
        override fun descontarIngredientes(productos: List<Producto>) {}
        override fun reabastecerIngrediente(ingrediente: String, cantidad: Int) {
            _stock.value = _stock.value.toMutableMap().apply {
                this[ingrediente] = (this[ingrediente] ?: 0) + cantidad
            }
        }
        override fun reabastecerTodo(cantidadPorIngrediente: Int) {
            _stock.value = _stock.value.mapValues { it.value + cantidadPorIngrediente }
        }
    }

    @Test
    fun `filtrar pizzas por busqueda y categoria funciona correctamente`() {
        val vm = ConsultaViewModel(
            productoRepository = fakeProductoRepo,
            inventarioRepository = fakeInventarioRepo,
            coroutineScope = CoroutineScope(Dispatchers.Unconfined + SupervisorJob())
        )

        assertEquals(2, vm.pizzasFiltradas.value.size)

        vm.actualizarBusqueda("Pepperoni")
        assertEquals(1, vm.pizzasFiltradas.value.size)
        assertEquals("Pepperoni Diavola", vm.pizzasFiltradas.value.first().nombre)

        vm.seleccionarCategoria("Bebidas")
        vm.actualizarBusqueda("")
        assertTrue(vm.pizzasFiltradas.value.isEmpty())
        assertEquals(1, vm.itemsSimplesFiltrados.value.size)
    }

    @Test
    fun `reabastecerIngrediente actualiza el stock observable`() {
        val vm = ConsultaViewModel(
            productoRepository = fakeProductoRepo,
            inventarioRepository = fakeInventarioRepo,
            coroutineScope = CoroutineScope(Dispatchers.Unconfined + SupervisorJob())
        )

        vm.reabastecerIngrediente("Harina", 5)
        assertEquals(15, vm.stock.value["Harina"])
    }
}
