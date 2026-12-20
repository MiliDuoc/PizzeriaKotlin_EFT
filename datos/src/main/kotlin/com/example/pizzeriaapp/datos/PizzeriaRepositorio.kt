package com.example.pizzeriaapp.datos

import com.example.pizzeriaapp.modelo.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.security.SecureRandom

/** Estado local observable. onCambio permite persistir fuera del módulo de datos. */
data class ResumenPizzeria(
    val totalClientes: Int,
    val totalPedidos: Int,
    val ultimoCliente: String,
    val pedidosRecientes: List<Pedido>
)

class PizzeriaRepositorio(inicializarDemo: Boolean = true) : RepositorioPizzeria {
    private val listaClientes = mutableListOf<Cliente>()
    private val listaPedidos = mutableListOf<Pedido>()
    private val listaEventos = mutableListOf<EventoPizzeria>()
    private val random = SecureRandom()
    private val catalogo = listOf(
        Producto("Pepperoni", 12000.0, mapOf("Masa" to 1, "Queso" to 2, "Pepperoni" to 3)),
        Producto("Margarita", 10500.0, mapOf("Masa" to 1, "Tomate" to 2, "Queso" to 2)),
        Producto("Vegetariana", 11300.0, mapOf("Masa" to 1, "Tomate" to 1, "Pimentón" to 2))
    )
    override val productos: StateFlow<List<Producto>> = MutableStateFlow(catalogo)
    private val _clientes = MutableStateFlow<List<Cliente>>(emptyList())
    override val clientes: StateFlow<List<Cliente>> = _clientes
    private val _pedidos = MutableStateFlow<List<Pedido>>(emptyList())
    override val pedidos: StateFlow<List<Pedido>> = _pedidos
    private val _eventos = MutableStateFlow<List<EventoPizzeria>>(emptyList())
    override val eventos: StateFlow<List<EventoPizzeria>> = _eventos
    private val _resumen = MutableStateFlow(crearResumen())
    override val resumen: StateFlow<ResumenPizzeria> = _resumen

    /** Se instala después de restaurar el almacenamiento y nunca lleva datos al UI. */
    var onCambio: ((EstadoPizzeria) -> Unit)? = null

    init {
        if (inicializarDemo) {
            registrarCliente("María González", "999999999", "Retiro en local", "Sin aceitunas")
            registrarPedido(4)
        }
    }

    @Synchronized
    override fun registrarCliente(nombre: String, telefono: String, direccion: String, preferencias: String): Cliente {
        require(listaClientes.none { it.telefono == telefono.trim() }) { "El teléfono ya está registrado." }
        val cliente = Cliente(nombre.trim(), telefono.trim(), direccion.trim(), preferencias.trim(),
            (listaClientes.maxOfOrNull { it.id } ?: 0) + 1)
        listaClientes.add(cliente)
        evento("Clientes", "Cliente #${cliente.id} registrado")
        publicar()
        return cliente
    }

    @Synchronized
    override fun editarCliente(id: Int, nombre: String, telefono: String, direccion: String, preferencias: String): Cliente {
        val indice = indiceCliente(id)
        require(listaClientes.none { it.id != id && it.telefono == telefono.trim() }) { "Ese teléfono pertenece a otro cliente." }
        val editado = Cliente(nombre.trim(), telefono.trim(), direccion.trim(), preferencias.trim(), id)
        listaClientes[indice] = editado
        listaPedidos.replaceAll { if (it.clienteId == id) it.copy(clienteNombre = editado.nombre, clienteTelefono = editado.telefono) else it }
        evento("Clientes", "Cliente #$id actualizado")
        publicar()
        return editado
    }

    @Synchronized
    override fun eliminarCliente(id: Int) {
        val indice = indiceCliente(id)
        require(listaPedidos.none { it.clienteId == id }) { "El cliente tiene pedidos. Elimina esos pedidos primero." }
        listaClientes.removeAt(indice)
        evento("Clientes", "Cliente #$id eliminado")
        publicar()
    }

    @Synchronized
    override fun registrarPedido(cantidad: Int): Pedido {
        val cliente = listaClientes.lastOrNull() ?: throw IllegalArgumentException("Primero registra un cliente.")
        return registrarPedidoDetalle(cliente.id, catalogo.first().nombre, cantidad, "Mediana", "Retiro en local", "")
    }

    @Synchronized
    override fun registrarPedidoDetalle(clienteId: Int, producto: String, cantidad: Int, tamano: String, entrega: String, extras: String): Pedido {
        val cliente = listaClientes.firstOrNull { it.id == clienteId } ?: throw IllegalArgumentException("Selecciona un cliente existente.")
        val base = catalogo.firstOrNull { it.nombre == producto } ?: throw IllegalArgumentException("Producto desconocido.")
        require(cantidad in 1..100) { "La cantidad debe estar entre 1 y 100." }
        require(tamano in listOf("Pequeña", "Mediana", "Familiar")) { "Selecciona un tamaño válido." }
        require(entrega.isNotBlank()) { "Indica la forma o dirección de entrega." }
        val factor = when (tamano) { "Pequeña" -> 0.85; "Mediana" -> 1.0; else -> 1.35 }
        val precio = base.copy(precio = base.precio * factor)
        val id = (listaPedidos.maxOfOrNull { it.id } ?: 0) + 1
        val codigo = ByteArray(10).also(random::nextBytes).joinToString("") { "%02X".format(it.toInt() and 0xff) }
        val pedido = Pedido(id, precio, cantidad, cliente.nombre, "Pendiente", cliente.id,
            cliente.telefono, tamano, entrega.trim(), extras.trim(), "", codigo)
        listaPedidos.add(pedido)
        evento("Pedidos", "Pedido #$id creado · $cantidad pizza(s)", id)
        publicar()
        return pedido
    }

    @Synchronized
    override fun editarPedido(id: Int, cantidad: Int, tamano: String, entrega: String, extras: String): Pedido = cambiarPedido(id) { actual ->
        require(actual.estado !in listOf("Entregado", "Cancelado")) { "Un pedido finalizado no se puede editar." }
        require(cantidad in 1..100) { "Cantidad fuera de rango." }
        require(tamano in listOf("Pequeña", "Mediana", "Familiar")) { "Tamaño no válido." }
        require(entrega.isNotBlank()) { "La entrega es obligatoria." }
        val base = catalogo.first { it.nombre == actual.producto.nombre }
        val factor = when (tamano) { "Pequeña" -> 0.85; "Mediana" -> 1.0; else -> 1.35 }
        actual.copy(producto = base.copy(precio = base.precio * factor), cantidad = cantidad,
            tamano = tamano, instruccionesEntrega = entrega.trim(), extras = extras.trim())
    }.also { evento("Pedidos", "Pedido #$id modificado", id); publicar() }

    @Synchronized
    override fun eliminarPedido(id: Int) {
        val indice = indicePedido(id)
        listaPedidos.removeAt(indice)
        evento("Pedidos", "Pedido #$id eliminado", id)
        publicar()
    }

    @Synchronized
    override fun asignarRepartidor(id: Int, repartidor: String): Pedido {
        require(repartidor in listOf("Pedro", "Ana", "Luis")) { "Repartidor desconocido." }
        val cambiado = cambiarPedido(id) { actual ->
            require(actual.estado !in listOf("Entregado", "Cancelado")) { "Pedido ya finalizado." }
            actual.copy(repartidor = repartidor)
        }
        evento("Repartos", "Pedido #$id asignado a $repartidor", id)
        publicar()
        return cambiado
    }

    @Synchronized
    override fun avanzarPedido(id: Int): Pedido {
        val cambiado = cambiarPedido(id) { actual ->
            val estado = when (actual.estado) {
                "Pendiente" -> "En preparación"
                "En preparación" -> "En camino"
                "En camino" -> "Entregado"
                else -> throw IllegalArgumentException("El pedido ya está finalizado.")
            }
            require(estado != "En camino" || actual.repartidor.isNotBlank() || actual.instruccionesEntrega == "Retiro en local") {
                "Asigna un repartidor antes de enviar a domicilio." }
            actual.copy(estado = estado)
        }
        evento("Pedidos", "Pedido #$id cambió a ${cambiado.estado}", id)
        publicar()
        return cambiado
    }

    @Synchronized
    override fun cancelarPedido(id: Int): Pedido {
        val cambiado = cambiarPedido(id) { actual ->
            require(actual.estado in listOf("Pendiente", "En preparación")) { "No se puede cancelar un pedido despachado." }
            actual.copy(estado = "Cancelado")
        }
        evento("Pedidos", "Pedido #$id cancelado", id)
        publicar()
        return cambiado
    }

    @Synchronized
    override fun consultarPedidos(): List<Pedido> = listaPedidos.toList()

    /** Consulta por teléfono y código secreto de un pedido; nunca basta conocer solo el teléfono. */
    @Synchronized
    override fun consultarPorCodigo(telefono: String, codigo: String): List<Pedido> {
        require(telefono.matches(Regex("\\d{9}"))) { "Ingresa un teléfono válido de 9 dígitos." }
        val valido = listaPedidos.any { it.clienteTelefono == telefono && it.codigoSeguimiento.equals(codigo.trim(), true) }
        require(valido) { "Teléfono o código de seguimiento incorrecto." }
        return listaPedidos.filter { it.clienteTelefono == telefono }.sortedByDescending { it.id }
    }

    @Synchronized
    override fun exportar(): EstadoPizzeria = EstadoPizzeria(listaClientes.toList(), listaPedidos.toList(), listaEventos.toList())

    @Synchronized
    override fun restaurar(estado: EstadoPizzeria) {
        require(estado.clientes.all { it.id > 0 }) { "Identificador de cliente no válido." }
        require(estado.pedidos.all { it.id > 0 }) { "Identificador de pedido no válido." }
        listaClientes.clear(); listaClientes.addAll(estado.clientes)
        listaPedidos.clear(); listaPedidos.addAll(estado.pedidos)
        listaEventos.clear(); listaEventos.addAll(estado.eventos)
        publicar()
    }

    private fun cambiarPedido(id: Int, editar: (Pedido) -> Pedido): Pedido {
        val indice = indicePedido(id)
        val siguiente = editar(listaPedidos[indice])
        listaPedidos[indice] = siguiente
        publicar()
        return siguiente
    }
    private fun indiceCliente(id: Int): Int = listaClientes.indexOfFirst { it.id == id }.also {
        require(it >= 0) { "No se encontró el cliente." }
    }
    private fun indicePedido(id: Int): Int = listaPedidos.indexOfFirst { it.id == id }.also {
        require(it >= 0) { "No se encontró el pedido." }
    }
    private fun evento(categoria: String, detalle: String, pedidoId: Int? = null) {
        listaEventos.add(EventoPizzeria((listaEventos.maxOfOrNull { it.id } ?: 0) + 1, categoria, detalle, pedidoId))
    }
    private fun publicar() {
        _clientes.value = listaClientes.toList()
        _pedidos.value = listaPedidos.toList()
        _eventos.value = listaEventos.toList()
        _resumen.value = crearResumen()
        onCambio?.invoke(exportar())
    }
    private fun crearResumen() = ResumenPizzeria(listaClientes.size, listaPedidos.size,
        listaClientes.lastOrNull()?.nombre ?: "Sin clientes", listaPedidos.takeLast(5).reversed())
}
