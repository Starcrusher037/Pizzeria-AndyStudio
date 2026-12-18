package com.gourmet.pizzeriaapp.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * BroadcastReceiver encargado de escuchar cambios de conectividad Wi-Fi y
 * eventos de sincronizacion de pedidos a nivel de aplicacion.
 *
 * Mantiene un estado observable compartido ([estadoSyncWifi] y [wifiConectado])
 * para que todas las Activities y pantallas reflejen las actualizaciones sin
 * depender del ciclo de vida de una sola pantalla.
 */
class WifiSyncBroadcastReceiver(
    private val onWifiDisponible: ((String?) -> Unit)? = null
) : BroadcastReceiver() {

    companion object {
        const val ACTION_SYNC_PEDIDOS = "com.gourmet.pizzeriaapp.ACTION_SYNC_PEDIDOS"
        const val EXTRA_MENSAJE = "extra_mensaje"

        private val _estadoSyncWifi = MutableStateFlow<String?>(null)
        val estadoSyncWifi: StateFlow<String?> = _estadoSyncWifi.asStateFlow()

        private val _wifiConectado = MutableStateFlow(false)
        val wifiConectado: StateFlow<Boolean> = _wifiConectado.asStateFlow()

        fun actualizarEstadoWifi(conectado: Boolean, mensaje: String? = null) {
            _wifiConectado.value = conectado
            _estadoSyncWifi.value = when {
                mensaje != null -> mensaje
                conectado -> "Wi-Fi conectado: pedidos listos para sincronizar."
                else -> null
            }
        }

        fun limpiarEstado() {
            _wifiConectado.value = false
            _estadoSyncWifi.value = null
        }
    }

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        when (action) {
            ConnectivityManager.CONNECTIVITY_ACTION -> {
                if (estaConectadoAWifi(context)) {
                    val mensaje = "Wi-Fi conectado: pedidos listos para sincronizar."
                    actualizarEstadoWifi(conectado = true, mensaje = mensaje)
                    onWifiDisponible?.invoke(mensaje)
                } else {
                    actualizarEstadoWifi(conectado = false, mensaje = null)
                    onWifiDisponible?.invoke(null)
                }
            }
            ACTION_SYNC_PEDIDOS -> {
                val mensaje = intent.getStringExtra(EXTRA_MENSAJE)
                    ?: "Sincronización de pedidos ejecutada vía Broadcast."
                actualizarEstadoWifi(conectado = estaConectadoAWifi(context), mensaje = mensaje)
                onWifiDisponible?.invoke(mensaje)
            }
        }
    }

    fun estaConectadoAWifi(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        val network = cm.activeNetwork ?: return false
        val capabilities = cm.getNetworkCapabilities(network) ?: return false
        return capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
    }
}
