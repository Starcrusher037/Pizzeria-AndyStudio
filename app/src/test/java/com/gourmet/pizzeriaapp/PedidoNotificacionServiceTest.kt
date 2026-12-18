package com.gourmet.pizzeriaapp

import com.gourmet.pizzeriaapp.receiver.WifiSyncBroadcastReceiver
import com.gourmet.pizzeriaapp.service.PedidoNotificacionService
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PedidoNotificacionServiceTest {

    @Test
    fun calcularSiguienteEstado_sigueCicloCompleto() {
        assertEquals("En el horno", PedidoNotificacionService.calcularSiguienteEstado("En preparacion"))
        assertEquals("En el horno", PedidoNotificacionService.calcularSiguienteEstado("En preparación"))
        assertEquals("En camino", PedidoNotificacionService.calcularSiguienteEstado("En el horno"))
        assertEquals("Próximo a entregar", PedidoNotificacionService.calcularSiguienteEstado("En camino"))
        assertEquals("Entregado", PedidoNotificacionService.calcularSiguienteEstado("Próximo a entregar"))
        assertEquals("Entregado", PedidoNotificacionService.calcularSiguienteEstado("Proximo a entregar"))
    }

    @Test
    fun calcularSiguienteEstado_retornaNullEnEstadosFinales() {
        assertNull(PedidoNotificacionService.calcularSiguienteEstado("Entregado"))
        assertNull(PedidoNotificacionService.calcularSiguienteEstado("Listo"))
        assertNull(PedidoNotificacionService.calcularSiguienteEstado("Cancelado"))
    }

    @Test
    fun esEstadoFinal_identificaCorrectamenteEstadosTerminales() {
        assertTrue(PedidoNotificacionService.esEstadoFinal("Entregado"))
        assertTrue(PedidoNotificacionService.esEstadoFinal("Listo"))
        assertTrue(PedidoNotificacionService.esEstadoFinal("Cancelado"))
        assertFalse(PedidoNotificacionService.esEstadoFinal("En preparacion"))
        assertFalse(PedidoNotificacionService.esEstadoFinal("En el horno"))
        assertFalse(PedidoNotificacionService.esEstadoFinal("En camino"))
        assertFalse(PedidoNotificacionService.esEstadoFinal("Próximo a entregar"))
    }

    @Test
    fun wifiSyncState_actualizaYLimpiaEstadoCompartido() {
        WifiSyncBroadcastReceiver.limpiarEstado()
        assertFalse(WifiSyncBroadcastReceiver.wifiConectado.value)
        assertNull(WifiSyncBroadcastReceiver.estadoSyncWifi.value)

        WifiSyncBroadcastReceiver.actualizarEstadoWifi(conectado = true)
        assertTrue(WifiSyncBroadcastReceiver.wifiConectado.value)
        assertEquals(
            "Wi-Fi conectado: pedidos listos para sincronizar.",
            WifiSyncBroadcastReceiver.estadoSyncWifi.value
        )

        WifiSyncBroadcastReceiver.actualizarEstadoWifi(conectado = true, mensaje = "Sync ejecutada")
        assertEquals("Sync ejecutada", WifiSyncBroadcastReceiver.estadoSyncWifi.value)

        WifiSyncBroadcastReceiver.limpiarEstado()
        assertFalse(WifiSyncBroadcastReceiver.wifiConectado.value)
        assertNull(WifiSyncBroadcastReceiver.estadoSyncWifi.value)
    }
}
