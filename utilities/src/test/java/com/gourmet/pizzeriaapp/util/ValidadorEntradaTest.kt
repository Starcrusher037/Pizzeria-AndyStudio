package com.gourmet.pizzeriaapp.util

import org.junit.Assert.*
import org.junit.Test

class ValidadorEntradaTest {

    @Test
    fun `validarNombre con nombre valido retorna exito`() {
        val resultado = ValidadorEntrada.validarNombre("Valentina Carrasco")
        assertTrue(resultado.isSuccess)
        assertEquals("Valentina Carrasco", resultado.getOrNull())
    }

    @Test
    fun `validarNombre con nombre vacio retorna fallo`() {
        val resultado = ValidadorEntrada.validarNombre("   ")
        assertTrue(resultado.isFailure)
    }

    @Test
    fun `validarNombre con nombre de una sola palabra es valido`() {
        val resultado = ValidadorEntrada.validarNombre("Carlos")
        assertTrue(resultado.isSuccess)
    }

    @Test
    fun `validarNombre con caracteres numericos retorna fallo`() {
        val resultado = ValidadorEntrada.validarNombre("Carlos123")
        assertTrue(resultado.isFailure)
    }

    @Test
    fun `validarEmail con email valido retorna exito`() {
        val resultado = ValidadorEntrada.validarEmail("cliente@pizzeria.cl")
        assertTrue(resultado.isSuccess)
        assertEquals("cliente@pizzeria.cl", resultado.getOrNull())
    }

    @Test
    fun `validarEmail con email invalido retorna fallo`() {
        val resultado = ValidadorEntrada.validarEmail("correo_sin_arroba")
        assertTrue(resultado.isFailure)
    }

    @Test
    fun `validarEmail con email nulo retorna exito con null`() {
        val resultado = ValidadorEntrada.validarEmail(null)
        assertTrue(resultado.isSuccess)
        assertNull(resultado.getOrNull())
    }

    @Test
    fun `validarEmail con email vacio retorna exito con null`() {
        val resultado = ValidadorEntrada.validarEmail("")
        assertTrue(resultado.isSuccess)
        assertNull(resultado.getOrNull())
    }

    @Test
    fun `validarTelefono con numero valido retorna exito`() {
        val resultado = ValidadorEntrada.validarTelefono("987654321")
        assertTrue(resultado.isSuccess)
    }

    @Test
    fun `validarTelefono con numero muy corto retorna fallo`() {
        val resultado = ValidadorEntrada.validarTelefono("123")
        assertTrue(resultado.isFailure)
    }

    @Test
    fun `validarTelefono con valor nulo retorna exito con null`() {
        val resultado = ValidadorEntrada.validarTelefono(null)
        assertTrue(resultado.isSuccess)
        assertNull(resultado.getOrNull())
    }

    @Test
    fun `validarCantidad con valor en rango retorna exito`() {
        val resultado = ValidadorEntrada.validarCantidad(5)
        assertTrue(resultado.isSuccess)
        assertEquals(5, resultado.getOrNull())
    }

    @Test
    fun `validarCantidad con valor 1 retorna exito`() {
        val resultado = ValidadorEntrada.validarCantidad(1)
        assertTrue(resultado.isSuccess)
    }

    @Test
    fun `validarCantidad con valor 100 retorna exito`() {
        val resultado = ValidadorEntrada.validarCantidad(100)
        assertTrue(resultado.isSuccess)
    }

    @Test
    fun `validarCantidad con valor 0 retorna fallo`() {
        val resultado = ValidadorEntrada.validarCantidad(0)
        assertTrue(resultado.isFailure)
    }

    @Test
    fun `validarCantidad con valor 101 retorna fallo`() {
        val resultado = ValidadorEntrada.validarCantidad(101)
        assertTrue(resultado.isFailure)
    }

    @Test
    fun `validarDireccion con direccion valida retorna exito`() {
        val resultado = ValidadorEntrada.validarDireccion("Av. Las Heras 1234")
        assertTrue(resultado.isSuccess)
    }

    @Test
    fun `validarDireccion con direccion vacia retorna fallo`() {
        val resultado = ValidadorEntrada.validarDireccion("")
        assertTrue(resultado.isFailure)
    }
}
