package com.gourmet.pizzeriaapp.uimodule.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LocalPizza
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.gourmet.pizzeriaapp.model.Pizza
import com.gourmet.pizzeriaapp.uimodule.MensajeResumen
import com.gourmet.pizzeriaapp.uimodule.theme.*
import com.gourmet.pizzeriaapp.uimodule.viewmodel.MainViewModel
import com.gourmet.pizzeriaapp.uimodule.viewmodel.RegistroViewModel
import com.gourmet.pizzeriaapp.utilidades.FormatoUtilidades
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue

@Composable
fun InicioScreen(
    mainViewModel: MainViewModel,
    registroViewModel: RegistroViewModel,
    onNavigateToNuevoPedido: (String?) -> Unit,
    onNavigateToPromos: () -> Unit,
    mensajeSyncWifi: String? = null,
    onAbrirPedidosActivity: () -> Unit = {},
    onAbrirClientesActivity: () -> Unit = {},
    onAbrirRepartidoresActivity: () -> Unit = {},
    onAbrirNuevoPedidoActivity: () -> Unit = {},
    onAbrirActividadesActivity: () -> Unit = {},
    esPersonalOAdmin: Boolean = true
) {
    val resumenEstado by mainViewModel.resumen.collectAsState()
    var contenidoVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        contenidoVisible = true
    }

    AnimatedVisibility(
        visible = contenidoVisible,
        enter = fadeIn(animationSpec = tween(800)),
        exit = fadeOut(animationSpec = tween(600))
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(CreamBackground)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp)
        ) {
            item {
                HeroBanner(onPedirAhoraClick = { onNavigateToNuevoPedido(null) })
            }

            if (!mensajeSyncWifi.isNullOrBlank()) {
                item {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = mensajeSyncWifi,
                            modifier = Modifier.padding(12.dp),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            if (esPersonalOAdmin) {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Accesos directos (Activities)",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = onAbrirPedidosActivity,
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = PizzaRed),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                                ) {
                                    Text("Pedidos", fontSize = 12.sp, maxLines = 1)
                                }
                                Button(
                                    onClick = onAbrirClientesActivity,
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = PizzaRed),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                                ) {
                                    Text("Clientes", fontSize = 12.sp, maxLines = 1)
                                }
                                Button(
                                    onClick = onAbrirRepartidoresActivity,
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = PizzaRed),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                                ) {
                                    Text("Repartidores", fontSize = 12.sp, maxLines = 1)
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = onAbrirNuevoPedidoActivity,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Ir al Formulario de Pedido", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                                }
                                OutlinedButton(
                                    onClick = onAbrirActividadesActivity,
                                    modifier = Modifier.weight(0.75f)
                                ) {
                                    Text("Bitácora", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }

            item {
                AnimatedVisibility(
                    visible = resumenEstado.cargando,
                    enter = fadeIn(animationSpec = tween(600)),
                    exit = fadeOut(animationSpec = tween(600))
                ) {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(PizzaRedLight),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(28.dp),
                                    strokeWidth = 3.dp,
                                    color = PizzaRed
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = resumenEstado.mensajeProgreso.ifBlank { "Cargando datos..." },
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Sincronizando con el módulo de datos",
                                    fontSize = 12.sp,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }

                AnimatedVisibility(
                    visible = !resumenEstado.cargando,
                    enter = fadeIn(animationSpec = tween(600)),
                    exit = fadeOut(animationSpec = tween(600))
                ) {
                    Column {
                        MensajeResumen(estado = resumenEstado)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(
                                onClick = {
                                    mainViewModel.actualizarResumen(conSimulacionCarga = true)
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Actualizar datos",
                                    tint = PizzaRed,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Actualizar resumen",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = PizzaRed
                                )
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Explora el menú",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MenuCategoriaTile(
                        titulo = "Pizzas",
                        colorFondoIcono = Color(0xFFFFEAEA),
                        colorIcono = PizzaRed,
                        icono = Icons.Default.LocalPizza,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigateToNuevoPedido("Pizzas") }
                    )
                    MenuCategoriaTile(
                        titulo = "Bebidas",
                        colorFondoIcono = Color(0xFFE3F2FD),
                        colorIcono = Color(0xFF0288D1),
                        icono = Icons.Default.LocalDrink,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigateToNuevoPedido("Bebidas") }
                    )
                    MenuCategoriaTile(
                        titulo = "Promos",
                        colorFondoIcono = Color(0xFFE8F5E9),
                        colorIcono = FreshGreen,
                        icono = Icons.Default.LocalOffer,
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateToPromos
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Las más pedidas",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "Ver todo >",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PizzaRed,
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .clickable { onNavigateToNuevoPedido(null) }
                            .padding(4.dp)
                    )
                }
            }

            item {
                ItemMasPedida(
                    titulo = "Margarita Clásica",
                    badge = "Vegetariana",
                    colorBadge = FreshGreen,
                    descripcion = "Salsa de tomate San Marzano, mozzarella fresca y albahaca.",
                    precio = 9990.0,
                    imageUrl = "https://images.unsplash.com/photo-1604382355076-af4b0eb60143?w=500&q=80",
                    onAgregarClick = {
                        registroViewModel.agregarProductoAlCarrito(
                            producto = Pizza("Margarita Clásica", 9990.0, listOf("Salsa San Marzano", "Mozzarella fresca", "Albahaca")),
                            cantidad = 1,
                            mensaje = "¡Margarita Clásica agregada al carrito!"
                        )
                    }
                )
            }

            item {
                ItemMasPedida(
                    titulo = "Pepperoni Especial",
                    badge = null,
                    colorBadge = FreshGreen,
                    descripcion = "Doble pepperoni artesanal crujiente, queso mozzarella y orégano.",
                    precio = 10490.0,
                    imageUrl = "https://images.unsplash.com/photo-1628840042765-356cda07504e?w=500&q=80",
                    onAgregarClick = {
                        registroViewModel.agregarProductoAlCarrito(
                            producto = Pizza("Pepperoni Especial", 10490.0, listOf("Pepperoni doble", "Mozzarella", "Orégano")),
                            cantidad = 1,
                            mensaje = "¡Pepperoni Especial agregada al carrito!"
                        )
                    }
                )
            }

            item {
                ItemMasPedida(
                    titulo = "Cuatro Quesos",
                    badge = "Vegetariana",
                    colorBadge = FreshGreen,
                    descripcion = "Mozzarella, gorgonzola, provolone y parmesano reggiano.",
                    precio = 10990.0,
                    imageUrl = "https://images.unsplash.com/photo-1513104890138-7c749659a591?w=500&q=80",
                    onAgregarClick = {
                        registroViewModel.agregarProductoAlCarrito(
                            producto = Pizza("Cuatro Quesos", 10990.0, listOf("Mozzarella", "Gorgonzola", "Provolone", "Parmesano Reggiano")),
                            cantidad = 1,
                            mensaje = "¡Cuatro Quesos agregada al carrito!"
                        )
                    }
                )
            }

            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = ForestGreen),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            color = Color(0xFFC02626),
                            shape = RoundedCornerShape(50.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Whatshot,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "Promo del día",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Text(
                            text = "2x1 en Pizzas Clásicas",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Solo por hoy, disfruta dos Margarita o Pepperoni al precio de una.",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        )

                        Button(
                            onClick = {
                                registroViewModel.agregarProductoAlCarrito(
                                    producto = Pizza("2x1 Clásicas Promo", 10490.0, listOf("Margarita", "Pepperoni")),
                                    cantidad = 1,
                                    mensaje = "¡Promo 2x1 aplicada y agregada al carrito!"
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PizzaRed),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Aprovechar promo",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                Icon(
                                    imageVector = Icons.Default.LocalOffer,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroBanner(onPedirAhoraClick: () -> Unit) {
    Card(
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(210.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = "https://images.unsplash.com/photo-1579751626657-72bc17010498?w=800&q=80",
                contentDescription = "Pizza artesanal",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.35f),
                                Color.Black.copy(alpha = 0.75f)
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    color = Color.Black.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(50.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Whatshot,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "Recién salida del horno",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "¡Buon appetito! Tu pizza\nartesanal te espera",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        lineHeight = 24.sp
                    )

                    Text(
                        text = "Masa madre fermentada 48h y horneada a la leña.",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 12.sp
                    )

                    Button(
                        onClick = onPedirAhoraClick,
                        colors = ButtonDefaults.buttonColors(containerColor = PizzaRed),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Pedir ahora",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MenuCategoriaTile(
    titulo: String,
    colorFondoIcono: Color,
    colorIcono: Color,
    icono: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(colorFondoIcono),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icono,
                    contentDescription = titulo,
                    tint = colorIcono,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = titulo,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        }
    }
}

@Composable
private fun ItemMasPedida(
    titulo: String,
    badge: String?,
    colorBadge: Color,
    descripcion: String,
    precio: Double,
    imageUrl: String,
    onAgregarClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AsyncImage(
                model = imageUrl,
                contentDescription = titulo,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(90.dp)
                    .clip(RoundedCornerShape(14.dp))
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = titulo,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = TextPrimary,
                        maxLines = 1,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (badge != null) {
                        Surface(
                            color = FreshGreenLight,
                            shape = RoundedCornerShape(50.dp)
                        ) {
                            Text(
                                text = badge,
                                color = FreshGreen,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Text(
                    text = descripcion,
                    fontSize = 11.sp,
                    color = TextSecondary,
                    lineHeight = 15.sp,
                    maxLines = 2
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = FormatoUtilidades.formatearCLP(precio),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextPrimary
                    )

                    Button(
                        onClick = onAgregarClick,
                        colors = ButtonDefaults.buttonColors(containerColor = PizzaRed),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "+ Agregar",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}
