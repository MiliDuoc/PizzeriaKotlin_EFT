package com.example.pizzeriaapp.ui.pantallas

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.pizzeriaapp.modelo.EventoPizzeria
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistorialPantalla(eventos: List<EventoPizzeria>) {
    var buscar by rememberSaveable { mutableStateOf("") }
    var categoria by rememberSaveable { mutableStateOf("Todos") }
    val visibles = eventos.filter { (categoria=="Todos" || it.categoria==categoria) &&
        (buscar.isBlank() || it.descripcion.contains(buscar,true) || it.pedidoId?.toString()==buscar) }
        .sortedByDescending { it.instante }
    val fecha = remember { SimpleDateFormat("dd/MM HH:mm", Locale("es","CL")) }
    LazyColumn(Modifier.fillMaxSize(),contentPadding=PaddingValues(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
        item { Text("Historial de actividades",style=MaterialTheme.typography.headlineSmall) }
        item { Text("Registros: ${eventos.size} · coincidencias: ${visibles.size}") }
        item { OutlinedTextField(buscar,{buscar=it},label={Text("Buscar evento o pedido")},modifier=Modifier.fillMaxWidth()) }
        item { Row(Modifier.horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            listOf("Todos","Clientes","Pedidos","Repartos").forEach { c -> FilterChip(selected=c==categoria,onClick={categoria=c},label={Text(c)}) }
        } }
        items(visibles,key={it.id}) { e -> ElevatedCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp)) {
                Text("${e.categoria} · ${fecha.format(Date(e.instante))}",style=MaterialTheme.typography.titleSmall)
                Text(e.descripcion)
            }
        } }
    }
}
