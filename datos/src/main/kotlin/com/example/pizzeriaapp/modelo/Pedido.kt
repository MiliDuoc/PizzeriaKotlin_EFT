package com.example.pizzeriaapp.modelo

/** Modelo inmutable y compatible con la Semana 8; cambios mediante copy() en el repositorio. */
data class Pedido(
    val id: Int,
    val producto: Producto,
    val cantidad: Int,
    val clienteNombre: String = "",
    val estado: String = "Pendiente",
    val clienteId: Int = 0,
    val clienteTelefono: String = "",
    val tamano: String = "Mediana",
    val instruccionesEntrega: String = "Retiro en local",
    val extras: String = "",
    val repartidor: String = "",
    val codigoSeguimiento: String = "",
    val creadoEn: Long = System.currentTimeMillis()
) {
    init {
        require(id > 0) { "El identificador del pedido debe ser positivo." }
        require(cantidad in 1..100) { "La cantidad debe estar entre 1 y 100." }
        require(tamano in listOf("Pequeña", "Mediana", "Familiar")) { "Tamaño no válido." }
        require(instruccionesEntrega.length <= 180) { "Las instrucciones son demasiado largas." }
        require(extras.length <= 180) { "Los ingredientes adicionales son demasiado largos." }
    }
    fun calcularSubtotal(): Double = producto.precio * cantidad
    fun calcularDescuento(): Double = if (cantidad > 3) calcularSubtotal() * 0.10 else 0.0
    fun calcularTotal(): Double = (calcularSubtotal() - calcularDescuento()) * 1.19
    fun mostrarResumen(): String = """
        Pedido N° $id
        Cliente: $clienteNombre
        Pizza: ${producto.nombre} ($tamano)
        Cantidad: $cantidad
        Ingredientes: ${producto.ingredientes.keys.joinToString(", ")}
        Extras: ${extras.ifBlank { "Ninguno" }}
        Entrega: $instruccionesEntrega
        Repartidor: ${repartidor.ifBlank { "Sin asignar" }}
        Subtotal: ${calcularSubtotal().toInt()}
        Descuento: ${calcularDescuento().toInt()}
        Total IVA incluido: ${calcularTotal().toInt()}
        Estado: $estado
    """.trimIndent()
}
