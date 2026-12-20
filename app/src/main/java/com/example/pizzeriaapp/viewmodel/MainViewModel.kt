package com.example.pizzeriaapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.pizzeriaapp.datos.RepositorioPizzeria
import com.example.pizzeriaapp.di.Dependencias
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** Vista de resumen: estado inyectado por constructor. */
class MainViewModel(private val repositorio: RepositorioPizzeria) : ViewModel() {
    val resumen = repositorio.resumen
    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando
    private val _mensaje = MutableStateFlow("")
    val mensaje: StateFlow<String> = _mensaje
    private val _operacion = MutableStateFlow("")
    val operacion: StateFlow<String> = _operacion

    /** StateFlow ya refleja el estado real; aquí no se simula latencia. */
    fun cargarResumen() {
        _mensaje.value = "Resumen actualizado correctamente."
    }
    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { MainViewModel(Dependencias.repositorio) }
        }
    }
}
