package com.example.nuestraapp

import com.example.nuestraapp.utils.correoValido
import com.example.nuestraapp.utils.validarNumero
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidacionesTest {

    @Test
    fun `correoValido acepta correos con formato estandar y espacios laterales`() {
        assertTrue(correoValido("juan.perez@lacasajojo.cl"))
        assertTrue(correoValido("  cliente123@gmail.com  "))
    }

    @Test
    fun `correoValido rechaza correos mal formados o vacios`() {
        assertFalse(correoValido(""))
        assertFalse(correoValido("   "))
        assertFalse(correoValido("correo_sin_arroba.cl"))
        assertFalse(correoValido("usuario@"))
        assertFalse(correoValido("@dominio.com"))
    }

    @Test
    fun `validarNumero acepta formato chileno de 9 digitos con prefijo +56`() {
        assertTrue(validarNumero("+56912345678"))
        assertTrue(validarNumero("  +56987654321  "))
    }

    @Test
    fun `validarNumero rechaza numeros incompletos o sin prefijo pais`() {
        assertFalse(validarNumero(""))
        assertFalse(validarNumero("912345678"))      // Falta +56
        assertFalse(validarNumero("+5691234567"))    // Faltan dígitos (8 en vez de 9)
        assertFalse(validarNumero("+569123456789"))  // Sobran dígitos (10 en vez de 9)
        assertFalse(validarNumero("+5691234abcd"))   // Contiene letras
    }
}