package com.example.pizzeriaapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.pizzeriaapp.datos.RepositorioPizzeria
import com.example.pizzeriaapp.di.Dependencias
import com.example.pizzeriaapp.modelo.Pedido
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** Coordinación de eventos de escritura; la lógica queda encapsulada en el repositorio. */
class RegistroViewModel(private val repo: RepositorioPizzeria) : ViewModel() {
    val resumen = repo.resumen
    val clientes = repo.clientes
    val productos = repo.productos
    val pedidos = repo.pedidos
    private val _mensaje = MutableStateFlow("")
    val mensaje: StateFlow<String> = _mensaje
    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando
    private val _notificacion = MutableStateFlow<Pedido?>(null)
    val notificacion: StateFlow<Pedido?> = _notificacion
    fun consumirNotificacion() { _notificacion.value = null }

    fun registrarCliente(nombre: String, telefono: String, direccion: String, preferencias: String) = ejecutar {
        repo.registrarCliente(nombre, telefono, direccion, preferencias)
        "Cliente registrado correctamente."
    }
    fun editarCliente(id: Int, nombre: String, telefono: String, direccion: String, preferencias: String) = ejecutar {
        repo.editarCliente(id, nombre, telefono, direccion, preferencias)
        "Cliente #$id actualizado."
    }
    fun eliminarCliente(id: Int) = ejecutar { repo.eliminarCliente(id); "Cliente #$id eliminado." }
    fun registrarPedido(cantidadTexto: String) = ejecutar {
        val n = cantidadTexto.toIntOrNull() ?: throw IllegalArgumentException("Cantidad no numérica.")
        repo.registrarPedido(n); "Pedido registrado correctamente."
    }
    fun crearPedido(idCliente: Int, pizza: String, cantidad: String, tamano: String, entrega: String, extras: String) = ejecutar {
        val n = cantidad.toIntOrNull() ?: throw IllegalArgumentException("Cantidad no válida.")
        val pedido = repo.registrarPedidoDetalle(idCliente, pizza, n, tamano, entrega, extras)
        if (n > 3) _notificacion.value = pedido.copy(estado="Promoción")
        "Pedido #${pedido.id} creado. Código de consulta: ${pedido.codigoSeguimiento}"
    }
    fun editarPedido(id: Int, cantidad: String, tamano: String, entrega: String, extras: String) = ejecutar {
        val n = cantidad.toIntOrNull() ?: throw IllegalArgumentException("Cantidad no válida.")
        repo.editarPedido(id, n, tamano, entrega, extras); "Pedido #$id actualizado."
    }
    fun eliminarPedido(id: Int) = ejecutar { repo.eliminarPedido(id); "Pedido #$id eliminado." }
    fun asignarRepartidor(id: Int, nombre: String) = ejecutar { repo.asignarRepartidor(id, nombre); "Pedido #$id asignado a $nombre." }
    fun avanzarPedido(id: Int) = ejecutar {
        val p = repo.avanzarPedido(id)
        if (p.estado in listOf("En camino", "Entregado")) _notificacion.value = p
        "Pedido #$id: ${p.estado}."
    }
    fun cancelarPedido(id: Int) = ejecutar { repo.cancelarPedido(id); "Pedido #$id cancelado." }
    private inline fun ejecutar(accion: () -> String) {
        _cargando.value = true
        try { _mensaje.value = accion() }
        catch (e: IllegalArgumentException) { _mensaje.value = e.message ?: "Datos inválidos." }
        catch (e: Exception) { _mensaje.value = "No se pudo completar: ${e.message ?: "error desconocido"}" }
        finally { _cargando.value = false }
    }
    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory { initializer { RegistroViewModel(Dependencias.repositorio) } }
    }
}
