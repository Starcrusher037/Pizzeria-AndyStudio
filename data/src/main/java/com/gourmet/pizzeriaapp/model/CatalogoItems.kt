package com.gourmet.pizzeriaapp.model

/**
 * Representa una pizza disponible en el menu con sus tamanos y precios.
 */
data class PizzaCatalogo(
    val id: String,
    val nombre: String,
    val subtitulo: String,
    val etiqueta: String?,
    val esVegetariana: Boolean,
    val descripcion: String,
    val precioChica: Double,
    val precioMediana: Double,
    val precioGrande: Double,
    val imageUrl: String,
    val ingredientes: List<String>
) {
    fun toProducto(tamanio: String): Pizza {
        val precio = when (tamanio) {
            "Chica" -> precioChica
            "Grande" -> precioGrande
            else -> precioMediana
        }
        return Pizza(
            nombrePizza = "$nombre ($tamanio)",
            precioUnitario = precio,
            receta = ingredientes
        )
    }
}

/**
 * Representa un producto complementario del menu (bebidas o combos).
 */
data class ItemMenuCatalogo(
    val nombre: String,
    val categoria: String,
    val descripcion: String,
    val precio: Double,
    val imageUrl: String
) {
    fun toProducto(): Producto {
        return Producto(
            nombre = nombre,
            precio = precio,
            ingredientes = emptyList(),
            categoria = categoria
        )
    }
}

/**
 * Representa una promocion vigente en el catalogo.
 */
data class PromocionCatalogo(
    val id: String,
    val categoria: String,
    val titulo: String,
    val descripcion: String,
    val vigencia: String,
    val etiquetaPrincipal: String,
    val etiquetaSecundaria: String?,
    val etiquetaInferior: String,
    val imageUrl: String,
    val precioPromo: Double,
    val esDestacadaVerde: Boolean = false
) {
    fun toProducto(): Producto {
        return when (id) {
            "combofamiliar" -> ComboFamiliar()
            else -> PizzaPromocional()
        }
    }
}
