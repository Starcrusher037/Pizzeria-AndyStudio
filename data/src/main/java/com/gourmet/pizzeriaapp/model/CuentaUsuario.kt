package com.gourmet.pizzeriaapp.model

/**
 * Roles disponibles para los usuarios de la plataforma.
 */
enum class RolUsuario(val etiqueta: String) {
    PERSONAL("Personal Autorizado"),
    REPARTIDOR("Repartidor"),
    CLIENTE("Cliente")
}

/**
 * Representa una cuenta autenticada en el sistema de la pizzeria.
 */
data class CuentaUsuario(
    val idUsuario: Int,
    val nombre: String,
    val email: String,
    val contrasena: String,
    val rol: RolUsuario,
    val telefono: String? = null,
    val direccion: String = "Providencia, Santiago",
    val intentosFallidos: Int = 0
)
