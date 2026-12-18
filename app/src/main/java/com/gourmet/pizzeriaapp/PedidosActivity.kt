package com.gourmet.pizzeriaapp

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gourmet.pizzeriaapp.receiver.WifiSyncBroadcastReceiver
import com.gourmet.pizzeriaapp.service.PedidoNotificacionService
import com.gourmet.pizzeriaapp.uimodule.screens.PedidosFigmaScreen
import com.gourmet.pizzeriaapp.uimodule.theme.PizzeriaAppTheme
import com.gourmet.pizzeriaapp.uimodule.viewmodel.RegistroViewModel
import com.gourmet.pizzeriaapp.util.CompartirPedidoHelper

/**
 * Actividad dedicada a la gestion y seguimiento de pedidos.
 * Soporta apertura directa mediante Intent explicito y enlace externo (pizzeria://confirmacion).
 */
class PedidosActivity : ComponentActivity() {

    companion object {
        fun newIntent(context: Context): Intent = Intent(context, PedidosActivity::class.java)
    }

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val deepLinkPedidoId = intent?.data?.getQueryParameter("pedidoId")

        setContent {
            PizzeriaAppTheme {
                val registroViewModel: RegistroViewModel = viewModel()
                val pedidos by registroViewModel.pedidos.collectAsState()
                val estadoSyncWifi by WifiSyncBroadcastReceiver.estadoSyncWifi.collectAsState()
                val pedidoActivo = pedidos.firstOrNull()

                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { Text("Gestión de Pedidos") },
                            navigationIcon = {
                                IconButton(onClick = { finish() }) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Volver"
                                    )
                                }
                            },
                            actions = {
                                if (pedidoActivo != null) {
                                    IconButton(
                                        onClick = {
                                            CompartirPedidoHelper.compartir(this@PedidosActivity, pedidoActivo)
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Share,
                                            contentDescription = "Compartir pedido"
                                        )
                                    }
                                }
                            }
                        )
                    }
                ) { padding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding)
                    ) {
                        if (!estadoSyncWifi.isNullOrBlank()) {
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = estadoSyncWifi!!,
                                    modifier = Modifier.padding(12.dp),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }

                        if (!deepLinkPedidoId.isNullOrBlank()) {
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = "Confirmación recibida desde enlace externo para el pedido #$deepLinkPedidoId",
                                    modifier = Modifier.padding(12.dp),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }

                        PedidosFigmaScreen(
                            registroViewModel = registroViewModel,
                            onNavigateToNuevoPedido = {
                                startActivity(NuevoPedidoActivity.newIntent(this@PedidosActivity))
                            },
                            onEstadoActualizado = { pedido, nuevoEstado ->
                                PedidoNotificacionService.iniciarParaPedido(
                                    context = this@PedidosActivity,
                                    pedidoId = pedido.idPedido,
                                    clienteNombre = pedido.cliente.nombre,
                                    estadoPedido = nuevoEstado
                                )
                            },
                            onCompartirPedido = { pedido ->
                                CompartirPedidoHelper.compartir(this@PedidosActivity, pedido)
                            },
                            onVerActividadesPedido = { pedido ->
                                startActivity(
                                    ActividadesActivity.newIntent(
                                        this@PedidosActivity,
                                        pedido.idPedido.toString()
                                    )
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}
