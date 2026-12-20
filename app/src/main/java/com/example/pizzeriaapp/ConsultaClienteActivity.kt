package com.example.pizzeriaapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.pizzeriaapp.di.Dependencias
import com.example.pizzeriaapp.modelo.Pedido
import com.example.pizzeriaapp.ui.theme.PizzeriaAppTheme

/** Portal local del cliente: teléfono + código secreto de un pedido. No permite CRUD. */
@OptIn(ExperimentalMaterial3Api::class)
class ConsultaClienteActivity:ComponentActivity() {
    override fun onCreate(savedInstanceState:Bundle?) {
        super.onCreate(savedInstanceState)
        Dependencias.inicializar(this)
        setContent {
            var telefono by rememberSaveable { mutableStateOf("") }
            var codigo by rememberSaveable { mutableStateOf("") }
            var mensaje by remember { mutableStateOf("") }
            var resultado by remember { mutableStateOf<List<Pedido>>(emptyList()) }
            PizzeriaAppTheme { Scaffold(topBar={TopAppBar(title={Text("Seguimiento de cliente")},navigationIcon={
                IconButton(onClick={finish()}){Icon(Icons.AutoMirrored.Filled.ArrowBack,contentDescription="Volver")}
            })}) { padding -> LazyColumn(Modifier.fillMaxSize().padding(padding),contentPadding=PaddingValues(16.dp),
                verticalArrangement=Arrangement.spacedBy(12.dp)) {
                item { Text("Consulta privada de pedidos",style=MaterialTheme.typography.headlineSmall)
                    Text("Ingresa el teléfono registrado y el código de seguimiento entregado por la pizzería.") }
                item { OutlinedTextField(telefono,{telefono=it.filter(Char::isDigit).take(9)},
                    label={Text("Teléfono (9 dígitos)")},modifier=Modifier.fillMaxWidth(),singleLine=true,
                    keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Phone)) }
                item { OutlinedTextField(codigo,{codigo=it.trim().uppercase()},
                    label={Text("Código de seguimiento")},modifier=Modifier.fillMaxWidth(),singleLine=true) }
                item { Button(onClick={
                    runCatching { Dependencias.repositorio.consultarPorCodigo(telefono,codigo) }
                        .onSuccess { resultado=it;mensaje="Consulta autorizada (${it.size} pedido(s))." }
                        .onFailure { resultado=emptyList();mensaje=it.message ?: "Datos incorrectos." }
                },enabled=telefono.length==9 && codigo.isNotBlank(),modifier=Modifier.fillMaxWidth()) {Text("Consultar historial")}}
                if (mensaje.isNotBlank()) item { Text(mensaje,color=MaterialTheme.colorScheme.primary) }
                items(resultado,key={it.id}) { p -> ElevatedCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp),verticalArrangement=Arrangement.spacedBy(6.dp)) {
                        Text("Pedido #${p.id}",style=MaterialTheme.typography.titleMedium)
                        Text("Pizza: ${p.producto.nombre} · ${p.tamano}")
                        Text("Estado actual: ${p.estado}")
                        Text("Repartidor: ${p.repartidor.ifBlank { "Pendiente de asignación" }}")
                    }
                } }
            } } }
        }
    }
}
