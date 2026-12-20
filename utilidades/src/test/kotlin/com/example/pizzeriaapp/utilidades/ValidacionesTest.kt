package com.example.pizzeriaapp.utilidades

import org.junit.Assert.*
import org.junit.Test

class ValidacionesTest {
    @Test fun `nombre y telefono validos`() {
        validarNombre("Ana")
        validarTelefono("987654321")
    }
    @Test fun `telefono debe tener nueve digitos`() {
        assertThrows(IllegalArgumentException::class.java) { validarTelefono("12345678") }
        assertThrows(IllegalArgumentException::class.java) { validarTelefono("9876543210") }
    }
    @Test fun `moneda chilena sin decimales`() {
        assertTrue(formatoCLP(51408.0).contains("51.408"))
    }
}
