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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gourmet.pizzeriaapp.uimodule.screens.ActividadesScreen
import com.gourmet.pizzeriaapp.uimodule.theme.PizzeriaAppTheme
import com.gourmet.pizzeriaapp.uimodule.viewmodel.ActividadesViewModel
import com.gourmet.pizzeriaapp.uimodule.viewmodel.AuthViewModel

/**
 * Actividad dedicada a la bitacora y gestion de actividades del sistema.
 */
class ActividadesActivity : ComponentActivity() {

    companion object {
        private const val EXTRA_FILTRO_BUSQUEDA = "extra_filtro_busqueda"

        fun newIntent(context: Context, filtroBusqueda: String? = null): Intent {
            return Intent(context, ActividadesActivity::class.java).apply {
                if (!filtroBusqueda.isNullOrBlank()) {
                    putExtra(EXTRA_FILTRO_BUSQUEDA, filtroBusqueda)
                }
            }
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val filtroInicial = intent?.getStringExtra(EXTRA_FILTRO_BUSQUEDA)

        setContent {
            PizzeriaAppTheme {
                val actividadesViewModel: ActividadesViewModel = viewModel()
                val authViewModel: AuthViewModel = viewModel()
                val usuario by authViewModel.usuarioActual.collectAsState()

                LaunchedEffect(filtroInicial) {
                    if (!filtroInicial.isNullOrBlank()) {
                        actividadesViewModel.actualizarBusqueda(filtroInicial)
                    }
                }

                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { Text("Bitácora de Actividades") },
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
                        ActividadesScreen(
                            actividadesViewModel = actividadesViewModel,
                            usuarioActualNombre = usuario?.nombre ?: "Personal Autorizado"
                        )
                    }
                }
            }
        }
    }
}
