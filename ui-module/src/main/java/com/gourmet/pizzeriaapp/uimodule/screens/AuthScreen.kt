package com.gourmet.pizzeriaapp.uimodule.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LocalPizza
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gourmet.pizzeriaapp.uimodule.theme.*
import com.gourmet.pizzeriaapp.uimodule.viewmodel.AuthViewModel

/**
 * Pantalla de autenticacion segura con inicio de sesion, manejo de intentos fallidos,
 * restablecimiento de contrasena y registro de clientes.
 */
@Composable
fun AuthScreen(
    authViewModel: AuthViewModel,
    onLoginExitoso: () -> Unit = {}
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(550)),
        exit = fadeOut(animationSpec = tween(350))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(CreamBackground)
                .systemBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(PizzaRed),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.LocalPizza,
                        contentDescription = "Pizzería Gourmet",
                        tint = Color.White,
                        modifier = Modifier.size(38.dp)
                    )
                }

                Text(
                    text = "Pizzería Gourmet",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary
                )
                Text(
                    text = "Gestión de Pedidos, Clientes, Reparto y Experiencia",
                    fontSize = 13.sp,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )

                AnimatedContent(
                    targetState = authViewModel.modoActual,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(320)) togetherWith fadeOut(animationSpec = tween(240))
                    },
                    label = "AuthModeAnimation"
                ) { modo ->
                    when (modo) {
                        "RECUPERAR" -> RecuperarContrasenaCard(authViewModel = authViewModel)
                        "REGISTRO" -> RegistroClienteCuentaCard(
                            authViewModel = authViewModel,
                            onRegistroExitoso = onLoginExitoso
                        )
                        else -> LoginCard(
                            authViewModel = authViewModel,
                            onLoginExitoso = onLoginExitoso
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LoginCard(
    authViewModel: AuthViewModel,
    onLoginExitoso: () -> Unit
) {
    var mostrarPassword by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Iniciar Sesión",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Text(
                text = "Ingresa con tus credenciales autorizadas o accede como cliente.",
                fontSize = 12.sp,
                color = TextSecondary
            )

            AnimatedVisibility(
                visible = authViewModel.mensajeInformativo != null,
                enter = fadeIn(tween(300)),
                exit = fadeOut(tween(250))
            ) {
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
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = FreshGreen, modifier = Modifier.size(18.dp))
                        Text(
                            text = authViewModel.mensajeInformativo ?: "",
                            fontSize = 12.sp,
                            color = FreshGreen,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            OutlinedTextField(
                value = authViewModel.emailLogin,
                onValueChange = {
                    authViewModel.emailLogin = it
                    authViewModel.errorLogin = null
                },
                label = { Text("Correo electrónico") },
                placeholder = { Text("admin@pizzeria.com") },
                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = PizzaRed) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = authViewModel.contrasenaLogin,
                onValueChange = {
                    authViewModel.contrasenaLogin = it
                    authViewModel.errorLogin = null
                },
                label = { Text("Contraseña") },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = PizzaRed) },
                trailingIcon = {
                    IconButton(onClick = { mostrarPassword = !mostrarPassword }) {
                        Icon(
                            imageVector = if (mostrarPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = "Mostrar contraseña"
                        )
                    }
                },
                visualTransformation = if (mostrarPassword) VisualTransformation.None else PasswordVisualTransformation(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            AnimatedVisibility(
                visible = authViewModel.errorLogin != null,
                enter = fadeIn(tween(300)),
                exit = fadeOut(tween(250))
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = authViewModel.errorLogin ?: "",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }

            Button(
                onClick = {
                    if (authViewModel.iniciarSesion()) {
                        onLoginExitoso()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = PizzaRed),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("Ingresar al Sistema", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "¿Olvidaste tu contraseña?",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PizzaRed,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable {
                            authViewModel.emailRecuperacion = authViewModel.emailLogin
                            authViewModel.errorRecuperacion = null
                            authViewModel.modoActual = "RECUPERAR"
                        }
                        .padding(4.dp)
                )
                Text(
                    text = "Crear cuenta cliente",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ForestGreen,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable {
                            authViewModel.errorRegistro = null
                            authViewModel.modoActual = "REGISTRO"
                        }
                        .padding(4.dp)
                )
            }

            HorizontalDivider(color = SurfaceBeige)

            Text(
                text = "Accesos rápidos de prueba (Toca para rellenar):",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextMuted
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AssistChip(
                    onClick = { authViewModel.autocompletarDemo("admin@pizzeria.com", "Pizza2026!") },
                    label = { Text("Personal", fontSize = 11.sp) },
                    modifier = Modifier.weight(1f)
                )
                AssistChip(
                    onClick = { authViewModel.autocompletarDemo("carlos@pizzeria.com", "Reparto2026!") },
                    label = { Text("Repartidor", fontSize = 11.sp) },
                    modifier = Modifier.weight(1f)
                )
                AssistChip(
                    onClick = { authViewModel.autocompletarDemo("cliente@pizzeria.com", "Cliente2026!") },
                    label = { Text("Cliente", fontSize = 11.sp) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun RecuperarContrasenaCard(authViewModel: AuthViewModel) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Restablecer Contraseña",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Text(
                text = "Ingresa tu correo para generar un código de verificación y definir una nueva clave.",
                fontSize = 12.sp,
                color = TextSecondary
            )

            OutlinedTextField(
                value = authViewModel.emailRecuperacion,
                onValueChange = {
                    authViewModel.emailRecuperacion = it
                    authViewModel.errorRecuperacion = null
                },
                label = { Text("Correo electrónico registrado") },
                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = PizzaRed) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = { authViewModel.solicitarCodigoRecuperacion() },
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Enviar código de verificación", color = Color.White, fontWeight = FontWeight.Bold)
            }

            AnimatedVisibility(
                visible = authViewModel.codigoGeneradoDemo != null,
                enter = fadeIn(tween(350)),
                exit = fadeOut(tween(250))
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = FreshGreenLight,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "Código enviado al correo (Simulación)",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = FreshGreen
                            )
                            Text(
                                text = "Código temporal: ${authViewModel.codigoGeneradoDemo}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = TextPrimary
                            )
                        }
                    }

                    OutlinedTextField(
                        value = authViewModel.codigoIngresado,
                        onValueChange = {
                            authViewModel.codigoIngresado = it
                            authViewModel.errorRecuperacion = null
                        },
                        label = { Text("Código de verificación (6 dígitos)") },
                        leadingIcon = { Icon(Icons.Default.Key, contentDescription = null, tint = PizzaRed) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = authViewModel.nuevaContrasena,
                        onValueChange = {
                            authViewModel.nuevaContrasena = it
                            authViewModel.errorRecuperacion = null
                        },
                        label = { Text("Nueva contraseña (mín. 6 caracteres, letras y número)") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = PizzaRed) },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = { authViewModel.confirmarRestablecimientoContrasena() },
                        colors = ButtonDefaults.buttonColors(containerColor = PizzaRed),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Confirmar nueva contraseña", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }

            AnimatedVisibility(
                visible = authViewModel.errorRecuperacion != null,
                enter = fadeIn(tween(300)),
                exit = fadeOut(tween(250))
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = authViewModel.errorRecuperacion ?: "",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            TextButton(
                onClick = { authViewModel.modoActual = "LOGIN" },
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text("Volver al inicio de sesión", color = TextSecondary)
            }
        }
    }
}

@Composable
private fun RegistroClienteCuentaCard(
    authViewModel: AuthViewModel,
    onRegistroExitoso: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Crear Cuenta de Cliente",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            OutlinedTextField(
                value = authViewModel.nombreRegistro,
                onValueChange = { authViewModel.nombreRegistro = it; authViewModel.errorRegistro = null },
                label = { Text("Nombre completo *") },
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = PizzaRed) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = authViewModel.emailRegistro,
                onValueChange = { authViewModel.emailRegistro = it; authViewModel.errorRegistro = null },
                label = { Text("Correo electrónico *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = authViewModel.contrasenaRegistro,
                onValueChange = { authViewModel.contrasenaRegistro = it; authViewModel.errorRegistro = null },
                label = { Text("Contraseña *") },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = authViewModel.telefonoRegistro,
                onValueChange = { authViewModel.telefonoRegistro = it; authViewModel.errorRegistro = null },
                label = { Text("Teléfono") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = authViewModel.direccionRegistro,
                onValueChange = { authViewModel.direccionRegistro = it; authViewModel.errorRegistro = null },
                label = { Text("Dirección de entrega *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            AnimatedVisibility(visible = authViewModel.errorRegistro != null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = authViewModel.errorRegistro ?: "",
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            Button(
                onClick = {
                    if (authViewModel.registrarCliente()) {
                        onRegistroExitoso()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = PizzaRed),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("Registrarme y entrar", color = Color.White, fontWeight = FontWeight.Bold)
            }

            TextButton(
                onClick = { authViewModel.modoActual = "LOGIN" },
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text("Ya tengo cuenta · Volver", color = TextSecondary)
            }
        }
    }
}
