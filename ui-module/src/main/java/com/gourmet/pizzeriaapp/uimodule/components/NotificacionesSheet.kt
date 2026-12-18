package com.gourmet.pizzeriaapp.uimodule.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gourmet.pizzeriaapp.model.NotificacionSistema
import com.gourmet.pizzeriaapp.model.TipoNotificacion
import com.gourmet.pizzeriaapp.uimodule.theme.*
import com.gourmet.pizzeriaapp.uimodule.viewmodel.RegistroViewModel

/**
 * Panel inferior interactivo para consultar alertas automaticas de pedidos,
 * entregas proximas y promociones especiales.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificacionesSheet(
    viewModel: RegistroViewModel,
    puedeEnviarPromos: Boolean,
    onDismiss: () -> Unit,
    onEnviarPromoSistema: (String, String) -> Unit = { _, _ -> }
) {
    val notificaciones by viewModel.notificaciones.collectAsState()
    var mostrarFormPromo by remember { mutableStateOf(false) }
    var tituloPromo by remember { mutableStateOf("¡Happy Hour Pizza!") }
    var mensajePromo by remember { mutableStateOf("20% de descuento en todas las pizzas familiares por las próximas 2 horas.") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = SurfaceCard,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Centro de Notificaciones",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "${notificaciones.count { !it.leida }} sin leer",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (notificaciones.any { !it.leida }) {
                        IconButton(onClick = { viewModel.marcarTodasNotificacionesLeidas() }) {
                            Icon(Icons.Default.DoneAll, contentDescription = "Marcar todas leídas", tint = FreshGreen)
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Cerrar")
                    }
                }
            }

            if (puedeEnviarPromos) {
                OutlinedButton(
                    onClick = { mostrarFormPromo = !mostrarFormPromo },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.Campaign, contentDescription = null, tint = PizzaRed, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (mostrarFormPromo) "Ocultar envío promocional" else "Enviar alerta de promoción a clientes",
                        color = PizzaRed,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    )
                }

                AnimatedVisibility(
                    visible = mostrarFormPromo,
                    enter = fadeIn(tween(300)),
                    exit = fadeOut(tween(250))
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SurfaceBeigeLight,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = tituloPromo,
                                onValueChange = { tituloPromo = it },
                                label = { Text("Título de promoción") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = mensajePromo,
                                onValueChange = { mensajePromo = it },
                                label = { Text("Mensaje para clientes") },
                                maxLines = 2,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = {
                                    if (tituloPromo.isNotBlank() && mensajePromo.isNotBlank()) {
                                        viewModel.enviarNotificacionPromocion(tituloPromo.trim(), mensajePromo.trim())
                                        onEnviarPromoSistema(tituloPromo.trim(), mensajePromo.trim())
                                        mostrarFormPromo = false
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = PizzaRed),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Emitir notificación automática", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            if (notificaciones.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No tienes notificaciones registradas.", color = TextSecondary)
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(notificaciones, key = { it.idNotificacion }) { notif ->
                        NotificacionItemCard(
                            notif = notif,
                            onClick = { viewModel.marcarNotificacionLeida(notif.idNotificacion) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificacionItemCard(
    notif: NotificacionSistema,
    onClick: () -> Unit
) {
    val (bgColor, accentColor, icono) = when (notif.tipo) {
        TipoNotificacion.PROMOCION -> Triple(FreshGreenLight, FreshGreen, Icons.Default.Campaign)
        TipoNotificacion.PROXIMO_ENTREGA -> Triple(Color(0xFFFFF3E0), Color(0xFFE65100), Icons.Default.LocalShipping)
        TipoNotificacion.ESTADO_PEDIDO -> Triple(PizzaRedLight, PizzaRed, Icons.Default.NotificationsActive)
        TipoNotificacion.SISTEMA -> Triple(SurfaceBeigeLight, TextPrimary, Icons.Default.NotificationsActive)
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (notif.leida) SurfaceBeigeLight.copy(alpha = 0.6f) else bgColor,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icono, contentDescription = null, tint = accentColor, modifier = Modifier.size(18.dp))
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = notif.titulo,
                        fontWeight = if (notif.leida) FontWeight.SemiBold else FontWeight.Bold,
                        fontSize = 13.sp,
                        color = TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = notif.fechaHora,
                        fontSize = 10.sp,
                        color = TextMuted
                    )
                }
                Text(
                    text = notif.mensaje,
                    fontSize = 12.sp,
                    color = TextSecondary,
                    lineHeight = 16.sp
                )
            }

            if (!notif.leida) {
                Box(
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(PizzaRed)
                )
            }
        }
    }
}
