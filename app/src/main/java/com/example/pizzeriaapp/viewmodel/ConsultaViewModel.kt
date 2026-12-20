package com.example.pizzeriaapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.pizzeriaapp.datos.RepositorioPizzeria
import com.example.pizzeriaapp.di.Dependencias
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class ConsultaViewModel(private val repositorio: RepositorioPizzeria) : ViewModel() {
    val productos = repositorio.productos
    val pedidos = repositorio.pedidos
    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando
    private val _mensaje = MutableStateFlow("")
    val mensaje: StateFlow<String> = _mensaje

    fun cargarProductos() { _mensaje.value = "Catálogo actualizado desde el repositorio." }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { ConsultaViewModel(Dependencias.repositorio) }
        }
    }
}
