package com.gourmet.pizzeriaapp.repository

import com.gourmet.pizzeriaapp.model.CuentaUsuario
import com.gourmet.pizzeriaapp.model.RolUsuario
import kotlinx.coroutines.flow.StateFlow

/**
 * Contrato para la autenticacion de personal autorizado, repartidores y clientes,
 * incluyendo restablecimiento de contrasenas.
 */
interface AuthRepository {
    val usuarioActual: StateFlow<CuentaUsuario?>
    val cuentas: StateFlow<List<CuentaUsuario>>

    fun iniciarSesion(email: String, contrasena: String): Result<CuentaUsuario>
    fun cerrarSesion()
    fun registrarCuentaCliente(
        nombre: String,
        email: String,
        contrasena: String,
        telefono: String?,
        direccion: String
    ): Result<CuentaUsuario>
    fun solicitarCodigoRecuperacion(email: String): Result<String>
    fun restablecerContrasena(email: String, codigo: String, nuevaContrasena: String): Result<Unit>
    fun obtenerCuentasPorRol(rol: RolUsuario): List<CuentaUsuario>
}
