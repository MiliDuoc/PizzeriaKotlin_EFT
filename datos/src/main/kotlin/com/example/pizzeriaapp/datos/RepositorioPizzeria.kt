package com.example.pizzeriaapp.datos

import com.example.pizzeriaapp.modelo.*
import kotlinx.coroutines.flow.StateFlow

/** DIP: las interfaces no dependen de Android ni de la interfaz visual. */
interface RepositorioPizzeria {
    val resumen: StateFlow<ResumenPizzeria>
    val productos: StateFlow<List<Producto>>
    val clientes: StateFlow<List<Cliente>>
    val pedidos: StateFlow<List<Pedido>>
    val eventos: StateFlow<List<EventoPizzeria>>
    fun registrarCliente(nombre: String, telefono: String, direccion: String = "", preferencias: String = ""): Cliente
    fun editarCliente(id: Int, nombre: String, telefono: String, direccion: String, preferencias: String): Cliente
    fun eliminarCliente(id: Int)
    fun registrarPedido(cantidad: Int): Pedido
    fun registrarPedidoDetalle(clienteId: Int, producto: String, cantidad: Int, tamano: String, entrega: String, extras: String): Pedido
    fun editarPedido(id: Int, cantidad: Int, tamano: String, entrega: String, extras: String): Pedido
    fun eliminarPedido(id: Int)
    fun asignarRepartidor(id: Int, repartidor: String): Pedido
    fun avanzarPedido(id: Int): Pedido
    fun cancelarPedido(id: Int): Pedido
    fun consultarPedidos(): List<Pedido>
    fun consultarPorCodigo(telefono: String, codigo: String): List<Pedido>
    fun exportar(): EstadoPizzeria
    fun restaurar(estado: EstadoPizzeria)
}
