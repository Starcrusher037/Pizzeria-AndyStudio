package com.gourmet.pizzeriaapp

import android.Manifest
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import com.gourmet.pizzeriaapp.receiver.WifiSyncBroadcastReceiver
import com.gourmet.pizzeriaapp.service.PedidoNotificacionService
import com.gourmet.pizzeriaapp.uimodule.PizzeriaMainScreen
import com.gourmet.pizzeriaapp.uimodule.theme.PizzeriaAppTheme
import com.gourmet.pizzeriaapp.util.CompartirPedidoHelper

/**
 * Punto de entrada de la aplicacion.
 * Coordina permisos de notificaciones, BroadcastReceiver de Wi-Fi,
 * navegacion mediante Intents explicitos hacia las demas Activities y la UI principal.
 */
class MainActivity : ComponentActivity() {

    private var estadoSyncWifi by mutableStateOf<String?>(null)
    private lateinit var wifiReceiver: WifiSyncBroadcastReceiver

    private val requestNotificationPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ -> }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            requestNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        wifiReceiver = WifiSyncBroadcastReceiver { mensaje ->
            estadoSyncWifi = mensaje
        }

        setContent {
            PizzeriaAppTheme {
                PizzeriaMainScreen(
                    mensajeSyncWifi = estadoSyncWifi,
                    onAbrirPedidosActivity = { startActivity(PedidosActivity.newIntent(this)) },
                    onAbrirClientesActivity = { startActivity(ClientesActivity.newIntent(this)) },
                    onAbrirRepartidoresActivity = { startActivity(RepartidoresActivity.newIntent(this)) },
                    onAbrirNuevoPedidoActivity = { startActivity(NuevoPedidoActivity.newIntent(this)) },
                    onCompartirPedido = { pedido -> CompartirPedidoHelper.compartir(this, pedido) },
                    onEstadoPedidoCambiado = { pedido, nuevoEstado ->
                        if (nuevoEstado == "En camino" || nuevoEstado == "Listo") {
                            PedidoNotificacionService.iniciarParaPedido(
                                context = this,
                                pedidoId = pedido.idPedido,
                                clienteNombre = pedido.cliente.nombre,
                                estadoPedido = nuevoEstado
                            )
                        }
                    }
                )
            }
        }
    }

    override fun onStart() {
        super.onStart()
        if (!wifiReceiver.estaConectadoAWifi(this)) {
            estadoSyncWifi = null
        }
        val filter = IntentFilter().apply {
            addAction(ConnectivityManager.CONNECTIVITY_ACTION)
            addAction(WifiSyncBroadcastReceiver.ACTION_SYNC_PEDIDOS)
        }
        ContextCompat.registerReceiver(
            this,
            wifiReceiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
    }

    override fun onStop() {
        super.onStop()
        unregisterReceiver(wifiReceiver)
    }
}
