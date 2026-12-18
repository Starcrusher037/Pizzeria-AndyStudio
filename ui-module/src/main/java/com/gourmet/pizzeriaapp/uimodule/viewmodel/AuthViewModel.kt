package com.gourmet.pizzeriaapp.uimodule.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.gourmet.pizzeriaapp.model.CuentaUsuario
import com.gourmet.pizzeriaapp.model.EstadoActividad
import com.gourmet.pizzeriaapp.model.TipoActividad
import com.gourmet.pizzeriaapp.model.TipoNotificacion
import com.gourmet.pizzeriaapp.repository.ActividadRepository
import com.gourmet.pizzeriaapp.repository.AuthRepository
import com.gourmet.pizzeriaapp.repository.NotificacionRepository
import com.gourmet.pizzeriaapp.repository.RepositoryProvider
import kotlinx.coroutines.flow.StateFlow

/**
 * ViewModel encargado de la autenticacion segura, manejo de intentos fallidos,
 * registro de clientes y restablecimiento de contrasenas.
 */
class AuthViewModel(
    private val authRepository: AuthRepository,
    private val actividadRepository: ActividadRepository,
    private val notificacionRepository: NotificacionRepository
) : ViewModel() {

    constructor() : this(
        authRepository = RepositoryProvider.authRepository,
        actividadRepository = RepositoryProvider.actividadRepository,
        notificacionRepository = RepositoryProvider.notificacionRepository
    )

    val usuarioActual: StateFlow<CuentaUsuario?> = authRepository.usuarioActual

    // Campos de inicio de sesion
    var emailLogin by mutableStateOf("")
    var contrasenaLogin by mutableStateOf("")
    var errorLogin by mutableStateOf<String?>(null)
    var mensajeInformativo by mutableStateOf<String?>(null)

    // Modos de pantalla: LOGIN, RECUPERAR, REGISTRO
    var modoActual by mutableStateOf("LOGIN")

    // Campos de recuperacion de contrasena
    var emailRecuperacion by mutableStateOf("")
    var codigoGeneradoDemo by mutableStateOf<String?>(null)
    var codigoIngresado by mutableStateOf("")
    var nuevaContrasena by mutableStateOf("")
    var errorRecuperacion by mutableStateOf<String?>(null)

    // Campos de registro de cliente
    var nombreRegistro by mutableStateOf("")
    var emailRegistro by mutableStateOf("")
    var contrasenaRegistro by mutableStateOf("")
    var telefonoRegistro by mutableStateOf("")
    var direccionRegistro by mutableStateOf("")
    var errorRegistro by mutableStateOf<String?>(null)

    fun autocompletarDemo(email: String, contrasena: String) {
        emailLogin = email
        contrasenaLogin = contrasena
        errorLogin = null
    }

    fun iniciarSesion(): Boolean {
        return try {
            errorLogin = null
            mensajeInformativo = null
            val resultado = authRepository.iniciarSesion(emailLogin, contrasenaLogin)
            if (resultado.isSuccess) {
                val usuario = resultado.getOrThrow()
                actividadRepository.registrarActividad(
                    tipo = TipoActividad.AUTENTICACION,
                    titulo = "Inicio de sesión exitoso",
                    descripcion = "${usuario.nombre} (${usuario.rol.etiqueta}) ingresó al sistema.",
                    entidadTipo = "Usuario",
                    entidadId = usuario.email,
                    usuarioResponsable = usuario.nombre,
                    estado = EstadoActividad.COMPLETADA
                )
                contrasenaLogin = ""
                true
            } else {
                val msg = resultado.exceptionOrNull()?.message ?: "Credenciales inválidas."
                errorLogin = msg
                actividadRepository.registrarActividad(
                    tipo = TipoActividad.AUTENTICACION,
                    titulo = "Intento fallido de inicio de sesión",
                    descripcion = "Intento fallido para '${emailLogin.trim()}': $msg",
                    entidadTipo = "Usuario",
                    entidadId = emailLogin.trim().ifBlank { "Desconocido" },
                    usuarioResponsable = "Sistema de Seguridad",
                    estado = EstadoActividad.EN_SEGUIMIENTO
                )
                false
            }
        } catch (e: Exception) {
            errorLogin = "Error inesperado al iniciar sesión: ${e.message}"
            false
        }
    }

    fun cerrarSesion() {
        val usuario = usuarioActual.value
        if (usuario != null) {
            actividadRepository.registrarActividad(
                tipo = TipoActividad.AUTENTICACION,
                titulo = "Cierre de sesión",
                descripcion = "${usuario.nombre} cerró sesión de forma segura.",
                entidadTipo = "Usuario",
                entidadId = usuario.email,
                usuarioResponsable = usuario.nombre,
                estado = EstadoActividad.COMPLETADA
            )
        }
        authRepository.cerrarSesion()
        modoActual = "LOGIN"
        errorLogin = null
    }

    fun solicitarCodigoRecuperacion(): Boolean {
        errorRecuperacion = null
        val resultado = authRepository.solicitarCodigoRecuperacion(emailRecuperacion)
        return if (resultado.isSuccess) {
            val codigo = resultado.getOrThrow()
            codigoGeneradoDemo = codigo
            notificacionRepository.emitirNotificacion(
                titulo = "Código de recuperación enviado",
                mensaje = "Tu código temporal para restablecer la contraseña es: $codigo",
                tipo = TipoNotificacion.SISTEMA,
                destinatarioEmail = emailRecuperacion.trim()
            )
            actividadRepository.registrarActividad(
                tipo = TipoActividad.AUTENTICACION,
                titulo = "Solicitud de recuperación de contraseña",
                descripcion = "Se generó código de verificación para ${emailRecuperacion.trim()}.",
                entidadTipo = "Usuario",
                entidadId = emailRecuperacion.trim(),
                usuarioResponsable = "Sistema de Seguridad",
                estado = EstadoActividad.EN_SEGUIMIENTO
            )
            true
        } else {
            errorRecuperacion = resultado.exceptionOrNull()?.message
            false
        }
    }

    fun confirmarRestablecimientoContrasena(): Boolean {
        errorRecuperacion = null
        val resultado = authRepository.restablecerContrasena(
            email = emailRecuperacion,
            codigo = codigoIngresado,
            nuevaContrasena = nuevaContrasena
        )
        return if (resultado.isSuccess) {
            val emailLimpio = emailRecuperacion.trim()
            actividadRepository.registrarActividad(
                tipo = TipoActividad.AUTENTICACION,
                titulo = "Contraseña restablecida",
                descripcion = "Se actualizó correctamente la contraseña para $emailLimpio.",
                entidadTipo = "Usuario",
                entidadId = emailLimpio,
                usuarioResponsable = emailLimpio,
                estado = EstadoActividad.COMPLETADA
            )
            emailLogin = emailLimpio
            contrasenaLogin = ""
            codigoGeneradoDemo = null
            codigoIngresado = ""
            nuevaContrasena = ""
            emailRecuperacion = ""
            modoActual = "LOGIN"
            mensajeInformativo = "Contraseña actualizada correctamente. Ya puedes iniciar sesión."
            true
        } else {
            errorRecuperacion = resultado.exceptionOrNull()?.message
            false
        }
    }

    fun registrarCliente(): Boolean {
        errorRegistro = null
        val resultado = authRepository.registrarCuentaCliente(
            nombre = nombreRegistro,
            email = emailRegistro,
            contrasena = contrasenaRegistro,
            telefono = telefonoRegistro,
            direccion = direccionRegistro
        )
        return if (resultado.isSuccess) {
            val nuevaCuenta = resultado.getOrThrow()
            actividadRepository.registrarActividad(
                tipo = TipoActividad.CLIENTE,
                titulo = "Nueva cuenta de cliente",
                descripcion = "Se registró el cliente ${nuevaCuenta.nombre} (${nuevaCuenta.email}).",
                entidadTipo = "Cliente",
                entidadId = nuevaCuenta.nombre,
                usuarioResponsable = nuevaCuenta.nombre,
                estado = EstadoActividad.COMPLETADA
            )
            nombreRegistro = ""
            emailRegistro = ""
            contrasenaRegistro = ""
            telefonoRegistro = ""
            direccionRegistro = ""
            modoActual = "LOGIN"
            true
        } else {
            errorRegistro = resultado.exceptionOrNull()?.message
            false
        }
    }
}
