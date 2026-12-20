package com.example.pizzeriaapp

import android.content.Intent
import android.content.IntentFilter
import android.net.wifi.WifiManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pizzeriaapp.di.Dependencias
import com.example.pizzeriaapp.android.receivers.ConectividadReceiver
import com.example.pizzeriaapp.ui.pantallas.AccesoPantalla
import com.example.pizzeriaapp.ui.pantallas.PizzeriaPrincipal
import com.example.pizzeriaapp.ui.theme.PizzeriaAppTheme
import com.example.pizzeriaapp.viewmodel.SesionViewModel

/** Entrada única: protege la gestión antes de mostrar las vistas del personal. */
class MainActivity : ComponentActivity() {
    private val receptorWifi = ConectividadReceiver()
    private val mensajeEnlace = mutableStateOf("")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Dependencias.inicializar(applicationContext)
        procesarEnlace(intent)
        setContent {
            val sesion: SesionViewModel = viewModel(factory=SesionViewModel.Factory)
            val autorizado by sesion.autenticado.collectAsState()
            PizzeriaAppTheme {
                if (!autorizado) {
                    AccesoPantalla(onConsultarCliente={startActivity(Intent(this, ConsultaClienteActivity::class.java))}, vm=sesion)
                } else {
                    PizzeriaPrincipal(
                        onAbrirPedidos={startActivity(Intent(this, PedidosActivity::class.java))},
                        onAbrirRepartidores={startActivity(Intent(this, RepartidoresActivity::class.java))},
                        onSalir=sesion::cerrarSesion,
                        mensajeEnlace=mensajeEnlace.value
                    )
                }
            }
        }
    }
    override fun onStart() {
        super.onStart()
        registerReceiver(receptorWifi, IntentFilter(WifiManager.NETWORK_STATE_CHANGED_ACTION))
    }
    override fun onStop() {
        unregisterReceiver(receptorWifi)
        super.onStop()
    }
    override fun onNewIntent(intent: Intent) { super.onNewIntent(intent); setIntent(intent); procesarEnlace(intent) }
    private fun procesarEnlace(intent: Intent?) {
        if (intent?.action==Intent.ACTION_VIEW && intent.data?.scheme=="pizzeriaapp") {
            mensajeEnlace.value = "Enlace recibido. Por seguridad, inicia sesión y consulta los pedidos desde el menú."
        }
    }
}
