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
import com.gourmet.pizzeriaapp.uimodule.screens.InventarioScreen
import com.gourmet.pizzeriaapp.uimodule.theme.PizzeriaAppTheme
import com.gourmet.pizzeriaapp.uimodule.viewmodel.ConsultaViewModel
import com.gourmet.pizzeriaapp.uimodule.viewmodel.RegistroViewModel

/**
 * Actividad dedicada al seguimiento de repartidores y control de inventario.
 */
class RepartidoresActivity : ComponentActivity() {

    companion object {
        fun newIntent(context: Context): Intent = Intent(context, RepartidoresActivity::class.java)
    }

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PizzeriaAppTheme {
                val consultaViewModel: ConsultaViewModel = viewModel()
                val registroViewModel: RegistroViewModel = viewModel()

                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { Text("Repartidores e Inventario") },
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
                        InventarioScreen(
                            consultaViewModel = consultaViewModel,
                            registroViewModel = registroViewModel
                        )
                    }
                }
            }
        }
    }
}
