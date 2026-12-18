package com.gourmet.pizzeriaapp.repository

import com.gourmet.pizzeriaapp.model.CuentaUsuario
import com.gourmet.pizzeriaapp.model.RolUsuario
import com.gourmet.pizzeriaapp.util.ValidadorEntrada
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Implementacion en memoria de [AuthRepository] con credenciales pre-cargadas
 * para personal autorizado, repartidores y clientes, ademas de recuperacion de contrasena.
 */
class InMemoryAuthRepository : AuthRepository {

    companion object {
        const val MAX_INTENTOS_FALLIDOS = 5
    }

    private var siguienteId = 4
    private val codigosRecuperacion = mutableMapOf<String, String>()

    private val _cuentas = MutableStateFlow(
        listOf(
            CuentaUsuario(
                idUsuario = 1,
                nombre = "Administrador Pizzería",
                email = "admin@pizzeria.com",
                contrasena = "Pizza2026!",
                rol = RolUsuario.PERSONAL,
                telefono = "+56 (999) 100-2000",
                direccion = "Av. Providencia 1234, Providencia"
            ),
            CuentaUsuario(
                idUsuario = 2,
                nombre = "Carlos Gómez",
                email = "carlos@pizzeria.com",
                contrasena = "Reparto2026!",
                rol = RolUsuario.REPARTIDOR,
                telefono = "+56 (999) 111-2222",
                direccion = "Sucursal Providencia"
            ),
            CuentaUsuario(
                idUsuario = 3,
                nombre = "Valentina Carrasco",
                email = "cliente@pizzeria.com",
                contrasena = "Cliente2026!",
                rol = RolUsuario.CLIENTE,
                telefono = "+56 (987) 654-3210",
                direccion = "Av. Las Heras 1234, Providencia"
            )
        )
    )
    override val cuentas: StateFlow<List<CuentaUsuario>> = _cuentas.asStateFlow()

    private val _usuarioActual = MutableStateFlow<CuentaUsuario?>(null)
    override val usuarioActual: StateFlow<CuentaUsuario?> = _usuarioActual.asStateFlow()

    override fun iniciarSesion(email: String, contrasena: String): Result<CuentaUsuario> {
        val valEmail = ValidadorEntrada.validarEmailObligatorio(email)
        if (valEmail.isFailure) {
            return Result.failure(valEmail.exceptionOrNull()!!)
        }
        if (contrasena.isBlank()) {
            return Result.failure(IllegalArgumentException("Debes ingresar tu contraseña."))
        }

        val emailNormalizado = valEmail.getOrThrow().lowercase()
        val cuenta = _cuentas.value.find { it.email.equals(emailNormalizado, ignoreCase = true) }
            ?: return Result.failure(IllegalArgumentException("No existe una cuenta registrada con el correo '$emailNormalizado'."))

        if (cuenta.intentosFallidos >= MAX_INTENTOS_FALLIDOS) {
            return Result.failure(
                IllegalStateException("Cuenta bloqueada temporalmente por superar $MAX_INTENTOS_FALLIDOS intentos fallidos. Usa 'Recuperar contraseña' para desbloquearla.")
            )
        }

        return if (cuenta.contrasena == contrasena) {
            val cuentaLimpia = cuenta.copy(intentosFallidos = 0)
            actualizarCuentaEnLista(cuentaLimpia)
            _usuarioActual.value = cuentaLimpia
            Result.success(cuentaLimpia)
        } else {
            val nuevosIntentos = cuenta.intentosFallidos + 1
            val cuentaActualizada = cuenta.copy(intentosFallidos = nuevosIntentos)
            actualizarCuentaEnLista(cuentaActualizada)
            val restantes = (MAX_INTENTOS_FALLIDOS - nuevosIntentos).coerceAtLeast(0)
            val detalle = if (restantes == 0) {
                "Cuenta bloqueada tras $MAX_INTENTOS_FALLIDOS intentos. Restablece tu contraseña para continuar."
            } else {
                "Contraseña incorrecta. Te quedan $restantes intento(s) antes del bloqueo."
            }
            Result.failure(IllegalArgumentException(detalle))
        }
    }

    override fun cerrarSesion() {
        _usuarioActual.value = null
    }

    override fun registrarCuentaCliente(
        nombre: String,
        email: String,
        contrasena: String,
        telefono: String?,
        direccion: String
    ): Result<CuentaUsuario> {
        val vNombre = ValidadorEntrada.validarNombre(nombre)
        if (vNombre.isFailure) return Result.failure(vNombre.exceptionOrNull()!!)

        val vEmail = ValidadorEntrada.validarEmailObligatorio(email)
        if (vEmail.isFailure) return Result.failure(vEmail.exceptionOrNull()!!)

        val vPass = ValidadorEntrada.validarContrasena(contrasena)
        if (vPass.isFailure) return Result.failure(vPass.exceptionOrNull()!!)

        val vDir = ValidadorEntrada.validarDireccion(direccion)
        if (vDir.isFailure) return Result.failure(vDir.exceptionOrNull()!!)

        val vTel = ValidadorEntrada.validarTelefono(telefono)
        if (vTel.isFailure) return Result.failure(vTel.exceptionOrNull()!!)

        val emailLimpio = vEmail.getOrThrow()
        if (_cuentas.value.any { it.email.equals(emailLimpio, ignoreCase = true) }) {
            return Result.failure(IllegalStateException("Ya existe una cuenta registrada con el correo '$emailLimpio'."))
        }

        val nuevaCuenta = CuentaUsuario(
            idUsuario = siguienteId++,
            nombre = vNombre.getOrThrow(),
            email = emailLimpio,
            contrasena = vPass.getOrThrow(),
            rol = RolUsuario.CLIENTE,
            telefono = vTel.getOrNull(),
            direccion = vDir.getOrThrow()
        )
        _cuentas.update { it + nuevaCuenta }
        _usuarioActual.value = nuevaCuenta
        return Result.success(nuevaCuenta)
    }

    override fun solicitarCodigoRecuperacion(email: String): Result<String> {
        val vEmail = ValidadorEntrada.validarEmailObligatorio(email)
        if (vEmail.isFailure) return Result.failure(vEmail.exceptionOrNull()!!)

        val emailLimpio = vEmail.getOrThrow().lowercase()
        val existe = _cuentas.value.any { it.email.equals(emailLimpio, ignoreCase = true) }
        if (!existe) {
            return Result.failure(IllegalArgumentException("No encontramos una cuenta asociada al correo '$emailLimpio'."))
        }

        val codigo = (100000..999999).random().toString()
        codigosRecuperacion[emailLimpio] = codigo
        return Result.success(codigo)
    }

    override fun restablecerContrasena(email: String, codigo: String, nuevaContrasena: String): Result<Unit> {
        val vEmail = ValidadorEntrada.validarEmailObligatorio(email)
        if (vEmail.isFailure) return Result.failure(vEmail.exceptionOrNull()!!)

        val emailLimpio = vEmail.getOrThrow().lowercase()
        val codigoEsperado = codigosRecuperacion[emailLimpio]
            ?: return Result.failure(IllegalStateException("Primero debes solicitar un código de verificación para '$emailLimpio'."))

        if (codigo.trim() != codigoEsperado) {
            return Result.failure(IllegalArgumentException("El código de verificación ingresado no es válido."))
        }

        val vPass = ValidadorEntrada.validarContrasena(nuevaContrasena)
        if (vPass.isFailure) return Result.failure(vPass.exceptionOrNull()!!)

        val cuenta = _cuentas.value.find { it.email.equals(emailLimpio, ignoreCase = true) }
            ?: return Result.failure(IllegalArgumentException("Cuenta no encontrada."))

        val cuentaActualizada = cuenta.copy(
            contrasena = vPass.getOrThrow(),
            intentosFallidos = 0
        )
        actualizarCuentaEnLista(cuentaActualizada)
        codigosRecuperacion.remove(emailLimpio)
        return Result.success(Unit)
    }

    override fun obtenerCuentasPorRol(rol: RolUsuario): List<CuentaUsuario> {
        return _cuentas.value.filter { it.rol == rol }
    }

    private fun actualizarCuentaEnLista(actualizada: CuentaUsuario) {
        _cuentas.update { lista ->
            lista.map { if (it.idUsuario == actualizada.idUsuario) actualizada else it }
        }
    }
}
