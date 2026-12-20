package com.example.pizzeriaapp.ui.pantallas

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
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
import com.example.pizzeriaapp.modelo.*
import com.example.pizzeriaapp.utilidades.formatoCLP

/** Pedidos: alta, lectura, edición, eliminación, estados y filtros por estado. */
@Composable
fun PedidosPantalla(
    pedidos: List<Pedido>, clientes: List<Cliente>, productos: List<Producto>,
    cargando: Boolean, mensaje: String,
    onRegistrar: (Int,String,String,String,String,String)->Unit,
    onEditar: (Int,String,String,String,String)->Unit,
    onEliminar: (Int)->Unit, onAvanzar: (Int)->Unit, onCancelar: (Int)->Unit,
    onCompartir: (Pedido)->Unit
) {
    var clienteId by rememberSaveable { mutableIntStateOf(0) }
    var nombrePizza by rememberSaveable { mutableStateOf("Pepperoni") }
    var cantidad by rememberSaveable { mutableStateOf("1") }
    var tamano by rememberSaveable { mutableStateOf("Mediana") }
    var entrega by rememberSaveable { mutableStateOf("Retiro en local") }
    var extras by rememberSaveable { mutableStateOf("") }
    var editarId by rememberSaveable { mutableIntStateOf(0) }
    var filtro by rememberSaveable { mutableStateOf("Todos") }
    var buscar by rememberSaveable { mutableStateOf("") }
    var borrarId by remember { mutableIntStateOf(0) }
    var menuCliente by remember { mutableStateOf(false) }
    var menuPizza by remember { mutableStateOf(false) }
    val actualCliente = clientes.firstOrNull { it.id == clienteId } ?: clientes.firstOrNull()
    val visibles = pedidos.filter { (filtro == "Todos" || it.estado == filtro) &&
        (buscar.isBlank() || it.clienteNombre.contains(buscar, true) || it.id.toString().contains(buscar)) }.reversed()
    val cantidadValida = cantidad.toIntOrNull() in 1..100
    if (borrarId > 0) AlertDialog(onDismissRequest={borrarId=0}, title={Text("Eliminar pedido #$borrarId")},
        text={Text("Se quitará del listado, pero el evento quedará en el historial.")},
        confirmButton={TextButton(onClick={onEliminar(borrarId); borrarId=0}){Text("Eliminar")}},
        dismissButton={TextButton(onClick={borrarId=0}){Text("Volver")}})
    LazyColumn(Modifier.fillMaxSize(), contentPadding=PaddingValues(16.dp),
        verticalArrangement=Arrangement.spacedBy(10.dp)) {
        item { Text("Gestión de pedidos · EFT", style=MaterialTheme.typography.headlineSmall) }
        item { Box { OutlinedButton(onClick={menuCliente=true},modifier=Modifier.fillMaxWidth()) {
            Text("Cliente: ${actualCliente?.nombre ?: "Registra un cliente primero"}")
        }; DropdownMenu(expanded=menuCliente,onDismissRequest={menuCliente=false}) {
            clientes.forEach { c -> DropdownMenuItem(text={Text(c.nombre)},onClick={clienteId=c.id; menuCliente=false}) }
        } } }
        if (editarId == 0) item { Box { OutlinedButton(onClick={menuPizza=true},modifier=Modifier.fillMaxWidth()) { Text("Pizza: $nombrePizza") }
            DropdownMenu(expanded=menuPizza,onDismissRequest={menuPizza=false}) {
                productos.forEach { p -> DropdownMenuItem(text={Text(p.nombre)},onClick={nombrePizza=p.nombre;menuPizza=false}) }
            }
        } }
        item { OutlinedTextField(cantidad,{cantidad=it.filter(Char::isDigit).take(3)},label={Text("Cantidad 1 a 100")},
            isError=cantidad.isNotEmpty() && !cantidadValida, modifier=Modifier.fillMaxWidth(),singleLine=true,
            keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Number)) }
        item { Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            listOf("Pequeña","Mediana","Familiar").forEach { size -> FilterChip(selected=tamano==size,onClick={tamano=size},label={Text(size)}) }
        } }
        item { OutlinedTextField(entrega,{entrega=it.take(180)},label={Text("Retiro o dirección de entrega")},modifier=Modifier.fillMaxWidth()) }
        item { OutlinedTextField(extras,{extras=it.take(180)},label={Text("Ingredientes extra o indicaciones")},modifier=Modifier.fillMaxWidth()) }
        item { Button(onClick={
            if (editarId == 0) onRegistrar(actualCliente?.id ?: 0,nombrePizza,cantidad,tamano,entrega,extras)
            else onEditar(editarId,cantidad,tamano,entrega,extras)
            editarId=0; cantidad="1"; entrega="Retiro en local"; extras=""
        },enabled=actualCliente!=null && cantidadValida && entrega.isNotBlank() && !cargando,modifier=Modifier.fillMaxWidth()) {
            Text(if(editarId==0) "Registrar pedido" else "Guardar cambios del pedido")
        } }
        if (editarId>0) item { TextButton(onClick={editarId=0}){Text("Cancelar edición")}}
        if (mensaje.isNotBlank()) item { Text(mensaje,color=MaterialTheme.colorScheme.primary) }
        item { HorizontalDivider(); Text("Pedidos registrados (${pedidos.size})",style=MaterialTheme.typography.titleLarge) }
        item { OutlinedTextField(buscar,{buscar=it},label={Text("Buscar por cliente o número")},modifier=Modifier.fillMaxWidth(),singleLine=true) }
        item { Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            listOf("Todos","Pendiente","En preparación","En camino","Entregado","Cancelado").forEach { estado ->
                FilterChip(selected=filtro==estado,onClick={filtro=estado},label={Text(estado)}) }
        } }
        items(visibles,key={it.id}) { p -> ElevatedCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp),verticalArrangement=Arrangement.spacedBy(7.dp)) {
                Text("Pedido #${p.id} · ${p.clienteNombre}",style=MaterialTheme.typography.titleMedium)
                Text("${p.producto.nombre} · ${p.tamano} · ${p.cantidad} pizza(s) · ${formatoCLP(p.calcularTotal())}")
                Text("Estado: ${p.estado}" + if(p.repartidor.isNotBlank()) " · Repartidor: ${p.repartidor}" else "")
                Text("Código de consulta del cliente: ${p.codigoSeguimiento}",style=MaterialTheme.typography.bodySmall)
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                    if(p.estado !in listOf("Entregado","Cancelado")) {
                        Button(onClick={onAvanzar(p.id)}) { Text(when(p.estado){"Pendiente"->"Preparar";"En preparación"->"Enviar";else->"Entregar"}) }
                        OutlinedButton(onClick={editarId=p.id; cantidad=p.cantidad.toString(); tamano=p.tamano;
                            entrega=p.instruccionesEntrega; extras=p.extras}){Text("Editar")}
                    }
                    if(p.estado in listOf("Pendiente","En preparación")) OutlinedButton(onClick={onCancelar(p.id)}){Text("Cancelar")}
                }
                Row(horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                    TextButton(onClick={onCompartir(p)}){Text("Compartir")}
                    TextButton(onClick={borrarId=p.id}){Text("Eliminar")}
                }
            }
        } }
    }
}
