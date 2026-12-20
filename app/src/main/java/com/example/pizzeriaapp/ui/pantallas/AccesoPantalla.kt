package com.example.pizzeriaapp.ui.pantallas

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pizzeriaapp.viewmodel.SesionViewModel

@Composable
fun AccesoPantalla(onConsultarCliente: () -> Unit, vm: SesionViewModel = viewModel(factory = SesionViewModel.Factory)) {
    val mensaje by vm.mensaje.collectAsState()
    val codigo by vm.codigoNuevo.collectAsState()
    var modo by rememberSaveable { mutableStateOf(if (vm.tieneCuenta) "Ingresar" else "Crear cuenta") }
    var usuario by rememberSaveable { mutableStateOf("") }
    var clave by rememberSaveable { mutableStateOf("") }
    var recuperacion by rememberSaveable { mutableStateOf("") }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Spacer(Modifier.height(18.dp))
        Text("PizzeriaApp · EFT", style = MaterialTheme.typography.headlineMedium)
        Text("Acceso protegido para el personal", style = MaterialTheme.typography.titleMedium)
        Text("Los clientes pueden consultar sus pedidos sin acceder a los registros internos.")
        if (codigo.isNotBlank()) {
            ElevatedCard { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Código de recuperación (guárdalo ahora)", style = MaterialTheme.typography.titleMedium)
                Text(codigo)
                Text("Se muestra una sola vez. No se envía por correo ni se guarda como texto plano.")
                Button(onClick = { vm.ocultarCodigo(); modo = "Ingresar" }) { Text("Ya guardé el código") }
            } }
        } else {
            if (vm.tieneCuenta) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = modo == "Ingresar", onClick = { modo = "Ingresar" }, label = { Text("Ingresar") })
                    FilterChip(selected = modo == "Recuperar", onClick = { modo = "Recuperar" }, label = { Text("Recuperar") })
                }
            } else {
                Text("Primera apertura: crea tu cuenta de administrador.", color = MaterialTheme.colorScheme.primary)
            }
            OutlinedTextField(usuario, { usuario = it }, modifier = Modifier.fillMaxWidth(), singleLine = true,
                label = { Text("Usuario") })
            if (modo == "Recuperar") {
                OutlinedTextField(recuperacion, { recuperacion = it.uppercase() }, modifier = Modifier.fillMaxWidth(),
                    label = { Text("Código de recuperación") }, singleLine = true)
            }
            OutlinedTextField(clave, { clave = it }, modifier = Modifier.fillMaxWidth(),
                label = { Text(if (modo == "Recuperar") "Nueva contraseña" else "Contraseña") },
                supportingText = { Text("Mínimo 8 caracteres, letras y números") },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password), singleLine = true)
            Button(onClick = { when (modo) {
                "Crear cuenta" -> vm.crear(usuario, clave)
                "Recuperar" -> vm.recuperar(usuario, recuperacion, clave)
                else -> vm.ingresar(usuario, clave)
            } }, modifier = Modifier.fillMaxWidth(), enabled = usuario.isNotBlank() && clave.isNotBlank()) {
                Text(when (modo) { "Crear cuenta" -> "Crear administrador"; "Recuperar" -> "Restablecer clave"; else -> "Iniciar sesión" })
            }
        }
        if (mensaje.isNotBlank()) Text(mensaje, color = MaterialTheme.colorScheme.primary)
        HorizontalDivider()
        OutlinedButton(onClick = onConsultarCliente, modifier = Modifier.fillMaxWidth()) { Text("Consultar pedido como cliente") }
        Text("Prototipo académico: autenticación y datos guardados en este dispositivo.",
            style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Start)
    }
}
