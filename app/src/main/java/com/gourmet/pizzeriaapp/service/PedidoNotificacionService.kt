package com.gourmet.pizzeriaapp.service

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.gourmet.pizzeriaapp.PedidosActivity

/**
 * Servicio en segundo plano encargado de emitir notificaciones automaticas
 * cuando un pedido cambia de estado (por ejemplo "En camino" o "Listo"/entregado).
 */
class PedidoNotificacionService : Service() {

    companion object {
        const val CHANNEL_ID = "pizzeria_pedidos_channel"
        const val CHANNEL_NAME = "Estado de Pedidos"
        const val EXTRA_PEDIDO_ID = "extra_pedido_id"
        const val EXTRA_CLIENTE_NOMBRE = "extra_cliente_nombre"
        const val EXTRA_ESTADO_PEDIDO = "extra_estado_pedido"
        private const val FOREGROUND_NOTIFICATION_ID = 1001

        fun iniciarParaPedido(
            context: Context,
            pedidoId: Int,
            clienteNombre: String,
            estadoPedido: String
        ) {
            val intent = Intent(context, PedidoNotificacionService::class.java).apply {
                putExtra(EXTRA_PEDIDO_ID, pedidoId)
                putExtra(EXTRA_CLIENTE_NOMBRE, clienteNombre)
                putExtra(EXTRA_ESTADO_PEDIDO, estadoPedido)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                ContextCompat.startForegroundService(context, intent)
            } else {
                context.startService(intent)
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        crearCanalNotificacion()

        val pedidoId = intent?.getIntExtra(EXTRA_PEDIDO_ID, 0) ?: 0
        val clienteNombre = intent?.getStringExtra(EXTRA_CLIENTE_NOMBRE) ?: "Cliente"
        val estado = intent?.getStringExtra(EXTRA_ESTADO_PEDIDO) ?: "En camino"

        val titulo = when {
            estado.equals("En camino", ignoreCase = true) -> "Pedido #$pedidoId en camino"
            estado.equals("Listo", ignoreCase = true) -> "Pedido #$pedidoId listo / entregado"
            else -> "Actualización de pedido #$pedidoId"
        }
        val mensaje = "$clienteNombre, tu pedido ahora está: $estado."

        val openPedidosIntent = Intent(this, PedidosActivity::class.java).apply {
            this.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            pedidoId,
            openPedidosIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val foregroundNotification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(titulo)
            .setContentText(mensaje)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                FOREGROUND_NOTIFICATION_ID,
                foregroundNotification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
            )
        } else {
            startForeground(FOREGROUND_NOTIFICATION_ID, foregroundNotification)
        }

        val puedeNotificar = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED

        if (puedeNotificar && pedidoId > 0) {
            NotificationManagerCompat.from(this).notify(2000 + pedidoId, foregroundNotification)
        }

        stopSelf(startId)
        return START_NOT_STICKY
    }

    private fun crearCanalNotificacion() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notificaciones automáticas sobre el estado de tu pedido"
            }
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }
}
