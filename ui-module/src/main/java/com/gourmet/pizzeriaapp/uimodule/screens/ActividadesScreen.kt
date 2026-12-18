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
import com.gourmet.pizzeriaapp.model.ActividadSistema
import com.gourmet.pizzeriaapp.model.EstadoActividad
import com.gourmet.pizzeriaapp.model.TipoActividad
import com.gourmet.pizzeriaapp.uimodule.theme.*
import com.gourmet.pizzeriaapp.uimodule.viewmodel.ActividadesViewModel

/**
 * Pantalla de Bitacora y Registro de Actividades del sistema.
 * Permite crear, consultar, filtrar, actualizar y eliminar eventos o interacciones.
 */
@Composable
fun ActividadesScreen(
    actividadesViewModel: ActividadesViewModel,
    usuarioActualNombre: String = "Personal Autorizado"
) {
    val actividades by actividadesViewModel.actividadesFiltradas.collectAsState()
    val busqueda by actividadesViewModel.busqueda.collectAsState()
    val tipoFiltro by actividadesViewModel.tipoFiltro.collectAsState()

    var mostrarDialogoNueva by remember { mutableStateOf(false) }
    var actividadEnEdicion by remember { mutableStateOf<ActividadSistema?>(null) }
    var actividadAEliminar by remember { mutableStateOf<ActividadSistema?>(null) }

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
                        text = "Bitácora de Actividades",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "${actividades.size} evento(s) registrados",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }

                Button(
                    onClick = { mostrarDialogoNueva = true },
                    colors = ButtonDefaults.buttonColors(containerColor = PizzaRed),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Registrar", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }

        item {
            AnimatedVisibility(
                visible = actividadesViewModel.mensajeEstado != null,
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
                            text = actividadesViewModel.mensajeEstado ?: "",
                            color = FreshGreen,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = { actividadesViewModel.consumirMensaje() }) {
                            Text("OK", color = FreshGreen, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = busqueda,
                onValueChange = { actividadesViewModel.actualizarBusqueda(it) },
                placeholder = { Text("Buscar por título, entidad (#ID/Cliente) o responsable...", fontSize = 13.sp) },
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
                item {
                    val activo = tipoFiltro == null
                    Surface(
                        color = if (activo) PizzaRed else SurfaceCard,
                        shape = RoundedCornerShape(50.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50.dp))
                            .clickable { actividadesViewModel.seleccionarTipoFiltro(null) }
                    ) {
                        Text(
                            text = "Todas",
                            color = if (activo) Color.White else TextPrimary,
                            fontSize = 12.sp,
                            fontWeight = if (activo) FontWeight.Bold else FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                        )
                    }
                }
                items(TipoActividad.entries) { tipo ->
                    val activo = tipoFiltro == tipo
                    Surface(
                        color = if (activo) PizzaRed else SurfaceCard,
                        shape = RoundedCornerShape(50.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50.dp))
                            .clickable { actividadesViewModel.seleccionarTipoFiltro(tipo) }
                    ) {
                        Text(
                            text = tipo.etiqueta,
                            color = if (activo) Color.White else TextPrimary,
                            fontSize = 12.sp,
                            fontWeight = if (activo) FontWeight.Bold else FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                        )
                    }
                }
            }
        }

        if (actividades.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No hay actividades que coincidan con los filtros actuales.",
                        color = TextSecondary,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            }
        } else {
            items(actividades, key = { it.idActividad }) { act ->
                val colorEstado = when (act.estado) {
                    EstadoActividad.COMPLETADA -> FreshGreen
                    EstadoActividad.EN_SEGUIMIENTO -> Color(0xFFE65100)
                    EstadoActividad.REGISTRADA -> PizzaRed
                }
                val bgEstado = when (act.estado) {
                    EstadoActividad.COMPLETADA -> FreshGreenLight
                    EstadoActividad.EN_SEGUIMIENTO -> Color(0xFFFFF3E0)
                    EstadoActividad.REGISTRADA -> PizzaRedLight
                }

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
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Surface(color = SurfaceBeigeLight, shape = RoundedCornerShape(50.dp)) {
                                    Text(
                                        text = act.tipo.etiqueta,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Surface(color = bgEstado, shape = RoundedCornerShape(50.dp)) {
                                    Text(
                                        text = act.estado.etiqueta,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colorEstado,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }

                            Row {
                                IconButton(
                                    onClick = { actividadEnEdicion = act },
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Icon(Icons.Default.Edit, contentDescription = "Editar", tint = PizzaRed, modifier = Modifier.size(16.dp))
                                }
                                IconButton(
                                    onClick = { actividadAEliminar = act },
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                                }
                            }
                        }

                        Text(
                            text = "#${act.idActividad} · ${act.titulo}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = TextPrimary
                        )
                        Text(
                            text = act.descripcion,
                            fontSize = 12.sp,
                            color = TextSecondary,
                            lineHeight = 16.sp
                        )
                        Text(
                            text = "Entidad: ${act.entidadTipo} (${act.entidadId}) · Por: ${act.usuarioResponsable} · ${act.fechaHora}",
                            fontSize = 11.sp,
                            color = TextMuted
                        )
                    }
                }
            }
        }
    }

    if (mostrarDialogoNueva) {
        ActividadFormDialog(
            tituloDialogo = "Registrar Nueva Actividad",
            actividadInicial = null,
            usuarioDefault = usuarioActualNombre,
            onDismiss = { mostrarDialogoNueva = false },
            onGuardar = { tipo, titulo, desc, entidadTipo, entidadId, estado ->
                if (actividadesViewModel.registrarActividad(
                        tipo = tipo,
                        titulo = titulo,
                        descripcion = desc,
                        entidadTipo = entidadTipo,
                        entidadId = entidadId,
                        usuarioResponsable = usuarioActualNombre,
                        estado = estado
                    )
                ) {
                    mostrarDialogoNueva = false
                }
            }
        )
    }

    actividadEnEdicion?.let { act ->
        ActividadFormDialog(
            tituloDialogo = "Actualizar Actividad #${act.idActividad}",
            actividadInicial = act,
            usuarioDefault = act.usuarioResponsable,
            onDismiss = { actividadEnEdicion = null },
            onGuardar = { _, titulo, desc, _, _, estado ->
                if (actividadesViewModel.actualizarActividad(act.idActividad, titulo, desc, estado)) {
                    actividadEnEdicion = null
                }
            }
        )
    }

    actividadAEliminar?.let { act ->
        AlertDialog(
            onDismissRequest = { actividadAEliminar = null },
            title = { Text("Eliminar Registro") },
            text = { Text("¿Deseas eliminar la actividad '${act.titulo}'?") },
            confirmButton = {
                Button(
                    onClick = {
                        actividadesViewModel.eliminarActividad(act.idActividad)
                        actividadAEliminar = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Eliminar", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { actividadAEliminar = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun ActividadFormDialog(
    tituloDialogo: String,
    actividadInicial: ActividadSistema?,
    usuarioDefault: String,
    onDismiss: () -> Unit,
    onGuardar: (TipoActividad, String, String, String, String, EstadoActividad) -> Unit
) {
    var tipo by remember { mutableStateOf(actividadInicial?.tipo ?: TipoActividad.INTERACCION) }
    var titulo by remember { mutableStateOf(actividadInicial?.titulo ?: "") }
    var descripcion by remember { mutableStateOf(actividadInicial?.descripcion ?: "") }
    var entidadTipo by remember { mutableStateOf(actividadInicial?.entidadTipo ?: "Pedido") }
    var entidadId by remember { mutableStateOf(actividadInicial?.entidadId ?: "102") }
    var estado by remember { mutableStateOf(actividadInicial?.estado ?: EstadoActividad.REGISTRADA) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tituloDialogo, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (actividadInicial == null) {
                    Text("Tipo:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(TipoActividad.entries) { t ->
                            FilterChip(
                                selected = tipo == t,
                                onClick = { tipo = t },
                                label = { Text(t.etiqueta, fontSize = 11.sp) }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = titulo,
                    onValueChange = { titulo = it },
                    label = { Text("Título *") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = descripcion,
                    onValueChange = { descripcion = it },
                    label = { Text("Descripción / Detalle *") },
                    maxLines = 3
                )
                if (actividadInicial == null) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = entidadTipo,
                            onValueChange = { entidadTipo = it },
                            label = { Text("Entidad") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = entidadId,
                            onValueChange = { entidadId = it },
                            label = { Text("ID / Nombre") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Text("Estado:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(EstadoActividad.entries) { est ->
                        FilterChip(
                            selected = estado == est,
                            onClick = { estado = est },
                            label = { Text(est.etiqueta, fontSize = 11.sp) }
                        )
                    }
                }
                Text("Responsable: $usuarioDefault", fontSize = 11.sp, color = TextMuted)
            }
        },
        confirmButton = {
            Button(
                onClick = { onGuardar(tipo, titulo, descripcion, entidadTipo, entidadId, estado) },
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
