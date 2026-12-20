package com.example.pizzeriaapp.modelo

/** Registro real de una acción. No incluye contraseñas ni códigos de recuperación. */
data class EventoPizzeria(
    val id: Int,
    val categoria: String,
    val descripcion: String,
    val pedidoId: Int? = null,
    val instante: Long = System.currentTimeMillis()
)

data class EstadoPizzeria(
    val clientes: List<Cliente>,
    val pedidos: List<Pedido>,
    val eventos: List<EventoPizzeria>
)
