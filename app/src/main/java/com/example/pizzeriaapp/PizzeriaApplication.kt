package com.example.pizzeriaapp

import android.app.Application
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import com.example.pizzeriaapp.di.Dependencias
import com.example.pizzeriaapp.android.state.EstadoAndroid

/** Monitorea Wi-Fi durante la vida del proceso, independientemente de la pantalla activa. */
class PizzeriaApplication : Application() {
    private var conectividad: ConnectivityManager? = null
    private val callback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) { consultarConectividad("Red disponible") }
        override fun onLost(network: Network) { consultarConectividad("Red desconectada") }
        override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) {
            EstadoAndroid.registrarEvento(if(caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI))
                "Evento del sistema: Wi-Fi conectado." else "Evento del sistema: red no Wi-Fi.")
        }
    }
    override fun onCreate() {
        super.onCreate()
        Dependencias.inicializar(this)
        conectividad = getSystemService(CONNECTIVITY_SERVICE) as? ConnectivityManager
        runCatching { conectividad?.registerDefaultNetworkCallback(callback) }
    }
    private fun consultarConectividad(origen: String) {
        val manager = conectividad ?: return
        val caps = manager.getNetworkCapabilities(manager.activeNetwork)
        val estado = if(caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)==true) "Wi-Fi conectado" else "Sin Wi-Fi"
        EstadoAndroid.registrarEvento("$origen: $estado")
    }
    override fun onTerminate() {
        runCatching { conectividad?.unregisterNetworkCallback(callback) }
        super.onTerminate()
    }
}
