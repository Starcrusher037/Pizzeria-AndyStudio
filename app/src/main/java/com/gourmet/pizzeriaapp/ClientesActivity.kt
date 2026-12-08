package com.gourmet.pizzeriaapp

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gourmet.pizzeriaapp.model.Cliente
import com.gourmet.pizzeriaapp.repository.RepositoryProvider
import com.gourmet.pizzeriaapp.uimodule.theme.PizzeriaAppTheme
import com.gourmet.pizzeriaapp.uimodule.viewmodel.RegistroViewModel
import com.gourmet.pizzeriaapp.util.ValidadorEntrada

/**
 * Actividad dedicada al registro y consulta de clientes con validacion en tiempo real.
 */
class ClientesActivity : ComponentActivity() {

    companion object {
        fun newIntent(context: Context): Intent = Intent(context, ClientesActivity::class.java)
    }

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PizzeriaAppTheme {
                val registroViewModel: RegistroViewModel = viewModel()
                val clientes by RepositoryProvider.clienteRepository.clientes.collectAsState()
                var mensajeEstado by remember { mutableStateOf<String?>(null) }

                val nombreError = remember(registroViewModel.nombreCliente) {
                    if (registroViewModel.nombreCliente.isBlank()) null
                    else ValidadorEntrada.validarNombre(registroViewModel.nombreCliente).exceptionOrNull()?.message
                }
                val direccionError = remember(registroViewModel.direccionCliente) {
                    if (registroViewModel.direccionCliente.isBlank()) null
                    else ValidadorEntrada.validarDireccion(registroViewModel.direccionCliente).exceptionOrNull()?.message
                }
                val telefonoError = remember(registroViewModel.telefonoCliente) {
                    if (registroViewModel.telefonoCliente.isBlank()) null
                    else ValidadorEntrada.validarTelefono(registroViewModel.telefonoCliente).exceptionOrNull()?.message
                }
                val emailError = remember(registroViewModel.emailCliente) {
                    if (registroViewModel.emailCliente.isBlank()) null
                    else ValidadorEntrada.validarEmail(registroViewModel.emailCliente).exceptionOrNull()?.message
                }

                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { Text("Clientes") },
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
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Text(
                                text = "Registrar Cliente",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        item {
                            OutlinedTextField(
                                value = registroViewModel.nombreCliente,
                                onValueChange = { registroViewModel.nombreCliente = it },
                                label = { Text("Nombre completo *") },
                                isError = nombreError != null,
                                supportingText = nombreError?.let { msg -> { Text(msg) } },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                        }

                        item {
                            OutlinedTextField(
                                value = registroViewModel.direccionCliente,
                                onValueChange = { registroViewModel.direccionCliente = it },
                                label = { Text("Dirección *") },
                                isError = direccionError != null,
                                supportingText = direccionError?.let { msg -> { Text(msg) } },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                        }

                        item {
                            OutlinedTextField(
                                value = registroViewModel.telefonoCliente,
                                onValueChange = { registroViewModel.telefonoCliente = it },
                                label = { Text("Teléfono") },
                                isError = telefonoError != null,
                                supportingText = telefonoError?.let { msg -> { Text(msg) } },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                        }

                        item {
                            OutlinedTextField(
                                value = registroViewModel.emailCliente,
                                onValueChange = { registroViewModel.emailCliente = it },
                                label = { Text("Correo electrónico") },
                                isError = emailError != null,
                                supportingText = emailError?.let { msg -> { Text(msg) } },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                        }

                        item {
                            Button(
                                onClick = {
                                    val vNom = ValidadorEntrada.validarNombre(registroViewModel.nombreCliente)
                                    val vDir = ValidadorEntrada.validarDireccion(registroViewModel.direccionCliente)
                                    val vTel = ValidadorEntrada.validarTelefono(registroViewModel.telefonoCliente)
                                    val vMail = ValidadorEntrada.validarEmail(registroViewModel.emailCliente)

                                    when {
                                        vNom.isFailure -> mensajeEstado = vNom.exceptionOrNull()?.message
                                        vDir.isFailure -> mensajeEstado = vDir.exceptionOrNull()?.message
                                        vTel.isFailure -> mensajeEstado = vTel.exceptionOrNull()?.message
                                        vMail.isFailure -> mensajeEstado = vMail.exceptionOrNull()?.message
                                        else -> {
                                            val nuevo = Cliente(
                                                nombre = vNom.getOrThrow(),
                                                telefono = vTel.getOrNull(),
                                                email = vMail.getOrNull(),
                                                direccion = vDir.getOrThrow()
                                            )
                                            val agregado = RepositoryProvider.clienteRepository.registrarCliente(nuevo)
                                            mensajeEstado = if (agregado) {
                                                "Cliente '${nuevo.nombre}' registrado con éxito."
                                            } else {
                                                "El cliente '${nuevo.nombre}' ya estaba registrado."
                                            }
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Guardar Cliente")
                            }
                        }

                        if (mensajeEstado != null) {
                            item {
                                Text(
                                    text = mensajeEstado!!,
                                    color = MaterialTheme.colorScheme.primary,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }

                        item {
                            Text(
                                text = "Clientes Registrados (${clientes.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        items(clientes.toList()) { cliente ->
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = cliente.nombre,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Dirección: ${cliente.direccion}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    Text(
                                        text = "Email: ${cliente.email ?: "No registrado"} | Tel: ${cliente.telefono ?: "No registrado"}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
