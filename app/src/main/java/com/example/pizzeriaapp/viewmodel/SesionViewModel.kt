package com.example.pizzeriaapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.pizzeriaapp.auth.AutenticadorLocal
import com.example.pizzeriaapp.di.Dependencias
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** Toda la interacción de autenticación se concentra aquí; la View solo muestra estado. */
class SesionViewModel(private val auth: AutenticadorLocal) : ViewModel() {
    val autenticado = auth.autenticado
    val tieneCuenta: Boolean get() = auth.cuentaCreada
    private val _mensaje = MutableStateFlow("")
    val mensaje: StateFlow<String> = _mensaje
    private val _codigoNuevo = MutableStateFlow("")
    val codigoNuevo: StateFlow<String> = _codigoNuevo
    fun crear(usuario: String, clave: String) = ejecutar { _codigoNuevo.value = auth.crearCuenta(usuario, clave); "Cuenta creada. Guarda tu código de recuperación antes de continuar." }
    fun ingresar(usuario: String, clave: String) = ejecutar { auth.ingresar(usuario, clave); "Acceso autorizado." }
    fun recuperar(usuario: String, codigo: String, clave: String) = ejecutar { _codigoNuevo.value = auth.recuperar(usuario, codigo, clave); "Contraseña actualizada. Guarda el nuevo código y vuelve a ingresar." }
    fun cerrarSesion() { auth.salir(); _codigoNuevo.value = ""; _mensaje.value = "Sesión cerrada." }
    fun ocultarCodigo() { _codigoNuevo.value = "" }
    private inline fun ejecutar(accion: () -> String) {
        try { _mensaje.value = accion() }
        catch (ex: Exception) { _mensaje.value = ex.message ?: "No se pudo completar la operación." }
    }
    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory { initializer { SesionViewModel(Dependencias.autenticador) } }
    }
}
