package com.gourmet.pizzeriaapp.uimodule.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeliveryDining
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gourmet.pizzeriaapp.model.Pedido
import com.gourmet.pizzeriaapp.model.Repartidor
import com.gourmet.pizzeriaapp.uimodule.theme.CreamBackground
import com.gourmet.pizzeriaapp.uimodule.theme.FreshGreen
import com.gourmet.pizzeriaapp.uimodule.theme.FreshGreenLight
import com.gourmet.pizzeriaapp.uimodule.theme.PizzaRed
import com.gourmet.pizzeriaapp.uimodule.theme.PizzaRedLight
import com.gourmet.pizzeriaapp.uimodule.theme.SurfaceCard
import com.gourmet.pizzeriaapp.uimodule.theme.TextPrimary
import com.gourmet.pizzeriaapp.uimodule.theme.TextSecondary
import com.gourmet.pizzeriaapp.uimodule.viewmodel.RegistroViewModel

/**
 * Pantalla dedicada exclusivamente a la gestion de repartidores y despacho de entregas.
 * Separa la logistica de reparto de la pantalla de control de inventario ([InventarioScreen]).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RepartidoresScreen(
    registroViewModel: RegistroViewModel,
    mensajeSyncWifi: String? = null,
    onEstadoActualizado: (Pedido, String) -> Unit = { _, _ -> }
) {
    val pedidos by registroViewModel.pedidos.collectAsState()
    val revision = registroViewModel.repartidoresRevision
    val repartidores = remember(revision) { registroViewModel.listaRepartidores }

    var filtroRepartidor by remember { mutableStateOf("Todos") }
    var busqueda by remember { mutableStateOf("") }
    var ordenPorDistancia by remember { mutableStateOf(true) }
    var pedidoParaAsignar by remember { mutableStateOf<Pedido?>(null) }

    val pedidosActivos = remember(pedidos) {
        pedidos.filter {
            !it.estadoPedido.equals("Entregado", ignoreCase = true) &&
                !it.estadoPedido.equals("Listo", ignoreCase = true) &&
                !it.estadoPedido.equals("Cancelado", ignoreCase = true)
        }
    }

    val repartidoresDisponibles = remember(repartidores, revision) {
        repartidores.count { it.disponible }
    }
    val repartidoresEnRuta = repartidores.size - repartidoresDisponibles

    val repartidoresFiltrados = remember(repartidores, filtroRepartidor, busqueda, ordenPorDistancia, revision) {
        val filtradosPorEstado = when (filtroRepartidor) {
            "Disponibles" -> repartidores.filter { it.disponible }
            "En Ruta" -> repartidores.filter { !it.disponible }
            else -> repartidores
        }
        val filtrados = if (busqueda.isBlank()) {
            filtradosPorEstado
        } else {
            val query = busqueda.trim()
            filtradosPorEstado.filter {
                it.nombre.contains(query, ignoreCase = true) ||
                    it.email.orEmpty().contains(query, ignoreCase = true) ||
                    it.telefono.orEmpty().contains(query, ignoreCase = true)
            }
        }
        if (ordenPorDistancia) filtrados.sortedBy { it.distanciaKm } else filtrados.sortedBy { it.nombre }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp)
    ) {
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
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }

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
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ResumenRepartoCard(
                    titulo = "Total flota",
                    valor = repartidores.size.toString(),
                    colorAcento = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                ResumenRepartoCard(
                    titulo = "Disponibles",
                    valor = repartidoresDisponibles.toString(),
                    colorAcento = FreshGreen,
                    modifier = Modifier.weight(1f)
                )
                ResumenRepartoCard(
                    titulo = "En ruta",
                    valor = repartidoresEnRuta.toString(),
                    colorAcento = PizzaRed,
                    modifier = Modifier.weight(1f)
                )
                ResumenRepartoCard(
                    titulo = "Entregas",
                    valor = pedidosActivos.size.toString(),
                    colorAcento = Color(0xFFE65100),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Text(
                text = "Despacho de entregas activas",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = PizzaRed
            )
        }

        if (pedidosActivos.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No hay entregas activas pendientes de despacho.",
                        fontSize = 13.sp,
                        color = TextSecondary,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(pedidosActivos, key = { "entrega-${it.idPedido}" }) { pedido ->
                DespachoPedidoCard(
                    pedido = pedido,
                    onAsignarClick = { pedidoParaAsignar = pedido },
                    onProximoClick = {
                        registroViewModel.cambiarEstadoPedido(pedido, "Próximo a entregar")
                        registroViewModel.notificar("Pedido #${pedido.idPedido} marcado como Próximo a entregar.")
                        onEstadoActualizado(pedido, "Próximo a entregar")
                    },
                    onEntregadoClick = {
                        registroViewModel.cambiarEstadoPedido(pedido, "Entregado")
                        registroViewModel.notificar("Pedido #${pedido.idPedido} entregado correctamente.")
                        onEstadoActualizado(pedido, "Entregado")
                    },
                    onCancelarClick = {
                        registroViewModel.cambiarEstadoPedido(pedido, "Cancelado")
                        registroViewModel.notificar("Pedido #${pedido.idPedido} cancelado.")
                        onEstadoActualizado(pedido, "Cancelado")
                    }
                )
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Flota de repartidores (${repartidoresFiltrados.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                FilterChip(
                    selected = ordenPorDistancia,
                    onClick = { ordenPorDistancia = !ordenPorDistancia },
                    label = {
                        Text(
                            text = if (ordenPorDistancia) "Orden: Cercanía" else "Orden: Nombre",
                            fontSize = 11.sp
                        )
                    }
                )
            }
        }

        item {
            OutlinedTextField(
                value = busqueda,
                onValueChange = { busqueda = it },
                placeholder = { Text("Buscar repartidor por nombre o contacto...", fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Buscar") },
                singleLine = true,
                shape = RoundedCornerShape(50.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SurfaceCard,
                    unfocusedContainerColor = SurfaceCard
                ),
                modifier = Modifier.fillMaxWidth()
            )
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

        if (repartidoresFiltrados.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No se encontraron repartidores con el filtro actual.",
                        fontSize = 13.sp,
                        color = TextSecondary,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(repartidoresFiltrados, key = { it.idRepartidor }) { repartidor ->
                val pedidoAsignado = pedidosActivos.firstOrNull {
                    it.repartidorAsignado?.idRepartidor == repartidor.idRepartidor
                }
                RepartidorDetalleCard(
                    repartidor = repartidor,
                    pedidoAsignado = pedidoAsignado
                )
            }
        }
    }

    pedidoParaAsignar?.let { pedido ->
        AlertDialog(
            onDismissRequest = { pedidoParaAsignar = null },
            title = { Text("Asignar repartidor · Pedido #${pedido.idPedido}") },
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
private fun ResumenRepartoCard(
    titulo: String,
    valor: String,
    colorAcento: Color,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = valor,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = colorAcento
            )
            Text(
                text = titulo,
                fontSize = 11.sp,
                color = TextSecondary,
                maxLines = 1
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DespachoPedidoCard(
    pedido: Pedido,
    onAsignarClick: () -> Unit,
    onProximoClick: () -> Unit,
    onEntregadoClick: () -> Unit,
    onCancelarClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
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
                    color = TextPrimary,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    color = PizzaRedLight,
                    shape = RoundedCornerShape(50.dp)
                ) {
                    Text(
                        text = pedido.estadoPedido,
                        color = PizzaRed,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Default.LocationOn, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(14.dp))
                Text(
                    text = "${pedido.tipoEntrega}: ${pedido.cliente.direccion}",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(
                    Icons.Default.DeliveryDining,
                    contentDescription = null,
                    tint = if (pedido.repartidorAsignado != null) FreshGreen else PizzaRed,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Repartidor: ${pedido.repartidorAsignado?.nombre ?: "Sin asignar"}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (pedido.repartidorAsignado != null) FreshGreen else PizzaRed
                )
            }

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OutlinedButton(
                    onClick = onAsignarClick,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(if (pedido.repartidorAsignado == null) "Asignar" else "Reasignar", fontSize = 11.sp)
                }
                if (pedido.estadoPedido.equals("En camino", ignoreCase = true)) {
                    Button(
                        onClick = onProximoClick,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE65100)),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text("Próximo", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Button(
                    onClick = onEntregadoClick,
                    colors = ButtonDefaults.buttonColors(containerColor = FreshGreen),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text("Entregado", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onCancelarClick,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text("Cancelar", color = PizzaRed, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun RepartidorDetalleCard(
    repartidor: Repartidor,
    pedidoAsignado: Pedido?
) {
    val esCercano = repartidor.distanciaKm <= 2.5

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = if (repartidor.disponible) FreshGreen else PizzaRed,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${repartidor.idRepartidor}. ${repartidor.nombre}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = TextPrimary
                    )
                }

                Surface(
                    color = if (repartidor.disponible) FreshGreenLight else PizzaRedLight,
                    shape = RoundedCornerShape(50.dp)
                ) {
                    Text(
                        text = if (repartidor.disponible) "Disponible" else "En Ruta",
                        color = if (repartidor.disponible) FreshGreen else PizzaRed,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = "Distancia: ${repartidor.distanciaKm} km ${if (esCercano) "· Prioridad cercana" else ""}",
                fontSize = 12.sp,
                color = if (esCercano) Color(0xFF1976D2) else TextSecondary,
                fontWeight = if (esCercano) FontWeight.SemiBold else FontWeight.Normal
            )

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Default.Phone, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(13.dp))
                Text(
                    text = "${repartidor.telefono} · ${repartidor.email}",
                    fontSize = 11.sp,
                    color = TextSecondary
                )
            }

            if (pedidoAsignado != null) {
                Surface(
                    color = Color(0xFFFFF3E0),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Asignado al pedido #${pedidoAsignado.idPedido} (${pedidoAsignado.cliente.nombre} - ${pedidoAsignado.estadoPedido})",
                        fontSize = 11.sp,
                        color = Color(0xFFE65100),
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}
