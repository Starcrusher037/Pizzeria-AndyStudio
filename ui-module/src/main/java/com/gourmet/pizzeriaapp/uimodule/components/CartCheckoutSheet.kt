package com.gourmet.pizzeriaapp.uimodule.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.gourmet.pizzeriaapp.model.Pedido
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gourmet.pizzeriaapp.model.Producto
import com.gourmet.pizzeriaapp.uimodule.theme.*
import com.gourmet.pizzeriaapp.uimodule.viewmodel.RegistroViewModel
import com.gourmet.pizzeriaapp.util.ValidadorEntrada
import com.gourmet.pizzeriaapp.utilidades.FormatoUtilidades
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartCheckoutSheet(
    viewModel: RegistroViewModel,
    onDismiss: () -> Unit,
    onPedidoConfirmado: () -> Unit
) {
    val items = viewModel.productosEnCarrito
    val itemsAgrupados = remember(items.toList()) {
        items.groupBy { it.nombre }
    }
    val pedidoPreview = viewModel.obtenerPedidoPreview()
    var pasoCheckout by remember { mutableStateOf(false) }
    var errorLocal by remember { mutableStateOf<String?>(null) }
    var procesandoPedido by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = SurfaceCard,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (pasoCheckout) "Datos de Entrega" else "Tu Carrito",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                IconButton(onClick = onDismiss) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Cerrar")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (items.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Tu carrito está vacío",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Agrega deliciosas pizzas desde el menú",
                            fontSize = 13.sp,
                            color = TextMuted
                        )
                    }
                }
            } else if (!pasoCheckout) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(itemsAgrupados.entries.toList()) { entry ->
                        val primerProducto = entry.value.first()
                        val cantidad = entry.value.size

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = SurfaceBeigeLight,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = entry.key,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "${FormatoUtilidades.formatearCLP(primerProducto.precio, incluirMoneda = true)} c/u",
                                        fontSize = 12.sp,
                                        color = TextSecondary
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(SurfaceBeige)
                                            .clickable { viewModel.removerProductoDelCarrito(primerProducto) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Remove,
                                            contentDescription = "Quitar",
                                            modifier = Modifier.size(16.dp),
                                            tint = TextPrimary
                                        )
                                    }

                                    Text(
                                        text = "$cantidad",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = TextPrimary
                                    )

                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(PizzaRed)
                                            .clickable { viewModel.agregarProductoAlCarrito(primerProducto, 1) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Add,
                                            contentDescription = "Agregar",
                                            modifier = Modifier.size(16.dp),
                                            tint = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (pedidoPreview != null) {
                    val subtotal = pedidoPreview.calcularSubtotal()
                    val descFecha = pedidoPreview.calcularDescuentoPorFecha()
                    val descVolumen = pedidoPreview.calcularDescuentoVolumen()
                    val descAnotacion = pedidoPreview.calcularDescuentoPorAnotacion()
                    val impuestos = pedidoPreview.calcularImpuestos()
                    val total = pedidoPreview.calcularTotal()

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SurfaceBeigeLight,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Subtotal:", fontSize = 13.sp, color = TextSecondary)
                                Text(FormatoUtilidades.formatearCLP(subtotal, incluirMoneda = true), fontSize = 13.sp, color = TextPrimary)
                            }
                            if (descFecha > 0) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Promo Noviembre (10%):", fontSize = 13.sp, color = FreshGreen)
                                    Text("-${FormatoUtilidades.formatearCLP(descFecha, incluirMoneda = true)}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = FreshGreen)
                                }
                            }
                            if (descVolumen > 0) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Descuento volumen (>3 pizzas):", fontSize = 13.sp, color = FreshGreen)
                                    Text("-${FormatoUtilidades.formatearCLP(descVolumen, incluirMoneda = true)}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = FreshGreen)
                                }
                            }
                            if (descAnotacion > 0) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Promo especial producto:", fontSize = 13.sp, color = FreshGreen)
                                    Text("-${FormatoUtilidades.formatearCLP(descAnotacion, incluirMoneda = true)}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = FreshGreen)
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("IVA incluido (19%):", fontSize = 13.sp, color = TextSecondary)
                                Text(FormatoUtilidades.formatearCLP(impuestos, incluirMoneda = true), fontSize = 13.sp, color = TextSecondary)
                            }
                            HorizontalDivider(color = SurfaceBeige)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Total a pagar:", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                                Text(
                                    FormatoUtilidades.formatearCLP(total, incluirMoneda = true),
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = PizzaRed
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { pasoCheckout = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PizzaRed),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "Continuar con el pedido",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color.White
                    )
                }
            } else {
                if (viewModel.errorStockFaltante != null) {
                    AlertDialog(
                        onDismissRequest = { viewModel.limpiarErrorStock() },
                        title = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(22.dp)
                                )
                                Text("Stock Insuficiente")
                            }
                        },
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("No hay suficientes insumos en inventario para procesar el pedido:")
                                viewModel.errorStockFaltante?.forEach {
                                    Text("• $it", color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    "Puedes presionar 'Reabastecer Todo' para recargar los ingredientes de la simulación.",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        },
                        confirmButton = {
                            Button(onClick = {
                                viewModel.reabastecerTodo()
                            }) {
                                Text("Reabastecer Todo (+15)")
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { viewModel.limpiarErrorStock() }) {
                                Text("Cerrar")
                            }
                        }
                    )
                }

                val nombreError = remember(viewModel.nombreCliente) {
                    if (viewModel.nombreCliente.isBlank()) null
                    else ValidadorEntrada.validarNombre(viewModel.nombreCliente).exceptionOrNull()?.message
                }
                val direccionError = remember(viewModel.direccionCliente) {
                    if (viewModel.direccionCliente.isBlank()) null
                    else ValidadorEntrada.validarDireccion(viewModel.direccionCliente).exceptionOrNull()?.message
                }
                val telefonoError = remember(viewModel.telefonoCliente) {
                    if (viewModel.telefonoCliente.isBlank()) null
                    else ValidadorEntrada.validarTelefono(viewModel.telefonoCliente).exceptionOrNull()?.message
                }
                val emailError = remember(viewModel.emailCliente) {
                    if (viewModel.emailCliente.isBlank()) null
                    else ValidadorEntrada.validarEmail(viewModel.emailCliente).exceptionOrNull()?.message
                }

                val clientesRegistrados by viewModel.clientesRegistrados.collectAsState()

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (clientesRegistrados.isNotEmpty()) {
                        Text(
                            text = "Cliente frecuente (toca para completar):",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextSecondary
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(clientesRegistrados.toList()) { cli ->
                                AssistChip(
                                    onClick = {
                                        viewModel.cargarClienteEnFormulario(cli)
                                        errorLocal = null
                                    },
                                    label = { Text(cli.nombre, fontSize = 11.sp) }
                                )
                            }
                        }
                    }

                    Text(
                        text = "Modalidad de entrega:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextSecondary
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(Pedido.TIPOS_ENTREGA_VALIDOS) { tipo ->
                            FilterChip(
                                selected = viewModel.tipoEntrega == tipo,
                                onClick = { viewModel.tipoEntrega = tipo },
                                label = { Text(tipo, fontSize = 11.sp) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = viewModel.nombreCliente,
                        onValueChange = { viewModel.nombreCliente = it; errorLocal = null },
                        label = { Text("Tu Nombre Completo *") },
                        placeholder = { Text("Ej: Valentina Carrasco") },
                        isError = nombreError != null,
                        supportingText = nombreError?.let { msg -> { Text(msg) } },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PizzaRed,
                            unfocusedBorderColor = SurfaceBeige
                        )
                    )

                    OutlinedTextField(
                        value = viewModel.direccionCliente,
                        onValueChange = { viewModel.direccionCliente = it; errorLocal = null },
                        label = { Text("Dirección de Entrega *") },
                        placeholder = { Text("Av. Providencia 1234, Providencia") },
                        isError = direccionError != null,
                        supportingText = direccionError?.let { msg -> { Text(msg) } },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PizzaRed,
                            unfocusedBorderColor = SurfaceBeige
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = viewModel.telefonoCliente,
                            onValueChange = { viewModel.telefonoCliente = it; errorLocal = null },
                            label = { Text("Teléfono") },
                            placeholder = { Text("+56 9 8765 4321") },
                            isError = telefonoError != null,
                            supportingText = telefonoError?.let { msg -> { Text(msg) } },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PizzaRed,
                                unfocusedBorderColor = SurfaceBeige
                            )
                        )
                        OutlinedTextField(
                            value = viewModel.emailCliente,
                            onValueChange = { viewModel.emailCliente = it; errorLocal = null },
                            label = { Text("Correo") },
                            placeholder = { Text("cliente@email.com") },
                            isError = emailError != null,
                            supportingText = emailError?.let { msg -> { Text(msg) } },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PizzaRed,
                                unfocusedBorderColor = SurfaceBeige
                            )
                        )
                    }

                    OutlinedTextField(
                        value = viewModel.preferenciasEntrega,
                        onValueChange = { viewModel.preferenciasEntrega = it },
                        label = { Text("Preferencias de entrega") },
                        placeholder = { Text("Ej: Timbre 4B, dejar en conserjería") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PizzaRed,
                            unfocusedBorderColor = SurfaceBeige
                        )
                    )

                    OutlinedTextField(
                        value = viewModel.notasPedido,
                        onValueChange = { viewModel.notasPedido = it },
                        label = { Text("Notas de cocina (opcional)") },
                        placeholder = { Text("Ej: Masa bien dorada, sin picante") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = false,
                        maxLines = 2,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PizzaRed,
                            unfocusedBorderColor = SurfaceBeige
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    if (errorLocal != null) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                    tint = MaterialTheme.colorScheme.error
                                )
                                Text(
                                    text = errorLocal!!,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = { errorLocal = null },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Cerrar error",
                                        modifier = Modifier.size(16.dp),
                                        tint = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { pasoCheckout = false },
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Volver", color = TextSecondary)
                        }

                        Button(
                            onClick = {
                                if (!procesandoPedido) {
                                    coroutineScope.launch {
                                        procesandoPedido = true
                                        kotlinx.coroutines.delay(2000)
                                        val exito = viewModel.confirmarPedido()
                                        procesandoPedido = false
                                        if (exito) {
                                            onPedidoConfirmado()
                                        } else {
                                            errorLocal = viewModel.mensajeNotificacion
                                            viewModel.consumirNotificacion()
                                        }
                                    }
                                }
                            },
                            enabled = !procesandoPedido,
                            modifier = Modifier
                                .weight(2f)
                                .height(50.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PizzaRed),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            if (procesandoPedido) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        color = Color.White,
                                        strokeWidth = 2.dp
                                    )
                                    Text(
                                        text = "Registrando...",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = Color.White
                                    )
                                }
                            } else {
                                Text(
                                    text = "Confirmar Pedido",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
