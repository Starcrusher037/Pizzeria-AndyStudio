package com.gourmet.pizzeriaapp

import android.content.Intent
import android.net.Uri
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.gourmet.pizzeriaapp.model.Cliente
import com.gourmet.pizzeriaapp.model.Pedido
import com.gourmet.pizzeriaapp.model.Producto
import com.gourmet.pizzeriaapp.provider.PedidoContentProvider
import com.gourmet.pizzeriaapp.receiver.WifiSyncBroadcastReceiver
import com.gourmet.pizzeriaapp.repository.RepositoryProvider
import com.gourmet.pizzeriaapp.service.PedidoNotificacionService
import com.gourmet.pizzeriaapp.uimodule.PizzeriaMainScreen
import com.gourmet.pizzeriaapp.uimodule.theme.PizzeriaAppTheme
import com.gourmet.pizzeriaapp.util.CompartirPedidoHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ComponentesAndroidIntegrationTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun contentProvider_retornaPedidosRegistrados() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val cliente = Cliente("Carlos Ruiz", "999111222", "carlos@test.com", "Calle 123")
        val id = RepositoryProvider.pedidoRepository.generarSiguienteId()
        RepositoryProvider.pedidoRepository.guardarPedido(
            Pedido(id, cliente, listOf(Producto("Pizza Margherita", 9990.0)))
        )

        val cursor = context.contentResolver.query(
            PedidoContentProvider.CONTENT_URI,
            null,
            null,
            null,
            null
        )

        assertNotNull(cursor)
        cursor!!.use {
            assertTrue(it.count >= 1)
            assertTrue(it.moveToFirst())
        }
    }

    @Test
    fun broadcastReceiver_procesaAccionSincronizacion() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        var mensajeRecibido: String? = null
        val receiver = WifiSyncBroadcastReceiver { mensajeRecibido = it }

        val intent = Intent(WifiSyncBroadcastReceiver.ACTION_SYNC_PEDIDOS).apply {
            putExtra(WifiSyncBroadcastReceiver.EXTRA_MENSAJE, "Sync OK")
        }
        receiver.onReceive(context, intent)

        assertEquals("Sync OK", mensajeRecibido)
    }

    @Test
    fun intentsExplicitosEImplicitos_seConstruyenCorrectamente() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()

        assertEquals(PedidosActivity::class.java.name, PedidosActivity.newIntent(context).component?.className)
        assertEquals(NuevoPedidoActivity::class.java.name, NuevoPedidoActivity.newIntent(context).component?.className)
        assertEquals(RepartidoresActivity::class.java.name, RepartidoresActivity.newIntent(context).component?.className)
        assertEquals(ClientesActivity::class.java.name, ClientesActivity.newIntent(context).component?.className)

        val pedido = Pedido(500, Cliente("Ana", "911", "ana@test.com", "Av 1"), listOf(Producto("Pizza", 8000.0)))
        val shareIntent = CompartirPedidoHelper.crearIntentCompartir(pedido)
        assertEquals(Intent.ACTION_SEND, shareIntent.action)
        assertEquals("text/plain", shareIntent.type)

        val deepLinkIntent = Intent(Intent.ACTION_VIEW, Uri.parse("pizzeria://confirmacion?pedidoId=500"))
        val resolved = context.packageManager.resolveActivity(deepLinkIntent, 0)
        assertNotNull(resolved)
    }

    @Test
    fun servicioNotificacion_estaRegistradoYSeIniciaParaPedido() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val serviceIntent = Intent(context, PedidoNotificacionService::class.java)
        val resolvedService = context.packageManager.resolveService(serviceIntent, 0)
        assertNotNull(resolvedService)

        PedidoNotificacionService.iniciarParaPedido(
            context = context,
            pedidoId = 500,
            clienteNombre = "Carlos Ruiz",
            estadoPedido = "En camino"
        )
    }

    @Test
    fun uiPrincipal_renderizaAccesosYMaterialTheme3() {
        composeTestRule.setContent {
            PizzeriaAppTheme {
                PizzeriaMainScreen(
                    mensajeSyncWifi = "Wi-Fi conectado: pedidos listos para sincronizar."
                )
            }
        }

        composeTestRule.onNodeWithText("Accesos directos (Activities)").assertIsDisplayed()
        composeTestRule.onNodeWithText("Clientes").assertIsDisplayed()
        composeTestRule.onNodeWithText("Repartidores").assertIsDisplayed()
        composeTestRule.onNodeWithText("Ir al Formulario de Pedido").assertIsDisplayed()
        composeTestRule.onNodeWithText("Wi-Fi conectado: pedidos listos para sincronizar.").assertIsDisplayed()
    }
}
