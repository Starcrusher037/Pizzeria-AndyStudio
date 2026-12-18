package com.gourmet.pizzeriaapp.uimodule.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.gourmet.pizzeriaapp.model.ItemMenuCatalogo
import com.gourmet.pizzeriaapp.model.PizzaCatalogo
import com.gourmet.pizzeriaapp.uimodule.theme.*
import com.gourmet.pizzeriaapp.uimodule.viewmodel.ConsultaViewModel
import com.gourmet.pizzeriaapp.uimodule.viewmodel.RegistroViewModel
import com.gourmet.pizzeriaapp.utilidades.FormatoUtilidades

@Composable
fun NuevoPedidoFigmaScreen(
    consultaViewModel: ConsultaViewModel,
    registroViewModel: RegistroViewModel,
    filtroInicial: String? = null,
    onVerCarritoClick: () -> Unit
) {
    LaunchedEffect(filtroInicial) {
        if (filtroInicial != null) {
            consultaViewModel.seleccionarCategoria(filtroInicial)
        }
    }

    val searchQuery by consultaViewModel.searchQuery.collectAsState()
    val categoriaSeleccionada by consultaViewModel.categoriaSeleccionada.collectAsState()
    val pizzasFiltradas by consultaViewModel.pizzasFiltradas.collectAsState()
    val otrosFiltrados by consultaViewModel.itemsSimplesFiltrados.collectAsState()

    var contenidoVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        contenidoVisible = true
    }

    AnimatedVisibility(
        visible = contenidoVisible,
        enter = fadeIn(animationSpec = tween(700)),
        exit = fadeOut(animationSpec = tween(500))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(CreamBackground)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(top = 10.dp, bottom = 90.dp)
            ) {
                item {
                    Surface(
                        color = SurfaceCard,
                        shape = RoundedCornerShape(50.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Buscar",
                                tint = TextSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { consultaViewModel.actualizarBusqueda(it) },
                                placeholder = {
                                    Text(
                                        "Buscar pizza, ingrediente o bebida...",
                                        fontSize = 13.sp,
                                        color = TextMuted
                                    )
                                },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color.Transparent,
                                    unfocusedBorderColor = Color.Transparent,
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(46.dp)
                            )
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val categorias = listOf("Pizzas", "Bebidas", "Promos")
                        categorias.forEach { cat ->
                            val activa = (categoriaSeleccionada == cat)
                            Surface(
                                color = if (activa) PizzaRed else SurfaceCard,
                                shape = RoundedCornerShape(50.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50.dp))
                                    .clickable { consultaViewModel.seleccionarCategoria(cat) }
                            ) {
                                Text(
                                    text = cat,
                                    color = if (activa) Color.White else TextPrimary,
                                    fontWeight = if (activa) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 14.sp,
                                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                }

                if (categoriaSeleccionada == "Pizzas") {
                    items(pizzasFiltradas, key = { it.id }) { pizza ->
                        PizzaCardFigma(
                            pizza = pizza,
                            onAgregarAlCarrito = { tamanio, _, ingredientesExtra ->
                                registroViewModel.agregarPizzaPersonalizada(
                                    pizza = pizza,
                                    tamanio = tamanio,
                                    ingredientesExtra = ingredientesExtra
                                )
                            }
                        )
                    }
                } else {
                    items(otrosFiltrados, key = { it.nombre }) { itemSimple ->
                        OtroProductoCardFigma(
                            item = itemSimple,
                            onAgregar = {
                                registroViewModel.agregarProductoAlCarrito(
                                    producto = consultaViewModel.crearProductoSimple(itemSimple),
                                    cantidad = 1,
                                    mensaje = "${itemSimple.nombre} agregado al carrito."
                                )
                            }
                        )
                    }
                }
            }

            val totalProductos = registroViewModel.productosEnCarrito.size
            if (totalProductos > 0) {
                val totalMonto = registroViewModel.productosEnCarrito.sumOf { it.precio }
                Surface(
                    color = CartBarDark,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                        .fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ShoppingBag,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "$totalProductos productos • ${FormatoUtilidades.formatearCLP(totalMonto, incluirMoneda = true)}",
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                        }

                        Button(
                            onClick = onVerCarritoClick,
                            colors = ButtonDefaults.buttonColors(containerColor = PizzaRed),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = "Ver carrito",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PizzaCardFigma(
    pizza: PizzaCatalogo,
    onAgregarAlCarrito: (tamanio: String, precio: Double, ingredientesExtra: List<String>) -> Unit
) {
    var tamanioSeleccionado by remember { mutableStateOf("Mediana") }
    var mostrarPersonalizacion by remember { mutableStateOf(false) }
    val extrasSeleccionados = remember { mutableStateListOf<String>() }
    val extrasDisponibles = listOf("Extra Mozzarella", "Pepperoni", "Champiñones", "Aceitunas", "Albahaca fresca")

    val precioBase = when (tamanioSeleccionado) {
        "Chica" -> pizza.precioChica
        "Grande" -> pizza.precioGrande
        else -> pizza.precioMediana
    }
    val precioActual = precioBase + (extrasSeleccionados.size * 1500.0)

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            ) {
                AsyncImage(
                    model = pizza.imageUrl,
                    contentDescription = pizza.nombre,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                if (pizza.etiqueta != null) {
                    val badgeColor = if (pizza.esVegetariana) FreshGreen else PizzaRedDark
                    val badgeBgColor = if (pizza.esVegetariana) FreshGreenLight else PizzaRedLight
                    Surface(
                        color = badgeBgColor,
                        shape = RoundedCornerShape(50.dp),
                        modifier = Modifier
                            .padding(14.dp)
                            .align(Alignment.TopStart)
                    ) {
                        Text(
                            text = pizza.etiqueta!!,
                            color = badgeColor,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = pizza.nombre,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = pizza.subtitulo,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PizzaRed
                    )
                }

                Text(
                    text = pizza.descripcion,
                    fontSize = 12.sp,
                    color = TextSecondary,
                    lineHeight = 16.sp
                )

                Text(
                    text = "Ingredientes base: ${pizza.ingredientes.joinToString(", ")}",
                    fontSize = 11.sp,
                    color = TextMuted
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val tamanios = listOf("Chica", "Mediana", "Grande")
                    tamanios.forEach { tam ->
                        val seleccionado = (tamanioSeleccionado == tam)
                        Surface(
                            color = if (seleccionado) PizzaRedLight else SurfaceBeigeLight,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { tamanioSeleccionado = tam }
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = tam,
                                    fontSize = 12.sp,
                                    fontWeight = if (seleccionado) FontWeight.Bold else FontWeight.Medium,
                                    color = if (seleccionado) PizzaRedDark else TextSecondary
                                )
                            }
                        }
                    }
                }

                Text(
                    text = if (mostrarPersonalizacion) "Ocultar ingredientes extra" else "+ Personalizar ingredientes extra (+ $1.500 c/u)",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ForestGreen,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable { mostrarPersonalizacion = !mostrarPersonalizacion }
                        .padding(vertical = 2.dp)
                )

                AnimatedVisibility(
                    visible = mostrarPersonalizacion,
                    enter = fadeIn(tween(280)),
                    exit = fadeOut(tween(200))
                ) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(extrasDisponibles) { extra ->
                            val elegido = extrasSeleccionados.contains(extra)
                            FilterChip(
                                selected = elegido,
                                onClick = {
                                    if (elegido) extrasSeleccionados.remove(extra)
                                    else extrasSeleccionados.add(extra)
                                },
                                label = { Text(extra, fontSize = 11.sp) }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Precio",
                            fontSize = 11.sp,
                            color = TextMuted
                        )
                        Text(
                            text = FormatoUtilidades.formatearCLP(precioActual, incluirMoneda = true),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextPrimary
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(PizzaRed)
                            .clickable {
                                onAgregarAlCarrito(
                                    tamanioSeleccionado,
                                    precioActual,
                                    extrasSeleccionados.toList()
                                )
                                extrasSeleccionados.clear()
                                mostrarPersonalizacion = false
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Agregar",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun OtroProductoCardFigma(
    item: ItemMenuCatalogo,
    onAgregar: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            AsyncImage(
                model = item.imageUrl,
                contentDescription = item.nombre,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(12.dp))
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = item.nombre,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = TextPrimary
                )
                Text(
                    text = item.descripcion,
                    fontSize = 11.sp,
                    color = TextSecondary,
                    lineHeight = 15.sp
                )
                Text(
                    text = FormatoUtilidades.formatearCLP(item.precio, incluirMoneda = true),
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = PizzaRed
                )
            }

            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(PizzaRed)
                    .clickable { onAgregar() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Agregar",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
