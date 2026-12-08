package com.gourmet.pizzeriaapp.repository

import com.gourmet.pizzeriaapp.model.ItemMenuCatalogo
import com.gourmet.pizzeriaapp.model.PizzaCatalogo
import com.gourmet.pizzeriaapp.model.Producto
import com.gourmet.pizzeriaapp.model.PromocionCatalogo
import com.gourmet.pizzeriaapp.service.CatalogoProductos
import com.gourmet.pizzeriaapp.utilidades.GestorRegistro

/**
 * Implementacion en memoria de [ProductoRepository] para el catalogo de productos y promociones.
 */
class InMemoryProductoRepository : ProductoRepository {

    init {
        for (prod in CatalogoProductos.catalogo) {
            GestorRegistro.registrarProducto(prod)
        }
    }

    private val pizzasMenu = listOf(
        PizzaCatalogo(
            id = "margherita",
            nombre = "Margherita Artesanal",
            subtitulo = "Clasica",
            etiqueta = "Vegetariana",
            esVegetariana = true,
            descripcion = "Salsa de tomate San Marzano, mozzarella fior di latte, albahaca fresca y aceite de oliva extra virgen.",
            precioChica = 7990.0,
            precioMediana = 9990.0,
            precioGrande = 12490.0,
            imageUrl = "https://images.unsplash.com/photo-1604382355076-af4b0eb60143?w=800&q=80",
            ingredientes = listOf("Salsa San Marzano", "Mozzarella fior di latte", "Albahaca fresca", "Aceite de oliva")
        ),
        PizzaCatalogo(
            id = "pepperoni",
            nombre = "Pepperoni Diavola",
            subtitulo = "Especial",
            etiqueta = "Favorita",
            esVegetariana = false,
            descripcion = "Pepperoni crujiente, mozzarella fundida, chile quebrado y un toque de miel picante de abeja.",
            precioChica = 8490.0,
            precioMediana = 10490.0,
            precioGrande = 12990.0,
            imageUrl = "https://images.unsplash.com/photo-1628840042765-356cda07504e?w=800&q=80",
            ingredientes = listOf("Pepperoni artesanal", "Mozzarella fundida", "Chile quebrado", "Miel de abeja picante")
        ),
        PizzaCatalogo(
            id = "cuatroquesos",
            nombre = "Cuatro Quesos & Nuez",
            subtitulo = "Bianca",
            etiqueta = "Vegetariana",
            esVegetariana = true,
            descripcion = "Mozzarella, gorgonzola dulce, parmesano reggiano, fontina y nuez tostada con pimienta negra.",
            precioChica = 8990.0,
            precioMediana = 10990.0,
            precioGrande = 13490.0,
            imageUrl = "https://images.unsplash.com/photo-1513104890138-7c749659a591?w=800&q=80",
            ingredientes = listOf("Mozzarella", "Gorgonzola dulce", "Parmesano reggiano", "Fontina", "Nuez tostada")
        )
    )

    private val itemsMenuSimple = listOf(
        ItemMenuCatalogo(
            nombre = "Limonada Italiana",
            categoria = "Bebidas",
            descripcion = "Limon amarillo mediterraneo con menta fresca.",
            precio = 2800.0,
            imageUrl = "https://images.unsplash.com/photo-1551024709-8f23befc6f87?w=500&q=80"
        ),
        ItemMenuCatalogo(
            nombre = "Refresco Coca Cola 600ml",
            categoria = "Bebidas",
            descripcion = "Bien fria con hielo.",
            precio = 1990.0,
            imageUrl = "https://images.unsplash.com/photo-1622483767028-3f66f32aef97?w=500&q=80"
        ),
        ItemMenuCatalogo(
            nombre = "Cerveza Artesanal",
            categoria = "Bebidas",
            descripcion = "Cerveza clara estilo pilsner artesanal.",
            precio = 3500.0,
            imageUrl = "https://images.unsplash.com/photo-1608270586620-248524c67de9?w=500&q=80"
        ),
        ItemMenuCatalogo(
            nombre = "Combo Familiar 2x1",
            categoria = "Promos",
            descripcion = "2 Pizzas Grandes + Refresco 2L + Ajo Pan.",
            precio = 18990.0,
            imageUrl = "https://images.unsplash.com/photo-1565299624946-b28f40a0ae38?w=500&q=80"
        ),
        ItemMenuCatalogo(
            nombre = "Martes 2x1 Clasicas",
            categoria = "Promos",
            descripcion = "Segunda pizza de igual o menor valor gratis.",
            precio = 10490.0,
            imageUrl = "https://images.unsplash.com/photo-1579751626657-72bc17010498?w=500&q=80"
        )
    )

    private val promociones = listOf(
        PromocionCatalogo(
            id = "martes2x1",
            categoria = "Días especiales",
            titulo = "2x1 en Martes de Pizza",
            descripcion = "Pide cualquier pizza mediana o grande de la carta y llevate la segunda de igual o menor valor totalmente gratis.",
            vigencia = "Vigencia: 30 Jun 2025",
            etiquetaPrincipal = "2x1 HOY",
            etiquetaSecundaria = null,
            etiquetaInferior = "Valido todos los martes",
            imageUrl = "https://images.unsplash.com/photo-1579751626657-72bc17010498?w=800&q=80",
            precioPromo = 10490.0,
            esDestacadaVerde = false
        ),
        PromocionCatalogo(
            id = "combofamiliar",
            categoria = "Combos",
            titulo = "Combo Familiar: 2 Pizzas Grandes + 1 Refresco 2L + Ajo Pan",
            descripcion = "Arma la reunion perfecta con tus dos especialidades favoritas recien horneadas, pan de ajo artesanal y refresco bien frio.",
            vigencia = "Vigencia: Todos los dias",
            etiquetaPrincipal = "AHORRA $5.000",
            etiquetaSecundaria = "COMBO FAMILIAR",
            etiquetaInferior = "Ideal para 4-5 personas",
            imageUrl = "https://images.unsplash.com/photo-1565299624946-b28f40a0ae38?w=800&q=80",
            precioPromo = 18990.0,
            esDestacadaVerde = false
        ),
        PromocionCatalogo(
            id = "miercolesalbahaca",
            categoria = "Vegetarianas",
            titulo = "Miercoles de Albahaca: 20% dto. en Pizzas Vegetarianas",
            descripcion = "Disfruta ingredientes frescos de la huerta, albahaca aromatica y queso artesanal con un descuento especial cada miercoles.",
            vigencia = "Vigencia: 31 Jul 2025",
            etiquetaPrincipal = "20% DTO.",
            etiquetaSecundaria = "100% Vegetariana",
            etiquetaInferior = "Solo miercoles",
            imageUrl = "https://images.unsplash.com/photo-1604382355076-af4b0eb60143?w=800&q=80",
            precioPromo = 8990.0,
            esDestacadaVerde = true
        )
    )

    override fun obtenerCatalogoBase(): List<Producto> = CatalogoProductos.catalogo

    override fun obtenerPizzasMenu(): List<PizzaCatalogo> = pizzasMenu

    override fun obtenerItemsMenuSimple(): List<ItemMenuCatalogo> = itemsMenuSimple

    override fun obtenerPromociones(): List<PromocionCatalogo> = promociones
}
