package com.example.pizzeriaapp.modelo

import com.example.pizzeriaapp.utilidades.validarNombre
import com.example.pizzeriaapp.utilidades.validarTelefono

data class Cliente(
    val nombre: String,
    val telefono: String,
    val direccion: String = "",
    val preferencias: String = "",
    val id: Int = 0
) {
    init {
        validarNombre(nombre)
        validarTelefono(telefono)
        require(direccion.length <= 160) { "La dirección no puede superar 160 caracteres." }
        require(preferencias.length <= 200) { "Las preferencias no pueden superar 200 caracteres." }
    }
}
