package com.gourmet.pizzeriaapp

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.content.ContextCompat
import com.gourmet.pizzeriaapp.receiver.WifiSyncBroadcastReceiver
import com.gourmet.pizzeriaapp.service.PedidoNotificacionService
import com.gourmet.pizzeriaapp.uimodule.PizzeriaMainScreen
import com.gourmet.pizzeriaapp.uimodule.theme.PizzeriaAppTheme
import com.gourmet.pizzeriaapp.util.CompartirPedidoHelper

/**
 * Punto de entrada de la aplicacion.
 * Coordina permisos de notificaciones, observa el estado global del BroadcastReceiver
 * de Wi-Fi (registrado en [PizzeriaApplication]), la navegacion mediante Intents
 * explicitos hacia las demas Activities y la UI principal.
 */
class MainActivity : ComponentActivity() {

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

        setContent {
            PizzeriaAppTheme {
                val estadoSyncWifi by WifiSyncBroadcastReceiver.estadoSyncWifi.collectAsState()

                PizzeriaMainScreen(
                    mensajeSyncWifi = estadoSyncWifi,
                    requiereLogin = true,
                    onAbrirPedidosActivity = { startActivity(PedidosActivity.newIntent(this)) },
                    onAbrirClientesActivity = { startActivity(ClientesActivity.newIntent(this)) },
                    onAbrirRepartidoresActivity = { startActivity(RepartidoresActivity.newIntent(this)) },
                    onAbrirNuevoPedidoActivity = { startActivity(NuevoPedidoActivity.newIntent(this)) },
                    onAbrirActividadesActivity = { startActivity(ActividadesActivity.newIntent(this)) },
                    onCompartirPedido = { pedido -> CompartirPedidoHelper.compartir(this, pedido) },
                    onEstadoPedidoCambiado = { pedido, nuevoEstado ->
                        PedidoNotificacionService.iniciarParaPedido(
                            context = this,
                            pedidoId = pedido.idPedido,
                            clienteNombre = pedido.cliente.nombre,
                            estadoPedido = nuevoEstado
                        )
                    },
                    onPedidoCreado = { pedido ->
                        PedidoNotificacionService.iniciarParaPedido(
                            context = this,
                            pedidoId = pedido.idPedido,
                            clienteNombre = pedido.cliente.nombre,
                            estadoPedido = pedido.estadoPedido
                        )
                    },
                    onEnviarPromoSistema = { titulo, mensaje ->
                        PedidoNotificacionService.iniciarParaPromocion(
                            context = this,
                            titulo = titulo,
                            mensaje = mensaje
                        )
                    }
                )
            }
        }
    }
}
