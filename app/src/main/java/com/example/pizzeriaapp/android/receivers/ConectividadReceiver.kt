package com.example.pizzeriaapp.android.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
import com.example.pizzeriaapp.di.Dependencias
import com.example.pizzeriaapp.android.state.EstadoAndroid

/** Escucha el cambio real de Wi-Fi mientras una Activity registra el filtro. */
class ConectividadReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val servicio = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val red = servicio.activeNetwork
        val capacidades = servicio.getNetworkCapabilities(red)
        val wifi = capacidades?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
        val cantidad = Dependencias.repositorio.consultarPedidos().size
        val origen = if (intent.action == ACTION_SINCRONIZAR) "Consulta manual" else "Evento del sistema"
        val estado = if (wifi) "Wi-Fi conectado" else "Sin conexión Wi-Fi"
        // No se afirma una sincronización con servidor: los pedidos son locales.
        EstadoAndroid.registrarEvento("$origen: $estado. $cantidad pedidos disponibles localmente.")
    }
    companion object {
        const val ACTION_SINCRONIZAR = "com.example.pizzeriaapp.ACCION_SINCRONIZAR"
        const val WIFI_ACTION = WifiManager.NETWORK_STATE_CHANGED_ACTION
    }
}
