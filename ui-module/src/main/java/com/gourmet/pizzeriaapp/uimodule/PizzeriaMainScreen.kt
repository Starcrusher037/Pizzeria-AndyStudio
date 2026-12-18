package com.gourmet.pizzeriaapp.uimodule

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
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
import com.gourmet.pizzeriaapp.model.CuentaUsuario
import com.gourmet.pizzeriaapp.model.Pedido
import com.gourmet.pizzeriaapp.model.RolUsuario
import com.gourmet.pizzeriaapp.uimodule.components.CartCheckoutSheet
import com.gourmet.pizzeriaapp.uimodule.components.NotificacionesSheet
import com.gourmet.pizzeriaapp.uimodule.components.PizzeriaBottomNavBar
import com.gourmet.pizzeriaapp.uimodule.components.PizzeriaTopBar
import com.gourmet.pizzeriaapp.uimodule.screens.*
import com.gourmet.pizzeriaapp.uimodule.theme.*
import com.gourmet.pizzeriaapp.uimodule.viewmodel.ActividadesViewModel
import com.gourmet.pizzeriaapp.uimodule.viewmodel.AuthViewModel
import com.gourmet.pizzeriaapp.uimodule.viewmodel.ConsultaViewModel
import com.gourmet.pizzeriaapp.uimodule.viewmodel.MainViewModel
import com.gourmet.pizzeriaapp.uimodule.viewmodel.RegistroViewModel
import kotlinx.coroutines.launch

/**
 * Composable principal de la aplicacion.
 * Coordina autenticacion, navegacion y los ViewModels especializados segun MVVM.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PizzeriaMainScreen(
    mensajeSyncWifi: String? = null,
    requiereLogin: Boolean = false,
    onAbrirPedidosActivity: () -> Unit = {},
    onAbrirClientesActivity: () -> Unit = {},
    onAbrirRepartidoresActivity: () -> Unit = {},
    onAbrirNuevoPedidoActivity: () -> Unit = {},
    onAbrirActividadesActivity: () -> Unit = {},
    onCompartirPedido: (Pedido) -> Unit = {},
    onEstadoPedidoCambiado: (Pedido, String) -> Unit = { _, _ -> },
    onPedidoCreado: (Pedido) -> Unit = {},
    onEnviarPromoSistema: (String, String) -> Unit = { _, _ -> }
) {
    val authViewModel: AuthViewModel = viewModel()
    val mainViewModel: MainViewModel = viewModel()
    val registroViewModel: RegistroViewModel = viewModel()
    val consultaViewModel: ConsultaViewModel = viewModel()
    val actividadesViewModel: ActividadesViewModel = viewModel()

    val usuarioActual by authViewModel.usuarioActual.collectAsState()
    val notificaciones by registroViewModel.notificaciones.collectAsState()
    val noLeidas = remember(notificaciones) { notificaciones.count { !it.leida } }

    LaunchedEffect(usuarioActual) {
        usuarioActual?.let { cuenta ->
            if (cuenta.rol == RolUsuario.CLIENTE) {
                registroViewModel.prellenarDesdeCuenta(cuenta)
            }
        }
    }

    val mostrarAuth = requiereLogin && usuarioActual == null

    AnimatedContent(
        targetState = mostrarAuth,
        transitionSpec = {
            fadeIn(animationSpec = tween(400)) togetherWith fadeOut(animationSpec = tween(300))
        },
        label = "AuthGateTransition"
    ) { necesitaLogin ->
        if (necesitaLogin) {
            AuthScreen(
                authViewModel = authViewModel,
                onLoginExitoso = {
                    val cuenta = authViewModel.usuarioActual.value
                    if (cuenta?.rol == RolUsuario.CLIENTE) {
                        registroViewModel.prellenarDesdeCuenta(cuenta)
                    }
                }
            )
        } else {
            val esPersonalOAdmin = usuarioActual?.let {
                it.rol == RolUsuario.PERSONAL || it.rol == RolUsuario.REPARTIDOR
            } ?: true

            PizzeriaAuthenticatedContent(
                usuarioActual = usuarioActual,
                esPersonalOAdmin = esPersonalOAdmin,
                noLeidas = noLeidas,
                mensajeSyncWifi = mensajeSyncWifi,
                mainViewModel = mainViewModel,
                registroViewModel = registroViewModel,
                consultaViewModel = consultaViewModel,
                actividadesViewModel = actividadesViewModel,
                onAbrirPedidosActivity = onAbrirPedidosActivity,
                onAbrirClientesActivity = onAbrirClientesActivity,
                onAbrirRepartidoresActivity = onAbrirRepartidoresActivity,
                onAbrirNuevoPedidoActivity = onAbrirNuevoPedidoActivity,
                onAbrirActividadesActivity = onAbrirActividadesActivity,
                onCompartirPedido = onCompartirPedido,
                onEstadoPedidoCambiado = onEstadoPedidoCambiado,
                onPedidoCreado = onPedidoCreado,
                onEnviarPromoSistema = onEnviarPromoSistema,
                onCerrarSesion = { authViewModel.cerrarSesion() }
            )
        }
    }
}

@Composable
private fun PizzeriaAuthenticatedContent(
    usuarioActual: CuentaUsuario?,
    esPersonalOAdmin: Boolean,
    noLeidas: Int,
    mensajeSyncWifi: String?,
    mainViewModel: MainViewModel,
    registroViewModel: RegistroViewModel,
    consultaViewModel: ConsultaViewModel,
    actividadesViewModel: ActividadesViewModel,
    onAbrirPedidosActivity: () -> Unit,
    onAbrirClientesActivity: () -> Unit,
    onAbrirRepartidoresActivity: () -> Unit,
    onAbrirNuevoPedidoActivity: () -> Unit,
    onAbrirActividadesActivity: () -> Unit,
    onCompartirPedido: (Pedido) -> Unit,
    onEstadoPedidoCambiado: (Pedido, String) -> Unit,
    onPedidoCreado: (Pedido) -> Unit,
    onEnviarPromoSistema: (String, String) -> Unit,
    onCerrarSesion: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var pestanaSeleccionada by remember { mutableIntStateOf(0) }
    var categoriaFiltroParaNuevoPedido by remember { mutableStateOf<String?>(null) }
    var mostrarCarritoSheet by remember { mutableStateOf(false) }
    var mostrarNotificacionesSheet by remember { mutableStateOf(false) }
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
                cantidadNotificaciones = noLeidas,
                onCarritoClick = { mostrarCarritoSheet = true },
                onNotificacionesClick = { mostrarNotificacionesSheet = true },
                onPerfilClick = { mostrarPerfilDialog = true },
                onNavigateToClientes = {
                    if (esPersonalOAdmin) onAbrirClientesActivity() else mostrarPerfilDialog = true
                },
                onNavigateToProductos = {
                    categoriaFiltroParaNuevoPedido = null
                    pestanaSeleccionada = 1
                },
                onNavigateToPedidos = {
                    pestanaSeleccionada = 2
                },
                onNavigateToActividades = {
                    onAbrirActividadesActivity()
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
                        onAbrirNuevoPedidoActivity = onAbrirNuevoPedidoActivity,
                        onAbrirActividadesActivity = onAbrirActividadesActivity,
                        esPersonalOAdmin = esPersonalOAdmin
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
                        onCompartirPedido = onCompartirPedido,
                        onVerActividadesPedido = { pedido ->
                            actividadesViewModel.actualizarBusqueda(pedido.idPedido.toString())
                            onAbrirActividadesActivity()
                        },
                        esPersonalOAdmin = esPersonalOAdmin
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
                registroViewModel.pedidos.value.firstOrNull()?.let { nuevoPedido ->
                    onPedidoCreado(nuevoPedido)
                }
                pestanaSeleccionada = 2
            }
        )
    }

    if (mostrarNotificacionesSheet) {
        NotificacionesSheet(
            viewModel = registroViewModel,
            puedeEnviarPromos = esPersonalOAdmin,
            onDismiss = { mostrarNotificacionesSheet = false },
            onEnviarPromoSistema = onEnviarPromoSistema
        )
    }

    if (mostrarPerfilDialog) {
        PerfilClienteDialog(
            usuarioActual = usuarioActual,
            viewModel = registroViewModel,
            onCerrarSesion = {
                mostrarPerfilDialog = false
                onCerrarSesion()
            },
            onDismiss = { mostrarPerfilDialog = false }
        )
    }
}

/**
 * Dialogo de perfil del usuario autenticado o cliente activo en el carrito.
 */
@Composable
fun PerfilClienteDialog(
    usuarioActual: CuentaUsuario? = null,
    viewModel: RegistroViewModel,
    onCerrarSesion: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val nombreMostrar = usuarioActual?.nombre
        ?: viewModel.nombreCliente.ifBlank { "Cliente Gourmet" }
    val emailMostrar = usuarioActual?.email
        ?: viewModel.emailCliente.ifBlank { "cliente@pizzeriagourmet.com" }
    val dirMostrar = usuarioActual?.direccion
        ?: viewModel.direccionCliente.ifBlank { "Providencia, Santiago" }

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
                Column {
                    Text("Mi Perfil Gourmet", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    usuarioActual?.let {
                        Text(it.rol.etiqueta, fontSize = 11.sp, color = PizzaRed, fontWeight = FontWeight.SemiBold)
                    }
                }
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
                            text = nombreMostrar,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = TextPrimary
                        )
                        Text(
                            text = emailMostrar,
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                        Text(
                            text = "Dirección: $dirMostrar",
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
        },
        dismissButton = if (usuarioActual != null && onCerrarSesion != null) {
            {
                TextButton(onClick = onCerrarSesion) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = PizzaRed, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Cerrar sesión", color = PizzaRed, fontWeight = FontWeight.SemiBold)
                }
            }
        } else null
    )
}
