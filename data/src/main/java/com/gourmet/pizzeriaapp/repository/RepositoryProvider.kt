package com.gourmet.pizzeriaapp.repository

/**
 * Proveedor centralizado de instancias por defecto de los repositorios de la aplicacion.
 */
object RepositoryProvider {
    val clienteRepository: ClienteRepository by lazy { InMemoryClienteRepository() }
    val productoRepository: ProductoRepository by lazy { InMemoryProductoRepository() }
    val inventarioRepository: InventarioRepository by lazy { InMemoryInventarioRepository() }
    val pedidoRepository: PedidoRepository by lazy { InMemoryPedidoRepository() }
}
