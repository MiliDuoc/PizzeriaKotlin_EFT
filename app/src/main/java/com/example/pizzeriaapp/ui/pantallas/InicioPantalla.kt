package com.example.pizzeriaapp.ui.pantallas

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.pizzeriaapp.R
import com.example.pizzeriaapp.datos.ResumenPizzeria
import com.example.pizzeriaapp.ui.componentes.ContenedorSeccion

@Composable
fun InicioPantalla(
    resumen: ResumenPizzeria, mensaje: String, cargando: Boolean,
    onActualizar: () -> Unit, onPedidos: () -> Unit, onRepartidores: () -> Unit,
    mensajeEnlace: String
) {
    ContenedorSeccion {
        Row(verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Image(painter = painterResource(R.drawable.logo_pizzeria),
                contentDescription = "Logotipo de la pizzería", modifier = Modifier.size(84.dp))
            Column {
                Text("Bienvenidos a la mejor pizzería de la ciudad",
                    style = MaterialTheme.typography.titleLarge)
                Text("Sistema de gestión de pedidos", style = MaterialTheme.typography.bodyMedium)
            }
        }
        Text("Panel de control", style = MaterialTheme.typography.headlineSmall)
        ElevatedCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Resumen actualizado", style = MaterialTheme.typography.titleLarge)
                Text("Total de clientes: ${resumen.totalClientes}")
                Text("Total de pedidos: ${resumen.totalPedidos}")
                Text("Último cliente: ${resumen.ultimoCliente}")
            }
        }
        Button(onClick = onPedidos, modifier = Modifier.fillMaxWidth()) { Text("Ir a Pedidos") }
        OutlinedButton(onClick = onRepartidores, modifier = Modifier.fillMaxWidth()) {
            Text("Seguimiento de repartidores")
        }
        TextButton(onClick = onActualizar, enabled = !cargando) { Text("Actualizar resumen") }
        if (mensaje.isNotBlank()) Text(mensaje, color = MaterialTheme.colorScheme.primary)
        if (mensajeEnlace.isNotBlank()) {
            ElevatedCard(Modifier.fillMaxWidth()) {
                Text(mensajeEnlace, modifier = Modifier.padding(12.dp))
            }
        }
        Text("Menú: Inicio, Clientes, Productos, Historial, Pedidos y Repartidores.")
    }
}
