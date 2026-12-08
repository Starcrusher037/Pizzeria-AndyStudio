package com.gourmet.pizzeriaapp.utilidades

import org.junit.Assert.*
import org.junit.Test

class ValidadorUtilidadesTest {

    @Test
    fun `validarEmail con formato correcto retorna true`() {
        assertTrue(ValidadorUtilidades.validarEmail("usuario@ejemplo.com"))
    }

    @Test
    fun `validarEmail con subdominio retorna true`() {
        assertTrue(ValidadorUtilidades.validarEmail("admin@pizzeria.cl"))
    }

    @Test
    fun `validarEmail sin arroba retorna false`() {
        assertFalse(ValidadorUtilidades.validarEmail("usuariopizzeria.cl"))
    }

    @Test
    fun `validarEmail sin dominio retorna false`() {
        assertFalse(ValidadorUtilidades.validarEmail("usuario@"))
    }

    @Test
    fun `validarEmail sin extension retorna false`() {
        assertFalse(ValidadorUtilidades.validarEmail("usuario@dominio"))
    }

    @Test
    fun `validarEmail con extension de un caracter retorna false`() {
        assertFalse(ValidadorUtilidades.validarEmail("usuario@dominio.c"))
    }

    @Test
    fun `validarCantidadEnRango con valor 1 retorna true`() {
        assertTrue(ValidadorUtilidades.validarCantidadEnRango(1))
    }

    @Test
    fun `validarCantidadEnRango con valor 100 retorna true`() {
        assertTrue(ValidadorUtilidades.validarCantidadEnRango(100))
    }

    @Test
    fun `validarCantidadEnRango con valor 50 retorna true`() {
        assertTrue(ValidadorUtilidades.validarCantidadEnRango(50))
    }

    @Test
    fun `validarCantidadEnRango con valor 0 retorna false`() {
        assertFalse(ValidadorUtilidades.validarCantidadEnRango(0))
    }

    @Test
    fun `validarCantidadEnRango con valor negativo retorna false`() {
        assertFalse(ValidadorUtilidades.validarCantidadEnRango(-1))
    }

    @Test
    fun `validarCantidadEnRango con valor 101 retorna false`() {
        assertFalse(ValidadorUtilidades.validarCantidadEnRango(101))
    }

    @Test
    fun `validarCantidadTexto con texto numerico valido retorna true`() {
        assertTrue(ValidadorUtilidades.validarCantidadTexto("5"))
    }

    @Test
    fun `validarCantidadTexto con texto no numerico retorna false`() {
        assertFalse(ValidadorUtilidades.validarCantidadTexto("abc"))
    }

    @Test
    fun `validarCantidadTexto con texto vacio retorna false`() {
        assertFalse(ValidadorUtilidades.validarCantidadTexto(""))
    }

    @Test
    fun `RANGO_CANTIDAD_PRODUCTOS tiene limites correctos`() {
        assertEquals(1, ValidadorUtilidades.RANGO_CANTIDAD_PRODUCTOS.first)
        assertEquals(100, ValidadorUtilidades.RANGO_CANTIDAD_PRODUCTOS.last)
    }
}
