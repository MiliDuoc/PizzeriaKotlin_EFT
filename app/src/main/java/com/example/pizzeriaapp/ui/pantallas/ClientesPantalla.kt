package com.example.pizzeriaapp.ui.pantallas

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.pizzeriaapp.modelo.Cliente

/** CRUD de clientes con filtros y ordenamiento reactivos. */
@Composable
fun ClientesPantalla(
    clientes: List<Cliente>, cargando: Boolean, mensaje: String,
    onRegistrar: (String,String,String,String)->Unit,
    onEditar: (Int,String,String,String,String)->Unit,
    onEliminar: (Int)->Unit
) {
    var nombre by rememberSaveable { mutableStateOf("") }
    var telefono by rememberSaveable { mutableStateOf("") }
    var direccion by rememberSaveable { mutableStateOf("") }
    var preferencias by rememberSaveable { mutableStateOf("") }
    var editarId by rememberSaveable { mutableIntStateOf(0) }
    var consulta by rememberSaveable { mutableStateOf("") }
    var ascendente by rememberSaveable { mutableStateOf(true) }
    var eliminarId by remember { mutableIntStateOf(0) }
    val valido = nombre.trim().length >= 2 && telefono.matches(Regex("\\d{9}")) && direccion.trim().length >= 4
    val visibles = clientes.filter { it.nombre.contains(consulta, true) || it.telefono.contains(consulta) }
        .let { if (ascendente) it.sortedBy { c -> c.nombre.lowercase() } else it.sortedByDescending { c -> c.nombre.lowercase() } }
    if (eliminarId > 0) AlertDialog(onDismissRequest = { eliminarId = 0 },
        title = { Text("Eliminar cliente") }, text = { Text("Se eliminará si no tiene pedidos asociados.") },
        confirmButton = { TextButton(onClick = { onEliminar(eliminarId); eliminarId = 0 }) { Text("Eliminar") } },
        dismissButton = { TextButton(onClick = { eliminarId = 0 }) { Text("Volver") } })
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { Text("Gestión de clientes", style = MaterialTheme.typography.headlineSmall) }
        item { OutlinedTextField(nombre, {nombre=it}, label={Text("Nombre del cliente")},
            modifier=Modifier.fillMaxWidth(), singleLine=true) }
        item { OutlinedTextField(telefono, { telefono=it.filter(Char::isDigit).take(9) },
            label={Text("Teléfono (9 dígitos)")}, modifier=Modifier.fillMaxWidth(),
            keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Phone), singleLine=true) }
        item { OutlinedTextField(direccion, {direccion=it.take(160)}, label={Text("Dirección o retiro en local")},
            modifier=Modifier.fillMaxWidth(), singleLine=true) }
        item { OutlinedTextField(preferencias, {preferencias=it.take(200)}, label={Text("Preferencias de compra")},
            modifier=Modifier.fillMaxWidth()) }
        item { Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            Button(onClick={
                if (editarId == 0) onRegistrar(nombre,telefono,direccion,preferencias)
                else onEditar(editarId,nombre,telefono,direccion,preferencias)
                nombre=""; telefono=""; direccion=""; preferencias=""; editarId=0
            }, enabled=valido && !cargando) { Text(if (editarId == 0) "Agregar cliente" else "Guardar cambios") }
            if (editarId != 0) OutlinedButton(onClick={editarId=0; nombre=""; telefono=""; direccion=""; preferencias=""}) {Text("Cancelar")}
        } }
        if (mensaje.isNotBlank()) item { Text(mensaje, color=MaterialTheme.colorScheme.primary) }
        item { HorizontalDivider(); Text("Clientes registrados (${clientes.size})", style=MaterialTheme.typography.titleLarge) }
        item { OutlinedTextField(consulta,{consulta=it},label={Text("Buscar por nombre o teléfono")},modifier=Modifier.fillMaxWidth(),singleLine=true) }
        item { TextButton(onClick={ascendente=!ascendente}) { Text(if(ascendente) "Orden A–Z" else "Orden Z–A") } }
        items(visibles,key={it.id}) { c ->
            ElevatedCard(Modifier.fillMaxWidth()) { Column(Modifier.padding(12.dp), verticalArrangement=Arrangement.spacedBy(5.dp)) {
                Text(c.nombre, style=MaterialTheme.typography.titleMedium)
                Text("Teléfono: ${c.telefono} · ${c.direccion}")
                if (c.preferencias.isNotBlank()) Text("Preferencias: ${c.preferencias}")
                Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick={ editarId=c.id; nombre=c.nombre; telefono=c.telefono; direccion=c.direccion; preferencias=c.preferencias }) { Text("Editar") }
                    TextButton(onClick={ eliminarId=c.id }) { Text("Eliminar") }
                }
            } }
        }
    }
}
