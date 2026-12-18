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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeliveryDining
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.gourmet.pizzeriaapp.model.Pedido
import com.gourmet.pizzeriaapp.uimodule.theme.*
import com.gourmet.pizzeriaapp.uimodule.viewmodel.OrdenPedido
import com.gourmet.pizzeriaapp.uimodule.viewmodel.RegistroViewModel
import com.gourmet.pizzeriaapp.utilidades.FormatoUtilidades

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PedidosFigmaScreen(
    registroViewModel: RegistroViewModel,
    onNavigateToNuevoPedido: () -> Unit,
    onEstadoActualizado: (Pedido, String) -> Unit = { _, _ -> },
    onCompartirPedido: (Pedido) -> Unit = {},
    onVerActividadesPedido: (Pedido) -> Unit = {},
    esPersonalOAdmin: Boolean = true
) {
    val pedidos by registroViewModel.pedidos.collectAsState()
    val pedidosFiltrados = remember(
        pedidos,
        registroViewModel.busquedaPedido,
        registroViewModel.filtroEstadoPedido,
        registroViewModel.ordenPedido
    ) {
        registroViewModel.filtrarYOrdenarPedidos(pedidos)
    }

    val pedidosActivos = pedidosFiltrados.filter {
        !esPedidoFinalizado(it.estadoPedido)
    }
    val pedidoActivoPrincipal = pedidosActivos.firstOrNull()
    val otrosPedidosActivos = if (pedidoActivoPrincipal != null) {
        pedidosActivos.drop(1)
    } else {
        emptyList()
    }
    val pedidosAnteriores = pedidosFiltrados.filter {
        esPedidoFinalizado(it.estadoPedido)
    }

    var pedidoEnEdicion by remember { mutableStateOf<Pedido?>(null) }
    var pedidoParaEliminar by remember { mutableStateOf<Pedido?>(null) }
    var pedidoParaRepartidor by remember { mutableStateOf<Pedido?>(null) }

    val estadosFiltro = listOf(
        "Todos",
        "En preparacion",
        "En el horno",
        "En camino",
        "Próximo a entregar",
        "Entregado",
        "Cancelado"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(top = 10.dp, bottom = 28.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Pedidos y Seguimiento",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Surface(
                    color = FreshGreenLight,
                    shape = RoundedCornerShape(50.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(FreshGreen)
                        )
                        Text(
                            text = "${pedidos.size} total",
                            color = FreshGreen,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = registroViewModel.busquedaPedido,
                onValueChange = { registroViewModel.busquedaPedido = it },
                placeholder = { Text("Buscar por #ID, cliente, dirección o pizza...", fontSize = 13.sp) },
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
                items(estadosFiltro) { estado ->
                    val activo = registroViewModel.filtroEstadoPedido == estado
                    Surface(
                        color = if (activo) PizzaRed else SurfaceCard,
                        shape = RoundedCornerShape(50.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50.dp))
                            .clickable { registroViewModel.filtroEstadoPedido = estado }
                    ) {
                        Text(
                            text = estado,
                            color = if (activo) Color.White else TextPrimary,
                            fontSize = 12.sp,
                            fontWeight = if (activo) FontWeight.Bold else FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                        )
                    }
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(OrdenPedido.entries) { orden ->
                    val activo = registroViewModel.ordenPedido == orden
                    FilterChip(
                        selected = activo,
                        onClick = { registroViewModel.ordenPedido = orden },
                        label = { Text(orden.etiqueta, fontSize = 11.sp) }
                    )
                }
            }
        }

        item {
            if (pedidoActivoPrincipal != null) {
                PedidoActivoCard(
                    pedido = pedidoActivoPrincipal,
                    esPersonalOAdmin = esPersonalOAdmin,
                    onActualizarEstado = { siguiente ->
                        registroViewModel.cambiarEstadoPedido(pedidoActivoPrincipal, siguiente)
                        registroViewModel.notificar("Estado de pedido #${pedidoActivoPrincipal.idPedido}: $siguiente")
                        onEstadoActualizado(pedidoActivoPrincipal, siguiente)
                    },
                    onCancelar = {
                        registroViewModel.cambiarEstadoPedido(pedidoActivoPrincipal, "Cancelado")
                        registroViewModel.notificar("Pedido #${pedidoActivoPrincipal.idPedido} cancelado.")
                        onEstadoActualizado(pedidoActivoPrincipal, "Cancelado")
                    },
                    onAsignarRepartidor = { pedidoParaRepartidor = pedidoActivoPrincipal },
                    onEditar = { pedidoEnEdicion = pedidoActivoPrincipal },
                    onEliminar = { pedidoParaEliminar = pedidoActivoPrincipal },
                    onCompartir = { onCompartirPedido(pedidoActivoPrincipal) },
                    onVerActividades = { onVerActividadesPedido(pedidoActivoPrincipal) }
                )
            } else {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "No hay pedidos activos con el filtro actual",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "Crea un nuevo pedido para seguir su preparación, asignación de repartidor y entrega en tiempo real.",
                            fontSize = 13.sp,
                            color = TextSecondary,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                        Button(
                            onClick = onNavigateToNuevoPedido,
                            colors = ButtonDefaults.buttonColors(containerColor = PizzaRed),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Hacer un pedido", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        if (otrosPedidosActivos.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Otros pedidos activos",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "${otrosPedidosActivos.size} activo(s)",
                        fontSize = 12.sp,
                        color = PizzaRed,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            items(otrosPedidosActivos, key = { it.idPedido }) { pedido ->
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn(tween(300)),
                    exit = fadeOut(tween(250))
                ) {
                    PedidoListaCard(
                        pedido = pedido,
                        esPersonalOAdmin = esPersonalOAdmin,
                        onVolverAPedir = {},
                        onActualizarEstado = {
                            val siguiente = siguienteEstadoPedido(pedido.estadoPedido)
                            registroViewModel.cambiarEstadoPedido(pedido, siguiente)
                            registroViewModel.notificar("Estado de pedido #${pedido.idPedido}: $siguiente")
                            onEstadoActualizado(pedido, siguiente)
                        },
                        onCancelar = {
                            registroViewModel.cambiarEstadoPedido(pedido, "Cancelado")
                            registroViewModel.notificar("Pedido #${pedido.idPedido} cancelado.")
                            onEstadoActualizado(pedido, "Cancelado")
                        },
                        onEditar = { pedidoEnEdicion = pedido },
                        onEliminar = { pedidoParaEliminar = pedido },
                        onAsignarRepartidor = { pedidoParaRepartidor = pedido },
                        onCompartir = { onCompartirPedido(pedido) },
                        onVerActividades = { onVerActividadesPedido(pedido) }
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Pedidos anteriores",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = "${pedidosAnteriores.size} registro(s)",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }
        }

        if (pedidosAnteriores.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No hay pedidos entregados o cancelados registrados para el filtro actual.",
                        fontSize = 13.sp,
                        color = TextSecondary,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(pedidosAnteriores, key = { it.idPedido }) { pedido ->
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn(tween(300)),
                    exit = fadeOut(tween(250))
                ) {
                    PedidoListaCard(
                        pedido = pedido,
                        esPersonalOAdmin = esPersonalOAdmin,
                        onVolverAPedir = {
                            pedido.productos.forEach { prod ->
                                registroViewModel.agregarProductoAlCarrito(prod, 1)
                            }
                            registroViewModel.notificar("Productos del pedido #${pedido.idPedido} agregados al carrito.")
                        },
                        onActualizarEstado = {},
                        onCancelar = {},
                        onEditar = { pedidoEnEdicion = pedido },
                        onEliminar = { pedidoParaEliminar = pedido },
                        onAsignarRepartidor = { pedidoParaRepartidor = pedido },
                        onCompartir = { onCompartirPedido(pedido) },
                        onVerActividades = { onVerActividadesPedido(pedido) }
                    )
                }
            }
        }
    }

    pedidoEnEdicion?.let { pedido ->
        EditarPedidoDialog(
            pedido = pedido,
            onDismiss = { pedidoEnEdicion = null },
            onGuardar = { notas, tipoEntrega, prefs ->
                registroViewModel.actualizarDetallesPedido(pedido, notas, tipoEntrega, prefs)
                pedidoEnEdicion = null
            }
        )
    }

    pedidoParaEliminar?.let { pedido ->
        AlertDialog(
            onDismissRequest = { pedidoParaEliminar = null },
            title = { Text("Eliminar Pedido #${pedido.idPedido}") },
            text = { Text("¿Estás seguro de eliminar el pedido de ${pedido.cliente.nombre}? Esta acción quedará registrada en la bitácora.") },
            confirmButton = {
                Button(
                    onClick = {
                        registroViewModel.eliminarPedido(pedido)
                        pedidoParaEliminar = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Eliminar", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { pedidoParaEliminar = null }) { Text("Cancelar") }
            }
        )
    }

    pedidoParaRepartidor?.let { pedido ->
        val revision = registroViewModel.repartidoresRevision
        val repartidores = remember(revision) { registroViewModel.listaRepartidores }
        AlertDialog(
            onDismissRequest = { pedidoParaRepartidor = null },
            title = { Text("Asignar Repartidor · #${pedido.idPedido}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Selecciona un repartidor disponible para iniciar el despacho:", fontSize = 13.sp)
                    repartidores.forEach { rep ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (rep.disponible) SurfaceBeigeLight else Color(0xFFFFEBEE),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(enabled = rep.disponible) {
                                    val asignado = registroViewModel.asignarRepartidorAPedido(pedido, rep.idRepartidor)
                                    if (asignado != null) {
                                        onEstadoActualizado(pedido, "En camino")
                                    }
                                    pedidoParaRepartidor = null
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(rep.nombre, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text("Distancia: ${rep.distanciaKm} km", fontSize = 12.sp, color = TextSecondary)
                                }
                                Text(
                                    text = if (rep.disponible) "Asignar" else "En Ruta",
                                    color = if (rep.disponible) FreshGreen else PizzaRed,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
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
                        pedidoParaRepartidor = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PizzaRed)
                ) {
                    Text("Auto-asignar más cercano", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { pedidoParaRepartidor = null }) { Text("Cancelar") }
            }
        )
    }
}

private fun esPedidoFinalizado(estado: String): Boolean {
    return estado.equals("Entregado", ignoreCase = true) ||
        estado.equals("Listo", ignoreCase = true) ||
        estado.equals("Cancelado", ignoreCase = true)
}

private fun siguienteEstadoPedido(estadoActual: String): String {
    return when (estadoActual) {
        "En preparacion", "En preparación" -> "En el horno"
        "En el horno" -> "En camino"
        "En camino" -> "Próximo a entregar"
        "Próximo a entregar", "Proximo a entregar", "Listo" -> "Entregado"
        else -> "En preparacion"
    }
}

@Composable
private fun PedidoActivoCard(
    pedido: Pedido,
    esPersonalOAdmin: Boolean,
    onActualizarEstado: (String) -> Unit,
    onCancelar: () -> Unit,
    onAsignarRepartidor: () -> Unit,
    onEditar: () -> Unit,
    onEliminar: () -> Unit,
    onCompartir: () -> Unit,
    onVerActividades: () -> Unit
) {
    val pasoActual = when (pedido.estadoPedido) {
        "En preparacion", "En preparación" -> 0
        "En el horno" -> 1
        "En camino" -> 2
        "Próximo a entregar", "Proximo a entregar" -> 3
        "Listo", "Entregado" -> 4
        else -> 0
    }
    val estadoSubtitulo = when (pedido.estadoPedido) {
        "En preparacion", "En preparación" -> "Recibido y en preparación artesanal"
        "En el horno" -> "Tu pizza se está horneando"
        "En camino" -> "Repartidor en camino hacia ${pedido.cliente.direccion}"
        "Próximo a entregar", "Proximo a entregar" -> "¡Aviso! El repartidor está muy cerca"
        "Listo", "Entregado" -> "Pedido completado y entregado"
        else -> "Estado: ${pedido.estadoPedido}"
    }
    val tiempoEstimado = when (pedido.estadoPedido) {
        "En preparacion", "En preparación", "En el horno" -> "20–25 min"
        "En camino" -> "10–15 min"
        "Próximo a entregar", "Proximo a entregar" -> "2–4 min"
        "Listo", "Entregado" -> "Completado"
        else -> "-"
    }
    val resumenProductos = pedido.productos
        .groupBy { it.nombre }
        .entries
        .joinToString(" + ") { "${it.value.size}x ${it.key}" }
    val ingredientesResumen = pedido.productos
        .flatMap { it.ingredientes }
        .distinct()
        .take(5)
        .joinToString(", ")

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(PizzaRedLight),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Whatshot,
                            contentDescription = "Estado",
                            tint = PizzaRed,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f, fill = false)) {
                        Text(
                            text = pedido.estadoPedido,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = estadoSubtitulo,
                            fontSize = 11.sp,
                            color = TextSecondary,
                            lineHeight = 15.sp
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(text = "Tiempo estimado", fontSize = 11.sp, color = TextMuted)
                    Text(
                        text = tiempoEstimado,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = PizzaRed
                    )
                }
            }

            ProgressTimeline(pasoActual = pasoActual)

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SurfaceBeigeLight,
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
                        model = "https://images.unsplash.com/photo-1628840042765-356cda07504e?w=500&q=80",
                        contentDescription = "Pedido",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(68.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = resumenProductos.ifBlank { "Productos del pedido" },
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (ingredientesResumen.isNotBlank()) {
                            Text(
                                text = "Ingredientes: $ingredientesResumen",
                                fontSize = 11.sp,
                                color = TextMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = "Cliente: ${pedido.cliente.nombre} · ${pedido.tipoEntrega}",
                            fontSize = 11.sp,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (!pedido.preferenciasEntrega.isNullOrBlank()) {
                            Text(
                                text = "Pref: ${pedido.preferenciasEntrega}",
                                fontSize = 11.sp,
                                color = ForestGreen,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = "Total: ${FormatoUtilidades.formatearCLP(pedido.calcularTotal(), incluirMoneda = true)}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Default.Spa, contentDescription = null, tint = FreshGreen, modifier = Modifier.size(16.dp))
                    Text(
                        text = buildString {
                            append("Pedido #${pedido.idPedido}")
                            pedido.repartidorAsignado?.let { append(" · Repartidor: ${it.nombre}") }
                        },
                        fontSize = 12.sp,
                        color = TextSecondary,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row {
                    IconButton(onClick = onVerActividades, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.History, contentDescription = "Actividades", tint = ForestGreen, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onCompartir, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Share, contentDescription = "Compartir", tint = TextPrimary, modifier = Modifier.size(18.dp))
                    }
                    if (esPersonalOAdmin) {
                        IconButton(onClick = onEditar, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.Edit, contentDescription = "Editar", tint = PizzaRed, modifier = Modifier.size(18.dp))
                        }
                        IconButton(onClick = onEliminar, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            if (esPersonalOAdmin) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onAsignarRepartidor,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.DeliveryDining, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Repartidor", fontSize = 12.sp, maxLines = 1)
                    }

                    OutlinedButton(
                        onClick = onCancelar,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text("Cancelar", color = PizzaRed, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }

                    Button(
                        onClick = { onActualizarEstado(siguienteEstadoPedido(pedido.estadoPedido)) },
                        colors = ButtonDefaults.buttonColors(containerColor = PizzaRed),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1.2f),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text("Actualizar", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PedidoListaCard(
    pedido: Pedido,
    esPersonalOAdmin: Boolean,
    onVolverAPedir: () -> Unit,
    onActualizarEstado: () -> Unit,
    onCancelar: () -> Unit,
    onEditar: () -> Unit,
    onEliminar: () -> Unit,
    onAsignarRepartidor: () -> Unit,
    onCompartir: () -> Unit,
    onVerActividades: () -> Unit
) {
    val finalizado = esPedidoFinalizado(pedido.estadoPedido)
    val resumenProductos = pedido.productos
        .groupBy { it.nombre }
        .entries
        .joinToString(" + ") { "${it.value.size}x ${it.key}" }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Pedido #${pedido.idPedido} · ${pedido.fecha}",
                        fontSize = 11.sp,
                        color = TextMuted
                    )
                    Text(
                        text = resumenProductos,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${pedido.cliente.nombre} · ${pedido.tipoEntrega} · ${FormatoUtilidades.formatearCLP(pedido.calcularTotal(), true)}",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                    if (!pedido.preferenciasEntrega.isNullOrBlank()) {
                        Text(
                            text = "Preferencias: ${pedido.preferenciasEntrega}",
                            fontSize = 11.sp,
                            color = ForestGreen
                        )
                    }
                }

                Surface(
                    color = if (pedido.estadoPedido == "Entregado" || pedido.estadoPedido == "Listo") FreshGreenLight else PizzaRedLight,
                    shape = RoundedCornerShape(50.dp)
                ) {
                    Text(
                        text = pedido.estadoPedido,
                        color = if (pedido.estadoPedido == "Entregado" || pedido.estadoPedido == "Listo") FreshGreen else PizzaRed,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row {
                    IconButton(onClick = onVerActividades, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.History, contentDescription = "Historial", tint = ForestGreen, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onCompartir, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Share, contentDescription = "Compartir", tint = TextPrimary, modifier = Modifier.size(18.dp))
                    }
                    if (esPersonalOAdmin) {
                        IconButton(onClick = onEditar, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.Edit, contentDescription = "Editar", tint = PizzaRed, modifier = Modifier.size(18.dp))
                        }
                        IconButton(onClick = onEliminar, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                        }
                    }
                }

                if (finalizado) {
                    Button(
                        onClick = onVolverAPedir,
                        colors = ButtonDefaults.buttonColors(containerColor = PizzaRed),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Volver a pedir", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (!finalizado && esPersonalOAdmin) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedButton(
                        onClick = onAsignarRepartidor,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.DeliveryDining, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Repartidor", fontSize = 12.sp, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onCancelar,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text("Cancelar", color = PizzaRed, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    }
                    Button(
                        onClick = onActualizarEstado,
                        colors = ButtonDefaults.buttonColors(containerColor = PizzaRed),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text("Actualizar", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun EditarPedidoDialog(
    pedido: Pedido,
    onDismiss: () -> Unit,
    onGuardar: (String?, String, String?) -> Unit
) {
    var notas by remember(pedido) { mutableStateOf(pedido.notas ?: "") }
    var tipoEntrega by remember(pedido) { mutableStateOf(pedido.tipoEntrega) }
    var preferencias by remember(pedido) { mutableStateOf(pedido.preferenciasEntrega ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Editar Pedido #${pedido.idPedido}", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Modalidad de entrega:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(Pedido.TIPOS_ENTREGA_VALIDOS) { tipo ->
                        FilterChip(
                            selected = tipoEntrega == tipo,
                            onClick = { tipoEntrega = tipo },
                            label = { Text(tipo, fontSize = 11.sp) }
                        )
                    }
                }
                OutlinedTextField(
                    value = preferencias,
                    onValueChange = { preferencias = it },
                    label = { Text("Preferencias de entrega") },
                    maxLines = 2
                )
                OutlinedTextField(
                    value = notas,
                    onValueChange = { notas = it },
                    label = { Text("Notas de cocina / cliente") },
                    maxLines = 2
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onGuardar(notas, tipoEntrega, preferencias) },
                colors = ButtonDefaults.buttonColors(containerColor = PizzaRed)
            ) {
                Text("Guardar", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

@Composable
private fun ProgressTimeline(pasoActual: Int) {
    val pasos = listOf("Recibido", "Horno", "En camino", "Cerca", "Entregado")

    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            pasos.forEachIndexed { index, _ ->
                val colorSegmento = when {
                    index < pasoActual -> FreshGreen
                    index == pasoActual -> PizzaRed
                    else -> Color(0xFFEADBCE)
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(3.dp))
                        .background(colorSegmento)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            pasos.forEachIndexed { index, nombre ->
                val colorTexto = when {
                    index < pasoActual -> FreshGreen
                    index == pasoActual -> PizzaRed
                    else -> TextMuted
                }
                Text(
                    text = nombre,
                    fontSize = 10.sp,
                    fontWeight = if (index <= pasoActual) FontWeight.Bold else FontWeight.Normal,
                    color = colorTexto
                )
            }
        }
    }
}
