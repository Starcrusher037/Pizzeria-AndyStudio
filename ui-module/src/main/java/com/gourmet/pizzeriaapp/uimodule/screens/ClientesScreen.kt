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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gourmet.pizzeriaapp.model.Cliente
import com.gourmet.pizzeriaapp.uimodule.theme.*
import com.gourmet.pizzeriaapp.uimodule.viewmodel.ActividadesViewModel
import com.gourmet.pizzeriaapp.uimodule.viewmodel.ClientesViewModel
import com.gourmet.pizzeriaapp.uimodule.viewmodel.OrdenCliente
import com.gourmet.pizzeriaapp.util.ValidadorEntrada

/**
 * Pantalla completa de gestion de clientes: crear, editar, eliminar,
 * buscar, ordenar y consultar preferencias de compra e historial.
 */
@Composable
fun ClientesScreen(
    clientesViewModel: ClientesViewModel,
    actividadesViewModel: ActividadesViewModel? = null,
    onAbrirHistorialCliente: (String) -> Unit = {}
) {
    val clientesFiltrados by clientesViewModel.clientesFiltrados.collectAsState()
    val busqueda by clientesViewModel.busqueda.collectAsState()
    val orden by clientesViewModel.orden.collectAsState()

    var mostrarFormulario by remember { mutableStateOf(false) }
    var nombreNuevo by remember { mutableStateOf("") }
    var direccionNueva by remember { mutableStateOf("") }
    var telefonoNuevo by remember { mutableStateOf("") }
    var emailNuevo by remember { mutableStateOf("") }
    var preferenciasNuevas by remember { mutableStateOf("") }

    var clienteEnEdicion by remember { mutableStateOf<Cliente?>(null) }
    var clienteAEliminar by remember { mutableStateOf<Cliente?>(null) }

    val nombreError = remember(nombreNuevo) {
        if (nombreNuevo.isBlank()) null
        else ValidadorEntrada.validarNombre(nombreNuevo).exceptionOrNull()?.message
    }
    val direccionError = remember(direccionNueva) {
        if (direccionNueva.isBlank()) null
        else ValidadorEntrada.validarDireccion(direccionNueva).exceptionOrNull()?.message
    }
    val telefonoError = remember(telefonoNuevo) {
        if (telefonoNuevo.isBlank()) null
        else ValidadorEntrada.validarTelefono(telefonoNuevo).exceptionOrNull()?.message
    }
    val emailError = remember(emailNuevo) {
        if (emailNuevo.isBlank()) null
        else ValidadorEntrada.validarEmail(emailNuevo).exceptionOrNull()?.message
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Gestión de Clientes",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "${clientesFiltrados.size} cliente(s) en vista",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }

                Button(
                    onClick = {
                        mostrarFormulario = !mostrarFormulario
                        clientesViewModel.limpiarMensaje()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PizzaRed),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (mostrarFormulario) "Ocultar" else "Nuevo", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }

        item {
            AnimatedVisibility(
                visible = clientesViewModel.mensajeEstado != null,
                enter = fadeIn(tween(300)),
                exit = fadeOut(tween(250))
            ) {
                val esError = clientesViewModel.esErrorMensaje
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (esError) MaterialTheme.colorScheme.errorContainer else FreshGreenLight,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = clientesViewModel.mensajeEstado ?: "",
                        color = if (esError) MaterialTheme.colorScheme.onErrorContainer else FreshGreen,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        item {
            AnimatedVisibility(
                visible = mostrarFormulario,
                enter = fadeIn(tween(350)),
                exit = fadeOut(tween(250))
            ) {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Registrar Nuevo Cliente",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = TextPrimary
                        )

                        OutlinedTextField(
                            value = nombreNuevo,
                            onValueChange = { nombreNuevo = it },
                            label = { Text("Nombre completo *") },
                            isError = nombreError != null,
                            supportingText = nombreError?.let { msg -> { Text(msg) } },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = direccionNueva,
                            onValueChange = { direccionNueva = it },
                            label = { Text("Dirección *") },
                            isError = direccionError != null,
                            supportingText = direccionError?.let { msg -> { Text(msg) } },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = telefonoNuevo,
                                onValueChange = { telefonoNuevo = it },
                                label = { Text("Teléfono") },
                                isError = telefonoError != null,
                                supportingText = telefonoError?.let { msg -> { Text(msg) } },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = emailNuevo,
                                onValueChange = { emailNuevo = it },
                                label = { Text("Correo") },
                                isError = emailError != null,
                                supportingText = emailError?.let { msg -> { Text(msg) } },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        OutlinedTextField(
                            value = preferenciasNuevas,
                            onValueChange = { preferenciasNuevas = it },
                            label = { Text("Preferencias de compra") },
                            placeholder = { Text("Ej: Masa delgada, sin cebolla, entrega sin contacto") },
                            maxLines = 2,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Button(
                            onClick = {
                                if (clientesViewModel.registrarCliente(
                                        nombre = nombreNuevo,
                                        direccion = direccionNueva,
                                        telefono = telefonoNuevo,
                                        email = emailNuevo,
                                        preferenciasCompra = preferenciasNuevas
                                    )
                                ) {
                                    nombreNuevo = ""
                                    direccionNueva = ""
                                    telefonoNuevo = ""
                                    emailNuevo = ""
                                    preferenciasNuevas = ""
                                    mostrarFormulario = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PizzaRed),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Guardar Cliente", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = busqueda,
                onValueChange = { clientesViewModel.actualizarBusqueda(it) },
                placeholder = { Text("Buscar por nombre, dirección, teléfono o preferencia...", fontSize = 13.sp) },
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
                items(OrdenCliente.entries) { opcion ->
                    val activo = (orden == opcion)
                    Surface(
                        color = if (activo) PizzaRed else SurfaceCard,
                        shape = RoundedCornerShape(50.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50.dp))
                            .clickable { clientesViewModel.seleccionarOrden(opcion) }
                    ) {
                        Text(
                            text = opcion.etiqueta,
                            color = if (activo) Color.White else TextPrimary,
                            fontSize = 12.sp,
                            fontWeight = if (activo) FontWeight.Bold else FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                        )
                    }
                }
            }
        }

        if (clientesFiltrados.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No se encontraron clientes con el filtro aplicado.",
                        color = TextSecondary,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            }
        } else {
            items(clientesFiltrados, key = { "${it.nombre}|${it.email}" }) { cliente ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = cliente.nombre,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = TextPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            Row {
                                IconButton(
                                    onClick = {
                                        actividadesViewModel?.actualizarBusqueda(cliente.nombre)
                                        onAbrirHistorialCliente(cliente.nombre)
                                    },
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(Icons.Default.History, contentDescription = "Historial", tint = ForestGreen, modifier = Modifier.size(18.dp))
                                }
                                IconButton(
                                    onClick = { clienteEnEdicion = cliente },
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(Icons.Default.Edit, contentDescription = "Editar", tint = PizzaRed, modifier = Modifier.size(18.dp))
                                }
                                IconButton(
                                    onClick = { clienteAEliminar = cliente },
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                }
                            }
                        }

                        Text(
                            text = "Dirección: ${cliente.direccion}",
                            fontSize = 13.sp,
                            color = TextSecondary
                        )
                        Text(
                            text = "Tel: ${cliente.telefono ?: "Sin teléfono"} · Email: ${cliente.email ?: "Sin correo"}",
                            fontSize = 12.sp,
                            color = TextMuted
                        )
                        if (cliente.preferenciasCompra.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = SurfaceBeigeLight
                            ) {
                                Text(
                                    text = "Preferencias: ${cliente.preferenciasCompra}",
                                    fontSize = 12.sp,
                                    color = TextPrimary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    clienteEnEdicion?.let { original ->
        EditarClienteDialog(
            cliente = original,
            onDismiss = { clienteEnEdicion = null },
            onGuardar = { nombre, dir, tel, mail, prefs ->
                if (clientesViewModel.actualizarCliente(original, nombre, dir, tel, mail, prefs)) {
                    clienteEnEdicion = null
                }
            }
        )
    }

    clienteAEliminar?.let { cliente ->
        AlertDialog(
            onDismissRequest = { clienteAEliminar = null },
            title = { Text("Eliminar Cliente") },
            text = { Text("¿Seguro que deseas eliminar el registro de '${cliente.nombre}'?") },
            confirmButton = {
                Button(
                    onClick = {
                        clientesViewModel.eliminarCliente(cliente)
                        clienteAEliminar = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Eliminar", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { clienteAEliminar = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun EditarClienteDialog(
    cliente: Cliente,
    onDismiss: () -> Unit,
    onGuardar: (String, String, String, String, String) -> Unit
) {
    var nombre by remember(cliente) { mutableStateOf(cliente.nombre) }
    var direccion by remember(cliente) { mutableStateOf(cliente.direccion) }
    var telefono by remember(cliente) { mutableStateOf(cliente.telefono ?: "") }
    var email by remember(cliente) { mutableStateOf(cliente.email ?: "") }
    var preferencias by remember(cliente) { mutableStateOf(cliente.preferenciasCompra) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Actualizar Cliente", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre completo *") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = direccion,
                    onValueChange = { direccion = it },
                    label = { Text("Dirección *") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = telefono,
                    onValueChange = { telefono = it },
                    label = { Text("Teléfono") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Correo") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = preferencias,
                    onValueChange = { preferencias = it },
                    label = { Text("Preferencias de compra") },
                    maxLines = 2
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onGuardar(nombre, direccion, telefono, email, preferencias) },
                colors = ButtonDefaults.buttonColors(containerColor = PizzaRed)
            ) {
                Text("Guardar cambios", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
