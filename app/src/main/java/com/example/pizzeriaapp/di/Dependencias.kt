package com.example.pizzeriaapp.di

import android.content.Context
import com.example.pizzeriaapp.auth.AutenticadorLocal
import com.example.pizzeriaapp.datos.PizzeriaRepositorio
import com.example.pizzeriaapp.datos.RepositorioPizzeria

/** Una composición de dependencias, con repositorio inyectable por ViewModel.Factory. */
object Dependencias {
    private val instancia = PizzeriaRepositorio(inicializarDemo = false)
    val repositorio: RepositorioPizzeria get() = instancia
    lateinit var autenticador: AutenticadorLocal
        private set
    @Volatile private var cargado = false

    @Synchronized fun inicializar(context: Context) {
        if (cargado) return
        val app = context.applicationContext
        autenticador = AutenticadorLocal(app)
        val almacen = PersistenciaLocal(app)
        val estado = runCatching { almacen.cargar() }.getOrNull()
        if (estado != null) instancia.restaurar(estado)
        else {
            instancia.registrarCliente("María González", "999999999", "Retiro en local", "Sin aceitunas")
            instancia.registrarPedido(4)
        }
        instancia.onCambio = { datos -> almacen.guardar(datos) }
        almacen.guardar(instancia.exportar())
        cargado = true
    }
}
