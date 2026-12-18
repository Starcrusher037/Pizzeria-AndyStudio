package com.gourmet.pizzeriaapp

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gourmet.pizzeriaapp.uimodule.components.CartCheckoutSheet
import com.gourmet.pizzeriaapp.uimodule.screens.NuevoPedidoFigmaScreen
import com.gourmet.pizzeriaapp.uimodule.theme.PizzeriaAppTheme
import com.gourmet.pizzeriaapp.uimodule.viewmodel.ConsultaViewModel
import com.gourmet.pizzeriaapp.uimodule.viewmodel.RegistroViewModel

/**
 * Actividad dedicada al catalogo y formulario de registro de un nuevo pedido.
 */
class NuevoPedidoActivity : ComponentActivity() {

    companion object {
        fun newIntent(context: Context): Intent = Intent(context, NuevoPedidoActivity::class.java)
    }

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PizzeriaAppTheme {
                val consultaViewModel: ConsultaViewModel = viewModel()
                val registroViewModel: RegistroViewModel = viewModel()
                var mostrarCarrito by remember { mutableStateOf(false) }

                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { Text("Nuevo Pedido") },
                            navigationIcon = {
                                IconButton(onClick = { finish() }) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Volver"
                                    )
                                }
                            }
                        )
                    }
                ) { padding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding)
                    ) {
                        NuevoPedidoFigmaScreen(
                            consultaViewModel = consultaViewModel,
                            registroViewModel = registroViewModel,
                            filtroInicial = null,
                            onVerCarritoClick = { mostrarCarrito = true }
                        )
                    }
                }

                if (mostrarCarrito) {
                    CartCheckoutSheet(
                        viewModel = registroViewModel,
                        onDismiss = { mostrarCarrito = false },
                        onPedidoConfirmado = {
                            mostrarCarrito = false
                            registroViewModel.pedidos.value.firstOrNull()?.let { nuevoPedido ->
                                com.gourmet.pizzeriaapp.service.PedidoNotificacionService.iniciarParaPedido(
                                    context = this@NuevoPedidoActivity,
                                    pedidoId = nuevoPedido.idPedido,
                                    clienteNombre = nuevoPedido.cliente.nombre,
                                    estadoPedido = nuevoPedido.estadoPedido
                                )
                            }
                            startActivity(PedidosActivity.newIntent(this@NuevoPedidoActivity))
                            finish()
                        }
                    )
                }
            }
        }
    }
}
