package com.example.pizzeriaapp

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pizzeriaapp.android.services.ServicioNotificacionPedido
import com.example.pizzeriaapp.di.Dependencias
import com.example.pizzeriaapp.modelo.Pedido
import com.example.pizzeriaapp.ui.pantallas.PedidosPantalla
import com.example.pizzeriaapp.ui.theme.PizzeriaAppTheme
import com.example.pizzeriaapp.viewmodel.RegistroViewModel

@OptIn(ExperimentalMaterial3Api::class)
class PedidosActivity : ComponentActivity() {
    private val pedirPermiso = registerForActivityResult(ActivityResultContracts.RequestPermission()) { }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Dependencias.inicializar(this)
        if (!Dependencias.autenticador.autenticado.value) { finish(); return }
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(this,
                Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            pedirPermiso.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        setContent {
            val vm: RegistroViewModel = viewModel(factory=RegistroViewModel.Factory)
            val pedidos by vm.pedidos.collectAsState()
            val clientes by vm.clientes.collectAsState()
            val productos by vm.productos.collectAsState()
            val mensaje by vm.mensaje.collectAsState()
            val cargando by vm.cargando.collectAsState()
            val notificacion by vm.notificacion.collectAsState()
            LaunchedEffect(notificacion) {
                notificacion?.let { p ->
                    val evento = Intent(this@PedidosActivity, ServicioNotificacionPedido::class.java)
                        .putExtra(ServicioNotificacionPedido.EXTRA_ID,p.id)
                        .putExtra(ServicioNotificacionPedido.EXTRA_ESTADO,p.estado)
                    runCatching { ContextCompat.startForegroundService(this@PedidosActivity,evento) }
                    vm.consumirNotificacion()
                }
            }
            PizzeriaAppTheme { Scaffold(topBar={ TopAppBar(title={Text("Pedidos · EFT")},navigationIcon={
                IconButton(onClick={finish()}){Icon(Icons.AutoMirrored.Filled.ArrowBack,contentDescription="Volver")}
            }) }) { padding -> Box(Modifier.padding(padding)) {
                PedidosPantalla(pedidos,clientes,productos,cargando,mensaje,
                    vm::crearPedido,vm::editarPedido,vm::eliminarPedido,vm::avanzarPedido,
                    vm::cancelarPedido,::compartirPedido)
            } } }
        }
    }
    private fun compartirPedido(p: Pedido) {
        // Solo contenido operativo. El código privado de seguimiento se entrega al cliente por un canal acordado.
        val intento = Intent(Intent.ACTION_SEND).apply { type="text/plain";putExtra(Intent.EXTRA_TEXT,p.mostrarResumen()) }
        startActivity(Intent.createChooser(intento,"Compartir información del pedido"))
    }
}
