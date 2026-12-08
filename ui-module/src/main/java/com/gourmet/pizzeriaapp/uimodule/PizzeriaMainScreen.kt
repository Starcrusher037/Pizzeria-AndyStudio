package com.gourmet.pizzeriaapp.uimodule

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalPizza
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gourmet.pizzeriaapp.model.Pedido
import com.gourmet.pizzeriaapp.uimodule.components.CartCheckoutSheet
import com.gourmet.pizzeriaapp.uimodule.components.PizzeriaBottomNavBar
import com.gourmet.pizzeriaapp.uimodule.components.PizzeriaTopBar
import com.gourmet.pizzeriaapp.uimodule.screens.*
import com.gourmet.pizzeriaapp.uimodule.theme.*
import com.gourmet.pizzeriaapp.uimodule.viewmodel.ConsultaViewModel
import com.gourmet.pizzeriaapp.uimodule.viewmodel.MainViewModel
import com.gourmet.pizzeriaapp.uimodule.viewmodel.RegistroViewModel
import kotlinx.coroutines.launch

/**
 * Composable principal de la aplicacion.
 * Centraliza la navegacion y coordina los ViewModels especializados segun MVVM.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PizzeriaMainScreen(
    mensajeSyncWifi: String? = null,
    onAbrirPedidosActivity: () -> Unit = {},
    onAbrirClientesActivity: () -> Unit = {},
    onAbrirRepartidoresActivity: () -> Unit = {},
    onAbrirNuevoPedidoActivity: () -> Unit = {},
    onCompartirPedido: (Pedido) -> Unit = {},
    onEstadoPedidoCambiado: (Pedido, String) -> Unit = { _, _ -> }
) {
    val mainViewModel: MainViewModel = viewModel()
    val registroViewModel: RegistroViewModel = viewModel()
    val consultaViewModel: ConsultaViewModel = viewModel()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var pestanaSeleccionada by remember { mutableIntStateOf(0) }
    var categoriaFiltroParaNuevoPedido by remember { mutableStateOf<String?>(null) }
    var mostrarCarritoSheet by remember { mutableStateOf(false) }
    var mostrarPerfilDialog by remember { mutableStateOf(false) }

    val mensajeActual = registroViewModel.mensajeNotificacion
    LaunchedEffect(mensajeActual) {
        mensajeActual?.let { mensaje ->
            scope.launch {
                snackbarHostState.showSnackbar(
                    message = mensaje,
                    duration = SnackbarDuration.Short
                )
            }
            registroViewModel.consumirNotificacion()
        }
    }

    val tituloActual = when (pestanaSeleccionada) {
        0 -> "Inicio"
        1 -> "Nuevo Pedido"
        2 -> "Pedidos"
        3 -> "Promos"
        4 -> "Nuestras Sucursales"
        else -> "Pizzeria Gourmet"
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = CreamBackground,
        topBar = {
            PizzeriaTopBar(
                titulo = tituloActual,
                cantidadCarrito = registroViewModel.productosEnCarrito.size,
                onCarritoClick = { mostrarCarritoSheet = true },
                onPerfilClick = { mostrarPerfilDialog = true },
                onNavigateToClientes = { mostrarPerfilDialog = true },
                onNavigateToProductos = {
                    categoriaFiltroParaNuevoPedido = null
                    pestanaSeleccionada = 1
                },
                onNavigateToPedidos = {
                    pestanaSeleccionada = 2
                }
            )
        },
        bottomBar = {
            PizzeriaBottomNavBar(
                pestanaSeleccionada = pestanaSeleccionada,
                onPestanaSelected = { index ->
                    pestanaSeleccionada = index
                }
            )
        },
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AnimatedContent(
                targetState = pestanaSeleccionada,
                transitionSpec = {
                    val entrando = targetState > initialState
                    val slideIn = slideInHorizontally(
                        initialOffsetX = { if (entrando) it else -it },
                        animationSpec = tween(300)
                    ) + fadeIn(animationSpec = tween(300))
                    val slideOut = slideOutHorizontally(
                        targetOffsetX = { if (entrando) -it else it },
                        animationSpec = tween(300)
                    ) + fadeOut(animationSpec = tween(300))
                    slideIn togetherWith slideOut
                },
                label = "PizzeriaNavAnimation"
            ) { pestana ->
                when (pestana) {
                    0 -> InicioScreen(
                        mainViewModel = mainViewModel,
                        registroViewModel = registroViewModel,
                        onNavigateToNuevoPedido = { categoria ->
                            categoriaFiltroParaNuevoPedido = categoria
                            pestanaSeleccionada = 1
                        },
                        onNavigateToPromos = { pestanaSeleccionada = 3 },
                        mensajeSyncWifi = mensajeSyncWifi,
                        onAbrirPedidosActivity = onAbrirPedidosActivity,
                        onAbrirClientesActivity = onAbrirClientesActivity,
                        onAbrirRepartidoresActivity = onAbrirRepartidoresActivity,
                        onAbrirNuevoPedidoActivity = onAbrirNuevoPedidoActivity
                    )
                    1 -> NuevoPedidoFigmaScreen(
                        consultaViewModel = consultaViewModel,
                        registroViewModel = registroViewModel,
                        filtroInicial = categoriaFiltroParaNuevoPedido,
                        onVerCarritoClick = { mostrarCarritoSheet = true }
                    )
                    2 -> PedidosFigmaScreen(
                        registroViewModel = registroViewModel,
                        onNavigateToNuevoPedido = { pestanaSeleccionada = 1 },
                        onEstadoActualizado = onEstadoPedidoCambiado,
                        onCompartirPedido = onCompartirPedido
                    )
                    3 -> PromosFigmaScreen(
                        consultaViewModel = consultaViewModel,
                        registroViewModel = registroViewModel,
                        onNavigateToNuevoPedido = { pestanaSeleccionada = 1 }
                    )
                    4 -> SucursalesFigmaScreen(
                        onMostrarMensaje = { mensaje -> registroViewModel.notificar(mensaje) },
                        onOrdenarAquiClick = { pestanaSeleccionada = 1 }
                    )
                }
            }
        }
    }

    if (mostrarCarritoSheet) {
        CartCheckoutSheet(
            viewModel = registroViewModel,
            onDismiss = { mostrarCarritoSheet = false },
            onPedidoConfirmado = {
                mostrarCarritoSheet = false
                pestanaSeleccionada = 2
            }
        )
    }

    if (mostrarPerfilDialog) {
        PerfilClienteDialog(
            viewModel = registroViewModel,
            onDismiss = { mostrarPerfilDialog = false }
        )
    }
}

/**
 * Dialogo de perfil del cliente activo en el carrito.
 * Muestra nombre, email, direccion y puntos acumulados.
 */
@Composable
fun PerfilClienteDialog(
    viewModel: RegistroViewModel,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(PizzaRed),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Text("Mi Perfil Gourmet", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SurfaceBeigeLight,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = if (viewModel.nombreCliente.isNotBlank()) viewModel.nombreCliente else "Cliente Gourmet",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = TextPrimary
                        )
                        Text(
                            text = if (viewModel.emailCliente.isNotBlank()) viewModel.emailCliente else "cliente@pizzeriagourmet.com",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                        Text(
                            text = if (viewModel.direccionCliente.isNotBlank()) "Direccion: ${viewModel.direccionCliente}" else "Direccion predeterminada: Providencia, Santiago",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = FreshGreenLight,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalPizza,
                            contentDescription = null,
                            tint = FreshGreen,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text("Puntos Pizzalover: 450 pts", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = FreshGreen)
                            Text("Tienes 1 pizza mediana gratis por canjear!", fontSize = 11.sp, color = FreshGreen)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = PizzaRed),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Aceptar", color = Color.White)
            }
        }
    )
}
