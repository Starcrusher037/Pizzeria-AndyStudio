package com.gourmet.pizzeriaapp

import android.app.Application
import android.content.Context
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import androidx.core.content.ContextCompat
import com.gourmet.pizzeriaapp.receiver.WifiSyncBroadcastReceiver

/**
 * Clase Application de Pizzeria Gourmet.
 * Registra [WifiSyncBroadcastReceiver] y el callback de red a nivel de toda la
 * aplicacion para que la escucha de conectividad Wi-Fi y sincronizacion de pedidos
 * no dependa de que MainActivity este visible.
 */
class PizzeriaApplication : Application() {

    private val wifiReceiver = WifiSyncBroadcastReceiver()
    private var connectivityManager: ConnectivityManager? = null
    private var networkCallback: ConnectivityManager.NetworkCallback? = null

    override fun onCreate() {
        super.onCreate()
        registrarEscuchaGlobalWifi()
    }

    private fun registrarEscuchaGlobalWifi() {
        // Evaluar estado inicial de Wi-Fi
        WifiSyncBroadcastReceiver.actualizarEstadoWifi(
            conectado = wifiReceiver.estaConectadoAWifi(this)
        )

        // Registrar BroadcastReceiver en contexto Application (persiste entre Activities)
        val filter = IntentFilter().apply {
            @Suppress("DEPRECATION")
            addAction(ConnectivityManager.CONNECTIVITY_ACTION)
            addAction(WifiSyncBroadcastReceiver.ACTION_SYNC_PEDIDOS)
        }
        ContextCompat.registerReceiver(
            this,
            wifiReceiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED
        )

        // Registrar NetworkCallback moderno para API 24+ (compatible con Android 8+)
        connectivityManager = getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val request = NetworkRequest.Builder()
            .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
            .build()

        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                WifiSyncBroadcastReceiver.actualizarEstadoWifi(
                    conectado = true,
                    mensaje = "Wi-Fi conectado: pedidos listos para sincronizar."
                )
            }

            override fun onLost(network: Network) {
                if (!wifiReceiver.estaConectadoAWifi(this@PizzeriaApplication)) {
                    WifiSyncBroadcastReceiver.actualizarEstadoWifi(
                        conectado = false,
                        mensaje = null
                    )
                }
            }
        }
        networkCallback = callback
        try {
            connectivityManager?.registerNetworkCallback(request, callback)
        } catch (_: SecurityException) {
            // Si el dispositivo restringe el callback, el BroadcastReceiver sigue activo.
        }
    }

    override fun onTerminate() {
        super.onTerminate()
        try {
            unregisterReceiver(wifiReceiver)
        } catch (_: IllegalArgumentException) {
        }
        networkCallback?.let { cb ->
            try {
                connectivityManager?.unregisterNetworkCallback(cb)
            } catch (_: IllegalArgumentException) {
            }
        }
    }
}
