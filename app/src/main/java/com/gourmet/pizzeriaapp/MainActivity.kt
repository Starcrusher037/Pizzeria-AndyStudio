package com.gourmet.pizzeriaapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.gourmet.pizzeriaapp.uimodule.PizzeriaMainScreen
import com.gourmet.pizzeriaapp.uimodule.theme.PizzeriaAppTheme

/**
 * Punto de entrada de la aplicacion.
 * Delega toda la logica de UI y navegacion al modulo ui-module,
 * manteniendo el modulo app liviano y sin dependencias de pantallas concretas.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PizzeriaAppTheme {
                PizzeriaMainScreen()
            }
        }
    }
}
