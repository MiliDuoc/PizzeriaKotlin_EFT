package com.example.pizzeriaapp.utilidades

import java.text.NumberFormat
import java.util.Locale
import kotlin.math.round

fun validarNombre(nombre: String) {
    require(nombre.trim().length >= 2) { "El nombre debe tener al menos 2 caracteres." }
}
fun validarTelefono(telefono: String) {
    require(Regex("^\\d{9}$").matches(telefono.trim())) {
        "El teléfono debe contener exactamente 9 dígitos."
    }
}
fun formatoCLP(monto: Double): String = "$" +
    NumberFormat.getIntegerInstance(Locale("es", "CL")).format(round(monto).toLong())
