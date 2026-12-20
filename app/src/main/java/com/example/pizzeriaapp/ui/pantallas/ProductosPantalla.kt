package com.example.pizzeriaapp.ui.pantallas

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.pizzeriaapp.modelo.Producto
import com.example.pizzeriaapp.ui.componentes.ContenedorSeccion
import com.example.pizzeriaapp.utilidades.formatoCLP

@Composable
fun ProductosPantalla(productos: List<Producto>, cargando: Boolean, mensaje: String) {
    ContenedorSeccion {
        Text("Productos disponibles", style = MaterialTheme.typography.headlineSmall)
        if (cargando) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        productos.forEach { producto ->
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Pizza ${producto.nombre}", style = MaterialTheme.typography.titleLarge)
                    Text("Precio unitario: ${formatoCLP(producto.precio)}")
                    Text("Ingredientes: " + producto.ingredientes.keys.joinToString(", "))
                }
            }
        }
        if (mensaje.isNotBlank()) Text(mensaje, color = MaterialTheme.colorScheme.primary)
        Text("Para registrar un pedido, selecciona Pedidos en el menú.")
    }
}
