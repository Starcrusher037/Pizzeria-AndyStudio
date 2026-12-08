package com.gourmet.pizzeriaapp.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities

/**
 * BroadcastReceiver encargado de escuchar cambios de conectividad Wi-Fi y
 * eventos de sincronizacion de pedidos.
 */
class WifiSyncBroadcastReceiver(
    private val onWifiDisponible: ((String?) -> Unit)? = null
) : BroadcastReceiver() {

    companion object {
        const val ACTION_SYNC_PEDIDOS = "com.gourmet.pizzeriaapp.ACTION_SYNC_PEDIDOS"
        const val EXTRA_MENSAJE = "extra_mensaje"
    }

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        when (action) {
            ConnectivityManager.CONNECTIVITY_ACTION -> {
                if (estaConectadoAWifi(context)) {
                    onWifiDisponible?.invoke("Wi-Fi conectado: pedidos listos para sincronizar.")
                } else {
                    onWifiDisponible?.invoke(null)
                }
            }
            ACTION_SYNC_PEDIDOS -> {
                val mensaje = intent.getStringExtra(EXTRA_MENSAJE)
                    ?: "Sincronización de pedidos ejecutada vía Broadcast."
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
