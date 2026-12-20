package com.example.pizzeriaapp

import android.content.Intent
import android.content.IntentFilter
import android.net.wifi.WifiManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pizzeriaapp.android.receivers.ConectividadReceiver
import com.example.pizzeriaapp.android.state.EstadoAndroid
import com.example.pizzeriaapp.android.providers.PedidosContentProvider
import com.example.pizzeriaapp.di.Dependencias
import com.example.pizzeriaapp.ui.pantallas.RepartidoresPantalla
import com.example.pizzeriaapp.ui.theme.PizzeriaAppTheme
import com.example.pizzeriaapp.viewmodel.RegistroViewModel

@OptIn(ExperimentalMaterial3Api::class)
class RepartidoresActivity : ComponentActivity() {
    private val receiver = ConectividadReceiver()

    override fun onStart() {
        super.onStart()
        registerReceiver(receiver, IntentFilter(WifiManager.NETWORK_STATE_CHANGED_ACTION))
    }

    override fun onStop() {
        unregisterReceiver(receiver)
        super.onStop()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Dependencias.inicializar(this)
        if (!Dependencias.autenticador.autenticado.value) {
            finish()
            return
        }

        setContent {
            val vm: RegistroViewModel = viewModel(factory = RegistroViewModel.Factory)
            val pedidos by vm.pedidos.collectAsState()
            val mensaje by vm.mensaje.collectAsState()
            val ultimoEvento by EstadoAndroid.ultimoEvento.collectAsState()
            var mensajeProvider by remember { mutableStateOf("Provider sin consultar.") }

            PizzeriaAppTheme {
                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { Text("Repartidores · EFT") },
                            navigationIcon = {
                                IconButton(onClick = { finish() }) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Volver"
                                    )
                                }
                            }
                        )
                    }
                ) { padding ->
                    Box(Modifier.padding(padding)) {
                        RepartidoresPantalla(
                            pedidos = pedidos,
                            evento = ultimoEvento,
                            provider = mensajeProvider,
                            mensaje = mensaje,
                            onAsignar = vm::asignarRepartidor,
                            onDiagnosticarWifi = {
                                sendBroadcast(
                                    Intent(
                                        this@RepartidoresActivity,
                                        ConectividadReceiver::class.java
                                    ).setAction(ConectividadReceiver.ACTION_SINCRONIZAR)
                                )
                            },
                            onConsultarProvider = {
                                mensajeProvider = runCatching {
                                    contentResolver.query(
                                        PedidosContentProvider.URI_PEDIDOS,
                                        null, null, null, null
                                    )?.use { cursor ->
                                        "Content Provider: ${cursor.count} pedidos consultados."
                                    } ?: "Sin datos."
                                }.getOrElse { error ->
                                    "Error de consulta: ${error.message}"
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
