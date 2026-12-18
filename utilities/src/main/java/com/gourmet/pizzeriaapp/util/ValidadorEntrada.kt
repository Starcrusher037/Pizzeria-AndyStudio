package com.gourmet.pizzeriaapp.util

import com.gourmet.pizzeriaapp.utilidades.FormatoUtilidades
import com.gourmet.pizzeriaapp.utilidades.ValidadorUtilidades

/**
 * Objeto utilitario encargado de gestionar y validar las entradas de datos.
 * Integra validaciones avanzadas con Regex y Rangos (Ranges).
 */
object ValidadorEntrada {

    val regexNombre = Regex("^[\\p{L}]+([\\p{L} '\\-]*[\\p{L}]+)?$")
    val regexDireccion = Regex("^[\\p{L}0-9][\\p{L}0-9 .,'°#/\\-]*$")

    fun validarNombre(nombre: String): Result<String> {
        val limpio = nombre.trim()
        if (limpio.isBlank()) {
            return Result.failure(IllegalArgumentException("El nombre no puede estar vacío."))
        }
        if (!regexNombre.matches(limpio)) {
            return Result.failure(
                IllegalArgumentException("El nombre solo puede contener letras y espacios.")
            )
        }
        return Result.success(limpio)
    }

    fun validarDireccion(direccion: String): Result<String> {
        val limpio = direccion.trim()
        if (limpio.isBlank()) {
            return Result.failure(IllegalArgumentException("La dirección no puede estar vacía."))
        }
        if (!regexDireccion.matches(limpio)) {
            return Result.failure(
                IllegalArgumentException("La dirección debe contener un nombre de calle y numeración válidos.")
            )
        }
        return Result.success(limpio)
    }

    fun validarTelefono(telefono: String?): Result<String?> {
        if (telefono.isNullOrBlank()) {
            return Result.success(null)
        }
        val soloDigitos = telefono.replace(Regex("\\D"), "")
        if (soloDigitos.length !in 8..12) {
            return Result.failure(IllegalArgumentException("El teléfono debe contener entre 8 y 12 dígitos numéricos."))
        }
        return Result.success(FormatoUtilidades.formatearTelefono(telefono))
    }

    fun validarEmail(email: String?): Result<String?> {
        if (email.isNullOrBlank()) {
            return Result.success(null)
        }
        if (!ValidadorUtilidades.validarEmail(email)) {
            return Result.failure(IllegalArgumentException("Formato de correo electrónico inválido (ej: nombre@dominio.com)."))
        }
        return Result.success(email.trim())
    }

    fun validarEmailObligatorio(email: String): Result<String> {
        val limpio = email.trim()
        if (limpio.isBlank()) {
            return Result.failure(IllegalArgumentException("El correo electrónico es obligatorio."))
        }
        if (!ValidadorUtilidades.validarEmail(limpio)) {
            return Result.failure(IllegalArgumentException("Formato de correo electrónico inválido (ej: nombre@dominio.com)."))
        }
        return Result.success(limpio)
    }

    fun validarContrasena(contrasena: String): Result<String> {
        if (contrasena.isBlank()) {
            return Result.failure(IllegalArgumentException("La contraseña no puede estar vacía."))
        }
        if (contrasena.length < 6) {
            return Result.failure(IllegalArgumentException("La contraseña debe tener al menos 6 caracteres."))
        }
        if (!contrasena.any { it.isDigit() } || !contrasena.any { it.isLetter() }) {
            return Result.failure(IllegalArgumentException("La contraseña debe combinar letras y al menos un número."))
        }
        return Result.success(contrasena)
    }

    fun validarTextoNoVacio(texto: String, nombreCampo: String): Result<String> {
        val limpio = texto.trim()
        if (limpio.isBlank()) {
            return Result.failure(IllegalArgumentException("El campo '$nombreCampo' no puede estar vacío."))
        }
        return Result.success(limpio)
    }

    fun validarCantidad(cantidad: Int): Result<Int> {
        if (!ValidadorUtilidades.validarCantidadEnRango(cantidad)) {
            return Result.failure(IllegalArgumentException("La cantidad debe estar entre ${ValidadorUtilidades.RANGO_CANTIDAD_PRODUCTOS.first} y ${ValidadorUtilidades.RANGO_CANTIDAD_PRODUCTOS.last}."))
        }
        return Result.success(cantidad)
    }
}
