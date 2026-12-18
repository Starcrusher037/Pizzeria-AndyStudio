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
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gourmet.pizzeriaapp.uimodule.screens.ClientesScreen
import com.gourmet.pizzeriaapp.uimodule.theme.PizzeriaAppTheme
import com.gourmet.pizzeriaapp.uimodule.viewmodel.ActividadesViewModel
import com.gourmet.pizzeriaapp.uimodule.viewmodel.ClientesViewModel

/**
 * Actividad dedicada a la gestion integral (CRUD, busqueda y ordenamiento) de clientes.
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
                val clientesViewModel: ClientesViewModel = viewModel()
                val actividadesViewModel: ActividadesViewModel = viewModel()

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
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding)
                    ) {
                        ClientesScreen(
                            clientesViewModel = clientesViewModel,
                            actividadesViewModel = actividadesViewModel,
                            onAbrirHistorialCliente = { nombreCliente ->
                                startActivity(ActividadesActivity.newIntent(this@ClientesActivity, nombreCliente))
                            }
                        )
                    }
                }
            }
        }
    }
}
