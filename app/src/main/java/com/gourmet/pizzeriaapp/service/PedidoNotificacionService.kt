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
import com.gourmet.pizzeriaapp.model.EstadoActividad
import com.gourmet.pizzeriaapp.model.TipoActividad
import com.gourmet.pizzeriaapp.model.TipoNotificacion
import com.gourmet.pizzeriaapp.repository.RepositoryProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap

/**
 * Servicio en primer plano encargado de realizar seguimiento autónomo de pedidos
 * en segundo plano, avanzar automáticamente sus estados y emitir notificaciones
 * del sistema sin depender de cambios manuales del usuario.
 */
class PedidoNotificacionService : Service() {

    companion object {
        const val CHANNEL_ID = "pizzeria_pedidos_channel"
        const val CHANNEL_NAME = "Estado de Pedidos"
        const val ACTION_SEGUIR_PEDIDO = "com.gourmet.pizzeriaapp.ACTION_SEGUIR_PEDIDO"
        const val ACTION_PROMOCION = "com.gourmet.pizzeriaapp.ACTION_PROMOCION"
        const val ACTION_DETENER_SEGUIMIENTO = "com.gourmet.pizzeriaapp.ACTION_DETENER_SEGUIMIENTO"

        const val EXTRA_PEDIDO_ID = "extra_pedido_id"
        const val EXTRA_CLIENTE_NOMBRE = "extra_cliente_nombre"
        const val EXTRA_ESTADO_PEDIDO = "extra_estado_pedido"
        const val EXTRA_TITULO_CUSTOM = "extra_titulo_custom"
        const val EXTRA_MENSAJE_CUSTOM = "extra_mensaje_custom"
        const val EXTRA_AUTO_PROGRESO = "extra_auto_progreso"
        const val EXTRA_INTERVALO_MS = "extra_intervalo_ms"

        const val INTERVALO_PROGRESO_DEFAULT_MS = 15_000L
        private const val FOREGROUND_NOTIFICATION_ID = 1001

        /**
         * Calcula el siguiente estado en el ciclo de vida de un pedido.
         * Retorna null si el pedido ya alcanzó un estado final (Entregado, Listo o Cancelado).
         */
        fun calcularSiguienteEstado(estadoActual: String): String? {
            return when (estadoActual.trim().lowercase()) {
                "en preparacion", "en preparación" -> "En el horno"
                "en el horno" -> "En camino"
                "en camino" -> "Próximo a entregar"
                "próximo a entregar", "proximo a entregar" -> "Entregado"
                "entregado", "listo", "cancelado" -> null
                else -> "En el horno"
            }
        }

        fun esEstadoFinal(estado: String): Boolean {
            return when (estado.trim().lowercase()) {
                "entregado", "listo", "cancelado" -> true
                else -> false
            }
        }

        fun iniciarParaPedido(
            context: Context,
            pedidoId: Int,
            clienteNombre: String,
            estadoPedido: String,
            autoProgreso: Boolean = true,
            intervaloMs: Long = INTERVALO_PROGRESO_DEFAULT_MS
        ) {
            val intent = Intent(context, PedidoNotificacionService::class.java).apply {
                action = ACTION_SEGUIR_PEDIDO
                putExtra(EXTRA_PEDIDO_ID, pedidoId)
                putExtra(EXTRA_CLIENTE_NOMBRE, clienteNombre)
                putExtra(EXTRA_ESTADO_PEDIDO, estadoPedido)
                putExtra(EXTRA_AUTO_PROGRESO, autoProgreso)
                putExtra(EXTRA_INTERVALO_MS, intervaloMs)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                ContextCompat.startForegroundService(context, intent)
            } else {
                context.startService(intent)
            }
        }

        fun iniciarParaPromocion(
            context: Context,
            titulo: String,
            mensaje: String
        ) {
            val intent = Intent(context, PedidoNotificacionService::class.java).apply {
                action = ACTION_PROMOCION
                putExtra(EXTRA_PEDIDO_ID, 9999)
                putExtra(EXTRA_TITULO_CUSTOM, titulo)
                putExtra(EXTRA_MENSAJE_CUSTOM, mensaje)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                ContextCompat.startForegroundService(context, intent)
            } else {
                context.startService(intent)
            }
        }

        fun detenerSeguimiento(context: Context, pedidoId: Int? = null) {
            val intent = Intent(context, PedidoNotificacionService::class.java).apply {
                action = ACTION_DETENER_SEGUIMIENTO
                if (pedidoId != null) {
                    putExtra(EXTRA_PEDIDO_ID, pedidoId)
                }
            }
            context.startService(intent)
        }
    }

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val trabajosActivos = ConcurrentHashMap<Int, Job>()

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        crearCanalNotificacion()

        if (intent?.action == ACTION_DETENER_SEGUIMIENTO) {
            val pedidoId = intent.getIntExtra(EXTRA_PEDIDO_ID, 0)
            if (pedidoId > 0) {
                trabajosActivos.remove(pedidoId)?.cancel()
            } else {
                trabajosActivos.values.forEach { it.cancel() }
                trabajosActivos.clear()
            }
            verificarDetencionSiSinTrabajos()
            return START_NOT_STICKY
        }

        val pedidoId = intent?.getIntExtra(EXTRA_PEDIDO_ID, 0) ?: 0
        val clienteNombre = intent?.getStringExtra(EXTRA_CLIENTE_NOMBRE) ?: "Cliente"
        val estado = intent?.getStringExtra(EXTRA_ESTADO_PEDIDO) ?: "En preparacion"
        val tituloCustom = intent?.getStringExtra(EXTRA_TITULO_CUSTOM)
        val mensajeCustom = intent?.getStringExtra(EXTRA_MENSAJE_CUSTOM)
        val autoProgreso = intent?.getBooleanExtra(EXTRA_AUTO_PROGRESO, true) ?: true
        val intervaloMs = (intent?.getLongExtra(EXTRA_INTERVALO_MS, INTERVALO_PROGRESO_DEFAULT_MS)
            ?: INTERVALO_PROGRESO_DEFAULT_MS).coerceAtLeast(1_000L)

        val esPromocion = intent?.action == ACTION_PROMOCION || tituloCustom != null

        val titulo = tituloCustom ?: construirTitulo(pedidoId, estado)
        val mensaje = mensajeCustom ?: construirMensaje(clienteNombre, estado)

        val notificacion = construirNotificacion(
            pedidoId = pedidoId,
            titulo = titulo,
            mensaje = mensaje,
            enCurso = !esPromocion && !esEstadoFinal(estado),
            incluirAccionDetener = !esPromocion && !esEstadoFinal(estado)
        )

        if (esPromocion) {
            if (trabajosActivos.isEmpty()) {
                iniciarEnPrimerPlano(notificacion)
                publicarNotificacion(2000 + pedidoId, notificacion)
                stopForegroundCompat()
                stopSelfResult(startId)
                return START_NOT_STICKY
            }
            // Mantener intacta la notificación de seguimiento activo en primer plano.
            publicarNotificacion(2000 + pedidoId, notificacion)
            return START_REDELIVER_INTENT
        }

        iniciarEnPrimerPlano(notificacion)

        if (pedidoId > 0) {
            publicarNotificacion(2000 + pedidoId, notificacion)

            if (esEstadoFinal(estado)) {
                // Cancelar cualquier seguimiento previo para este pedido.
                trabajosActivos.remove(pedidoId)?.cancel()
                verificarDetencionSiSinTrabajos()
                return START_NOT_STICKY
            }

            if (autoProgreso) {
                iniciarSeguimientoAutonomo(
                    pedidoId = pedidoId,
                    clienteNombre = clienteNombre,
                    estadoInicial = estado,
                    intervaloMs = intervaloMs
                )
            }
        } else {
            verificarDetencionSiSinTrabajos()
            return START_NOT_STICKY
        }

        return START_REDELIVER_INTENT
    }

    private fun iniciarSeguimientoAutonomo(
        pedidoId: Int,
        clienteNombre: String,
        estadoInicial: String,
        intervaloMs: Long
    ) {
        // Reemplazar un trabajo anterior del mismo pedido para evitar duplicados.
        trabajosActivos.remove(pedidoId)?.cancel()

        val job = serviceScope.launch {
            var estadoActual = estadoInicial
            while (isActive) {
                delay(intervaloMs)

                val pedidoRepo = RepositoryProvider.pedidoRepository.obtenerPedidos()
                    .find { it.idPedido == pedidoId }

                // Si el pedido fue eliminado o ya llegó a un estado final manualmente, cerrar seguimiento.
                if (pedidoRepo != null) {
                    estadoActual = pedidoRepo.estadoPedido
                    if (esEstadoFinal(estadoActual)) {
                        break
                    }
                }

                val siguienteEstado = calcularSiguienteEstado(estadoActual) ?: break
                estadoActual = siguienteEstado

                if (pedidoRepo != null) {
                    RepositoryProvider.pedidoRepository.actualizarEstadoPedido(pedidoId, siguienteEstado)
                    RepositoryProvider.actividadRepository.registrarActividad(
                        tipo = TipoActividad.PEDIDO,
                        titulo = "Pedido #$pedidoId -> $siguienteEstado (automático)",
                        descripcion = "Actualización automática en segundo plano para ${pedidoRepo.cliente.nombre}.",
                        entidadTipo = "Pedido",
                        entidadId = pedidoId.toString(),
                        usuarioResponsable = "PedidoNotificacionService",
                        estado = if (esEstadoFinal(siguienteEstado)) {
                            EstadoActividad.COMPLETADA
                        } else {
                            EstadoActividad.EN_SEGUIMIENTO
                        }
                    )
                    RepositoryProvider.notificacionRepository.emitirNotificacion(
                        titulo = construirTitulo(pedidoId, siguienteEstado),
                        mensaje = construirMensaje(pedidoRepo.cliente.nombre, siguienteEstado),
                        tipo = if (siguienteEstado.contains("próximo", ignoreCase = true) ||
                            siguienteEstado.contains("proximo", ignoreCase = true)
                        ) {
                            TipoNotificacion.PROXIMO_ENTREGA
                        } else {
                            TipoNotificacion.ESTADO_PEDIDO
                        },
                        pedidoId = pedidoId,
                        destinatarioEmail = pedidoRepo.cliente.email
                    )
                }

                val nombreNotif = pedidoRepo?.cliente?.nombre ?: clienteNombre
                val finalizado = esEstadoFinal(siguienteEstado)
                val notifActualizada = construirNotificacion(
                    pedidoId = pedidoId,
                    titulo = construirTitulo(pedidoId, siguienteEstado),
                    mensaje = construirMensaje(nombreNotif, siguienteEstado),
                    enCurso = !finalizado,
                    incluirAccionDetener = !finalizado
                )

                actualizarNotificacionForeground(notifActualizada)
                publicarNotificacion(2000 + pedidoId, notifActualizada)

                if (finalizado) {
                    break
                }
            }

            trabajosActivos.remove(pedidoId)
            verificarDetencionSiSinTrabajos()
        }

        trabajosActivos[pedidoId] = job
    }

    private fun verificarDetencionSiSinTrabajos() {
        if (trabajosActivos.isEmpty()) {
            stopForegroundCompat()
            stopSelf()
        }
    }

    private fun construirTitulo(pedidoId: Int, estado: String): String = when {
        estado.equals("En preparacion", ignoreCase = true) ||
            estado.equals("En preparación", ignoreCase = true) -> "Pedido #$pedidoId en preparación"
        estado.equals("En el horno", ignoreCase = true) -> "Pedido #$pedidoId en el horno"
        estado.equals("En camino", ignoreCase = true) -> "Pedido #$pedidoId en camino"
        estado.equals("Próximo a entregar", ignoreCase = true) ||
            estado.equals("Proximo a entregar", ignoreCase = true) -> "¡Pedido #$pedidoId próximo a entregar!"
        estado.equals("Entregado", ignoreCase = true) ||
            estado.equals("Listo", ignoreCase = true) -> "Pedido #$pedidoId entregado"
        estado.equals("Cancelado", ignoreCase = true) -> "Pedido #$pedidoId cancelado"
        else -> "Actualización de pedido #$pedidoId"
    }

    private fun construirMensaje(clienteNombre: String, estado: String): String = when {
        estado.equals("Próximo a entregar", ignoreCase = true) ||
            estado.equals("Proximo a entregar", ignoreCase = true) ->
            "$clienteNombre, tu repartidor está llegando con tu pedido."
        estado.equals("Entregado", ignoreCase = true) ->
            "$clienteNombre, tu pedido fue entregado. ¡Buen provecho!"
        estado.equals("Cancelado", ignoreCase = true) ->
            "$clienteNombre, tu pedido ha sido cancelado."
        else -> "$clienteNombre, tu pedido ahora está: $estado."
    }

    private fun construirNotificacion(
        pedidoId: Int,
        titulo: String,
        mensaje: String,
        enCurso: Boolean,
        incluirAccionDetener: Boolean
    ): android.app.Notification {
        val openPedidosIntent = Intent(this, PedidosActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            pedidoId,
            openPedidosIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(titulo)
            .setContentText(mensaje)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setOngoing(enCurso)
            .setAutoCancel(!enCurso)

        if (incluirAccionDetener && pedidoId > 0) {
            val stopIntent = Intent(this, PedidoNotificacionService::class.java).apply {
                action = ACTION_DETENER_SEGUIMIENTO
                putExtra(EXTRA_PEDIDO_ID, pedidoId)
            }
            val stopPendingIntent = PendingIntent.getService(
                this,
                3000 + pedidoId,
                stopIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            builder.addAction(
                android.R.drawable.ic_menu_close_clear_cancel,
                "Detener",
                stopPendingIntent
            )
        }

        return builder.build()
    }

    private fun iniciarEnPrimerPlano(notification: android.app.Notification) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                FOREGROUND_NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
            )
        } else {
            startForeground(FOREGROUND_NOTIFICATION_ID, notification)
        }
    }

    private fun actualizarNotificacionForeground(notification: android.app.Notification) {
        if (puedeNotificar()) {
            NotificationManagerCompat.from(this).notify(FOREGROUND_NOTIFICATION_ID, notification)
        }
    }

    private fun publicarNotificacion(notificationId: Int, notification: android.app.Notification) {
        if (puedeNotificar()) {
            NotificationManagerCompat.from(this).notify(notificationId, notification)
        }
    }

    private fun puedeNotificar(): Boolean {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
    }

    private fun stopForegroundCompat() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            stopForeground(STOP_FOREGROUND_DETACH)
        } else {
            @Suppress("DEPRECATION")
            stopForeground(false)
        }
    }

    override fun onDestroy() {
        trabajosActivos.values.forEach { it.cancel() }
        trabajosActivos.clear()
        serviceScope.cancel()
        super.onDestroy()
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
