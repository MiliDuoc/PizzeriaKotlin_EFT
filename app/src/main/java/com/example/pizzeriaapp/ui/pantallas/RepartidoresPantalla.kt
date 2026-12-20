package com.example.pizzeriaapp.ui.pantallas

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.pizzeriaapp.modelo.Pedido
import com.example.pizzeriaapp.ui.componentes.ContenedorSeccion

/** Entregas con asignación real y diagnóstico de componentes Android. */
@Composable
fun RepartidoresPantalla(pedidos:List<Pedido>,evento:String,provider:String,mensaje:String,
    onAsignar:(Int,String)->Unit,onDiagnosticarWifi:()->Unit,onConsultarProvider:()->Unit) {
    ContenedorSeccion {
        Text("Seguimiento de repartidores",style=MaterialTheme.typography.headlineSmall)
        Text("Asigna un repartidor y cambia los estados desde Pedidos. Las listas se actualizan en tiempo real dentro del dispositivo.")
        val activos = pedidos.filter { it.estado !in listOf("Entregado","Cancelado") }
        if (activos.isEmpty()) Text("No hay entregas activas.")
        activos.forEach { p -> ElevatedCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
                Text("Pedido #${p.id} · ${p.clienteNombre}",style=MaterialTheme.typography.titleMedium)
                Text("${p.estado} · ${p.cantidad} pizza(s) · ${p.instruccionesEntrega}")
                Text("Repartidor: ${p.repartidor.ifBlank { "Sin asignar" }}")
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                    listOf("Pedro","Ana","Luis").forEach { nombre -> FilterChip(selected=p.repartidor==nombre,
                        onClick={onAsignar(p.id,nombre)},label={Text(nombre)}) }
                }
            }
        } }
        if (mensaje.isNotBlank()) Text(mensaje,color=MaterialTheme.colorScheme.primary)
        HorizontalDivider()
        Text("Broadcast Receiver y red",style=MaterialTheme.typography.titleLarge)
        Text(evento)
        OutlinedButton(onClick=onDiagnosticarWifi,modifier=Modifier.fillMaxWidth()){Text("Comprobar conexión")}
        Text("NetworkCallback supervisa la conectividad mientras el proceso de la aplicación sigue activo.",
            style=MaterialTheme.typography.bodySmall)
        HorizontalDivider()
        Text("Content Provider",style=MaterialTheme.typography.titleLarge)
        Text(provider)
        Button(onClick=onConsultarProvider,modifier=Modifier.fillMaxWidth()){Text("Consultar pedidos con ContentResolver")}
        Text("Provider interno de solo lectura; requiere sesión autorizada.",style=MaterialTheme.typography.bodySmall)
    }
}
