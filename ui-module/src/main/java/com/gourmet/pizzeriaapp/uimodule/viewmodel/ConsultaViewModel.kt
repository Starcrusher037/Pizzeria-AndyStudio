package com.gourmet.pizzeriaapp.uimodule.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gourmet.pizzeriaapp.model.ItemMenuCatalogo
import com.gourmet.pizzeriaapp.model.PizzaCatalogo
import com.gourmet.pizzeriaapp.model.Producto
import com.gourmet.pizzeriaapp.model.PromocionCatalogo
import com.gourmet.pizzeriaapp.repository.InventarioRepository
import com.gourmet.pizzeriaapp.repository.ProductoRepository
import com.gourmet.pizzeriaapp.repository.RepositoryProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/**
 * ViewModel responsable de consultar y filtrar el catalogo de productos, promociones y stock.
 */
class ConsultaViewModel(
    private val productoRepository: ProductoRepository,
    private val inventarioRepository: InventarioRepository,
    coroutineScope: CoroutineScope? = null
) : ViewModel() {

    constructor() : this(
        productoRepository = RepositoryProvider.productoRepository,
        inventarioRepository = RepositoryProvider.inventarioRepository
    )

    private val scope: CoroutineScope = coroutineScope ?: viewModelScope

    private val _categoriaSeleccionada = MutableStateFlow("Pizzas")
    val categoriaSeleccionada: StateFlow<String> = _categoriaSeleccionada.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _categoriaPromoFiltro = MutableStateFlow("Todas")
    val categoriaPromoFiltro: StateFlow<String> = _categoriaPromoFiltro.asStateFlow()

    val stock: StateFlow<Map<String, Int>> = inventarioRepository.stock
    val catalogoBase: List<Producto> = productoRepository.obtenerCatalogoBase()

    val pizzasFiltradas: StateFlow<List<PizzaCatalogo>> = combine(
        _categoriaSeleccionada,
        _searchQuery
    ) { categoria, query ->
        if (categoria != "Pizzas") {
            emptyList()
        } else {
            productoRepository.obtenerPizzasMenu().filter { pizza ->
                query.isBlank() ||
                    pizza.nombre.contains(query, ignoreCase = true) ||
                    pizza.descripcion.contains(query, ignoreCase = true) ||
                    pizza.subtitulo.contains(query, ignoreCase = true)
            }
        }
    }.stateIn(
        scope = scope,
        started = SharingStarted.Eagerly,
        initialValue = productoRepository.obtenerPizzasMenu()
    )

    val itemsSimplesFiltrados: StateFlow<List<ItemMenuCatalogo>> = combine(
        _categoriaSeleccionada,
        _searchQuery
    ) { categoria, query ->
        productoRepository.obtenerItemsMenuSimple().filter { item ->
            item.categoria == categoria && (
                query.isBlank() ||
                    item.nombre.contains(query, ignoreCase = true) ||
                    item.descripcion.contains(query, ignoreCase = true)
                )
        }
    }.stateIn(
        scope = scope,
        started = SharingStarted.Eagerly,
        initialValue = emptyList()
    )

    val promocionesFiltradas: StateFlow<List<PromocionCatalogo>> = _categoriaPromoFiltro
        .combine(MutableStateFlow(productoRepository.obtenerPromociones())) { categoria, promos ->
            if (categoria == "Todas") promos else promos.filter { it.categoria == categoria }
        }.stateIn(
            scope = scope,
            started = SharingStarted.Eagerly,
            initialValue = productoRepository.obtenerPromociones()
        )

    fun seleccionarCategoria(categoria: String) {
        _categoriaSeleccionada.value = categoria
    }

    fun actualizarBusqueda(query: String) {
        _searchQuery.value = query
    }

    fun seleccionarCategoriaPromo(categoria: String) {
        _categoriaPromoFiltro.value = categoria
    }

    fun crearProductoPizza(pizza: PizzaCatalogo, tamanio: String): Producto = pizza.toProducto(tamanio)

    fun crearProductoSimple(item: ItemMenuCatalogo): Producto = item.toProducto()

    fun crearProductoPromo(promo: PromocionCatalogo): Producto = promo.toProducto()

    fun reabastecerIngrediente(ingrediente: String, cantidad: Int = 10) {
        inventarioRepository.reabastecerIngrediente(ingrediente, cantidad)
    }

    fun reabastecerTodo() {
        inventarioRepository.reabastecerTodo(15)
    }
}
