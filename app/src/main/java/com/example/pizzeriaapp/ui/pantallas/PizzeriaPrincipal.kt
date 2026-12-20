package com.example.pizzeriaapp.ui.pantallas

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pizzeriaapp.ui.navegacion.Pantalla
import com.example.pizzeriaapp.viewmodel.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PizzeriaPrincipal(onAbrirPedidos:()->Unit,onAbrirRepartidores:()->Unit,onSalir:()->Unit,
    mensajeEnlace:String="", principal:MainViewModel=viewModel(factory=MainViewModel.Factory),
    registro:RegistroViewModel=viewModel(factory=RegistroViewModel.Factory),
    consulta:ConsultaViewModel=viewModel(factory=ConsultaViewModel.Factory)) {
    val resumen by principal.resumen.collectAsState()
    val mensajeInicio by principal.mensaje.collectAsState()
    val cargandoInicio by principal.cargando.collectAsState()
    val mensajeRegistro by registro.mensaje.collectAsState()
    val cargandoRegistro by registro.cargando.collectAsState()
    val clientes by registro.clientes.collectAsState()
    val eventos by registroEventos()
    val productos by consulta.productos.collectAsState()
    val cargandoProductos by consulta.cargando.collectAsState()
    val mensajeProductos by consulta.mensaje.collectAsState()
    var seccion by rememberSaveable { mutableStateOf(Pantalla.INICIO) }
    var menuAbierto by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { principal.cargarResumen(); consulta.cargarProductos() }
    Scaffold(topBar={ TopAppBar(title={Text("PizzeriaApp · EFT")},navigationIcon={Box {
        IconButton(onClick={menuAbierto=true}) { Icon(Icons.Filled.Menu,contentDescription="Abrir menú") }
        DropdownMenu(expanded=menuAbierto,onDismissRequest={menuAbierto=false}) {
            Item(Pantalla.INICIO,Icons.Filled.Home){seccion=it;menuAbierto=false}
            Item(Pantalla.CLIENTES,Icons.Filled.Person){seccion=it;menuAbierto=false}
            Item(Pantalla.PRODUCTOS,Icons.AutoMirrored.Filled.List){seccion=it;menuAbierto=false}
            Item(Pantalla.HISTORIAL,Icons.Filled.History){seccion=it;menuAbierto=false}
            Item(Pantalla.PEDIDOS,Icons.Filled.ShoppingCart){menuAbierto=false;onAbrirPedidos()}
            Item(Pantalla.REPARTIDORES,Icons.Filled.LocalShipping){menuAbierto=false;onAbrirRepartidores()}
            HorizontalDivider()
            DropdownMenuItem(text={Text("Cerrar sesión")},onClick={menuAbierto=false;onSalir()})
        }
    }},actions={IconButton(onClick=principal::cargarResumen){Icon(Icons.Filled.Refresh,contentDescription="Actualizar resumen")}})
    }) { padding -> Box(Modifier.fillMaxSize().padding(padding)) {
        AnimatedVisibility(seccion==Pantalla.INICIO,enter=fadeIn(tween(400)),exit=fadeOut(tween(250))) {
            InicioPantalla(resumen,mensajeInicio,cargandoInicio,principal::cargarResumen,onAbrirPedidos,onAbrirRepartidores,mensajeEnlace)
        }
        AnimatedVisibility(seccion==Pantalla.CLIENTES,enter=fadeIn(tween(400)),exit=fadeOut(tween(250))) {
            ClientesPantalla(clientes,cargandoRegistro,mensajeRegistro,
                registro::registrarCliente,registro::editarCliente,registro::eliminarCliente)
        }
        AnimatedVisibility(seccion==Pantalla.PRODUCTOS,enter=fadeIn(tween(400)),exit=fadeOut(tween(250))) {
            ProductosPantalla(productos,cargandoProductos,mensajeProductos)
        }
        AnimatedVisibility(seccion==Pantalla.HISTORIAL,enter=fadeIn(tween(400)),exit=fadeOut(tween(250))) {
            HistorialPantalla(eventos)
        }
    } }
}

@Composable
private fun registroEventos(): State<List<com.example.pizzeriaapp.modelo.EventoPizzeria>> {
    // El flujo es compartido por todos los ViewModels; solo la vista observa su estado.
    val vm: HistorialViewModel = viewModel(factory=HistorialViewModel.Factory)
    return vm.eventos.collectAsState()
}

@Composable private fun Item(p:Pantalla, icono:ImageVector, onElegir:(Pantalla)->Unit) {
    DropdownMenuItem(text={Text(p.titulo)},leadingIcon={Icon(icono,contentDescription=null)},onClick={onElegir(p)})
}
