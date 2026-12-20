package com.example.pizzeriaapp.android.state

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** Registro de eventos del sistema para evidenciar el BroadcastReceiver en la UI. */
object EstadoAndroid {
    private val _ultimoEvento = MutableStateFlow("Sin eventos de conectividad registrados.")
    val ultimoEvento: StateFlow<String> = _ultimoEvento
    fun registrarEvento(texto: String) { _ultimoEvento.value = texto }
}
