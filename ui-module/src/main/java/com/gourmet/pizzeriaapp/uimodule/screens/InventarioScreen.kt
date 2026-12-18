package com.gourmet.pizzeriaapp.uimodule.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gourmet.pizzeriaapp.model.Pedido
import com.gourmet.pizzeriaapp.model.Repartidor
import com.gourmet.pizzeriaapp.uimodule.theme.FreshGreen
import com.gourmet.pizzeriaapp.uimodule.theme.FreshGreenLight
import com.gourmet.pizzeriaapp.uimodule.theme.PizzaRed
import com.gourmet.pizzeriaapp.uimodule.theme.PizzaRedLight
import com.gourmet.pizzeriaapp.uimodule.viewmodel.ConsultaViewModel
import com.gourmet.pizzeriaapp.uimodule.viewmodel.RegistroViewModel

@Composable
fun InventarioScreen(
    consultaViewModel: ConsultaViewModel,
    registroViewModel: RegistroViewModel,
    onEstadoActualizado: (Pedido, String) -> Unit = { _, _ -> }
) {
    val stock by consultaViewModel.stock.collectAsState()
    val pedidos by registroViewModel.pedidos.collectAsState()
    val revision = registroViewModel.repartidoresRevision
    val repartidores = remember(revision) { registroViewModel.listaRepartidores }

    var filtroRepartidor by remember { mutableStateOf("Todos") }
    var ordenPorDistancia by remember { mutableStateOf(true) }
    var pedidoParaAsignar by remember { mutableStateOf<Pedido?>(null) }

    val pedidosActivos = remember(pedidos) {
        pedidos.filter { it.estadoPedido != "Entregado" && it.estadoPedido != "Cancelado" }
    }

    val repartidoresFiltrados = remember(repartidores, filtroRepartidor, ordenPorDistancia, revision) {
        val base = when (filtroRepartidor) {
            "Disponibles" -> repartidores.filter { it.disponible }
            "En Ruta" -> repartidores.filter { !it.disponible }
            else -> repartidores
        }
        if (ordenPorDistancia) base.sortedBy { it.distanciaKm } else base.sortedBy { it.nombre }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(top = 14.dp, bottom = 32.dp)
    ) {
        item {
            AnimatedVisibility(
                visible = registroViewModel.mensajeNotificacion != null,
                enter = fadeIn(tween(300)),
                exit = fadeOut(tween(250))
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = FreshGreenLight,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = registroViewModel.mensajeNotificacion ?: "",
                            color = FreshGreen,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = { registroViewModel.consumirNotificacion() }) {
                            Text("OK", color = FreshGreen, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Coordinación de Entregas en Tiempo Real",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = PizzaRed
            )
        }

        if (pedidosActivos.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No hay entregas pendientes en este momento.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(pedidosActivos, key = { it.idPedido }) { pedido ->
                EntregaActivaCard(
                    pedido = pedido,
                    onAsignarClick = { pedidoParaAsignar = pedido },
                    onProximoClick = {
                        registroViewModel.cambiarEstadoPedido(pedido, "Próximo a entregar")
                        onEstadoActualizado(pedido, "Próximo a entregar")
                    },
                    onEntregadoClick = {
                        registroViewModel.cambiarEstadoPedido(pedido, "Entregado")
                        onEstadoActualizado(pedido, "Entregado")
                    }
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
                    text = "Repartidores (${repartidoresFiltrados.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                FilterChip(
                    selected = ordenPorDistancia,
                    onClick = { ordenPorDistancia = !ordenPorDistancia },
                    label = { Text(if (ordenPorDistancia) "Orden: Cercanía" else "Orden: Nombre", fontSize = 11.sp) }
                )
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("Todos", "Disponibles", "En Ruta")) { filtro ->
                    FilterChip(
                        selected = filtroRepartidor == filtro,
                        onClick = { filtroRepartidor = filtro },
                        label = { Text(filtro, fontSize = 12.sp) }
                    )
                }
            }
        }

        items(repartidoresFiltrados, key = { it.idRepartidor }) { repartidor ->
            RepartidorCard(repartidor = repartidor)
        }

        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Stock de Inventario",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Insumos para preparación de pizzas",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Button(
                            onClick = { consultaViewModel.reabastecerTodo() },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text("Reabastecer (+15)", fontSize = 12.sp)
                        }
                    }

                    HorizontalDivider()

                    stock.forEach { (ingrediente, cantidad) ->
                        FilaInventario(
                            ingrediente = ingrediente,
                            cantidad = cantidad,
                            onReabastecer = { consultaViewModel.reabastecerIngrediente(ingrediente, 10) }
                        )
                    }
                }
            }
        }
    }

    pedidoParaAsignar?.let { pedido ->
        AlertDialog(
            onDismissRequest = { pedidoParaAsignar = null },
            title = { Text("Despachar Pedido #${pedido.idPedido}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Destino: ${pedido.cliente.direccion}", fontSize = 13.sp)
                    repartidores.forEach { rep ->
                        OutlinedButton(
                            onClick = {
                                val asignado = registroViewModel.asignarRepartidorAPedido(pedido, rep.idRepartidor)
                                if (asignado != null) {
                                    onEstadoActualizado(pedido, "En camino")
                                }
                                pedidoParaAsignar = null
                            },
                            enabled = rep.disponible,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                "${rep.nombre} (${rep.distanciaKm} km) - ${if (rep.disponible) "Disponible" else "En Ruta"}",
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val asignado = registroViewModel.asignarRepartidorAPedido(pedido, null)
                        if (asignado != null) {
                            onEstadoActualizado(pedido, "En camino")
                        }
                        pedidoParaAsignar = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PizzaRed)
                ) {
                    Text("Auto-asignar cercano", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { pedidoParaAsignar = null }) { Text("Cerrar") }
            }
        )
    }
}

@Composable
private fun EntregaActivaCard(
    pedido: Pedido,
    onAsignarClick: () -> Unit,
    onProximoClick: () -> Unit,
    onEntregadoClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Pedido #${pedido.idPedido} · ${pedido.cliente.nombre}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    color = PizzaRedLight,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = pedido.estadoPedido,
                        color = PizzaRed,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = "Entrega (${pedido.tipoEntrega}): ${pedido.cliente.direccion}",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Repartidor: ${pedido.repartidorAsignado?.nombre ?: "Sin asignar"}",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = if (pedido.repartidorAsignado != null) FreshGreen else PizzaRed
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onAsignarClick,
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(if (pedido.repartidorAsignado == null) "Asignar" else "Reasignar", fontSize = 11.sp)
                }
                if (pedido.estadoPedido == "En camino") {
                    Button(
                        onClick = onProximoClick,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE65100)),
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text("Próximo", color = Color.White, fontSize = 11.sp)
                    }
                }
                Button(
                    onClick = onEntregadoClick,
                    colors = ButtonDefaults.buttonColors(containerColor = FreshGreen),
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text("Entregado", color = Color.White, fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
fun FilaInventario(
    ingrediente: String,
    cantidad: Int,
    onReabastecer: () -> Unit
) {
    val progreso = (cantidad / 20f).coerceIn(0f, 1f)
    val colorBarra = when {
        cantidad <= 2 -> Color(0xFFC62828)
        cantidad <= 5 -> Color(0xFFEF6C00)
        else -> Color(0xFF2E7D32)
    }

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = ingrediente,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "$cantidad unidades",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = colorBarra
                )
                OutlinedButton(
                    onClick = onReabastecer,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                    modifier = Modifier.height(28.dp)
                ) {
                    Text("+10", fontSize = 11.sp)
                }
            }
        }
        LinearProgressIndicator(
            progress = { progreso },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp),
            color = colorBarra,
            trackColor = MaterialTheme.colorScheme.surface
        )
    }
}

@Composable
fun RepartidorCard(repartidor: Repartidor) {
    val esCercano = repartidor.distanciaKm <= 2.5

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "${repartidor.idRepartidor}. ${repartidor.nombre}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Text(
                    text = "Distancia: ${repartidor.distanciaKm} km ${if (esCercano) "(Prioridad cercana)" else ""}",
                    fontSize = 12.sp,
                    color = if (esCercano) Color(0xFF1976D2) else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = if (esCercano) FontWeight.SemiBold else FontWeight.Normal
                )
                Text(
                    text = "Contacto: ${repartidor.telefono} | ${repartidor.email}",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Surface(
                color = if (repartidor.disponible) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = if (repartidor.disponible) "Disponible" else "En Ruta",
                    color = if (repartidor.disponible) Color(0xFF2E7D32) else Color(0xFFC62828),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}
