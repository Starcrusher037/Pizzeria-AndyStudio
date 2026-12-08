package com.gourmet.pizzeriaapp.uimodule.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gourmet.pizzeriaapp.model.Producto
import com.gourmet.pizzeriaapp.uimodule.viewmodel.ConsultaViewModel
import com.gourmet.pizzeriaapp.uimodule.viewmodel.RegistroViewModel
import com.gourmet.pizzeriaapp.utilidades.FormatoUtilidades
import com.gourmet.pizzeriaapp.utilidades.PromocionFechaHelper
import com.gourmet.pizzeriaapp.utilidades.Promocionable
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NuevoPedidoScreen(
    viewModel: RegistroViewModel,
    consultaViewModel: ConsultaViewModel = viewModel()
) {
    var mostrarDialogoCombinar by remember { mutableStateOf(false) }
    val pedidoPreview = viewModel.obtenerPedidoPreview()
    val catalogoBase = consultaViewModel.catalogoBase

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp)
    ) {
        item {
            val hoy = LocalDate.now()
            val enPromo = PromocionFechaHelper.estaEnPeriodoPromocion(hoy)
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (enPromo) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Periodo Promocional Vigente (Ranges)",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = "Rango activo: ${PromocionFechaHelper.PERIODO_PROMOCIONAL.start} al ${PromocionFechaHelper.PERIODO_PROMOCIONAL.endInclusive}",
                        fontSize = 12.sp
                    )
                    Text(
                        text = if (enPromo) "Descuento de 10% adicional por fecha activo!" else "Hoy no aplica descuento por rango de fechas.",
                        fontWeight = FontWeight.Medium,
                        color = if (enPromo) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 13.sp
                    )
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "1. Datos del Cliente",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    OutlinedTextField(
                        value = viewModel.nombreCliente,
                        onValueChange = { viewModel.nombreCliente = it },
                        label = { Text("Nombre del Cliente *") },
                        placeholder = { Text("Ej: Valentina Carrasco") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = viewModel.telefonoCliente,
                            onValueChange = { viewModel.telefonoCliente = it },
                            label = { Text("Telefono (Opcional)") },
                            placeholder = { Text("Ej: 98765432") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        Button(
                            onClick = {
                                viewModel.formatearTelefonoCliente()
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp)
                        ) {
                            Text("Formatear", fontSize = 12.sp)
                        }
                    }

                    OutlinedTextField(
                        value = viewModel.emailCliente,
                        onValueChange = { viewModel.emailCliente = it },
                        label = { Text("Correo Electronico (Opcional)") },
                        placeholder = { Text("nombre@dominio.com") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = viewModel.direccionCliente,
                        onValueChange = { viewModel.direccionCliente = it },
                        label = { Text("Direccion de Entrega *") },
                        placeholder = { Text("Ej: Av. Las Heras 1234") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            }
        }

        item {
            Text(
                text = "2. Catalogo de Productos",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        items(catalogoBase) { producto ->
            ProductoCardNuevoPedido(producto = producto, onAgregar = { cantidad ->
                viewModel.agregarProductoAlCarrito(producto, cantidad)
            })
        }

        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "3. Items del Pedido (${viewModel.productosEnCarrito.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        if (viewModel.productosEnCarrito.isNotEmpty()) {
                            TextButton(onClick = { viewModel.limpiarCarrito() }) {
                                Text("Vaciar", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }

                    if (viewModel.productosEnCarrito.isEmpty()) {
                        Text(
                            text = "No has agregado productos al pedido aun.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        val agrupados = viewModel.productosEnCarrito.groupBy { it.nombre }
                        for ((nombre, items) in agrupados) {
                            val primerProd = items.first()
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${items.size}x $nombre",
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "$${"%,.2f".format(primerProd.precio * items.size)} ($${"%,.2f".format(primerProd.precio)} c/u)",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { viewModel.removerProductoDelCarrito(primerProd) }) {
                                    Text("-", fontSize = 16.sp)
                                }
                            }
                            HorizontalDivider()
                        }

                        OutlinedTextField(
                            value = viewModel.notasPedido,
                            onValueChange = { viewModel.notasPedido = it },
                            label = { Text("Notas especiales (Opcional)") },
                            placeholder = { Text("Ej: Sin cebolla, tocar timbre 2B") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedButton(
                            onClick = { mostrarDialogoCombinar = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Combinar con Pedido Adicional (Operador '+')")
                        }
                    }
                }
            }
        }

        if (pedidoPreview != null) {
            item {
                val (clienteExtraido, productosExtraidos, totalCalculado) = pedidoPreview
                val (nombreCli, emailCli, telCli) = clienteExtraido

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Desglose de Totales y Descuentos",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Cliente (Desestructurado): $nombreCli | ${telCli ?: "Sin tel"} | ${emailCli ?: "Sin email"}",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        HorizontalDivider()

                        FilaTotalNuevoPedido("Subtotal Bruto", "$${"%,.2f".format(pedidoPreview.calcularSubtotal())}")

                        val descVol = pedidoPreview.calcularDescuentoVolumen()
                        if (descVol > 0.0) {
                            FilaTotalNuevoPedido("Descuento Volumen (>3 productos, 10%)", "-$${"%,.2f".format(descVol)}", Color(0xFF2E7D32))
                        }

                        val descFecha = pedidoPreview.calcularDescuentoPorFecha()
                        if (descFecha > 0.0) {
                            FilaTotalNuevoPedido("Descuento Periodo Promo (10%)", "-$${"%,.2f".format(descFecha)}", Color(0xFF2E7D32))
                        }

                        val descAnotacion = pedidoPreview.calcularDescuentoPorAnotacion()
                        if (descAnotacion > 0.0) {
                            FilaTotalNuevoPedido("Descuento @Promocionable (Reflection)", "-$${"%,.2f".format(descAnotacion)}", Color(0xFF2E7D32))
                        }

                        FilaTotalNuevoPedido("Descuento Total Acumulado", "-$${"%,.2f".format(pedidoPreview.calcularDescuento())}", Color(0xFF2E7D32))
                        FilaTotalNuevoPedido("IVA incluido (19%)", "$${"%,.2f".format(pedidoPreview.calcularImpuestos())}")
                        HorizontalDivider()

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "TOTAL FINAL (Desestructurado):",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "$${"%,.2f".format(totalCalculado)}",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 20.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Button(
                            onClick = { viewModel.confirmarPedido() },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Confirmar y Registrar Pedido", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    if (mostrarDialogoCombinar) {
        DialogoCombinarPedidoNuevoPedido(
            catalogo = catalogoBase,
            onDismiss = { mostrarDialogoCombinar = false },
            onConfirmar = { productosExtra, notasExtra ->
                viewModel.combinarPedidoConAdicion(productosExtra, notasExtra)
                mostrarDialogoCombinar = false
            }
        )
    }

    if (viewModel.errorStockFaltante != null) {
        AlertDialog(
            onDismissRequest = { viewModel.limpiarErrorStock() },
            title = { Text("Stock Insuficiente") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("No hay suficientes insumos en inventario para procesar el pedido:")
                    viewModel.errorStockFaltante?.forEach {
                        Text("- $it", color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Puedes presionar 'Reabastecer Todo' para recargar los ingredientes de la simulacion.",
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
}

@Composable
fun ProductoCardNuevoPedido(
    producto: Producto,
    onAgregar: (Int) -> Unit
) {
    var cantidad by remember { mutableIntStateOf(1) }
    val esPromo = producto::class.java.isAnnotationPresent(Promocionable::class.java)
    val anotacion = if (esPromo) producto::class.java.getAnnotation(Promocionable::class.java) else null

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = producto.nombre,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Categoria: ${producto.categoria} | $${"%,.2f".format(producto.precio)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                if (anotacion != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "PROMO -${(anotacion.descuentoAdicional * 100).toInt()}%",
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            if (producto.ingredientes.isNotEmpty()) {
                Text(
                    text = "Ingredientes: ${producto.ingredientes.joinToString(", ")}",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = { if (cantidad > 1) cantidad-- },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Text("-", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        text = "$cantidad",
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp)
                    )
                    IconButton(
                        onClick = { if (cantidad < 100) cantidad++ },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Text("+", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Button(
                    onClick = {
                        onAgregar(cantidad)
                        cantidad = 1
                    },
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text("Agregar")
                }
            }
        }
    }
}

@Composable
fun FilaTotalNuevoPedido(etiqueta: String, valor: String, colorValor: Color = MaterialTheme.colorScheme.onSurface) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = etiqueta, fontSize = 13.sp)
        Text(text = valor, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = colorValor)
    }
}

@Composable
fun DialogoCombinarPedidoNuevoPedido(
    catalogo: List<Producto>,
    onDismiss: () -> Unit,
    onConfirmar: (List<Producto>, String?) -> Unit
) {
    var productoSeleccionadoIndex by remember { mutableIntStateOf(0) }
    var cantidadExtra by remember { mutableIntStateOf(1) }
    var notaExtra by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Combinar Pedido (Operador '+')") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Seleccione un producto para armar un pedido secundario y fusionarlo automaticamente mediante sobrecarga de operador:",
                    fontSize = 13.sp
                )

                catalogo.forEachIndexed { index, producto ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        RadioButton(
                            selected = (productoSeleccionadoIndex == index),
                            onClick = { productoSeleccionadoIndex = index }
                        )
                        Text(
                            text = "${producto.nombre} ($${"%,.2f".format(producto.precio)})",
                            fontSize = 13.sp
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Cantidad (1-100):")
                    IconButton(onClick = { if (cantidadExtra > 1) cantidadExtra-- }) {
                        Text("-", fontWeight = FontWeight.Bold)
                    }
                    Text("$cantidadExtra", fontWeight = FontWeight.Bold)
                    IconButton(onClick = { if (cantidadExtra < 100) cantidadExtra++ }) {
                        Text("+", fontWeight = FontWeight.Bold)
                    }
                }

                OutlinedTextField(
                    value = notaExtra,
                    onValueChange = { notaExtra = it },
                    label = { Text("Nota de la adicion (Opcional)") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                val productoElegido = catalogo.getOrNull(productoSeleccionadoIndex) ?: return@Button
                val productosAdicionales = List(cantidadExtra) { productoElegido }
                onConfirmar(productosAdicionales, notaExtra.ifBlank { null })
            }) {
                Text("Combinar con '+'")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
