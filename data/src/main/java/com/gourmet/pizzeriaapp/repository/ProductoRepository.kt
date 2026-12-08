package com.gourmet.pizzeriaapp.repository

import com.gourmet.pizzeriaapp.model.ItemMenuCatalogo
import com.gourmet.pizzeriaapp.model.PizzaCatalogo
import com.gourmet.pizzeriaapp.model.Producto
import com.gourmet.pizzeriaapp.model.PromocionCatalogo

/**
 * Contrato de consulta de productos, catalogo y promociones.
 */
interface ProductoRepository {
    fun obtenerCatalogoBase(): List<Producto>
    fun obtenerPizzasMenu(): List<PizzaCatalogo>
    fun obtenerItemsMenuSimple(): List<ItemMenuCatalogo>
    fun obtenerPromociones(): List<PromocionCatalogo>
}
